# 工程与业务对象生成标准

适用范围为新建 Java 业务服务。已有项目先识别其打包、包结构、接口命名和扩展点，在同一模块保持一致，禁止为套用新模板批量迁移存量代码。

## 工程级

- 默认使用可执行 JAR。部署契约明确要求 WAR 或外部 Servlet 容器加载时选用 WAR。使用配套的 provided Tomcat 和 ServletInitializer。打包方式与业务类型无关。
- 空工程只创建构建描述、启动类、package-info、JpaConfig、基础配置、启动测试及 WAR 所需入口。不要预建业务目录或注入生产环境值。
- 公司包默认用 com.zdph，可覆盖。框架坐标、Java 导入及处理器按实际发布版本核对。当前模板依赖 com.bjzdph 的 SNAPSHOT 构件，先从独立资产库 01-framework/sources/pom-parent 执行 mvn -B install，或确认团队 Maven 仓库已提供对应版本。根包下的 domain 是 JPA 实体和仓储扫描范围。
- 新工程使用同版本的生成计划与模板。先在独立空目录预览。复跑时核查冲突，禁止覆盖不同内容的同名文件。

## 业务对象级

新工程在 `domain` 下按已确认的逻辑聚合划分业务包，一个逻辑聚合对应一个业务包。聚合根、聚合内实体、值对象及专属枚举放在该包内。聚合内需要持久化的实体可以独立映射 JPA，通过 ID 关联、按需加载，无需额外创建聚合包装类。

生成参数 `objectPackage` 表示聚合的业务包名。同一聚合内的实体使用相同的值，模板和注解复用同一路径。例如 `OrderApplyRecord` 与 `OrderApplyInvoiceItem` 属于同一聚合时，两者均用 `applyrecord`，实体位于 `domain.applyrecord`。按用例创建所需文件，包内实体无需各自开放一套接口。

| 代码职责 | 相对业务根包的位置 |
| --- | --- |
| HTTP Controller | controller |
| MQ 消息消费者、发送适配器 | `infrastructure.mq`，不另建根级 `listener` 包 |
| 任务调度 | `job`，按契约接入 |
| 聚合根、实体、值对象、专属枚举及其行为 | `domain.<业务包>` |
| 应用服务接口及实现 | `domain.<业务包>.application`，两者同包，命名为 `I{Entity}Service` 和 `{Entity}ServiceImpl` |
| 领域服务、仓储、转换接口 | 业务包下的 domainservice、repository、mapper |
| DTO、VO、Query、Updater 及关联基类 | 业务包下的 dto、vo、query、updater，交给注解处理器 |
| 领域事件与本地事件处理器 | 各自所属的 `domain.<业务包>.event` |
| MQ、JPA 等基础设施的 Java 配置类 | `infrastructure.config`，包括项目自定义的 Bean 装配、订阅绑定和配置属性类 |

例如 `InvoiceCenterConsumerConfig` 在 `infrastructure.config` 中绑定订阅关系，`HandleInvoiceResultListener` 在 `infrastructure.mq` 中接收消息。Topic、消费组等参数沿用工程的配置来源，本地配置文件放在 `src/main/resources`，部署时也可由外部配置提供。按需接入 MQ，已有 Starter 提供的配置无需重复声明。

新服务禁止给同一职责另设 web 或 application.impl。需要额外分层、Provider、过滤链等时，先核对需求和技术设计中的明确依据。存量工程继续依照原结构。

## 生成顺序与验收

1. 按本次范围区分工程初始化和新增对象。已有工程跳过初始化，不重写启动类或整体替换 POM。
2. 对照已确认的领域行为、物理表、接口契约列出文件与方法。业务模板只生成需要的骨架。缺少启停、分页或写入需求时，禁止凭样例补充对应接口。
3. 应用服务按需选择 findById、findByPage、create、update、valid、invalid。HTTP 仅公开其中契约允许的子集，未指定时不生成 Controller。
4. 实体和仓储由模板创建。DTO、VO、Query、Updater 按需持续派生。只有缺少 Mapper 且需要初建时才启用 GenMapper。确认接口落盘后立即停用触发器，再补业务方法，保留 MapStruct 的 Mapper。即使编译失败也要先检查已落盘文件。
5. 核对包名与声明、入口路径、应用服务同包、扫描范围和唯一生成来源。验证处理器输出、二次编译、Mapper 手写内容和业务测试。真实数据库及外部容器按目标环境另验。
