# 业务主链与状态

证据等级：本文陈述的是恢复源码中的行为。场景、规则编号用于后续追踪，不代表经过业务方确认的新需求。入口完整静态索引见 [HTTP 接口索引](<E:/ai-work/codebase-reverse/docs/invoiceservices/inventory/http-endpoints.md>)。

## 统一语言和标识

| 术语 | 含义 | 关键代码或字段 |
| --- | --- | --- |
| 交易订单 | 上游充电、超时占位费等交易 | `tradeFlowNo`；部分上下文称 `orderNo` |
| 开票登记 | 订单可开金额、不可开金额、销方和开票状态的记录 | `OrderApplyRecord` |
| 登记流水 | 订单登记后生成的 Long 流水；供开票请求 flowNoList 使用 | `OrderApplyRecord.applyFlowNo` |
| 申请批次 | 一次预览或正式申请生成的批号，可涵盖多个订单及票据 | `applyBatchNo` |
| 票序 | 批次内按组织和限额分组的序号 | `indexNo` |
| 发票申请 | 一张拟开或已开票据的购销方、金额及状态 | `InvoiceRecord` |
| 金税申请流水 | 发票申请的 String 流水，作为第三方订单号使用 | `InvoiceRecord.applyFlowNo`；第三方请求 `orderNo` |
| 红蓝票明细 | 实际获取的票号、代码、红蓝种类、下载地址等 | `InvoiceChangeRecord` |
| 交易单位 | 订单归属商户/组织 | 登记记录 `ouCode` |
| 开票主体 | 最终出具发票的销方，可不同于交易单位 | 登记记录 `corpOuCode`；发票记录 `ouCode` |

同名 `applyFlowNo` 不可跨实体直接等同；同名 `orderNo` 在第三方协议中常指金税申请流水，在内部发票实体中则可能保留上游交易号。

## SC-01：把交易订单登记成可开票订单

参与者：外部业务系统，或自动接入的订单同步服务。目标：生成可供后续申请使用的登记流水。

入口之一为 centersrv `POST /makeInvoice/orderRegister`，经 `MakeOutInvoiceHsfServiceImpl.orderRegister` 获取以交易流水为键、租约 60 秒的 Redisson 锁，再调用 `OrderApplyRecordDomainService.handleOrderApply`。

| 步骤 | 当前行为 | 数据或结果 |
| --- | --- | --- |
| 1 | 运行登记过滤链：请求记录、金额计算、重复校验、业务系统/支付/交易类型校验、必填校验 | 过滤器选择顺序与注册顺序不同，最终执行顺序依赖缺失的 order-commons 实现 |
| 2 | 按 `tradeTypeCode` 读取 invoice_config，检查请求支付项是否均有配置 | 无配置、支付项为空、支付方式未配置时报错 |
| 3 | `makeOutFlag=Y` 的支付方式计入可开明细，其余计入不可开明细，分别求和 | `makeOutAmount`、`unMakeOutAmount`、两类明细 |
| 4 | 从商户服务查交易商户名称，运行销方路由 | 销方名称、税号、银行账号、地址电话、开票组织 |
| 5 | 保存 OrderApplyRecord，init 设置有效、未开票并生成登记流水 | `order_apply_record` |
| 6 | 创建事件按 goodsCode 汇总可开支付项，并查询组织+交易类型+商品税率；必要时回退 default_oucode | `order_apply_invoice_item` |
| 7 | 以业务系统+交易类型形成 ES 索引，登记流水作为文档 ID，混合订单扩展信息写入 | 写 ES 异常只记录日志，登记可能仍返回成功 |

BR-01：重复登记检查使用“交易流水 + 交易类型”，未见该方法同时包含业务系统编码。是否允许不同业务系统同号，需核对数据库唯一约束和正式协议。

BR-02：可开金额不是总支付额的简单别名，而是支付方式配置筛选后的金额；商品税目税率在登记明细生成时匹配。

BR-03：必填校验包含交易流水、userId、ouCode、createTime。创建服务另有 default_oucode 补位逻辑，是否能走到该补位取决于过滤链执行和入口路径，不能直接推导 ouCode 可选。

证据：[登记领域服务](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/domainservice/OrderApplyRecordDomainService.java>)、[金额及重复校验](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/facade/FacadeServiceImpl.java>)、[登记明细事件处理](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/event/OrderApplyRecordEventProcessor.java>)。

## SC-02：确定实际销方

可见四类策略：默认开票主体、用户路由、组织树路由、交易单位直接配置。

| 策略 | 读取条件或资料 | 当前来源 |
| --- | --- | --- |
| 用户路由 | orderInfo 中 invoice_phone、invoice_card、invoice_corp_user_no，结合交易类型和有效状态 | user_invoice_router → corp_subject |
| 交易单位直接配置 | 交易单位 ouCode，查有效路由，再按 invoiceOuCode 查有效主体 | trade_subject_router → corp_subject |
| 组织树路由 | 查询父级组织，寻找有效交易类型路由 | 商户父树 + trade_subject_router + corp_subject |
| 默认主体 | config_dict.default_oucode，查询有效主体 | config_dict → corp_subject |

**待确认的关键点是优先级**：`TradeSubjectDomainService` 的选择器按 Default → User → Tree → Direct 添加；`SellerRouterConfig` 的注册顺序是 Default → Tree → Direct → User。各 RouterFilter 命中即停止向后调用，默认路由还存在硬编码样例回退。缺少实际 `FilterChainPipeline` 实现时，不能声称“用户优先、默认兜底”已经成立。

另一个待核对点：树路由保存了命中的 TradeSubjectRouter，但查主体时使用父组织节点 ouCode，未使用该路由的 invoiceOuCode；需要核对原始字节码和实际配置意图。

证据：[路由执行入口](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/tradesubject/domainservice/TradeSubjectDomainService.java>)、[路由注册](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/tradesubject/domainservice/config/SellerRouterConfig.java>)、[各路由查询实现](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/facade/RouterServiceImpl.java>)。

## SC-03：预览与正式申请

管理端入口为 web `POST /makeInvoice/previewInvoice` 和 `POST /makeInvoice/makeOutInvoice`，通过外部 web-api 调用后端。centersrv 同时提供对应 HTTP 入口和 HSF 接口实现。

```mermaid
sequenceDiagram
    participant U as 调用方
    participant H as MakeOutInvoiceHsfServiceImpl
    participant D as InvoiceRecordDomainService
    participant O as OrderApplyRecord
    participant E as MakeOutInvoiceEventProcessor
    participant Q as MQ
    U->>H: flowNoList + 购方/票种/渠道资料
    H->>H: 检查非空，以首个登记流水加锁
    H->>D: previewInvoice / makeOutInvoice
    D->>D: 生成批次，逐登记流水运行过滤器
    D->>O: preview / makeOutInvoice
    O->>E: 本地事件
    E->>E: 保存或合并发票申请，保存票项与订单关联
    alt 正式且非纸质专票
        D->>Q: make_out_invoice + 批次号
    end
    D-->>U: batchNo（尚非开票完成）
```

BR-04：正式开票要求订单登记状态为 NOT_MAKE_OUT，且可开金额大于 0；执行后状态为 MAKING。预览要求同样的未开票状态，但仍保持 NOT_MAKE_OUT。

BR-05：开票过滤器承担请求日志、购方信息提取、操作人员信息、分票和名称检查。具体字段约束仍要结合缺失 API DTO 和验证注解核对。

BR-06：分票算法以批次为 Redis map 键、交易组织 ouCode 为分组键，读取对应票种的组织限额，将整个订单金额放入第一张剩余额度足够的票序，否则新建票序；map 设置一天过期。这是“订单分组装箱”，当前方法没有展示将一笔超限订单拆成多个金额片段。

BR-07：发票记录创建服务按 `(applyBatchNo, indexNo, organizationCode)` 查找既有记录；找到时累加 invoiceAmount，否则新建。票项和订单关联由事件处理器另行保存。

BR-08：预览不是纯读。`OrderApplyRecord.preview` 注册预览事件，该事件同样进入 `saveInvoiceInfo`，生成 `invoice_record`、`invoice_record_item`、`invoice_order_rel`，专票还会保存邮寄资料。当前未追踪到完整的预览记录清理机制。

注意：事件处理器给新 DTO 生成金税申请流水，但创建服务可能复用已有发票记录；票项保存使用 DTO 流水、订单关联使用实际已保存记录的流水。多订单合票时两者一致性需要特别核对，不能只凭存在合票算法认定实现完整正确。

证据：[申请编排](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/domainservice/InvoiceRecordDomainService.java:80>)、[登记聚合行为](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/OrderApplyRecord.java:167>)、[发票保存事件](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/event/MakeOutInvoiceEventProcessor.java>)、[合并记录](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/application/InvoiceRecordServiceImpl.java:73>)。

## SC-04：第三方提交与结果回收

| 阶段 | 调用链 | 关键含义 |
| --- | --- | --- |
| 发起 | InvoiceRecordDomainService → MQ tag=make_out_invoice | 消息载荷主要是申请批次号 |
| 消费 | HandleInvoiceCenterListener → HandleInvoiceApplyService | 按批次读取全部发票记录和明细 |
| 适配 | IInvoiceThirdService.importOrders → thirdsrv InvoiceController → JinshuiServiceImpl | 构造销方、购方、操作人员、商品行；第三方 orderNo 使用金税申请流水 |
| 请求失败 | 创建失败 InvoiceResult → 本地事件 | 发票置 MAKE_OUT_FAIL，关联订单登记置 FAILURE |
| 提交受理 | thirdsrv 保存 InvoiceApplyRecord 和 LogRecord | 表示已发请求，不表示已获取最终票号 |
| 轮询 | ElectronicInvoiceDownloadStatisticJob / SpecialInvoiceDownloadStatisticJob → 查询待下载申请 → getInvoiceHeadByTime | 下载代码 0000/0002 对应分支会处理票据详情 |
| 文件和结果 | 上传 PDF；发布 SaveInvoiceInfoEvent 和 UpdateInvoiceApplyRecordEvent | 保存 invoice_info、修改下载状态、发送结果 MQ 是分立的订阅动作 |
| 核心回写 | HandleInvoiceResultListener 以 event.orderNo 查 InvoiceRecord | 蓝票完成票据和关联订单登记；红票推进冲红并可能触发重开 |
| 后续 | InvoiceResult、历史购方信息、电子票邮件 | 邮件通过进程内异步事件调用 third-api |

第三方提交失败与最终下载成功采用不同路径，不能只看 importOrders 返回码判断整个开票结果。轮询、OSS 上传、发票信息落库、下载状态和 MQ 发送也不是已证实的单一原子操作。

当前结果消费者遇到不存在的申请记录或处理异常均返回 CommitMessage；发送服务捕获发送异常后也可能正常返回。这些会影响自动重试，详见恢复问题文档。

证据：[请求消费者](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/HandleInvoiceCenterListener.java:35>)、[第三方请求构造](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/HandleInvoiceApplyService.java>)、[电子票下载任务](<E:/work/gxzd/invoiceservices/gx-invoice-job/src/main/java/com/sgcc/ywzt/invoice/job/jobs/ElectronicInvoiceDownloadStatisticJob.java>)、[结果消费者](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/HandleInvoiceResultListener.java:62>)。

## SC-05：纸质专票审核与邮寄

票种枚举：纸质专票=0、普通发票=2、电子普票=51。发票 init 统一设置 invoiceStatus=WAITING；专票 auditStatus=UNDER_REVIEW，其余=REVIEW_PASS。

正式专票申请不立即发送 make_out_invoice。管理端 `POST /invoiceReview/reviewPass` 调用发票 auditPass，注册审核通过事件，由处理器发送该批次 MQ，同时保存审核记录。驳回会设 REVIEW_REJECT 和 MAKE_OUT_FAIL，并记录审核资料。关联订单的后续变化由对应事件处理器承接。

`POST /invoiceReview/express` 设置邮寄标记并触发快递记录保存。`cancel` 入口先调用第三方删除订单，成功才更新本地取消状态；该远程调用发生在标了事务的应用服务中。现有实体取消守卫的布尔表达式与常见业务理解存在差异，详见风险清单，不能据名称推断“仅未开专票能取消”。

审核通过事件按批次提交，而消费者按批次读取记录，未在该消费方法看到逐票审核状态过滤。若同批次允许分别审核多张专票，需要回查是否可能重复提交或越过未审核记录；当前仅记录为待验证问题。

证据：[发票聚合 init、审核、取消](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceRecord.java:175>)、[审核事件处理器](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/event/InvoiceRecordEventProcessor.java>)。

## SC-06：失败重开、冲红重开

`failMakeOutInvoice` 和 `reMakeOutInvoice` 当前在 web 及核心入口中最终都汇入重开方法，区别主要体现在入口权限和审计标签；不能视为完全独立的领域实现。

| 原发票状态 | 当前分支 | 结果 |
| --- | --- | --- |
| MAKE_OUT_FAIL | realDoReopen | 读取原订单关联，生成新批次，生成重开记录并提交（专票仍走审核） |
| CANCEL | realDoReopen | 同上 |
| COMPLETE | InvoiceRecordService.reOpenInvoice → InvoiceRecord.reOpen | 原票置 MAKING_RED、reOpenFlag=Y，保存重开请求和原因，发送冲红 MQ |
| 其他 | 抛 REOPEN_NOT_ALLOW | 拒绝 |
| 达到重开次数配置 | 抛 REOPEN_INVOICE_COUNT_LIMIT | 拒绝 |

冲红事件将原蓝票代码/号码、金税申请流水、组织和票种传到冲红处理服务。第三方红票结果回来后，结果消费者读取 invoice_reopen_record 中保存的请求 JSON，调用 realDoReopen，再保存冲红成功结果。

BR-09：重新发起不能简单复用原票流水，要保留 `originApplyFlowNo`、原订单关联和新申请批次。

BR-10：重开次数受 `invoice.reopen.count` 控制；当前统计按内部 orderNo 查询 reOpenFlag=Y 且状态 COMPLETE/DISCARD 的记录。是否准确覆盖多订单合票及所有重开次数，需要业务例子和真实数据验证。

**待核对的调用时序**：红票分支先执行 realDoReopen，之后 saveInvoiceResult(DISCARD) 又可触发订单登记重置为未开票；同时 realDoReopen 本身要求订单处于 HAS_MAKE_OUT/FAILURE/NOT_MAKE_OUT。最终状态与事件同步时序需要验证，不能认定整个重开链已经可靠闭合。

此外，公共 makeOutRedInvoice 方法目前直接返回失败，但内部冲红事件和 MQ 路径存在；公共端点是否废弃或缺失实现，应与原始版本核对。

证据：[重开分支](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/domainservice/InvoiceRecordDomainService.java:118>)、[冲红请求持久化与发送](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/event/InvoiceReopenEventProcessor.java>)、[结果事件状态联动](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/event/InvoiceResultEventProcessor.java>)。

## SC-07：订单自动接入与历史同步

datasync 的 Rds1 至 Rds6 MessageHandler 各自订阅一个 Spring Cloud Stream 输入通道，统一交给 MessageHandler，按配置筛选 Canal 风格消息的表名。

- UPDATE 分支对比新旧订单状态。满足支付成功、金额大于零、指定 is_invoice 标志且满足旧状态条件时，经 OrderConsumeProcessor → BigOrder2InvoiceBuildBussiness → InvoiceWriter 调用 orderRegister。
- 业务构造器拆出 electric_fee、service_fee，并结合支付类型、优惠明细等生成 PayItemList。现有检查含“实扣总金额等于实扣电费加实扣服务费”的校验。
- 旧发票标志变化时发布 OrderStateChangeEvent，由监听器把新系统登记状态更新为代码 3（已开票）。
- INSERT 分支当前仅记录特定状态日志，没有同样的登记调用。
- 批处理从 ord_order_consume 读取历史或时间窗口数据，经同一 Processor/Writer 登记。失败记录写 order_err_log。

v3data-sync 则主要把旧订单、计量/卡相关数据组装到 ES，存在独立批处理和 MQ 变化监听。它与 datasync 的“调用发票登记”职责不同，不能合并成一个相同的同步流程。

证据：[CDC 处理](<E:/work/gxzd/invoiceservices/gx-invoice-datasync/src/main/java/com/sgcc/ywzt/invoice/datasync/kafka/handlers/MessageHandler.java>)、[发票登记 Writer](<E:/work/gxzd/invoiceservices/gx-invoice-datasync/src/main/java/com/sgcc/ywzt/invoice/datasync/writer/InvoiceWriter.java>)、[支付项构造](<E:/work/gxzd/invoiceservices/gx-invoice-datasync/src/main/java/com/sgcc/ywzt/invoice/datasync/domain/application/BigOrder2InvoiceBuildBussiness.java>)。

## 状态码及主要转换

订单登记状态和票据状态是两套不同枚举，不能按数字直接互换。

| OrderApplyRecord.MakeOutStatus | 代码 | 当前主要变更来源 |
| --- | --- | --- |
| NOT_MAKE_OUT 未开票 | 1 | init、预览保持、冲红结果联动 |
| MAKING 开票中 | 2 | 正式开票 |
| HAS_MAKE_OUT 已开票 | 3 | 蓝票结果完成、旧状态同步 |
| REMAKING 重开中 | 4 | reMakeOutInvoice |
| FAILURE 开票失败 | 5 | 开票失败、订单级取消事件 |

| InvoiceRecord.InvoiceStatus | 代码 | 当前主要变更来源 |
| --- | --- | --- |
| WAITING 开票中 | 1 | init；也覆盖等待专票审核的记录 |
| COMPLETE 开票完成 | 2 | complete，仅允许从 WAITING |
| MAKING_RED 冲红中 | 3 | 从 COMPLETE 发起冲红/重开 |
| DISCARD 冲红完成 | 4 | discard，仅允许从 MAKING_RED |
| MAKE_OUT_FAIL 开票失败 | 5 | 提交失败、审核驳回 |
| DISCARD_FAIL 冲红失败 | 6 | 冲红失败结果 |
| CANCEL 已取消 | 7 | 取消 |
| REJECT 已作废 | 8 | reject；注意与审核驳回不是同一个状态字段 |

`AuditStatus` 另外表达审核状态，`InvoiceStyle` 为 REAL=1、PREVIEW=2、RE_OPEN=3，`InvoiceKind` 为 BLUE_TICKET=0、RED_TICKET=1。后者才是红蓝票标记，不能与票种或业务状态混用。

## 后续应固定成行为测试的例子

以下是根据观察行为提出的验证例子，尚未执行，也不作为正式需求确认。

| 场景 | 可判定的验证点 |
| --- | --- |
| 登记金额 | 给定某支付方式可开、另一方式不可开，登记后两类金额与各自明细之和一致 |
| 重复登记 | 同一交易流水+交易类型重复调用；记录是否只保留一份，返回错误或原流水按契约确认 |
| 预览 | 未开票订单预览后登记仍未开票，产生 PREVIEW 记录，不发送正式提交 MQ |
| 合票 | 两笔同组织订单落同票序；金额、票项流水、关联流水及第三方订单号一致 |
| 提交与完成 | 第三方受理后仍未完成；收到蓝票结果才完成，并对重复结果有明确处理 |
| 专票审核 | 待审专票不提前提交；审核一张不应意外提交同批未审票（业务期望待确认） |
| 红票重开 | 原票冲红完成后新批次能生成，订单最终状态与新申请一致 |
| 异常补偿 | OSS、MQ 发送或落库任一失败后可定位且可恢复，不仅靠消费成功返回 |
