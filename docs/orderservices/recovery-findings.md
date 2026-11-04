# 源码缺损与恢复建议

本轮仅分析与生成文档，没有修改订单源工程，也没有实施构建修复、重构或迁移。确定的文本问题不等于生产 JAR 存在同样缺陷；应优先回到同版本字节码和 POM 补证。

## 直接影响构建或装配的问题

| 编号 | 当前观察 | 影响与建议 |
| --- | --- | --- |
| B-01 | gateway 的若干构造器写成参数自赋值，如 `filterChain = filterChain`，未写 `this.filterChain` | final 成员未初始化、依赖没有注入；应按字节码恢复，不是业务重构 |
| B-02 | ProducerServer 的 LoggerFactory 调用包含 `(Class) class` 等损坏文本 | 明确 Java 语法问题 |
| B-03 | OrderCoreServiceImpl 的 jcjc 分支存在不配对括号 | 当前不能直接编译 |
| B-04 | qfjs 文件声明 com.sgcc.syncsrv，但许多 import、Logger 类型、Mapper namespace 和 POM mainClass 仍指 com.bjgxzd.sync | 存在包迁移未完成或恢复版本混合，不能只做全局替换 |
| B-05 | qfjs 某些 Service 中日志字符串缺引号；多处 lambda 将外部 final 变量在内部赋值、或使用未初始化捕获变量 | 需恢复原方法控制流；不是补齐依赖就能解决 |
| B-06 | gx-order-job POM 只有 Boot 基础与测试依赖，声明 Java 11/Boot 2.6.2；源码使用 HSF、MyBatis-Plus、ElasticJob、GX 等 | POM 与恢复源码明显不匹配；需从原 JAR 的 META-INF/maven 恢复实际构建信息 |
| B-07 | coresrv HsfConfig 引用 hsf-provider-beans.xml、hsf-consumer-beans.xml，但本地对应资源缺失 | 正式 HSF 暴露和消费目标无法仅据类实现还原 |
| B-08 | 两份 init.sql 均为 0 字节；qfjs 多个 Mapper XML 只有 namespace，无显式 CRUD | 无法据这些文件恢复完整 DDL；MyBatis-Plus 通用 CRUD 和 Java SQL 注解仍需纳入分析 |
| B-09 | 新旧 API 依赖版本不统一，旧 GX 父 POM 和多个私有接口不在本目录 | 需要同一部署批次的 JAR/API/starter，不能直接用 SZ 框架替代旧 GX |

证据：[鉴权 Provider 构造器](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/provider/stategrid/StateGridPreAuthProvider.java>)、[ProducerServer](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/mq/ProducerServer.java>)、[核心入口](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/hsf/OrderCoreServiceImpl.java>)、[qfjs 订单服务](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/service/impl/OrdOrderConsumeServiceImpl.java>)、[Job POM](<E:/work/gxzd/orderservices/gx-order-job/pom.xml>)。

与前一轮发票工程不同，订单目录已经有大量 Base*、Q* 和 MapStruct 实现。缺符号时需先区分包名错配、外部 API、生成源和混合版本，不能概括为“全部缺生成代码”，更不应通过批量手写空类掩盖问题。

## 优先核对的运行语义

### R-01：并发防重检查在加锁前

扫码等上送入口重复检查成功标记，但检查发生在 lock.lock 之前。两个同交易请求均未看到标记时，第二个可等待锁后继续处理；当前片段没有在获得锁后再次确认。后续数据库状态及重复过滤器可能再阻断，因此需验证实际幂等边界，而不能只因存在锁就认定完整防重。

此外，成功标记通常在 Provider 返回后设置，但保存失败可能已转异步补偿；需要明确该标记代表“接收处理完成”还是“业务数据全部可靠提交”。

### R-02：补偿消息与内部吞异常

SyncUtil 保存失败会调用 sendSyncSrvMq；OrderSyncMessageListener 再次调用 SyncUtil，只有抛异常才返回 ReconsumeLater。若内部方法捕获失败并另发消息后正常返回，外层会确认消费。应检查补偿发送失败、重复补偿和主表/明细部分成功是否仍有恢复途径。

其他 Producer 也存在 catch 后只记录日志的行为，例如 gateway 发送预下单通知，以及两个 sync 推送清分消息。需要区分“日志写了发送成功”和真实 SendResult。

### R-03：保存入口事务不能覆盖异步更新

qfjs.savePayOnlineContext 标记事务，但把主表更新、优惠、欠款、错误等若干动作发送给 AsyncEventBus；当前调用返回时不证明这些动作均已完成。部分同步操作也捕获异常后继续。

建议先验证一笔套餐部分抵扣+余额支付订单，逐表核对主订单、计量、优惠、欠款和预授权，不只看接口返回 true。

### R-04：计费校验只构造异常，没有抛出

IotOrderCalculaterFilter 的 checkParameters 和过程记录为空分支存在 `new BusinessException(...)` 而无 throw。按当前文本，后续可能继续访问空数据或 list.get(0)。需对照原始 JAR 确认，同时核对参数检查中的峰时字段是否与计算使用字段一致。

### R-05：支付明细累计值没有传回调用方

ReceiptPayUpdateOrderMqListener.updateOrderSuccess 将 realPayAmount 初始化为 BigDecimal.ZERO，传给 convertECardOrderDiscountsDetail；后者只给自己的参数重新赋值，未返回累计结果。调用方最后仍将原值写入 RcardPayAmount。按当前文本，e卡金额累计可能丢失，这会影响订单金额与下游开票支付项核对。

### R-06：占位费事件顺序和去重

占位费依赖 Redis 保存的插枪时间，期限一天。缺缓存、多个用户、特定订单类型等分支直接确认消息。延迟、补发、乱序或重复拔枪时，是否能避免漏单/重复单，需要数据库唯一约束及实际消息样例确认。

写原充电关联、创建占位费订单、删除缓存没有在监听方法中展示统一的事务/并发控制。原关联写成功而建单失败后的重投行为也需测试。

### R-07：占位费模型标识与有效期

DrawTheGunMessageListener.getOverTimeFeeModelVo 按站点取得 StationFeeModelVo 后，调用 findByIdAndStatus 时传的是该 VO 的 id；费用计算方法则使用实体的 feeModelId。两者是否真的等价，需核对 Mapper 和原接口，不能按字段名直接修复。

模型有效期检查用当前处理时间，插拔枪载荷另有事件时间。历史补发或延迟消费时应采用哪一个时间，是需要确认的业务规则。

### R-08：零元占位费状态与通知不一致

OverTimeOrder.init 对 realAmount<=0 直接设 ORDER_COMPLETE，但创建事件处理器构建消息时固定传 WAIT_PAY。按当前代码，数据库已完成与发给 App 的待支付状态可能不一致。

支付回执又直接调用 orderComplete，而聚合 complete 没有显式前置状态守卫；重复回执的明细和完成通知幂等性需验证，不能用“配置了状态机”替代验证。

### R-09：超时任务默认参数与解析器不匹配

ElasticJobConfiguration 中 jobParameter 使用 `startTime + "," + endTime`，Job.execute 却用 JSON.parseObject 解析 JobParameter。若实际运行采用该默认字符串，会与 JSON 对象契约冲突。生产注册中心是否覆盖参数、任务是否已执行，需补证。

### R-10：批量 ES 写入及清分发送失败传播

gx-data-syncsrv 的 batchSave 调用 bulk 后未见逐项失败检查，IOException 只记录日志；cloud sync 的 sendMq(Long) 捕获异常后仍返回 true。监控上的调用完成不等于每条投影或清分消息已成功处理。

### R-11：新旧状态链没有证明已经收敛

存在新 EchargeOrder 聚合、process*PreAuthSuccess、OrderDomainService 和事务事件，同时正式 ProviderConfig 大量选择 Old* 过滤器并经 qfjs 操作旧表。需要按实际 HSF 暴露与调用追踪确认哪条链启用，避免修复了旁路代码却误认为修复生产主链。

## 恢复顺序建议

1. 收集同一部署批次的服务 JAR、私有 API/starter、嵌入 POM、启动类与 HSF XML，记录版本和哈希。
2. 先修复构造器、括号、引号、lambda 和包名等确定的恢复文本问题；保持外部协议及状态码。
3. 恢复真实构建和代码生成配置，再验证最小模块编译；不要同步升级框架和业务。
4. 取得脱敏 DDL、一次扫码鉴权/结束上送/支付回执和插拔枪样例，确定唯一键、金额及状态规则。
5. 先验证正常扫码单，再扩展套餐部分抵扣、余额失败待付、重复上送、启动失败、自动补扣；占位费单独验证。

这些是后续建议，本轮未自动实施。当前没有需要用户决定才能完成本轮梳理的阻塞；原始 JAR、DDL 和运行样例是进一步恢复/验证阶段的补证资料。

证据导航：[同步保存](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/infrastructure/util/SyncUtil.java>)、[计费校验](<E:/work/gxzd/orderservices/gx-bill-calculatesrv/src/main/java/com/bjgxzd/calculate/filter/IotOrderCalculaterFilter.java>)、[支付回执](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/mq/ReceiptPayUpdateOrderMqListener.java>)、[占位费创建通知](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/domain/overtimeorder/event/OverTimeOrderProcessor.java>)、[定时任务参数](<E:/work/gxzd/orderservices/gx-order-job/src/main/java/com/sgcc/ywzt/job/job/jobs/ElasticJobConfiguration.java>)。
