# 数据模型与组件

以下描述当前源码的实体、访问关系与组件用途。数据库实例、schema、真实列类型/索引/外键、部署配置和有效依赖版本尚未核验。两份 init.sql 为空，不能据实体字段推造完整 DDL。

## 先区分三层数据

| 层次 | 典型对象 | 当前作用 |
| --- | --- | --- |
| 旧业务数据 | OrdOrderConsume、OrdOrderMeaDetail、OrdPreAuthRecord 等 | gateway 预下单、coresrv Old* 结算链、qfjs 和 Job 实际使用的大量旧数据 |
| 新 JPA 模型 | EchargeOrder、FeeItem、OrderFreeze、OverTimeOrder 等 | 新充电聚合及占位费模型；有些入口存在，但是否全面启用需补证 |
| 投影/集成消息 | BigEsOrderModel、MqOrderConsumeBody、各支付回执 | 查询、清分、订单通知，不等同于另一个主订单源 |

最容易混淆的是 `or_echarge_order` 和 `ord_order_consume`：前者有本地 JPA 聚合创建入口；后者是主鉴权、旧结算和清分同步大量访问的旧表。当前没有证据证明已完成从后者向前者的整体切换。

## 主要标识和金额

| 字段 | 含义与注意点 |
| --- | --- |
| tradeFlowNo | 交易流水，跨鉴权、上送、支付、明细、清分同步的关键关联；不能未经 DDL 核对就认定全局唯一 |
| id / orderId | 数据库或外部订单 ID；多个模型有 Integer/Long 差异，不能混用 |
| thirdTradeNo / thirdOrderNumber | 外部渠道流水，需和内部交易流水区分 |
| userId / replaceUserId | 交易用户、代付用户；各阶段权限和付款归属不同 |
| payId | 支付或冻结关联标识，不是业务订单号 |
| stakeNo + chargePort | 桩枪身份，关联鉴权、计量、插拔枪与占位缓存 |
| amount | 交易/原始金额，具体阶段可能被大额规则改写 |
| actAmount / realAmount | 结算或占位费实际金额，含义随上下文不同 |
| freezeAmount | 冻结资金或请求冻结资料，需要区分请求额、真实冻结额及返还额 |
| isIssue | 扣费、套餐、后付费等业务处理标志；不是简单布尔字段 |
| isInvoice / invoiceStatus | 开票状态，旧系统和新聚合表达不同，不能直接映射相同数字 |
| finClearingId / settleFlag | 清分或结算线索，与支付成功分开 |

## 20 个显式 JPA 表映射

字段详表见 [实体字段索引](<E:/ai-work/codebase-reverse/docs/orderservices/inventory/entity-fields.md>)。以下是责任说明，尚未验证物理外键。

| 模块 | 表 | 责任及关联 |
| --- | --- | --- |
| coresrv | or_echarge_order | 新充电订单聚合，交易、金额、渠道、用户、设施及状态 |
| coresrv | or_echarge_order_detail | 新订单计量详情，按 orderId/交易流水关联；含四时段电量和费用 |
| coresrv | or_echarge_order_freeze | 订单的账户/套餐冻结，请求额、真实额、返还额 |
| coresrv | or_echarge_fee_item | 电费/服务费费用项，金额、实付、计量与单位 |
| coresrv | or_echarge_deduct_detail | 费用项对应抵扣和支付清单 |
| coresrv | or_echarge_order_process | 充电过程快照、计量、设备状态及消息资料 |
| coresrv | or_echarge_order_exception | 订单异常、原因与审核状态 |
| coresrv | or_echarge_error_config | 异常描述与处理 bean 线索 |
| coresrv | or_echarge_lifecycle_log | 订单阶段、操作人及说明 |
| coresrv | or_card_trade_detail | 卡交易明细映射；恢复类内容有限，不推断完整结构 |
| coresrv | or_invoice_record | 开票操作人、操作类型、备注；不等于独立发票系统的 invoice_record |
| bill-calculatesrv | ord_order_charging_process | 计费侧过程数据和电费/服务费模型标识 |
| new-order | over_time_order | 超时占位费订单、金额、支付、原订单及计费快照 |
| new-order | over_time_origin_order | 占位费交易与原充电交易关联及起止时间 |
| new-order | ord_over_time_order_fee_item | 占位费用项、抵扣与计算说明 |
| new-order | over_time_fee_model | 价格、时间单位、规则列表、有效期与启停 |
| new-order | over_time_station | 站点白名单/管理资料及启用状态 |
| new-order | station_fee_model | stationNo 到 feeModelId 的绑定 |
| new-order | over_time_operation_record | 操作人、操作类型、关联记录及渠道 |
| orderapi | society_pile_hlht_order | 代运营社会桩/互联互通订单，含计量及异常资料 |

## 旧业务表与访问证据

旧数据访问大量使用 MyBatis-Plus 的实体/Mapper 和 QueryWrapper，也有 JDBC 显式 SQL。没有 @Table 不表示没有持久化。当前额外登记了无显式 @Table 的 entity 目录模型 53 个文件、1,909 个字段；其中包含不同模块的重复模型和普通对象，不作为已确认物理库表统计。

| 表或表族 | 用途 | 主要消费者 |
| --- | --- | --- |
| ord_order_consume | 旧订单主记录 | gateway/qfjs、coresrv、Job、两个 sync |
| ord_pre_auth_record | 预授权、后付费标记、原上送请求及支付状态 | qfjs、coresrv、Job |
| ord_order_mea_detail | 电量、计量和充电详细数据 | qfjs、coresrv、sync |
| ord_order_charging_process_new | qfjs 的过程数据模型候选；具体物理映射需核对 | SyncServiceImpl.saveChargingProcessNew、对应 Mapper |
| ord_order_post_paid | 欠款/待支付和补扣资料 | qfjs、coresrv、Job |
| ord_order_discounts_detail | 优惠、抵扣、支付来源明细 | qfjs、coresrv、Job、sync |
| ord_order_err | 异常订单资料 | qfjs、coresrv、sync |
| ord_divide_profit | 分润资料 | qfjs、Job |
| order_consume_extension | 订单扩展资料 | qfjs、core 物联链 |
| order_balance_error_handle / order_freeze_return | 错误处理及冻结返还模型候选 | qfjs、coresrv、Job；无显式 DDL，需核对实际命名 |
| ord_order_mea_black / ord_order_mea_grey_trade | 黑/灰交易模型候选 | 重复、未鉴权、卡交易等处理；物理表名需补证 |
| pc_model_rule / pc_model_stake_rel | 电费/服务费模型及桩模型绑定候选 | qfjs、计费、gateway；实际命名需核对 |
| cus_user、cus_corp、acct_account_base、card_card、pay_item | 客户、企业、账户与卡/支付资料 | 同步构造器及旧系统访问 |
| sys_org、sys_station、sys_stake、sys_operator | 组织与站桩资料 | qfjs、sync 等 |
| fin_invoice_record | 旧发票资料读取 | gx-data-syncsrv 的订单投影 |
| job_config | 批处理任务参数与进度资料 | 两个 sync 工程 |

其中显式 SQL 表名与按模型推导的候选已分别表述。主要 SQL 定位见 [Java SQL 候选](<E:/ai-work/codebase-reverse/docs/orderservices/inventory/sql-table-candidates.csv>)；21 处 SQL 注解见 [注解索引](<E:/ai-work/codebase-reverse/docs/orderservices/inventory/sql-annotations.csv>)。

## 主要数据关系

```text
旧订单 ord_order_consume
  ├─ tradeFlowNo → 预授权 / 计量 / 欠款 / 优惠 / 异常 / 扩展资料
  ├─ payId       → 外部支付或冻结记录
  ├─ 主表+关联表 → ES orderconsume 查询文档
  └─ 主表+计量+优惠 → 清分 MQ

新充电订单 or_echarge_order
  └─ orderId → 冻结 / 费用项 / 明细 / 异常
                 └─ feeItemId → 抵扣详情

占位费 over_time_order
  ├─ overTimeTradeNo → over_time_origin_order → 原充电交易
  ├─ stationNo → station_fee_model → over_time_fee_model
  └─ tradeFlowNo + userId → 支付回执匹配
```

这是字段/调用关系，不是数据库外键图；没有把不同库内同名 id 直接连接。

## 技术组件及边界

| 能力 | 当前可见实现 | 负责的事情 |
| --- | --- | --- |
| Java/Spring | 9 个 GX 工程声明 Java 8 编译；Job POM 声明 Java 11、Boot 2.6.2 | 版本不一致需还原有效 POM，不能直接整体升级或统一 |
| HSF | XML provider/consumer 与外部 API/client | 鉴权、订单上送、计费、旧数据服务及占位费接口 |
| JPA/QueryDSL | GX BaseJpaAggregate、BaseJpaService、Q* | 新模型与占位费实体保存和查询 |
| MyBatis-Plus | BaseMapper、ServiceImpl、QueryWrapper、SQL 注解 | qfjs 和 Job 的旧表访问 |
| 代码生成 | GX codegen、Lombok、MapStruct | 当前已有大量 Base*、Q* 和 MapperImpl 恢复源码，不能照搬发票系统的“生成类普遍缺失”结论 |
| Redis/Redisson | 锁、成功标记、用户/模型缓存、桩枪时间 | 上送防重、鉴权、计费、占位费关联 |
| ONS/RocketMQ | ProducerBean、ConsumerBean、MessageListener，部分 V2/V3 配置 | 预下单、结束通知、同步补偿、支付回执、启动失败、清分和占位费通知 |
| Guava EventBus | qfjs 使用 AsyncEventBus，10 线程及容量 100 的队列 | 若干主表/优惠/欠款等更新；进程内异步不等于可靠跨服务消息 |
| Spring 领域事件 | registerEvent、EventListener、TransactionalEventListener | 新聚合冻结/费用资料、占位费创建与完成等 |
| Spring StateMachine | 占位费状态工厂、JPA 持久化、拦截器 | 声明 WAIT_PAY → ORDER_COMPLETE；不能据配置认定所有路径经过状态机 |
| Batch + ElasticJob | 分页 Reader/Processor/Writer、Job、CommandLineRunner | 历史订单投影、清分推送、超时解冻和自动扣款 |
| Elasticsearch | RestHighLevelClient；部分 POM 显式 7.3.2 | orderconsume 查询投影；真实 mapping 和版本待确认 |
| 监控 | Micrometer、监控 starter、日志 | 耗时和成功/失败计数，不替代业务一致性校验 |

本轮没有发现直接承载完整充电前置协议或支付/账户/套餐内部实现的源码；本地只看到外部接口调用。QfjsSyncsrv 名称包含“清分结算”，但它大量扮演旧数据访问服务，不能据名称断言它就是完整清分引擎。

## 接口与配置缺口

13 条 HSF provider 和 45 条 consumer 来自本地 XML；147 个方法来自实现类扫描，可能包含公开辅助方法。coresrv 的 HsfConfig 引用了 provider/consumer XML，但其 resources 中没有找到对应文件，实际暴露配置需从原 JAR 或部署包恢复。

优先补齐同版本的 gx-order-gateway-api、gx-order-core-api、gx-new-order-api、gx-bill-calculate-api、gx-qfjs-syncsrv-api、gx-order-commons，以及支付、套餐、用户和设施接口 JAR。qfjs 不同消费者声明的 API 版本并不统一，需要逐调用核对字段和序列化兼容。

报告不复制连接地址、密钥或环境值。配置补证重点为 HSF group/version、数据库 schema 与分片、Redis 失效策略、MQ topic/tag/group、任务有效参数、计费模型和 ES mapping。
