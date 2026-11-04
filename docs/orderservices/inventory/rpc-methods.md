# HSF 绑定与实现方法候选

HSF XML中的provider/consumer是显式配置证据；实现类公开方法仅是候选，可能包含辅助方法，未取得外部interface时不能把每个方法都认定为正式RPC契约。未发现provider XML的工程不等于运行时没有服务，可能存在缺失资源或其他装配。

## 显式提供者绑定

| 模块 | 接口 | Bean | 来源 |
| --- | --- | --- | --- |
| gx-bill-calculatesrv | `com.bjgxzd.calculate.hsf.service.ICalculateOrderService` | `calculateOrderServiceImpl` | [源码](<E:/work/gxzd/orderservices/gx-bill-calculatesrv/src/main/resources/hsf-provider-beans.xml:11>) |
| gx-new-order | `com.sgcc.ywzt.neworder.api.hsf.IOverTimeOperationRecordHsfService` | `overTimeOperationRecordHsfServiceImpl` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/resources/hsf-provider-beans.xml:10>) |
| gx-new-order | `com.sgcc.ywzt.neworder.api.hsf.IOverTimeStationHsfService` | `overTimeStationHsfServiceImpl` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/resources/hsf-provider-beans.xml:11>) |
| gx-new-order | `com.sgcc.ywzt.neworder.api.hsf.IOverTimeOrderHsfService` | `overTimeOrderHsfServiceImpl` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/resources/hsf-provider-beans.xml:12>) |
| gx-new-order | `com.sgcc.ywzt.neworder.api.hsf.IOverTimeFeeModelHsfService` | `overTimeFeeModelHsfServiceImpl` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/resources/hsf-provider-beans.xml:13>) |
| gx-order-gatewaysrv | `com.bjgxzd.ordergateway.hsf.service.IOrderGatewayService` | `orderGatewayServiceImpl` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/resources/hsf-provider-beans.xml:10>) |
| gx-qfjs-syncsrv | `com.bjgxzd.qfjs.hsf.service.ISyncService` | `syncServiceImpl` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/resources/hsf-provider-beans.xml:10>) |
| gx-qfjs-syncsrv | `com.bjgxzd.qfjs.hsf.service.IQfjsOrderQueryService` | `qfjsOrderServiceImpl` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/resources/hsf-provider-beans.xml:11>) |
| gx-qfjs-syncsrv | `com.bjgxzd.qfjs.hsf.service.QfjsStakeStationService` | `qfjsStakeStationServiceImpl` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/resources/hsf-provider-beans.xml:12>) |
| gx-qfjs-syncsrv | `com.bjgxzd.qfjs.hsf.service.IQfjsUserQueryService` | `qfjsUserServiceImpl` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/resources/hsf-provider-beans.xml:13>) |
| gx-qfjs-syncsrv | `com.bjgxzd.qfjs.hsf.service.IPostPaymentService` | `postPaymentServiceImpl` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/resources/hsf-provider-beans.xml:14>) |
| gx-qfjs-syncsrv | `com.bjgxzd.qfjs.hsf.service.IJcjcAppPayService` | `jcjcAppPayServiceImpl` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/resources/hsf-provider-beans.xml:15>) |
| gx-qfjs-syncsrv | `com.bjgxzd.qfjs.hsf.service.QfjsAppOrderQueryService` | `qfjsAppOrderQueryServiceImpl` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/resources/hsf-provider-beans.xml:16>) |

## gx-bill-calculatesrv 的实现方法候选

| 实现类 | 方法 | 参数 | 来源 |
| --- | --- | --- | --- |
| `CalculateOrderServiceImpl` | `calculateOrderInfo` | `final CalculateOrder request` | [源码](<E:/work/gxzd/orderservices/gx-bill-calculatesrv/src/main/java/com/bjgxzd/calculate/service/CalculateOrderServiceImpl.java:38>) |
| `CalculateOrderServiceImpl` | `saveOrderProcess` | `final OrderChargingProcessItem item` | [源码](<E:/work/gxzd/orderservices/gx-bill-calculatesrv/src/main/java/com/bjgxzd/calculate/service/CalculateOrderServiceImpl.java:46>) |
| `CalculateOrderServiceImpl` | `findByTradeFlowNo` | `final String tradeFlowNo` | [源码](<E:/work/gxzd/orderservices/gx-bill-calculatesrv/src/main/java/com/bjgxzd/calculate/service/CalculateOrderServiceImpl.java:61>) |

## gx-new-order 的实现方法候选

| 实现类 | 方法 | 参数 | 来源 |
| --- | --- | --- | --- |
| `OverTimeFeeModelHsfServiceImpl` | `findById` | `final Long id` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeFeeModelHsfServiceImpl.java:46>) |
| `OverTimeFeeModelHsfServiceImpl` | `findByIdDetail` | `final Long id` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeFeeModelHsfServiceImpl.java:52>) |
| `OverTimeFeeModelHsfServiceImpl` | `createOverTimeFeeModel` | `final OverTimeFeeModelCreateRequest request` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeFeeModelHsfServiceImpl.java:89>) |
| `OverTimeFeeModelHsfServiceImpl` | `createOverTimeFeeModelList` | `final OverTimeFeeModelCreateListRequest request` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeFeeModelHsfServiceImpl.java:118>) |
| `OverTimeFeeModelHsfServiceImpl` | `updateOverTimeFeeModel` | `final OverTimeFeeModelUpdateRequest request` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeFeeModelHsfServiceImpl.java:153>) |
| `OverTimeFeeModelHsfServiceImpl` | `validOverTimeFeeModel` | `final Long id, final Long operator, final String operatorAccount` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeFeeModelHsfServiceImpl.java:185>) |
| `OverTimeFeeModelHsfServiceImpl` | `invalidOverTimeFeeModel` | `final Long id, final Long operator, final String operatorAccount` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeFeeModelHsfServiceImpl.java:197>) |
| `OverTimeFeeModelHsfServiceImpl` | `findByPage` | `final PageRequestWrapper<OverTimeFeeModelQueryRequest> query` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeFeeModelHsfServiceImpl.java:209>) |
| `OverTimeFeeModelHsfServiceImpl` | `batchValidAndInvalidFeeModel` | `final BatchInvalidRequest request` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeFeeModelHsfServiceImpl.java:241>) |
| `OverTimeOperationRecordHsfServiceImpl` | `findById` | `final Long id` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeOperationRecordHsfServiceImpl.java:26>) |
| `OverTimeOperationRecordHsfServiceImpl` | `createOverTimeOperationRecord` | `final OverTimeOperationRecordCreateRequest request` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeOperationRecordHsfServiceImpl.java:32>) |
| `OverTimeOperationRecordHsfServiceImpl` | `updateOverTimeOperationRecord` | `final OverTimeOperationRecordUpdateRequest request` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeOperationRecordHsfServiceImpl.java:37>) |
| `OverTimeOperationRecordHsfServiceImpl` | `findByPage` | `final PageRequestWrapper<OverTimeOperationRecordQueryRequest> query` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeOperationRecordHsfServiceImpl.java:44>) |
| `OverTimeOperationRecordHsfServiceImpl` | `queryStationOperationRecord` | `final Integer channel, final Long id` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeOperationRecordHsfServiceImpl.java:55>) |
| `OverTimeOrderHsfServiceImpl` | `findById` | `final Long id` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeOrderHsfServiceImpl.java:36>) |
| `OverTimeOrderHsfServiceImpl` | `createOverTimeOrder` | `final OverTimeOrderCreateRequest request` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeOrderHsfServiceImpl.java:42>) |
| `OverTimeOrderHsfServiceImpl` | `updateOverTimeOrder` | `final OverTimeOrderUpdateRequest request` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeOrderHsfServiceImpl.java:47>) |
| `OverTimeOrderHsfServiceImpl` | `findByPage` | `final PageRequestWrapper<OverTimeOrderQueryRequest> query` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeOrderHsfServiceImpl.java:54>) |
| `OverTimeOrderHsfServiceImpl` | `findGeneralOrderList` | `final Long userId, final Integer stateType` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeOrderHsfServiceImpl.java:109>) |
| `OverTimeOrderHsfServiceImpl` | `findOverTimeOrderDetail` | `final OverTimeOrderAppQueryRequest queryRequest` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeOrderHsfServiceImpl.java:115>) |
| `OverTimeOrderHsfServiceImpl` | `findOverTimeOrderByState` | `final Long userId, final Integer orderState` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeOrderHsfServiceImpl.java:144>) |
| `OverTimeOrderHsfServiceImpl` | `findOverTimeOrderByTradeFlowNo` | `final String tradeFlowNo, final Long userId` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeOrderHsfServiceImpl.java:150>) |
| `OverTimeOrderHsfServiceImpl` | `findDetailById` | `final Long id` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeOrderHsfServiceImpl.java:163>) |
| `OverTimeStationHsfServiceImpl` | `queryAssetsStationPage` | `final StationParamHSFBo stationParamHSFBoRequest` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeStationHsfServiceImpl.java:39>) |
| `OverTimeStationHsfServiceImpl` | `listUsrDistrictAll` | `` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeStationHsfServiceImpl.java:44>) |
| `OverTimeStationHsfServiceImpl` | `findById` | `final Long id` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeStationHsfServiceImpl.java:48>) |
| `OverTimeStationHsfServiceImpl` | `createOverTimeStationList` | `final OverTimeStationCreateListRequest request` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeStationHsfServiceImpl.java:54>) |
| `OverTimeStationHsfServiceImpl` | `updateOverTimeStation` | `final OverTimeStationUpdateRequest request` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeStationHsfServiceImpl.java:79>) |
| `OverTimeStationHsfServiceImpl` | `validOverTimeStation` | `final Long id` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeStationHsfServiceImpl.java:86>) |
| `OverTimeStationHsfServiceImpl` | `invalidOverTimeStation` | `final Long id` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeStationHsfServiceImpl.java:91>) |
| `OverTimeStationHsfServiceImpl` | `findByPage` | `final PageRequestWrapper<OverTimeStationQueryRequest> query` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeStationHsfServiceImpl.java:104>) |
| `OverTimeStationHsfServiceImpl` | `findByPageNoAddRule` | `final PageRequestWrapper<OverTimeStationQueryRequest> query` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeStationHsfServiceImpl.java:122>) |
| `OverTimeStationHsfServiceImpl` | `batchInvalidOverTimeStation` | `final BatchInvalidRequest batchInvalidRequest` | [源码](<E:/work/gxzd/orderservices/gx-new-order/src/main/java/com/sgcc/ywzt/order/hsf/OverTimeStationHsfServiceImpl.java:133>) |

## gx-order-coresrv 的实现方法候选

| 实现类 | 方法 | 参数 | 来源 |
| --- | --- | --- | --- |
| `OrderCoreServiceImpl` | `processQrCodePreAuthSuccess` | `final QrCodePreAuthSuccessRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/hsf/OrderCoreServiceImpl.java:114>) |
| `OrderCoreServiceImpl` | `processJcjcPreAuthSuccess` | `final JcjcPreAuthSuccessRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/hsf/OrderCoreServiceImpl.java:120>) |
| `OrderCoreServiceImpl` | `processOnlinePreAuthSuccess` | `final OnlinePreAuthSuccessRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/hsf/OrderCoreServiceImpl.java:126>) |
| `OrderCoreServiceImpl` | `processIotPreAuthSuccess` | `final IotPreAuthSuccessRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/hsf/OrderCoreServiceImpl.java:132>) |
| `OrderCoreServiceImpl` | `qrCodePayOnline` | `final QrCodePayOnlineRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/hsf/OrderCoreServiceImpl.java:138>) |
| `OrderCoreServiceImpl` | `accountPayOnline` | `final AccountPayOnlineRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/hsf/OrderCoreServiceImpl.java:194>) |
| `OrderCoreServiceImpl` | `jcjcPayOnline` | `final JcjcPayOnlineRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/hsf/OrderCoreServiceImpl.java:246>) |
| `OrderCoreServiceImpl` | `iotPayOnline` | `final IotPayOnlineRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/hsf/OrderCoreServiceImpl.java:295>) |
| `OrderCoreServiceImpl` | `cardPayOnline` | `final CardPayOnlineRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/hsf/OrderCoreServiceImpl.java:351>) |
| `OrderCoreServiceImpl` | `iotJcjcPayOnline` | `final IotJcjcPayOnlineRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/hsf/OrderCoreServiceImpl.java:377>) |
| `OrderCoreServiceImpl` | `iotCuoHeOnline` | `final IotCuoHeOnlineRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/hsf/OrderCoreServiceImpl.java:420>) |
| `OrderCoreServiceImpl` | `reverseHlhlPayOnline` | `final ReverseHlhtPayOnlineRequest reverseHlhtPayOnlineRequest` | [源码](<E:/work/gxzd/orderservices/gx-order-coresrv/src/main/java/com/bjgxzd/ordercore/hsf/OrderCoreServiceImpl.java:554>) |

## gx-order-gatewaysrv 的实现方法候选

| 实现类 | 方法 | 参数 | 来源 |
| --- | --- | --- | --- |
| `OrderGatewayServiceImpl` | `qrCodePreAuth` | `final StateGridChargeRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/service/OrderGatewayServiceImpl.java:66>) |
| `OrderGatewayServiceImpl` | `onlinePreAuth` | `final StateGridOnlineRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/service/OrderGatewayServiceImpl.java:102>) |
| `OrderGatewayServiceImpl` | `qrCodePostPayPreAuth` | `final StateGridChargePostPayRequest stateGridChargePostPayRequest` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/service/OrderGatewayServiceImpl.java:138>) |
| `OrderGatewayServiceImpl` | `onlinePostPayPreAuth` | `final StateGridOnlinePostPayRequest stateGridOnlinePostPayRequest` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/service/OrderGatewayServiceImpl.java:160>) |
| `OrderGatewayServiceImpl` | `generalPostPayPreAuth` | `final GeneralPostPayRequest generalPostPayRequest` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/service/OrderGatewayServiceImpl.java:182>) |
| `OrderGatewayServiceImpl` | `qrCodeIotPreAuth` | `final OrderIotAuthRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/service/OrderGatewayServiceImpl.java:208>) |
| `OrderGatewayServiceImpl` | `jcjcPreAuth` | `final JcjcAuthRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/service/OrderGatewayServiceImpl.java:244>) |
| `OrderGatewayServiceImpl` | `iotJcjcPreAuth` | `final IotJcjcAuthRequest iotJcjcAuthRequest` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/service/OrderGatewayServiceImpl.java:280>) |
| `OrderGatewayServiceImpl` | `iotCuoHePreAuth` | `final IotCuoHeAuthRequest iotCuoHeAuthRequest` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/service/OrderGatewayServiceImpl.java:320>) |
| `OrderGatewayServiceImpl` | `iotPostPayPreAuth` | `final IotPostPayAuthRequest request` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/service/OrderGatewayServiceImpl.java:356>) |
| `OrderGatewayServiceImpl` | `reverseHlhlPreAuth` | `final ReverseHlhlAuthRequest reverseHlhlAuthRequest` | [源码](<E:/work/gxzd/orderservices/gx-order-gatewaysrv/src/main/java/com/bjgxzd/ordergateway/service/OrderGatewayServiceImpl.java:384>) |

## gx-qfjs-syncsrv 的实现方法候选

| 实现类 | 方法 | 参数 | 来源 |
| --- | --- | --- | --- |
| `JcjcAppPayServiceImpl` | `jcjcPreOrder` | `AppPayRequest appPayRequest` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/JcjcAppPayServiceImpl.java:44>) |
| `JcjcAppPayServiceImpl` | `jcjcUnPreOrder` | `AppPayRequest appPayRequest` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/JcjcAppPayServiceImpl.java:57>) |
| `JcjcAppPayServiceImpl` | `jcjcPayOrder` | `AppPayRequest appPayRequest` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/JcjcAppPayServiceImpl.java:79>) |
| `PostPaymentServiceImpl` | `postPayPreOrder` | `PostPayPreOrderRequest postPayPreOrderRequest` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/PostPaymentServiceImpl.java:66>) |
| `PostPaymentServiceImpl` | `prePayBankOrder` | `PostPayPreOrderRequest postPayPreOrderRequest` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/PostPaymentServiceImpl.java:78>) |
| `PostPaymentServiceImpl` | `prePayBankOrderCancel` | `PrePayBankOrderCancelRequest payBankOrderCancelRequest` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/PostPaymentServiceImpl.java:92>) |
| `PostPaymentServiceImpl` | `saveOrderConsumeAndDiscountDetailAndPreAuthRecordItem` | `OrdOrderConsume ordOrderConsume, OrdOrderDiscountsDetail orderDiscountsDetailItem` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/PostPaymentServiceImpl.java:130>) |
| `PostPaymentServiceImpl` | `ordOrderDiscountsDetailProcess` | `OrdOrderConsume orderConsume, OrdOrderDiscountsDetail ordOrderDiscountsDetail` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/PostPaymentServiceImpl.java:198>) |
| `QfjsAppOrderQueryServiceImpl` | `findOrderDetailByUser` | `OrderQueryItem orderQueryItem` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsAppOrderQueryServiceImpl.java:107>) |
| `QfjsAppOrderQueryServiceImpl` | `findUnPostPayOrder` | `Integer userId` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsAppOrderQueryServiceImpl.java:175>) |
| `QfjsAppOrderQueryServiceImpl` | `findOrderElectricityPrice` | `String tradeFlowNo, String stakeNo` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsAppOrderQueryServiceImpl.java:199>) |
| `QfjsAppOrderQueryServiceImpl` | `queryGeneralOrderList` | `GeneralOrderQueryItem generalOrderQueryItem` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsAppOrderQueryServiceImpl.java:228>) |
| `QfjsAppOrderQueryServiceImpl` | `queryGeneralOrderDetail` | `OrderQueryItem orderQueryItem` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsAppOrderQueryServiceImpl.java:300>) |
| `QfjsAppOrderQueryServiceImpl` | `queryHasOrderList` | `QueryOrderItem list` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsAppOrderQueryServiceImpl.java:328>) |
| `QfjsAppOrderQueryServiceImpl` | `findOrderDetailByUserNotGreen` | `OrdOrderConsume orderConsume, OrderQueryItem orderQueryItem` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsAppOrderQueryServiceImpl.java:360>) |
| `QfjsOrderServiceImpl` | `getOrderConsume` | `OrderConsumeRequest orderConsumeRequest` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:58>) |
| `QfjsOrderServiceImpl` | `getStakeByStakeNo` | `String stakeNo` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:65>) |
| `QfjsOrderServiceImpl` | `queryTobePaidOrderNum` | `OrderToBePaidRequest request` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:71>) |
| `QfjsOrderServiceImpl` | `hasPostPayOrder` | `Integer userId` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:80>) |
| `QfjsOrderServiceImpl` | `getOrdPostPaidSumAmountByOuCode` | `String ouCode` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:107>) |
| `QfjsOrderServiceImpl` | `selectJcjcOrderCount` | `Integer userId, String startTime, String endTime` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:112>) |
| `QfjsOrderServiceImpl` | `getUnPaidOrderCount` | `String ouCode` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:116>) |
| `QfjsOrderServiceImpl` | `selectUnPaidOrderByUser` | `Integer userId` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:120>) |
| `QfjsOrderServiceImpl` | `getOrderCountByStakeNoAndChargePort` | `OrderConsumeRequest orderConsumeRequest` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:124>) |
| `QfjsOrderServiceImpl` | `getJcjcSumUnpaidAmount` | `String ouCode` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:128>) |
| `QfjsOrderServiceImpl` | `findUnPayOrderCount` | `Integer userId` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:133>) |
| `QfjsOrderServiceImpl` | `findOrderByStakeAndChargePort` | `OrderStakePortRequest request` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:139>) |
| `QfjsOrderServiceImpl` | `hasUnPayOnlineOrder` | `Integer userId` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:158>) |
| `QfjsOrderServiceImpl` | `hasToBePaidOrderByOuCode` | `String ouCode` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:176>) |
| `QfjsOrderServiceImpl` | `getOrdPostPaidSumAmountByUserId` | `Long userId` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:185>) |
| `QfjsOrderServiceImpl` | `selectAllUnPaidOrderByUser` | `Integer userId` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:190>) |
| `QfjsOrderServiceImpl` | `hasAllUnPayOnlineOrder` | `Integer userId` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:194>) |
| `QfjsOrderServiceImpl` | `getAllOrdPostPaidSumAmountByUserId` | `Long userId` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:204>) |
| `QfjsOrderServiceImpl` | `getAllSumUnpaidAmount` | `String ouCode` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsOrderServiceImpl.java:209>) |
| `QfjsStakeStationServiceImpl` | `queryStakeStationByStakeNo` | `String stakeNo` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsStakeStationServiceImpl.java:25>) |
| `QfjsUserServiceImpl` | `getUserInfoByPhone` | `String phone` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsUserServiceImpl.java:29>) |
| `QfjsUserServiceImpl` | `getCusCorp` | `String ouCode` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QfjsUserServiceImpl.java:73>) |
| `QueryServiceImpl` | `getOrderConsumeById` | `QueryOrderRequest orderRequest` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/QueryServiceImpl.java:22>) |
| `SyncServiceImpl` | `queryOrderByCondition` | `OrderConsumeRequest request` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:217>) |
| `SyncServiceImpl` | `queryModelRuleByCondition` | `String modelId` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:224>) |
| `SyncServiceImpl` | `queryConfigDetailByName` | `String name` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:234>) |
| `SyncServiceImpl` | `saveOrUpdateOrderConsume` | `OrderConsumeItem item` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:244>) |
| `SyncServiceImpl` | `saveOrUpdateBalanceError` | `OrderBalanceErrorHandleItem item` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:291>) |
| `SyncServiceImpl` | `queryModelStakeRelByParam` | `String stakeNo` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:297>) |
| `SyncServiceImpl` | `queryReplacePay` | `OrderReplacePayRequest request` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:306>) |
| `SyncServiceImpl` | `saveChargingProcessNew` | `OrderChargingProcessRequest item` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:313>) |
| `SyncServiceImpl` | `saveOrderMeaDetail` | `OrderMeaDetailItem item` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:328>) |
| `SyncServiceImpl` | `updateOrderMeaDetail` | `OrderMeaDetailItem item` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:334>) |
| `SyncServiceImpl` | `saveOrderDiscountsDetailBatch` | `List<OrderDiscountsDetailItem> itemList` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:343>) |
| `SyncServiceImpl` | `saveOrderPostPaid` | `OrderPostPaidItem item` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:348>) |
| `SyncServiceImpl` | `UpdateOrderPostPaid` | `OrderPostPaidItem item` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:353>) |
| `SyncServiceImpl` | `saveOrderPerferExp` | `OrderPerferExpItem item` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:360>) |
| `SyncServiceImpl` | `saveOrderBalanceErrorHandle` | `OrderBalanceErrorHandleItem item` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:364>) |
| `SyncServiceImpl` | `savePayOnlineContext` | `PayOnlineContextItem context` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:371>) |
| `SyncServiceImpl` | `updateOrderConsume` | `OrderConsumeItem orderConsumeItem` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:387>) |
| `SyncServiceImpl` | `saveOrderErr` | `PayOnlineContextItem context` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:394>) |
| `SyncServiceImpl` | `saveOrderPerfer` | `PayOnlineContextItem context` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:405>) |
| `SyncServiceImpl` | `saveOrderBalanceError` | `PayOnlineContextItem context` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:415>) |
| `SyncServiceImpl` | `saveOrderReplacePay` | `PayOnlineContextItem context` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:429>) |
| `SyncServiceImpl` | `saveOrderPostPaid` | `PayOnlineContextItem context` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:441>) |
| `SyncServiceImpl` | `saveOrderDiscounts` | `PayOnlineContextItem context` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:452>) |
| `SyncServiceImpl` | `saveOrderConsume` | `OrderConsumeItem orderConsumeItem` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:465>) |
| `SyncServiceImpl` | `saveOrderMeaDetail` | `PayOnlineContextItem context, OrderConsumeItem orderConsumeItem` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:475>) |
| `SyncServiceImpl` | `saveOrUpdateOrderMeaBlack` | `OrdOrderMeaBlackItem meaBlackContext` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:497>) |
| `SyncServiceImpl` | `queryOrderFreezeReturnByTradeFlowNoAndUserId` | `OrderFreezeReturnItem orderFreezeReturnItem` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:508>) |
| `SyncServiceImpl` | `saveOrUpdateOrderFreezeReturn` | `OrderFreezeReturnItem orderFreezeReturnItem` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:517>) |
| `SyncServiceImpl` | `queryOrderMeaGrey` | `String tradeFlowNo` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:522>) |
| `SyncServiceImpl` | `queryCardGreyUnlockRec` | `CardGreyUnlockRecItem unlockRecItem` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:530>) |
| `SyncServiceImpl` | `saveOrUpdateOrderError` | `OrdOrderErrItem item` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:537>) |
| `SyncServiceImpl` | `queryOrderErrorList` | `OrdOrderErrItem item` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:542>) |
| `SyncServiceImpl` | `queryOrderMeaBlack` | `OrdOrderMeaBlackItem meaBlackItem` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:549>) |
| `SyncServiceImpl` | `creatCardBlackListItem` | `CardBlackListItem cardBlackListItem` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:564>) |
| `SyncServiceImpl` | `queryOrdPreAuthRecordIdByTradeFlowNo` | `PreAuthRecordItem preAuthRecordItem` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:569>) |
| `SyncServiceImpl` | `saveOrdPreAuthRecord` | `PayOnlineContextItem context` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:578>) |
| `SyncServiceImpl` | `queryOrderErrorConsumeList` | `OrderErrConsumeRequest request` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:585>) |
| `SyncServiceImpl` | `queryOrderErrorDetail` | `Integer orderId` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:589>) |
| `SyncServiceImpl` | `queryOrderErrorEdit` | `String tradeFlowNo` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:606>) |
| `SyncServiceImpl` | `updateOrderError` | `OrderErrCheckMeaDetailItem orderErrCheckMeaDetailItem` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:617>) |
| `SyncServiceImpl` | `updateServiceOrderError` | `Integer orderCheckMeaId, Integer orderErrorId, Integer currentUserId` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:627>) |
| `SyncServiceImpl` | `receiptPayUpdateOrder` | `PayOnlineContextItem context` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:637>) |
| `SyncServiceImpl` | `queryOrderMeaDetail` | `String tradeFlowNo` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:646>) |
| `SyncServiceImpl` | `saveOrderConsumeExtension` | `OrderConsumeExtensionItem item` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:651>) |
| `SyncServiceImpl` | `updateOrderConsumeExtension` | `String sellerUserId, String tradeFlowNo` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:663>) |
| `SyncServiceImpl` | `saveBatchOrdDivideProfit` | `List<OrdDivideProfitItem> items` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:672>) |
| `SyncServiceImpl` | `updateOrdDivideProfit` | `List<OrdDivideProfitItem> items` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:685>) |
| `SyncServiceImpl` | `querySysDictByStopReason` | `String dictKey` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:698>) |
| `SyncServiceImpl` | `saveOrUpdateOrderDiscounts` | `PayOnlineContextItem context` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:720>) |
| `SyncServiceImpl` | `queryOrdPreAuthRecordIdByTradeFlowNo` | `String tradeFlowNo` | [源码](<E:/work/gxzd/orderservices/gx-qfjs-syncsrv/src/main/java/com/sgcc/syncsrv/hsf/SyncServiceImpl.java:768>) |
