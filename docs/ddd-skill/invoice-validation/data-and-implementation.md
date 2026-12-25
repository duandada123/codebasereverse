# D5 数据与实现设计 v0.1

日期：2026-11-05；状态：D5 候选成果，待阶段评审。用户继续进入 D5，依据 [D4 边界设计](contexts-and-aggregates.md)、[D3 行为与事件](behaviors-and-events.md)、[需求 v0.3](requirements.md)。C 用户确认、O 源码／字节码观察、D 资料描述、P 设计建议、U 未决；本轮 P 不自动成为已批准的表结构。

## 1. 数据依据与实际边界

重新读取 30 个显式 @Table 实体，提取 291 个自身声明字段，逐项与既有字段清单对照一致。完整 [字段字典](data-dictionary.md)、[CSV](data-fields.csv) 及 [源文件指纹](data-source-manifest.json) 可复核；不是只列主表的示意字段。

数据库尚未连接，实际 DDL、命名策略、列长度、金额精度、唯一键、索引和外键仍需核验。显式 @Column 声明与生产数据库约束分别表述；没有显式声明的部分不按 Java 类型自动认定实际 SQL 类型。

### 1.1 基类补证 O

从本地原 invoice-centersrv.jar 的 BOOT-INF/lib/gx-jpa-spring-boot-starter-1.0-SNAPSHOT.jar 只读检查字节码。证据见 [基类 javap](data-evidence/gx-base-aggregate.javap.txt)、[保存辅助器 javap](data-evidence/gx-base-service.javap.txt)、[包及类指纹](data-evidence/framework-evidence.json)。未运行该 JAR，临时提取的依赖包已移除，原包未修改。

| 基类字段 | Java／映射声明 O | 生命周期与约束 |
| --- | --- | --- |
| id | Long；@Id，IDENTITY，列 id | 技术主键，不代替申请流水、渠道号或交易身份；物理自增及列类型需 DDL 核验 |
| createdAt | Instant；列 created_at，nullable=false，updatable=false；InstantLongConverter | prePersist 赋当前时间；不是数据库 DEFAULT 声明 |
| updatedAt | Instant；列 updated_at，nullable=false；InstantLongConverter | prePersist／preUpdate 更新；不是业务发生时间或严格因果顺序 |
| version | Integer；@Version，列 version | 用于该行乐观竞争；没有证据表明所有成员更新会竞争同一根 |

这补充了早期报告“旧 GX 基类未核对”的缺口，但仅证明此原包内的声明，不能推断所有线上版本或实际 DDL。29 个本轮实体声明继承 BaseJpaAggregate；sys_org 独立声明 id，不能自动补入另外三列。291 字段不包含继承字段，避免重复计数。

目标参考框架为本地 pom-parent 修订 5b333d5，SZ 的 BaseJpaAggregate 声明相同四类基础字段；包名和依赖仍与旧 GX 分开。GX 字节码及 SZ 源码均显示保存辅助器可能将 save 异常经 Try.getOrNull 转为空 Optional；强一致入口需明确失败传播，不能忽略空值继续成功。

### 1.2 存储类型和默认值候选 P

| Java／值语义 | 目标存储方向 | 定稿前约束 |
| --- | --- | --- |
| Long 技术 ID／长整型流水 | BIGINT 或目标数据库等价类型 | IDENTITY 能力、生成范围及迁移碰撞核验；登记流水与申请字符串流水不可混用 |
| String 标识／资料 | VARCHAR(n) 或等价类型 | n 按契约与存量值统计；业务标识是否区分大小写必须明确 |
| BigDecimal 金额／税率 | DECIMAL(p,s) 或等价精确数值 | p、s、舍入及正负含义 U；金额与税率不能直接统一成两位小数 |
| Instant 时间 | 沿框架转换器的存储契约 | 当前声明转换器，物理类型和时间单位在目标数据库／转换器验证后定稿 |
| 枚举 | 显式 converter，保存确认后的业务码 | 不改为 ordinal；渠道字符串码与内部枚举码分开 |
| JSON 列展开值／集合 | 沿明确转换器的 text 存储或经验证的原生 JSON | 版本兼容、空值及反序列化测试；不要仅因是 List 就建立第二套持久化实体 |

业务默认值必须由明确的创建动作赋值。InvoiceRecord.init 当前设 WAITING、专票待审／其余通过，并设 validStatus=INVALID，这是 O，不能擅自把 INVALID 改成 VALID；其查询语义需随所选实现切片核对。InvoiceApplyRecord.init 设置有效和未下载。数据库默认值在当前源码中未核实，字段字典统一记 U。

## 2. 聚合与现有实体／表对应

表名为源码显式 @Table 名；本表只表达写入所有权候选，不宣称线上已按此分层。领域对象直接映射这些实体；API DTO、事件契约和页面 VO 仍有边界转换责任，不属于用户反对的领域／持久化双实体模型。

| 映射 | D4 聚合 | 现有实体及表 O | D5 处理方向 P |
| --- | --- | --- | --- |
| DM-01 | AG-01 | OrderApplyRecord → order_apply_record；OrderApplyInvoiceItem → order_apply_invoice_item；OrderApplyChangeRecord → order_apply_change_record | 根／项目明确；change_record 目前仅一个 String applyFlowNo 字段，不能当作完整变更历史，也不能直接与根的 Long 流水等同 |
| DM-02 | AG-02 | InvoiceRecord → invoice_record；InvoiceRecordItem → invoice_record_item；InvoiceOrderRel → invoice_order_rel；InvoiceAuditRecord → invoice_audit_record；InvoiceResult → invoice_result | 前四项承载根、票项、关系、审核；invoice_result 作为办理结果记录，成功／失败记录不都等于实际票据；审核轮次和结果身份需补足 |
| DM-03 | AG-03 | InvoiceChangeRecord → invoice_change_record | 保留实际票据身份；orderNo 引用申请流水。当前无显式原蓝票外键，红蓝关联及身份唯一性不能靠名称推断 |
| DM-04 | AG-04 | InvoiceReopenRecord → invoice_reopen_record | 当前仅 applyFlowNo、requestJson、reason、invoiceApplyUrl；需要显式承接进度／后续关联及去重，JSON 不自动提供可检索的过程状态 |
| DM-05 | AG-05 | CorpSubject → corp_subject | 主体配置与申请内销方快照分别维护 |
| DM-06 | AG-06 | TradeSubjectRouter → trade_subject_router；TradeSubject → trade_subject 为交易类型参考 | 路由根按适用条件选择主体，交易类型字典不强制作为成员 |
| DM-07 | AG-07 | InvoiceRate → invoice_rate；InvoiceRateItem → invoice_rate_item；RateConfig → rate_config 标记 Deprecated | 将配置主记录作为逻辑根、商品配置项作为成员。D4 仅按能力命名，现细化为现有主子结构；不把旧 rate_config 和新表一起作为双重权威 |
| DM-08 | AG-08 | InvoiceConfig → invoice_config | 支付方式是否可开与税率配置分开；makeOutFlag 和 makeOutStr 的实际读取优先级需随规则核对 |
| DM-09 | AG-09 | UserInvoiceRouter → user_invoice_router | 身份／适用范围、审核、生效分别表达；现有 reason 和 lastAuditTime 不证明完整多轮审核历史 |
| DM-10 | AG-10 | InvoiceApplyRecord → invoice_apply_record；InvoiceInfo → invoice_info；LogRecord → log_record | 现有申请记录偏受理后下载跟踪；请求意图、未知结果、投递进度不能只靠 downloadStatus 或 responseParam 为空表达 |
| DM-11 | AG-11 | InvoiceExpressRecord → invoice_express_record；InvoiceRecord.expressFlag 为现有跨职责字段 | 邮寄记录承担交付事实；expressFlag 建议作为可恢复的摘要或受同事务协调更新，不能允许两处独立任意写 |
| DM-12 | AG-12 | EmailRecord → email_record；EmailConfig → email_config 为独立配置 | sendFlowNo 候选关联一次发送；准备失败和同次重试需可追踪，配置账户列表不是发送记录成员 |

其余 6 张表各有用途：sys_org 为组织参考；express_info 为联系资料参考；history_customer_info 为历史购方辅助；config_dict 为字典／参数；request_record、audit_log 为请求／审计支撑。DM-06 的 trade_subject 与 DM-12 的 email_config 已单列为参考，共同构成 30 表覆盖，详见校验记录。它们不因不属于核心聚合就可绕过权限或审计。

invoice_info 与 invoice_change_record 可保留各自实体：前者保存外部渠道采集事实，后者表示中心已关联并承接的业务票据。跨上下文传契约，不能共享同一个托管 JPA 实例；也不能把同一应用内领域／数据库双实体转换机制强加给每个对象。

## 3. 身份与关联字段

| 标识／关系 | 源字段 O | 使用与校验 P |
| --- | --- | --- |
| 上游交易身份 | order_apply_record.bizSystemCode、tradeTypeCode、tradeFlowNo | 候选复合来源键；是否还需租户／组织维度必须核对。不能只凭 tradeFlowNo 全局唯一 |
| 登记身份 | order_apply_record.id；applyFlowNo 为 Long | 内部关联优先用 id；对外登记流水单独传递 |
| 申请身份 | invoice_record.id；applyFlowNo 为 String | 现有金税申请流水，不与登记 Long 流水共用同名未区分参数 |
| 批次与序号 | invoice_record.applyBatchNo、indexNo、organizationCode | 分组／显示与分票依据；不是默认唯一业务请求或整批事务边界 |
| 申请—登记关系 | invoice_order_rel.invoiceRecordId、orderApplyId；两类流水及 orderNo 为冗余关联 | 主 ID 与冗余流水同次生成并校验一致；按 id 关联，避免合票后明细仍挂到旧流水 |
| 申请票项 | invoice_record_item.invoiceRecordId、applyFlowNo、applyBatchNo | 主键关系和冗余流水必须指向同一个申请；金额汇总用正确主记录 |
| 渠道申请号 | invoice_apply_record.orderNo；invoice_info.orderNo | 现有外部标识映射；红票前缀规则需按协议处理，不能统一删首字符 |
| 中心实际票据 | invoice_change_record.orderNo、invoiceId、invoiceCode、invoiceNo、invoiceKind | orderNo 注释指申请流水；票据身份唯一键需渠道、主体范围及空值规则共同核对 |
| 原申请 | invoice_record.originApplyFlowNo | 支持原新链；不直接代表对应一次重开请求，多个重开请求的区分需额外身份 |
| 审核记录 | invoice_audit_record.invoiceRecordId、applyFlowNo | 当前没有明确决定码、轮次字段；只靠 reason 或 operateUser 不能证明是哪一次通过／驳回 |
| 邮寄／邮件 | invoice_express_record.invoiceRecordId；email_record.applyFlowNo、sendFlowNo | 现有记录均偏单申请关联。页面批量应展开目标，不自动变成一个多票邮件根 |

### 3.1 D4 多重关系的实现收敛

本期候选优先按“一个渠道业务请求对应一张申请及一种操作”“一条邮件记录对应一个申请的本次发送”落地，批次只做分组。D4 图容纳多目标契约，是待核对的上界；已有标量 orderNo／applyFlowNo 不足以表示多目标关联。确需单次发送多个票据时，必须先明确附件及明细关联，不把多个 ID 拼进一个原标量字段。

AG-07 具体落实为 invoice_rate 根与 invoice_rate_item 成员。其余聚合职责不变；这些是 D5 基于字段对候选模型的细化，不覆盖 D4 原始评审记录。

## 4. 实例关系验证 P

以下均为构造例，不是生产数据；金额只验证关系不等于确认税额／舍入政策。登记 R101 可开 60、R102 可开 40，首次合票申请 A201 金额 100。内部 id、登记流水、申请流水和渠道号分开书写。

| 实例 | 关键取值 | 关联解释 |
| --- | --- | --- |
| R101／R102 | id=101/102，登记 applyFlowNo=10001/10002 | 两个独立 AG-01 根，登记项目各归自身 |
| A201 | id=201，申请 applyFlowNo=AP-201，applyBatchNo=9001 | 一个 AG-02 根；关系 L301/L302 分别引用 R101/R102；票项属于 A201 |
| B401 | orderNo=AP-201，invoiceKind=BLUE，invoiceId=CH-B401 | 一个 AG-03 事实；BC-03 另保存自身采集记录及渠道请求映射 |
| RE501 | 原申请 AP-201、原票 B401；过程身份 RE501 为候选 | 一个 AG-04 根；等待该原票的冲红事实 |
| RED402 | kind=RED，关联原蓝票 B401；映射回 AP-201 | 另一个实际票据身份；不能覆盖 B401 内容 |
| A202 | id=202，applyFlowNo=AP-202，originApplyFlowNo=AP-201 | 新的 AG-02 根；由 RE501 承接，重新关联登记 R101/R102 |
| B403 | orderNo=AP-202，invoiceKind=BLUE | 后续申请最终形成的新蓝票，与原蓝票和红票都不同 |

```mermaid
flowchart LR
    R101[登记 R101 金额60] --> L301[关联 L301]
    R102[登记 R102 金额40] --> L302[关联 L302]
    L301 --> A201[原申请 A201 金额100]
    L302 --> A201
    A201 --> B401[原蓝票 B401]
    A201 --> RE501[重开请求 RE501]
    B401 --> RED402[红票 RED402]
    RED402 -->|确认事实| RE501
    RE501 -->|只承接一次| A202[新申请 A202]
    A202 --> B403[新蓝票 B403]
    R101 -. 新关系与当前处理归属 .-> A202
    R102 -. 新关系与当前处理归属 .-> A202
```

重放 RED402 时应读取 RE501 已关联 A202，不再创建 A203，也不将 R101/R102 的新处理重置为未开票。若 A202 创建失败，保留 RED402 和“待承接”过程，再恢复同一 RE501。驳回修改重审的另一路径不存在 B401／RED402：保留原驳回决定，用新申请或新审核轮次承接，不能强制经过冲红。

## 5. 表映射 ER 候选

表名来自源码。属性以 Java 字段名表示待核验的物理列映射，id 的 PK 标记表示 ORM 主键声明；其他关联线为业务 ID／流水关联，不表示已经建立数据库 FK。多重性是经过身份归一后的目标关系；现库是否有孤儿、重复和历史异常数据需另行检查。完整字段见字典，图只保留关联所需字段。

### 5.1 核心办理与交付关联

```mermaid
erDiagram
    order_apply_record {
        Long id PK
        Long applyFlowNo
        String tradeFlowNo
        BigDecimal makeOutAmount
        MakeOutStatus makeOutStatus
    }
    order_apply_invoice_item {
        Long id PK
        Long orderApplyRecordId
        Long applyFlowNo
        BigDecimal amount
    }
    invoice_record {
        Long id PK
        String applyFlowNo
        Long applyBatchNo
        String originApplyFlowNo
        AuditStatus auditStatus
        InvoiceStatus invoiceStatus
    }
    invoice_record_item {
        Long id PK
        Long invoiceRecordId
        String applyFlowNo
        BigDecimal amount
    }
    invoice_order_rel {
        Long id PK
        Long invoiceRecordId
        Long orderApplyId
        String invoiceApplyFlowNo
        Long orderApplyFlowNo
    }
    invoice_audit_record {
        Long id PK
        Long invoiceRecordId
        String applyFlowNo
        String reason
    }
    invoice_result {
        Long id PK
        String applyFlowNo
        BizType bizType
        BitFlag resultFlag
    }
    invoice_change_record {
        Long id PK
        String orderNo
        String invoiceId
        InvoiceKind invoiceKind
    }
    invoice_reopen_record {
        Long id PK
        String applyFlowNo
        String requestJson
    }
    invoice_express_record {
        Long id PK
        Long invoiceRecordId
        String expressOrderNo
    }
    order_apply_record ||--o{ order_apply_invoice_item : "orderApplyRecordId"
    order_apply_record ||--o{ invoice_order_rel : "orderApplyId"
    invoice_record ||--o{ invoice_order_rel : "invoiceRecordId"
    invoice_record ||--o{ invoice_record_item : "invoiceRecordId"
    invoice_record ||--o{ invoice_audit_record : "invoiceRecordId"
    invoice_record ||..o{ invoice_result : "applyFlowNo"
    invoice_record ||..o{ invoice_change_record : "applyFlowNo to orderNo"
    invoice_record ||..o{ invoice_reopen_record : "original applyFlowNo"
    invoice_record ||--o{ invoice_express_record : "invoiceRecordId"
    invoice_record o|..o{ invoice_record : "originApplyFlowNo"
```

order_apply_change_record 只有 String applyFlowNo，缺少能可靠表达变更内容和归属的证据，故不强行画入 Long 登记流水关联。invoice_audit_record 的决定／轮次、invoice_reopen_record 的后续申请关系、红票原蓝票引用均是后文补充候选，未伪装成已有列。

### 5.2 配置与渠道存储

```mermaid
erDiagram
    invoice_rate {
        Long id PK
        String ouCode
        String tradeTypeCode
    }
    invoice_rate_item {
        Long id PK
        Long invoiceRateId
        String goodsCode
        BigDecimal taxRate
    }
    corp_subject {
        Long id PK
        String ouCode
        String organizationCode
    }
    trade_subject_router {
        Long id PK
        String ouCode
        String invoiceOuCode
        String tradeTypeCode
    }
    user_invoice_router {
        Long id PK
        String accountTypeCode
        String account
        String ouCode
    }
    invoice_apply_record {
        Long id PK
        String orderNo
        String organizationCode
        DownloadStatus downloadStatus
    }
    invoice_info {
        Long id PK
        String orderNo
        String invoiceId
        String invoiceKind
    }
    log_record {
        Long id PK
        String orderNo
        String methodName
        String responseParam
    }
    email_record {
        Long id PK
        String applyFlowNo
        String sendFlowNo
        SendStatusEnum sendStatus
    }
    invoice_rate ||--o{ invoice_rate_item : "invoiceRateId"
    corp_subject ||..o{ trade_subject_router : "ouCode to invoiceOuCode"
    corp_subject o|..o{ user_invoice_router : "candidate subject scope"
    invoice_apply_record }o..o{ invoice_info : "orderNo mapping to verify"
    invoice_apply_record }o..o{ log_record : "orderNo and operation"
```

这里不把 invoice_apply_record.orderNo 画成已知唯一请求键：当前没有操作类型和完整请求身份，多轮日志／红蓝处理能否复用该号需核查。目标补足请求身份后，应以请求 ID 关联尝试及结果，而不是用多对多模糊匹配继续处理。

corp_subject 的 ouCode 范围和路由目标唯一性未验证；图中主体关系是选择语义，不能直接执行外键迁移。email_record 经 applyFlowNo 对中心申请做跨边界关联，未画跨数据库 FK。email_config 的账号列表通过转换器保存；其余字典、参考和历史表见全量字典，不额外画出无证据的关联线。

## 6. 状态、值对象与字段约束

| 持久字段／枚举 O | 当前源码码值 | D5 约束 |
| --- | --- | --- |
| OrderApplyRecord.makeOutStatus | NOT_MAKE_OUT=1，MAKING=2，HAS_MAKE_OUT=3，REMAKING=4，FAILURE=5 | 分别为未开、开票中、已开、重开中、失败；不能代表全部申请历史 |
| InvoiceRecord.invoiceStatus | WAITING=1、COMPLETE=2、MAKING_RED=3、DISCARD=4、MAKE_OUT_FAIL=5、DISCARD_FAIL=6、CANCEL=7、REJECT=8 | REJECT 为历史作废用途，不与审核拒绝混为一列；晚到结果须校验请求和轮次 |
| InvoiceRecord.auditStatus | UNDER_REVIEW=1、REVIEW_PASS=2、REVIEW_REJECT=3 | 免人工审核的当前实现也用 PASS；不能据此称其经过人工审核 |
| InvoiceRecord.invoiceStyle | REAL=1、PREVIEW=2、RE_OPEN=3 | 预览记录不能仅凭存在就占用正式额度或提交渠道 |
| InvoiceType | SPECIAL_INVOICE=0、PLAIN_INVOICE=2、ELECTRONIC_INVOICE=51 | 不把内外部数字码改成列表序号 |
| InvoiceKind | BLUE_TICKET=0、RED_TICKET=1 | 数字、字符串和 converter 的边界各自验证；红票需关联原票 |
| InvoiceResult.bizType | MAKE_INVOICE=1、DISCARD=2 | 表示开票／冲红结果类别，不等于已成功；另读 resultFlag |
| 第三方 downloadStatus／sendStatus | 由 API 枚举及各 converter 决定，当前字典记录转换器 | 未核实的码值继续 U，不创建假码补齐；结果获取、投递、邮件结果不可共用一个状态 |

字段字典保存转换器名称。完整码值不能只靠注释推导；目标 converter 对 null、未知码和旧值应有明确错误语义。当前 InvoiceStatusConverter 对未知码返回 null，写入时调用 getCode；是否会遇到空值需实际数据和接口验证，不以 getter 不报错认定合法。

| 值对象 | 当前字段承载 | 设计约束 P |
| --- | --- | --- |
| VAL-01 购方快照 | invoice_record.customerName／customerTaxNo／customerAddress／customerPhone／customerOpenBank／customerAccount | 按票种校验受约束替换；重审允许修改哪些字段仍 U |
| VAL-02 销方快照 | invoice_record.name／taxNo／addressPhone／bankAccount／organizationCode／ouCode | 创建时确定使用依据，历史不随 corp_subject 改写 |
| VAL-03 金额组成 | order_apply_record.makeOutAmount／unMakeOutAmount／makeOutList／unMakeOutList，票项 amount，申请 invoiceAmount | 使用精确数值；渠道 invoice_info.totalAmount／tax 为 String，必须按协议解析并校验，不能直接字符串比较 |
| VAL-04 商品税务 | 登记项目／申请票项的 goodsCode、rateCategoryCode、taxRate、taxCategory 等 | 票项保留实际采用值；配置更新不触发历史票项的重新算税 |
| VAL-05 联系地址 | invoice_express_record.receiver／receiverPhone／receiverAddress 等 | 维护业务值及历史，不把地址作为聚合根；寄出和更正权限分别检查 |
| VAL-06 原因／操作上下文 | 审核、重开、邮寄及审计记录 | 操作者来自可信上下文，客户端 operateUser 字符串只作输入不能决定身份 |
| VAL-07 策略参数 | 当前字典／配置及 requestJson 中部分资料 | 业务重开次数与自动重试次数分开；确认后按目标对象持久计数，不能动态改配置就清零历史尝试 |

PayItemListConverter 当前反编译文本中 Type 初始化不完整，不能据此断定原字节码也缺失；此处只确认字段以转换器及 text 声明保存。后续编码应在真实版本验证 JSON 往返、空集合及旧数据兼容。EmailAccountListConverter 的账号集合是服务配置，不把实际凭据复制进设计案例或消息。

## 7. 索引、唯一性和关系约束候选

以下为 P，不是已发现的数据库索引；字段使用 Java 名，映射实际列后再产生迁移。创建唯一约束前应检查重复、空值、失效历史和字符串比较规则，不能直接在旧库执行。

| 建议 | 表及目标键／查询 | 约束及理由 |
| --- | --- | --- |
| IDX-01 | order_apply_record 的来源复合键 | 按确认后的 bizSystemCode＋tradeTypeCode＋tradeFlowNo 及必要范围作唯一约束；不以 findByTradeFlowNo 方法存在证明全局唯一 |
| IDX-02 | order_apply_record.applyFlowNo；invoice_record.applyFlowNo | 分别候选唯一，类型各异；若含失效历史需先明确是否允许流水复用 |
| IDX-03 | order_apply_invoice_item.orderApplyRecordId；invoice_record_item.invoiceRecordId | 普通关联索引，支持定向取项和汇总；商品行唯一性不能只用 goodsCode，重复商品行／税率组合政策 U |
| IDX-04 | invoice_order_rel.invoiceRecordId、orderApplyId | 分别用于申请找登记和登记找历史申请；同申请同登记是否只能一条关系需业务语义确认后加唯一键，不能限制一个登记的全部历史只有一行 |
| IDX-05 | invoice_record 的 applyBatchNo＋indexNo＋organizationCode | 候选定位键，对应现有 Repository；是否唯一需样本和生成规则补证；消费还需逐票资格过滤 |
| IDX-06 | invoice_audit_record.invoiceRecordId＋审核轮次／动作请求键 | 轮次、决定、请求身份补足后作动作去重；查询按申请及发生序查看，不以时间戳唯一 |
| IDX-07 | invoice_change_record 的渠道范围＋稳定票据身份 | 优先使用经渠道证明稳定的 invoiceId；不稳定时需主体、票种、代码、号码等确认组合；不能对可空 invoiceNo 单列全局唯一 |
| IDX-08 | invoice_reopen_record 的请求身份；invoice_record.originApplyFlowNo | 前者候选唯一，后者为追溯普通索引。不要对 originApplyFlowNo 一律加唯一键而禁止一对多历史／拆票 |
| IDX-09 | invoice_apply_record 的规范请求身份与待处理条件 | 补操作类型和请求身份后去重；下载候选可用 downloadStatus＋validStatus＋调度时间，但新增时间字段见缺口，不能只全表扫描日志 |
| IDX-10 | invoice_rate_item.invoiceRateId；配置适用范围 | 保护 AG-07 根／成员归属；商品唯一维度、版本／生效重叠规则确认后再定，不默认全局 goodsCode 唯一 |
| IDX-11 | email_record.sendFlowNo／逻辑发送请求键；invoice_express_record.invoiceRecordId | sendFlowNo 是否每次请求稳定先核对；重发允许新尝试。邮寄关联用于历史查询，不默认一生只能一条记录 |
| IDX-12 | 可靠投递及消费去重记录 | 投递 eventId 唯一；消费按 consumerId＋eventId 唯一；扫描 deliveryState＋nextAttemptAt。为本轮新增候选机制的约束，不是现表已存在索引 |

同库关联完整性可由 FK 或受控写入加校验实现；是否启用物理 FK 取决于现库约束、归档和迁移安排。跨服务／跨库不建立物理 FK。保留技术主键不等于业务唯一性已经成立，根的 @Version 也不替代来源去重键。

## 8. 最小补充信息及持久化候选

只补实现已明确一致性责任所必需的信息。下面是候选字段语义和类型，不是批准后的 Java 属性或 DDL。String 长度、枚举存储码、时间存储单位需随目标数据库及协议定稿；没有把未决政策填成默认值。

| 缺口 | 现状与候选字段／位置 P | 类型、可空、初值及约束 P |
| --- | --- | --- |
| GAP-01 动作身份 | 创建申请、审核、重开、发送各有稳定 operationId／requestKey 与 payloadDigest；可放对应根／动作记录或专用幂等记录 | String；新动作必有，旧数据迁移可先空；唯一范围含动作种类及调用方；初值由可信入口生成／接受并绑定，同键不同载荷须冲突 |
| GAP-02 当前处理／占用 | 登记根 processGeneration；invoice_order_rel 的 allocationState，必要时 allocatedAmount；历史关系不删除 | generation 为 Long，分配状态为显式枚举；新登记初始代次可为 0，迁移值需重建；金额 BigDecimal 仅在部分分配获确认后引入，不擅设精度或默认全额 |
| GAP-03 审核决定 | invoice_audit_record 增 decision、decisionRequestKey；若同申请复用多轮，再在申请和历史增 reviewRound | 决定为明确业务码，新记录非空；同申请／轮次／请求去重；旧决定无法可靠反推时标未知，不根据 reason 是否为空猜通过 |
| GAP-04 原新承接 | invoice_reopen_record 增 reopenRequestId、processState、原票标识、nextAttemptAt；后续申请以 reopenRequestId＋stepKey／票序关联 | 请求 String 非空唯一，状态创建时为待处理候选；后续关联允许等待期为空，成功后不可无故清除；拆票用关联集合，不能仅一个 nextId 覆盖多票 |
| GAP-05 票据／结果身份 | 实际票据增加原蓝票引用或经验证的关联键；invoice_result 记录来源事件／请求及处理代次 | 原票引用仅红票要求，蓝票为空；事件键 String、代次 Long；逻辑唯一性在与结果状态相同事务保护，迁移未知关联先核查 |
| GAP-06 渠道请求全过程 | AG-10 增规范请求 ID、operationType、requestState、目标申请、尝试次数、lastError、nextAttemptAt、外部关联和结果交付进度 | ID／目标／操作新请求非空；创建状态为已记录意图，attemptCount 候选从 0；响应和完成时间可空；受理、拒绝、未知分别表达，不复用 downloadStatus |
| GAP-07 交付和恢复 | 邮件准备前创建本次尝试或等效意图；记录 prepare／send／unknown／result 阶段；各负责根保存 retryCount、policyVersion／resolvedLimit、manualClaim 及处置历史的必要事实 | 不能随意复用现有 sendStatus 码；新尝试次数从 0，接管人可空；次数／间隔配置未确认，不能写默认 2 或 3；敏感账号凭据不进事件 |
| GAP-08 可靠投递／去重 | 关键跨进程协作采用持久 delivery 记录；消费者保留处理身份或等价领域去重事实 | eventId、producer、destination、eventType、schemaVersion、payload、deliveryState、attemptCount、nextAttemptAt、createdAt；新记录非空字段及唯一性由 IDX-12 保护；投递中初值为待投递候选 |

GAP-04 可优先扩展现有重开记录；GAP-06 需评估扩展 invoice_apply_record 还是另设请求意图记录，不能强行把仅受理后创建的旧对象当成请求前就存在。GAP-08 是技术可靠性记录，不创建新业务聚合容器，也不改变实体直接映射表的约定。

若坚持不补任何可持久化信息，不能承诺重复红票不会重复生成新申请、关键消息不会静默丢失或失败必能人工承接；编码前必须选择能支撑这些要求的具体表示。新增状态和值只在确认后分配数据库码。

## 9. 按行为实现映射与按需读取

入口名称为职责建议，不是已经生成的接口。锁、定向查询和事务位于实际受 Spring 代理的调用入口，避免自调用失效；写入失败、唯一冲突或乐观冲突不能被辅助保存方法吞掉。

| 映射／行为 | 入口及所需读取 | 写集合／事务 | 并发与错误语义 |
| --- | --- | --- | --- |
| IM-01：BEH-01、BEH-02 | 配置领域服务；读适用范围、主体、当前配置及必要成员 | AG-05—AG-08 各自维护；主子配置同根事务 | 配置根版本及适用规则冲突检查；不重写历史申请 |
| IM-02：BEH-03、BEH-28 | 登记服务／来源 ACL；读来源键、规则、所需支付项与商品，不读完整上游订单对象图 | AG-01 根和项目；TX-01 | 来源唯一键＋根版本／锁；同步旧版本不覆盖较新归属，冲突策略 U |
| IM-03：BEH-04、BEH-26、BEH-27 | 查询／导出服务；按身份范围定向投影，展示核心状态及各交付维度 | 只读，不制造事件 | 详情／导出复用对象范围，ES 延迟不得授权越权，也不能以索引进度替代写入守卫 |
| IM-04：BEH-05 | 预览服务；读所选登记、规则及必要项，形成拟票 | 当前可有预览记录；不提交渠道 | 预览持久化／保留与占用政策 U；不能绕过正式提交重新校验 |
| IM-05：BEH-06、BEH-10、BEH-20 | 申请协调入口；先定位全部登记并按稳定顺序保护，再读必要金额汇总、票项和来源历史 | AG-01、AG-02；来源关联，必要邮寄准备；TX-02 | 对全部相交登记形成共同竞争。部分额度分配、拆票工作单元 U；相同请求按 GAP-01 返回既有结果或载荷冲突 |
| IM-06：BEH-07、BEH-08、BEH-09 | 审核领域服务；读目标申请、审核轮次、必要摘要、对象权限；驳回需登记关系时再加载 | 申请状态、决定、所需登记变化；TX-03；合格目标的投递意图 | 对根版本竞争；批量结果按目标分别追踪，整体原子性 U；本轮已驳回不能直接调用通过当作修改重审 |
| IM-07：BEH-11、BEH-12 | 渠道入口；请求身份、合格申请快照、关联与渠道协议；消费前复核目标 | AG-10 意图／受理／核查／回收分步 TX-07 | 本地事务不跨远程调用持锁；未知结果先查证。下载与交付各有状态 |
| IM-08：BEH-13 | 结果承接服务；读来源身份、已有票据、目标申请及全部相关登记的有效分配摘要 | AG-03、AG-02、AG-01 和去重事实；TX-04 | 按事实身份去重，按处理代次防旧结果覆盖；汇总拆票结果，不无条件整单完成 |
| IM-09：BEH-14、BEH-21、BEH-22 | 重开服务与红票承接；读原票、原申请、重开请求、后续关联、当前登记归属 | TX-05 保留事实；TX-06 建新申请并转移归属 | 请求／步骤唯一＋相关根竞争；外部冲红成功不能因本地失败变回未冲红 |
| IM-10：BEH-19 | 取消协调入口；目标资格、请求映射、渠道现状及当前处理版本 | 本地固定意图、外部核查、受控结果承接分步 | 取消准入 U，不能实现全面允许；提交／取消／结果竞争用同申请守卫 |
| IM-11：BEH-15、BEH-16、BEH-17、BEH-18 | 交付服务；读票据关联、文件、必要收件资料及本次尝试 | AG-11／AG-12 的本次写入；TX-08 | 准备失败、结果未知与明确失败分开；用户重发是新动作，同次请求重试不是另一次用户重发 |
| IM-12：BEH-23、BEH-24、BEH-25 | 各原责任服务；读请求事实、尝试、限额依据及人工接管 | 原根的恢复进度、尝试、接管／处置历史 | 自动任务与人工按版本竞争／接管标记互斥；达到待定上限停止自动重试；未知外部事实不盲重发 |
| IM-13：BEH-29、BEH-30 | 用户方式配置服务；读范围、配置版本、决定和有效性 | AG-09 配置及所需历史 | CF-04 生效政策未决，不能直接复用票据审核流程或权限 |

根内必要成员写入必须触发根级竞争。可选择根 PESSIMISTIC_WRITE 并统一锁顺序，或每个受影响根参与乐观版本竞争；不能仅因为成员各有 @Version 就称总额已受保护。实现时必须通过目标 JPA Provider 验证实际 SQL、事务回滚及锁行为。汇总读取应在相同受保护的业务范围完成，不能先缓存 SUM 再无条件写入。

已有 BaseRepository 支持 JpaRepository、Specification 和 QueryDSL。可沿真实 Q 类做定向查询，金额用精确汇总，按目标 ID 集合一次定位；不得假设基类已实现上述锁查询。需要根版本参与时由业务入口显式更新／加锁，不把“调用 save 未报错”当作已竞争证据。

领域服务可继续使用实体方法表达状态迁移；成员 Repository 属于内部持久化机制。强一致的同步后续在同事务执行并传播异常；跨服务副作用通过下一节的契约推进。通用 Updater 不应开放状态、轮次、占用和票据身份等受保护字段供任意接口修改。

### 9.1 业务设计模式的实现位置

登记的 FilterChainPipeline、开票主体选择器等是已有模式线索：可将支付可开校验、商品税务和主体路由作为有明确先后与失败原因的规则链；不同渠道协议用策略／适配器；状态允许行为用明确守卫。模式不改变聚合写入责任，责任链不应隐藏事务、吞掉失败或让“无匹配”变成默认成功。金额组合顺序与舍入未知时，不直接照搬装饰器叠加。

## 10. 事件契约、可靠投递及恢复

### 10.1 本期可靠性方案候选 P

关键跨进程命令／事实建议采用“本地业务事务＋持久投递记录，后台发送现有 MQ；消费者业务写入＋处理身份去重在同一事务”的方案。理由是现有同步 producer.send、Guava AsyncEventBus 和 catch 后确认消息不足以证明可靠闭环；现有 MQ 事务消息支持及运维条件尚未验证。无需更换 MQ，也不要求每个查询／本地事件都写投递表。

该方案即 outbox 思路；GAP-08 列出最小信息，不提前建立表或框架封装。若之后确认现有事务消息更适合，可以替换投递机制，但保留事件身份、消费者去重和可恢复证据。消息至少一次可达是目标，不能宣称外部业务“恰好执行一次”。

1. 生产者在 TX-02／TX-03 等本地事务中保存业务变化和投递意图；任一失败则不报告业务操作成功。内存本地事件只能唤醒发送器，恢复扫描仍依据持久记录。
2. 发送器短事务领取到期记录，事务外发送，另行记录 broker 受理／失败。发送成功但记账失败可能再次发送，因此 eventId 保持不变；发送租约和扫描恢复参数待运行能力核对。
3. 消费者先验证来源与契约，在业务事务内以 consumerId＋eventId 争用唯一处理身份，并承接领域动作；异常回滚，不先标成功。提交成功后才确认消息；提交后确认失败允许重放并返回已处理结果。
4. 去重消息仍不能阻止两个不同 eventId 表达同一个业务结果，因此还需 INV-14 的领域身份校验及 IDX-07。重开承接依赖 reopenRequestId＋stepKey，而不是仅依赖 MQ 消息 ID。
5. 永久无效消息只有在可靠记录拒绝原因和后续处理责任后才可终结／确认；暂时失败按机制重试。未知结果需先核查，不以无限重发替代恢复。具体死信设施、保留周期及次数仍 U。

Broker 接收、中心完成业务处理、订单系统已承接是三个确认点。投递表的“已发送”仅表示所定义的发送确认，不能作为下游已办结；下游承接需处理回执或可核查的业务结果。消费确认粒度与业务处理事务一致，不让一个批次的部分失败被统一确认丢弃。

### 10.2 业务消息与事实契约 P

所有契约共同包含：eventId／commandId、schemaVersion、producer、目标身份、correlationId、causationId 或来源请求、必要处理代次和发生时间。时间只作追踪，不能单独判定先后；版本按同一主体作用域比较。载荷采用不可变 DTO 或已序列化快照，不携带托管实体／懒加载对象。实际字段名、兼容策略与旧协议适配在编码前核验。

| 契约 | 生产者 → 消费者 | 目标／最小业务载荷 | 事务与失败责任 |
| --- | --- | --- | --- |
| EC-01 提交开票命令 | BC-02 → BC-03 | 明确申请 ID／流水、业务请求身份、处理代次、合格票项及销方等所需快照；批次只作追踪 | 业务资格与意图同事务；消费逐票校验目标，稳定请求号对接渠道；未知结果进入 AG-10 核查 |
| EC-02 请求冲红命令 | BC-02 → BC-03 | reopenRequestId、原申请及蓝票身份、原因、关联请求及必要资料 | 保存重开过程和意图；同一原请求重试不能生成无法对应的新请求；准入和外部幂等能力 U |
| EC-03 渠道结果事实 | BC-03 → BC-02 | 规范请求身份、原始渠道关联、票据身份及红蓝、受理／成功／失败／未知分类、必要结果数据 | 采集结果与投递意图同本地事务；中心按 TX-04／TX-05 承接；无法关联／矛盾结果可靠暂存核查 |
| EC-04 办理结果通知 | BC-02 → 外部订单／读侧 | 登记身份、申请身份、处理代次、明确结果及票据关联；不能只发送含混“完成” | 唯一通知责任入口；ES、旧库和上游各自幂等及恢复。保留旧 invoice_relust_tag 的适配，未经契约变更不悄悄更名 |
| EC-05 请求交付与交付结果 | BC-02 → BC-04；结果由 BC-04 提供 | 实际票据／申请身份、逻辑发送请求键、必要接收信息、文件关联；结果含本次尝试身份和阶段 | 票据事实与发送结果分开；准备失败可追踪；SMTP 或文件服务结果未知时不能伪造成功或直接回滚出票 |

EC-01—EC-05 按业务契约归组，可由多种具体消息实现，不要求五个新 Java 类。现有 Spring 审核事实和渠道命令的契约职责不同；内部同步事件可以继续存在，不把所有业务代码搬入 Event 对象。

```mermaid
sequenceDiagram
    participant A as 申请事务入口
    participant DB as 业务库与投递记录
    participant P as 后台发送器
    participant MQ as 现有消息设施
    participant C as 结果消费者
    participant CD as 消费端业务库
    A->>DB: 同事务保存合格状态和投递意图
    DB-->>A: 本地提交成功
    P->>DB: 领取待发送记录
    P->>MQ: 发送稳定 eventId
    MQ-->>P: Broker 受理
    P->>DB: 记录发送结果
    Note over P,MQ: 记账失败允许重发同一事件
    MQ->>C: 可重复到达
    C->>CD: 同事务去重与业务承接
    CD-->>C: 提交成功
    C-->>MQ: 确认消费
    Note over C,CD: 失败回滚并交回重试，不先确认成功
```

图只描述本地数据库到 MQ 再到另一端数据库的可靠协作。渠道实际开票、文件上传和邮件发送仍是事务外动作，需要各自稳定请求身份或结果核查，不能把这张图理解为包含外部系统的全局事务。

### 10.3 恢复责任与闭环

| 故障类别 | 发现依据与恢复入口 P | 禁止的误判 |
| --- | --- | --- |
| 业务提交成功、消息未发出 | 持久投递记录扫描，同 eventId 重投；生产者负责 | 内存监听已执行就认为可靠交付 |
| 外部请求超时／未响应 | AG-10 记录原请求及未知状态，按原请求身份查询；核查能力不足时转人工 | 无响应等于明确失败、可无限新建请求重发 |
| 明确渠道业务失败 | 保留错误分类，按已确认允许类别重试；不可恢复错误交人工 | responseParam 非空就不再需要恢复出口 |
| 下载成功、回传失败 | 采集事实与投递记录独立于 downloadStatus，恢复 EC-03 交付 | 已下载即中心已完成 |
| 原票冲红成功、新申请未建立 | GAP-04 的待承接请求，恢复同一 TX-06 步骤 | 把原票改回未冲红；再到渠道重复冲红 |
| 邮件准备／发送异常 | 本次尝试及阶段可查；准备失败安全重试，发送未知先核查 | 没有结果记录就等同未发送 |
| 达自动上限／人工接管 | 记录已解析的策略、次数、原因和接管事实；后续动作仍经原领域服务 | 用“最多重开 2 次”作为自动重试上限；人工直接改所有状态 |

人工的角色、允许动作及处置终结语义仍 U。可以先定义所需持久事实和受控入口，但不能生成已授权的“强制成功／强制释放”等接口。重试次数、间隔和接管 SLA 不在本轮编造。

## 11. 数据设计验证与迁移前提

以下是后续应执行的验证用例，本轮仅做静态设计走查。没有向现库执行 SQL，也没有连接 MQ 或 SMTP。

| 检查 | 所需验证与可判定结果 |
| --- | --- |
| D5V-01 字段与模型对应 | 30 个显式表、291 自身字段无漏项；图中已有字段确实存在；继承字段另计，建议字段单列 |
| D5V-02 金额／JSON 往返 | 使用确认的金额边界、税率、空集合及历史 JSON 验证写读一致；精度和规则未确认前不能声称守恒通过 |
| D5V-03 成员失败回滚 | TX-01／TX-02／TX-03 中后续成员或同步监听失败，根、成员及投递意图整体回滚，不被 Optional 空值掩盖 |
| D5V-04 重叠集合并发 | R1/R2 与 R2/R3 同时申请，只按被保护额度形成合法结果；同时审核通过／驳回只承接允许的一次决定 |
| D5V-05 结果重放／乱序 | 同 eventId 及不同 eventId 的同票据结果重复到达不重复写事实或建新申请；旧红票不能释放新处理占用 |
| D5V-06 投递故障窗口 | 本地提交后进程退出、发出后记账前退出、消费提交后确认前退出均可恢复，且业务副作用受去重保护 |
| D5V-07 原新过程失败 | TX-05 完成后 TX-06 失败，原票事实保留、请求仍可承接，同一请求不重复建票；审计可追踪各阶段 |
| D5V-08 权限与人工恢复 | 有功能权限但无对象范围时不能读取／修改／导出；自动任务与人工抢占按规则竞争，不能越过原服务守卫 |

迁移顺序建议：先核验 DDL 与存量重复／孤儿／状态组合，补可空关联及过程字段并回填可确认事实，再部署同时读写新旧协议的兼容逻辑，最后启用验证过的唯一约束和必填要求。无法反推的历史审核决定和请求代次保留“未知／历史来源”依据，不能批量伪造。具体迁移脚本、数据量与回滚窗口须在选定切片和数据库后形成，不在本轮执行。

## 12. D5 评审与 D6 交接

本轮可评审的方案是：沿用现有实体，明确字段与身份；以根级并发控制保护按需读写；扩展重开／请求过程所缺信息；关键 MQ 协作采用持久投递和消费去重候选。D4 的 AG-07 主子结构和渠道／邮件操作粒度已据现有字段细化。

以下仍阻塞依赖它们的最终编码：金额／分配及拆票政策、取消与驳回释放条件、批量部分成功、配置生效冲突、实际对象范围、重试数值及人工动作、渠道幂等／查询能力、真实 DDL 和事务数据源。它们没有阻塞本轮数据设计候选，也不需要用户重复回答已知未知的事项。

下一阶段 D6 将按“需求—规则—行为—模型—数据—验收”复核一致性，区分可实现切片和仍被阻塞的分支，并形成给 gx-ddd-coding 的交接包。D5 的建议字段、索引和可靠性方案在确认前不变成生产迁移或业务代码。

静态检查及证据指纹见 [d5-integrity.json](d5-integrity.json)；试用结论见 [D5 评审记录](d5-review.md)。静态通过不证明业务规则已确认、Mermaid 已渲染或 Java／数据库／MQ 运行通过。
