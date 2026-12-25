# C1 单票审核实现与验证

日期为 2026-11-06。用户继续进入 C1，按 SLC-01 合同实现单票审核通过与提交意图。隔离环境的 11 项集成测试均通过，当前成果进入 C1 评审。

工程入口及复跑方式见 [验证工程](../../../validation/invoice-ddd-pilot/README.md)。构建以 Java 8、Maven 3.5.3、Spring Data JPA 2.1.14.RELEASE、Hibernate 5.3.17.Final 和 H2 1.4.200 运行。证据记录保留测试方法名、实际依赖及源码指纹。[测试结果](c1-evidence/test-results.json)

## 实现对应

| 设计 | 实际实现 | 行为 |
| --- | --- | --- |
| BEH-07、AG-02、TX-03 | InvoiceApprovalService.approve、InvoiceRecord.approve | 读取目标根和按键查询历史，检查对象授权、专票、待审、办理状态和轮次。更新审核状态并在版本检查后发布本地事实 |
| GAP-01、GAP-03 | ApprovalRequest、InvoiceAuditRecord.requireSameRequest | 作用域由可信身份、动作和请求键组成。相同载荷重放既有结果，不同载荷冲突。乐观锁或审核唯一键竞争后，在新事务读取胜者 |
| GAP-08、AC-13 | InvoiceApprovedEventHandler.onApproval、OutboxMessage | 一个同步处理器保存审核决定和只指向当前申请的提交意图。数据库任一步失败均回滚 |
| SV-08 生产者侧 | OutboxDispatchService.dispatchOne、SubmissionPublisher | 短事务领取，提交后调用发布器，另开事务按令牌记账。失败重试与租约到期均沿用 eventId |

实体直接映射 invoice_record、invoice_audit_record 和 invoice_outbox。决定记录通过 invoiceRecordId 关联申请。审核成功返回决定 ID、eventId 和审核当时的 PENDING 状态，后续发送进度由 outbox 查询。审核入口使用事务模板统一处理提交及回滚后的异常映射，禁止调用者在外层事务中包住此入口。同步处理器用 MANDATORY 加入同一事务。

## 构建调整

验证工程保留 SZ commons 和 JPA starter 的 36 个 Java 文件，并逐文件与原提交比对。验证 POM 调整了模块清单、父路径和 QueryDSL JPA 处理器依赖。生成的 QueryDSL 类型位于 target，继续支持 SZ BaseRepository。

首次集成测试启动缺少 spring-orm，已在验证模块显式声明 BOM 管理的依赖。无 Web 测试上下文还需显式提供 ObjectMapper，已在测试配置装配。最终运行 `mvn -B -pl invoice-approval-pilot -am clean test` 成功。

## 实际结果

| 计划 | 测试观察 |
| --- | --- |
| CT-01 单票通过 | REVIEW_PASS、WAITING、原 validStatus、审核决定与待投递记录符合合同 |
| CT-02 同批隔离 | 同批 B 仍待审，持久载荷只指向 A |
| CT-03 失败回滚 | H2 CHECK 阻断 outbox 插入，另开事务读到根仍待审，决定及意图均为零。解除约束后同键可成功 |
| CT-04 同键重放 | 复用决定和 eventId，撤回对象权限后拒绝重放 |
| CT-05 同键异载荷 | 同键换目标或轮次返回冲突。并发跨目标复用触发数据库唯一约束，落败申请回滚 |
| CT-06 非法前态及权限 | 非专票、已决、非 WAITING、轮次不匹配、空请求键、对象拒绝及无身份均拒绝 |
| CT-07 并发 | 两个线程用独立事务从相同初态竞争。不同键只提交一次，同键返回同一决定 |
| CT-08 投递恢复 | 发布失败保留重试进度，记账失败后按租约重新领取并复用 eventId。过期工作者无法释放新工作者的活动租约 |

审核测试类 5 项，并发测试类 3 项，投递测试类 3 项。失败、错误和跳过均为 0。测试使用真实 Spring 事务、Hibernate 与 H2，通过断言提交后的数据检验结果。数据库约束故障属于预期测试输入。

## 评审范围

VC-01 至 VC-04 已有首切片的实现和运行证据。VC-05 有生产者侧故障与恢复证据，消费端及真实消息设施仍待接入验证。VC-06 有框架编译、QueryDSL 生成和业务测试证据，SZ DTO／VO／Updater 生成器另行验证。VC-07 的完整生命周期仍需后续切片。

授权来自测试策略，发布通过模拟适配器。生产数据库方言、旧数据迁移、实际岗位授权、真实 MQ 和渠道提交仍需对应环境验收。生成的事件载荷限于隔离验证目标，真实提交需落实 EC-01 的票项和销方契约。

编码 skill 对 C1 的要求是“完成后等待评审”。本轮交付上述可运行切片与结果，下一阶段为 C2 切片验收和交接。[gx-ddd-coding](C:/Users/63059/.codex/skills/gx-ddd-coding/SKILL.md)
