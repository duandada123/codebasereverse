# 按需生成应用服务与 HTTP 方法

使用 [objects.py](../scripts/objects.py) 和[样例计划](../assets/objects/lookup.json)。已存在的对象、手写服务、非 Long 主键、自定义基类或不兼容契约要按差异接入。工具只创建缺失文件，交接阶段只处理新生成的原始 Mapper。禁止在有待保护的源码时直接编译。

## 编写计划

将 lookup.json 复制到工作目录并用已确认的需求、领域和物理设计替换示例值。计划含 Java 成员与表达式，执行构建前检查代码来源和实际行为。

| 参数 | 规则 |
| --- | --- |
| companyPackage、packageSuffix | 公司前缀默认 com.zdph。业务包后缀与目标服务一致 |
| frameworkPackage | 新模板的框架前缀默认 com.bjzdph，命令行 --framework 优先。内置 Maven 工程与模板默认一致，业务包独立指定 |
| entity、objectPackage、camelEntity | 类名、所属逻辑聚合的业务包名、变量名。同一聚合内各实体共用 objectPackage，缩写显式确定 |
| tableName、members | 表名与 Java 字段、业务方法。成员中的 $frameworkPackage$ 会按实际框架替换。基类已含 id、version、createdAt、updatedAt |
| methods | 应用服务需要的非空方法数组。接口 I{Entity}Service 和实现 {Entity}ServiceImpl 同包 |
| http、route | http 是 methods 子集。省略或留空则不生成 Controller。有入口时明确 route，核实请求响应契约 |

| 操作 | 适用条件 | 自动选择 |
| --- | --- | --- |
| findById | Long 主键，缺失时抛 BusinessException | Vo |
| findByPage | 提供 predicate 和 sort 两个 Java 表达式。可使用 root、query、Sort。页码从 1 开始。显式处理过滤、数据权限和稳定排序 | Query、Vo |
| create | 适用 DTO 到实体的普通创建。核实不可赋值字段和初始状态 | Dto、首次 Mapper、dtoToEntity |
| update | 明确允许非空字段更新。受保护字段使用 IgnoreUpdater，清空语义单独实现 | Updater |
| valid、invalid | 分别指定 validAction、invalidAction 为实体无参方法名。由实体检查状态并执行业务行为 | 不推断状态字段或枚举 |

保存返回空时模板抛异常，防止误报成功。错误码、校验、权限、幂等与事务边界按真实需求核对。复杂业务按需求实现。没有选择的方法不写入接口、实现或 HTTP 路由。

## 分阶段执行

以下 PowerShell 示例从内置工程根目录执行，按实际需求替换计划。先预览，追加 --apply 才写入。

~~~powershell
$skill = Join-Path $env:USERPROFILE '.codex/skills/team-java-codegen'
$tool = Join-Path $skill 'scripts/objects.py'
$plan = Join-Path $skill 'assets/objects/lookup.json'
$project = (Get-Location).Path
$options = @($project, '--plan', $plan)
python -B -X utf8 $tool model @options
~~~

1. model 生成实体和仓储。在隔离的目标副本应用，核对字段并通过[编译前检查](ownership.md)后从目标工程根目录执行 mvn -B compile。编译失败也要检查 Mapper 是否已落盘。
2. 仅 create 需要 handoff。若刚生成原始接口，运行 python -B -X utf8 $tool handoff @options，核对预览再追加 --apply。该命令先去掉实体的 GenMapper 和导入，再向 Mapper 补 dtoToEntity。接口已改动时工具拒绝写入，先依照[维护规则](ownership.md)保护接口并手动停用触发器，再编译。不要重新执行 model 覆盖交接后的实体。
3. 使用 python -B -X utf8 $tool service @options 预览，确认后追加 --apply。复编验证 Q 类型、生成类、MapperImpl、映射字段、业务规则及路由。对已有类新增方法时，用独立目录预览再按方法合入。
4. 新增 entityToVo 等转换时按实际类型检查 Instant 到 Long 的毫秒转换，需要时配置 @Mapper(uses = DateMapper.class)。保留所有人工方法。

## IDEA 与脚本的一致性

[IDEA 模板组](../assets/objects/idea/bjzdph.xml)由相同的 [类](../assets/objects/classes.json)、[方法](../assets/objects/methods.json)和[映射签名](../assets/objects/mapper.json)生成。调整源定义后在空目录重新导出。使用 python -B -X utf8 $tool idea <输出目录> --apply，可用 --framework 选择对应框架包。

类模板只创建骨架。ph-gen-* 按上表选注解。ph-service-*、ph-impl-*、ph-controller-* 分别插入单个方法。ph-mapper-* 只补方法。domain 变量为实体完整包名，分页表达式中需要的 Sort 应完整限定或补导入。其余字段、枚举、Swagger 和字典片段供手工按需使用，核实依赖再展开。模板交付不修改 IDE 设置。
