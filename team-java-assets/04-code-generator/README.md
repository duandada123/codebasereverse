# 04 · 代码生成器与手写代码保护

[实测记录](inventory/verification.json) · [工具版本和处理器清单](inventory/processors.json) · [脚手架编译配置](../02-scaffold/templates/pom.xml.tpl) · [上游模板](../03-live-templates/README.md)

以 com.bjzdph 的本地框架和 com.zdph.trial 的合成业务对象验证。使用 JDK 8u421、Maven 3.5.3、Spring Boot 2.1.14、Lombok 1.18.12、MapStruct 1.3.1.Final 和 QueryDSL 4.2.2。实际构件 sz-codegen 1.0.0-SNAPSHOT 的 META-INF/services/javax.annotation.processing.Processor 注册了 5 个处理器，均核实对应 class 存在。源码及构件指纹用于区分同名快照。

## 哪些文件会被改写

下表中“源码”指 src/main/java，“构建目录”指 target/generated-sources/annotations。X 表示实体名。团队模板按需求选择处理器。

| 触发器 | 源码 | 构建目录或字节码 | 写入边界 |
| --- | --- | --- | --- |
| [GenDto](../01-framework/sources/pom-parent/sz-codegen/src/main/java/com/bjzdph/codegen/dto/GenDtoProcessor.java) | XDto | BaseXDto | 本类字段排除 IgnoreDto、static、Date、LocalDateTime |
| [GenVo](../01-framework/sources/pom-parent/sz-codegen/src/main/java/com/bjzdph/codegen/vo/GenVoProcessor.java) | XVo | BaseXVo | 排除 IgnoreVo。默认走 JPA 基类，构造器依赖实体 getter |
| [GenQuery](../01-framework/sources/pom-parent/sz-codegen/src/main/java/com/bjzdph/codegen/query/GenQueryProcessor.java) | XQuery | 无 | 只选 QueryItem。查询条件和数据权限由业务实现 |
| [GenUpdater](../01-framework/sources/pom-parent/sz-codegen/src/main/java/com/bjzdph/codegen/updater/GenUpdaterProcessor.java) | XUpdater | BaseXUpdater | 排除 IgnoreUpdater。参与更新的基本类型会报错，null 跳过更新 |
| [GenMapper](../01-framework/sources/pom-parent/sz-codegen/src/main/java/com/bjzdph/codegen/mapper/GenMapperProcessor.java) | XMapper | 无 | 仅首次创建接口，随即停用触发注解，再加入手写方法 |
| MapStruct 的 Mapper | 不写接口 | XMapperImpl | 维护接口与转换配置，保留 Mapper 注解 |
| QueryDSL JPA 处理器 | 无 | QX 和 QBaseJpaAggregate | 维护实体、继承映射和包级 QueryEntities |
| Lombok 的 Data | 无 | class 内的方法 | 本次用 javap 核实 getter、setter，避免手写重复访问器 |

[BaseGenProcessor](../01-framework/sources/pom-parent/sz-codegen/src/main/java/com/bjzdph/codegen/BaseGenProcessor.java) 通过 JavaPoet 直接写入 sourcePath。overrideSource 默认 false，写文件前没有据此判断文件是否存在。实测在隔离工程给五份源码追加标记，保留五个注解重新编译后，全部标记消失。直接执行 Maven 不会自动运行本技能的检查。

## 推荐执行顺序

1. 用已安装 Skill 的 scripts/check_codegen.py 对目标模块做只读检查。已有持续派生类先比对差异。传统工程的自定义路径、包常量或混合手写文件要人工核对。
2. 初次生成前核实没有同名接口。首次编译结束后检查实际落盘文件，即使构建失败也必须检查。此时再运行检查器会发现 Mapper 冲突。
3. 对刚生成的纯接口运行 objects.py handoff。已有业务方法时只停用实体上的 GenMapper，保留 Mapper 接口原文。确认只剩四类持续生成文件后再编译。
4. 对照需求校验字段、权限、状态行为和转换方法。数据模型改变后重新检查字段残留与调用方。此次样例中 label 可查询和更新，enabled 不进 DTO 和 Updater，只由实体行为修改。

## 如何复现

在本目录执行。依赖已通过框架根目录的 mvn -B install 安装并缓存。验证脚本只接收 Skill 路径，在新建临时目录生成工程，使用离线 Maven。不会接收或修改业务项目。

~~~powershell
$skill = Join-Path (Get-Location).Path '../../skills/team-java-codegen'
python -B -X utf8 ./test_preflight.py $skill
python -B -X utf8 ./verify.py $skill
~~~

[只读检查测试](test_preflight.py)覆盖 10 种输入。[构建脚本](verify.py)使用[固定计划](fixture.json)和[接口测试](OperationsTest.java)，完成 20 项检查。两次独立 target 的 11 份源码内容一致，包含 7 份持续派生类、Mapper 接口、MapStruct 实现和 2 份 Q 类型。增加和移除 rankNo 后查询类同步变化，手写 Mapper 未变。最后一次编译特意加入 int 类型，只有捕获到 Updater 的指定诊断才算通过。

以上结论限于当前工具链和样例。字段收集使用无序集合，尚不能保证任意模型的字节顺序。此轮没有修改底层处理器，IDE 自动构建、自定义 sourcePath、非 JPA 模型及真实业务数据库未做运行验证。
