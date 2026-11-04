# 业务主链与状态

以下是当前反编译源码中的行为观察，尚未经过运行或业务验收。阅读时要区分鉴权、充电、结束上送、支付、清分五个阶段；返回上送成功不一定表示已经支付。

## 1. 充电前鉴权与预下单

主要入口是 `OrderGatewayServiceImpl` 的扫码、账号在线、即插即充、物联、后付费、撮合和反向互联互通等方法。它根据请求选择 PreAuthProvider，转换为 StandardPreAuthModel，再运行对应过滤链。

以国网扫码为例，配置中的实际链条为：

```text
冻结金额检查
  → 用户鉴权
  → 订单资格检查
  → 桩站信息
  → 特殊站点、企业充电资格
  → 超时占位费相关检查
  → 企业后付费、待支付订单检查
  → 预下单
  → 套餐冻结
  → 账户冻结
  → 套餐解冻处理
  → 更新冻结结果
```

过滤器可以提前结束或抛出异常，不能把所有节点都理解为每次必定执行。特别是免费用户、企业后付费、套餐和普通余额用户各有分支。

`PrePaymentOrderFilter` 通过 `BaseHsfOrderTunnel → ISyncService.saveOrUpdateOrderConsume` 保存预订单；qfjs 的 SyncServiceImpl 写入旧模型 OrdOrderConsume，并在新建时补充 OrdPreAuthRecord。预订单状态为 10，记录交易流水、用户、桩枪、渠道、请求冻结金额等。

Provider 在链条返回后发送预下单 MQ、缓存用户资料，并返回订单 ID、余额、冻结金额等。设备实际启动依赖外部设施/前置服务；本地鉴权成功不能单独证明已经开始充电。

证据：[鉴权入口](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/service/OrderGatewayServiceImpl.java>)、[鉴权链配置](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/config/StateGridPreAuthProviderConfig.java>)、[预下单过滤器](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/filter/order/PrePaymentOrderFilter.java>)。

## 2. 充电过程与分时计费

计费服务入口为 `CalculateOrderServiceImpl`：

| 方法 | 当前职责 |
| --- | --- |
| saveOrderProcess | 保存过程数据，并调用 qfjs.saveChargingProcessNew 同步过程资料 |
| calculateOrderInfo | 转换请求，经 CalculaterProviderManager 选择计费 Provider |
| findByTradeFlowNo | 按交易流水读取过程记录 |

`IotOrderCalculaterFilter` 从本地缓存或过程表找到交易对应的电费模型、服务费模型；模型来自 qfjs，另使用 Redis 缓存。按尖、峰、平、谷四个时段分别计算：

```text
分时电费 = 对应电费单价 × 对应时段电量
分时服务费 = 对应服务费单价 × 对应时段电量
总电费 = 四时段电费合计
总服务费 = 四时段服务费合计
总金额 = 总电费 + 总服务费
```

当前计算方法中单项乘法保留 4 位小数，电费和服务费分别汇总后保留 2 位，舍入参数为 HALF_UP 对应的数值 4。此处是源码行为，不代表所有渠道、所有优惠后的最终结算口径。

证据：[计费服务](<E:/work/gxzd/orderservices/gx-bill-calculatesrv/src/main/java/com/bjgxzd/calculate/service/CalculateOrderServiceImpl.java>)、[分时计算](<E:/work/gxzd/orderservices/gx-bill-calculatesrv/src/main/java/com/bjgxzd/calculate/filter/IotOrderCalculaterFilter.java>)。

## 3. 充电结束上送与扣款

主要入口是 `OrderCoreServiceImpl` 的 qrCodePayOnline、accountPayOnline、jcjcPayOnline、iotPayOnline、cardPayOnline、iotJcjcPayOnline、iotCuoHeOnline 和 reverseHlhlPayOnline。

以扫码上送为例：

1. 验证请求，按交易流水检查 Redis 上送成功标记，并取得分布式锁。
2. 查询预授权记录，按普通预付费、后付费或旧兼容路径选择 Provider。
3. 转换成 PayOnlineContext，保存原上送参数。
4. 执行渠道对应结算过滤链，调用套餐、支付、优惠、代付等外部服务。
5. 组装订单主表、计量、优惠、欠款等上下文，经 qfjs 保存；部分失败转补偿 MQ。
6. 正常返回后设置上送成功标记，返回相应渠道的应答。

扫码普通链在 `ProviderConfig.qrCodeProvider` 中按以下方向执行；某节点处理完成后可能不再调用后续链：

| 顺序 | 过滤器职责 | 可观察行为 |
| --- | --- | --- |
| 1 | 重复/无鉴权检查 | 未找到预订单或订单不再为新建时保存黑交易线索，并以 ReturnSuccessException 退出 |
| 2 | 零元订单 | 解冻相关套餐/账户，保存零元结果 |
| 3 | 大额订单 | 非卡订单超过配置阈值时，当前实现将金额改为冻结金额并记录异常说明 |
| 4 | 互联互通、宝马渠道 | 特殊渠道处理 |
| 5 | 代付去重与代付 | 按代付身份处理支付及关联 |
| 6 | 套餐 | 全额抵扣或剩余部分扣款；失败可能形成待支付记录 |
| 7 | 企业后付费 | 企业结算分支 |
| 8 | 农行优惠 | 特定优惠处理 |
| 9 | 余额支付 | 成功保存扣款结果，无结果时保存欠款/待支付上下文 |

账号、卡、即插即充和物联撮合使用不同的 Provider 及过滤器组合，不能将扫码链无差别套用。清分结算和支付平台的内部规则不在这些本地适配类中。

**一个重要语义：**OldOrderDuplicateFilter 对无鉴权和重复上送抛 ReturnSuccessException，入口捕获后仍返回成功响应。因此设备“收到成功应答”可能只是避免重传，不是又成功扣了一次款，也不证明业务数据完整处理。

证据：[上送入口](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/hsf/OrderCoreServiceImpl.java>)、[渠道链配置](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/infrastructure/config/ProviderConfig.java>)、[重复上送分支](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/domain/filter/general/OldOrderDuplicateFilter.java>)。

## 4. 结算数据保存与支付回执

`SyncUtil.simpleSavePayOnlineContext` 将不同处理结果装入 PayOnlineContextItem，调用 qfjs 的 savePayOnlineContext。它包含订单主数据、计量明细、优惠明细、欠款、代付、错误、预授权等内容。

qfjs 保存方法有 `@Transactional`，但其中主表更新、优惠、欠款等若干操作会发布到 Guava AsyncEventBus，其他操作则在当前调用中执行或捕获异常。因此不能把这个入口解释成“所有关联表都已在同一事务中提交”。

核心侧调用保存失败时，会尝试发送同步补偿 MQ；`OrderSyncMessageListener` 消费后再次调用保存路径。是否可靠补偿还取决于内部是否继续吞异常、补偿消息是否发送成功、以及重复数据如何处理。

支付结果 MQ 由 `ReceiptPayUpdateOrderMqListener` 处理：

| 输入/原状态 | 当前行为 |
| --- | --- |
| 找不到订单 | 返回 CommitMessage |
| 支付失败 | 更新预授权支付失败标记 |
| 支付成功，原订单为 70 待支付 | 改为 20 已确认，并更新支付时间、payId、欠款资料 |
| 支付成功，原订单为 41 异常待支付 | 改为 40 异常已支付 |
| 保存/后续发送抛异常 | 外层指定代码段返回 ReconsumeLater |

回执还解析平台支付明细和第三方支付明细，形成电子钱包、e卡、营销等支付与优惠数据。不能只保存“已支付”状态而丢掉这部分，它会影响后续金额核对和发票资格。

证据：[核心保存及补偿](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/infrastructure/util/SyncUtil.java>)、[qfjs 保存入口](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java>)、[异步事件装配](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/config/EventBusConfig.java>)、[支付回执](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/mq/ReceiptPayUpdateOrderMqListener.java>)。

## 5. 启动失败、超时解冻与自动补扣

| 入口 | 触发与行为 |
| --- | --- |
| StakeStartFailedMessageListener | 消费前置启动失败相关消息，按渠道和消息字段决定取消预订单，并尝试解冻套餐、账户；解冻失败保存错误处理记录 |
| UnFreezeJob | 查询超出时间窗口、仍新建且有冻结资金的旧订单，经解冻链处理套餐、账户和订单更新 |
| OrderAutoPayJob | 查询待付欠款订单，经主表资格、优惠、渠道和支付链尝试补扣 |

当前任务默认 cron 均为 `0 0 0 * * ?`，即按服务运行时区每日零点触发；代码用 72 小时作为解冻查询窗口参数、24 小时作为补扣查询窗口参数，实际范围还受 JobParameter 和 GetDateTimeUtil 控制。生产 ZooKeeper 配置可能另有覆盖，不能将源码默认值当作生产运行承诺。

旧表解冻查询还含状态 10、冻结额大于 0、开票标志排除、支付 ID 或套餐标志等条件。自动扣款查询对 order_channel、order_consume_type 有排除，进入处理链又核对主表状态和 isIssue。因此“过了 24/72 小时就一定补扣/解冻”并不是已确认规则。

证据：[启动失败处理](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/mq/StakeStartFailedMessageListener.java>)、[任务配置](<E:/work/gxzd/orderservices/gx-order-job/src/main/java/com/sgcc/ywzt/job/job/jobs/ElasticJobConfiguration.java>)、[自动扣款链](<E:/work/gxzd/orderservices/gx-order-job/src/main/java/com/sgcc/ywzt/job/infrastructure/config/ProviderConfig.java>)。

## 6. 超时占位费：独立业务链

该链主要在 gx-new-order；管理端 gx-new-order-web 提供站点、费用模型、启停及订单查询，通过 HSF 调用后端。

```text
站点配置计费模型和规则
  → 插枪 MQ：检查模型及有效期，缓存桩枪时间（一天）
  → 拔枪 MQ：查询该桩枪时间段内充电订单
  → 检查用户、订单类型、站点和占用时长
  → 计算原价、规则后金额及计算说明
  → 保存占位费订单和原充电订单关联
  → 发布订单通知
  → 支付成功 MQ：补充支付明细，完成订单并通知
```

WorkStatus 的源码名称容易误导：DRAW_THE_GUN=11 实际中文为“已插枪”，PUT_THE_GUN=12 为“已拔枪”；13、14 分别是补发插枪、拔枪。应按协议码和分支确认，不能只翻译英文符号。

当前拔枪处理不生成占位费的主要分支包括：没有缓存、没有相关充电订单、涉及多个用户、存在卡充电（162）或账号在线（160）、企业用户、未匹配必要站点模型，以及计算时长不大于 0。部分分支直接确认消费，重试和补发行为需要另验。

时长口径来自 CommonUtil：单笔订单用充电结束到拔枪的分钟数；多笔订单用插拔枪总分钟数减去各充电段分钟数及首次充电前分钟数。当前使用 Duration.toMinutes，重叠时间、跨日、乱序和不足一分钟等边界未做运行验证。

费用模型按站点绑定，原金额为占用分钟数×价格；按规则 order 排序组合装饰器，支持金额上限 LIMIT、减免时间 REDUCE_TIME、免费次数 REDUCE_TIMES。免费次数查询按用户和站点统计历史 CONFIG_FREE 订单，不能据此推定按天或按月重置。

`OverTimeOrder.init` 在实付金额不大于 0 时设为完成，否则设为待支付；支付回执匹配交易流水+userId，成功后保存 paidTime、payId、realAmount、payList 并调用 orderComplete。

源码也存在 Spring StateMachine 的 WAIT_PAY → ORDER_COMPLETE 配置，但可见支付回执直接调用应用服务和聚合完成方法。尚不能认定所有状态变化都受状态机统一守卫。

证据：[插拔枪监听](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/infrastructure/mq/DrawTheGunMessageListener.java>)、[时长算法](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/infrastructure/util/CommonUtil.java>)、[费用编排](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/infrastructure/facade/OrderFacadeServiceImpl.java>)、[占位费订单](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/domain/overtimeorder/OverTimeOrder.java>)。

## 7. 查询、社会桩与清分数据出口

- gx-data-syncsrv：从旧订单及关联资料构造 BigEsOrderModel，批量或按订单 ID 写 ES `orderconsume`；增量更新还可能推送清分 MQ。
- gx-cloud-qfjs-datasync：组装订单、计量和优惠消息，经 MQ 推给下游清分服务。代码要求主要数据存在、订单状态为 20 且 finClearingId 为空等条件。
- 两个同步模块的 OrderChangeListener 都消费 tag=ord_order_consume 的 ID 列表；它们不是直接接收完整 Canal 行变更报文的同一实现。
- gx-orderapi：HTTP `/hsf/order/queryOrder`、`saveOrUpdateOrder`、`queryAllOrder` 面向代运营社会桩/互联互通订单，保存 society_pile_hlht_order 并处理消息出口。路径包含 hsf 不代表该 Controller 本身就是 HSF provider。

## 状态对照

| 充电订单状态 | 代码 | 备注 |
| --- | --- | --- |
| 新建 | 10 | 预订单主要初态 |
| 已确认 | 20 | 正常支付完成的常见状态；不是“开始充电” |
| 已取消 | 30 | 取消/解冻等路径 |
| 异常已支付 | 40 | 异常待支付回执成功等 |
| 异常待支付 | 41 | 异常订单待付款 |
| 异常支付中 | 42 | 枚举声明；具体入口需进一步钻取 |
| 废弃 | 50 | 保留源码中文含义 |
| 作废 | 60 | 与取消分开 |
| 待支付 | 70 | 欠款和后付费等 |
| 风控待支付 | 71 | 风控分支 |
| 充电完成未上送 | 15 | 与支付完成不同 |
| 上送未对账 | 25 | 与清分完成不同 |
| 支付中 | 22 | 支付过程状态 |
| 充电中 | 3 | 与新建、结束分开 |

上述为 coresrv.OrderConsumeState 枚举。占位费另一套枚举仅列 INIT_STATE=10、WAIT_PAY=70、ORDER_COMPLETE=20；相同数字不能证明两类订单规则一致。

## 后续最有价值的验证例子

1. 同一交易重复鉴权和重复上送时，明确预订单、黑交易、支付调用与应答是否符合原契约。
2. 单笔扫码订单分别走零元、套餐全抵、部分抵扣+余额、余额失败待付，核对主表与明细金额。
3. 支付回执重复或乱序到达时，不重复优惠记录、完成通知和扣款结果。
4. 启动失败与超时任务同时触发时，账户/套餐不被错误重复解冻。
5. 单笔、多笔充电段以及乱序插拔枪消息下，占位分钟和规则金额可判定。
6. 零元占位费订单的数据库状态和发送通知状态一致。

这些是从代码观察提出的测试候选，本轮没有编写或执行测试。
