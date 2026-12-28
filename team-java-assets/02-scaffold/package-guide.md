# 工程目录与职责说明

本文用于结对评审。已确认的包位置以[工程标准](standard.md)为准。下文把发票中心的实际调用与新代码的放置建议分开说明。是否需要某个类，取决于用例。目录树汇总了可选位置，空工程无需全部创建。

## 先看同名的三个 makeOutInvoice 方法

发票中心的一次正式申请可以涉及多笔订单登记。沿本机反编译源码，从批次跟到单笔登记，可以看出三个同名方法各自在处理什么。

| 调用顺序 | 处理对象 | 源码中的实际工作 |
| --- | --- | --- |
| 1. `invoicerecord.domainservice.InvoiceRecordDomainService.makeOutInvoice(request)` | 一次开票请求 | 建立批次，遍历登记流水，运行包含分票和名称检查的处理链，逐笔调用 `IOrderApplyRecordService`。历史代码还会为非专票发送批次消息。返回值是批次号。 |
| 2. `applyrecord.application.OrderApplyRecordServiceImpl.makeOutInvoice(dto)` | 其中一笔订单登记 | 按流水取登记记录，检查存在性及可开金额，使用 `doUpdate` 调用实体行为并执行保存。 |
| 3. `applyrecord.OrderApplyRecord.makeOutInvoice(dto)` | 登记自身 | 检查当前状态为 `NOT_MAKE_OUT`，改为 `MAKING`，设置正式开票标志并登记 `OrderMakeOutInvoiceEvent`。 |
| 4. `applyrecord.event.MakeOutInvoiceEventProcessor.handleMakeOutInvoiceEvent(event)` | 已发生的开票申请 | 接收本地事件，调用 `saveInvoiceInfo` 处理票据、票项及订单关联。 |

这里的 `application` 是**聚合包内的应用服务**。发票工程用它提供对具体对象的查询与操作，因而能看到 `domainservice` 调用 `application`。其他 DDD 工程也常把整个用例的协调放在应用层，领域服务仅提供领域规则。阅读不同项目时要先核对职责和调用关系。

### 如何判断一个方法放在哪里

| 待实现的工作 | 建议归属 | 判断依据 |
| --- | --- | --- |
| 按条件查登记、加载后调用实体、保存并返回结果 | `application` | 调用方需要一项明确的聚合操作。可以涉及主表和明细，也可以只有查询。 |
| 依据订单、销方和分票规则决定如何办理整批开票 | `domainservice` | 涉及多个对象的业务判断或协作，单个实体无法独立作出决定。即使只有一个聚合，也可能有这样的规则。 |
| 判断这一笔登记当前能否开票、审核是否允许通过 | 聚合根或相应实体的方法 | 依赖对象自身状态且所有入口都应遵守的规则，随状态变更一起封装。 |
| 根据流水号找登记记录 | `repository` | 定义读取或持久化方式。选择业务分支的职责留给上面的业务代码。 |

### DomainService 查询与写入的边界（评审建议）

| 调用方需要什么 | 建议路径 | 返回值 |
| --- | --- | --- |
| 本服务内部按流水读取登记，判断金额或状态 | `DomainService → Repository`，按需读取并遵守数据范围 | 可直接使用 Entity 或 `Optional<Entity>`。只需存在性、金额等单项信息时，可用定向查询。 |
| 已有服务封装了可见范围、有效性、租户过滤或其他共用口径 | 复用该查询服务，避免直接查库遗漏约束 | 内部可以返回 Entity 或专用查询结果。 |
| 提供详情、列表、分页给界面或外部调用方 | `Controller → Application Service`，按接口契约映射 | VO、分页 VO 或响应对象，控制对外字段。 |
| 创建、修改或推进流程 | 优先调用所属聚合的 Application Service，由其加载、调用实体行为、检查保存结果 | 创建通常返回 ID，修改成功无需附加信息时用 `void`。若后续需要申请流水、批次号或逐项处理结果，可直接返回必要信息。 |

发票中心的 `IOrderApplyRecordService` 同时存在四种签名。详情和分页用 `OrderApplyRecordVo`、`Page<OrderApplyRecordVo>`，按流水查询用 `OrderApplyRecord`，创建返回 `Long`，修改返回 `void`。`InvoiceRecordDomainService.reMakeOutInvoice` 也直接用 `invoiceRecordRepository.findByApplyFlowNo` 取票据。选择读路径时，先判断是否有需要复用的业务约束。

**读到实体后的边界。** 在当前样例的 H2 隔离测试中，普通读写事务内只读取字典值，提交后值不变。对查出的受管实体调用 setter，即使没有调用 `save()`，提交后重新查询也能读到新值。内部查询拿到的 Entity 仅用于读取。需要变更时应走约定的业务操作，写入时重新核对关键前态或版本。返回 `void` 的方法也要让调用方能感知保存失败。

**何时可省去领域服务。** 历史审核通过链为 `InvoiceReviewController.reviewPass → InvoiceReviewServiceImpl.reviewPass → InvoiceRecordServiceImpl.reviewPass → InvoiceRecord.auditPass`。其中第二个类位于旧工程的根级 `service.impl`，第三个位于 `domain.invoicerecord.application`。这条路径没有经过 `InvoiceRecordDomainService`。如果新需求只要加载一张单、执行审核、保存结果，入口可直接调用聚合内应用服务。无需为了目录对称增加转发类。

**事务单独确定。** 历史 `OrderApplyRecordServiceImpl` 有类级 `@Transactional`，仅凭该注解无法认定整批申请和 MQ 发送共同提交。设计时先写明哪些数据必须同时成功。例如要求表头与明细一起回滚时，事务覆盖两者的写入。要求整批回滚时，应验证第二笔失败后第一笔也没有提交。外部消息另核投递时机和恢复机制。

上述路径为静态阅读结果。原工程中的直接发消息、未检查保存结果和不完整的审核前态判断仍需独立评审。参见[发票业务主链](../../docs/invoiceservices/business-flows.md)及[来源差异](../../docs/project-management/05-review/README.md#外部源码的证据范围)。

## 工程目录速查

示例以 `com.zdph.invoice` 为业务根包。包名之间的点对应 Java 源码目录层级。

~~~text
src/main/java/com/zdph/invoice/
├── InvoiceApplication.java
├── package-info.java
├── controller/
├── domain/
│   ├── applyrecord/
│   │   ├── OrderApplyRecord.java
│   │   ├── OrderApplyInvoiceItem.java
│   │   ├── MakeOutStatus.java
│   │   ├── application/
│   │   ├── converter/
│   │   ├── domainservice/
│   │   ├── dto/
│   │   ├── event/
│   │   ├── mapper/
│   │   ├── model/
│   │   ├── query/
│   │   ├── repository/
│   │   ├── updater/
│   │   └── vo/
│   └── invoicerecord/
├── infrastructure/
│   ├── config/
│   ├── constants/
│   ├── exception/
│   ├── facade/
│   └── mq/
├── job/
└── utils/
~~~

### 根包、入口与资源

| 位置 | 定义与用途 | 示例与边界 |
| --- | --- | --- |
| `src/main/java/<业务根包>` | 服务启动、组件扫描起点和包级声明 | `InvoiceApplication` 启动服务，`package-info.java` 声明 QueryDSL 需要识别的类型。 |
| `controller` | HTTP 入口，接收参数、执行接口校验、转换请求和返回值 | `InvoiceReviewController` 接收审核请求。状态转换规则由业务对象执行。 |
| `domain` | 业务模型与业务能力的组织入口 | 按已确认的逻辑聚合分包。该目录也是当前脚手架的 JPA 扫描范围。 |
| `infrastructure` | 隔离框架装配、外部系统和消息中间件等技术细节 | 具体子包见下表。 |
| `job` | 定时或计划任务入口 | 例如扫描待补偿记录后调用业务服务。重试资格由相应业务规则判断。 |
| `utils` | 与业务状态无关且可以独立复用的工具 | 例如通用格式处理。税额计算、销方选择、审核资格应有明确的领域归属。 |
| `src/main/resources` | 随工程提供的配置和资源 | `application.properties`、YAML、日志配置。环境参数也可来自外部配置。 |
| `src/test/java`、`src/test/resources` | 测试代码与专用配置、数据 | 覆盖状态规则、服务事务和入口契约，测试配置与生产配置分开。 |
| `target/generated-sources/annotations` | 编译器按注解派生的构建产物 | 例如 Mapper 实现、QueryDSL Q 类型。手写改动放回输入源，详见[生成规则](../04-code-generator/README.md)。 |

### 每个聚合的业务包

下表以 `domain.applyrecord` 为例。同一聚合内的实体共用 `objectPackage=applyrecord`。各实体可独立映射 JPA，通过 ID 关联和按需加载。聚合边界取自领域设计，不能按表数或 Java 基类名称推断。

| 位置 | 定义与用途 | 例子或放置判断 |
| --- | --- | --- |
| 业务包本身 | 聚合根、内部实体、值对象、专属枚举及其业务行为 | `OrderApplyRecord`、`OrderApplyInvoiceItem`、`MakeOutStatus`。值对象以业务含义和取值表达相等性。 |
| `application` | 聚合对调用方提供的操作。按需查询、加载、调用行为、保存、转换结果 | `IOrderApplyRecordService` 和 `OrderApplyRecordServiceImpl` 同包。可提供开票、取消等业务方法。 |
| `domainservice` | 承载跨对象的领域判断与业务协作 | `OrderApplyRecordDomainService.handleOrderApply` 协调金额计算、销方选择和登记。纯转发无需增加这一层。 |
| `repository` | 指定实体的数据访问接口 | `OrderApplyRecordRepository.findFirstByApplyFlowNo`。查询范围与索引由数据设计核对。 |
| `dto` | 传递创建、办理等操作的输入数据 | `MakeOutInvoiceDto` 携带本次开票所需参数。外部请求可先映射为 DTO，受保护字段须单独审核。 |
| `query` | 描述允许输入的查询条件 | `OrderApplyRecordQuery` 表达筛选项。实际谓词、排序和数据权限另行实现。 |
| `updater` | 普通更新允许修改的字段及赋值逻辑 | `OrderApplyRecordUpdater`。当前生成器跳过空值，显式清空需另定义。状态变更应检查专用行为能否被绕过。 |
| `vo` | 提供给调用方的展示或查询结果 | `OrderApplyRecordVo`。此处 VO 表示视图对象，领域中的值对象直接归属聚合包。 |
| `mapper` | 在请求、DTO、实体、VO 等 Java 对象之间映射字段 | `OrderApplyRecordMapper.dtoToEntity`。不在字段映射中隐式决定审核结果。 |
| `converter` | 在领域属性与数据库列表示之间双向转换 | `MakeOutStatusConverter` 转换枚举和整数码。未知编码与空值行为需显式约定。 |
| `model` | 承载聚合内若干步骤需要的专用数据结构 | 历史 `OrderApplyEsModel` 是索引数据模型。仅一项计算使用的中间结果可就近归属服务。避免把实体、值对象和所有输入输出都归到这里。 |
| `event` | 表达已经发生的领域事实，放置本地订阅处理器 | `OrderMakeOutInvoiceEvent`、`MakeOutInvoiceEventProcessor`。事件归发布方，处理器按响应职责归属相应聚合。 |

### 基础设施

| 位置 | 定义与用途 | 例子或放置判断 |
| --- | --- | --- |
| `infrastructure.config` | Java 配置类、属性绑定和框架组件装配 | `JpaConfig`、MQ 消费者创建及订阅绑定。配置参数值来自资源或外部配置。 |
| `infrastructure.constants` | 跨业务包共用的技术常量、错误码等 | 例如消息标签及 `InvoiceErrorCode`。专属业务状态枚举保留在聚合内。 |
| `infrastructure.exception` | 工程共用的异常类型和错误表达 | 如 `OrderApplyException`。触发异常的业务判断仍靠近对应行为。 |
| `infrastructure.facade` | 为外部服务提供本工程可使用的访问接口，封装调用和结果转换 | 例如查询商户资料。如何选择销方由领域代码决定。 |
| `infrastructure.mq` | MQ 消费入口和发送适配器，处理消息协议与收发 | `HandleInvoiceResultListener` 解读开票结果并委派服务。消费确认、重试遵循消息契约。根包不另设 `listener`。 |

### 原工程里的其他目录

以下是追踪历史实现时会遇到的目录。新建工程按业务需要取用，先核对是否已有同一职责的组件。

| 位置 | 历史职责及使用条件 |
| --- | --- |
| 根级 `service`、`service.impl` | 旧发票中心部分接口的服务门面，衔接 Controller 与域内应用服务、转换响应。新样例无需默认复制一层。 |
| `hsf`、`hsfapi` | 原有 HSF 服务实现及相关控制器，如 `MakeOutInvoiceHsfServiceImpl` 和 `HsfMakeInvoiceController`。当前新工程不新增 HSF 模板。 |
| `domainservice.context`、`domainservice.model` | 一次办理在处理链各节点间传递的上下文，以及该服务专用的计算输入、结果。 |
| `domainservice.filters`、`domainservice.config` | 有序处理节点与链路装配。例如分票、名称校验。仅在确有执行次序和终止条件时使用。 |
| `event.listener` | 旧工程中接收进程内 EventBus 事件的订阅类。与消费外部 MQ 的监听器分开理解。 |
| `infrastructure.cache`、`infrastructure.utils` | 缓存访问、索引操作等技术实现。旧代码另有根级工具包，新工程应避免为相同功能维护两套工具。 |
