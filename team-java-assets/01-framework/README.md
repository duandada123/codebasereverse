# 01 · Java 开发框架接入

**已确认的团队基线**　公司包前缀由生成参数指定，当前默认 `com.zdph`。先按 Java 8、Spring Boot 2.1 提炼研发标准，后续独立评审技术升级。本地框架以提交 5b333d5 为基础迁移到 com.bjzdph:pom-parent:2.0.0-SNAPSHOT。根工程 13 个 Maven 项目编译通过，30 项测试全部来自 DataWorks。

**维护规则**　DTO、VO、Query 和 Updater 由注解持续生成，相同输入下允许用一致的内容覆盖。Mapper 接口仅生成一次，生成后立即停用实体上的 `@GenMapper`，再编写映射方法。接口保留 MapStruct 的 `@Mapper`，实现类继续由编译器生成。[复编与转换实测](generation.md)

在 [框架根目录](sources/pom-parent/) 执行 mvn -B install，将新坐标安装到本机供脚手架使用。详见[迁移检查](inventory/migration.json)。

## 材料与版本

| 来源 | 本次接收与核对结果 |
| --- | --- |
| [GitHub 固定提交](https://github.com/duandada123/pom-parent/tree/5b333d5d24a162671773fd6c57317e06ed8f49ad) | 从 master 获取，保留[独立源码](sources/pom-parent/)。184 个 Git 文件，14 个 POM，149 个主 Java 文件、6 个测试目录 Java 文件 |
| [框架说明](sources/2020-9-29框架说明.doc) | 读取网页归档正文及 4 张内嵌图片。第 3–6 节涉及模板、对象转换、领域职责与 APT，第 7–10 节涉及分层、建模顺序、遗留问题和计划 |
| [IDEA 配置](sources/settings/) | 5 个文件，包含 20 条 Live Template、GoogleStyle、空的 Default 配置、插件清单和导出标识。说明中另提到 Maven settings.xml，当前目录属于 IDE 导出 |
| [资产来源与指纹](inventory/sources.json) | 上游提交、Git 树和迁移后 6 个本地文件的相对路径、大小与 SHA-256 |

## 研发使用入口

- [框架能力与 API](framework.md) 覆盖版本、继承关系、数据访问、校验、响应、Starter 选择及限制。
- [代码生成与验证](generation.md) 记录五个处理器的输入输出、模板兼容性试验、重复写入结果及已确认的维护规则。
- [模块清单](inventory/modules.csv) 和 [Java 文件索引](inventory/java-files.csv) 可从模块、包名、类型和仓库相对路径定位源码。
- [模板清单](inventory/templates.csv) 包含变量、IDE 上下文、框架导入及模板正文指纹。后续整理 03、04 时可复用本批材料。
- [构建与处理器证据](inventory/verification.json) 和 [模板编译证据](inventory/template-probe.json) 记录实测范围与输出。

## 上游说明如何落到当前源码

| 说明中的意图 | 当前证据 | 建议写入的团队规则 |
| --- | --- | --- |
| 用模板和统一风格降低开发差异 | [GoogleStyle](sources/settings/codestyles/GoogleStyle.xml) 有 Java 2 空格缩进、4 空格续行、全局 100 列。Default 未提供具体规则。根 POM 的 Checkstyle 位于插件管理，Google 配置行已注释 | 优先确认团队实际启用的风格及自动检查命令 |
| 通过实体行为封装业务变化 | 框架提供 JPA 基类和创建、更新辅助方法。模板还包含通用 Updater | 状态和归属等受保护字段通过业务行为修改，逐项审查更新白名单 |
| MapStruct 处理对象转换，QueryDSL 支持组合查询 | 框架和模板均有对应入口。模板与处理器会生成同名 Mapper，所含方法不同 | 同一类型设一个生成来源。另核对业务构建中的 MapStruct 实现生成与 QueryDSL Q 类生成 |
| 按需装配公共组件 | 8 份 spring.factories 和多种配置开关，两套安全模块含同名类型 | 在具体脚手架中明确启用模块和配置前缀，逐项验证 |
| 分层、服务拆分、性能调优 | 文档将多项内容列为当时的选择或后续计划 | 由实际团队样例决定包结构和部署边界，历史计划保留为背景 |

## 评审决定与下一份材料

1. **公司包路径**。模板和参考框架统一为 com.bjzdph。新工程采用可配置的公司前缀，现有依赖的导入及 Maven 坐标按真实构件解析。
2. **设计与演进**。保留充血领域模型、实体直接映射 JPA、业务行为封装、QueryDSL、MapStruct、注解派生代码和 Starter。框架优化采用独立副本，经评审后再形成新版本。
3. **首个业务样例**。建议选一个带创建、更新、分页和状态变化的工程，核对实际模块依赖、生成命令、注解组合、Mapper 方法及安全组件。提供工程路径即可。

当前参考框架和新业务包的组合已通过隔离试验。新基础包交付后，应按其真实构件重新核对 API、注解处理器和模板导入。
