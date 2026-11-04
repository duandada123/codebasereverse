# 实体表与声明字段索引

本文件仅反映显式 @Table 映射及实体本类字段。Java 字段不等于已确认物理列；命名策略、DDL、继承字段、SQL 类型、精度、长度、默认值、外键与索引均须另外核验。下表中这些未核验属性统一为 unknown。没有 @Table 的 JDBC 源对象另见 sql-table-candidates.csv。

## order_apply_change_record

模块：`gx-invoice-centersrv`；实体：`OrderApplyChangeRecord`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/OrderApplyChangeRecord.java:16>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `applyFlowNo` | `String` | unknown |

## order_apply_invoice_item

模块：`gx-invoice-centersrv`；实体：`OrderApplyInvoiceItem`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/OrderApplyInvoiceItem.java:17>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `orderApplyRecordId` | `Long` | unknown |
| `applyFlowNo` | `Long` | unknown |
| `goodsName` | `String` | unknown |
| `goodsCode` | `String` | unknown |
| `rateCategoryCode` | `String` | unknown |
| `taxRate` | `BigDecimal` | unknown |
| `taxCategory` | `String` | unknown |
| `amount` | `BigDecimal` | unknown |
| `displayName` | `String` | unknown |
| `count` | `Integer` | unknown |
| `itemUnit` | `String` | unknown |

## order_apply_record

模块：`gx-invoice-centersrv`；实体：`OrderApplyRecord`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/OrderApplyRecord.java:40>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `applyFlowNo` | `Long` | unknown |
| `bizSystemCode` | `String` | unknown |
| `tradeTypeCode` | `String` | unknown |
| `tradeTypeName` | `String` | unknown |
| `tradeFlowNo` | `String` | unknown |
| `validStatus` | `ValidStatus` | unknown |
| `makeOutAmount` | `BigDecimal` | unknown |
| `unMakeOutAmount` | `BigDecimal` | unknown |
| `makeOutList` | `List<PayItem>` | unknown |
| `unMakeOutList` | `List<PayItem>` | unknown |
| `ouCode` | `String` | unknown |
| `corpOuCode` | `String` | unknown |
| `merchantName` | `String` | unknown |
| `makeOutStatus` | `MakeOutStatus` | unknown |
| `name` | `String` | unknown |
| `taxNo` | `String` | unknown |
| `addressPhone` | `String` | unknown |
| `bankAccount` | `String` | unknown |
| `userId` | `String` | unknown |
| `organizationCode` | `String` | unknown |

## audit_log

模块：`gx-invoice-centersrv`；实体：`AuditLog`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/audit/AuditLog.java:18>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `operateUser` | `String` | unknown |
| `loginIp` | `String` | unknown |
| `methodName` | `String` | unknown |
| `duration` | `BigDecimal` | unknown |
| `operateUrl` | `String` | unknown |
| `operateTime` | `Long` | unknown |
| `operateEndTime` | `Long` | unknown |
| `functionName` | `String` | unknown |
| `paramDetail` | `String` | unknown |

## config_dict

模块：`gx-invoice-centersrv`；实体：`ConfigDict`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/configdict/ConfigDict.java:18>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `dictKey` | `String` | unknown |
| `dictValue` | `String` | unknown |
| `dictValueCode` | `Integer` | unknown |
| `remark` | `String` | unknown |

## corp_subject

模块：`gx-invoice-centersrv`；实体：`CorpSubject`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/corpsubject/CorpSubject.java:24>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `ouCode` | `String` | unknown |
| `merchantName` | `String` | unknown |
| `merchantType` | `MerchantType` | unknown |
| `organizationCode` | `String` | unknown |
| `corpName` | `String` | unknown |
| `taxNo` | `String` | unknown |
| `registerAddress` | `String` | unknown |
| `registerPhone` | `String` | unknown |
| `openBank` | `String` | unknown |
| `bankAccount` | `String` | unknown |
| `businessLicensePicUrl` | `String` | unknown |
| `receiver` | `String` | unknown |
| `phone` | `String` | unknown |
| `postAddress` | `String` | unknown |
| `tips` | `String` | unknown |
| `generalInvoicesMinAmount` | `BigDecimal` | unknown |
| `generalInvoicesMaxAmount` | `BigDecimal` | unknown |
| `specialInvoicesMinAmount` | `BigDecimal` | unknown |
| `specialInvoicesMaxAmount` | `BigDecimal` | unknown |
| `generalInvoicesType` | `ValueStyle` | unknown |
| `specialInvoicesType` | `ValueStyle` | unknown |
| `validStatus` | `ValidStatus` | unknown |

## express_info

模块：`gx-invoice-centersrv`；实体：`ExpressInfo`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/corpsubject/ExpressInfo.java:23>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `address` | `String` | unknown |
| `email` | `String` | unknown |
| `validStatus` | `ValidStatus` | unknown |
| `defaultFlag` | `BitFlag` | unknown |

## history_customer_info

模块：`gx-invoice-centersrv`；实体：`HistoryCustomerInfo`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/historycustomer/HistoryCustomerInfo.java:16>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `customerName` | `String` | unknown |
| `customerTaxNo` | `String` | unknown |
| `customerAddress` | `String` | unknown |
| `customerPhone` | `String` | unknown |
| `customerOpenBank` | `String` | unknown |
| `customerAccount` | `String` | unknown |
| `email` | `String` | unknown |
| `address` | `String` | unknown |

## invoice_config

模块：`gx-invoice-centersrv`；实体：`InvoiceConfig`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoiceconfig/InvoiceConfig.java:20>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `tradeTypeCode` | `String` | unknown |
| `tradeTypeName` | `String` | unknown |
| `payTypeCode` | `String` | unknown |
| `makeOutFlag` | `BitFlag` | unknown |
| `makeOutStr` | `String` | unknown |
| `payName` | `String` | unknown |

## invoice_rate

模块：`gx-invoice-centersrv`；实体：`InvoiceRate`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerate/InvoiceRate.java:23>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `validStatus` | `ValidStatus` | unknown |
| `tradeTypeCode` | `String` | unknown |
| `merchantType` | `MerchantType` | unknown |
| `tradeTypeName` | `String` | unknown |
| `registerNo` | `String` | unknown |
| `merchantName` | `String` | unknown |
| `ouCode` | `String` | unknown |
| `remark` | `String` | unknown |

## invoice_rate_item

模块：`gx-invoice-centersrv`；实体：`InvoiceRateItem`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerate/InvoiceRateItem.java:17>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `ouCode` | `String` | unknown |
| `tradeTypeCode` | `String` | unknown |
| `invoiceRateId` | `Long` | unknown |
| `goodsName` | `String` | unknown |
| `goodsCode` | `String` | unknown |
| `rateCategoryCode` | `String` | unknown |
| `taxRate` | `BigDecimal` | unknown |
| `taxCategory` | `String` | unknown |
| `displayName` | `String` | unknown |

## invoice_audit_record

模块：`gx-invoice-centersrv`；实体：`InvoiceAuditRecord`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceAuditRecord.java:14>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `invoiceRecordId` | `Long` | unknown |
| `operateUser` | `String` | unknown |
| `reason` | `String` | unknown |
| `applyFlowNo` | `String` | unknown |

## invoice_change_record

模块：`gx-invoice-centersrv`；实体：`InvoiceChangeRecord`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceChangeRecord.java:14>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `invoiceKind` | `InvoiceKind` | unknown |
| `pdfUrl` | `String` | unknown |
| `orderNo` | `String` | unknown |
| `invoiceNo` | `String` | unknown |
| `invoiceId` | `String` | unknown |
| `invoiceCode` | `String` | unknown |
| `invoiceDate` | `String` | unknown |
| `invoiceStatus` | `String` | unknown |
| `cancelReason` | `String` | unknown |
| `ossUrl` | `String` | unknown |

## invoice_express_record

模块：`gx-invoice-centersrv`；实体：`InvoiceExpressRecord`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceExpressRecord.java:14>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `invoiceRecordId` | `Long` | unknown |
| `expressName` | `String` | unknown |
| `expressNo` | `Integer` | unknown |
| `expressOrderNo` | `String` | unknown |
| `operateUser` | `String` | unknown |
| `email` | `String` | unknown |
| `receiver` | `String` | unknown |
| `receiverPhone` | `String` | unknown |
| `receiverAddress` | `String` | unknown |
| `remark` | `String` | unknown |

## invoice_order_rel

模块：`gx-invoice-centersrv`；实体：`InvoiceOrderRel`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceOrderRel.java:17>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `invoiceRecordId` | `Long` | unknown |
| `orderApplyId` | `Long` | unknown |
| `invoiceApplyFlowNo` | `String` | unknown |
| `orderApplyFlowNo` | `Long` | unknown |
| `orderNo` | `String` | unknown |
| `invoiceStyle` | `InvoiceStyle` | unknown |

## invoice_record

模块：`gx-invoice-centersrv`；实体：`InvoiceRecord`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceRecord.java:35>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `validStatus` | `ValidStatus` | unknown |
| `operateUser` | `String` | unknown |
| `invoiceType` | `InvoiceType` | unknown |
| `invoiceAmount` | `BigDecimal` | unknown |
| `applyBatchNo` | `Long` | unknown |
| `indexNo` | `Integer` | unknown |
| `applyFlowNo` | `String` | unknown |
| `applyChannelNo` | `String` | unknown |
| `name` | `String` | unknown |
| `taxNo` | `String` | unknown |
| `addressPhone` | `String` | unknown |
| `bankAccount` | `String` | unknown |
| `organizationCode` | `String` | unknown |
| `ouCode` | `String` | unknown |
| `drawer` | `String` | unknown |
| `reviewer` | `String` | unknown |
| `payee` | `String` | unknown |
| `customerName` | `String` | unknown |
| `customerTaxNo` | `String` | unknown |
| `customerAddress` | `String` | unknown |
| `customerPhone` | `String` | unknown |
| `customerOpenBank` | `String` | unknown |
| `customerAccount` | `String` | unknown |
| `auditStatus` | `AuditStatus` | unknown |
| `orderNo` | `String` | unknown |
| `email` | `String` | unknown |
| `address` | `String` | unknown |
| `expressFlag` | `BitFlag` | unknown |
| `invoiceStyle` | `InvoiceStyle` | unknown |
| `invoiceStatus` | `InvoiceStatus` | unknown |
| `userId` | `String` | unknown |
| `invoiceTitleType` | `InvoiceTitleType` | unknown |
| `originApplyFlowNo` | `String` | unknown |
| `tradeTypeCode` | `String` | unknown |
| `reOpenFlag` | `BitFlag` | unknown |
| `applyUrl` | `String` | unknown |
| `invoicePhone` | `String` | unknown |
| `invoiceCard` | `String` | unknown |
| `invoiceCorpUserNo` | `String` | unknown |
| `userName` | `String` | unknown |

## invoice_record_item

模块：`gx-invoice-centersrv`；实体：`InvoiceRecordItem`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceRecordItem.java:16>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `invoiceRecordId` | `Long` | unknown |
| `applyBatchNo` | `Long` | unknown |
| `applyFlowNo` | `String` | unknown |
| `goodsName` | `String` | unknown |
| `goodsCode` | `String` | unknown |
| `rateCategoryCode` | `String` | unknown |
| `taxRate` | `BigDecimal` | unknown |
| `taxCategory` | `String` | unknown |
| `amount` | `BigDecimal` | unknown |
| `displayName` | `String` | unknown |
| `count` | `Integer` | unknown |
| `itemUnit` | `String` | unknown |
| `lineCode` | `Integer` | unknown |

## invoice_reopen_record

模块：`gx-invoice-centersrv`；实体：`InvoiceReopenRecord`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceReopenRecord.java:11>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `applyFlowNo` | `String` | unknown |
| `requestJson` | `String` | unknown |
| `reason` | `String` | unknown |
| `invoiceApplyUrl` | `String` | unknown |

## invoice_result

模块：`gx-invoice-centersrv`；实体：`InvoiceResult`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceResult.java:17>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `applyFlowNo` | `String` | unknown |
| `result` | `String` | unknown |
| `resultFlag` | `BitFlag` | unknown |
| `bizType` | `BizType` | unknown |

## sys_org

模块：`gx-invoice-centersrv`；实体：`SysOrg`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/merchant/SysOrg.java:7>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `id` | `Long` | unknown |
| `ouCode` | `String` | unknown |
| `parentOuCode` | `String` | unknown |
| `leafFlag` | `String` | unknown |
| `ouProp` | `Integer` | unknown |
| `ouType` | `Integer` | unknown |
| `standardCode` | `String` | unknown |
| `ouLevel` | `Integer` | unknown |
| `ouName` | `String` | unknown |
| `shortName` | `String` | unknown |
| `engName` | `String` | unknown |
| `ouLabel` | `String` | unknown |
| `regChannel` | `Integer` | unknown |
| `state` | `Integer` | unknown |
| `childOuCode` | `String` | unknown |
| `thirdMertNo` | `String` | unknown |

## rate_config

模块：`gx-invoice-centersrv`；实体：`RateConfig`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/rateconfig/RateConfig.java:19>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `goodsName` | `String` | unknown |
| `goodsCode` | `String` | unknown |
| `rateCategoryCode` | `String` | unknown |
| `validStatus` | `ValidStatus` | unknown |
| `taxRate` | `BigDecimal` | unknown |
| `taxCategory` | `String` | unknown |
| `tradeTypeCode` | `String` | unknown |
| `tradeTypeName` | `String` | unknown |
| `ouCode` | `String` | unknown |
| `remark` | `String` | unknown |
| `displayName` | `String` | unknown |

## request_record

模块：`gx-invoice-centersrv`；实体：`RequestRecord`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/request/RequestRecord.java:22>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `className` | `String` | unknown |
| `requestParam` | `String` | unknown |
| `validStatus` | `ValidStatus` | unknown |

## trade_subject_router

模块：`gx-invoice-centersrv`；实体：`TradeSubjectRouter`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/traderouter/TradeSubjectRouter.java:24>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `tradeTypeCode` | `String` | unknown |
| `tradeTypeName` | `String` | unknown |
| `merchantType` | `MerchantType` | unknown |
| `ouCode` | `String` | unknown |
| `merchantName` | `String` | unknown |
| `invoiceOuCode` | `String` | unknown |
| `invoiceMerchantType` | `MerchantType` | unknown |
| `invoiceMerchantName` | `String` | unknown |
| `validStatus` | `ValidStatus` | unknown |
| `remark` | `String` | unknown |
| `validTime` | `Long` | unknown |

## trade_subject

模块：`gx-invoice-centersrv`；实体：`TradeSubject`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/tradesubject/TradeSubject.java:16>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `tradeTypeCode` | `String` | unknown |
| `tradeTypeName` | `String` | unknown |

## user_invoice_router

模块：`gx-invoice-centersrv`；实体：`UserInvoiceRouter`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/userrouter/UserInvoiceRouter.java:24>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `tradeTypeCode` | `String` | unknown |
| `tradeTypeName` | `String` | unknown |
| `accountTypeCode` | `String` | unknown |
| `account` | `String` | unknown |
| `merchantType` | `MerchantType` | unknown |
| `ouCode` | `String` | unknown |
| `merchantName` | `String` | unknown |
| `applyFileUrl` | `String` | unknown |
| `remark` | `String` | unknown |
| `validStatus` | `ValidStatus` | unknown |
| `auditStatus` | `AuditStatus` | unknown |
| `reason` | `String` | unknown |
| `lastAuditTime` | `Long` | unknown |
| `lastValidTime` | `Long` | unknown |

## invoice_apply_record

模块：`gx-invoice-thirdsrv`；实体：`InvoiceApplyRecord`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-thirdsrv/src/main/java/com/sgcc/ywzt/invoice/third/domain/applyrecord/InvoiceApplyRecord.java:24>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `orderNo` | `String` | unknown |
| `organizationCode` | `String` | unknown |
| `invoiceType` | `String` | unknown |
| `validStatus` | `ValidStatus` | unknown |
| `downloadStatus` | `DownloadStatus` | unknown |

## email_config

模块：`gx-invoice-thirdsrv`；实体：`EmailConfig`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-thirdsrv/src/main/java/com/sgcc/ywzt/invoice/third/domain/emailconfig/EmailConfig.java:21>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `merchantName` | `String` | unknown |
| `ouCode` | `String` | unknown |
| `theme` | `String` | unknown |
| `emailContent` | `String` | unknown |
| `accountList` | `List<EmailAccount>` | unknown |

## email_record

模块：`gx-invoice-thirdsrv`；实体：`EmailRecord`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-thirdsrv/src/main/java/com/sgcc/ywzt/invoice/third/domain/emailrecord/EmailRecord.java:23>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `applyFlowNo` | `String` | unknown |
| `sendFlowNo` | `String` | unknown |
| `invoiceCode` | `String` | unknown |
| `invoiceNo` | `String` | unknown |
| `invoiceAmount` | `String` | unknown |
| `pdfUrl` | `String` | unknown |
| `invoiceType` | `InvoiceType` | unknown |
| `toMail` | `String` | unknown |
| `ouName` | `String` | unknown |
| `ouCode` | `String` | unknown |
| `fromEmail` | `String` | unknown |
| `sendStatus` | `SendStatusEnum` | unknown |
| `sendTime` | `Long` | unknown |

## invoice_info

模块：`gx-invoice-thirdsrv`；实体：`InvoiceInfo`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-thirdsrv/src/main/java/com/sgcc/ywzt/invoice/third/domain/invoiceinfo/InvoiceInfo.java:13>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `orderNo` | `String` | unknown |
| `invoiceId` | `String` | unknown |
| `invoiceCode` | `String` | unknown |
| `invoiceNo` | `String` | unknown |
| `invoiceDate` | `String` | unknown |
| `invoiceStatus` | `String` | unknown |
| `invoiceType` | `String` | unknown |
| `totalAmount` | `String` | unknown |
| `tax` | `String` | unknown |
| `invoiceKind` | `String` | unknown |
| `cancelReason` | `String` | unknown |
| `pdfUrl` | `String` | unknown |
| `ossUrl` | `String` | unknown |

## log_record

模块：`gx-invoice-thirdsrv`；实体：`LogRecord`；[源码](<E:/work/gxzd/invoiceservices/gx-invoice-thirdsrv/src/main/java/com/sgcc/ywzt/invoice/third/domain/logrecord/LogRecord.java:15>)。

| Java 字段 | Java 类型 | 物理列 / SQL 类型 / 约束 |
| --- | --- | --- |
| `orderNo` | `String` | unknown |
| `methodName` | `String` | unknown |
| `requestParam` | `String` | unknown |
| `responseParam` | `String` | unknown |
| `validStatus` | `ValidStatus` | unknown |
