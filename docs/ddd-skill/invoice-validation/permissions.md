# 接口权限来源与矩阵

日期：2026-11-03；口径：静态声明，不是运行授权验证。

## 权限链路与事实

1. web Controller 以 @Secured 声明接口所需 authority；共 93 条本地 HTTP 声明，59 条有该注解，涉及 57 个不同权限码。
2. UserContextService 解析 token 并缓存含 authorities 的用户；checkToken 关闭时有返回空用户的分支。
3. UserServiceImpl 在 invoice.mode.enable 分支调用外部 AuthClientApi；ResourceQueryRequest 带 platformId 和 roleIds，返回资源 code 转为 SimpleGrantedAuthority。
4. 本地模拟分支从 Redis 读取用户及权限码；SecurityJudgeController 提供设置／读取入口。
5. 公开 SZ legacy-security 参考配置启用了 securedEnabled 并有全局 authenticated 与可配置白名单，但实际业务依赖旧 GX 包。未核对同版本旧 GX 的完整过滤链及部署配置，不能以 SZ 源码证明生产注解已生效。

## 角色与数据范围的限制

- ROLE_REVIEW_PASS 等是接口要求的权限字符串，不能据此直接命名审核员岗位，也不能证明岗位之间互斥。
- invoice.role.id 是外部授权请求使用的配置键，不证明每个用户都有全部接口权限；实际资源集合由授权平台返回。
- 用户有 ouCode，查询也支持组织条件，但字段存在或接受请求中的组织条件不等于按当前身份强制过滤。所查列表、详情及写入口还需要验证组织／本人范围。
- 权限缓存的刷新、撤权、跨组织及代理调用语义尚未确认。
- no-local-declaration 只表示本地方法前置块未见 @Secured，仍可能受全局登录、网关、其他拦截器或网络边界控制。
- centersrv 同名业务 HTTP 入口与 web 注解入口分开登记；内部 HTTP／HSF／任务／消息的身份与信任边界不可用 web 注解覆盖。

## 关键源码

- [token 与权限缓存](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/security/UserContextService.java:36)
- [外部及模拟授权分支](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/infrastructure/facade/UserServiceImpl.java:95)
- [本地权限设置入口](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/SecurityJudgeController.java:21)
- [模拟授权存储](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/infrastructure/service/impl/SecurityJudgeServiceImpl.java:27)
- [SZ 安全配置参考](E:/work/gxzd/invoiceservices/pom-parent/sz-boot-starters/sz-legacy-security-spring-boot-starter/src/main/java/com/sinogale/security/auto/SecurityConfig.java:35)

## 管理端接口逐项清单

注解列不自动解释多个权限的逻辑，也不替代运行验证。审计与防重为声明标记；不证明日志完整性或并发幂等。

| 方法／路径 | 本地 @Secured 权限码 | 审计名称 | 防重声明 | 源码 |
| --- | --- | --- | --- | --- |
| GET /adminUser/findUserInfoByToken/{token} | 未见本地声明 | — | 未见 | [AdminUserController.findUserInfoByToken](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/AdminUserController.java:35) |
| POST /adminUser/logOutByToken/{token} | 未见本地声明 | — | 未见 | [AdminUserController.logOutByToken](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/AdminUserController.java:52) |
| POST /auditLog/createAuditLog | 未见本地声明 | — | 未见 | [AuditLogController.createAuditLog](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/AuditLogController.java:22) |
| POST /auditLog/updateAuditLog | 未见本地声明 | — | 未见 | [AuditLogController.updateAuditLog](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/AuditLogController.java:27) |
| POST /auditLog/findByPage | 未见本地声明 | — | 未见 | [AuditLogController.findByPage](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/AuditLogController.java:32) |
| GET /auditLog/findById/{id} | 未见本地声明 | — | 未见 | [AuditLogController.findById](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/AuditLogController.java:37) |
| POST /configDict/createConfigDict | ROLE_CREATE_CONFIG_DICT | 创建字典 | 未见 | [ConfigDictController.createConfigDict](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/ConfigDictController.java:28) |
| POST /configDict/updateConfigDict | ROLE_UPDATE_CONFIG_DICT | 更新字典 | 未见 | [ConfigDictController.updateConfigDict](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/ConfigDictController.java:36) |
| POST /configDict/findByPage | ROLE_CONFIG_DICT_FIND_PAGE | — | 未见 | [ConfigDictController.findByPage](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/ConfigDictController.java:43) |
| GET /configDict/findById/{id} | ROLE_CONFIG_DICT_FIND_ID | — | 未见 | [ConfigDictController.findById](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/ConfigDictController.java:50) |
| POST /corpSubject/createCorpSubject | ROLE_CREATE_CORP_SUBJECT | 创建开票主体信息 | 有 | [CorpSubjectController.createCorpSubject](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/CorpSubjectController.java:34) |
| POST /corpSubject/valid/{id} | ROLE_VALID_CORP_SUBJECT | 开票主体生效 | 未见 | [CorpSubjectController.validCorpSubject](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/CorpSubjectController.java:46) |
| POST /corpSubject/invalid/{id} | ROLE_INVALID_CORP_SUBJECT | 开票主体失效 | 未见 | [CorpSubjectController.invalidCorpSubject](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/CorpSubjectController.java:54) |
| POST /corpSubject/updateCorpSubject | ROLE_UPDATE_CORP_SUBJECT | 修改开票主体信息 | 未见 | [CorpSubjectController.updateCorpSubject](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/CorpSubjectController.java:62) |
| POST /corpSubject/findByPage | ROLE_FIND_PAGE_CORP_SUBJECT | — | 未见 | [CorpSubjectController.findByPage](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/CorpSubjectController.java:73) |
| GET /corpSubject/findById/{id} | ROLE_FIND_ID_CORP_SUBJECT | — | 未见 | [CorpSubjectController.findById](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/CorpSubjectController.java:80) |
| GET /corpSubject/findAll | 未见本地声明 | — | 未见 | [CorpSubjectController.findAll](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/CorpSubjectController.java:85) |
| GET /corpSubject/findAllByValid | 未见本地声明 | — | 未见 | [CorpSubjectController.findAllByValid](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/CorpSubjectController.java:90) |
| GET /dataDict/getDict/{dictKey} | 未见本地声明 | — | 未见 | [DataDictController.getTradeType](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:32) |
| GET /dataDict/getMerchantTree | 未见本地声明 | — | 未见 | [DataDictController.getMerchantTree](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:38) |
| GET /dataDict/refreshTree | 未见本地声明 | — | 未见 | [DataDictController.refreshTree](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:44) |
| GET /dataDict/merchantType | 未见本地声明 | — | 未见 | [DataDictController.merchantType](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:50) |
| GET /dataDict/validStatus | 未见本地声明 | — | 未见 | [DataDictController.validStatus](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:56) |
| GET /dataDict/auditStatus | 未见本地声明 | — | 未见 | [DataDictController.auditStatus](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:62) |
| GET /dataDict/getMakeOutStatus | 未见本地声明 | — | 未见 | [DataDictController.getMakeOutStatus](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:68) |
| GET /dataDict/userType | 未见本地声明 | — | 未见 | [DataDictController.getUserType](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:74) |
| GET /dataDict/invoiceCorpType | 未见本地声明 | — | 未见 | [DataDictController.getInvoiceCorpType](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:80) |
| GET /dataDict/auditAction | 未见本地声明 | — | 未见 | [DataDictController.getAuditAction](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:86) |
| GET /dataDict/expressStatus | 未见本地声明 | — | 未见 | [DataDictController.getExpressStatus](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:92) |
| GET /dataDict/invoiceSpecies | 未见本地声明 | — | 未见 | [DataDictController.getInvoiceSpecies](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:98) |
| GET /dataDict/sendStatus | 未见本地声明 | — | 未见 | [DataDictController.getSendStatus](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:104) |
| GET /dataDict/downLoadResult | 未见本地声明 | — | 未见 | [DataDictController.getDownLoadResult](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:110) |
| GET /dataDict/invoiceStatus | 未见本地声明 | — | 未见 | [DataDictController.getInvoiceStatus](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:116) |
| GET /dataDict/invoiceWebStatus | 未见本地声明 | — | 未见 | [DataDictController.getInvoiceWebStatus](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:121) |
| GET /dataDict/relationStatus | 未见本地声明 | — | 未见 | [DataDictController.getRelationStatus](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/DataDictController.java:126) |
| POST /emailConfig/createEmailConfig | ROLE_CREATE_EMAIL_CONFIG | 创建邮箱配置 | 有 | [EmailConfigController.createEmailConfig](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/EmailConfigController.java:33) |
| POST /emailConfig/updateEmailConfig | ROLE_UPDATE_EMAIL_CONFIG | 修改邮箱配置 | 未见 | [EmailConfigController.updateEmailConfigCloud](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/EmailConfigController.java:45) |
| POST /emailConfig/findByPage | ROLE_EMAIL_CONFIG_FIND_PAGE | — | 未见 | [EmailConfigController.findByPage](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/EmailConfigController.java:56) |
| GET /emailConfig/findById/{id} | ROLE_EMAIL_CONFIG_FIND_ID | — | 未见 | [EmailConfigController.findById](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/EmailConfigController.java:63) |
| POST /emailSendManager/findByPage | ROLE_EMAIL_SEND_FIND_PAGE | — | 未见 | [EmailSendManagerController.findByPage](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/EmailSendManagerController.java:30) |
| POST /emailSendManager/reSendMail | ROLE_EMAIL_RESEND | — | 未见 | [EmailSendManagerController.reSendMail](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/EmailSendManagerController.java:37) |
| POST /emailSendManager/reSendEmails | ROLE_EMAIL_BATCH_RESEND | — | 未见 | [EmailSendManagerController.batchSendEmail](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/EmailSendManagerController.java:44) |
| POST /historyCustomerInfo/findByLikeName | 未见本地声明 | — | 未见 | [HistoryCustomerInfoController.findByLikeName](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/HistoryCustomerInfoController.java:26) |
| POST /invoiceConfig/createInvoiceConfig | ROLE_CREATE_INVOICE_CONFIG | 创建发票配置 | 未见 | [InvoiceConfigController.createInvoiceConfig](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceConfigController.java:29) |
| POST /invoiceConfig/updateInvoiceConfig | ROLE_UPDATE_INVOICE_CONFIG | 修改发票配置 | 未见 | [InvoiceConfigController.updateInvoiceConfig](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceConfigController.java:37) |
| POST /invoiceConfig/findByPage | ROLE_INVOICE_CONFIG_FIND_PAGE | — | 未见 | [InvoiceConfigController.findByPage](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceConfigController.java:44) |
| GET /invoiceConfig/findByTradeCode/{code} | ROLE_INVOICE_CONFIG_FIND_TRADE_CODE | — | 未见 | [InvoiceConfigController.findByTradeCode](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceConfigController.java:51) |
| POST /invoiceDownload/findByPage | ROLE_INVOICE_DOWNLOAD_FIND_PAGE | — | 未见 | [InvoiceDownLoadController.findByPage](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceDownLoadController.java:18) |
| POST /invoiceRate/createInvoiceRate | ROLE_CREATE_INVOICE_RATE | 创建开票税率 | 有 | [InvoiceRateController.createInvoiceRate](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceRateController.java:33) |
| POST /invoiceRate/valid/{id} | ROLE_VALID_INVOICE_RATE | 开票税率生效 | 未见 | [InvoiceRateController.validInvoiceRate](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceRateController.java:45) |
| POST /invoiceRate/invalid/{id} | ROLE_INVALID_INVOICE_RATE | 开票税率失效 | 未见 | [InvoiceRateController.invalidInvoiceRate](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceRateController.java:53) |
| POST /invoiceRate/updateInvoiceRate | ROLE_UPDATE_INVOICE_RATE | 修改开票税率 | 未见 | [InvoiceRateController.updateInvoiceRate](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceRateController.java:61) |
| POST /invoiceRate/findByPage | ROLE_FIND_PAGE_INVOICE_RATE | — | 未见 | [InvoiceRateController.findByPage](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceRateController.java:72) |
| GET /invoiceRate/findById/{id} | ROLE_FIND_ID_INVOICE_RATE | — | 未见 | [InvoiceRateController.findById](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceRateController.java:79) |
| POST /invoiceRecord/findByPage | ROLE_FIND_PAGE_INVOICE_RECORD | — | 未见 | [InvoiceRecordController.findByPage](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceRecordController.java:30) |
| GET /invoiceRecord/findById/{id} | ROLE_FIND_ID_INVOICE_RECORD | — | 未见 | [InvoiceRecordController.findById](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceRecordController.java:37) |
| GET /invoiceRecord/findOrderById/{id} | ROLE_FIND_ORDER_ID_INVOICE_RECORD | — | 未见 | [InvoiceRecordController.findOrderById](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceRecordController.java:44) |
| POST /invoiceRecord/reMakeOutInvoice | ROLE_RE_MAKE_OUT_INVOICE | 冲红重开发票 | 有 | [InvoiceRecordController.reMakeOutInvoice](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceRecordController.java:53) |
| POST /invoiceRecord/failMakeOutInvoice | ROLE_FAIL_MAKE_OUT_INVOICE | 失败重开 | 有 | [InvoiceRecordController.failMakeOutInvoice](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceRecordController.java:62) |
| GET /invoiceRecord/findVoucherById/{id} | ROLE_FIND_VOUCHER | — | 未见 | [InvoiceRecordController.findVoucherById](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceRecordController.java:69) |
| POST /invoiceReview/reviewPass | ROLE_REVIEW_PASS | 审核通过 | 有 | [InvoiceReviewController.reviewPass](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceReviewController.java:29) |
| POST /invoiceReview/express | ROLE_EXPRESS | 编辑快递公司信息 | 有 | [InvoiceReviewController.express](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceReviewController.java:37) |
| POST /invoiceReview/reviewReject | ROLE_REVIEW_REJECT | 审核拒绝 | 有 | [InvoiceReviewController.reviewReject](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceReviewController.java:45) |
| POST /invoiceReview/cancel/{applyFlowNo} | ROLE_CANCEL | 发票取消 | 有 | [InvoiceReviewController.cancel](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceReviewController.java:53) |
| POST /invoiceReview/findByPage | ROLE_REVIEW_INVOICE_LIST_FIND_PAGE | — | 未见 | [InvoiceReviewController.findByPage](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceReviewController.java:59) |
| GET /invoiceReview/findById/{id} | ROLE_REVIEW_INVOICE_DETAIL_FIND | — | 未见 | [InvoiceReviewController.findById](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceReviewController.java:65) |
| GET /invoiceReview/findOrderById/{id} | ROLE_REVIEW_INVOICE_DETAIL_FIND_ORDER | — | 未见 | [InvoiceReviewController.findOrderById](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/InvoiceReviewController.java:71) |
| POST /makeInvoice/makeOutInvoice | ROLE_MAKE_OUT_INVOICE | 开票 | 有 | [MakeInvoiceController.makeOutInvoice](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/MakeInvoiceController.java:29) |
| POST /makeInvoice/getInvoiceDetail/{batchNo} | ROLE_GET_INVOICE_DETAIL | — | 未见 | [MakeInvoiceController.getInvoiceDetail](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/MakeInvoiceController.java:35) |
| POST /makeInvoice/failMakeOutInvoice | ROLE_FAIL_MAKE_OUT_INVOICE | 失败重开 | 有 | [MakeInvoiceController.failMakeOutInvoice](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/MakeInvoiceController.java:43) |
| POST /makeInvoice/reMakeOutInvoice | ROLE_RE_MAKE_OUT_INVOICE | 冲红重开 | 有 | [MakeInvoiceController.reMakeOutInvoice](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/MakeInvoiceController.java:51) |
| POST /makeInvoice/previewInvoice | ROLE_PREVIEW_INVOICE | — | 未见 | [MakeInvoiceController.previewInvoice](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/MakeInvoiceController.java:57) |
| POST /makeInvoice/cancelInvoice/{applyFlowNo} | ROLE_CANCEL_INVOICE | 发票取消 | 有 | [MakeInvoiceController.cancelInvoice](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/MakeInvoiceController.java:65) |
| POST /makeInvoice/getPreviewInvoice | 未见本地声明 | — | 未见 | [MakeInvoiceController.getPreviewInvoice](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/MakeInvoiceController.java:70) |
| POST /makeInvoice/getPreviewInvoiceInfo | 未见本地声明 | — | 未见 | [MakeInvoiceController.getPreviewInvoiceInfo](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/MakeInvoiceController.java:75) |
| POST /electricChargeOrder/getElectricChargeOrderList | 未见本地声明 | — | 未见 | [OrderApplyRecordController.getElectricChargeOrderList](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/OrderApplyRecordController.java:20) |
| GET /electricChargeOrder/viewOrderDetail/{applyFlowNo} | 未见本地声明 | — | 未见 | [OrderApplyRecordController.viewOrderDetail](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/OrderApplyRecordController.java:25) |
| POST /securityJudge/setAdminJwtUser | 未见本地声明 | — | 未见 | [SecurityJudgeController.setAdminJwtUser](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/SecurityJudgeController.java:23) |
| POST /securityJudge/setAuthorityCode/{id} | 未见本地声明 | — | 未见 | [SecurityJudgeController.setAuthorityCode](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/SecurityJudgeController.java:30) |
| POST /securityJudge/getAdminJwtUser | 未见本地声明 | — | 未见 | [SecurityJudgeController.getAdminJwtUser](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/SecurityJudgeController.java:37) |
| POST /securityJudge/getAuthorityCode | 未见本地声明 | — | 未见 | [SecurityJudgeController.getAuthorityCode](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/SecurityJudgeController.java:44) |
| POST /tradeSubjectRouter/createTradeSubjectRouter | ROLE_CREATE_TRADE_SUBJECT_ROUTER | 创建开票主体关系 | 有 | [TradeSubjectRouterController.createTradeSubjectRouter](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/TradeSubjectRouterController.java:31) |
| POST /tradeSubjectRouter/valid/{id} | ROLE_VALID_TRADE_SUBJECT_ROUTER | 开票主体关系生效 | 未见 | [TradeSubjectRouterController.validTradeSubjectRouter](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/TradeSubjectRouterController.java:42) |
| POST /tradeSubjectRouter/invalid/{id} | ROLE_INVALID_TRADE_SUBJECT_ROUTER | 开票主体关系失效 | 未见 | [TradeSubjectRouterController.invalidTradeSubjectRouter](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/TradeSubjectRouterController.java:49) |
| POST /tradeSubjectRouter/updateTradeSubjectRouter | ROLE_UPDATE_TRADE_SUBJECT_ROUTER | 修改开票主体关系 | 未见 | [TradeSubjectRouterController.updateTradeSubjectRouter](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/TradeSubjectRouterController.java:56) |
| POST /tradeSubjectRouter/findByPage | ROLE_TRADE_SUBJECT_ROUTER_FIND_PAGE | — | 未见 | [TradeSubjectRouterController.findByPage](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/TradeSubjectRouterController.java:66) |
| GET /tradeSubjectRouter/findById/{id} | ROLE_TRADE_SUBJECT_ROUTER_FIND | — | 未见 | [TradeSubjectRouterController.findById](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/TradeSubjectRouterController.java:72) |
| POST /userInvoiceRouter/createUserInvoiceRouter | ROLE_CREATE_USER_INVOICE_ROUTER | 创建用户开票方式 | 有 | [UserInvoiceRouterController.createUserInvoiceRouter](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/UserInvoiceRouterController.java:33) |
| POST /userInvoiceRouter/valid/{id} | ROLE_VALID_USER_INVOICE_ROUTER | 用户开票方式生效 | 未见 | [UserInvoiceRouterController.validUserInvoiceRouter](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/UserInvoiceRouterController.java:45) |
| POST /userInvoiceRouter/invalid/{id} | ROLE_INVALID_USER_INVOICE_ROUTER | 用户开票方式失效 | 未见 | [UserInvoiceRouterController.invalidUserInvoiceRouterCloud](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/UserInvoiceRouterController.java:53) |
| POST /userInvoiceRouter/updateUserInvoiceRouter | ROLE_UPDATE_USER_INVOICE_ROUTER | 修改用户开票方式 | 未见 | [UserInvoiceRouterController.updateUserInvoiceRouter](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/UserInvoiceRouterController.java:61) |
| POST /userInvoiceRouter/findByPage | ROLE_USER_INVOICE_ROUTER_FIND_PAGE | — | 未见 | [UserInvoiceRouterController.findByPage](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/UserInvoiceRouterController.java:72) |
| GET /userInvoiceRouter/findById/{id} | ROLE_ROLE_USER_INVOICE_ROUTER_FIND | — | 未见 | [UserInvoiceRouterController.findById](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/UserInvoiceRouterController.java:79) |

## 清单与验证方法

完整 252 行见 [CSV](endpoint-permissions.csv)，包含来源路径、方法行、权限注解行和源码 SHA-256。输入来自既有 HTTP 清单，不能据此认定动态／继承接口全覆盖。

生成命令：

```powershell
python -X utf8 scripts/inventory_invoice_permissions.py --source E:\work\gxzd\invoiceservices --endpoints docs/invoiceservices/inventory/http-endpoints.csv --output docs/ddd-skill/invoice-validation/endpoint-permissions.csv
```

扫描器以公开方法及其前置 @Secured 注解关联，不是 Java AST 或 Spring 运行时解析器；类／接口继承、组合注解和其他鉴权方式需单独验证。当前 web 源码 @Secured 总计 59 处，与清单带注解的 59 条声明一致；关键开票、审核、取消与重开入口已人工对照。
