# 05 · 标准功能样例库

结对评审时可先查[工程目录与职责说明](../02-scaffold/package-guide.md)，对照发票中心的实际调用链判断代码归属。

样例库同时提供**已确认的研发标准**和**业务场景参考**。标准说明在什么条件下必须遵循哪些约定，业务场景展示这些约定如何用于具体需求。两类内容都要评审。当前四个样例仍在评审中，不能整份作为生成模板。见[逐项审查与已知差异](../../docs/project-management/05-review/README.md#四个样例的首次审查)。

| 使用目的 | 依据与边界 |
| --- | --- |
| 确定包结构、接口位置和生成职责 | 查[工程标准](../02-scaffold/standard.md)、[业务模板](../03-live-templates/README.md)和[注解生成规则](../04-code-generator/README.md)。例如领域事件放在对象包的 `event` 子包。 |
| 参考业务实现 | 按用例选择下表的场景，核对前提、调用链、测试和例外。例如可参考审核前态校验，驳回后能否重审由目标需求决定。 |
| 发现差异 | 保留来源和差异记录，明确哪些代码不可照搬。例子中的简化写法、未决规则和历史缺陷不能覆盖已确认标准。 |

样例编号 S01–S15 沿用[建设方案第 4.4 节](../10-documents/建设方案/team-code-generation-skill-v0.3.md)。本目录的 01–04 为阅读顺序。

| 需求特征 | 阅读入口 | 可运行代码 | 验收重点 |
| --- | --- | --- | --- |
| 单对象、详情、等值过滤、分页 | [01 字典查询 · S01/S02](01-query.md) | [计划](demo/dictionary.json) · [服务](expanded/com/zdph/trial/domain/dictentry/application/DictEntryServiceImpl.java) | 返回范围、总数和未开放的写接口 |
| 主子表一起保存 | [02 表头和明细 · S03/S07](02-header-lines.md) | [事务入口](demo/src/main/java/com/zdph/trial/domain/review/application/ReviewServiceImpl.java) | 相同编码合并、金额一致、第二行失败全部回滚 |
| 有前态限制、审核结果和事件 | [03 审核 · S05/S08](03-review.md) | [实体行为](demo/src/main/java/com/zdph/trial/domain/review/Review.java) · [本地事件](demo/src/main/java/com/zdph/trial/domain/review/event/ReviewDecided.java) | 禁止重复通过与驳回后直接通过，非法操作不多发事件 |
| 有序校验、多种策略和提前终止 | [04 订单路由 · S06](04-routing.md) | [路由类](demo/src/main/java/com/zdph/trial/domain/route/RequestRouter.java) | 支持、拒绝、重复、匹配冲突时的执行次数 |

只需常规增改查和启停时，可直接查看 [03 的六种方法输入](../03-live-templates/tests/full.json)及[接口测试](../03-live-templates/tests/full/OperationsTest.java)。创建和更新方法必须出现在已确认的需求中。审核类命令需要单独的前置条件和状态行为。

## 从逆向资料继续提炼

- 在[发票数据与组件](../../docs/invoiceservices/data-and-components.md)查字典和数据约束，在[发票业务主链](../../docs/invoiceservices/business-flows.md)查主子表、审核和异常分支。
- 在[订单业务主链](../../docs/orderservices/business-flows.md)查校验顺序与路由，在[订单与发票集成](../../docs/orderservices/invoice-integration.md)核对服务边界。
- 记录场景编号和调用链，用[来源清单](inventory/sources.json)复核本机代码。分开写明历史实现、适用前提、反例和拟采用的规则，补上可运行测试后再评审。换机器时见[项目交接](../../docs/project-management/README.md)。

## 怎样在代码生成中使用

1. **C0–C1 确认依据。** 记录需求版本、用例、领域行为、表结构、接口、权限和失败结果。样例中的业务假设只在该样例内有效。对于主子表审核，可以组合 02 与 03。
2. **C2 选择生成来源。** 用 [02 工程标准](../02-scaffold/standard.md)选择工程结构，用 [03 业务模板](../03-live-templates/README.md)确定 methods 和 http，用 [04 生成规则](../04-code-generator/README.md)核查处理器写入范围。列出需要开发者或 AI 实现的业务方法。
3. **C3–C4 编码。** 01 用脚本生成，02 和 03 共享同一组审核单实体与服务，04 为独立的纯 Java 示例。expanded 保存 01 的七份源码快照供阅读，运行时由脚本重新生成，不要与生成物重复复制。普通业务实体和仓储按需要手写或调整，不能让模板重新覆盖已有行为。
4. **C5–C6 验收。** 将示例断言改成当前需求的前态、输入、输出、数据库变化及禁止副作用。分别注明实测项与未验证项。不要把参考项目中的特定渠道、默认状态、返回 0 或捕获异常后继续执行的做法直接写入新工程。

## 运行与证据

使用工程内的独立 Skill、JDK 8、Python 3.9+ 和具备离线依赖的 Maven。框架 com.bjzdph 构件可从 [01 框架](../01-framework/README.md)安装。在本目录运行以下命令。

~~~powershell
$skill = Join-Path (Get-Location).Path '../../skills/team-java-codegen'
python -B -X utf8 ./verify.py $skill
~~~

[验证脚本](verify.py)在新临时目录生成空工程和字典模型，执行编译前检查及首次编译，生成服务，加入自定义示例后再次检查并运行 Maven 测试。演示用表只在 H2 测试上下文创建。日志保存在命令输出的临时目录中。

| 运行范围 | 结果 | 测试依据 |
| --- | --- | --- |
| 字典查询、主子表、审核 | 5 项通过 | [ExampleTest](demo/src/test/java/com/zdph/trial/ExampleTest.java) |
| 路由与提前返回 | 4 项通过 | [RoutingTest](demo/src/test/java/com/zdph/trial/RoutingTest.java) |
| Spring、JPA、QueryDSL 上下文 | 1 项通过 | [脚手架测试](../02-scaffold/templates/ApplicationTest.java.tpl) |

[测试记录与输入指纹](inventory/verification.json)中记录了 10 项测试。明细回滚用例特意触发 H2 列长度错误 22001，并断言失败后两表行数均未改变。

[23 份来源文件索引](inventory/sources.json)给出相对各服务 Java 业务根包的路径、行段和内容指纹。两个同名 InvoiceRecord 按服务和路径区分。这里只对指定服务做静态复核，没有执行原业务服务。原订单工程的历史入口只用于追踪调用顺序，不引入旧传输框架。

## 评审边界

按已确认需求生成方法和接口已有工程标准依据。事务的具体分工、通过实体方法改变状态和有条件地使用路由仍在评审。示例假设包括同码相加、驳回为终态、重复审核报错和多策略匹配时报错。是否采用这些业务语义取决于具体需求。

当前验证覆盖本地 H2、MockMvc、内存事件和纯 Java 策略。真实业务 DDL、数据权限、事务提交后可靠投递、并发竞争和外部渠道仍待对应的上游设计及环境验证。
