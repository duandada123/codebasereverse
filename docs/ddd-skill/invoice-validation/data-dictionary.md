# D5 源码字段字典

日期：2026-11-05。依据 30 个显式 @Table 实体逐字段提取；这是源码声明，不是生产 DDL。

字段意义取自 @FieldDesc；没有说明时标 U，不从字段名猜测已确认业务规则。未显式指定的物理列名、SQL 类型、可空、唯一及索引均 U。Java 声明初值不等于数据库默认值；init() 的条件初始化另见主设计。

此表只列各类自身声明字段。BaseJpaAggregate 继承字段另见 data-and-implementation.md 的基类核对，不将 SZ 基类自动填为旧 GX DDL。方法中的初始化、运行命名策略、自动应用的转换器、XML 映射及实际数据库约束不由本脚本解析。

机器可读结果：[data-fields.csv](data-fields.csv)；证据指纹：[data-source-manifest.json](data-source-manifest.json)。

## order_apply_change_record — OrderApplyChangeRecord

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/OrderApplyChangeRecord.java:16)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| applyFlowNo / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |

## order_apply_invoice_item — OrderApplyInvoiceItem

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/OrderApplyInvoiceItem.java:17)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| orderApplyRecordId / Long | 订单申请id | U / U | U / U / not_declared_on_field | U | none_declared / U |
| applyFlowNo / Long | 订单申请流水号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| goodsName / String | 商品名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| goodsCode / String | 商品编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| rateCategoryCode / String | 税收分类编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| taxRate / BigDecimal | 税率 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| taxCategory / String | 税收分类 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| amount / BigDecimal | 金额 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| displayName / String | 发票显示名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| count / Integer | 数量 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| itemUnit / String | 单位 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## order_apply_record — OrderApplyRecord

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/OrderApplyRecord.java:40)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| applyFlowNo / Long | 申请流水号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| bizSystemCode / String | 业务系统编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| tradeTypeCode / String | 交易类型编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| tradeTypeName / String | 交易类型名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| tradeFlowNo / String | 交易流水号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| validStatus / ValidStatus | 是否有效 | U / U | U / U / not_declared_on_field | ValidStatusConverter.class | none_declared / U |
| makeOutAmount / BigDecimal | 开票金额 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| unMakeOutAmount / BigDecimal | 不可开票金额 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| makeOutList / List<PayItem> | 可开票明细 | U / text | U / U / not_declared_on_field | PayItemListConverter.class | none_declared / U |
| unMakeOutList / List<PayItem> | 不可开票明细 | U / text | U / U / not_declared_on_field | PayItemListConverter.class | none_declared / U |
| ouCode / String | 交易主体编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| corpOuCode / String | 开票主体商户编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| merchantName / String | 交易商户名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| makeOutStatus / MakeOutStatus | 开票状态 | U / U | U / U / not_declared_on_field | MakeOutStatusConverter.class | none_declared / U |
| name / String | 名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| taxNo / String | 纳税人识别号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| addressPhone / String | 地址及电话 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| bankAccount / String | 银行及账号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| userId / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| organizationCode / String | 组织机构代码 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## audit_log — AuditLog

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/audit/AuditLog.java:18)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| operateUser / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| loginIp / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| methodName / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| duration / BigDecimal | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| operateUrl / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| operateTime / Long | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| operateEndTime / Long | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| functionName / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| paramDetail / String | U | U / mediumtext | U / U / not_declared_on_field | U | none_declared / U |

## config_dict — ConfigDict

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/configdict/ConfigDict.java:18)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| dictKey / String | 字典的key | U / U | U / U / not_declared_on_field | U | none_declared / U |
| dictValue / String | 字典值 | U / text | U / U / not_declared_on_field | U | none_declared / U |
| dictValueCode / Integer | 字典码值 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| remark / String | 备注 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## corp_subject — CorpSubject

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/corpsubject/CorpSubject.java:24)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| ouCode / String | 商户编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| merchantName / String | 商户名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| merchantType / MerchantType | 商户类型 | U / U | U / U / not_declared_on_field | MerchantTypeConverter.class | none_declared / U |
| organizationCode / String | 金税公司代码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| corpName / String | 公司名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| taxNo / String | 纳税人识别号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| registerAddress / String | 注册地址 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| registerPhone / String | 注册电话 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| openBank / String | 开户银行 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| bankAccount / String | 银行账户 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| businessLicensePicUrl / String | 营业执照照片地址 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| receiver / String | 收信人 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| phone / String | 联系电话 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| postAddress / String | 邮寄地址 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| tips / String | 注意事项 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| generalInvoicesMinAmount / BigDecimal | 增值税普通发票金额最小值 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| generalInvoicesMaxAmount / BigDecimal | 增值税普通发票金额最大值 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| specialInvoicesMinAmount / BigDecimal | 增值税专用发票金额最小值 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| specialInvoicesMaxAmount / BigDecimal | 增值税专用发票金额最大值 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| generalInvoicesType / ValueStyle | 增值税普通发票类型 | U / U | U / U / not_declared_on_field | ValueStyleConverter.class | none_declared / U |
| specialInvoicesType / ValueStyle | 增值税专用发票类型 | U / U | U / U / not_declared_on_field | ValueStyleConverter.class | none_declared / U |
| validStatus / ValidStatus | 启用状态 | U / U | U / U / not_declared_on_field | ValidStatusConverter.class | none_declared / U |

## express_info — ExpressInfo

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/corpsubject/ExpressInfo.java:23)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| address / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| email / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| validStatus / ValidStatus | U | U / U | U / U / not_declared_on_field | ValidStatusConverter.class | none_declared / U |
| defaultFlag / BitFlag | U | U / U | U / U / not_declared_on_field | BitFlagConverter.class | none_declared / U |

## history_customer_info — HistoryCustomerInfo

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/historycustomer/HistoryCustomerInfo.java:16)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| customerName / String | 名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| customerTaxNo / String | 纳税人识别号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| customerAddress / String | 客户地址 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| customerPhone / String | 客户电话 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| customerOpenBank / String | 客户开户银行 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| customerAccount / String | 客户银行账号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| email / String | 邮箱 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| address / String | 邮寄地址 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## invoice_config — InvoiceConfig

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoiceconfig/InvoiceConfig.java:20)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| tradeTypeCode / String | 交易类型编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| tradeTypeName / String | 交易类型名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| payTypeCode / String | 支付方式编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| makeOutFlag / BitFlag | 是否可开票 1:可以开票，0:不可以开票 | U / U | U / U / not_declared_on_field | BitFlagConverter.class | none_declared / U |
| makeOutStr / String | 开票描述 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| payName / String | 支付名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## invoice_rate — InvoiceRate

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerate/InvoiceRate.java:23)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| validStatus / ValidStatus | 启用状态 | U / U | U / U / not_declared_on_field | ValidStatusConverter.class | none_declared / U |
| tradeTypeCode / String | 交易类型编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| merchantType / MerchantType | U | U / U | U / U / not_declared_on_field | MerchantTypeConverter.class | none_declared / U |
| tradeTypeName / String | 交易类型名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| registerNo / String | 注册号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| merchantName / String | 商户名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| ouCode / String | 交易单位编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| remark / String | 备注 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## invoice_rate_item — InvoiceRateItem

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerate/InvoiceRateItem.java:17)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| ouCode / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| tradeTypeCode / String | 交易类型编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceRateId / Long | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| goodsName / String | 商品名称商品名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| goodsCode / String | 商品编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| rateCategoryCode / String | 税收分类编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| taxRate / BigDecimal | 税率 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| taxCategory / String | 税收分类 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| displayName / String | 发票显示名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## invoice_audit_record — InvoiceAuditRecord

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceAuditRecord.java:14)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| invoiceRecordId / Long | 发票记录id | U / U | U / U / not_declared_on_field | U | none_declared / U |
| operateUser / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| reason / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| applyFlowNo / String | 发票申请号 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## invoice_change_record — InvoiceChangeRecord

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceChangeRecord.java:14)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| invoiceKind / InvoiceKind | 发票种类 0：蓝票，1：红票 | U / U | U / U / not_declared_on_field | InvoiceKindConverter.class | none_declared / U |
| pdfUrl / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| orderNo / String | 订单号，invoice record 的applyFlowNo | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceNo / String | 发票号码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceId / String | 发票ID | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceCode / String | 发票代码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceDate / String | 开票日期 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceStatus / String | 发票状态 0：正常，1：作废 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| cancelReason / String | 作废原因 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| ossUrl / String | oss发票pdf地址 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## invoice_express_record — InvoiceExpressRecord

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceExpressRecord.java:14)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| invoiceRecordId / Long | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| expressName / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| expressNo / Integer | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| expressOrderNo / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| operateUser / String | 操作人 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| email / String | 邮箱 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| receiver / String | 收件人 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| receiverPhone / String | 收件人手机号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| receiverAddress / String | 收件人地址 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| remark / String | 备注 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## invoice_order_rel — InvoiceOrderRel

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceOrderRel.java:17)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| invoiceRecordId / Long | 发票记录id | U / U | U / U / not_declared_on_field | U | none_declared / U |
| orderApplyId / Long | 订单申请id | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceApplyFlowNo / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| orderApplyFlowNo / Long | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| orderNo / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceStyle / InvoiceStyle | 开票方式 | U / U | U / U / not_declared_on_field | InvoiceStyleConverter.class | none_declared / U |

## invoice_record — InvoiceRecord

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceRecord.java:35)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| validStatus / ValidStatus | 是否有效 | U / U | U / U / not_declared_on_field | ValidStatusConverter.class | none_declared / U |
| operateUser / String | 操作人员 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceType / InvoiceType | 发票类型 | U / U | U / U / not_declared_on_field | InvoiceTypeConverter.class | none_declared / U |
| invoiceAmount / BigDecimal | 发票金额 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| applyBatchNo / Long | 申请批次号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| indexNo / Integer | 第几张 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| applyFlowNo / String | 金税申请流水 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| applyChannelNo / String | 渠道编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| name / String | 名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| taxNo / String | 纳税人识别号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| addressPhone / String | 地址及电话 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| bankAccount / String | 银行及账号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| organizationCode / String | 组织机构代码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| ouCode / String | 开票主体商户编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| drawer / String | 开票人 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| reviewer / String | 复核人 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| payee / String | 收款人 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| customerName / String | 名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| customerTaxNo / String | 纳税人识别号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| customerAddress / String | 客户地址 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| customerPhone / String | 客户电话 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| customerOpenBank / String | 客户开户银行 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| customerAccount / String | 客户银行账号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| auditStatus / AuditStatus | 审核状态 | U / U | U / U / not_declared_on_field | AuditStatusConverter.class | none_declared / U |
| orderNo / String | 订单编号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| email / String | 邮箱 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| address / String | 地址 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| expressFlag / BitFlag | 是否邮寄 | U / U | U / U / not_declared_on_field | BitFlagConverter.class | none_declared / U |
| invoiceStyle / InvoiceStyle | 开票方式 | U / U | U / U / not_declared_on_field | InvoiceStyleConverter.class | none_declared / U |
| invoiceStatus / InvoiceStatus | U | U / U | U / U / not_declared_on_field | InvoiceStatusConverter.class | none_declared / U |
| userId / String | 用户id | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceTitleType / InvoiceTitleType | 发票抬头类型 | U / U | U / U / not_declared_on_field | InvoiceTitleTypeConverter.class | none_declared / U |
| originApplyFlowNo / String | 原始发票申请流水号,重开关系维护 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| tradeTypeCode / String | 交易类型 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| reOpenFlag / BitFlag | 是否重开票标识 | U / U | U / U / not_declared_on_field | BitFlagConverter.class | none_declared / U |
| applyUrl / String | 开票申请单地址 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoicePhone / String | 用户手机号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceCard / String | 用户卡号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceCorpUserNo / String | 企业用户证件号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| userName / String | 用户名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## invoice_record_item — InvoiceRecordItem

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceRecordItem.java:16)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| invoiceRecordId / Long | 发票申请id | U / U | U / U / not_declared_on_field | U | none_declared / U |
| applyBatchNo / Long | 申请批次号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| applyFlowNo / String | 金税申请流水 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| goodsName / String | 商品名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| goodsCode / String | 商品编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| rateCategoryCode / String | 税收分类编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| taxRate / BigDecimal | 税率 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| taxCategory / String | 税收分类 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| amount / BigDecimal | 金额 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| displayName / String | 发票显示名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| count / Integer | 订单数量 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| itemUnit / String | 单位 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| lineCode / Integer | 行号 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## invoice_reopen_record — InvoiceReopenRecord

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceReopenRecord.java:11)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| applyFlowNo / String | 发票申请流水号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| requestJson / String | 请求json数据 | U / text | U / U / not_declared_on_field | U | none_declared / U |
| reason / String | 重开原因 | U / text | U / U / not_declared_on_field | U | none_declared / U |
| invoiceApplyUrl / String | 开票申请单地址 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## invoice_result — InvoiceResult

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceResult.java:17)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| applyFlowNo / String | 发票流水号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| result / String | 返回结果 | U / text | U / U / not_declared_on_field | U | none_declared / U |
| resultFlag / BitFlag | 结果标志 | U / U | U / U / not_declared_on_field | BitFlagConverter.class | none_declared / U |
| bizType / BizType | 业务类型 | U / U | U / U / not_declared_on_field | BizTypeConverter.class | none_declared / U |

## sys_org — SysOrg

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/merchant/SysOrg.java:7)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| id / Long | U | U / U | U / U / yes | U | none_declared / U |
| ouCode / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| parentOuCode / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| leafFlag / String | U | is_leaf / U | U / U / not_declared_on_field | U | none_declared / U |
| ouProp / Integer | U | ou_prop / U | U / U / not_declared_on_field | U | none_declared / U |
| ouType / Integer | U | ou_type / U | U / U / not_declared_on_field | U | none_declared / U |
| standardCode / String | U | standard_code / U | U / U / not_declared_on_field | U | none_declared / U |
| ouLevel / Integer | U | ou_level / U | U / U / not_declared_on_field | U | none_declared / U |
| ouName / String | U | ou_name / U | U / U / not_declared_on_field | U | none_declared / U |
| shortName / String | U | short_name / U | U / U / not_declared_on_field | U | none_declared / U |
| engName / String | U | eng_name / U | U / U / not_declared_on_field | U | none_declared / U |
| ouLabel / String | U | ou_label / U | U / U / not_declared_on_field | U | none_declared / U |
| regChannel / Integer | U | reg_channel / U | U / U / not_declared_on_field | U | none_declared / U |
| state / Integer | U | state / U | U / U / not_declared_on_field | U | none_declared / U |
| childOuCode / String | U | child_ou_code / U | U / U / not_declared_on_field | U | none_declared / U |
| thirdMertNo / String | U | third_mert_no / U | U / U / not_declared_on_field | U | none_declared / U |

## rate_config — RateConfig

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/rateconfig/RateConfig.java:19)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| goodsName / String | 商品名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| goodsCode / String | 商品编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| rateCategoryCode / String | 税收分类编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| validStatus / ValidStatus | 启用状态 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| taxRate / BigDecimal | 税率 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| taxCategory / String | 税收分类 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| tradeTypeCode / String | 交易类型编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| tradeTypeName / String | 交易类型名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| ouCode / String | 交易单位编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| remark / String | 备注 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| displayName / String | 发票显示名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## request_record — RequestRecord

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/request/RequestRecord.java:22)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| className / String | 方法名 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| requestParam / String | 请求参数 | U / text | U / U / not_declared_on_field | U | none_declared / U |
| validStatus / ValidStatus | U | U / U | U / U / not_declared_on_field | ValidStatusConverter.class | none_declared / U |

## trade_subject_router — TradeSubjectRouter

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/traderouter/TradeSubjectRouter.java:24)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| tradeTypeCode / String | 交易类型编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| tradeTypeName / String | 交易类型名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| merchantType / MerchantType | U | U / U | U / U / not_declared_on_field | MerchantTypeConverter.class | none_declared / U |
| ouCode / String | 交易单位商户编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| merchantName / String | 商户名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceOuCode / String | 开票主体编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceMerchantType / MerchantType | 开票主体商户类型 | U / U | U / U / not_declared_on_field | MerchantTypeConverter.class | none_declared / U |
| invoiceMerchantName / String | 开票商户名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| validStatus / ValidStatus | U | U / U | U / U / not_declared_on_field | ValidStatusConverter.class | none_declared / U |
| remark / String | 备注 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| validTime / Long | 生效时间 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## trade_subject — TradeSubject

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/tradesubject/TradeSubject.java:16)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| tradeTypeCode / String | 交易类型编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| tradeTypeName / String | 交易类型名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## user_invoice_router — UserInvoiceRouter

模块：gx-invoice-centersrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/userrouter/UserInvoiceRouter.java:24)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| tradeTypeCode / String | 交易类型编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| tradeTypeName / String | 交易类型名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| accountTypeCode / String | 用户类型编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| account / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| merchantType / MerchantType | U | U / U | U / U / not_declared_on_field | MerchantTypeConverter.class | none_declared / U |
| ouCode / String | 开票主体编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| merchantName / String | 开票商户名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| applyFileUrl / String | 文件地址 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| remark / String | 备注 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| validStatus / ValidStatus | 启用状态 | U / U | U / U / not_declared_on_field | ValidStatusConverter.class | none_declared / U |
| auditStatus / AuditStatus | U | U / U | U / U / not_declared_on_field | AuditStatusConverter.class | none_declared / U |
| reason / String | 原因 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| lastAuditTime / Long | 最后审核时间 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| lastValidTime / Long | 最后生效时间 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## invoice_apply_record — InvoiceApplyRecord

模块：gx-invoice-thirdsrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-thirdsrv/src/main/java/com/sgcc/ywzt/invoice/third/domain/applyrecord/InvoiceApplyRecord.java:24)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| orderNo / String | 订单号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| organizationCode / String | 公司代码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceType / String | 发票类型 0：专用发票，2：普通发票，51：电子发票 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| validStatus / ValidStatus | 是否有效 | U / U | U / U / not_declared_on_field | ValidStatusConverter.class | none_declared / U |
| downloadStatus / DownloadStatus | 下载状态 | U / U | U / U / not_declared_on_field | DownloadStatusConverter.class | none_declared / U |

## email_config — EmailConfig

模块：gx-invoice-thirdsrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-thirdsrv/src/main/java/com/sgcc/ywzt/invoice/third/domain/emailconfig/EmailConfig.java:21)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| merchantName / String | 商户名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| ouCode / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| theme / String | U | U / U | U / U / not_declared_on_field | U | none_declared / U |
| emailContent / String | U | U / text | U / U / not_declared_on_field | U | none_declared / U |
| accountList / List<EmailAccount> | 账号配置 | U / text | U / U / not_declared_on_field | EmailAccountListConverter.class | none_declared / U |

## email_record — EmailRecord

模块：gx-invoice-thirdsrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-thirdsrv/src/main/java/com/sgcc/ywzt/invoice/third/domain/emailrecord/EmailRecord.java:23)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| applyFlowNo / String | 发票申请流水号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| sendFlowNo / String | 邮件发送流水号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceCode / String | 发票代码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceNo / String | 发票编号 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceAmount / String | 发票金额 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| pdfUrl / String | 发票PDF地址 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceType / InvoiceType | 发票类型 | U / U | U / U / not_declared_on_field | InvoiceTypeConverter.class | none_declared / U |
| toMail / String | 收件邮箱 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| ouName / String | 开票主体商户名称 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| ouCode / String | 开票主体商户编码 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| fromEmail / String | 发件邮箱 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| sendStatus / SendStatusEnum | 发件状态 | U / U | U / U / not_declared_on_field | SendStatusEnumConverter.class | none_declared / U |
| sendTime / Long | 发送时间 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## invoice_info — InvoiceInfo

模块：gx-invoice-thirdsrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-thirdsrv/src/main/java/com/sgcc/ywzt/invoice/third/domain/invoiceinfo/InvoiceInfo.java:13)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| orderNo / String | \u8ba2\u5355\u53f7 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceId / String | \u53d1\u7968ID | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceCode / String | \u53d1\u7968\u4ee3\u7801 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceNo / String | \u53d1\u7968\u53f7\u7801 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceDate / String | \u5f00\u7968\u65e5\u671f | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceStatus / String | \u53d1\u7968\u72b6\u6001 0\uff1a\u6b63\u5e38\uff0c1\uff1a\u4f5c\u5e9f | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceType / String | \u53d1\u7968\u7c7b\u578b 0\uff1a\u4e13\u7528\u53d1\u7968\uff0c2\uff1a\u666e\u901a \u53d1\u7968\uff0c51\uff1a\u7535\u5b50\u53d1\u7968 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| totalAmount / String | \u53d1\u7968\u91d1\u989d | U / U | U / U / not_declared_on_field | U | none_declared / U |
| tax / String | \u53d1\u7968\u7a0e\u989d | U / U | U / U / not_declared_on_field | U | none_declared / U |
| invoiceKind / String | \u53d1\u7968\u79cd\u7c7b 0\uff1a\u84dd\u7968\uff0c1\uff1a\u7ea2\u7968 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| cancelReason / String | \u4f5c\u5e9f\u539f\u56e0 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| pdfUrl / String | \u91d1\u7a0e\u53d1\u7968pdf\u5730\u5740 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| ossUrl / String | oss\u53d1\u7968pdf\u5730\u5740 | U / U | U / U / not_declared_on_field | U | none_declared / U |

## log_record — LogRecord

模块：gx-invoice-thirdsrv；[源码](E:/work/gxzd/invoiceservices/gx-invoice-thirdsrv/src/main/java/com/sgcc/ywzt/invoice/third/domain/logrecord/LogRecord.java:15)。

| Java 字段／类型 | 源码说明 | 显式列名／SQL 声明 | 可空／唯一／主键声明 | 转换器 | Java 声明初值／DB 默认 |
| --- | --- | --- | --- | --- | --- |
| orderNo / String | \u8ba2\u5355\u53f7 | U / U | U / U / not_declared_on_field | U | none_declared / U |
| methodName / String | \u65b9\u6cd5\u540d | U / U | U / U / not_declared_on_field | U | none_declared / U |
| requestParam / String | \u5165\u53c2 | U / text | U / U / not_declared_on_field | U | none_declared / U |
| responseParam / String | \u91d1\u7a0e\u8fd4\u56de\u53c2\u6570 | U / text | U / U / not_declared_on_field | U | none_declared / U |
| validStatus / ValidStatus | \u662f\u5426\u6709\u6548 | U / U | U / U / not_declared_on_field | ValidStatusConverter.class | none_declared / U |
