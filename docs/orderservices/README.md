# 电动汽车订单系统源码梳理

分析日期：2026-10-28。源码：`E:\work\gxzd\orderservices`。成果位于当前工作区，本轮未修改源工程。

这套代码覆盖充电前鉴权与预下单、充电过程计费、结束上送与扣款、欠费补扣和解冻、超时占位费、订单查询及清分数据推送。它同时存在旧清分结算数据模型、新 JPA 模型和多渠道适配实现，不能把目录中的服务理解为一条已经完成替换的新版链路。

最关键的结构结论：`gx-order-gatewaysrv` 管充电鉴权，`gx-order-coresrv` 管结束上送和结算策略，`gx-qfjs-syncsrv` 大量承担旧订单实际读写；`gx-new-order` 主要是超时占位费，`gx-orderapi` 是代运营社会桩订单接口。名称相近不代表业务相同。

## 阅读入口

| 文档 | 内容 |
| --- | --- |
| [业务主链与状态](<E:/ai-work/codebase-reverse/docs/orderservices/business-flows.md>) | 鉴权、上送、计费、扣款回执、解冻、自动扣款、占位费 |
| [数据模型与组件](<E:/ai-work/codebase-reverse/docs/orderservices/data-and-components.md>) | 新旧表、标识关系、中间件、HSF 与事件机制 |
| [与发票系统的衔接](<E:/ai-work/codebase-reverse/docs/orderservices/invoice-integration.md>) | 订单侧和已分析发票侧可以接起来的链条，以及尚缺的契约 |
| [源码缺损与恢复建议](<E:/ai-work/codebase-reverse/docs/orderservices/recovery-findings.md>) | 明确文本损坏、装配缺口、并发/消息/金额问题和补证顺序 |
| [HTTP 接口索引](<E:/ai-work/codebase-reverse/docs/orderservices/inventory/http-endpoints.md>) | 102 条本地 Controller 映射及源码定位 |
| [HSF 绑定及实现方法候选](<E:/ai-work/codebase-reverse/docs/orderservices/inventory/rpc-methods.md>) | 13 条提供者绑定，以及 147 个实现类公开方法候选 |
| [实体字段索引](<E:/ai-work/codebase-reverse/docs/orderservices/inventory/entity-fields.md>) | 20 个显式 JPA 表映射、355 个本类声明字段 |
| [索引口径](<E:/ai-work/codebase-reverse/docs/orderservices/inventory/README.md>) | 其他 CSV、旧实体字段、资源清单、限制和复跑方法 |
| [静态核验](<E:/ai-work/codebase-reverse/docs/orderservices/verification.md>) | 文件枚举、源码未改和链接核验 |

## 范围和可信度

共 10 个工程、1,263 个 Java 文件，其中 main 源码 1,253 个、测试文件 10 个。文件数含反编译导出的 `$` 内部类、生成类、getter/setter 和脚手架，不代表同等数量的业务对象或测试覆盖。

本轮递归登记 Java 文件、顶层 POM、资源、HTTP 映射、HSF XML 绑定、事件任务和主要数据模型，并人工追踪关键业务主链。未逐端点恢复完整字段/权限/所有异常分支，未运行 Maven、应用或生产依赖。两份 init.sql 均为空，没有可用 DDL；源目录未发现原始 JAR。

业务陈述默认是**代码观察**，表示当前恢复文本中能定位；文件数量、显式注解和资源存在性属于**结构确认**。由名称或缺失调用推导的内容标为**推断/待确认**。反编译文本不能直接证明生产版本行为，也不应当作未来业务需求。

## 模块地图

| 工程 | Java 总数 / main | 当前可见职责 | 阅读起点 |
| --- | --- | --- | --- |
| gx-order-gatewaysrv | 122 / 121 | 国网扫码、账号、即插即充、物联、撮合、后付费、反向互联互通等鉴权；预订单及冻结 | OrderGatewayServiceImpl、StateGridPreAuthProviderConfig |
| gx-order-coresrv | 355 / 354 | 结束上送；渠道策略、黑交易、零元/大额、套餐/代付/余额处理、回执和补偿 | OrderCoreServiceImpl、ProviderConfig、SyncUtil |
| gx-qfjs-syncsrv | 253 / 252 | 旧订单、计量、优惠、预授权、欠款、异常等存取；用户/桩站/订单查询 | SyncServiceImpl、QueryServiceImpl、AsyncOrderEventListener |
| gx-bill-calculatesrv | 41 / 40 | 过程数据、尖峰平谷电费和服务费计算、计费模型读取 | CalculateOrderServiceImpl、IotOrderCalculaterFilter |
| gx-new-order | 207 / 206 | 超时占位费站点及规则、插拔枪消息、占位费生成、支付回执和状态机 | DrawTheGunMessageListener、OverTimeOrder、OrderFacadeServiceImpl |
| gx-new-order-web | 19 / 18 | 占位费管理端：站点、规则、订单查询、操作记录和认证适配 | controller/*、NewOrderWebApplication |
| gx-order-job | 114 / 113 | 未上送预订单超时解冻、待付订单自动扣款 | UnFreezeJob、OrderAutoPayJob、各 Provider |
| gx-data-syncsrv | 76 / 75 | 旧订单和关联数据组装 ES 查询投影，并推送待清分数据 | OrderServiceImpl、BatchConfig、OrderChangeListener |
| gx-cloud-qfjs-datasync | 36 / 35 | 旧订单增量/批量组装清分 MQ 数据 | OrderServiceImpl、BatchSendMqWriter |
| gx-orderapi | 40 / 39 | 代运营社会桩/互联互通订单保存查询和推送 | HsfOrderController、OrderServiceImpl |

源目录没有根聚合 POM和 Git 元数据，各业务工程也未发现 `.git`。多数工程声明父 POM `com.sgcc.ywzt:pom-parent:1.0-SNAPSHOT`；gx-order-job 例外，当前 POM 是 Boot 2.6.2、Java 11 的最简脚手架，而源码引用了大量未声明依赖。不能据这个 POM 推导全系统技术版本。

## 逻辑关系

```mermaid
flowchart LR
    DEVICE[充电前置/业务调用方] --> AUTH[gx-order-gatewaysrv 鉴权]
    AUTH -->|预下单/冻结资料| QF[gx-qfjs-syncsrv]
    AUTH --> ASSET[用户/桩站/账户/套餐/信用等外部服务]
    DEVICE -->|结束上送| CORE[gx-order-coresrv]
    CORE -->|按渠道结算| ASSET
    CORE -->|订单及明细存取| QF
    CORE --> CALC[gx-bill-calculatesrv]
    CALC -->|计费模型/过程同步| QF
    PAY[支付回执 MQ] --> CORE
    STARTFAIL[启动失败 MQ] --> CORE
    JOB[gx-order-job] -->|补扣/解冻| ASSET
    JOB -->|旧表查询与更新| OLD[(旧订单数据)]
    QF --> OLD
    OLD --> SYNC[gx-data-syncsrv]
    SYNC --> ES[(ES orderconsume)]
    SYNC --> CLEAR[清分 MQ]
    OLD --> CLOUD[gx-cloud-qfjs-datasync]
    CLOUD --> CLEAR
    GUN[插拔枪 MQ] --> OVER[gx-new-order 占位费]
    OVER --> QF
    OVER --> OPAY[占位费支付回执/通知 MQ]
    WEB[gx-new-order-web] -->|HSF| OVER
    SOC[gx-orderapi 社会桩订单] --> SOCDB[(society_pile_hlht_order)]
```

图是代码观察下的逻辑关系，不是生产部署拓扑，也没有把 MQ 名称、数据库实例、接口版本或调用顺序全部验证为运行事实。特别是 gateway 的主鉴权链直接经 qfjs 写旧订单，未在该链看到直接调用 coresrv 的 process*PreAuthSuccess；后者虽存在新 JPA 创建入口，但不能自动接成已启用主链。

## 阅读时应分开的几件事

1. **鉴权成功、充电完成、结束数据上送、支付成功、清分完成是不同阶段。** 订单已上送不一定已扣款；结束回执成功也可能是重复报文或黑交易的应答。
2. **新 JPA 聚合和旧表结算并存。** EchargeOrder/or_echarge_order 不是 ord_order_consume 的天然同义替代；主 ProviderConfig 仍大量装配 Old* 过滤器。
3. **HTTP 清单不是核心 RPC 合同。** 多数正式入口在 HSF，HTTP 中包含很多 test/health。147 个公开方法只是候选，可能包括内部辅助方法，不能称为 147 个已确认 RPC 端点。
4. **有 @Transactional 不等于所有关联数据原子落库。** qfjs 的保存方法会把若干更新发给 Guava AsyncEventBus，须单独核对事务、错误与补偿。
5. **支付、套餐、营销、设施和清分引擎有外部边界。** 本地适配代码只能说明它怎样调用，不能恢复外部系统内部扣费或清分规则。

建议先读“国网扫码鉴权 → 扫码结束上送 → 余额/套餐结果 → qfjs 落库 → 支付回执”，再扩展卡、即插即充、物联撮合、解冻补扣。占位费作为独立业务链阅读，最后结合发票衔接文档看全链路。
