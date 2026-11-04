# 数据模型与技术依赖

本文为静态模型。30 个显式实体映射不等于整套系统全部物理表；数据库实例、schema、实际列名、索引、约束、分库分表和数据量尚未知。字段索引见 [entity-fields.md](<E:/ai-work/codebase-reverse/docs/invoiceservices/inventory/entity-fields.md>)。

## 核心实体关系

```mermaid
flowchart LR
    ORDER[order_apply_record] -->|orderApplyRecordId / applyFlowNo| ITEM[order_apply_invoice_item]
    ORDER -->|orderApplyId / orderApplyFlowNo| REL[invoice_order_rel]
    INV[invoice_record] -->|invoiceRecordId| REL
    INV -->|invoiceRecordId| INVITEM[invoice_record_item]
    INV -->|金税申请流水| CHANGE[invoice_change_record]
    INV -->|金税申请流水| RESULT[invoice_result]
    INV -->|invoiceRecordId| AUDIT[invoice_audit_record]
    INV -->|invoiceRecordId| EXPRESS[invoice_express_record]
    INV -->|金税申请流水| REOPEN[invoice_reopen_record]
    INV -. 外部 orderNo .-> APPLY[invoice_apply_record]
    APPLY -. 下载结果 .-> INFO[invoice_info]
```

箭头表示字段关联和代码访问关系，不表示已存在物理外键。order_apply_record 与 invoice_record 经关系表连接，支持多个登记订单进入同一发票，也保留预览、重开等历史关系。

## 30 个显式实体表映射

### centersrv：25 个

| 表 | 当前职责 | 关键标识或关联 |
| --- | --- | --- |
| order_apply_record | 订单开票登记、可开/不可开金额、销方快照和状态 | applyFlowNo、tradeFlowNo、bizSystemCode、tradeTypeCode |
| order_apply_invoice_item | 登记阶段按商品汇总的可开明细和税务资料 | orderApplyRecordId、applyFlowNo、goodsCode |
| order_apply_change_record | 登记变更记录；恢复类当前仅声明 applyFlowNo，真实信息完整性待核对 | applyFlowNo |
| invoice_record | 发票申请、购销方、票种、金额、审核/开票状态和原票关系 | applyFlowNo、applyBatchNo、indexNo、organizationCode |
| invoice_record_item | 发票商品行、税目税率、金额和行号 | invoiceRecordId、applyFlowNo、applyBatchNo |
| invoice_order_rel | 发票与原登记订单、交易号、开票方式的关联 | invoiceRecordId、orderApplyId、两类流水 |
| invoice_change_record | 真实票据结果与红蓝票信息 | orderNo、invoiceKind、invoiceId、invoiceNo、ossUrl |
| invoice_result | 开票或冲红处理结果及成功标记 | applyFlowNo、bizType、resultFlag、result |
| invoice_audit_record | 专票审核操作与原因 | invoiceRecordId、applyFlowNo、operateUser |
| invoice_express_record | 收件资料、快递资料及备注 | invoiceRecordId、expressOrderNo |
| invoice_reopen_record | 重开原因、申请附件、原票号及重开请求 JSON | applyFlowNo、requestJson |
| invoice_config | 交易类型+支付方式是否可开票 | tradeTypeCode、payTypeCode、makeOutFlag |
| invoice_rate | 组织与交易类型的税率配置主记录 | ouCode、tradeTypeCode、validStatus |
| invoice_rate_item | 商品级税率、税分类编码及展示名 | invoiceRateId、ouCode、tradeTypeCode、goodsCode |
| rate_config | 旧税率配置；实体标记 Deprecated | ouCode、tradeTypeCode、goodsCode |
| corp_subject | 开票主体税务资料、银行地址、票种和开票金额上下限 | ouCode、organizationCode、validStatus |
| trade_subject | 交易类型基本资料 | tradeTypeCode |
| trade_subject_router | 交易单位到开票主体的路由 | ouCode、invoiceOuCode、tradeTypeCode |
| user_invoice_router | 手机/卡/企业身份到账务开票主体的路由及审核资料 | accountTypeCode、account、tradeTypeCode、ouCode |
| sys_org | 本地可访问的组织树和商户资料 | id、ouCode、parentOuCode |
| express_info | 地址、邮箱、有效/默认标记；具体消费者还需继续追踪 | defaultFlag、validStatus |
| history_customer_info | 历史购方抬头、税号和联系方式 | customerName、customerTaxNo |
| config_dict | 业务字典和默认参数 | dictKey、dictValue、dictValueCode |
| request_record | 请求类名、参数及有效标记 | className、requestParam |
| audit_log | 管理操作、操作者、时间、方法、参数和来源 | functionName、operateUser、operateUrl |

### thirdsrv：5 个

| 表 | 当前职责 | 关键字段 |
| --- | --- | --- |
| invoice_apply_record | 第三方受理后的申请与下载状态 | orderNo、organizationCode、invoiceType、downloadStatus |
| invoice_info | 下载得到的票据详情与文件位置 | orderNo、invoiceId、invoiceCode、invoiceNo、invoiceKind、pdfUrl、ossUrl |
| log_record | 第三方方法请求/响应和重试线索 | orderNo、methodName、requestParam、responseParam |
| email_config | 商户邮件主题、模板与发信账户列表 | ouCode、theme、emailContent、accountList |
| email_record | 发票邮件发送结果 | applyFlowNo、sendFlowNo、toMail、sendStatus、sendTime |

centersrv 和 thirdsrv 都保存票据信息，但前者面向业务申请与状态，后者面向外部受理、下载与发送；不能仅因字段相似将 invoice_change_record 与 invoice_info 当作同一数据对象。不同服务是否使用同一数据库实例仍需运行配置确认。

## JDBC/SQL 中额外观察到的表

datasync 和 v3data-sync 的许多源对象不是显式 JPA `@Table` 实体，仍通过 JdbcTemplate、SQL 和 RowMapper 访问。以下为人工筛选后的主要表名，完整文本候选见 [SQL 索引](<E:/ai-work/codebase-reverse/docs/invoiceservices/inventory/sql-table-candidates.csv>)。

| 用途 | 表名 | 观察来源 |
| --- | --- | --- |
| 充电订单与费用 | ord_order_consume、ord_order_mea_detail、ord_order_discounts_detail、ord_order_consume_preferential、ord_order_post_paid | 同步仓储、Batch Reader、业务构造器 |
| 客户与账户 | cus_user、cus_corp、acct_account_base、card_card、pay_item | 旧订单组装与卡相关数据读取 |
| 组织和充电设施 | sys_org、sys_stake、sys_station、sys_operator、charg_stationa_cards_manages | 商户/站点/桩/卡资料查询 |
| 旧发票信息 | fin_invoice_record | 旧系统开票信息关联 |
| 批处理和错误记录 | job_config、ord_order_err、order_err_log | 任务参数、游标/配置、异常补偿线索 |

不能由 SELECT 推导源表由当前服务拥有，也不能从 Batch 使用推导它使用默认 Spring Batch 元数据表名；基础设施自建表及真实 DDL 尚未补证。

## 主要业务的数据读写范围

本表是主要场景的已观察访问范围，未宣称覆盖每个端点的全部查询；R=读取，C=新增，U=更新，D=删除。

| 场景 | 核心 C/U | 依赖 R | 间接影响/异步 |
| --- | --- | --- | --- |
| 订单登记 | C order_apply_record、order_apply_invoice_item | invoice_config、invoice_rate_item、config_dict、sys_org、路由与主体 | ES 文档；请求记录 |
| 预览/申请 | C/U invoice_record；C invoice_record_item、invoice_order_rel；正式申请 U order_apply_record | 登记主表及明细、主体额度缓存 | 专票收件资料；正式票提交 MQ |
| 审核通过/驳回 | U invoice_record；C invoice_audit_record | 申请记录 | 本地事件、批次 MQ、登记状态联动 |
| 第三方提交 | C invoice_apply_record、log_record；失败 C invoice_result | invoice_record、invoice_record_item | 失败状态回写 |
| 下载与完成 | C invoice_info、invoice_change_record、invoice_result；U invoice_apply_record、invoice_record、order_apply_record | 申请及 invoice_order_rel | OSS、ES 状态、历史购方信息、邮件 |
| 冲红重开 | C invoice_reopen_record；U 原 invoice_record；C 新申请及明细关联 | 原蓝票变更记录、原订单关联 | 冲红 MQ、下载红票后重开 |
| 邮件 | C email_record | email_config、corp_subject、invoice_change_record | SMTP 及附件获取 |

`deleteOrderInfo` 是外部金税订单删除调用，不代表本地执行数据库 D。当前主要生命周期使用状态、有效标记和历史记录保存。

## 技术栈与版本证据

业务服务使用旧 GX 包 `com.bjgxzd.*` / `com.sgcc.ywzt.*`；本地基础框架使用 SZ 包 `com.sinogale.*`。本地框架的 Spring 版本只能作为候选技术基线，不能据此断言全部业务 JAR 的真实依赖解析版本。

| 能力 | 已观察的实现/版本 | 实际调用点与影响 |
| --- | --- | --- |
| Java | POM 编译 source/target 1.8 | 恢复需维持 Java 8 兼容契约 |
| Spring 基础 | 本地框架 Boot 2.1.14.RELEASE、Cloud Greenwich.SR5、Alibaba 2.1.2.RELEASE | 业务父 POM 另缺同坐标版本，运行版本待补证 |
| ORM 和查询 | BaseJpaAggregate、BaseJpaService、BaseRepository、QueryDSL | centersrv/thirdsrv 实体、仓储和应用服务 |
| 自动生成 | GenDto/GenVo/GenQuery/GenUpdater、MapStruct、Lombok | 大量 DTO/VO 继承缺失 Base*；Q*、Mapper 实现需恢复生成 |
| ES | centersrv POM 显式 elasticsearch.version=7.3.2；RestHighLevelClient | 订单登记投影、订单/发票可开列表查询、旧数据同步 |
| Redis | Redisson 3.12.5 见业务 POM；web 另依赖 GX Redisson starter | 分布式锁、防重提交 bucket、批次分票 map、缓存 |
| MQ | Aliyun ONS ProducerBean/ConsumerBean，GX mqmix | 核心提交、冲红、第三方结果回传；存在 V2/V3 适配配置 |
| CDC 与流式接入 | Spring Cloud Stream Kafka、Canal 风格 CommonMessage | datasync rds1Input 至 rds6Input |
| 批量处理 | Spring Batch + JdbcPagingItemReader + ItemProcessor/Writer | 历史/窗口订单登记、旧数据 ES 投影 |
| 分布式调度 | ElasticJob 3.0.0-beta、ZooKeeper | job 和两个 sync 工程的 Runner/Job |
| 服务发现/配置 | Nacos；部分配置支持 RefreshScope | 动态网关、服务发现、额度/参数更新 |
| 远程调用 | Feign、HSF、泛化调用 | web-api、center/third-api、外部订单与账户服务 |
| 文件 | OSS SDK、uploadInvoiceFile、通用 FileLocation 解析 | 下载 PDF 保存、上传/预览 |
| 通知 | Spring Mail、EmailSendUtils、模板解析 | thirdsrv 邮件发送和记录 |
| 管理横切 | Secured、AdminAudit、RepeatSubmit、CustomRateLimiter | web 的权限标记、操作记录、防重提交及限流 |
| 观测 | Sleuth、监控 starter、Micrometer、ElasticJob tracing | 同步耗时和错误计数、任务执行追踪 |

基础框架内的 BaseJpaAggregate 可见 id、createdAt、updatedAt、version，但它属于 SZ 版本；不能未核验就把这些字段及列类型当作旧 GX 业务表的已确认 DDL。具体字段模型保留 unknown。

## 三种事件机制

| 机制 | 当前用途 | 可见边界 |
| --- | --- | --- |
| Spring 聚合 registerEvent + EventListener | 订单登记明细、发票保存、审核、重开、结果联动 | 源码声明并非自动说明提交后执行；需核对真实 GX 仓储和事务实现 |
| Guava AsyncEventBus + Subscribe | 历史购方信息、邮件、日志、下载信息和通知 | 进程内异步；无持久化重放证明，多个订阅者不能假定执行顺序 |
| ONS MQ | 跨流程的提交、冲红与结果通知 | 是否重试取决于消费返回值；多个方法 catch 后返回消费成功 |

centersrv 的 AsyncEventBus 使用 10 线程和容量 100 的有界队列。它不会因方法名叫事件就自动具有数据库 outbox 或分布式事务能力。

## 定时和无界面入口

| 任务 | 当前代码配置或触发源 | 实际动作 |
| --- | --- | --- |
| ElectronicInvoiceDownloadStatisticJob | cron `0 0/1 * * * ?` | 每分钟查电子票待下载申请，下载并保存文件，发布结果事件 |
| SpecialInvoiceDownloadStatisticJob | cron `0 * 0/6 * * ?` | 在 0、6、12、18 点所在小时内每分钟触发；不是单纯每 6 小时一次 |
| ReApplyInvoiceStatisticJob | cron `0 0/1 * * * ?` | 从请求日志提取待重试参数，重放 importOrders/makeRedInv/importRedOrders |
| TransferOrder2InvoiceJob/StepJob/TimingJob | datasync 的 CommandLineRunner + ElasticJob；具体任务参数需查配置 | Batch 读取订单，经处理器调用登记接口 |
| TransferOrderTimingConsumeJob、CardChargeSyncEsJob | v3data-sync 的 Runner/ElasticJob | 旧订单/卡相关数据到 ES |
| Rds1..6MessageHandler | StreamListener 对应输入通道 | CDC 更新转开票登记或旧状态同步 |
| OrderChangeListener | v3data-sync MessageListener | 旧订单变更投影处理 |
| 网关 init | PostConstruct 注册 Nacos Listener | 路由刷新 |

上述 cron 是源码默认声明，不能代替 ZooKeeper 已持久化配置或生产有效配置；启动代码可能采用已有注册配置。任务状态、运行节点和最近一次成功时间尚未知。

## 配置和缺失契约

需补证的配置类别包括服务名及网关前缀、Nacos dataId/group、数据库连接与 schema、MQ topic/tag/group、Redis、ES 索引和 mapping、HSF interface/group/version、金税协议参数、OSS 文件服务、SMTP、调度注册信息。报告仅登记键和类别，不复制环境地址或密钥值。

已观察到的关键键：`mq.invoice-center-topic`、`mq.third-center-topic`、`mq.invoice-result-topic`、`invoice.reopen.count`、`invoice.download.host`、`invoice.preview.host`、`elasticjob.regCenter.*`、`invoice.platform.id`、`invoice.role.id`、`invoice.mode.enable`。它们是否仍为生产有效项需要配置中心快照佐证。

优先补齐的外部源码/依赖：

- `gx-invoice-center-api`、`gx-invoice-center-client`、`gx-invoice-center-cloud-api`：外部 DTO、HSF/Feign 契约、返回码。
- `gx-invoice-web-api`：管理端 Feign 接口、请求响应和跨层模型。
- `gx-invoice-third-api`：金税请求、下载结果、邮件及文件服务协议。
- `gx-order-commons`：FilterChainPipeline、选择器和过滤器排序/异常语义。
- 同版本 GX commons、codegen、JPA/web/security/MQ 等 starter：真实持久化、代码生成、权限及消息装配契约。
- 认证、订单查询、清分结算和用户等外部 API：当前只见依赖坐标及调用，不能恢复其内部规则。
