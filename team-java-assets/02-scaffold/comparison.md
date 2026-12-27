# 发票中心与订单核心的脚手架对照

[使用方法](README.md) · [模块与注解统计](inventory/services.json) · [主代码包目录](inventory/packages.csv) · [直接依赖](inventory/dependencies.csv) · [文件与版本对照](inventory/sources.csv)

工程、包名和路径使用迁移后的名称。行号来自原服务快照，服务目录本身未重命名。文件清单保留采集时的源码指纹。

## 打包与启动

| 核对项 | 发票中心 ph-invoice-centersrv | 订单核心 ph-order-coresrv |
| --- | --- | --- |
| Maven 声明 | pom.xml 第 16 行（pom.xml:16） 设置 jar | pom.xml 第 14 行（pom.xml:14） 设置 war |
| 主产物名 | 第 323 行（pom.xml:323） 设置 invoice-centersrv，预期 invoice-centersrv.jar | 第 552 行（pom.xml:552） 设置 order-coresrv，预期 order-coresrv.war |
| Spring Boot 入口 | BootstrapApplication（BootstrapApplication.java:11） | OrderCoreApplication（OrderCoreApplication.java:8） |
| repackage | 第 335 行（pom.xml:335） | 第 574 行（pom.xml:574） 生效。第 560 行是注释 |
| 外部 Servlet 容器 | 该目录未发现独立初始化器 | ServletInitializer 第 6 行（ServletInitializer.java:6） 继承 SpringBootServletInitializer，指向 OrderCoreApplication |
| 配置 | dev、test、pro，默认 dev。声明 Feign 及服务发现 | dev、test、pro、pre，默认 pro |
| 主代码 / 测试 Java | 383 / 1，domain 下 312 份 | 354 / 1，domain 下 300 份 |
| 直接依赖 / 实体 | 49 / 25 | 44 / 11 |

JAR 与 WAR 描述 Java 构建产物的组织方式。两个工程都保留 main 方法和 Spring Boot 重新打包配置。订单工程还提供外部容器加载入口。现场 target 均只有 generated-sources 目录，实际部署命令和生产容器待部署材料佐证。

## 共用结构

两个项目都是单个业务服务 Maven 工程，父项均为 com.sgcc.ywzt:pom-parent:1.0-SNAPSHOT。构建依赖的组织标识和 Java 根包可以不同。发票使用 com.sgcc.ywzt.invoice，订单使用 com.bjzdph.ordercore。脚手架将公司、业务后缀与真实框架坐标分开配置。

- 启动类在业务根包，实体扫描和仓储扫描都指向根包下的 domain。两份 JpaConfig 都通过 EntityManager 创建 JPAQueryFactory。发票还手动注册 JdbcTemplate。发票配置（JpaConfig.java:15） · 订单配置（JpaConfig.java:11）
- 两边的 compiler 插件均指定 Java 8、ph-codegen、MapStruct 和 Lombok。另通过 apt-maven-plugin 调用 JPAAnnotationProcessor。候选模板使用统一的编译器处理器路径，避免两次处理同一类型。发票 POM（pom.xml:347） · 订单 POM（pom.xml:586）
- 两边通过包级 QueryEntities 引入基类。发票目录有 QBaseJpaAggregate，订单目录直接包含 Q 类型、Base DTO 和 12 份 MapperImpl。候选工程保留合法的 package-info.java，由编译器派生 Q 类型和 MapperImpl。
- 发票有 23 组、订单有 11 组 GenDto、GenVo、GenQuery 和 GenUpdater。另有 2 + 5 处 GenMapper 对应现存 Mapper，逐个检查都是只有 INSTANCE 的接口。按已确认规则，给接口补充转换方法前先停用实体上的 GenMapper。[七个对应关系](inventory/mapper-ownership.csv)

## 两条实现路径

**发票登记**。Controller 的 orderRegister 转至 HSF 实现，随后由领域服务处理登记并调用域内应用服务。OrderApplyRecord 封装状态行为，Repository 定向访问，手工维护的 Mapper 包含 dtoToEntity 等转换。此路径可用于提炼单个业务对象的包结构、持久化与事件协作。

HTTP 入口（MakeInvoiceController.java:86） · HSF 实现（MakeOutInvoiceHsfServiceImpl.java:310） · 登记编排（OrderApplyRecordDomainService.java:96） · 应用服务（OrderApplyRecordServiceImpl.java:47） · Mapper（OrderApplyRecordMapper.java:12）

**扫码结算**。OrderCoreServiceImpl.qrCodePayOnline 包含多条处理分支。普通扫码分支直接委派对应 Provider，由 Mapper 建立上下文并执行过滤链。ProviderConfig 组装策略。OrderDomainService 另有同类入口。生成时应沿真实入口选用协作方式，避免给简单功能套全部过滤器和 Provider。

结算入口（OrderCoreServiceImpl.java:139） · 普通扫码分支（OrderCoreServiceImpl.java:167） · Provider（QrCodePayOnlineProvider.java:31） · 策略装配（ProviderConfig.java:244）

## 版本和验证边界

用[发票逆向资料](/D:/ai-work/codebasereverse/docs/invoiceservices/business-flows.md)和[订单逆向资料](/D:/ai-work/codebasereverse/docs/orderservices/business-flows.md)定位业务职责，再按本次指定的 D 盘源码复核。旧清单中发票有 352 个 Java 文件指纹一致，31 个同路径文件内容变化。当前多出 sd.java，旧清单的测试 Account.java 已缺失。订单有 269 个一致、86 个同路径内容变化。哈希差异包含可能的格式变化。旧记录中提到的发票启动类扫描属性和 OrderApplyRecord 注解拼写已在当前文件恢复。

单独复制两份 POM 到隔离空目录执行离线 Maven validate。发票 POM 第 33 行（pom.xml:33） 在 groupId 后有游离字符 x，实际 Maven 解析失败，同时本机离线缺少 reactor-bom:2020.0.7。订单 POM 模型校验通过。原服务未启动或执行编译，实际打包和启动验证使用新生成的候选工程。
