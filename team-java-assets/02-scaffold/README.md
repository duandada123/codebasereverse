# 02 · Java 业务服务脚手架

[工程目录与职责说明](package-guide.md)按目录说明代码放在哪里，并以开票申请和审核通过对照领域服务与应用服务的分工。

团队已确认[工程与业务对象生成标准](standard.md)。工程级模板提取发票中心和订单核心的共同结构。两份计划共用同一套模板。选择打包方式时，先看部署环境是否要求将应用交给外部 Servlet 容器加载。

| 计划 | 使用情形 | 生成结果 |
| --- | --- | --- |
| [jar.json](jar.json) | 默认，作为独立 Java 进程运行 | 可执行 JAR，内嵌 Tomcat |
| [war.json](war.json) | 部署约定需要 WAR，或需保留外部容器入口 | 可执行 WAR，额外生成 ServletInitializer，Tomcat 依赖使用 provided |

原项目声明、路径、启动入口和两条业务实现链见[双工程对照](comparison.md)。[验证记录](inventory/verification.json)包含新工程的实际构建命令、包内结构、测试和启动结果。

## 使用独立 Skill 发布包

[工程级首版验证](inventory/release-check.json)覆盖解压后生成两种工程、参数检查、重跑、冲突保护和离线打包。[当前发布记录](../03-live-templates/inventory/release-check.json)包含业务对象验证。安装后可直接运行下方命令预览，确认后在末尾追加 --apply。需要 WAR 时追加 --packaging war。指定 --company 可改公司包。下方的 order 仅为参数示例。

```powershell
$entry = Join-Path (Get-Location).Path '../../skills/team-java-codegen/scripts/scaffold.py'
python -X utf8 $entry (Join-Path $env:TEMP 'team-order-service') --artifact order-service --package order --application OrderApplication
```

## 生成与运行

在本目录执行以下 PowerShell 示例。默认包为 com.zdph.sample。先预览，再对选定的空目录执行生成。使用 WAR 时把计划换成 war.json，目标换成新目录，运行文件的后缀改为 war。

```powershell
$renderer = Join-Path (Get-Location).Path '../../skills/team-java-codegen/scripts/render.py'
$destination = Join-Path $env:TEMP 'team-sample-service'
python -X utf8 $renderer jar.json $destination
python -X utf8 $renderer jar.json $destination --apply
Push-Location $destination
try {
    mvn -B -nsu -Plocal package
    if ($LASTEXITCODE -eq 0) {
        java -jar target/sample-service.jar --server.address=127.0.0.1 --server.port=0
    }
} finally {
    Pop-Location
}
```

local 构建将 H2 放入运行依赖，适合空白工程启动验证。常规 `mvn -B package` 只在测试中使用 H2，实际运行需要配置目标数据源和相应驱动。默认关闭自动建表。示例提供 Spring 上下文、实体管理器和 JPAQueryFactory 测试。应用的 HTTP 接口随业务功能添加。

## 项目参数

在这两个计划旁复制所选 JSON 并设置 values，保留相对模板路径。生成时已有不同内容的文件会触发冲突，存量项目按差异接入。

| 参数 | 当前示例 | 作用 |
| --- | --- | --- |
| companyPackage | 默认 com.zdph | Java 公司前缀，同时用作新项目 groupId。可显式覆盖 |
| packageSuffix | sample | 拼接业务根包和目录，同时确定 domain 实体与仓储扫描范围 |
| artifactId | sample-service | Maven 构件、应用名和产物文件名 |
| application | SampleApplication | Java 启动类、打包入口、测试和 WAR 初始化器引用 |
| frameworkGroup / frameworkPackage | com.bjzdph | 独立指定企业框架构件组和 Java 导入前缀 |
| parentVersion / moduleVersion | 2.0.0-SNAPSHOT / 1.0.0-SNAPSHOT | 按实际发布的父工程和模块版本设置 |
| packaging / tomcatScope | jar / compile 或 war / provided | 使用对应计划成套切换，WAR 计划还会生成容器入口类 |

当前模板以 [01 框架基线](../01-framework/README.md)为参考，使用本机 Maven 库已有的 pom-parent、sz-boot-starters、sz-commons、sz-jpa-spring-boot-starter 和 sz-codegen。团队其他环境须能解析这些真实构件及其依赖。待新公司基础包交付后再核实构件名、版本、导入、处理器注册和配置键。业务包前缀可以先独立指定。

## 业务代码如何进入骨架

- **共用入口**。根包放启动类、包级 QueryEntities；infrastructure.config 放 JpaConfig。Spring 整合 JPA 和 QueryDSL。公共构建覆盖 Java 8、Lombok、MapStruct、自研注解处理器。编译器的注解处理器路径显式包含 commons、JPA 及 javax.persistence-api。
- **业务包**。在 `domain` 下按逻辑聚合建包，一个逻辑聚合对应一个业务包。聚合根、聚合内实体、值对象和专属枚举同包，按需添加 application、domainservice、repository、mapper、dto、vo、query、updater、event 等子包。
- **多渠道业务**。参考订单核心，在确有策略选择和处理顺序要求时增加 provider、context、filter 和装配配置。API 契约、Feign、服务发现、MQ、缓存及调度按实际依赖引入。原系统的配置值和业务模块各自维护。
- **代码生成**。初次生成 Mapper 接口后，先停用实体上的 GenMapper，再补充转换方法并保留 MapStruct 的 Mapper。已有接口从保护手写内容开始。DTO、VO、Query、Updater 随模型持续生成。首轮写到源码目录的文件可能需要第二次编译才能被消费。
- **分层约定**。新服务 HTTP 入口放 `controller`，MQ 消费者和发送适配器放 `infrastructure.mq`，MQ 的 Java 配置类放 `infrastructure.config`。应用服务接口和实现类同放 `domain.<业务包>.application`。已有工程延续原有布局。工程级与业务对象级分别生成。

## 验证边界

使用 JDK 8 和 Maven 3.5.3 验证。测试和启动日志中本机 Tomcat Native 1.2.12 低于所需 1.2.14，内嵌 Tomcat 仍启动成功。WAR 验证覆盖独立进程启动和容器初始化器打包，外部服务器部署需另验。真实业务数据库、注册中心和外部接口不在本轮验证范围内。
