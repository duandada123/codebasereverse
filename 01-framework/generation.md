# 代码生成机制与验证记录

[接入结论](README.md) · [测试与处理器证据](inventory/verification.json) · [模板编译结果](inventory/template-probe.json) · [最小实体](inventory/Part.java.txt)

当前框架和脚手架统一使用 com.bjzdph。[迁移后验证](inventory/migration.json)覆盖框架安装和业务工程。以下早期诊断保留发生时的结果，名称已统一。

## 一、构建基线

使用提交 `5b333d5d24a162671773fd6c57317e06ed8f49ad` 的独立临时副本，在 Windows、JDK 1.8.0_421、Maven 3.5.3 下运行。各轮沿用仓库原始 POM。

| 命令 | 结果 |
| --- | --- |
| `mvn -B -o -pl :sz-codegen -am -DskipTests compile` | 首次离线失败，缺少 org.springframework.data:spring-data-commons:2.1.14.RELEASE |
| `mvn -B -pl :sz-codegen -am -DskipTests compile` | 联网补齐依赖，5 个项目成功 |
| `mvn -B -fae -DskipTests compile` | 13 个项目成功 |
| `mvn -B -fae test` | 13 个项目成功，30 项测试通过 |
| `mvn -B -o -fae test` | 用全新源码副本及已补齐的依赖缓存复测，30 项通过，失败、错误和跳过均为 0 |

两轮运行同一组测试。五个测试类分别覆盖 DataWorks 网关 6 项、日志服务 8 项、业务服务 11 项、场景包装 3 项和自动配置 2 项。Legacy Security 的测试文件正文被注释。业务工程、外部服务、发布和真实数据库事务仍待单独验证。

## 二、五个注解处理器

[生成器源码](sources/pom-parent/sz-codegen/src/main/java/com/bjzdph/codegen/)中每个处理器均标注 AutoService。编译产物的 META-INF/services/javax.annotation.processing.Processor 实测包含五项。源码另有一份位于 resources/services 的[清单](sources/pom-parent/sz-codegen/src/main/resources/services/javax.annotation.processing.Processor)，使用时以实际构建产物中的 SPI 条目为准。

| 入口 | 编译器 Filer 输出 | 默认源码输出 | 字段或签名规则 |
| --- | --- | --- | --- |
| [GenDto](sources/pom-parent/sz-codegen/src/main/java/com/bjzdph/codegen/dto/GenDtoProcessor.java) | BasePartDto | PartDto | 读取本类声明字段，排除 IgnoreDto、static、Date、LocalDateTime |
| [GenVo](sources/pom-parent/sz-codegen/src/main/java/com/bjzdph/codegen/vo/GenVoProcessor.java) | BasePartVo | PartVo | 默认使用 JPA 基类，排除 IgnoreVo。实体构造器会调用字段 getter；TypeConverter 涉及的类型需实编译验证 |
| [GenQuery](sources/pom-parent/sz-codegen/src/main/java/com/bjzdph/codegen/query/GenQueryProcessor.java) | 无 | PartQuery | 只选 QueryItem 标注字段 |
| [GenUpdater](sources/pom-parent/sz-codegen/src/main/java/com/bjzdph/codegen/updater/GenUpdaterProcessor.java) | BasePartUpdater | PartUpdater | 排除 IgnoreUpdater，生成 Long id 与非空值 setter 调用。参与生成的 primitive 会触发编译错误 |
| [GenMapper](sources/pom-parent/sz-codegen/src/main/java/com/bjzdph/codegen/mapper/GenMapperProcessor.java) | 无 | PartMapper | 生成 MapStruct 接口和 INSTANCE。业务映射方法需要另行确定来源 |

[BaseGenProcessor](sources/pom-parent/sz-codegen/src/main/java/com/bjzdph/codegen/BaseGenProcessor.java) 的 genJavaFileToTarget 使用 Filer。genJavaFile 直接向 sourcePath 写文件，默认位置为 src/main/java。该方法接收 override 参数，但写入前没有据此判断目标是否存在。字段筛选使用集合，团队若要求字节级一致，应增加跨进程顺序回归。

## 三、在隔离目录复现

1. 将[输入实体](inventory/Part.java.txt)保存为临时工程的 `src/main/java/probe/Part.java`。类路径使用本次 sz-codegen 的实际 compilePath，包括三个本地模块的 classes 和依赖 JAR。工作目录决定默认输出路径。
2. 运行 `javac -encoding UTF-8 -cp <编译类路径> -d first -s first src/main/java/probe/Part.java`。生成 3 个基类、5 份普通源码。首轮 class 文件只有 Part 和 3 个基类。
3. 将实体、5 份普通源码和 3 个基类一同编译到另一目录，处理器只启用 Lombok。9 个类型均编译通过。此步验证 Java 签名，MapStruct 的业务映射实现仍需验证。
4. 在 5 份普通源码末尾逐一追加注释标记，使用新的 -d 和 -s 输出目录，仅以原实体作为输入，再次运行第一步的处理器组合。结果为 **5 个标记全部丢失**，5 个文件均回到初次生成内容，SHA-256 逐一相同。
5. 原实体的 label 带 QueryItem，status 带 IgnoreUpdater。实测 Query 仅含 label，BasePartUpdater 含 label 和 id，BasePartDto、BasePartVo 都含 label 和 status。再加入未排除的 `int quantity` 字段，编译退出码 1，报告 Updater 要求包装类型。

这些结果来自单独的 javac 验证。实际业务工程是否启用处理器、何时执行第二次编译、如何处理版本库中的生成文件，需结合消费工程核对。

## 四、IDEA 模板对照

[迁移后模板](sources/settings/templates/phzd.xml)共 20 条。[模板索引](inventory/templates.csv)记录了变量、IDE 上下文和导入明细。ph-rep、ph-service、ph-impl、ph-entity、ph-controller 共 5 条模板包含 13 处框架导入。变量表达式涉及 currentPackage() 和 camelCase(entity)。

按模板文本代入实体 Trial、表 trial、包 trial，补上 Java 包声明，在相互独立的临时目录执行 javac。试验未使用 IDE 自动导入。

| ph-entity 变体 | 编译结果 | 原因 |
| --- | --- | --- |
| 原文替换变量 | 失败 | 当时类路径与旧导入不匹配 |
| 仅将旧框架前缀改为 com.bjzdph | 失败 | 找不到 GenMapper，已产生 7 份派生源码 |
| 再补充 `import com.bjzdph.codegen.mapper.GenMapper;` | 通过 | 产生 8 份派生源码。实体和 VO 基类出现 Lombok 继承相等性警告 |

失败的生成操作也可能写出部分文件。先在临时目录生成、构建并核对完整文件清单，成功后再按文件维护权合入目标工程。

## 五、已确认的生成与维护规则

- **持续生成**。DTO、VO、Query、Updater 及关联基类由实体和注解驱动，允许编译时用一致内容覆盖。修改从输入模型、注解或模板进入。持续派生文件中的手写逻辑应先识别和保护。
- **首次生成接口**。实体初建时用 `@GenMapper` 生成 Mapper 接口。确认文件落盘后，立即移除或注释实体的 `@GenMapper`，再在接口补充 dtoToEntity、entityToVo 等实际需要的方法，保留接口的 `@Mapper`。已有接口在编译前先排除再次生成风险，生成中断后重试也要先查文件。ph-mapper 模板可参考其方法签名，避免二次创建同名接口。
- **持续生成实现**。MapperImpl 由 MapStruct 在编译期维护。复编时核对接口原文、生成实现及字段映射结果。
- **保护状态字段**。通用更新只开放明确允许修改的字段。核对 IgnoreUpdater、IgnoreDto 与专用行为入口。需要主动清空字段时要补充契约，当前非空更新逻辑会跳过 null。
- **先确定导入和适用条件**。ph-impl 预设 validStatus、分页、查询条件等约定；ph-hsf 系列还有独立的接口依赖。根据真实功能确认后再纳入团队模板。

## 六、Mapper 交接与重复编译实测

在独立目录将最小实体的业务包改为 `com.zdph.probe`，使用参考框架的 `com.bjzdph` 真实依赖。测试类路径采用根 POM 管理的 MapStruct API 和 processor 1.3.1.Final。该版本选择仅用于此次验证。[输入与输出指纹](inventory/mapper-lifecycle.json)

1. 首次编译实体生成 PartMapper。移除实体上的 GenMapper 注解和导入，保留接口上的 Mapper 并添加 `Part dtoToEntity(PartDto dto)`。
2. 将实体、派生源码、Mapper 接口及转换调用一同编译到两个独立输出目录。两轮的接口摘要均与手写后相同，均生成 PartMapperImpl。调用转换时，label 和 status 两个字段的断言均通过。
3. 初始生成与移除注解后的首次复编相比，BasePartDto 和 BasePartVo 的成员顺序发生变化。后两次相同输入复编时，7 份自研派生源码内容一致。可在后续框架优化中固定字段迭代顺序。
4. 另做两轮相同输入构建，启用 `-Amapstruct.suppressGeneratorTimestamp=true`。7 份自研派生源码、1 份手写维护的 Mapper 接口和 1 份 MapStruct 实现共 9 份源码的 SHA-256 全部一致。该选项用于消除时间戳噪声。此结论限于本次样例和工具链。
