# 用户答复后的补充代码核对

日期：2026-11-03；性质：静态源码与原包类结构核对，未执行服务。业务规则、实现事实和未找到的链路分别记录。

## 1. 哪些内容可以从代码看出来

可以直接提取接口粒度、分支、状态变化、事件处理和查询条件；还应沿用现有配套源码及原部署包补证，不能见到一个方法就把整个问题判为未知。岗位实际授权、生产配置值和线下人工流程则不能只凭注解或枚举确定。

本轮补查 `E:\work\gxzd\code\invoice_center` 的 web-api DTO，并读取现有 centersrv 原包中的同名类字段，未提取或执行 JAR。配套源码与反编译版本的完整修订关系未知，不能把两棵树无条件合并为同一部署版本。

## 2. 专票审核：初始化明确，批量需要区分层次

用户已确认仅纸质专票需要审核，单张和批量操作都允许。

代码证据：

- [InvoiceRecord.init](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceRecord.java:175) 对 SPECIAL_INVOICE 设 UNDER_REVIEW，其他票种设 REVIEW_PASS。
- [审核 Controller](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/controller/InvoiceReviewController.java:41) 将一个请求转为一个 DTO，调用一次审核服务；[服务](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/service/impl/InvoiceReviewServiceImpl.java:228) 没有批量循环。
- 配套源码 [InvoiceReviewPassRequest](E:/work/gxzd/code/invoice_center/gx-invoice-web-api/src/main/java/com/sgcc/ywzt/web/api/request/invoicereview/InvoiceReviewPassRequest.java:18) 使用单个 Long id。
- 原部署包 `E:\work\gxzd\发票\gx-invoice-centersrv\gx-invoice-centersrv\lib\invoice-centersrv.jar` 中，InvoicePassDto／InvoiceRejectDto 均为 Long id、String reason、String operateUser；内置 gx-invoice-web-api-1.0-SNAPSHOT.jar 的两个审核 Request 均为 Long id、String reason。字段描述符由 class 结构直接读取。

因此，当前证据说明单次后端审核按一张票处理。用户界面可以多选后循环请求，这与业务支持批量不矛盾；目前没有前端证据证明具体实现方式，也不能把后端单 ID 直接报告为“不支持批量”。

审核通过后的 [事件处理](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/event/InvoiceRecordEventProcessor.java:35) 发送 applyBatchNo，属于渠道提交粒度，不能反推审核事务就是整批。仍需检验单票审核后渠道提交是否包含同批未审记录。

## 3. 驳回修改重审：已找到新的记录承接线索

用户确认的是业务上的修改后重新审核，没有指定数据库记录必须复用原 ID。

- [auditReject](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceRecord.java:187) 设置 REVIEW_REJECT 和 MAKE_OUT_FAIL。
- [重开编排](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/domainservice/InvoiceRecordDomainService.java:118) 对 MAKE_OUT_FAIL 调用 realDoReopen，生成新批次并保留 originApplyFlowNo；票据初始化重新进入专票审核。
- [新专票保存逻辑](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/event/MakeOutInvoiceEventProcessor.java:135) 查询同 orderNo 的已有发票，把 CANCEL，或 REVIEW_REJECT 且 MAKE_OUT_FAIL 的旧记录置为 REJECT。

这提供了“旧记录作废→新申请承接→重新审核”的实现线索，纠正上一轮未定位 REJECT 调用的结论。但尚未证明管理端“编辑后提交”具体调用哪个接口、哪些购方／邮寄字段可改，以及多订单场景是否完整覆盖。不能把“直接再调 auditPass”当作修改重审：该方法只改审核状态，未把失败票据状态恢复到 WAITING。

### 继续核对后的范围收敛

- 管理端已存在失败重开／重开入口，[InvoiceListServiceImpl](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/service/impl/InvoiceListServiceImpl.java:333) 对应方法继续委托后端开票能力。
- 配套 [重开请求](E:/work/gxzd/code/invoice_center/gx-invoice-center-api/src/main/java/com/sgcc/ywzt/invoice/api/request/ReMakeOutInvoiceRequest.java:10) 可携带名称、税号、客户地址／电话、开户银行／账号、邮箱、地址、票种、原因等资料；web-api 同名请求还有邮寄相关字段。请求包含字段不意味着每个字段都获授权修改或都会传至最终渠道。
- [InvoiceRecordMapper](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/mapper/InvoiceRecordMapper.java:33) 将后端重开请求映射为后续申请模型；realDoReopen 设置原申请关联并生成新批次。结合新专票初始化及旧驳回记录作废，可定位“带修改资料的新申请重新待审”的后端路径。
- 本地找到的 updateInvoiceRecord 是通用服务方法；目前调用搜索仅定位到声明和实现，不能因该方法存在就声称前端编辑直接修改原票。前端具体入口、字段映射完整性和多订单归属仍未验证。

因此，用例可以表达“修改后重新进入审核”，不必继续阻塞等待用户解释数据库 ID；设计阶段再检查修改边界、历史关联及合法状态组合。

## 4. 冲红重试：已有定时重发，不等于完整人工接管

用户确认冲红失败自动重试若干次，再人工介入；未指定次数、间隔或人工动作。

已定位链路：

1. [ReApplyInvoiceStatisticJob](E:/work/gxzd/invoiceservices/gx-invoice-job/src/main/java/com/sgcc/ywzt/invoice/job/jobs/ReApplyInvoiceStatisticJob.java:30) 查询请求日志，对 makeRedInv 等方法重新调用对应服务。
2. [日志查询](E:/work/gxzd/invoiceservices/gx-invoice-thirdsrv/src/main/java/com/sgcc/ywzt/invoice/third/domain/logrecord/application/LogRecordServiceImpl.java:67) 条件为 responseParam.isNull()，不是“所有业务冲红失败”。配套源代码同一查询条件一致。
3. [冲红请求](E:/work/gxzd/invoiceservices/gx-invoice-thirdsrv/src/main/java/com/sgcc/ywzt/invoice/third/infrastructure/service/JinshuiServiceImpl.java:148) 记录请求，渠道有非空响应时保存返回参数，返回码非成功也可形成非空 responseParam。因此“无响应待重发”和“渠道明确拒绝／业务冲红失败”需要分别分析。
4. [LogRecord](E:/work/gxzd/invoiceservices/gx-invoice-thirdsrv/src/main/java/com/sgcc/ywzt/invoice/third/domain/logrecord/LogRecord.java:20) 的当前字段未见重试计数、上限、下次重试或人工状态；当前任务方法也未见次数上限及人工接管处理。

结论：目前可证明一条定时重发路径，不能据此证明“重试 N 次后自动转人工”已经由这些代码完整实现。可能由外部运维流程、其他版本或平台处理，尚未补证；不将未找到改写为全系统绝对不存在。

## 5. 角色及取消仍保留未知

接口权限码和授权获取路径已提取。用户不清楚的岗位／数据范围不需要反复提问；设计验证可保留外部授权契约与未知映射，不能发明“申请员”“审核员”的既定岗位配置。

取消现有 AND 守卫及先远程删除再本地处理的顺序可以从代码明确描述；是否符合业务仍未知。后续将其作为现状特征与风险进行验证，不自行把它改成已确认目标规则。

## 6. 对 Skill 的具体改进

本轮执行暴露了提问过早的问题：在未追完配套 DTO、事件后续和定时查询条件时，就要求用户说明实现细节；同时把“单张还是整批”错误地当作互斥业务选择。

已对需求设计 skill 的提问和模型检查规则作小范围修订：先核对可获得的实现证据，区分用户操作／接口／事务／消息粒度；用户未知项显式保留并继续独立分析，不把未知当作阻塞全部案例的理由。修订不改变阶段确认约定，也不添加新的业务默认规则。
