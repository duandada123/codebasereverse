# 电动汽车发票系统源码梳理

分析日期：2026-10-27。源码范围：`E:\work\gxzd\invoiceservices`。

这是一套围绕“交易订单登记 → 可开票金额及开票主体确定 → 发票申请 → 第三方开票 → 结果回收 → 邮件/文件交付”组织的后台服务。已观察到充电订单（电费、服务费）和超时占位费两类业务入口。当前目录包含 9 个业务服务工程和 1 个独立的基础框架工程，不能直接作为一个 Maven 聚合工程构建。

本轮交付系统结构、主要业务链、状态和数据关系、静态资产索引及恢复问题。按 gx-framework-development 的重建流程，将反编译代码作为行为证据，先追踪入口、领域行为、事件和外部契约；尚未逐个端点恢复完整请求字段、全部权限或每一条异常分支，也未做运行验证。

## 阅读入口

| 文档 | 解决的问题 |
| --- | --- |
| [业务主链与状态](<E:/ai-work/codebase-reverse/docs/invoiceservices/business-flows.md>) | 如何登记订单、预览、开票、审核、冲红重开、回收结果 |
| [数据模型与技术依赖](<E:/ai-work/codebase-reverse/docs/invoiceservices/data-and-components.md>) | 流水号含义、核心表、表间关系、框架和中间件职责 |
| [源码缺损与待核对项](<E:/ai-work/codebase-reverse/docs/invoiceservices/recovery-findings.md>) | 哪些代码不能直接编译，哪些行为需要原始 JAR 或运行资料佐证 |
| [HTTP 接口索引](<E:/ai-work/codebase-reverse/docs/invoiceservices/inventory/http-endpoints.md>) | 252 条本地 Controller 映射及源码定位 |
| [实体表与声明字段](<E:/ai-work/codebase-reverse/docs/invoiceservices/inventory/entity-fields.md>) | 30 个显式实体映射、291 个本类声明字段 |
| [清单说明](<E:/ai-work/codebase-reverse/docs/invoiceservices/inventory/README.md>) | 各 CSV 的范围、口径、使用方式和限制 |
| [静态核验记录](<E:/ai-work/codebase-reverse/docs/invoiceservices/verification.md>) | 文件覆盖、源码未改动检查和文档链接检查 |

## 证据口径

- **代码观察**：当前恢复源码可直接定位，但未经编译、真实数据库或生产运行确认。本文业务行为默认属于此级。
- **结构确认**：文件存在、数量、Git 修订、显式注解等可用本地静态检查确认。
- **推断**：由调用关系、命名或字段推导，不能冒充正式业务规则。
- **待确认**：源码缺失、实现冲突或依赖运行配置，需补充证据。

源码中没有发现业务 DDL 文件或原始 JAR。没有连接 Nacos、数据库、Kafka、MQ、金税平台或 OSS；没有执行 Maven 构建。物理约束、生产路由和部署版本因此未获确认。

## 服务版图

Java 文件数含测试与 package-info；业务服务合计 743 个，框架 155 个，总计 898 个。其中 main 源码文件 882 个、测试文件 16 个，文件数不代表测试覆盖率。

| 工程 | Java 总数 / main | 当前职责 | 主要入口或阅读点 |
| --- | --- | --- | --- |
| gx-gateway | 4 / 3 | Spring Cloud Gateway；从 Nacos 读取动态路由 | `NacosRouteDefinitionRepository` |
| gx-hsf-sdk-gateway | 30 / 29 | HTTP 与 HSF 适配、泛化调用、外部订单及用户服务访问 | `HsfAdapterController`、`hsf/*` |
| gx-invoice-web | 44 / 43 | 管理端接口层，权限、审计、防重复提交及远程服务调用 | `web/controller`、`web/aop` |
| gx-invoice-centersrv | 384 / 382 | 开票规则、订单登记、申请、审核、红蓝票结果和持久化 | `MakeOutInvoiceHsfServiceImpl`、`domain/*` |
| gx-invoice-thirdsrv | 100 / 99 | 金税协议适配、申请记录、日志、发票信息、邮件与发票文件服务 | `JinshuiServiceImpl`、`InvoiceController` |
| gx-invoice-job | 22 / 21 | 下载第三方开票结果、保存文件、回传结果、请求重试 | `ElectronicInvoiceDownloadStatisticJob` 等 |
| gx-invoice-datasync | 69 / 68 | 充电订单 CDC/Kafka 增量接入及 Batch 批量登记 | `MessageHandler`、`InvoiceWriter` |
| gx-v3data-sync | 73 / 72 | 老系统订单/计量明细等到 ES 的同步，及订单变化处理 | `BatchConfig`、`ElasticsearchWriter`、`OrderChangeListener` |
| gx-file-web | 17 / 16 | 通用文件上传、预览和 OSS 文件位置转换 | `FileUploadController`、`PreviewController` |
| pom-parent | 155 / 149 | 独立的 SZ 基础框架源码，提供 commons/codegen/starter 参考 | 根 POM、`sz-commons`、`sz-codegen`、`sz-boot-starters` |

源目录本身没有 `.git`，也没有根聚合 POM；仅 `pom-parent` 是独立 Git 仓库，本次观察修订为 `5b333d5`，初始工作区干净。业务工程父 POM 使用 `com.sgcc.ywzt`，本地框架根坐标为 `com.sinogale:pom-parent:2.0.0-SNAPSHOT`，两者不是同一个 Maven 父工程。

## 交互结构

```mermaid
flowchart LR
    ADMIN[管理端调用方] --> WEB[gx-invoice-web]
    WEB -->|外部 web-api 中的 Feign 契约| CENTER[gx-invoice-centersrv]
    SDK[外部业务系统] --> HSF[gx-hsf-sdk-gateway]
    HSF -->|HTTP/HSF 适配，目标由契约和配置决定| CENTER
    DB[上游交易数据] --> SYNC[gx-invoice-datasync]
    SYNC -->|orderRegister| CENTER
    DB --> V3[gx-v3data-sync]
    V3 --> ES[(Elasticsearch)]
    CENTER --> ES
    CENTER -->|开票/冲红请求| MQ[MQ]
    MQ --> CENTER
    CENTER -->|third-api| THIRD[gx-invoice-thirdsrv]
    THIRD --> TAX[金税平台]
    JOB[gx-invoice-job] -->|轮询结果| THIRD
    JOB -->|开票结果| MQ
    THIRD --> OSS[(OSS / 邮件服务)]
    FILE[gx-file-web] --> OSS
    GATE[gx-gateway] -. Nacos 动态路由待补证 .-> WEB
```

图表示已观察到的逻辑调用关系，不是生产部署拓扑。特别是 Gateway 的实际路由、外部 API 中的 Feign 目标、HSF group/version，以及各模块是否共用物理数据库，当前不能只靠目录名称确认。

web 的启动类明确排除了数据源自动配置，并启用了外部包 `com.sgcc.ywzt.web.api.service` 的 Feign 客户端；因此大量业务实现不在 web 工程本地。详见 [web 启动类](<E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/BootstrapApplication.java>)。Gateway 从 Nacos 指定 dataId/group 读取路由并响应刷新事件，详见 [路由仓储](<E:/work/gxzd/invoiceservices/gx-gateway/src/main/java/com/sgcc/ywzt/gateway/NacosRouteDefinitionRepository.java>)。

## 业务能力分组

以下是阅读和责任划分用的能力分组，不等于每个 CRUD、查询和权限动作均已完成独立功能规格。

| 能力 | 可观察的动作与内容 | 实现重心 |
| --- | --- | --- |
| 订单接入 | 订单登记、支付完成 CDC 接入、历史订单批量登记、旧开票状态同步 | datasync → centersrv.applyrecord |
| 可开票金额 | 按交易类型和支付方式划分可开与不可开明细，汇总金额 | FacadeServiceImpl、invoice_config |
| 商品税率 | 电费/服务费商品、税目税率、展示名、组织级配置与默认配置 | invoicerate、rateconfig |
| 销方确定 | 用户身份路由、交易单位配置、组织树和默认开票主体 | tradesubject、traderouter、userrouter |
| 发票申请 | 预览、正式开票、批次和票序分组、订单关联 | InvoiceRecordDomainService、InvoiceRecordServiceImpl |
| 专票处理 | 审核通过/驳回、取消、快递登记 | InvoiceReviewController、InvoiceRecordEventProcessor |
| 红票与重开 | 失败/取消后重开、已完成蓝票先冲红再重开、次数限制 | reMakeOutInvoice、InvoiceReopenEventProcessor |
| 外部开票适配 | 提交订单、冲红、查询票头与明细、删除第三方订单 | JinshuiServiceImpl |
| 结果回收 | 定时查询、PDF 保存、蓝红票结果回写 | job、HandleInvoiceResultListener |
| 邮件与文件 | 邮箱配置、发送记录、重发、文件预览下载 | thirdsrv、web、file-web |
| 管理支撑 | 主体启停、字典、历史购方信息、审计、用户令牌及权限判断 | web、centersrv |
| 旧系统兼容 | 旧订单查询投影、卡相关数据、计量明细同步 | gx-v3data-sync |

超时占位费入口位于 [OverTimeMakeOutInvoiceHsfServiceImpl](<E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/hsf/OverTimeMakeOutInvoiceHsfServiceImpl.java>)，包含订单列表、预览、发票列表、票据详情和相关订单明细；不能把整个系统理解成仅处理充电费。

## 最值得先记住的结论

1. `OrderApplyRecord` 是“订单的开票资格/登记”，`InvoiceRecord` 是“具体票据申请”，二者通过 `InvoiceOrderRel` 关联。相同字段名 `applyFlowNo` 在两者中的类型和语义不同。
2. 一批订单可按组织与限额分到若干票序；同一批次、票序和开票组织可复用一张发票记录并累加金额。因此不能按一订单一发票理解。
3. 预览会触发持久化事件并生成发票及关联记录；其外部提交行为与正式开票不同。
4. 第三方提交成功只表示请求被接受；最终完成主要依赖定时下载结果再回传 MQ。
5. MQ、本地 Spring 领域事件和 Guava AsyncEventBus 是三条不同机制，当前源码不足以证明它们有统一的事务和可靠投递保证。
6. 这份源码有确定的语法缺损、缺失生成类和私有依赖，能用于理解业务，但尚不能称为“可复现运行的恢复工程”。

## 建议阅读顺序

先读本目录业务主链，然后沿下列源码阅读：

1. `MakeOutInvoiceHsfServiceImpl`：公共用例入口和锁。
2. `OrderApplyRecordDomainService`、`FacadeServiceImpl`：登记、金额规则和分票。
3. `OrderApplyRecord`、`InvoiceRecord`：状态变化。
4. `OrderApplyRecordEventProcessor`、`MakeOutInvoiceEventProcessor`：登记明细及发票持久化。
5. `HandleInvoiceCenterListener`、`HandleInvoiceApplyService`：第三方请求。
6. `JinshuiServiceImpl`、三个下载/重试 Job：外部交互和结果回收。
7. `HandleInvoiceResultListener`：结果闭环、重开和通知。

若继续推进到可运行恢复，优先补齐同版本原始 JAR、私有 API/client 依赖和数据库 DDL，再修复构建与代码生成。若继续业务逆向，优先把“订单登记 → 一次电子普票开票 → 下载完成”整理成可验证的单一场景，之后扩展专票、重开和补偿。
