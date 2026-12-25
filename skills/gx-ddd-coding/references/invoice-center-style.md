# 发票中心代码风格

发票中心样例以 `gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice` 为根。为已有工程增补业务时从目标工程的同类实现取样。使用发票中心作为新模块的明确模板时，按下列布局定位代码。

| 代码职责 | 样例位置和命名 |
| --- | --- |
| 登记根、可开项目、登记状态 | `domain.applyrecord` 下的 `OrderApplyRecord`、`OrderApplyInvoiceItem`、`MakeOutStatus`，登记状态转换器位于 `converter` |
| 发票、审核、结果、冲红、预览 | `domain.invoicerecord` 下按业务对象命名，`InvoiceType`、`InvoiceStatus` 与转换器各有单独文件 |
| 请求绑定 | `domain.request`，按请求身份及关联职责建模 |
| 多步业务编排 | 各业务包的 `domainservice`，如 `OrderApplyRecordDomainService`、`InvoiceRecordDomainService` |
| 实体行为与持久化服务 | 各业务包的 `application`，如 `IInvoiceRecordService`、`InvoiceRecordServiceImpl` |
| 持久化、数据模型、传输与展示 | 归属业务包的 `repository`、`model`、`dto`、`vo`。查询、更新与转换有同类职责时沿用 `query`、`updater`、`mapper` |
| 本地业务事件 | 归属对象的 `event`，使用业务名加 `Event`、`EventProcessor` |
| 基础设施协作 | 按实际职责归入 `infrastructure.facade`、`infrastructure.mq`、`infrastructure.constants` 或 `infrastructure.utils` |

类和方法使用业务词汇，如 `handleOrderApply`、`previewInvoice`、`getPreviewInvoice`、`auditPass`。构造器注入使用 `private final` 依赖。纯赋值构造器按同类样例采用 `@AllArgsConstructor`，需设置事务模板等行为时使用显式构造器。JPA 代码采用独立实体、定向 Repository 查询和 ID 关联，保持样例的实体及表命名。

落地前至少核对同一条路径上的实体、领域服务、域内应用服务、Repository 及事件处理器。对每个新增类记录同类文件或职责依据。业务编排、事务边界和持久化职责必须能从目录及方法名直接定位。优先复用真实框架的基类、注解和处理器，依赖包名与版本按项目 POM 确定。反编译输出中的导入、括号、合成代码和类型转换需回到可编译 Java 风格。样例使用的创建和更新链若会吞保存异常，强一致路径采用能够传播失败的 Repository 保存调用，并用回滚测试验证。

本机可核对 `E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice` 中的 `domain/applyrecord/domainservice/OrderApplyRecordDomainService.java`、`domain/applyrecord/application/OrderApplyRecordServiceImpl.java`、`domain/invoicerecord/application/InvoiceRecordServiceImpl.java` 和 `domain/invoicerecord/event/InvoiceRecordEventProcessor.java`。样例路径不可用时以用户提供的等价源码为依据，记录已核对的范围。
