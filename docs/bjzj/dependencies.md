# 依赖与运行条件

## 构建边界

评价主工程、任务工程和 API 契约的父依赖为 `com.sinogale:pom-parent:1.0.0-SNAPSHOT`。六工程目录中没有该父工程源码。当前默认本地 Maven 仓库内，下列版本也未发现对应 POM 或 JAR。本轮只核对文件存在性，Maven 实际仓库位置和私服可用性尚未验证。

| 坐标 | 作用 |
| --- | --- |
| com.sinogale:pom-parent:1.0.0-SNAPSHOT | 父 POM、依赖和构建约定 |
| com.sinogale:sz-commons:1.0.0-SNAPSHOT | 异常、返回值、枚举、基础工具 |
| com.sinogale:sz-codegen:CCIC-1.0.0-SNAPSHOT | 评价核心代码生成及相关注解 |
| com.sinogale:sz-jpa-spring-boot-starter:CCIC-1.0.0-SNAPSHOT | JPA 实体和服务基类、持久化扩展 |
| com.sinogale:sz-web-spring-boot-starter:1.0.0-SNAPSHOT | Web 基础能力 |
| com.sinogale:sz-redisson-boot-starter:1.0.0-SNAPSHOT | Redisson 框架适配 |

任务工程还声明 1.0.0-SNAPSHOT 的 sz-codegen。前面发票验证工程采用的 2.0.0-SNAPSHOT 及其源码快照，与这里的版本需要做 API 对照后才能确定兼容性。[全部依赖声明](inventory/pom-dependencies.csv)

## 配置与外部服务

工程依赖业务数据库、来源表和规则配置数据。评价与任务工程还依赖 Redis，任务调度依赖 ZooKeeper，多个工程使用 Nacos 配置或服务发现。证书门户依赖 MBPM、外部身份与实名认证接口，数据推送依赖外部数据方。

已有 YAML、properties 及 devops-config 文件足以定位配置项，但它们不能证明当前环境的生效配置。清单只保留配置键与源码引用。[配置键清单](inventory/config-keys.csv)

## 验证状态

本轮执行了源码与配置键清点、源文件指纹核对、文档引用检查和两处规则文件比较。编译、自动化测试、服务启动、数据库或外部接口运行均未执行。

ccic-demo 的 README 明确列出规则生成、规则入库和采集配置同步用法。其测试类包含操作入口，运行这些类前需要先确认连接的数据源、规则版本和输出目录。[工具说明](C:/Users/63059/Downloads/bjzj/bjzj/ccic-demo/ccic-demo/README.md)
