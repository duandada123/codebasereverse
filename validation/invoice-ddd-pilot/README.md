# 发票业务验证工程

业务源码沿用发票中心样例的 `com.sgcc.ywzt.invoice` 根包。登记和发票各自维护领域服务、应用服务、Repository、DTO、VO 与事件。框架依赖由验证工程的 SZ POM 提供。[样例映射](../../skills/gx-ddd-coding/references/invoice-center-style.md)

首切片处理已登记的纸质专票。审核通过时，申请审核状态、审核决定和该申请的提交意图一起提交。办理状态仍为 WAITING。

第二切片处理可信蓝票成功结果。已登记的请求绑定关联申请、登记和处理代次。首次有效承接同时提交票据事实及两个业务状态，相同票据重送复用既有事实。

红票承接通过 InvoiceReopenDomainService.confirmRed 提交已确认事实，再由 resumeFollowUp 创建待审后续专票。两步分别提交。恢复调用按重开请求继续，已处理结果复用原有记录。

交易登记通过 OrderApplyRecordDomainService.handleOrderApply 校验可信来源，并按提供的规则快照分类支付。登记和独立项目在同一事务保存。同键等值请求重放原登记，同键异载荷返回冲突。[交易登记记录](../../docs/ddd-skill/invoice-validation/slc-03-registration-c1-review.md)

开票预览通过 InvoiceRecordDomainService.previewInvoice 从单笔可开登记生成电子普票预览。票头和票项在同一事务保存，授权调用方可按 ID 查询。预览不占用登记额度。测试使用显式的 InvoicePreviewAccessPolicy，并验证同一登记的并发更新。[开票预览记录](../../docs/ddd-skill/invoice-validation/slc-03-preview-c1-review.md)

在本目录用 Java 8 和 Maven 运行以下命令。

```powershell
mvn -B -pl invoice-approval-pilot -am clean test
```

测试通过 Spring 代理调用 InvoiceAuditDomainService。测试配置提供逐对象授权、可控时钟、H2 和模拟发布器。Surefire 报告生成在 invoice-approval-pilot/target/surefire-reports。

framework 目录取自 pom-parent 提交 5b333d5d24a162671773fd6c57317e06ed8f49ad，包含父 POM、commons 和 JPA starter。验证副本调整了父路径及模块清单，并使用 QueryDSL JPA 处理器在 target 生成 BaseRepository 所需类型。审核行为、状态迁移与专用命令由业务源码实现。

使用此切片接入其他运行环境时，应用须提供 ApprovalAccessPolicy、SubmissionPublisher、Clock、ObjectMapper 和单一事务管理器，以及正数的 invoice.pilot.outbox.lease-seconds、invoice.pilot.outbox.retry-seconds。提交意图载荷在本工程只承载申请身份、轮次和事件身份。真实渠道接入还需完整的 EC-01 契约。

测试由同一 reactor 执行。结果测试配置提供 InvoiceResultSourcePolicy、ReopenContinuationAccessPolicy 和预登记绑定，覆盖同票重送、并发唯一约束、跨根回滚及红票两步恢复。[单票审核记录](../../docs/ddd-skill/invoice-validation/c1-implementation-review.md) [蓝票结果记录](../../docs/ddd-skill/invoice-validation/slc-02-c1-blue-result-review.md) [红票承接记录](../../docs/ddd-skill/invoice-validation/slc-02-red-c1-review.md)

登记测试配置提供 OrderRegistrationAccessPolicy 和 RegistrationRuleProvider 的显式适配器，覆盖授权、规则缺口、历史快照重放及并发首到。测试数据库通过约束注入项目写入失败。
