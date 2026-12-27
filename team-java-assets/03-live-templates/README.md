# 03 · 按需生成团队业务代码

[使用指南](release/references/objects.md) · [IDEA 模板组](release/assets/objects/idea/bjzdph.xml) · [仅查询计划](release/assets/objects/lookup.json) · [六种操作样例](tests/full.json) · [验证记录](inventory/release-check.json)

## 已确认规则

- 同一个 application 包中使用 I{Entity}Service 与 {Entity}ServiceImpl。
- 从需求选择 methods。Controller 只开放 http 所列的子集。未声明 HTTP 操作时不生成 Controller。
- IDEA 与命令行使用同一组类和方法定义。新模板框架前缀为 com.bjzdph。业务根包仍由 com.zdph 和业务后缀组成。构建使用本地安装的同名框架构件，验证采用默认参数。
- HSF 不进入本期生成器、IDEA 发布模板或 Skill。历史资料保留原貌，供追溯来源与签名差异。

## 模板如何使用

从 [17 项迁移对照](inventory/migrated.json) 中拆出类、方法、映射签名及片段。该清单仅作迁移对照，原有整类 CRUD 不直接执行。生产使用 release 下的模板。IDEA 模板组中有 5 个类骨架、18 个分层方法、5 个生成注解、2 个转换签名和 11 个辅助片段。IDEA 中若仍有原 phzd 组，留意同名快捷键。导入和自动重排尚未在 IDE 实机核验。

例如只允许查询时使用下列字段。需要在应用内部更新但不公开更新接口时，仅向 methods 增加 update，并在模型中明确可更新字段。

~~~json
{
  "methods": ["findById"],
  "http": ["findById"],
  "route": "trialPart"
}
~~~

正式发布的查询计划只触发 GenVo。下方早期验证为检查注解兼容性曾主动开启全部生成器，两者用途不同。复现本期验证时，在本目录运行以下命令。样例使用 H2 和 MockMvc，只写到新建的临时工程。

~~~powershell
python -B -X utf8 ./tests/verify.py ./release
~~~

[验证脚本](tests/verify.py)检查全部 728 个非空组合的文件及方法选择，两个代表性工程实际编译并验证 HTTP 行为。检查只读服务不会开放写接口，完整服务的新增、更新、分页、状态行为和 Mapper 交接均按样例验证。手写 Java 片段、真实权限和物理设计仍需按具体需求评审。

## 早期样例与原始证据

[20 项评审](review.md) · [原始模板清单](inventory/templates.json) · [验证记录](inventory/verification.json) · [已确认的工程规则](../02-scaffold/standard.md)

迁移后的输入为 [phzd.xml](../01-framework/sources/settings/templates/phzd.xml)。20 条均为 JAVA_CODE 上下文。5 个模板共 13 处框架导入。声明的变量表达式只有空值、currentPackage() 和 camelCase(entity)，未发现脚本调用。清单保留了正文、变量属性、上下文及 SHA-256。只修改了资产库副本。

## 从 IDE 模板到可复现代码

| 输入 | 处理方式 | 本轮样例 |
| --- | --- | --- |
| entity、tableName | 分别来自领域设计和物理设计 | TrialPart、trial_part |
| currentPackage() | 实体所在包由业务根包、domain 和对象包确定 | com.zdph.trial.domain.trialpart |
| camelCase(entity) | 显式给定变量名，避免推测缩写规则 | trialPart |
| 路由 | 单独给出，以接口契约为准 | GET /trialPart/findById/{id} |
| 业务包和框架包 | 分别由项目参数和真实构件确定 | com.zdph.trial、com.bjzdph |

试验使用合成对象，主键为 Long，继承 BaseJpaAggregate，增加一个非空 label 字段。只开放按 ID 查询，查无记录时应用服务抛出 BusinessException。为检查生成器兼容性，样例特意触发全部五个处理器。该组合不作为所有查询的生成要求。

1. 使用发布包内的工程脚手架创建空 JAR 工程。根据 [model.json](probe/model.json) 生成实体和仓储，改造自 ph-entity 和 ph-rep。补齐框架及业务类型导入。
2. 首编后核实 Mapper，移除实体的 GenMapper 和导入，再向已有接口补充 entityToVo。首次尝试只补签名时，MapStruct 无法将 createdAt 从 Instant 转为 Long。采用 ph-mapper 的 uses 配置，引用框架 DateMapper，验证毫秒值。没有重复创建 Mapper。
3. 根据 [lookup.json](probe/lookup.json) 生成同包的 ITrialPartService 和 TrialPartServiceImpl、独立 controller 及测试。仅提取 ph-service、ph-impl、ph-controller 中按 ID 查询的部分。服务的 VO 构造器路径和 Mapper 转换分别验证。
4. 执行两轮 Maven 测试，第二轮使用全新的 target 目录。两轮各通过四项测试，覆盖 Spring 与 JPA 上下文、H2 持久化及 MockMvc 查询、查无记录、未开放新增接口。两次比较 10 份源码，包含 7 份持续派生类、Mapper 接口、MapperImpl 与 QueryDSL Q 类型，逐字节一致。

## 复现早期样例

使用 JDK 8、Maven 3.5.3、Python 3.9+ 和已缓存的团队 Maven 构件。在此目录运行下方命令。脚本只在新建的临时目录写工程及验证输出。固定样例中的生成计划不能直接用于存量业务工程。

```powershell
$skill = Join-Path (Get-Location).Path '../../skills/team-java-codegen'
python -B -X utf8 ./probe/verify.py $skill
```

[验证脚本](probe/verify.py)会输出临时目录和结果文件位置。初编执行 mvn -B -o compile，之后执行两轮 mvn -B -o test。测试表只在 H2 测试上下文创建和销毁。
