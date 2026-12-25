# C0 首切片实现映射 v0.1

日期：2026-11-06；状态：C0 候选待确认，C1 未开始。使用 gx-ddd-coding；用户“继续”授权从 D6 进入实现映射，不自动批准未决业务政策或全生命周期编码。

## 1. 本轮结果及确认依据

本轮选定交接候选 SLC-01：**单票审核通过与提交意图**。在已经形成的纸质专票申请上，完成一次受控的审核通过，保证申请状态、审核决定和精确提交意图同事务成功；同批其他未审票不能被带入。它用于验证设计转代码、JPA 事务、事件与重复请求，不代表整套发票系统已经完成。

依据 [D6 合同](design-review-and-handoff.md) 第 7 节、需求 BR-01／BR-02、D3 BEH-07、D4 AG-02／TX-03、D5 GAP-01／GAP-03／GAP-08、AC-13 及 SV-01—SV-08。其余修改重审、驳回释放、金额与拆合票、取消、冲红、人工操作继续保留在总范围，不在此切片偷偷补规则。

| 确认层次 | 本轮使用方式 |
| --- | --- |
| 已确认业务 C | 纸质专票需要审核；支持单张与批量；本切片仅验证单张通过，不否认批量能力 |
| 已确认实现偏好 | 独立 JPA 实体直接映射表、ID 关联、按需加载、领域服务写入入口；不建立聚合包装类或持久化双实体 |
| 旧代码观察 O | init 将专票置 UNDER_REVIEW／WAITING，validStatus 初始 INVALID；auditPass 仅改变审核状态并登记事件；当前按批次提交存在范围扩大风险 |
| 本轮实现建议 P | 收窄待审守卫、幂等合同、单个同步事件处理器、持久投递意图、隔离工程及测试数据库 |
| 当前授权边界 | 可完成 C0 及可逆的框架构建探查；未生成业务实现或执行迁移 |

## 2. 框架与构建证据

### 2.1 实际基线

源码为 E:/work/gxzd/invoiceservices/pom-parent，提交 5b333d5d24a162671773fd6c57317e06ed8f49ad。构建前后原仓库均无改动。复制 Git 跟踪的 184 个文件到临时目录构建，没有向原框架写 target 或修改 POM。

| 项目 | 本轮核对结果 |
| --- | --- |
| 工具 | Java 1.8.0_361；Maven 3.5.3 |
| 父 POM | com.sinogale:pom-parent:2.0.0-SNAPSHOT；父依赖管理 spring-boot-dependencies:2.1.14.RELEASE |
| 公共包 | com.sinogale:sz-commons:1.0.0-SNAPSHOT |
| JPA | com.sinogale:sz-jpa-spring-boot-starter:1.0.0-SNAPSHOT；javax.persistence、BaseJpaAggregate、BaseRepository |
| 生成器 | com.sinogale:sz-codegen:1.0.0-SNAPSHOT，源码已检查；本轮未构建或运行生成器 |
| 事件／持久化 | 基类继承 AbstractAggregateRoot，带 IDENTITY id、时间戳及 Integer @Version；Repository 保存链需在 C1 验证实际发布及回滚 |

### 2.2 未改动基线与调整探查分开记录

| 探查 | 实际结果 | 解释与证据 |
| --- | --- | --- |
| 未改动框架，离线 compile | 失败，退出码 1 | sz-commons、sz-codegen 的 parent.relativePath 指向 ../pom-parent/pom.xml，与仓库结构不匹配；[结果](c0-evidence/framework-baseline.json)、[日志](c0-evidence/framework-offline-build.log) |
| 仅临时副本修两处路径，离线 compile | 失败，退出码 1 | 缺本地缓存 org.springframework.data:spring-data-commons:jar:2.1.14.RELEASE；只说明离线不可用，不说明制品不存在；[结果](c0-evidence/framework-parent-path-probe.json) |
| 同一调整副本，联网 compile | **成功，退出码 0** | 解析公开依赖后，父 POM、starters 聚合、sz-commons 和 JPA starter 均 SUCCESS；[结果](c0-evidence/framework-online-probe.json)、[日志](c0-evidence/framework-online-probe.log) |

可评审修复为 [两处相对路径补丁](c0-evidence/parent-relative-path-proposal.patch)：将 sz-commons／sz-codegen 的 parent.relativePath 改为 ../pom.xml。只在临时副本试验，不把调整后的成功称为原框架未改动基线通过。

探查命令的主体为 `mvn -B -pl sz-commons,sz-boot-starters/sz-jpa-spring-boot-starter -am -DskipTests compile`；离线轮另带 -o。未执行 install、deploy、业务测试或服务启动。下载仅补 Maven 公共制品缓存，原包中的同名 GX 类没有被伪装成 SZ 依赖。

本轮已证明最小 JPA 相关模块在上述路径调整后可编译，未证明全部 starter、codegen、真实数据库或 MQ 可运行。编译日志仓库 URL 已脱敏，GAV 和错误类别保留。

## 3. 实现合同候选

| 项目 | 具体合同 P |
| --- | --- |
| 输入 | invoiceId、reviewRound、requestKey；actor 从可信调用上下文取得，不采用客户端任意 operateUser 作为身份 |
| 目标 | 一张现存纸质专票，当前审核 UNDER_REVIEW、办理 WAITING、审核轮次匹配；对象资格与授权通过专用策略验证 |
| validStatus | 保留原字段和初始化语义，不把 INVALID 自动认定为不允许审核。现代码有独立有效／无效维护接口，但未补足其业务含义；本切片通过明确资格策略约束，不默默新增 VALID 守卫 |
| 成功变化 | auditStatus→REVIEW_PASS；invoiceStatus 仍 WAITING；创建一条通过决定及一条只指向本申请的渠道提交意图 |
| 轮次 | 验证工程新建 fixture 使用明确 reviewRound；本切片不执行修改重审，也不自动从 createdAt 或 version 推导业务轮次。历史轮次迁移不在本轮范围 |
| 重复请求 | 作用域为可信 actorId＋APPROVE_INVOICE＋requestKey；同作用域同载荷返回已保存决定及 eventId，不重复动作；同作用域异载荷返回幂等键冲突 |
| 载荷指纹 | 对明确版本的规范字段 invoiceId／reviewRound 形成 payloadDigest；不把可变数据库状态纳入重试载荷，也不按普通 Map 的偶然序列化顺序算指纹 |
| 不同键竞争 | 同一申请同轮次只能形成一次有效通过。并发冲突映射为明确错误，不自动伪装为另一个请求的成功 |
| 成功返回 | invoiceId、审核决定 ID、eventId、审核已通过／提交待投递；不宣称渠道受理或已出票 |
| 错误 | 目标不存在、权限拒绝、票种不适用、前态／轮次冲突、幂等键冲突、并发冲突、持久化失败分别表达；API HTTP 映射留待真实 Web 集成 |

同请求重放也先核对当前身份及对象访问资格，不因拿到 requestKey 绕过撤权或数据范围。失败时不返回其他申请的成功记录。错误基类可沿实际 com.sinogale.common.exception.BusinessException(BaseEnum)；新增切片错误枚举不改旧发票错误码协议。

## 4. 目标工程与计划文件

建议在 **E:/ai-work/codebase-reverse/validation/invoice-ddd-pilot/** 建立独立验证 reactor，C1 才创建。根负责模块聚合；framework/ 是受控的框架副本／最小模块集合，保留来源提交与路径补丁；invoice-approval-pilot/ 为业务验证模块。原 E:/work/gxzd/invoiceservices 与原 pom-parent 均继续作为只读参考。

业务模块候选 GAV：com.sinogale.pilot:invoice-approval-pilot:0.1.0-SNAPSHOT，Java 包 com.sinogale.invoicepilot。沿框架依赖管理和 javax 命名空间，不直接改造或重命名旧反编译服务。

下面是计划路径，尚未生成；src/main/java 下以前缀 com/sinogale/invoicepilot/ 表示。

| 计划文件／组 | 设计责任 |
| --- | --- |
| application/InvoiceApprovalService.java | 受代理事务入口，协调可信身份、目标授权、幂等判断、实体迁移和保存；不制造只有转发的空壳分层 |
| application/ApproveInvoiceCommand.java、ApprovalResult.java | 专用命令和返回，不暴露通用 Updater 的受保护字段 |
| domain/invoice/InvoiceRecord.java | AG-02 逻辑根、直接 JPA；保留切片所需字段及类型，负责待审守卫／审核通过及事件登记 |
| domain/invoice/InvoiceAuditRecord.java | 审核决定实体，invoiceRecordId 引用根；本切片添加明确决定、轮次及幂等事实 |
| domain/invoice/InvoiceApprovedEvent.java | 不可变本地事实载荷，包含根身份、决定／操作身份、可信 actor 和必要轮次；不携带整个托管对象图 |
| domain/invoice/InvoiceApprovedEventHandler.java | 单个同步处理器依次保存审核决定与提交意图，失败向发起事务传播；不依赖两个监听器偶然顺序 |
| domain/invoice/InvoiceRecordRepository.java、InvoiceAuditRecordRepository.java | 沿 BaseRepository；定向目标／幂等查询，写入只经业务入口 |
| infrastructure/outbox/OutboxMessage.java、OutboxRepository.java | 持久待投递意图和发送状态，直接 JPA；不是业务聚合包装对象 |
| infrastructure/outbox/OutboxDispatchService.java、SubmissionPublisher.java | 领取、事务外发布、记账及恢复；稳定 eventId。C1 用显式测试适配器，未连接真实 MQ |
| security/ApprovalAccessPolicy.java | 可信身份、对象授权／资格边界；测试实现逐目标明确允许／拒绝，不提供默认全通过的生产实现 |
| src/test/java/.../InvoiceApprovalIntegrationTest.java | 使用真实 Spring 代理、JPA 和测试数据库验证业务效果 |
| src/test/java/.../InvoiceApprovalConcurrencyTest.java | 两个独立事务竞争同一轮次并断言最终行与意图数量 |
| src/test/java/.../OutboxRecoveryTest.java | 验证发布失败、记账窗口和稳定事件身份；不冒称下游 MQ 去重已验证 |

验证工程的 InvoiceRecord 只实现当前合同必需字段；直接映射隔离数据库的 invoice_record，不冒充完整 40 字段旧实体或可直接替换生产服务。需要迁入完整系统时再按字段字典补齐真实映射和兼容约束，不生成第二套持久化对象来转换。

依赖候选为 SZ commons／JPA starter、框架管理的 Spring Boot 测试设施和 H2；JUnit／H2 版本由所选 BOM 实际解析后记录，不凭记忆填写。H2 只用于隔离的事务与并发验证，结果不能替代生产数据库的约束、锁或迁移验收。

生成器保持显式处理：本切片的状态迁移、命令、领域服务与事件由确认设计实现；不生成可任意修改审核状态的通用 Updater。需要 DTO／Query 生成时先在 target 的隔离目录试运行并检查 sourcePath；当前 BaseGenProcessor 的 override 参数没有保护实际写路径，不据 overrideSource=false 承诺不覆盖源码。

## 5. 切片数据与约束

下表是隔离验证 schema 候选，非生产迁移。字段采用明确 JPA 列映射；旧有标量沿原字段类型，新字段标 P。类型／状态 converter 作为专用枚举与转换器文件实现，沿已核对的纸质专票、WAITING、UNDER_REVIEW／REVIEW_PASS 码值，不使用 ordinal。

| 对象 | 本切片必要字段 | 约束／写入责任 |
| --- | --- | --- |
| InvoiceRecord | 基类 id／时间／version；applyFlowNo String，applyBatchNo Long，invoiceType／invoiceStatus／auditStatus／validStatus；reviewRound Long（P） | 申请流水在验证库唯一；受保护字段不经通用 updater。reviewRound 在 fixture 明确赋值，不用技术 version 代替 |
| InvoiceAuditRecord | 基类字段；invoiceRecordId Long、applyFlowNo、operateUser、reason；decision、reviewRound、operationId、scopeHash、requestKey、payloadDigest（P） | 明确 PASS 决定；scopeHash 唯一，审核通过的申请 ID＋轮次＋决定候选唯一；保存原始作用域字段以核验哈希冲突／载荷冲突 |
| OutboxMessage | 基类字段；eventId、eventType、invoiceRecordId、reviewRound、payload、deliveryState、attemptCount、nextAttemptAt、claimToken、leaseUntil、lastError（均 P） | eventId 唯一；本切片提交意图按事件类型＋申请＋轮次唯一；待处理及租约到期查询有索引；发布必须晚于业务提交 |

技术 requestKey 和 actor 标识长度、载荷大小应在验证工程明确校验并与列宽一致；不是沿旧系统未知列宽直接生成迁移。scopeHash／payloadDigest 可采用 SHA-256 十六进制，规范化格式带版本，保存原作用域以避免哈希相同就无条件复用。

不在本切片新增独立“聚合表”。InvoiceAuditRecord 通过 invoiceRecordId 归属逻辑 AG-02；OutboxMessage 是同事务可靠性支撑。即使它们有各自 Repository，也不开放给 Controller 或任意监听器直接修改。

## 6. 实际事务与本地事件调用顺序

1. 从可信调用上下文获取 actor；校验 requestKey、目标和轮次等输入。
2. 在实际受 Spring 代理的事务入口加载目标申请，执行对象访问／审核资格策略。相同请求重放也不绕过这一检查。
3. 按 scopeHash 读取既有决定；同作用域及相同规范载荷则读取已保存结果返回，异载荷拒绝。没有既有决定才进入状态守卫。
4. 校验纸质专票、UNDER_REVIEW、WAITING 及 reviewRound；实体执行通过迁移，登记不可变 InvoiceApprovedEvent。为该动作分配稳定 operationId／eventId，不依赖尚未生成的数据库审核记录 ID。
5. 调用真实 InvoiceRecordRepository.save，沿 Spring Data 聚合事件链发布本地事实；单个同步处理器保存决定和 OutboxMessage，任何异常传播并令整体回滚。
6. 同事务读取本次已保存决定及意图构造返回，必要时显式 flush，确保版本／唯一冲突可见。事务提交成功后才将成功结果交给调用方；不在事务尚未提交时调用发布器。

实体已经存在，因此事件可以携带确定的 invoiceRecordId。事件不依赖监听器从全局上下文补拿 actor，也不把可变实体给异步线程。若 Spring 事件链配置或真实 Repository 保存路径不符合上述假设，C1 必须通过事件次数／回滚测试发现并调整明确的协调实现，不能只因 registerEvent 被调用就宣称通过。

并发方案先采用根 @Version＋数据库唯一约束：相同初态的两个事务允许竞争，但最多一次有效通过／决定／意图提交。成员保存也在同根操作中完成，不另开 REQUIRES_NEW。捕获并发／唯一冲突的业务映射放在失败事务之外，不能在已回滚事务中继续查询并假装成功。

本切片不修改订单登记和额度归属，所以无需同时加载所有关联订单。若后续需要驳回释放、修改重审或通过时改登记，必须在相应切片扩充受保护写集合，而不是悄悄加入这个监听器。

## 7. 待投递恢复和外部边界

OutboxDispatchService 以独立短事务领取到期 PENDING 或租约已过期的记录，通过 version／claimToken 竞争，提交领取后才在事务外调用 SubmissionPublisher。发布完成后另开事务确认同一 claimToken 并记账；失败保留错误及下一次可检查时间。

发布成功但记账前失败可能再次发布同一 eventId，这是允许的故障窗口。过期领取的旧处理者不能覆盖新 claimToken 的记账；外部接收者仍须按事件／业务请求身份去重，租约不提供外部恰好一次执行。

C1 的测试发布器按配置显式模拟失败、受理和重放，仅证明意图可发现、领取不长期持数据库锁、eventId 稳定及本地恢复。**不实现或宣称真实 ONS 消费端、渠道受理、出票结果或跨服务恰好一次。** SV-08 中真实消费端事务去重部分继续留在后续切片。

测试时通过可控时钟及明确参数推动过期／重试，不靠长时间 sleep；传输重试参数与已确认的“冲红若干次后人工介入”属于不同策略。真实消息重试上限、死信和人工告警未定，不在本切片伪造业务默认次数。

当前提交意图载荷只需精确目标、事件／动作身份和轮次，用于切片验证。接入真实渠道前必须落实 EC-01 的票项、销方、处理版本及必要快照契约，不能把只含目标 ID 的试验消息直接当作生产开票请求。

## 8. 验证计划与完成口径

| 检查 | 对应设计／场景 | C1 中有意义的验证 |
| --- | --- | --- |
| CT-01 单票通过 | SV-01，BEH-07，TX-03 | 经真实 Spring 代理调用后，根为 PASS／仍 WAITING，决定与意图各一条，目标正确 |
| CT-02 同批隔离 | SV-02，AC-13，SC06-05 | A、B 同批，只通过 A；检查数据库及解析后的意图，B 仍待审且无意图 |
| CT-03 失败回滚 | SV-03，D5V-03 | 在同步后续保存中注入真实数据库／持久化失败；新事务读取，根／决定／意图没有部分提交，未报告成功 |
| CT-04 同键重试 | SV-04，BR-12 | 重放后返回同决定及 eventId，数量不增长；不是只断言某方法调用了一次 |
| CT-05 同键异载荷 | SV-05 | 同作用域指向其他申请／轮次时冲突，两个目标都没有额外写入 |
| CT-06 非法状态／授权 | SV-06，BR-11 | 非专票、非待审、非 WAITING、旧轮次及对象权限拒绝分别覆盖，拒绝后数据库无副作用 |
| CT-07 并发竞争 | SV-07，D5V-04 | 两个独立事务以屏障控制相同初态读入，再竞争；检查只有一组决定／意图，另一方结果明确 |
| CT-08 投递恢复 | SV-08 的生产者侧，D5V-06 | 发送前失败、发送后记账前故障、租约过期及旧 token 记账被拒，稳定 eventId 可重放；真实 MQ 消费方仍未验证 |

错误／回滚测试使用应用真实事务和数据库，不把整个用例包在测试类自动回滚事务里掩盖提交行为。并发线程各用独立事务／持久化上下文；屏障和受控时钟用于确定触发竞争，不通过加延时碰运气。

C1 计划先执行最小框架／业务模块编译，再运行审核、回滚、并发和投递测试；只在新失败或新改动时扩大范围。目标构建命令以 C1 实际生成的 reactor 为准，候选为 `mvn -pl invoice-approval-pilot -am test`，不能现在把不存在的模块命令标成已执行。

H2 的通过只形成隔离验证结果。真实数据库方言、索引／锁、旧数据兼容、实际身份平台和 MQ／渠道协议另作接入门槛；不能在 C2 把本切片扩写为全系统生产验收。

## 9. 就绪条件、风险与评审点

| 项目 | 当前状态／处理 |
| --- | --- |
| 设计范围及最小合同 | 已具体到本文件，仍为待确认实现方案；用户继续 C0 不自动等于确认全部政策 |
| 框架最小编译 | 路径修正后的临时副本已通过；C1 仅在隔离工程落实补丁并重新建立可复现构建，不修改原框架 |
| 隔离数据库／授权验证 | 推荐 H2＋明确的逐对象测试策略；真实生产数据库与岗位平台仍未知 |
| 金额、取消、驳回释放、重试上限 | 对本切片排除的分支继续阻塞，不由编码阶段默认决定 |
| codegen | 静态发现输出保护风险，尚未试生成；仅有需要时在隔离目录执行，不为展示生成器而开放业务写入 |
| 业务实现／集成测试 | 尚未执行，本轮只有框架 compile 和静态 C0 检查 |

本轮需要评审的是：按第 3 节合同实现单票通过；采用第 6 节的根版本／同步事件／同事务持久意图方案；以隔离工程和测试数据库完成第 8 节验证。这样可以在不猜金额、取消和人工政策的情况下验证 coding skill 的一个真实业务切片。

按 [gx-ddd-coding SKILL.md](C:/Users/63059/.codex/skills/gx-ddd-coding/SKILL.md) 的 C0 要求“展示结果后等待确认”，本轮停在具体方案评审。确认后进入 C1，创建隔离工程、实现代码并运行验证；不要求用户逐个类或工具调用重复确认。

静态检查见 [c0-integrity.json](c0-integrity.json)；过程与结论边界见 [C0 试用记录](c0-review.md)。本轮没有修改发票业务源码、数据库或 Git 远端，也没有启动服务或发送 MQ。
