# 与发票系统的衔接

本文件结合订单源码和前一轮发票源码观察，说明已经能对应的接口与数据。没有把同名字段、模型或消息默认视为生产中使用同一契约。

## 充电订单到开票登记

目前最清楚的连接位于**发票系统自己的 gx-invoice-datasync**，而不是订单核心直接调用发票接口：

```text
订单鉴权/结算
  → qfjs 侧 ord_order_consume、计量和优惠等数据
  → 发票 gx-invoice-datasync 批读取或 CDC 消息处理
  → BigOrder2InvoiceBuildBussiness 生成支付项
  → InvoiceWriter 调用 orderRegister
  → 发票 centersrv 保存 order_apply_record 和商品明细
```

发票侧 InvoiceWriter 明确设置 bizSystemCode=order_center、tradeTypeCode=echarge，传入订单交易流水、用户、组织、时间、支付项和扩展订单信息。支付项区分 electric_fee 与 service_fee，并由发票配置进一步决定哪些支付方式可开。

因此“充电订单支付成功”与“发票系统已登记、列表可查”之间还有同步和投影环节。两者不是一个已证实的数据库事务。

证据：[发票侧登记 Writer](<E:/work/gxzd/invoiceservices/gx-invoice-datasync/src/main/java/com/sgcc/ywzt/invoice/datasync/writer/InvoiceWriter.java>)、[发票侧支付项构造](<E:/work/gxzd/invoiceservices/gx-invoice-datasync/src/main/java/com/sgcc/ywzt/invoice/datasync/domain/application/BigOrder2InvoiceBuildBussiness.java>)、[订单侧旧数据保存](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java>)。

## 标识与状态不能直接互换

| 订单侧 | 发票侧 | 关系 |
| --- | --- | --- |
| 订单 tradeFlowNo | OrderApplyRecord.tradeFlowNo | 登记时传递原交易流水 |
| 订单 userId | OrderApplyRecord.userId | 需要确认数值与字符串转换及用户归属 |
| 交易桩/组织 stakeOuCode 等 | 登记 ouCode | 发票侧再根据路由确定真正销方 |
| 订单支付及优惠明细 | 登记 PayItemList | 决定可开与不可开金额，不能仅传总金额 |
| 订单 isInvoice | 发票 MakeOutStatus | 发票同步代码存在旧状态联动，码值语义需逐项核对 |
| 订单 tradeFlowNo | 发票登记 applyFlowNo | 不是同一标识；后者是登记后生成的新流水 |
| 订单 tradeFlowNo | InvoiceRecord.applyFlowNo | 不是同一标识；后者是具体发票的金税申请流水 |

订单主状态 20“已确认”与发票状态枚举中的代码 2“开票完成”属于不同领域，不可做数字直映射。

## 超时占位费开票

订单侧 gx-new-order 保存 over_time_order，含 tradeFlowNo、userId、realAmount、payList、ouCode、isInvoice。发票侧存在 OverTimeMakeOutInvoiceHsfServiceImpl，支持占位费订单列表、预览、票据详情与关联订单查询。

这些可以确认“两侧都具备占位费及开票相关模型/接口”。本轮尚未追到订单侧直接调用发票 orderRegister 的完整占位费自动登记链，因此不把 over_time_order → 发票登记画成已确认闭环。还需核对负责该同步的实际服务、消息/CDC 配置、ES 索引与字段契约。

证据：[占位费订单](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/domain/overtimeorder/OverTimeOrder.java>)、[发票侧占位费接口](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/hsf/OverTimeMakeOutInvoiceHsfServiceImpl.java>)。

## 清分同步与发票同步分开看

gx-data-syncsrv 与 gx-cloud-qfjs-datasync 会向清分下游推送完成订单；前者还维护 ES orderconsume。发票系统有自己的登记/查询投影和同步模块。名称中的“同步”、消息里都包含订单，不足以认定这些 topic 和消费者是同一条链。

下一步若验证订单到发票闭环，最小样例是一笔正常充电完成的订单：核对交易流水、用户/组织、电费/服务费、支付来源和旧开票状态，随后追到发票登记流水、可开金额及实际发票申请。当前不用先修复整套外围系统才能开展这一步分析。
