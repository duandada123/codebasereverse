# 发票全生命周期事实表

状态：代码观察，待业务确认。下列现状来自反编译源码，不代表新规范或正确业务答案。E 编号指向本文末尾的实际源码。

2026-11-03 业务补充：用户确认仅纸质专票审核、支持单张和批量操作、驳回后修改重审、冲红失败重试若干次后人工介入；角色和取消边界未知。业务确认与实现证据分别维护，详见 [补充核对](followup-evidence.md)。

## 1. 业务对象与标识

| 对象 | 现有职责 | 标识与关系 | 验证重点 |
| --- | --- | --- | --- |
| OrderApplyRecord | 交易订单的开票登记、可开金额和开票进度 | Long applyFlowNo、tradeFlowNo、交易组织与开票主体 | 不是实际票据；一个订单能参与多少有效申请需确认 |
| OrderApplyInvoiceItem | 登记后按商品形成的可开项目 | 关联登记记录 | 金额、支付项、商品及税率对应 |
| InvoiceRecord | 一张拟开票据及购销方、金额、审核与票据状态 | String applyFlowNo 为渠道订单标识，另有批次与票序 | 一批可能含多张票；同名字段不等于登记流水 |
| InvoiceRecordItem | 发票商品明细 | 关联发票流水 | 合票时明细、主记录和关系流水是否一致 |
| InvoiceOrderRel | 订单登记与发票申请关联 | 订单登记 ID／流水、发票 ID／流水 | 多重性、历史有效性和金额占用 |
| InvoiceChangeRecord | 实际红蓝票结果与号码等信息 | 原申请流水、红蓝票类别 | 蓝票、红票及新申请的追溯 |
| InvoiceResult／Audit／Reopen／Express 记录 | 处理结果、审核、重开请求和邮寄事实 | 发票 ID／流水等 | 历史事实不能被一次覆盖代替 |
| Thirdsrv 申请／日志／下载记录 | 第三方请求及结果回收进度 | 渠道请求流水 | 受理、出票、下载和内部完成不能混为一个状态 |

对象职责为逻辑解释，不将每张表或每个继承 BaseJpaAggregate 的类直接定为独立聚合。聚合划分留待设计验证阶段依据已确认不变量评审。

## 2. 生命周期与支撑流程

| 案例 | 阶段／操作 | 代码观察 | 状态／事件及承接 | 证据 |
| --- | --- | --- | --- | --- |
| LC-01 | 开票规则准备 | 支付方式可开标记、商品税率、主体及销方路由影响申请资料 | 配置启停、组织与用户路由；属于前置能力 | E03、E18，既有逆向报告 |
| LC-02 | 订单接入与登记 | HTTP／HSF 或订单同步登记，生成开票登记和商品明细 | init→NOT_MAKE_OUT，登记事件形成后续数据 | E01、E03、E04 |
| LC-03 | 待开订单查询 | 管理端可查订单列表及详情 | 查询条件不等于已证明的数据权限 | E02、权限矩阵 |
| LC-04 | 开票预览 | 预览登记仍未开票，但事件路径会保存预览发票、票项及订单关联 | InvoiceStyle.PREVIEW，不提交正式渠道开票 | E03、E04、E05 |
| LC-05 | 正式申请与合票 | 按批次、组织、限额分票；相同批次／票序／组织可复用主记录并累加金额 | 登记变 MAKING，申请 init 为 WAITING | E03、E04、E05、E06 |
| LC-06 | 专票等待审核 | 初始化时纸质专票为 UNDER_REVIEW，其他票种为 REVIEW_PASS | 正式专票不立即发出普通开票请求 | E03、E06 |
| LC-07 | 审核通过 | 方法仅显式阻止已经 REVIEW_PASS；通过事件发送批次 MQ，并另存审核记录 | 审核状态变 REVIEW_PASS；票据状态不在该方法重置 | E06、E07、E11 |
| LC-08 | 审核驳回 | auditReject 未见前置状态守卫，设置审核驳回及开票失败 | 审核记录及关联订单后续事件承接 | E06、E07及相关审核事件处理器 |
| LC-09 | 提交外部渠道 | MQ 消费者按批次构造请求，thirdsrv 适配金税 | 提交成功为受理，不直接代表内部票据 COMPLETE | E08、E16 |
| LC-10 | 查询与回收蓝票结果 | 定时任务查票头／明细；电子票还保存 PDF，再经事件／MQ 回传 | 结果消费者完成票据、关联订单并保存结果 | E09、E10 |
| LC-11 | 电子交付与查询 | 电子票有邮箱时发送邮件事件；支持发送记录及单笔／批量重发；有凭证和下载查询入口 | 邮件与文件结果须与票据结果分别判断 | E09、E10、E15、权限矩阵 |
| LC-12 | 纸质票邮寄 | express 设置标记并登记快递信息 | 有独立 ROLE_EXPRESS；邮寄失败／修改边界待确认 | E06、E07、E11 |
| LC-13 | 取消 | 先调用渠道删除订单，返回成功后变更本地；实体守卫采用 AND 组合 | CANCEL；关联订单取消可转 FAILURE | E06、E12 |
| LC-14 | 失败／取消后重开 | MAKE_OUT_FAIL、CANCEL 进入 realDoReopen，保留原申请关联并生成新批次 | 订单登记→REMAKING；专票仍走审核 | E03、E04 |
| LC-15 | 已完成蓝票冲红重开 | COMPLETE 分支保存重开请求，置 MAKING_RED、reOpenFlag=Y，发送冲红请求 | 需要原蓝票记录；次数有配置控制 | E03、E06、E12、E13 |
| LC-16 | 红票结果与新蓝票承接 | 红票结果先将原票置 DISCARD，再按重开请求创建新批次，之后保存红票结果 | 结果事件又重置订单登记；执行次序存在冲突疑点 | E09、E14 |
| LC-17 | 开票／冲红失败与重试 | 结果事件可置 MAKE_OUT_FAIL／DISCARD_FAIL；任务按日志方法名重试请求 | 重试任务不等同全部失败状态都有恢复出口 | E14、E17 |
| LC-18 | 作废及终结查询 | 新专票记录保存路径会将同 orderNo 的部分旧取消／驳回失败记录置 REJECT | 已定位自动作废调用，不等于存在独立人工作废业务 | E05:136、E06、E19 |
| LC-19 | 审计与历史 | 写操作存在 AdminAudit，另有审核／重开／结果和历史购方记录 | 需验证谁在何时操作什么，以及异步保存失败影响 | E01、E07、E09、权限矩阵 |
| LC-20 | 自动接入与历史同步 | datasync 接入支付完成订单及同步旧开票状态，另有批量登记 | 外部同步可能修改本地状态，需要时序和幂等设计 | 既有 SC-07 报告及 E20 |

LC-01、LC-03、LC-19、LC-20 是完整业务生命周期所需的配置、查询、审计和自动协作，不全部等同票据状态迁移。

## 3. 三个独立状态维度

| 状态对象 | 代码观察 |
| --- | --- |
| 订单开票登记 MakeOutStatus | NOT_MAKE_OUT=1、MAKING=2、HAS_MAKE_OUT=3、REMAKING=4、FAILURE=5 |
| 票据 InvoiceStatus | WAITING=1、COMPLETE=2、MAKING_RED=3、DISCARD=4、MAKE_OUT_FAIL=5、DISCARD_FAIL=6、CANCEL=7、REJECT=8 |
| 审核 AuditStatus | UNDER_REVIEW=1、REVIEW_PASS=2、REVIEW_REJECT=3 |

另外 InvoiceStyle 区分正式／预览／重开，InvoiceKind 区分红蓝票；邮寄标记、渠道处理和下载进度不能与上述枚举互换。数值仅描述现有源码，不直接确定新设计编码。

## 4. 关键迁移和守卫

| 对象／行为 | 源状态守卫 | 目标／结果 | 代码上的限制 |
| --- | --- | --- | --- |
| 登记 makeOutInvoice | 仅 NOT_MAKE_OUT | MAKING，正式事件 | 金额等规则需合并上层过滤链理解 |
| 登记 preview | 仅 NOT_MAKE_OUT | 保持原状态，预览事件 | 状态没变仍有业务事件及写入 |
| 登记 reMakeOutInvoice | HAS_MAKE_OUT／FAILURE／NOT_MAKE_OUT | REMAKING，开票事件 | MAKING／REMAKING 不允许进入 |
| 发票 complete | 仅 WAITING | COMPLETE | 重复成功结果会再次触发迁移检查，不能自动认定幂等 |
| 发票 auditPass | 仅拒绝已 REVIEW_PASS | REVIEW_PASS，审核通过事件 | 未单独限制票据状态，审核已拒绝时的再次通过需确认 |
| 发票 auditReject | 方法内未见状态守卫 | REVIEW_REJECT＋MAKE_OUT_FAIL | 不能据此确认任何阶段都允许驳回 |
| 发票 reOpen | 仅 COMPLETE | MAKING_RED，重开标记及事件 | 新票仍须后续红票结果承接 |
| 发票 discard | 仅 MAKING_RED | DISCARD | 冲红失败后如何恢复到合法迁移路径需核对 |
| 发票 cancelInvoice | 拒绝“不是 WAITING 且不是专票” | CANCEL，取消事件 | 实际相当于 WAITING 或专票即通过此守卫，不是“未开专票才可取消” |
| 发票 makeOutFail／discardFail／reject | 方法内未见前态守卫 | 对应失败／作废状态 | 方法存在不证明所有调用时机符合业务 |

这里不生成一张看似已确认的完整目标状态机，以免掩盖代码守卫冲突。业务确认后再由设计 skill 输出目标状态及迁移图。

## 5. 已定位的实现疑点

- 多订单合票：主记录复用后的实际流水与新 DTO 生成流水，可能分别用于订单关系和票项，需验证归属一致。
- 批次审核：单票通过事件发送批次，而消费按批次读取；需要确认同批其他票是否可以未审先发或被重复提交。
- 取消：远程删除先于本地守卫，且守卫 AND 表达式比常见解释宽；外部事实无法随数据库回滚撤销。
- 红票重开：先新建申请、再发布红票结果导致订单重置，可能与 REMAKING 状态和 invoiceDiscard 守卫冲突。
- 结果消费：请求、结果消费者捕获异常仍 CommitMessage；不代表已具备可靠补偿。
- 并发：正式申请和预览以批次首个登记流水加锁，不能证明重叠订单集合互斥；固定租约也需验证。
- 生命周期：REJECT 已进一步定位到新申请保存时对部分旧记录的自动作废；DISCARD_FAIL 和长期 WAITING 的完整恢复仍需追踪。任何枚举存在都不能替代业务调用链证据。

以上是待验证实现问题，不请业务方判断 Java 细节；业务方确认允许的业务结果，代码验证负责证明实现是否符合。

## 6. 源码证据

### E01 管理端开票入口

[MakeInvoiceController.java](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/MakeInvoiceController.java:25)

### E02 管理端订单入口

[OrderApplyRecordController.java](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/OrderApplyRecordController.java:19)

### E03 预览、申请和重开编排

[InvoiceRecordDomainService.java](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/domainservice/InvoiceRecordDomainService.java:80)

### E04 登记对象行为

[OrderApplyRecord.java](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/OrderApplyRecord.java:157)

### E05 发票与明细关系保存

[MakeOutInvoiceEventProcessor.java](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/event/MakeOutInvoiceEventProcessor.java)

### E06 发票对象行为

[InvoiceRecord.java](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceRecord.java:175)

### E07 审核及邮寄事件

[InvoiceRecordEventProcessor.java](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/event/InvoiceRecordEventProcessor.java:35)

### E08 请求消费者

[HandleInvoiceCenterListener.java](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/HandleInvoiceCenterListener.java:35)

### E09 结果消费者

[HandleInvoiceResultListener.java](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/HandleInvoiceResultListener.java:62)

### E10 结果查询任务

[ElectronicInvoiceDownloadStatisticJob.java](E:/work/gxzd/invoiceservices/gx-invoice-job/src/main/java/com/sgcc/ywzt/invoice/job/jobs/ElectronicInvoiceDownloadStatisticJob.java:33)；[SpecialInvoiceDownloadStatisticJob.java](E:/work/gxzd/invoiceservices/gx-invoice-job/src/main/java/com/sgcc/ywzt/invoice/job/jobs/SpecialInvoiceDownloadStatisticJob.java:29)

### E11 管理端审核权限

[InvoiceReviewController.java](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceReviewController.java:25)

### E12 取消与红蓝票服务

[InvoiceRecordServiceImpl.java](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/application/InvoiceRecordServiceImpl.java:104)

### E13 冲红重开事件

[InvoiceReopenEventProcessor.java](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/event/InvoiceReopenEventProcessor.java)

### E14 结果后续联动

[InvoiceResultEventProcessor.java](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/event/InvoiceResultEventProcessor.java:32)

### E15 邮件管理

[EmailSendManagerController.java](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/EmailSendManagerController.java:27)

### E16 渠道请求处理

[HandleInvoiceApplyService.java](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/HandleInvoiceApplyService.java)

### E17 请求重试任务

[ReApplyInvoiceStatisticJob.java](E:/work/gxzd/invoiceservices/gx-invoice-job/src/main/java/com/sgcc/ywzt/invoice/job/jobs/ReApplyInvoiceStatisticJob.java:30)

### E18 金额与路由规则

[FacadeServiceImpl.java](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/facade/FacadeServiceImpl.java)；[业务规则既有报告](../../invoiceservices/business-flows.md)

### E19 票据状态

[InvoiceStatus.java](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceStatus.java:8)

### E20 订单同步

[MessageHandler.java](E:/work/gxzd/invoiceservices/gx-invoice-datasync/src/main/java/com/sgcc/ywzt/invoice/datasync/kafka/handlers/MessageHandler.java)
