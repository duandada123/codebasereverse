# 05 样例评审 · 问题 1　保存主子表后怎样审核

2026-12-28，基于交接版本 `832bf11`。**已确认的定位**是同时收录研发标准与业务场景参考，严格审查两类内容。具体组合方式和单项规则仍待确认。以下记录保留原有生成标准、独立 Skill 和 05 回归基线。

## 四个样例的首次审查

按具体写法给出意见。同一份代码可以有值得借鉴的业务行为，也可以有需要改正的包位置。通过测试只说明对应断言成立。

| 场景 | 当前证据支持什么 | 需要把关的内容 |
| --- | --- | --- |
| [01 字典查询](../../../team-java-assets/05-examples/01-query.md) | 只生成详情、分页符合按需生成约定。测试核对了按键分页和未开放新增接口。 | 空条件允许全量分页仅适用于该演示。详情不存在、数据权限与同时间戳排序均未由这项测试验证。 |
| [02 主子表](../../../team-java-assets/05-examples/02-header-lines.md) | H2 已验证第二行落库失败后表头和第一行回滚。 | 同码合并是样例假设。真实票项还涉及税率、单位等属性，须明确合并键。重复提交的处理需要独立验证。 |
| [03 审核](../../../team-java-assets/05-examples/03-review.md) | 可参考待审前态保护、按单决策及非法操作不新增事件。 | [ReviewDecided](../../../team-java-assets/05-examples/demo/src/main/java/com/zdph/trial/domain/review/event/ReviewDecided.java) 已按[工程标准](../../../team-java-assets/02-scaffold/standard.md)从对象根包移到 `domain.review.event`，复测通过。驳回终态仅适用于本轮，详见[修改重审评审](resubmission.md)。 |
| [04 订单路由](../../../team-java-assets/05-examples/04-routing.md) | 纯 Java 测试验证已有结果时跳过执行、唯一命中执行一次、无匹配或多匹配时拒绝。 | 多匹配时拒绝是样例选择。已有结果查询未覆盖并发到达，不能用作分布式防重保证。 |

### 建议采用的评审方法（待确认）

1. **审标准。** 每条规则列明依据、适用条件、例外、正反例和验证方式。已有标准直接引用，新增规则经确认后再进入生成约束。
2. **审场景。** 从参与者和操作对象追到状态、事务、事件及失败恢复。逐项比对包位置、命名、接口和方法职责。标出合成假设、真实来源差异和不能复制的代码。
3. **审结论。** 对每项写法明确可复用范围、未验证项及阻止采用的问题。涉及修改时先修正并复测，再决定是否作为标准示范。保留未通过的反例及理由，避免被当作正例检索。

## 建议按业务操作组合样例，单独记录生成深度

用例是“提交审核单，稍后由审核人处理”。申请人提交后需要拿到单号并离开。审核人随后凭单号办理。两次操作共享审核单和明细，通过已提交的待审状态衔接。人工等待期间没有打开的数据库事务。

| 操作 | 选择哪些样例 | 复用和验收边界 |
| --- | --- | --- |
| 提交审核单 | [02 主子表](../../../team-java-assets/05-examples/02-header-lines.md) 的 S03、S07 | 一次本地事务保存表头与明细。失败整单回滚。成功返回单号，状态为待审，此时没有审核结果事件。 |
| 审核指定单据 | [03 审核](../../../team-java-assets/05-examples/03-review.md) 的 S05、S08，配合 S07 | 独立事务按 ID 加载该单，检查前态并登记决策事件。非法目标保留原单和明细。若审核需要复核明细，再按需读取。 |
| 查询待审列表 | 有独立查询需求时参考 [01 查询](../../../team-java-assets/05-examples/01-query.md) | 补充可见范围、过滤、排序和分页。审核内部按 ID 加载无需额外生成查询接口。 |
| 按渠道选择处理方式 | 有不同处理策略或明确顺序时参考 [04 路由](../../../team-java-assets/05-examples/04-routing.md) | 明确匹配优先级、无匹配和多匹配结果。通过与驳回两个目标本身无需引入处理链。 |

共用一套 [Review](../../../team-java-assets/05-examples/demo/src/main/java/com/zdph/trial/domain/review/Review.java)、明细、仓储和[应用服务](../../../team-java-assets/05-examples/demo/src/main/java/com/zdph/trial/domain/review/application/ReviewServiceImpl.java)。组合的结果是 `submit` 与 `decide` 两个方法及各自的验收条件。若需求改成“保存即自动审核，失败整单撤销”，须重新确定同一事务内的调用与失败语义。

[建设方案 v0.3](../../../team-java-assets/10-documents/建设方案/team-code-generation-skill-v0.3.md) 第 4.4 节允许一个功能覆盖多个编号。S 编号说明要实现的行为与约束。L3/L4 说明由生成器完成多少工作。当前沿用 L3，生成器负责固定结构，业务行为和场景测试按需求实现。组合多个编号不会自动升级到 L4。

## 历史实现与样例的区别

- [发票业务主链](../../invoiceservices/business-flows.md) BR-07、SC-05 与本机源码均可见，`MakeOutInvoiceEventProcessor.saveInvoiceInfo` 先取得票据 ID，再绑定票项和订单关联。专票初始待审，`InvoiceRecordServiceImpl.reviewPass/reviewReject` 按 ID 调用实体行为。历史通过监听器按批次发消息，单票审核与整批提交的范围需要另行核对。
- [订单业务主链](../../orderservices/business-flows.md) 与本机 `OrderCoreServiceImpl.qrCodePayOnline` 可见，预授权记录、后付费标志决定分支。普通扫码分支再执行有序检查。这说明路由有具体触发条件。
- 合成样例约定同码累加、驳回终态、重复审核报错。上述假设不直接用于发票。发票的驳回后修改重审仍需明确原单修改或新单关联。内存事件也无法证明批次 MQ 投递、生产权限或跨服务一致性。

## 验证与复现

本机使用 Python 3.11.5、JDK 8u361、Maven 3.5.3 和交接包离线仓库。框架原件 190 份与解压目录逐字节一致。缓存中 13 份团队 POM 均能匹配源码，生成器 JAR 与 [04 指纹](../../../team-java-assets/04-code-generator/inventory/processors.json)一致。

1. 在工程根目录执行 `python -B -X utf8 scripts/project_paths.py --verify`。实测 **PASS 10**，用例名称和 12 份输入指纹均与[基线](../../../team-java-assets/05-examples/inventory/verification.json)一致。
2. 使用上一步打印的临时目录，在独立副本中运行[组合测试](CompositionProbeTest.java)。三个测试方法都没有外层事务。每次服务调用返回后重新查库，核对状态、两行金额与总额、事件对象及数量。

~~~powershell
$run = Read-Host '输入上一步打印的 ph-examples 临时目录'
$trial = Join-Path $run 'trial'
$probe = Join-Path $run 'composition-review'
New-Item -ItemType Directory -Path $probe -ErrorAction Stop | Out-Null
Copy-Item -LiteralPath "$trial\src" -Destination $probe -Recurse
Copy-Item -LiteralPath "$trial\pom.xml" -Destination $probe
Copy-Item -LiteralPath 'docs/project-management/05-review/CompositionProbeTest.java' -Destination "$probe\src\test\java\com\zdph\trial"
$repo = (Get-Content -LiteralPath paths.local.json -Raw -Encoding UTF8 | ConvertFrom-Json).mavenRepo
$options = @()
if ($repo) { $options += "-Dmaven.repo.local=$((Resolve-Path -LiteralPath $repo).Path)" }
mvn -B -o @options -f "$probe\pom.xml" "-Dtest=CompositionProbeTest" test
~~~

| 补测场景 | H2 与本地监听器实测结果 |
| --- | --- |
| 连续提交两张单，只通过第一张 | 两个 ID 不同，第一张通过，第二张待审。两单均保留 A 1.30、B 2.00、合计 3.30。仅收到第一张的通过事件。 |
| 提交后依次传入空目标、待审目标，再驳回 | 前两次均抛异常，原单待审、明细保留、无决策事件。随后驳回成功，仅收到一次驳回事件。 |
| 对已通过、已驳回的单据分别再次指定三种状态 | 六次操作均被拒绝。原决策和明细不变，每张单只有首次决策的一个事件。 |

### 外部源码的证据范围

[来源清单](../../../team-java-assets/05-examples/inventory/sources.json)包含 25 次引用，去重后为 23 个文件。本机全都找到，发票整文件 SHA-256 匹配 10/20 次，订单匹配 0/5 次。仅转换 LF 与 CRLF 未消除差异。未修改业务源码或历史指纹。

逐段按 LF 连接行内容、不追加末尾换行，再核对 SHA-256。共 36 段，27 段原位置匹配，2 段平移后匹配（`InvoiceRecord` 256–258 移到 257–259，`InvoiceReviewController` 43–53 移到 35–45）。另 7 段经本机静态阅读，保留下列差异，无法认定两个版本完全一致。

| 未匹配的历史片段 | 本机可见行为 |
| --- | --- |
| MakeOutInvoiceEventProcessor 102–181、InvoiceRecordItem 50–57 | 绑定主键后逐行保存，明细有数量初始化和金额累加行为。 |
| OrderCoreServiceImpl 139–193、464–478 | 两次成功标志检查都在实际加锁前，缺预授权记录时调用旧系统。 |
| QrCodePayOnlineProvider 30–60、ProviderConfig 244–258、DefaultPayOnlineFilterChain 16–27 | 普通扫码通过处理链，按配置由重复检查开始，当前节点显式调用 fireNext 才进入下一节点。 |

本轮未运行真实发票和订单服务。问题 2 从[审核状态保护与修改重审](resubmission.md)继续。
