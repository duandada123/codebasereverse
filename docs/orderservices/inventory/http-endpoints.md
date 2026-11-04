# HTTP 接口索引

仅登记本地 Controller 的声明。未解析外部接口继承的映射、动态网关路径、服务前缀、鉴权链或运行时 Bean。ANY 表示未限制 HTTP 方法。路径相同但模块不同的条目不能视为同一部署入口。

## gx-bill-calculatesrv（4 条）

| HTTP | 服务内路径 | 类与方法 | 证据 |
| --- | --- | --- | --- |
| ANY | `/test/jifei` | `TestController.sendMessage` | [源码](<E:/work/gxzd/orderservices/gx-bill-calculatesrv/src/main/java/com/bjgxzd/calculate/controller/TestController.java:23>) |
| ANY | `/test/find` | `TestController.getProcess` | [源码](<E:/work/gxzd/orderservices/gx-bill-calculatesrv/src/main/java/com/bjgxzd/calculate/controller/TestController.java:30>) |
| ANY | `/test/save` | `TestController.saveProcess` | [源码](<E:/work/gxzd/orderservices/gx-bill-calculatesrv/src/main/java/com/bjgxzd/calculate/controller/TestController.java:39>) |
| ANY | `/test/calculateOrderInfo` | `TestController.calculateOrderInfo` | [源码](<E:/work/gxzd/orderservices/gx-bill-calculatesrv/src/main/java/com/bjgxzd/calculate/controller/TestController.java:46>) |

## gx-data-syncsrv（6 条）

| HTTP | 服务内路径 | 类与方法 | 证据 |
| --- | --- | --- | --- |
| POST | `/es/updateOrder/{id}` | `ElasticController.updateOrderIndex` | [源码](<E:/work/gxzd/orderservices/gx-data-syncsrv/src/main/java/com/sgcc/ywzt/syncdata/controller/ElasticController.java:25>) |
| GET | `/es/queryOrderById/{id}` | `ElasticController.queryOrderById` | [源码](<E:/work/gxzd/orderservices/gx-data-syncsrv/src/main/java/com/sgcc/ywzt/syncdata/controller/ElasticController.java:31>) |
| ANY | `/_health_check` | `HealthController.health` | [源码](<E:/work/gxzd/orderservices/gx-data-syncsrv/src/main/java/com/sgcc/ywzt/syncdata/controller/HealthController.java:8>) |
| POST | `/jobAdmin/updateConfig` | `JobAdminController.updateConfig` | [源码](<E:/work/gxzd/orderservices/gx-data-syncsrv/src/main/java/com/sgcc/ywzt/syncdata/controller/JobAdminController.java:38>) |
| GET | `/jobAdmin/stopJob/{id}` | `JobAdminController.stopOrderConsumeJob` | [源码](<E:/work/gxzd/orderservices/gx-data-syncsrv/src/main/java/com/sgcc/ywzt/syncdata/controller/JobAdminController.java:44>) |
| GET | `/jobAdmin/restartJob/{id}` | `JobAdminController.restartOrderConsumeJob` | [源码](<E:/work/gxzd/orderservices/gx-data-syncsrv/src/main/java/com/sgcc/ywzt/syncdata/controller/JobAdminController.java:56>) |

## gx-new-order（11 条）

| HTTP | 服务内路径 | 类与方法 | 证据 |
| --- | --- | --- | --- |
| ANY | `/_health_check` | `HealthCheckController.healthCheck` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/controller/HealthCheckController.java:21>) |
| ANY | `/_set_key` | `HealthCheckController.setRedisKey` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/controller/HealthCheckController.java:26>) |
| ANY | `/_send_mq` | `HealthCheckController.sendMq` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/controller/HealthCheckController.java:39>) |
| POST | `/overTimeOperation/queryOperationRecord` | `OverTimeOperationController.queryOperationRecord` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/controller/OverTimeOperationController.java:16>) |
| GET | `/overTimeOrder/getDetail/{tradeFlowNo}` | `OverTimeOrderController.getDetail` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/controller/OverTimeOrderController.java:28>) |
| GET | `/overTimeOrder/getOrderDetail/{tradeFlowNo}` | `OverTimeOrderController.getOrderDetail` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/controller/OverTimeOrderController.java:36>) |
| GET | `/overTimeOrder/queryStakeStationByStakeNo/{tradeFlowNo}` | `OverTimeOrderController.queryStakeStationByStakeNo` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/controller/OverTimeOrderController.java:44>) |
| POST | `/overTimeStation/v1/findByPage` | `OverTimeStationController.findByPage` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/controller/OverTimeStationController.java:19>) |
| POST | `/overTimeStation/v1/invalid/{id}` | `OverTimeStationController.invalidOverTimeStation` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/controller/OverTimeStationController.java:24>) |
| POST | `/overTimeStation/v1/batchInvalid` | `OverTimeStationController.batchInvalidOverTimeStation` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/controller/OverTimeStationController.java:29>) |
| POST | `/overTimeStation/v1/queryStationOperationRecord/{id}` | `OverTimeStationController.queryStationOperationRecord` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/controller/OverTimeStationController.java:34>) |

## gx-new-order-web（21 条）

| HTTP | 服务内路径 | 类与方法 | 证据 |
| --- | --- | --- | --- |
| ANY | `/health/_health_check` | `HealthCheckController.healthCheck` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/HealthCheckController.java:17>) |
| ANY | `/health/_set_key` | `HealthCheckController.setRedisKey` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/HealthCheckController.java:22>) |
| POST | `/overTimeFeeModel/v1/createOverTimeFeeModelList` | `OverTimeFeeModelController.createOverTimeFeeModelList` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeFeeModelController.java:27>) |
| POST | `/overTimeFeeModel/v1/findByPage` | `OverTimeFeeModelController.findByPage` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeFeeModelController.java:38>) |
| GET | `/overTimeFeeModel/v1/findById/{id}` | `OverTimeFeeModelController.findById` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeFeeModelController.java:44>) |
| GET | `/overTimeFeeModel/v1/findByIdDetail/{id}` | `OverTimeFeeModelController.findByIdDetail` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeFeeModelController.java:50>) |
| POST | `/overTimeFeeModel/v1/updateOverTimeFeeModel` | `OverTimeFeeModelController.updateOverTimeFeeModel` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeFeeModelController.java:56>) |
| POST | `/overTimeFeeModel/v1/batchValidFeeModel` | `OverTimeFeeModelController.batchValidAndInvalidFeeModel` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeFeeModelController.java:67>) |
| POST | `/overTimeOperationRecord/v1/queryStationOperationRecordPage` | `OverTimeOperationRecordController.queryStationOperationRecordPage` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeOperationRecordController.java:19>) |
| POST | `/overTimeOrder/v1/findByPage` | `OverTimeOrderController.findByPage` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeOrderController.java:21>) |
| GET | `/overTimeOrder/v1/findDetailById/{id}` | `OverTimeOrderController.findDetailById` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeOrderController.java:27>) |
| GET | `/overTimeStation/v1/getSysUserInfo` | `OverTimeStationController.getSysUserInfo` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeStationController.java:35>) |
| GET | `/overTimeStation/v1/getSysOrgsByPOuCode` | `OverTimeStationController.getSysOrgsByPOuCode` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeStationController.java:45>) |
| POST | `/overTimeStation/v1/queryAssetsStationPage` | `OverTimeStationController.queryAssetsStationPage` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeStationController.java:89>) |
| POST | `/overTimeStation/v1/createOverTimeStationList` | `OverTimeStationController.createOverTimeStationList` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeStationController.java:95>) |
| POST | `/overTimeStation/v1/findByPage` | `OverTimeStationController.findByPage` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeStationController.java:106>) |
| POST | `/overTimeStation/v1/findByPageNoAddRule` | `OverTimeStationController.findByPageNoAddRule` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeStationController.java:113>) |
| GET | `/overTimeStation/v1/findByIdDetail/{id}` | `OverTimeStationController.findByIdDetail` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeStationController.java:120>) |
| POST | `/overTimeStation/v1/batchInvalid` | `OverTimeStationController.batchInvalidOverTimeStation` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/OverTimeStationController.java:125>) |
| POST | `/test/findOverTimeOrderDetail` | `TestController.findOverTimeOrderDetail` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/TestController.java:15>) |
| POST | `/test/findOverTimeOrderByTradeFlowNo` | `TestController.findOverTimeOrderByTradeFlowNo` | [源码](<E:/work/gxzd/orderservices/gx-new-order-web/src/main/java/com/sgcc/ywzt/order/controller/TestController.java:20>) |

## gx-order-coresrv（20 条）

| HTTP | 服务内路径 | 类与方法 | 证据 |
| --- | --- | --- | --- |
| ANY | `/_health_check` | `HealthCheckController.healthCheck` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/HealthCheckController.java:20>) |
| ANY | `/x_health_check` | `HealthCheckController.check` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/HealthCheckController.java:25>) |
| GET | `/test/mq/send` | `MqTestController.send` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/MqTestController.java:17>) |
| GET | `/test/mq/send/orderSync` | `MqTestController.sendOrderSync` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/MqTestController.java:24>) |
| ANY | `/test/hello` | `TestController.hello` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:63>) |
| ANY | `/test/remoteInvoke` | `TestController.remoteInvoke` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:73>) |
| ANY | `/test/directInvoke` | `TestController.directInvoke` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:83>) |
| ANY | `/test/timer` | `TestController.timerTest` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:90>) |
| ANY | `/test/timerTest2` | `TestController.timerTest2` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:99>) |
| ANY | `/test/gaugeTest` | `TestController.gaugeTest` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:106>) |
| POST | `/test/jcjcPayOnline` | `TestController.jcjcPayOnline` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:120>) |
| POST | `/test/iotPayOnline` | `TestController.iotPayOnline` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:126>) |
| POST | `/test/accountPayOnline` | `TestController.accountPayOnline` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:132>) |
| POST | `/test/qrCodePayOnline` | `TestController.qrCodePayOnline` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:138>) |
| POST | `/test/cardPayOnline` | `TestController.cardPayOnline` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:144>) |
| POST | `/test/iotJcjcPayOnline` | `TestController.iotJcjcPayOnline` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:150>) |
| GET | `/test/set` | `TestController.set` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:156>) |
| GET | `/test/get` | `TestController.get` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:163>) |
| POST | `/test/cuoHePayOnline` | `TestController.cuoHePayOnline` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:183>) |
| ANY | `/test/filterSwitchToRedis` | `TestController.testPre` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/web/TestController.java:189>) |

## gx-order-gatewaysrv（9 条）

| HTTP | 服务内路径 | 类与方法 | 证据 |
| --- | --- | --- | --- |
| ANY | `/_health_check` | `HealthController.health` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/web/HealthController.java:8>) |
| ANY | `/test/testStateGridQrCodePost` | `TestController.orderStateGridQrCodeAuth` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/web/TestController.java:28>) |
| ANY | `/test/testStateGridOnlinePost` | `TestController.orderStateGridOnlineAuth` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/web/TestController.java:34>) |
| ANY | `/test/testIotQrCodePost` | `TestController.testIotQrCodePost` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/web/TestController.java:40>) |
| ANY | `/test/testJcjcPreAuth` | `TestController.testJcjcPreAuth` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/web/TestController.java:46>) |
| ANY | `/test/testIotJcjcPreAuth` | `TestController.testIotJcjcPreAuth` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/web/TestController.java:52>) |
| ANY | `/test/generalPostPayPreAuth` | `TestController.generalPostPayPreAuth` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/web/TestController.java:58>) |
| ANY | `/test/testIotCuoHePreAuth` | `TestController.testIotCuoHePreAuth` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/web/TestController.java:63>) |
| ANY | `/test/filterSwitchToRedis` | `TestController.testPre` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/web/TestController.java:69>) |

## gx-order-job（4 条）

| HTTP | 服务内路径 | 类与方法 | 证据 |
| --- | --- | --- | --- |
| ANY | `/_health_check` | `HealthCheckController.healthCheck` | [源码](<E:/work/gxzd/orderservices/gx-order-job/src/main/java/com/sgcc/ywzt/job/web/HealthCheckController.java:9>) |
| ANY | `/x_health_check` | `HealthCheckController.executeRest` | [源码](<E:/work/gxzd/orderservices/gx-order-job/src/main/java/com/sgcc/ywzt/job/web/HealthCheckController.java:14>) |
| POST | `/test/unFreezeJob` | `TestController.unFreezeJob` | [源码](<E:/work/gxzd/orderservices/gx-order-job/src/main/java/com/sgcc/ywzt/job/web/TestController.java:19>) |
| POST | `/test/orderAutoPayJob` | `TestController.orderAutoPayJob` | [源码](<E:/work/gxzd/orderservices/gx-order-job/src/main/java/com/sgcc/ywzt/job/web/TestController.java:27>) |

## gx-orderapi（4 条）

| HTTP | 服务内路径 | 类与方法 | 证据 |
| --- | --- | --- | --- |
| ANY | `/_health_check` | `HealthCheckController.healthCheck` | [源码](<E:/work/gxzd/orderservices/gx-orderapi/src/main/java/com/sgcc/ywzt/orderapi/hsf/HealthCheckController.java:8>) |
| POST | `/hsf/order/queryOrder` | `HsfOrderController.queryOrder` | [源码](<E:/work/gxzd/orderservices/gx-orderapi/src/main/java/com/sgcc/ywzt/orderapi/hsf/HsfOrderController.java:31>) |
| POST | `/hsf/order/saveOrUpdateOrder` | `HsfOrderController.saveOrUpdateOrder` | [源码](<E:/work/gxzd/orderservices/gx-orderapi/src/main/java/com/sgcc/ywzt/orderapi/hsf/HsfOrderController.java:50>) |
| POST | `/hsf/order/queryAllOrder` | `HsfOrderController.queryAllOrder` | [源码](<E:/work/gxzd/orderservices/gx-orderapi/src/main/java/com/sgcc/ywzt/orderapi/hsf/HsfOrderController.java:74>) |

## gx-qfjs-syncsrv（23 条）

| HTTP | 服务内路径 | 类与方法 | 证据 |
| --- | --- | --- | --- |
| ANY | `/sync/ord-order-consume/save` | `OrdOrderConsumeController.sendMessage` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/controller/OrdOrderConsumeController.java:32>) |
| GET | `/sync/ord-order-consume/query` | `OrdOrderConsumeController.query` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/controller/OrdOrderConsumeController.java:61>) |
| ANY | `/_health_check` | `HealthController.health` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/HealthController.java:16>) |
| ANY | `/x_health_check` | `HealthController.executeRest` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/HealthController.java:21>) |
| GET | `/test/selectSumAmountByOuCode/{ouCode}` | `TestController.queryOrderErrorConsumeList` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:76>) |
| GET | `/test/getJcjcSumUnpaidAmount/{ouCode}` | `TestController.queryOrderErrorConsumeList` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:81>) |
| GET | `/test/queryOrdPreAuthRecordIdByTradeFlowNo/{tradeFlowNo}` | `TestController.queryOrderErrorConsumeList` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:86>) |
| POST | `/test/saveOrdPreAuthRecord` | `TestController.queryOrderErrorConsumeList` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:91>) |
| POST | `/test/queryOrderErrorConsumeList` | `TestController.queryOrderErrorConsumeList` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:100>) |
| GET | `/test/queryOrderErrorDetail/{id}` | `TestController.queryOrderErrorDetail` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:105>) |
| POST | `/test/queryOrderErrorEdit` | `TestController.queryOrderErrorEdit` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:110>) |
| POST | `/test/updateOrderError` | `TestController.updateOrderError` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:115>) |
| POST | `/test/updateServiceOrderError` | `TestController.updateServiceOrderError` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:120>) |
| POST | `/test/postPayPreOrder` | `TestController.queryOrderMeaBlack` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:125>) |
| POST | `/test/findOrderDetailByUser` | `TestController.queryOrderMeaBlack` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:130>) |
| GET | `/test/findUnPostPayOrder/{userId}` | `TestController.queryOrderMeaBlack` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:135>) |
| POST | `/test/findOrderElectricityPrice` | `TestController.queryOrderMeaBlack` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:140>) |
| POST | `/test/queryOrderMeaBlack` | `TestController.queryOrderMeaBlack` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:145>) |
| POST | `/test/queryGeneralOrderList` | `TestController.queryGeneralOrderList` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:150>) |
| POST | `/test/queryGeneralOrderDetail` | `TestController.queryGeneralOrderDetail` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:155>) |
| POST | `/test/findOrderByStakeAndChargePort` | `TestController.getRes` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:160>) |
| GET | `/test/queryHasOrderList/{userId}` | `TestController.queryHasOrderList` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:166>) |
| POST | `/test/jcjcPayOrder` | `TestController.jcjcPayOrder` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/web/TestController.java:177>) |
