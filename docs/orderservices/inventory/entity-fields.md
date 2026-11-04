# 实体表与声明字段索引

本文件仅反映显式 @Table 映射及实体本类字段。Java 字段不等于已确认物理列；命名策略、DDL、继承字段、SQL 类型、精度、长度、默认值、外键与索引均须另外核验。下表中这些未核验属性统一为 unknown。没有 @Table 的 JDBC 源对象另见 sql-table-candidates.csv。

## ord_order_charging_process

模块：`gx-bill-calculatesrv`；实体：`OrderChargingProcess`；[源码](<E:/work/gxzd/orderservices/gx-bill-calculatesrv/src/main/java/com/bjgxzd/calculate/domain/process/OrderChargingProcess.java:13>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `stakeNo` | `String` | unknown |
| `chargePort` | `String` | unknown |
| `tradeFlowNo` | `String` | unknown |
| `userId` | `Integer` | unknown |
| `startSoc` | `Integer` | unknown |
| `endSoc` | `Integer` | unknown |
| `orderConsumeType` | `Integer` | unknown |
| `freezeAmount` | `BigDecimal` | unknown |
| `spotAmountElectric` | `BigDecimal` | unknown |
| `spotAmountService` | `BigDecimal` | unknown |
| `spotAmount` | `BigDecimal` | unknown |
| `spotElectric` | `BigDecimal` | unknown |
| `peakAmountElectric` | `BigDecimal` | unknown |
| `peakAmountService` | `BigDecimal` | unknown |
| `peakAmount` | `BigDecimal` | unknown |
| `peakElectric` | `BigDecimal` | unknown |
| `flatAmountElectric` | `BigDecimal` | unknown |
| `flatAmountService` | `BigDecimal` | unknown |
| `flatAmount` | `BigDecimal` | unknown |
| `flatElectric` | `BigDecimal` | unknown |
| `valleyAmountElectric` | `BigDecimal` | unknown |
| `valleyAmountService` | `BigDecimal` | unknown |
| `valleyAmount` | `BigDecimal` | unknown |
| `valleyElectric` | `BigDecimal` | unknown |
| `consAmountElectric` | `BigDecimal` | unknown |
| `consAmountService` | `BigDecimal` | unknown |
| `consAmount` | `BigDecimal` | unknown |
| `electricityConsumptionAmount` | `BigDecimal` | unknown |
| `serviceFee` | `BigDecimal` | unknown |
| `modelElecId` | `String` | unknown |
| `modelServiceId` | `String` | unknown |
| `totalStValue` | `BigDecimal` | unknown |
| `totalSpValue` | `BigDecimal` | unknown |
| `totalElecty` | `BigDecimal` | unknown |
| `voltageA` | `BigDecimal` | unknown |
| `currentA` | `BigDecimal` | unknown |
| `voltageB` | `BigDecimal` | unknown |
| `currentB` | `BigDecimal` | unknown |
| `voltageC` | `BigDecimal` | unknown |
| `currentC` | `BigDecimal` | unknown |
| `isSend` | `Integer` | unknown |
| `cumulativeChargeTime` | `Integer` | unknown |
| `realTimePower` | `Double` | unknown |
| `workStatus` | `String` | unknown |

## over_time_fee_model

模块：`gx-new-order`；实体：`OverTimeFeeModel`；[源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/domain/feemodel/OverTimeFeeModel.java:18>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `name` | `String` | unknown |
| `price` | `BigDecimal` | unknown |
| `timeType` | `TimeType` | unknown |
| `validStatus` | `ValidStatus` | unknown |
| `feeRuleList` | `List<FeeRule>` | unknown |
| `startTime` | `Long` | unknown |
| `endTime` | `Long` | unknown |
| `enableTime` | `Long` | unknown |
| `forbiddenTime` | `Long` | unknown |

## over_time_operation_record

模块：`gx-new-order`；实体：`OverTimeOperationRecord`；[源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/domain/operation/OverTimeOperationRecord.java:11>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `operator` | `Long` | unknown |
| `operatorAccount` | `String` | unknown |
| `operatorType` | `Integer` | unknown |
| `operationTableId` | `Long` | unknown |
| `operatorChannel` | `Integer` | unknown |

## ord_over_time_order_fee_item

模块：`gx-new-order`；实体：`OverTimeOrderFeeItem`；[源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/domain/overtimeorder/feeitem/OverTimeOrderFeeItem.java:20>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `orderTradeFlowNo` | `String` | unknown |
| `tradeFlowNo` | `String` | unknown |
| `userId` | `Long` | unknown |
| `amount` | `BigDecimal` | unknown |
| `actAmount` | `BigDecimal` | unknown |
| `feeType` | `FeeType` | unknown |
| `feeName` | `String` | unknown |
| `feeModelId` | `Long` | unknown |
| `deductList` | `List<Deductable>` | unknown |
| `calculateDescList` | `List<CalculateDesc>` | unknown |

## over_time_order

模块：`gx-new-order`；实体：`OverTimeOrder`；[源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/domain/overtimeorder/OverTimeOrder.java:23>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `userId` | `Long` | unknown |
| `phone` | `String` | unknown |
| `cardNo` | `String` | unknown |
| `orderState` | `OverTimeOrderState` | unknown |
| `originOrders` | `String` | unknown |
| `tradeFlowNo` | `String` | unknown |
| `amount` | `BigDecimal` | unknown |
| `realAmount` | `BigDecimal` | unknown |
| `payType` | `PayType` | unknown |
| `stationNo` | `String` | unknown |
| `stakeNo` | `String` | unknown |
| `chargePort` | `Integer` | unknown |
| `freeType` | `FreeType` | unknown |
| `putGunTime` | `Long` | unknown |
| `pllGunTime` | `Long` | unknown |
| `stationName` | `String` | unknown |
| `isInvoice` | `Integer` | unknown |
| `payId` | `Long` | unknown |
| `overTime` | `Long` | unknown |
| `paidTime` | `Long` | unknown |
| `payList` | `List<Deductable>` | unknown |
| `feeDesc` | `List<CalculateDesc>` | unknown |
| `feeModelId` | `Long` | unknown |
| `feeRuleList` | `List<FeeRule>` | unknown |
| `price` | `BigDecimal` | unknown |
| `ouCode` | `String` | unknown |

## over_time_origin_order

模块：`gx-new-order`；实体：`OverTimeOriginOrder`；[源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/domain/overtimeorder/OverTimeOriginOrder.java:8>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `overTimeTradeNo` | `String` | unknown |
| `thirdTradeFlowNo` | `String` | unknown |
| `tradeFlowNo` | `String` | unknown |
| `startTime` | `Long` | unknown |
| `endTime` | `Long` | unknown |

## over_time_station

模块：`gx-new-order`；实体：`OverTimeStation`；[源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/domain/station/OverTimeStation.java:14>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `stationName` | `String` | unknown |
| `stationNo` | `String` | unknown |
| `convertNum` | `String` | unknown |
| `address` | `String` | unknown |
| `manageOrganization` | `String` | unknown |
| `manageOrganizationCode` | `String` | unknown |
| `operateState` | `Integer` | unknown |
| `belongOrganization` | `String` | unknown |
| `belongOrganizationCode` | `String` | unknown |
| `province` | `String` | unknown |
| `provinceCode` | `String` | unknown |
| `city` | `String` | unknown |
| `cityCode` | `String` | unknown |
| `area` | `String` | unknown |
| `areaCode` | `String` | unknown |
| `validStatus` | `ValidStatus` | unknown |
| `operator` | `String` | unknown |
| `operatorCode` | `String` | unknown |
| `modelName` | `String` | unknown |
| `lng` | `String` | unknown |
| `lat` | `String` | unknown |
| `funcType` | `String` | unknown |
| `serverTel` | `String` | unknown |

## station_fee_model

模块：`gx-new-order`；实体：`StationFeeModel`；[源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/domain/stationfeemodel/StationFeeModel.java:13>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `stationNo` | `String` | unknown |
| `feeModelId` | `Long` | unknown |

## or_card_trade_detail

模块：`gx-order-coresrv`；实体：`CardTradeDetail`；[源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/domain/echarge/cardtrade/CardTradeDetail.java:12>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |

## or_echarge_error_config

模块：`gx-order-coresrv`；实体：`ErrorConfig`；[源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/domain/echarge/errorconfig/ErrorConfig.java:13>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `errorDesc` | `String` | unknown |
| `beanName` | `String` | unknown |

## or_echarge_deduct_detail

模块：`gx-order-coresrv`；实体：`DeductDetail`；[源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/domain/echarge/feeitem/DeductDetail.java:15>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `feeItemId` | `Long` | unknown |
| `orderId` | `Long` | unknown |
| `payDeductTotal` | `BigDecimal` | unknown |
| `couponDeductTotal` | `BigDecimal` | unknown |
| `deductList` | `List<Deductable>` | unknown |

## or_echarge_fee_item

模块：`gx-order-coresrv`；实体：`FeeItem`；[源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/domain/echarge/feeitem/FeeItem.java:13>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `orderId` | `Long` | unknown |
| `amount` | `BigDecimal` | unknown |
| `actAmount` | `BigDecimal` | unknown |
| `measureNumber` | `BigDecimal` | unknown |
| `measurementUnit` | `String` | unknown |
| `feeType` | `FeeType` | unknown |
| `feeName` | `String` | unknown |

## or_echarge_order_freeze

模块：`gx-order-coresrv`；实体：`OrderFreeze`；[源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/domain/echarge/freeze/OrderFreeze.java:13>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `accountType` | `AccountType` | unknown |
| `orderId` | `Long` | unknown |
| `reqFreezeAmount` | `BigDecimal` | unknown |
| `returnAmount` | `BigDecimal` | unknown |
| `realFreezeAmount` | `BigDecimal` | unknown |

## or_invoice_record

模块：`gx-order-coresrv`；实体：`InvoiceRecord`；[源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/domain/echarge/invoicerecord/InvoiceRecord.java:13>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `operateUser` | `String` | unknown |
| `operateType` | `OperateType` | unknown |
| `remark` | `String` | unknown |

## or_echarge_order

模块：`gx-order-coresrv`；实体：`EchargeOrder`；[源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/domain/echarge/order/EchargeOrder.java:24>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `tradeFlowNo` | `String` | unknown |
| `thirdOrderNumber` | `String` | unknown |
| `bissType` | `BissType` | unknown |
| `orderConsumeType` | `ChargeType` | unknown |
| `orderState` | `OrderConsumeState` | unknown |
| `orderChannel` | `OrderChannel` | unknown |
| `userType` | `UserType` | unknown |
| `userId` | `Long` | unknown |
| `replaceUserId` | `Long` | unknown |
| `ouCode` | `String` | unknown |
| `actAmount` | `BigDecimal` | unknown |
| `amount` | `BigDecimal` | unknown |
| `discountAmount` | `BigDecimal` | unknown |
| `freezeAmount` | `BigDecimal` | unknown |
| `stationId` | `String` | unknown |
| `stakeNo` | `String` | unknown |
| `stationName` | `String` | unknown |
| `chargePort` | `String` | unknown |
| `chargeNo` | `String` | unknown |
| `stakeOuCode` | `String` | unknown |
| `orderSource` | `OrderSource` | unknown |
| `totalElecty` | `BigDecimal` | unknown |
| `startTime` | `Long` | unknown |
| `endTime` | `Long` | unknown |
| `acceptTime` | `Long` | unknown |
| `isIssue` | `IssueType` | unknown |
| `chargeEndReason` | `String` | unknown |
| `payId` | `Integer` | unknown |
| `payMode` | `Integer` | unknown |
| `paidTime` | `Long` | unknown |
| `invoiceStatus` | `InvoiceStatus` | unknown |
| `calFeeType` | `CalculateFeeType` | unknown |
| `orderBelong` | `OrderBelong` | unknown |
| `settleFlag` | `BitFlag` | unknown |
| `validStatus` | `ValidStatus` | unknown |

## or_echarge_order_detail

模块：`gx-order-coresrv`；实体：`OrderDetail`；[源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/domain/echarge/orderdetail/OrderDetail.java:15>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `orderId` | `Long` | unknown |
| `chargeType` | `String` | unknown |
| `stakeNo` | `String` | unknown |
| `chargePort` | `String` | unknown |
| `tradeFlowNo` | `String` | unknown |
| `cardNo` | `String` | unknown |
| `phyCardNo` | `String` | unknown |
| `equipmentCode` | `String` | unknown |
| `userName` | `String` | unknown |
| `esmaSn` | `String` | unknown |
| `chargFlag` | `String` | unknown |
| `startTime` | `Long` | unknown |
| `endTime` | `Long` | unknown |
| `spotStValue` | `BigDecimal` | unknown |
| `spotSpValue` | `BigDecimal` | unknown |
| `spotPrice` | `BigDecimal` | unknown |
| `spotElectric` | `BigDecimal` | unknown |
| `spotAmount` | `BigDecimal` | unknown |
| `spotAmountElectric` | `BigDecimal` | unknown |
| `spotAmountService` | `BigDecimal` | unknown |
| `peakStValue` | `BigDecimal` | unknown |
| `peakSpValue` | `BigDecimal` | unknown |
| `peakPrice` | `BigDecimal` | unknown |
| `peakElectric` | `BigDecimal` | unknown |
| `peakAmount` | `BigDecimal` | unknown |
| `peakAmountElectric` | `BigDecimal` | unknown |
| `peakAmountService` | `BigDecimal` | unknown |
| `flatStValue` | `BigDecimal` | unknown |
| `flatSpValue` | `BigDecimal` | unknown |
| `flatPrice` | `BigDecimal` | unknown |
| `flatElectric` | `BigDecimal` | unknown |
| `flatAmount` | `BigDecimal` | unknown |
| `flatAmountElectric` | `BigDecimal` | unknown |
| `flatAmountService` | `BigDecimal` | unknown |
| `valleyStValue` | `BigDecimal` | unknown |
| `valleySpValue` | `BigDecimal` | unknown |
| `valleyPrice` | `BigDecimal` | unknown |
| `valleyElectric` | `BigDecimal` | unknown |
| `valleyAmount` | `BigDecimal` | unknown |
| `valleyAmountElectric` | `BigDecimal` | unknown |
| `valleyAmountService` | `BigDecimal` | unknown |
| `meaType` | `String` | unknown |
| `totalStValue` | `BigDecimal` | unknown |
| `totalSpValue` | `BigDecimal` | unknown |
| `totalElecty` | `BigDecimal` | unknown |
| `bussType` | `String` | unknown |
| `afCardEwbalance` | `BigDecimal` | unknown |
| `consPrice` | `BigDecimal` | unknown |
| `consAmount` | `BigDecimal` | unknown |
| `consAmountElectric` | `BigDecimal` | unknown |
| `consAmountService` | `BigDecimal` | unknown |
| `carOfFlag` | `String` | unknown |
| `tradeTpFlag` | `Integer` | unknown |
| `terminalNo` | `String` | unknown |
| `bfCardEwbalance` | `BigDecimal` | unknown |
| `cardOffTradeno` | `String` | unknown |
| `amount` | `BigDecimal` | unknown |
| `samtac` | `String` | unknown |
| `tradeFlag` | `String` | unknown |
| `tac` | `String` | unknown |
| `tradeTime` | `Long` | unknown |
| `whiteList` | `Integer` | unknown |
| `terminalTradeno` | `String` | unknown |
| `chargStopReason` | `String` | unknown |
| `freezeAmount` | `BigDecimal` | unknown |
| `chargVeric` | `String` | unknown |
| `fromUnlockGeryTradeId` | `Integer` | unknown |
| `modelElecId` | `String` | unknown |
| `modelServiceId` | `String` | unknown |
| `acceptTime` | `Long` | unknown |
| `userId` | `Integer` | unknown |
| `thirdTradeNo` | `String` | unknown |
| `thirdUserId` | `Integer` | unknown |
| `newStakeNo` | `String` | unknown |

## or_echarge_order_exception

模块：`gx-order-coresrv`；实体：`EchargeOrderException`；[源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/domain/echarge/orderexception/EchargeOrderException.java:13>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `orderId` | `Long` | unknown |
| `exceptionReason` | `String` | unknown |
| `auditStatus` | `AuditStatus` | unknown |
| `createTime` | `Long` | unknown |
| `modifyTime` | `Long` | unknown |

## or_echarge_lifecycle_log

模块：`gx-order-coresrv`；实体：`OrderLifeCycleLog`；[源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/domain/echarge/orderlog/OrderLifeCycleLog.java:12>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `phaseType` | `PhaseType` | unknown |
| `operateUser` | `String` | unknown |
| `descInfo` | `String` | unknown |

## or_echarge_order_process

模块：`gx-order-coresrv`；实体：`EchargeOrderProcess`；[源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/domain/echarge/orderprocess/EchargeOrderProcess.java:12>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `payId` | `Integer` | unknown |
| `orderChannel` | `Integer` | unknown |
| `orderConsumeType` | `Integer` | unknown |
| `stakeNo` | `String` | unknown |
| `chargePort` | `String` | unknown |
| `tradeFlowNo` | `String` | unknown |
| `userId` | `Integer` | unknown |
| `ordType` | `Integer` | unknown |
| `startTime` | `Long` | unknown |
| `endTime` | `Long` | unknown |
| `orderState` | `Integer` | unknown |
| `orderStateResult` | `Integer` | unknown |
| `spotElectric` | `BigDecimal` | unknown |
| `spotAmountElectric` | `BigDecimal` | unknown |
| `spotAmountService` | `BigDecimal` | unknown |
| `spotAmount` | `BigDecimal` | unknown |
| `peakElectric` | `BigDecimal` | unknown |
| `peakAmountElectric` | `BigDecimal` | unknown |
| `peakAmountService` | `BigDecimal` | unknown |
| `peakAmount` | `BigDecimal` | unknown |
| `flatElectric` | `BigDecimal` | unknown |
| `flatAmountElectric` | `BigDecimal` | unknown |
| `flatAmountService` | `BigDecimal` | unknown |
| `flatAmount` | `BigDecimal` | unknown |
| `valleyElectric` | `BigDecimal` | unknown |
| `valleyAmountElectric` | `BigDecimal` | unknown |
| `valleyAmountService` | `BigDecimal` | unknown |
| `valleyAmount` | `BigDecimal` | unknown |
| `totalStValue` | `BigDecimal` | unknown |
| `totalSpValue` | `BigDecimal` | unknown |
| `totalElecty` | `BigDecimal` | unknown |
| `consAmountElectric` | `BigDecimal` | unknown |
| `consAmountService` | `BigDecimal` | unknown |
| `consAmount` | `BigDecimal` | unknown |
| `amount` | `BigDecimal` | unknown |
| `modelElecId` | `String` | unknown |
| `modelServiceId` | `String` | unknown |
| `createTime` | `Long` | unknown |
| `updatTime` | `Long` | unknown |
| `gatewayNo` | `String` | unknown |
| `sendTime` | `Long` | unknown |
| `sign` | `Integer` | unknown |
| `comment` | `String` | unknown |
| `voltageA` | `BigDecimal` | unknown |
| `currentA` | `BigDecimal` | unknown |
| `voltageB` | `BigDecimal` | unknown |
| `currentB` | `BigDecimal` | unknown |
| `voltageC` | `BigDecimal` | unknown |
| `currentC` | `BigDecimal` | unknown |
| `isSend` | `Integer` | unknown |
| `orderId` | `Integer` | unknown |
| `chargeId` | `String` | unknown |
| `gatewayId` | `String` | unknown |
| `chargesocketId` | `String` | unknown |
| `massageState` | `Integer` | unknown |
| `errorReason` | `Integer` | unknown |
| `stationId` | `String` | unknown |
| `stationName` | `String` | unknown |
| `freezeAmount` | `BigDecimal` | unknown |

## society_pile_hlht_order

模块：`gx-orderapi`；实体：`SocietyPileHlhtOrder`；[源码](<E:/work/gxzd/orderservices/gx-orderapi/src/main/java/com/sgcc/ywzt/orderapi/domain/hlht/SocietyPileHlhtOrder.java:12>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `tradeFlowNo` | `String` | unknown |
| `thirdTradeNo` | `String` | unknown |
| `userId` | `Long` | unknown |
| `ouCode` | `String` | unknown |
| `phone` | `String` | unknown |
| `orderSource` | `Integer` | unknown |
| `orderChannel` | `Integer` | unknown |
| `stakeNo` | `String` | unknown |
| `stakeOuCode` | `String` | unknown |
| `stationNo` | `String` | unknown |
| `stationName` | `String` | unknown |
| `acceptTime` | `Long` | unknown |
| `startTime` | `Long` | unknown |
| `endTime` | `Long` | unknown |
| `totalElecty` | `BigDecimal` | unknown |
| `elecAmount` | `BigDecimal` | unknown |
| `serviceAmount` | `BigDecimal` | unknown |
| `amount` | `BigDecimal` | unknown |
| `runElecty` | `BigDecimal` | unknown |
| `totalStvalue` | `BigDecimal` | unknown |
| `totalSpvalue` | `BigDecimal` | unknown |
| `chargePort` | `String` | unknown |
| `cardNo` | `String` | unknown |
| `freezeAmount` | `BigDecimal` | unknown |
| `chargVeric` | `String` | unknown |
| `chargStopReason` | `String` | unknown |
| `modelElecId` | `String` | unknown |
| `modelServiceId` | `String` | unknown |
| `orderMeaDetail` | `OrderMeaDetail` | unknown |
| `errFlag` | `Integer` | unknown |
| `errCode` | `Integer` | unknown |
| `errReason` | `String` | unknown |
| `comment` | `String` | unknown |
