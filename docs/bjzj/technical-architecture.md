# 模块与技术架构

## 工程与部署关系

当前目录有六份 POM，根目录没有聚合 POM。评价服务、任务服务和 API 契约依赖同一套 `com.sinogale:pom-parent:1.0.0-SNAPSHOT`。数据接口及证书接口有各自的依赖管理，规则工具也独立构建。不能将六个目录直接当成一个 Maven reactor。

```mermaid
flowchart TB
    Client["门户及移动端"] --> CertAPI["data-certificate-api"]
    CertAPI --> MBPM["外部 mbpm-service"]
    CertAPI --> DB["业务数据库及来源数据"]
    External["外部申请数据方"] --> Intf["data-intf-api"]
    Intf --> Receive["申请接收与推送记录"]
    Job["ccic-evaluate-job"] --> DB
    Job --> API["ccic-evaluate-service-api 的 Feign 契约"]
    API --> Core["ccic-evaluate-service"]
    Core --> DB
    Core --> Redis["Redis / Redisson"]
    Core --> Event["Guava AsyncEventBus"]
    Event --> MBPM
    Job --> MBPM
    Tool["ccic-demo 规则工具"] --> DB
    Tool --> RuleFiles["规则类及配置"]
```

数据库节点表达代码中的读写协作。实际数据源地址、跨服务是否共库以及各环境的库名边界，需按部署配置核对。接收记录到业务来源表的转存缺口见[问题记录](findings.md)。

## 技术栈与实际作用

| 技术 | 已观察的作用 | 依据 |
| --- | --- | --- |
| Java 8、Spring Boot | 六份 POM 采用 Java 8，五个工程可见启动类 | [构建依赖](inventory/pom-dependencies.csv)、[启动及自动入口](inventory/automatic-entries.csv) |
| SZ commons、JPA starter、codegen | 核心评价代码继承 BaseJpaAggregate、BaseRepository、BaseJpaService，使用 DTO、Mapper、Updater 及生成注解 | [对象清单](inventory/java-assets.csv)、[字段候选](inventory/field-candidates.csv) |
| JPA、QueryDSL、JdbcTemplate | 聚合实体持久化、定向查询、来源表采集及流程表更新并存 | [数据访问候选](inventory/data-access-candidates.csv) |
| MyBatis / MyBatis-Plus | 证书门户和数据接入通过 Mapper 操作资料、接收记录及证书数据 | [数据访问候选](inventory/data-access-candidates.csv) |
| OpenFeign | 任务调用评价服务，证书门户调用 MBPM 流程服务 | [客户端契约](interface-index.md) |
| ElasticJob、ZooKeeper / Curator | 六个生产源码 SimpleJob 负责扫描和执行业务任务，具体调度依环境 YAML 配置 | [自动入口](non-menu-function-index.md) |
| Redisson | 企业注册、评价、通知使用分布式锁，评价失败原因等使用 Redis 数据结构 | [核心流程](core-flows.md) |
| Spring 本地事件 | 申请注册触发采集，自动及人工评价完成触发证书或通知后续 | [事件入口](non-menu-function-index.md) |
| Guava AsyncEventBus | 等级自动评价完成后异步 HTTP 通知外部认证流程 | [EventBusConfig](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/infrastructure/config/EventBusConfig.java:24) |
| GroovyClassLoader、Aviator | 从数据库规则模板及表达式加载评价逻辑，等级计算使用指标树，人工评价后按表达式形成等级明细 | [规则与计算](core-flows.md) |
| JWT、Redis、MVC 拦截器 | 证书门户检查 token、登录缓存及设备登录一致性，并记录线程内用户身份 | [MyInterceptor](C:/Users/63059/Downloads/bjzj/bjzj/data-certificate-api/src/main/java/com/sinogale/data/certificate/config/MyInterceptor.java:52) |
| Nacos | 评价及证书工程有注册与配置相关依赖和配置键，实际运行配置需由环境补证 | [配置键索引](inventory/config-keys.csv) |
| FreeMarker、R2DBC | 规则工具通过模板生成代码，通过响应式 Repository 读写规则配置 | [GenerateRule](C:/Users/63059/Downloads/bjzj/bjzj/ccic-demo/ccic-demo/src/main/java/com/ccic/demo/component/GenerateRule.java:39) |

## 代码建模方式

评价核心按 `entapply`、`appraiseresult`、`capture`、`standard`、`index` 和 `certificate` 组织领域目录。领域对象同时承担 JPA 实体职责，通过 ID 关联，领域服务组织行为，实体方法登记业务事件。可以看到与前面发票工程相近的 SZ 框架和 DDD 实现风格。

当前也有领域服务直接访问多个 Repository、写来源表和流程表，以及通用 Updater、实体 setter 的使用。目录和 BaseJpaAggregate 基类本身不能证明每个聚合边界和不变量均被保护。业务状态、任务状态、人工与自动评价结果应分别理解。[对象和状态](domain-model.md)
