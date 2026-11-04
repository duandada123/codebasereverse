# D3 业务行为与事件协作 v0.1

日期：2026-11-04；状态：候选成果，待评审。依据 [需求 v0.2](requirements.md)、[D2 对象与生命周期](objects-and-lifecycles.md)、已核对源码及用户补充，继续使用 ddd-requirements-design。

C 用户确认、O 代码观察、D 文档描述、P 设计建议、U 未决。表中业务名称用于统一理解，不是已决定的 Java 方法或新增 API。当前只明确职责与协作，不定稿上下文、聚合、事务实现或消息协议。

## 1. 如何理解“以核心对象为中心，通过事件推进”

一次业务操作先明确核心对象、允许条件、必要读取和写入，再说明对后续处理的通知或请求。实体与领域服务可共同实现业务规则，不强制加载完整对象图。

- **命令**表达希望执行的动作，如提交开票、冲红、重发邮件；请求成功不等于业务最终成功。
- **事实事件**表达已经发生的业务结果，如审核已通过、原票冲红结果已确认；消费者只能按该事实及自己的规则承接。
- **技术通知**如保存下载结果、更新查询投影，不自动是核心领域事实。
- 查询、维护草稿、预览或资料更正也可能是业务行为；不要求每个方法都产生事件，不要求每个事件都改变同一主对象状态。

现有名称含 Event 的类可能承载命令。ThirdInvoiceEvent 发送批次后由消费者提交渠道，语义更接近“处理该批开票请求”，不能解释成“该批已开票”。

## 2. 行为、核心对象及承接

OBJ 和 ACT 引用 D2 与需求定义；“读取／改变”是业务上的最小充分信息，不承诺已经存在所有查询或字段。EVT 为下一节的现有协作编号；无事件表示无需强行增加事件。

| 行为 ID | 用例／业务行为 | 参与职责与核心对象 | 必要读取及主要变化 | 后续与限制 |
| --- | --- | --- | --- | --- |
| BEH-01 | UC-01 维护支付可开及商品税率规则 | ACT-03；OBJ-14 | 适用范围、关联商品／主体；保存配置及有效性 | 不强制事件；历史申请是否受影响 U |
| BEH-02 | UC-01 维护主体与路由 | ACT-03；OBJ-12、OBJ-13 | 主体资格、交易类型／组织条件；调整路由及生失效 | 优先级、指定主体授权 U |
| BEH-03 | UC-02 登记交易 | ACT-04/06；OBJ-01 | 交易身份、支付项、规则；形成登记及可开金额 | EVT-01 形成 OBJ-02；索引更新不能代表登记原子性 |
| BEH-04 | UC-03 查询订单 | ACT-01；OBJ-01 | 身份、允许范围、订单及金额 | 只读，无需制造领域事件；权限范围 U |
| BEH-05 | UC-04 预览 | ACT-01；OBJ-01、OBJ-03 | 可开资格、购销方、分票；当前生成预览资料 | EVT-02；登记状态不变也有业务处理，存储／清理 U |
| BEH-06 | UC-05 正式申请 | ACT-01/06；OBJ-01、OBJ-03 | 所选登记及规则；形成 OBJ-03、OBJ-04、OBJ-05 的申请、明细和关系，必要时形成 OBJ-09 交付资料 | EVT-03；纸质专票待审，其他适用票种请求渠道处理 |
| BEH-07 | UC-06 审核通过 | ACT-02；OBJ-03 | 当前审核轮次、票种、对象权限；记录 OBJ-07 决定与通过状态 | EVT-05；后续提交范围不能因批次号未经判断扩大 |
| BEH-08 | UC-06 审核驳回 | ACT-02；OBJ-03 | 审核资格、原因；记录 OBJ-07 拒绝及后续可修改语义 | EVT-06；OBJ-01 订单进度、历史与投影分别承接 |
| BEH-09 | UC-06 批量作审核决定 | ACT-02；所选 OBJ-03 | 每张的资格、范围、决定；汇总逐项结果 | 重用 BEH-07/08；整批事务、遇错继续或停止 U |
| BEH-10 | UC-07 修改后重新提交审核 | ACT-01；旧／新 OBJ-03 | 原原因、允许修改资料、订单关系；新申请或新轮次 | 当前重用 EVT-03；保持历史，修改范围 U |
| BEH-11 | UC-08 请求渠道开票 | ACT-06/05；OBJ-03、OBJ-11 | 可提交对象、票项快照、渠道标识；记录受理或异常 | MQ 请求是命令；受理成功不触发内部“出票完成” |
| BEH-12 | UC-09 获取渠道结果 | ACT-06/05；OBJ-11、OBJ-06 | 申请关联及渠道结果；记录原始事实与下载进度 | EVT-13/14/17；下载记录、消息和本地结果须可对应 |
| BEH-13 | UC-09 确认蓝票结果 | ACT-06；OBJ-03、OBJ-06 | 当前申请、结果身份、订单关系；形成实际蓝票及完成事实 | EVT-09/10 后续；重复／乱序策略 U |
| BEH-14 | UC-09 确认红票结果 | ACT-06；原 OBJ-03、OBJ-06、OBJ-08 | 原蓝票、红票请求及结果；确认冲红事实并承接新申请 | EVT-09/11；不能由旧结果覆盖新处理进度 |
| BEH-15 | UC-10 获取电子票文件 | ACT-01/06；OBJ-06 | 文件关联、对象权限；获取或记录文件结果 | 不等于邮件已送达；失效／补取策略 U |
| BEH-16 | UC-10 发送或单笔重发邮件 | ACT-06 或获授权者；OBJ-10 | 实际票据、邮箱和模板；产生本次发送结果 | EVT-19/20；与出票事实分开 |
| BEH-17 | UC-10 批量重发邮件 | 获授权者；多个 OBJ-10 | 逐项发送资格及邮箱；汇总成功／失败 | D 层逐项结果；不默认为一个原子事务 |
| BEH-18 | UC-11 登记／更正邮寄信息 | 获授权者；OBJ-09 | 票据阶段、收件与快递资料；登记寄出或更正 | EVT-12；已邮寄不代表已签收 |
| BEH-19 | UC-12 请求取消 | 获授权者、ACT-05；OBJ-03 | 允许条件及渠道事实；协调取消及本地进度 | EVT-08；准入 U，远程成功不能随本地回滚撤销 |
| BEH-20 | UC-13 失败／取消后重新申请 | ACT-01；原／新 OBJ-03 | 原申请、资格、修改资料与次数政策；建立后续申请 | 当前 EVT-03；是否都允许重开 U |
| BEH-21 | UC-14 请求原蓝票冲红 | ACT-01/06/05；OBJ-03、OBJ-08 | 原蓝票标识、原因、合法条件；保存重开请求及冲红进度 | EVT-07；原票与请求事实需可追溯 |
| BEH-22 | UC-14 冲红后创建新申请 | ACT-06；OBJ-08、新 OBJ-03 | 已确认红票、原订单关联、修改资料；启动新处理轮次 | 复用 BEH-06/10；保持原票／红票／新票身份 |
| BEH-23 | UC-15 核查未知结果 | ACT-06/07；OBJ-11、OBJ-17 | 最后请求与可用结果；区分无响应、拒绝与已成功 | 查询不等于再次执行原命令 |
| BEH-24 | UC-15 执行允许的自动重试 | ACT-06；OBJ-17、原请求对象 | 可重试类别、尝试记录及上限；执行一次尝试 | C 为若干次后人工；数值及停止条件 U |
| BEH-25 | UC-15 转人工并记录处置 | ACT-07；OBJ-17 | 当前事实、权限及历史；接管与处置结果 | P 的表示；不假定已存在工单、补偿 API 或角色 |
| BEH-26 | UC-16 查询进度及历史 | 获授权查询者；OBJ-03 等 | 当前身份、原新关联、审核／票据／交付历史 | 只读；不把多个进度拼成一个含混状态 |
| BEH-27 | UC-16 导出查询结果 | 获授权者；相应读模型 | 与查询相容的数据范围、字段与条件 | D；单独导出不能自动绕过范围 |
| BEH-28 | UC-17 接入历史及同步状态 | ACT-04/06；OBJ-01 | 来源业务身份、状态时序；登记或协调同步结果 | EVT-21/22；旧状态不能无条件覆盖新处理 |
| BEH-29 | UC-18 提交配置规则审核 | ACT-03；OBJ-15 | 配置适用范围及当前版本；记录提交 | D；提交与立即生效冲突 CF-04 未解决 |
| BEH-30 | UC-18 决定配置审核及生效 | 配置审核职责者；OBJ-15 | 配置权限、原因、审核与有效性；决定并控制生效 | D；不复用票据审核事件或权限默认值 |

配置查询、下拉等作为相关用例支撑，不为每个技术查询增加领域事件；审计属于各写行为的横向责任，不伪装成独立代替业务动作的流程。

## 3. 现有事件和消息承接表 O

L 表示 Spring 本地监听的声明，A 表示 Guava 异步处理，M 表示 MQ／跨服务调用。L 不是事务证明，A 不继承原数据库事务，M 不与数据库天然原子提交。同名类按模块和包分别识别。本表归纳生命周期主链的主要事件，不是全部技术通知的全量清单；[本地监听声明 CSV](local-event-listeners.csv) 单独记录 4 个模块的 35 处注解声明，不能代替运行时事件图。

| 编号 | 已观察事件／载荷及来源 | 发布触发与实际订阅方 | 业务／数据承接 | 模式及缺口 |
| --- | --- | --- | --- | --- |
| EVT-01 | centersrv OrderApplyRecordCreateEvent | 登记 init；OrderApplyRecordEventProcessor | 按可开支付项及商品形成登记票项 | L；与登记是否共享正确回滚需验证 |
| EVT-02 | centersrv OrderMakeOutInvoicePreviewEvent | preview；MakeOutInvoiceEventProcessor | 保存预览申请、票项、订单关系及专票邮寄资料 | L；不是纯查询，清理及占用 U |
| EVT-03 | centersrv OrderMakeOutInvoiceEvent | 正式申请、reMakeOutInvoice 均登记；MakeOutInvoiceEventProcessor | 保存／合并申请、明细、关系；另更新 ES | L；重开路径的 ES 监听写 MAKING，需核对与 REMAKING 的关系 |
| EVT-04 | centersrv OrderReMakeOutInvoiceEvent | 找到类及 handleReOpenEvent；当前调用搜索未找到该类的实际发布点 | 若发生则保存申请资料 | L；不能据存在监听器认定流程已走通 |
| EVT-05 | centersrv InvoiceRecordAuditPassEvent | auditPass；InvoiceRecordEventProcessor 两个方法 | 保存审核记录，并发送批次开票请求 | L→M；一个事实多个消费者，执行顺序／发送与提交窗口未解决 |
| EVT-06 | centersrv InvoiceRecordAuditRejectEvent | auditReject；审核记录监听与 InvoiceAuditRejectEventProcessor | 审核历史、关联登记失败及 ES 进度 | L；ES 异常被记录，不能宣称所有投影强一致 |
| EVT-07 | centersrv InvoiceReopenEvent | reOpen；InvoiceReopenEventProcessor | 保存重开资料，构造并发送冲红 MQ 请求 | L→M；本地请求落库与 MQ 投递未证明原子 |
| EVT-08 | centersrv InvoiceCancelEvent／InvoiceOrderCancelEvent | 取消申请→关联订单取消→投影监听 | 票据取消后的订单失败／投影进度 | L；前置渠道调用已发生，取消准入 U |
| EVT-09 | centersrv InvoiceResultCreateEvent | 保存业务处理结果；InvoiceResultEventProcessor 两个方法 | 开票失败、冲红失败、或红票成功后的登记重置 | L；与创建新申请的先后及当前处理归属需明确 |
| EVT-10 | centersrv InvoiceCompleteEvent | 订单登记 complete；InvoiceCompleteEventProcessor 及另一处理器的同型监听 | ES 完成、旧订单库标志、结果通知 MQ | L→ES/DB/M；两处发送同一 tag，存在重复通知风险 |
| EVT-11 | centersrv OrderInvoiceDiscardEvent | 登记 invoiceDiscard；OrderInvoiceDiscardEventProcessor | 更新 ES 为未开票 | L；该类另一个 MQ 方法监听的其实是 EVT-10，不是本事件 |
| EVT-12 | centersrv InvoiceExpressEvent | express；InvoiceRecordEventProcessor | 保存快递公司与单号等 | L；更正语义及实际字段范围需要验证 |
| EVT-13 | job SaveInvoiceInfoEvent | 下载任务获得票据结果；job AsyncEventListener 两个方法 | 保存票据资料，另发送中心结果消息 | A→跨服务/M；同一可变载荷被红票分支修改，次序有风险 |
| EVT-14 | job UpdateInvoiceApplyRecordEvent | 下载任务另行 post；job AsyncEventListener | 请求第三方服务更新下载进度 | A→跨服务；与 EVT-13 的保存／发送独立，可能只完成部分 |
| EVT-15 | thirdsrv SaveInvoiceApplyRecordEvent | 渠道受理等路径；thirdsrv AsyncEventListener | 保存渠道申请及待下载资料 | A；失败捕获记录，未证明有持久恢复 |
| EVT-16 | thirdsrv SaveInvoiceLogRecordEvent | 请求／响应日志路径；thirdsrv AsyncEventListener | 保存请求及响应日志 | A；当前重发筛选依赖响应是否为空，日志遗漏影响恢复 |
| EVT-17 | thirdsrv SaveInvoiceInfoEvent | 第三方票据保存路径；thirdsrv AsyncEventListener | 保存实际票据资料 | A；与 job 或中心同名类型不能直接视为一个领域事实 |
| EVT-18 | centersrv SaveHistoryCustomerInfoEvent | 蓝票结果处理；中心 AsyncEventListener | 保存有税号等条件下的购方历史 | A；历史失败不应被误认为原票未开，恢复政策 U |
| EVT-19 | centersrv InvoiceSendEmailEvent | 电子票有邮箱时 post；中心 AsyncEventListener | 查询实际蓝票／主体，调用第三方邮件能力 | A→跨服务；不是用户邮箱已送达事实 |
| EVT-20 | thirdsrv InvoiceEmailSendEvent | 邮件领域服务 post；thirdsrv AsyncEventListener | 发送邮件，按返回状态记录发送结果 | A→外部；异常在结果记录前发生时如何承接需验证 |
| EVT-21 | datasync OrderStateChangeEvent | 订单状态变化处理；OrderEventListener | 调用／同步开票登记状态 | Guava 监听；权威与时序策略 U，不等于独立新开票 |
| EVT-22 | centersrv UpdateMakeOutStatusEvent | 登记 modifyStatus；对应监听 | 更新查询侧进度 | L；通用改状态不能代替合法业务命令守卫 |

现有 MQ 请求包括 make_out_invoice、make_out_red_invoice；job 回传结果和中心通知上游属于不同消息链，不因“结果”二字相同就合并。现有 invoice_relust_tag 字符串按真实契约记录，不在分析中悄悄改拼写。

## 4. 候选协作责任 P

允许“核心对象状态变化后，通过本地事件推进强一致后续”，但必须说清哪条规则何时已成立。下表是需要守住的一致性责任，不预先宣布它们都属于一个聚合或一个全局事务。

| 责任 | 必须明确的业务结果 | 候选处理方式 | 不能直接推断 |
| --- | --- | --- | --- |
| CONS-01 登记与可开项目 | 登记资格、金额和商品组成相容 | 一个明确本地事务内按需加载、生成并保存必要项目 | 有两个 @Transactional 服务就天然整体原子 |
| CONS-02 正式申请 | 订单归属、申请金额、明细及关联相容 | 显式协调本地写入或同事务同步监听；失败按规则传播 | 多笔订单循环和局部 save 自动整批回滚 |
| CONS-03 审核决定 | 单票的审核状态、原因及历史相符 | 同一次受控业务操作中完成；批量另定部分失败语义 | 监听器数量或调用顺序能替代明确依赖 |
| CONS-04 外部提交 | 只提交当前有资格的目标，受理与出票分开 | 保存可恢复的请求／事实，使用经验证的交付机制 | 同步监听内 producer.send 与数据库原子 |
| CONS-05 票据结果 | 实际票据、申请进度和订单关系可追溯 | 按结果身份、请求关联和处理轮次验证后承接 | 成功消息收到一次就不会重放或晚到 |
| CONS-06 冲红后新申请 | 原票红票事实与新申请进度分别正确 | 先承接已确认原票事实，再按明确次序恢复／新建；检查当前归属 | 旧事件可无条件把订单重置未开票 |
| CONS-07 投影与旧库通知 | 查询及上游最终获知正确状态 | 分开失败发现、重复处理与恢复 | ES、旧库 JDBC 和 MQ 共享同一 JPA 事务 |
| CONS-08 交付 | 文件、邮件和邮寄各自结果可解释 | 独立记录并允许按授权补办 | 出票成功代表下载、邮件、邮寄都成功 |
| CONS-09 恢复与人工 | 每次异常能区分、重试有边界并可接管 | 核查原事实、记录尝试、按 C 原则转人工 | 固定重开额度可复用为技术重试次数 |

同聚合强一致是已选原则，聚合成员和跨聚合事务仍由 D4 依据这些责任划分；既有类名、表数和微服务目录不代替该判断。

## 5. 重点协作图

### 5.1 审核通过到渠道提交：候选 P

```mermaid
sequenceDiagram
    participant U as 获授权审核者
    participant S as 审核领域服务
    participant A as 申请与审核记录
    participant D as 后续交付机制
    participant H as 渠道提交处理
    participant C as 外部渠道
    U->>S: 通过指定票据或所选集合
    S->>S: 逐票校验权限、轮次与前置条件
    S->>A: 记录决定及相符的申请进度
    Note over S,A: 必须同时成功的本地规则，边界由 D4 确认
    S->>D: 交付符合资格的提交请求
    Note over S,D: 可靠性方案待定，不假定发送与数据库天然原子
    D->>H: 可重复到达的提交请求
    H->>H: 核对目标、资格及重复处理
    H->>C: 请求开票
    C-->>H: 受理、拒绝或结果未知
    Note over H,C: 受理不等于已出票
```

不强制新增消息产品或表。目标可以按票据清单，也可由批次在消费时精确筛选；重点是不能未经判断提交未审票，契约选择在后续阶段确定。

### 5.2 驳回后修改重审：候选 C/O/P

```mermaid
sequenceDiagram
    participant A as 申请方
    participant S as 重新申请领域服务
    participant O as 原申请与驳回历史
    participant N as 新申请或新审核轮次
    participant R as 审核职责者
    A->>S: 修改允许资料后重新提交
    S->>O: 读取原因、原订单关系及当前事实
    S->>S: 校验修改边界及重新申请资格
    S->>N: 建立有追溯关系的待审处理
    Note over O,N: 历史保留，不要求一定复用或一定更换数据库 ID
    S-->>A: 返回本轮申请信息
    R->>N: 对本轮申请作审核决定
```

当前实现倾向新记录承接并作废部分旧记录；原型允许在再次开票／重开页修改而在审核页只读。两种职责相容，仍需在后续设计确定字段和授权。

### 5.3 冲红结果到新蓝票申请：现状 O 的时序疑点

```mermaid
sequenceDiagram
    participant Q as 结果消息
    participant L as 结果消费者
    participant O as 原票服务
    participant N as 新申请编排
    participant E as 结果事件监听
    participant R as 订单开票登记
    Q->>L: 红票结果
    L->>O: 原票置冲红完成并保存票据
    L->>N: realDoReopen
    N->>R: 新一轮登记置重开中
    L->>E: 保存红票成功结果后发布事件
    E->>R: invoiceDiscard 尝试将登记重置未开票
    Note over E,R: 当前前态可能已为重开中，守卫与新进度可能冲突
```

图记录现状次序，不是推荐实现。目标应在旧结果与新处理之间明确身份、次序、去重和失败恢复。不能仅调换两行调用就宣称解决所有并发／重复结果问题。

### 5.4 下载与通知：现状 O 的独立后续

```mermaid
sequenceDiagram
    participant J as 结果下载任务
    participant B as 进程内异步总线
    participant T as 票据保存服务
    participant M as 结果消息发送
    participant D as 下载进度服务
    J->>B: SaveInvoiceInfoEvent
    par 保存结果
        B->>T: 保存票据和文件关联
    and 发送结果
        B->>M: 发送中心结果消息
    end
    J->>B: UpdateInvoiceApplyRecordEvent
    B->>D: 更新下载进度
    Note over T,D: 独立异步后续，未证明同时成功或严格按图序完成
```

par 表达并行可能性而非已验证线程调度；下载进度不能在没有交付证据时被理解成中心已成功处理。

## 6. 候选事件／命令契约的信息责任

不把所有现有事件统一改名，也不在 D3 定稿 JSON。每条跨处理边界的消息至少要能回答：来源对象是什么、哪个请求或轮次、发生了何种事实或请求什么动作、谁负责消费、怎样识别重复或旧结果。

- 可考虑事件／请求唯一标识、业务关联标识、原／新申请标识、发生时间或版本以及必要快照；具体字段由实际可获得信息和方案决定。
- 发票申请流水、订单登记流水、申请批次、渠道订单号分别记录含义与转换；不对所有红票默认删除第一个字符作为通用标识转换。
- 跨进程不直接把托管 JPA 对象图当契约；进程内异步也避免多个监听器修改同一可变事件载荷。
- 审核通过事实、渠道提交命令、渠道受理结果、实际出票结果分别命名；发送邮件请求与邮件发送结果分别判断。
- 记录失败归属：处理失败应交回哪条恢复流程、是否允许重试、何时可人工接管；未知时写 U，不用“记录日志即可”代替闭环。

## 7. 本轮已定位风险及证据

| 风险 | 静态证据 | 影响与验证边界 |
| --- | --- | --- |
| RISK-01 重复结果通知 | [完成处理器](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/event/InvoiceCompleteEventProcessor.java:45) 与 [冲红处理器内的完成监听](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/event/OrderInvoiceDiscardEventProcessor.java:42) 都监听 InvoiceCompleteEvent 并向相同主题／tag 发送 | 同时装配时有重复发送风险；尚未运行证明部署行为 |
| RISK-02 监听存在但发布未匹配 | [重开对象行为](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/OrderApplyRecord.java:181) 发布 OrderMakeOutInvoiceEvent；[专门重开监听](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/event/MakeOutInvoiceEventProcessor.java:94) 接收另一个类型 | 已观察到可走普通事件路径，不能因此直接判定重开完全失效；专门类型是否遗留待核对 |
| RISK-03 重开投影与登记进度不同 | [普通开票监听](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/event/MakeOutInvoiceEventProcessor.java:84) 固定更新 ES 为 MAKING | 重开也发该类型时，ES 可能与 REMAKING 不同；需验证业务显示映射 |
| RISK-04 单票审核扩展到批次 | [通过事件发送批次](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/event/InvoiceRecordEventProcessor.java:35)，[消费者按批次查全体](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/HandleInvoiceApplyService.java:48) | 尚未见该消费方法逐票审核过滤，可能提交未审票或重复提交 |
| RISK-05 冲红后的旧结果干扰新申请 | [消费者](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/HandleInvoiceResultListener.java:88) 先新申请，再 [结果监听重置登记](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/event/InvoiceResultEventProcessor.java:38) | 可与新状态及守卫冲突，原／新事实要分清 |
| RISK-06 消费异常仍确认消息 | [请求消费者](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/HandleInvoiceCenterListener.java:35)、[结果消费者](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/HandleInvoiceResultListener.java:103) | 消息确认不能代表业务成功；恢复线索是否可靠未证明 |
| RISK-07 可变异步载荷及红票标识转换 | [job 异步处理器](E:/work/gxzd/invoiceservices/gx-invoice-job/src/main/java/com/sgcc/ywzt/invoice/job/infrastructure/event/listener/AsyncEventListener.java:40) 一边保存，同事件另一监听修改 orderNo 首字符再发 MQ | 观察到共享可变数据；不同票种的标识规则及并发结果需验证 |
| RISK-08 下载完成早于结果可靠交付 | [下载任务](E:/work/gxzd/invoiceservices/gx-invoice-job/src/main/java/com/sgcc/ywzt/invoice/job/jobs/ElectronicInvoiceDownloadStatisticJob.java:61) 独立 post 保存／发送和下载状态 | 失败后可能停止回收但中心未完成，不能以状态标记代替交付证据 |
| RISK-09 多种本地／远程写入未证明统一事务 | [完成监听](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/event/InvoiceCompleteEventProcessor.java:36) 涉及 ES、MQ、旧库 JDBC | 单个被调用服务事务不能证明跨数据源整体一致 |
| RISK-10 自动重发覆盖不足 | [日志查询](E:/work/gxzd/invoiceservices/gx-invoice-thirdsrv/src/main/java/com/sgcc/ywzt/invoice/third/domain/logrecord/application/LogRecordServiceImpl.java:67) 仅 responseParam 为空 | 明确失败与异常结果的人工承接仍需设计，不把重开 2 次当重试政策 |

这些是旧实现风险与证据线索，不是本轮 skill 失败结论。现状风险要在设计与代码验证中转为可判定场景，而非直接复制到新实现。

## 8. D3 反向补充与交接

新增需要核查的场景包括：单票审核不会误提交同批未审票；相同完成事件不得造成未经允许的重复上游副作用；旧红票结果不得覆盖新申请；下载成功但消息发送失败可恢复；邮箱发送前异常有明确结果或恢复入口；同名事件按模块／包区分。

权限、取消边界、金额口径、批量事务、配置生效、人工动作和具体次数继续保留 U。本轮不重复向用户索取其已明确未知的事项。

下一阶段 D4 将依据行为读写集合、CONS-01—CONS-09 和失败承接，提出领域、限界上下文及逻辑聚合边界。独立 JPA 实体、ID 关联、领域服务和按需加载约定保持不变，不因使用事件就宣称已实现 DDD 或强一致。
