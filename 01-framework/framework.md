# 框架技术基线与能力目录

[回到接入清单](README.md) · [全部模块与直接依赖](inventory/modules.csv) · [源码文件定位](inventory/java-files.csv)

## 版本与构建

团队当前采用可配置公司前缀 `companyPackage`，默认 `com.zdph`。例如业务后缀 `order.domain` 会生成 `com.zdph.order.domain`，源码路径为 `com/zdph/order/domain`。以下坐标及导入记录已实测的参考框架。新基础包交付时按实际发布内容核对框架包、SPI 注册、自动配置和依赖坐标。

| 项目 | 已核对的值 | 证据范围 |
| --- | --- | --- |
| 根工程 | `com.bjzdph:pom-parent:2.0.0-SNAPSHOT`，Java 1.8、UTF-8 | [根 POM](sources/pom-parent/pom.xml)，实际使用 JDK 1.8.0_421 与 Maven 3.5.3 |
| Spring | Boot 依赖父项 2.1.14.RELEASE，Boot Maven 插件管理 2.1.4.RELEASE | 两个版本分别控制依赖与打包插件 |
| 依赖管理 | Cloud Greenwich.SR5、Alibaba 2.1.2.RELEASE、Spring Data Lovelace-SR14 | 根 POM 导入的 BOM |
| 生成组件 | JavaPoet 1.11.1、AutoService 1.0-rc2、Swagger 注解 1.5.13 | [sz-codegen POM](sources/pom-parent/sz-codegen/pom.xml) |
| 编译路径 | Lombok 1.18.12、MapStruct 1.3.0.Final、QueryDSL JPA 4.2.2、Spring Data Commons 2.1.14.RELEASE | 本次 sz-codegen 编译路径。根 POM 管理的 MapStruct 为 1.3.1.Final，消费工程需单独核对 |
| 版本复现 | 子模块均声明 1.0.0-SNAPSHOT | 记录 Git 提交和实际构件来源。根 POM 还管理旧 ph-commons 坐标，实际模块引用按各自 POM 判断 |

根工程聚合 sz-commons、sz-codegen 和 sz-boot-starters。后者聚合 9 个 Starter。代码生成模块依赖 commons 与 JPA Starter，JPA Starter 依赖 commons。[Starter 聚合清单](sources/pom-parent/sz-boot-starters/pom.xml)

[commons](sources/pom-parent/sz-commons/pom.xml) 和 [codegen](sources/pom-parent/sz-codegen/pom.xml) 的父路径已修正为 ../pom.xml，指向当前工作副本的根 POM。

## 公共类型与调用边界

以下类型均以 `com.bjzdph` 为包名前缀。源码入口见 [common](sources/pom-parent/sz-commons/src/main/java/com/bjzdph/common/)。

| 能力 | 真实入口 | 使用注意 |
| --- | --- | --- |
| 响应 | [OpenAPIResponse](sources/pom-parent/sz-commons/src/main/java/com/bjzdph/common/model/OpenAPIResponse.java) 的 success、fail、res、isSuccess、isOrThrow | 明确调用方如何判定失败，按实际签名选择重载 |
| 错误 | [BusinessException](sources/pom-parent/sz-commons/src/main/java/com/bjzdph/common/exception/BusinessException.java) 支持 BaseEnum 或 BaseEnum 加数据 | 业务错误码需符合既定接口。ValidateResult 与 ValidationException 承载字段校验结果 |
| 枚举 | [BaseEnum](sources/pom-parent/sz-commons/src/main/java/com/bjzdph/common/constants/BaseEnum.java) 的 getCode、getName、parseByCode；EnumDictUtils.getEnumDict | parseByCode 找不到值返回 null。GenericEnumMapper 对某些类型有具体回退值，新增业务应核对未知编码策略 |
| 分页 | [PageRequestWrapper](sources/pom-parent/sz-commons/src/main/java/com/bjzdph/common/model/PageRequestWrapper.java) 的 bean、page、pageSize、sorts，PageResult.of | 默认第 1 页，每页 10 条。getPageSize 对空值和范围外值回退到 10，允许 0。模板换算为 page−1，进入分页 API 前需检查正数 |
| 时间与对象转换 | DateMapper、LocalDateMapper、GenericEnumMapper、FieldDesc、TypeConverter | FieldDesc 用于生成字段说明。自定义类型转换后应编译检查字段与访问器签名 |
| 领域事件 | [DomainEvent](sources/pom-parent/sz-commons/src/main/java/com/bjzdph/common/model/DomainEvent.java) 与 AbstractDomainEvent | 这里只定义标记和基类。事件发布、事务时机、可靠投递与幂等由业务工程提供证据 |

## JPA 对象与写入

[BaseJpaAggregate](sources/pom-parent/sz-boot-starters/sz-jpa-spring-boot-starter/src/main/java/com/bjzdph/jpa/support/BaseJpaAggregate.java) 是映射超类，继承 Spring Data 的 AbstractAggregateRoot。领域模型决定实际聚合边界。选用基类时要对照以下四个继承字段。

| 列 | Java 类型 | 机制 |
| --- | --- | --- |
| id | Long | IDENTITY 主键 |
| created_at | Instant | PrePersist 设置，禁止更新，转换为毫秒 Long |
| updated_at | Instant | PrePersist 和 PreUpdate 设置，转换为毫秒 Long |
| version | Integer | JPA 乐观版本 |

[BaseRepository](sources/pom-parent/sz-boot-starters/sz-jpa-spring-boot-starter/src/main/java/com/bjzdph/jpa/support/BaseRepository.java) 同时扩展 JpaRepository、JpaSpecificationExecutor 和 QuerydslPredicateExecutor。模板以 Long 为 ID。复杂查询需在目标工程确认 Q 类型的生成方式及实际入口。

[BaseJpaService](sources/pom-parent/sz-boot-starters/sz-jpa-spring-boot-starter/src/main/java/com/bjzdph/jpa/support/BaseJpaService.java) 提供两种保存辅助流程。

- 创建经 doCreate、create、可选 init、execute，校验 CreateGroup 与 Default。创建成功回调拼写为 sucCallback。
- 更新经 doUpdate、loadById 或 load、update、execute，校验 UpdateGroup 与 Default。更新成功回调为 successCallback。未加载到对象时，update 有非空前置检查。
- execute 中的分组校验在 Try 之前执行。repository.save 抛出的异常经过 onFailure 和 getOrNull 后可能成为空 Optional，具体结果还受回调和事务提交影响。ph-impl 创建失败分支返回 0，更新路径忽略 Optional。建议将失败传播和事务回滚列为业务样例必测项。

## Starter 选择

下面按源码声明列出配置线索。模块名、完整入口类名与依赖见[清单](inventory/modules.csv)。运行行为需按消费工程的实际配置验证。

| 模块简称 | 入口与主要条件 | 用途与接入判断 |
| --- | --- | --- |
| JPA | 通过实体基类和 Repository 接口引用 | 持久化、分组校验、QueryDSL 谓词 |
| Web | CustomWebAutoConfiguration，引入 SwaggerPlusConfiguration 和 CustomMvcConfiguration | 文档开关 sz.web.enable，跨域开关 sz.web.cors.enable，后者缺省匹配 |
| Security | SecurityAutoConfiguration，dc.security.enable=true | Web 安全、登录与 JWT，声明 Redis 依赖 |
| Legacy Security | SecurityAutoConfiguration，sz.security.enable=true | 两套安全模块存在相同全限定类名，按目标工程选用其一 |
| MQ Mix | MqAutoConfiguration，mq.rocketmq.enable 缺省匹配 | V2 和 V3 分别依赖 v2enabled、v3enabled，需核对实际生产者和消费契约 |
| Redisson | RedissonAutoConfiguration，redisson.enabled 缺省匹配 | 负责客户端装配。业务锁的范围、超时与失败处理由场景决定 |
| DataWorks | DwSdkAutoConfiguration，存在 AsyncClient 且 dwsdk.enabled 匹配，缺省启用 | 客户端、网关、脚本、日志和场景封装；本次测试覆盖此模块 |
| Admin | MoniterAutoConfig | 引入 Admin 客户端，源码包含启动记录 |
| Nacos | PhNacosAutoConfiguration | 引入 Nacos 配置 Starter，源码包含启动记录 |
| WebFlux Security | 有独立 POM，未在 Starter 聚合清单登记 | 本次根构建没有覆盖，另行选型和验证 |

配置核对可从 [Starter 源目录](sources/pom-parent/sz-boot-starters/) 按模块进入 META-INF/spring.factories 及对应 AutoConfiguration。部署参数应由目标工程提供。
