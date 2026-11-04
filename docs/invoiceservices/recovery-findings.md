# 源码缺损与待核对项

本轮只做分析和文档，未修改 `E:\work\gxzd\invoiceservices` 内的源码、POM 或配置，也未连接外部系统或运行 Maven。下列“确定”指当前文本具有明确问题，不表示生产 JAR 一定存在相同缺陷。后续修复应先对照同版本 JAR 字节码，避免将恢复文本损坏误当作线上业务缺陷。

## 构建与恢复前提

| 编号 | 观察与证据 | 影响 | 补证或恢复动作 |
| --- | --- | --- | --- |
| B-01 | [centersrv POM:33](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/pom.xml:33>) 的 groupId 结束标签后有孤立字符 `x` | 普通 XML 解析可通过，不代表 Maven 模型可正常读取；需去除恢复杂字并核对原 POM | 优先从原 JAR 的 META-INF/maven 提取真实 pom.xml/pom.properties |
| B-02 | [Gateway POM:8](<E:/work/gxzd/invoiceservices/gx-gateway/pom.xml:8>) 父版本为 `.0-SNAPSHOT` | 父版本明显异常，但不能未经核验猜成 1.0 或 2.0 | 核对同版本 JAR、私服和原构建信息 |
| B-03 | [centersrv 启动类:11](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/BootstrapApplication.java:11>) 为 `basePackagmes` | EntityScan 无此成员，当前文本不能正确编译 | 对照原类注解恢复扫描范围 |
| B-04 | [OrderApplyRecord:46](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/OrderApplyRecord.java:46>) 的 GenQuery 注解缺少左括号 | Java 语法损坏 | 对照 class 注解修复文本 |
| B-05 | [InvoiceWriter:71](<E:/work/gxzd/invoiceservices/gx-invoice-datasync/src/main/java/com/sgcc/ywzt/invoice/datasync/writer/InvoiceWriter.java:71>) 附近日志和 if 表达式交叉拼接 | 不只是缺依赖，Writer 关键请求处理段已损坏 | 对照字节码控制流或使用另一反编译器恢复该方法 |
| B-06 | [thirdsrv AsyncEventListener:36](<E:/work/gxzd/invoiceservices/gx-invoice-thirdsrv/src/main/java/com/sgcc/ywzt/invoice/third/infrastructure/event/listener/AsyncEventListener.java:36>) 导入被拆为 `S tringTemplateParser`，132 行残留 `v v` | 明确 Java 语法损坏 | 恢复导入和邮件模板方法，不借机改协议 |
| B-07 | [MakeInvoiceController:67](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/controller/MakeInvoiceController.java:67>) 调用 `getInvoifapiadsceList`，本地实现为 `fagetInvoiceList` | 方法名不一致；真正的 API 方法需由私有接口佐证 | 先恢复 gx-invoice-center-api，核对实际方法签名 |
| B-08 | `OrderApplyRecordDto` 继承 BaseOrderApplyRecordDto，但本地未找到该 Base 类；MakeOutInvoiceDto、OrderCompleteDto、多个 Q* 等也未在目录发现 | 既有代码生成缺口，也可能存在打包版本不一致或私有类缺口 | 分别核对 annotation processor、generated-sources、依赖 JAR；不要统一手写空壳类 |
| B-09 | 业务父 POM 坐标为 com.sgcc.ywzt，本地 pom-parent 是 com.sinogale；两个框架子模块 [sz-codegen POM:9](<E:/work/gxzd/invoiceservices/pom-parent/sz-codegen/pom.xml:9>) 和 sz-commons 的 relativePath 指向不存在的嵌套位置 | 本地 SZ 框架不是业务旧 GX 父 POM 的直接替代，且自身父路径另有问题 | 固定原坐标版本或建设明确的兼容适配，分开验证框架与业务 |

本地框架修订 `5b333d5` 的 Java/Spring 版本可静态确认，但业务服务的有效 Maven 依赖树尚未解析。不能宣称已完成依赖兼容、构建恢复或测试通过。

## 需要优先核对的运行语义

### R-01：异常被确认为消费成功

[HandleInvoiceCenterListener:54](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/HandleInvoiceCenterListener.java:54>) 捕获全部异常后返回 CommitMessage；[HandleInvoiceResultListener:103](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/HandleInvoiceResultListener.java:103>) 也如此，且找不到申请记录直接提交消息。结果是这些失败不会单靠该消费者返回值触发重投。

[SendMqService](<E:/work/gxzd/invoiceservices/gx-invoice-job/src/main/java/com/sgcc/ywzt/invoice/job/infrastructure/config/mq/SendMqService.java>) 捕获发送异常后继续返回字符串；下载状态更新、信息保存和 MQ 发送又分属异步订阅者。如果下载记录已标记完成而 MQ 失败，能否补发必须查额外补偿机制。现有 ReApplyInvoiceStatisticJob 只证明存在部分第三方请求重试，不能用它证明所有消息失败均被覆盖。

建议验证：分别模拟提交异常、结果库写入失败、找不到申请、MQ 发送失败，检查持久化记录、消费重试和人工干预入口。

### R-02：批量开票锁只覆盖首个登记流水

[MakeOutInvoiceHsfServiceImpl:97](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/hsf/MakeOutInvoiceHsfServiceImpl.java:97>) 的申请/预览使用 flowNoList 第一个元素做锁键；两个请求如 `[A,B]` 与 `[B,A]` 会取得不同锁，仍共享相同订单。锁固定租约 60 秒，finally 无条件 unlock；长流程越过租约后的行为也要核对。

当前未核实旧 GX BaseJpaAggregate 的乐观锁、数据库唯一约束及保存异常传播，因此不能只根据这里认定并发一定重复，也不能认定已有锁足够。

### R-03：多订单分组与关联可能不一致

[InvoiceRecordDomainService:96](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/domainservice/InvoiceRecordDomainService.java:96>) 在循环前读取首笔登记，并对所有 flow 设置该笔交易号。后续订单如属于不同交易，内部 InvoiceRecord.orderNo 和重开统计可能引用首笔交易。

[MakeOutInvoiceEventProcessor:125](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/event/MakeOutInvoiceEventProcessor.java:125>) 每次生成新申请流水；创建服务可能复用已存在的发票记录，票项却仍在 160 行使用新 DTO 流水，而关联在 179 行使用保存记录的流水。需要验证合票时票项、主表、第三方订单号是否一致。

### R-04：预览有持久化副作用

预览保留订单未开状态，但保存了 PREVIEW 发票、票项与订单关联。再次预览和正式开票是否应复用、清理或隐藏这些记录，以及它们是否参与历史查询和重开统计，当前没有完整证据。建议用一笔订单连续预览两次再正式开票，检查记录与接口展示。

### R-05：路由优先级没有足够证据

路由选择顺序与注册顺序不同；默认路由命中后不继续，默认主体查询还有硬编码样例。树路由解析销方时未采用已匹配路由中的 invoiceOuCode。详见业务文档 SC-02。

不能按常见设计补写“用户路由优先、默认最后兜底”，应先拿到 gx-order-commons 的实际实现与配置例子。报告未复制样例账户、电话等数值。

### R-06：取消条件的布尔语义

[InvoiceRecord.cancelInvoice:244](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceRecord.java:244>) 当前是：当“状态不是 WAITING 且票种不是 SPECIAL”时才拒绝。这意味着只从该实体方法看，WAITING 的非专票以及非 WAITING 的专票都可能通过。外层第三方删除结果还会进一步限制实际执行。

若业务要求“必须同时为待开且专票”，该表达式与要求不同；但正式规则须由业务或原版本确认，不能在分析阶段直接修改。

### R-07：票种必填检查比较类型不一致

[NameCheckFilter](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/domainservice/filters/NameCheckFilter.java>) 用 `Objects.equals(InvoiceType.SPECIAL_INVOICE, request.getInvoiceType())` 判断专票；本地 MakeOutInvoiceModel.invoiceType 声明为 Integer。按该文本，枚举与 Integer 不相等，税号必填检查的专票分支不会命中。外部 DTO 的校验可能另有限制，但不能据此忽略本地逻辑。

### R-08：红票到重开的事件顺序

[HandleInvoiceResultListener](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/HandleInvoiceResultListener.java:62>) 的红票分支先触发 realDoReopen，再创建 DISCARD 成功结果；后者由 [InvoiceResultEventProcessor](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/event/InvoiceResultEventProcessor.java>) 将订单登记重置为 NOT_MAKE_OUT。若前面已变 REMAKING，后面可能覆盖或触发状态错误。需要结合真实 GX 领域事件发布时机验证。

### R-09：分票限额未展示单笔超限保护

[FacadeServiceImpl.getIndex](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/facade/FacadeServiceImpl.java>) 整笔金额装箱；新票剩余额度直接设置 `max-amount`，当前方法没有单笔超过 max 的拒绝或继续拆分。需要验证其他入口是否校验，以及实际业务是否允许这种订单。

### R-10：重复登记是先查后建

重复检查按 tradeFlowNo+tradeTypeCode 查询，然后另行创建。它没有单独证明数据库并发唯一性；同时 bizSystemCode 未纳入该查询。应核对 DDL 唯一索引、号段规则、上游幂等约定和分布式锁键范围。

### R-11：专票审核按批次发消息

审核某张票后发的是 applyBatchNo，消费方按批次获取所有发票且该方法未检查逐票 auditStatus。相同批次多专票分别审核时，可能影响尚未审核或已经提交的票。需以原系统审核操作和同批数据验证，当前不认定已发生越审或重复开票。

### R-12：CDC 状态比较和数据一致性

[MessageHandler:98](<E:/work/gxzd/invoiceservices/gx-invoice-datasync/src/main/java/com/sgcc/ywzt/invoice/datasync/kafka/handlers/MessageHandler.java:98>) 等处使用 Integer 与 Integer 的 `==`/`!=` 比较；它在 Java 中比较对象引用，当前代码 3 常因缓存而表现正常，但不能把这种写法当作稳健的值比较。`beforeOrder` 又依赖 Canal old 中出现哪些列，以及 and/or 的具体分组。应提供一条真实 UPDATE 消息确认条件。

登记 MySQL 与 ES 分属不同写入；登记服务吞掉 ES 写异常，后续 ES 状态更新也多处只记录日志。因此订单登记成功后查询投影可能尚不存在或滞后，需要核对重建/补偿入口。

## 其他维护线索

- web 的 RepeatSubmit 通过用户名、方法名和选定参数的 MD5 生成 bucket，且使用公共 submitLock 保护短窗口检查；防重 Advisor 切点实际绑定 AdminAudit，而非所有 RepeatSubmit 注解。需结合具体方法注解判断覆盖范围。
- AuditLogInterceptor 在 invocation.proceed 之前就记录结束时间、耗时并保存审计，当前 duration 不能表示真实业务耗时。
- 下载任务的专票 cron 为 `0 * 0/6 * * ?`，会在指定小时的每一分钟运行，建议先确认这是否原意。
- 内部公共 makeOutRedInvoice 当前直接返回失败，但有内部冲红链，不应将该端点与内部冲红能力混为一谈。
- 用户路由实体存在审核通过/驳回行为，但本地 web/center Controller 主要暴露新增、更新、启停、查询；完整审核入口归属尚未确认。
- 源码中的 HSF 泛化入口、SecurityJudge 等接口是否可被外部访问，依赖部署路由和安全配置；仅从 Controller 注解不能确定其生产暴露范围。

## 按依赖顺序恢复

1. 固定每个服务原始 JAR 的版本和 SHA-256，收集 pom.properties、嵌入 POM、启动脚本及同版本私有依赖，避免混用多个时期的类。
2. 补齐旧 GX 父 POM、API/client/order-commons/starter；SZ 框架先作为能力参考，迁移另行决策。
3. 修复 POM 和确定的 Java 文本损坏，再恢复 annotation processor、MapStruct、Lombok、QueryDSL；生成代码先在隔离位置验证，避免覆盖已恢复源码。
4. 取得 DDL 和脱敏的真实请求、CDC/MQ 载荷、金税受理/下载样例，确认流水号、状态码及唯一约束。
5. 以电子普票单订单场景建立离线桩验证：登记、预览、提交受理、下载完成、重复消息、查询和邮件。
6. 扩展到多订单合票、专票审核、取消、冲红重开，再验证超时占位费和历史迁移。

以上是后续工作建议，本轮没有自动实施构建修复、重构或迁移。

## 本轮核验记录

- 已递归扫描 898 个 Java 文件并记录 SHA-256；核对 10 个顶层 POM 的 XML 可读性、父坐标和直接依赖。
- 已人工追踪登记、金额/主体、预览/开票、专票审核、第三方提交、下载结果、重开和主要自动接入路径。
- 已生成 252 条 Controller 映射、30 个实体映射、291 个本类字段和 62 条触发记录的定位索引；其口径见清单说明。
- 未执行 Maven、应用启动或数据库验证；没有运行成功的声明。
- 字段 SQL 类型、基类物理列、数据库唯一/外键、真实部署配置、完整接口契约与全量异常补偿仍待补证。
