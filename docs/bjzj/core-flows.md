# 核心业务流程

## 企业申请接收

`POST /company/acceptEntApplyBriefInfo` 调用 EntApplyInfoService.parseEntApplyInfo。服务校验签名及报文字段，按 applySourceUuid 查询既有接收记录并执行保存或更新，同时记录本次接收结果。时间戳验证目前保留 TODO。接收资料位于 ent_apply_accept_info，接收日志位于 ent_apply_accept_record。

EntApplyAcceptExecutor 的定时入口查询 ACCEPTED 数据，但实际转存处理尚未实现。由此可确认接收落库路径，接收记录转成 source_ent_apply 的完整链路还需补齐。[接收实现](C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/src/main/java/com/sinogale/data/intf/service/EntApplyInfoService.java:47) [转存入口](C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/src/main/java/com/sinogale/data/intf/scheduled/EntApplyAcceptExecutor.java:57)

## 注册评价工单与采集数据

RegisterBasicApplyJob 和 RegisterGradeApplyJob 从 source_ent_apply 选取待注册记录，组装企业资料，通过 IEntApplyFeginService 调用 `POST /entApply/register`。核心控制器按企业统一信用代码取得 Redisson 锁，检查数据来源及既有申请，必要时生成申请流水。

EntApplyDomainService.handleEntRegister 在事务方法中创建或更新 ent_apply，依申请标准运行 AppraiseStandardFilter 和 AppraiseOrderTransferFilter，再创建各标准对应的 AppraiseResult。AppraiseResult.init 登记 AppraiseOrderRegisterEvent。EntApplyRegisterProcessor 按 CaptureConf 中的 SQL 和属性映射读取来源数据，保存采集关联 busi_appraise_result_data_link 和 JSON 快照 busi_appraise_result_data。

一个企业申请可对应多个标准评价结果，每个结果又有自己的采集资料。这里的采集快照解释了评价系统为何既依赖来源表，又维护一套评价使用的数据。[注册入口](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/controller/EnterpriseApplyController.java:47) [事务编排](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/entapply/domainservice/EntApplyDomainService.java:54) [采集处理](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/entapply/event/EntApplyRegisterProcessor.java:57)

## 基础自动评价

AutoBasicAppraiseApplyJob 调用 `POST /appraiseOrder/basic/autoAppraise`。AppraiseRecordDomainService.appraiseBasic 读取标准指标及采集资料，执行指标校验和计算过滤链，更新自动与最终评价结果。AppraiseResult.autoBasicAppraise 根据旧状态分别登记首次评价完成或补录后重评完成事件。

AutoBasicAppraiseCompleteProcessor 处理旧证书失效、通过后的基础证书创建，以及失败原因和校验查询记录。涉及 busi_appraise_result、busi_appraise_result_detail、busi_certificate 和 busi_certificate_check 等表。AutoBasicNotifyJob 另行扫描来源表的待通知或通知失败记录，HTTP 通知 MBPM，再更新 result_notify_status。[基础评价](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/appraiseresult/domainservice/AppraiseRecordDomainService.java:113) [结果事件](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/appraiseresult/AppraiseResult.java:128) [通知任务](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-job/src/main/java/com/sinogale/task/job/AutoBasicNotifyJob.java:47)

## 等级自动评价与规则计算

AutoGradeAppraiseApplyJob 调用 `POST /appraiseOrder/grade/autoAppraise`。appraiseGrade 获取标准的 IndexTree 列表，递归计算指标，汇总分数，并识别不通过结果。等级评价并非只对一张结果表做简单打分，它还依赖标准树、叶子规则、采集资料和部分计算中的业务表查询。

定性基础指标的 IndexQualitativeCalcuateFilter 从数据库规则模板与表达式拼装 Groovy 类并反射调用 identify。等级 IndexTree 调用 identify(LocalDate, Map, JdbcTemplate)，将结果保存为评价明细及数据关联。CacheManager 缓存标准、规则和指标树。规则目录中四个家族共 253 个类，规则工具也有同名的 253 个类，两处内容均存在逐行差异。

自动等级评价完成后，Spring 监听器把 NoticeAuthenProcessEvent 投到 Guava AsyncEventBus。AsyncEventListener 再 HTTP 通知外部 MBPM。该异步通知的持久恢复机制在当前路径中尚未确认。[等级评价](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/appraiseresult/domainservice/AppraiseRecordDomainService.java:191) [定性规则加载](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/index/filter/IndexQualitativeCalcuateFilter.java:46) [等级树](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/infrastructure/calculate/IndexTree.java:58) [外部流程通知](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/infrastructure/event/AsyncEventListener.java:24)

## 人工复核、认证决定与等级证书

`manualAppraiseSave` 和 `manualAppraiseSubmit` 分别保存人工评价内容及提交人工结果，更新人工分数、结论和说明。审核通过的结果触发 HandleGradeAppraiseCompleteEvent，后续处理生成等级证书明细，使用 Aviator 等级表达式。

`POST /appraiseOrder/gradeApply/appraiseDecide` 执行认证决定，按请求中的整体决定与各标准结果标记，更新评价结果并收集有效的等级证书明细。具备可出证明细时调用 GradeCertificateDomainService.issueGradeCert，随后插入 swf_certificate_production 开启后续证书确认流程。没有可出证明细时，更新来源申请的推送状态。

issueGradeCert 根据企业和标准组查询既有证书，有效证书可关联新的明细并续用，无效证书按版本生成新证号，无既有证书则生成首张证书。人工复核和认证决定是两个独立阶段，不能仅以“自动评分完成”判断最终已出证。[人工提交](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/appraiseresult/domainservice/AppraiseRecordDomainService.java:227) [认证决定](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/appraiseresult/domainservice/AppraiseRecordDomainService.java:279) [等级证书](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/certificate/domainservice/GradeCertificateDomainService.java:90)

## 门户申请、资料与展示

data-certificate-api 的 MyInterceptor 校验 JWT 与 Redis 登录缓存，向 ThreadLocal 保存用户 ID。MbpmProcessController 和 MbpmProcessServiceImpl 代理 MBPM 认证申请、保存、提交、取消和资料补录等操作。MbpmFeignService 定义流程服务契约。PcCertificateController 与 PcmpServiceImpl 支持企业认证信息、基础及等级证书详情和不同语言的展示。

目录中的 MBPM 调用链只能解释到客户端边界，流程节点、参与角色、任务分配和完整状态流转需要 mbpm-service 源码及其流程定义。下载、图片、登录回调、税务授权和资料确认入口可在接口索引逐项定位。[门户流程控制器](C:/Users/63059/Downloads/bjzj/bjzj/data-certificate-api/src/main/java/com/sinogale/data/certificate/controller/MbpmProcessController.java:33) [流程契约](C:/Users/63059/Downloads/bjzj/bjzj/data-certificate-api/src/main/java/com/sinogale/data/certificate/service/MbpmFeignService.java:9) [证书查询入口](C:/Users/63059/Downloads/bjzj/bjzj/data-certificate-api/src/main/java/com/sinogale/data/certificate/controller/PcCertificateController.java:23)

## 外部评价结果推送

EntApplyResultPushExecutor 定时选取待推送结果，组装并签名 HTTP 报文，调用外部系统，随后保存 ent_appraise_push_record 并更新 ent_apply_results_push_info 的推送状态。远端请求和本地更新之间存在失败窗口，需要结合对方幂等契约理解重试。[推送处理](C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/src/main/java/com/sinogale/data/intf/scheduled/EntApplyResultPushExecutor.java:64)
