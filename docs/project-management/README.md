# 项目交接与跨机器工作

两台电脑都打开原工程 **codebasereverse**。Git 同步研发标准、样例、脚本和决策。每台电脑自行定位源码和依赖。换机从这里继续，不依赖之前的聊天记录。

## 2026-12-28 下班交接 · 05 标准功能样例库

**接续点**　当前在结对评审 `DomainService`、`Application Service` 和实体的职责。目录和分包已经确认。下午已逐条解释 07–10，**01–10 仍为候选规则**。下次直接看订单登记的 `makeOutInvoice`，先评审一条金额校验，不重做环境接入或重新讨论 A/B 重审模式。

### 换机后先做这三步

1. 在另一台电脑打开原工程。先运行 `git status -sb`，确认在 `main` 且工作区干净，再运行 `git pull --ff-only origin main`。有改动或分叉先保留并检查。拉取后重新读本页和[当天总结](2026-12-28.md)。已有交接版的电脑也从共享分支快进。
2. 使用该电脑已有的 `paths.local.json`，运行 `python -B -X utf8 scripts/project_paths.py`。缺少本机输入时见下方接入说明。业务源码未找到时可读评审文档继续讨论，明确标出无法复核之处。
3. 需运行样例时，使用仓库内的 `skills/team-java-codegen`。执行 `python -B -X utf8 scripts/project_paths.py --verify`，预期 `PASS 10`。另有 [3 项组合测试](05-review/README.md#验证与复现)单独运行。下午的 3 项 JPA 实验为临时工程验证，结论和 SQL 次数见当天总结。

[2026-12-28 上午与下午工作总结](2026-12-28.md)汇总工程接入、样例评审、已确认的分包规则、读写职责候选规则和 JPA 验证结果。

| 工作 | 现状与下一步 |
| --- | --- |
| 框架、脚手架、Live Templates、注解生成 | 01–04 已有基线和验证记录，见[研发资产目录](../../team-java-assets/README.md)。 |
| [05 标准功能样例](../../team-java-assets/05-examples/README.md) | 2026-12-28 已接入 832bf11，已按工程标准调整审核事件包。离线回归 10 项、隔离组合测试 3 项通过。外部源码有指纹差异，见[问题 1 评审记录](05-review/README.md)。 |
| **下一步** | 对照[目录职责及实际调用链](../../team-java-assets/02-scaffold/package-guide.md)，评审候选规则 09。当前应用服务校验可开金额大于零，实体校验未开票状态。讨论是否把两个必要条件统一放进实体行为，核对失败时状态、事件及错误返回。确认读写分工后再进入 Entity 基类评审。 |
| 方案版本 | [建设方案历史](../../team-java-assets/10-documents/建设方案/README.md)保留 v0.1–v0.3，v0.4 内容待定。修改方案时保留旧版本。 |

### 样例库定位已确认，以下问题逐项评审

1. 单表查询、主子表、状态变更和路由能否按场景组合？建议与 L3/L4 等生成层级分开描述，先用“保存主子表并审核”验证组合方式。
2. 有前置状态和业务约束时，是否由实体方法保证合法转换？简单增删改查可简化到哪一步？
3. Controller、应用服务与事务、领域服务、实体、仓储、对象转换 Mapper、事件分别承担什么职责？哪些条件下才需要新增一层？
4. 历史代码中直接返回 0、未核对保存结果、缺少状态保护、仅在加锁前判断成功等写法，哪些应列入反例？需要哪些失败、重试与并发测试？

**可直接给 Codex 的续接指令**

> 请检查原工程的分支和工作区，干净的 main 用 git pull --ff-only origin main 同步。读取 docs/project-management/README.md、docs/project-management/2026-12-28.md 和 team-java-assets/02-scaffold/package-guide.md，检查本机路径。继续 05 样例库结对评审，从候选规则 09 开始。对照 OrderApplyRecordServiceImpl.makeOutInvoice 和 OrderApplyRecord.makeOutInvoice，先展示原代码、建议代码和判断依据，讨论可开金额与状态校验的归属。一次只评审一项，等我确认后再纳入生成规范。

## 目标与边界

目标是让团队对同一份已确认需求，能重复生成结构一致、可评审、可测试的 Java 工程。需求分析由上游完成，输入包含用例、领域规则、接口、验收条件、数据库物理设计，以及单列的技术建议。遇到缺项或冲突先记录待确认点，不能从旧代码自行补业务规则。

| 入口 | 用法 |
| --- | --- |
| [逆向工程](../../SKILL.md) · [发票](../invoiceservices/README.md) · [订单](../orderservices/README.md) | 用场景、数据与调用链定位候选模式，复核原始源码和版本差异。 |
| [研发资产](../../team-java-assets/README.md) | 保存框架约束、模板、验证证据、样例与评审结论。这里是原仓库内的普通目录。 |
| [独立代码生成 Skill](../../skills/team-java-codegen/SKILL.md) | 只按已确认输入编码，与逆向、项目上下文和需求分析技能分开维护。以仓库版为准，个人目录的安装副本需另行更新。 |

每条候选规则记录来源场景、适用条件、反例、可运行样例及验证结果。只有团队确认后才更新生成标准。样例中的同码合并、驳回终态、重复请求处理等假设不得直接套用到新需求。

### 已确认的生成约定

- [工程标准](../../team-java-assets/02-scaffold/standard.md)以 Java 8、Spring Boot 2.1.14 为基线，默认 JAR，有外部容器部署要求时选 WAR。业务根包默认 `com.zdph`，框架包 `com.bjzdph`，模板前缀 `ph-`。不新增 HSF 模板。
- 新工程一个逻辑聚合对应一个 `domain` 下的业务包。聚合根、聚合内实体、值对象及专属枚举同包。保留 Controller。服务接口与实现同放 `domain.<业务包>.application`，仅生成需求指定的方法。
- MQ 消费者与发送适配器放 `infrastructure.mq`，不另建根级 `listener`。新工程的 MQ Java 配置类统一放 `infrastructure.config`，与历史发票中心的配置类位置有差异。聚合内的本地事件处理器保留在 `domain.<业务包>.event`。
- [Live Templates](../../team-java-assets/03-live-templates/README.md)、Lombok 和[注解处理器](../../team-java-assets/04-code-generator/README.md)各自负责固定产物。DTO、VO、Query、Updater 可持续派生。对象转换接口首次生成后停用 `GenMapper`，保留 MapStruct 的 `@Mapper`，再添加手写方法，防止重编译覆盖。

## 第一次在另一台电脑接入

1. 已推送到共享分支时，先按下节同步。若最新整合只在原电脑，解压新版交接包到仓库外的短路径，按包内 `START-HERE.md` 接入现有工程。不要直接覆盖工程、复制 `.git` 或再建一套研发仓库。
2. 在工程根目录检查 `paths.local.json`。没有时从 [paths.example.json](../../paths.example.json) 复制。使用正斜线，绝对路径或相对本工程根目录均可。项目根目录由[检查脚本](../../scripts/project_paths.py)自动定位。

| 配置项 | 每台电脑分别填写 |
| --- | --- |
| `invoiceServices` / `orderServices` | 发票 / 订单各自包含多个服务模块的父目录。按本机实际位置填。没有源码时留空，仍可阅读逆向资料和运行独立样例。 |
| `framework` | 框架根目录，默认指向本机 `team-java-assets/01-framework/sources/pom-parent`。可改成外部源码目录，构建前先核对坐标和版本。 |
| `mavenRepo` | 本机 Maven 缓存或解压后的 `maven-repo`。为空时使用 Maven 默认配置。若指向交接包目录，请保留解压目录。 |

~~~powershell
python -B -X utf8 scripts/project_paths.py
python -B -X utf8 scripts/project_paths.py --verify
~~~

第一条检查目录和[样例来源清单](../../team-java-assets/05-examples/inventory/sources.json)。同一文件可能被多个场景引用。遇到差异先核实版本和换行符。历史文档里的外部源码绝对路径仅表示当时的取证位置，用 `python -X utf8 scripts/project_paths.py --resolve "原链接中的完整源码路径"` 映射到本机。若模块更名，按类名和来源清单重新定位。第二条需要 Python 3.9+、JDK 8、Maven 和离线依赖，预期 `PASS 10`。它运行隔离样例，未验证真实服务、生产数据库和跨服务并发。

## 日常换机

**开始工作**　在原工程根目录运行 `git status -sb`，确认是 main 且工作区干净，再执行 `git pull --ff-only origin main`。有未提交内容先检查保存，分支分叉先比较双方提交。禁止用强推或硬重置解决交接冲突。

**离开电脑前**　更新上方“当前进度”，写明已确认事项、改动入口、验证结果、未决问题及下一步。用 `git status -sb` 检查范围，按本次实际文件执行 `git add -- 文件路径`。下面几条依次执行，提交说明换成本次实际内容。

~~~powershell
git diff --cached --stat
git diff --cached --check
git commit -m "记录样例评审结论和下一步"
git push origin main
git status -sb
git rev-parse HEAD
git ls-remote origin refs/heads/main
~~~

只有本地提交不会更新另一台电脑。确认最后两条的提交号一致，回到另一台再拉取。推送被拒时保留本地提交，先查明远端新增内容。若当日没有变更，跳过暂存和提交。

**不会自动同步的内容**　`paths.local.json`、框架原件目录 `team-java-assets/01-framework/sources/`、外部业务源码、Maven 缓存、用户目录的 Skill 副本以及聊天记录。原件或依赖版本变化时，另外同步获准共享的文件，并在这里记录版本与验证结果。请勿提交本机配置、私有凭证、缓存、备份或交接压缩包。
