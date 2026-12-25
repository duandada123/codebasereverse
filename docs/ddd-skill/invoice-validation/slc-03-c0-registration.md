# SLC-03 C0 交易登记实现映射

2026-11-06，用户继续进入登记、预览、申请和重审切片的 C0。本轮先处理交易登记。首个隔离实现验证授权来源提供的交易能否形成可追踪的登记及可开项目，并在重复、并发及成员保存失败时保持一致。[红票交接](slc-02-red-c2-acceptance.md)

需求对应 UC-02、SC02-01、SC02-02、BR-05、BR-11、BR-12 和 BR-18。设计对应 BEH-03、AG-01、INV-01、INV-16、TX-01 与 IM-02。预览持久化、正式占用、拆合票和修改重审留在 SLC-03 的后续子切片。[用例规约](requirements.md) [事务边界](contexts-and-aggregates.md) [实现设计](data-and-implementation.md)

## 1. 旧实现证据与金额口径

| 观察 | C0 处理 |
| --- | --- |
| 旧登记包含 bizSystemCode、tradeTypeCode、tradeFlowNo，判重查询用 tradeFlowNo 与 tradeTypeCode | 保留字段语义。隔离验证候选采用来源、交易类型和交易流水复合身份，跨来源同号的真实语义待确认 |
| 按交易类型查询支付配置，以 makeOutFlag 将支付项划入两组并精确求和。空支付列表或支付类型未配置会失败 | 在已归一的正额支付场景验证分类、加总和拒绝。规则版本由显式快照提供 |
| 可开支付项按 goodsCode 汇总，监听器查询商品税率配置并尝试默认组织回退 | 持久项目按商品归属，记录采用的税率及税收分类。验证配置明确给定，默认组织回退仍需实际契约 |
| 登记 init 设置 VALID、NOT_MAKE_OUT 和 applyFlowNo，发布创建事件形成项目。上层保存后再尝试 ES 投影 | 将根和项目放在明确的 TX-01 内。登记与已有申请的归属分开初始化 |

相关证据见 [分类计算及判重](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/facade/FacadeServiceImpl.java:86)、[旧判重入口](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/facade/FacadeServiceImpl.java:175)、[登记与销方路由](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/domainservice/OrderApplyRecordDomainService.java:96)、[登记初始化](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/OrderApplyRecord.java:157)及 [项目生成](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/event/OrderApplyRecordEventProcessor.java:44)。

BR-21 是原型中的交易额、不可开项和未开票退补口径。旧代码 BR-05 汇总的是输入支付项。两条路径的输入转换与舍入仍属于 CF-03。首切片只验明确、同币种的正额支付组成，无退补及优惠分摊，税率作为采用的配置快照。发票税额计算、金额精度政策及跨票分配等待业务依据。[CF-03 对照](reference-review.md)

## 2. 隔离合同

以下是供 C1 评审的候选合同。来源授权、稳定支付行引用、销方及配置在测试环境显式提供。

| 项目 | 候选内容 |
| --- | --- |
| 输入身份 | bizSystemCode 从可信来源授权取得。命令提供 tradeTypeCode、tradeFlowNo、交易组织、用户引用、交易时间、币种及支付明细。授权策略检查交易类型与组织范围 |
| 支付明细 | 同币种的已归一正额支付行，每行有稳定且在该交易内唯一的支付行引用、payTypeCode、goodsCode 和精确金额。前导零与大小写保留，支付顺序不影响重放 |
| 规则快照 | 由策略显式返回同一决策的支付可开标记、销方快照、可开商品税率及税收分类和版本。缺少决策、销方或可开商品规则时返回可区分错误 |
| 金额与项目 | 对两组支付项做精确十进制加法。可开项目按商品汇总，项目合计与根的可开金额一致。验证库用规范化十进制文本保持数值，实际列精度待 DDL 确认 |
| 无可开支付行 | 已识别且全部不可开的交易可登记并保留不可开组成。可开金额为零，项目集合为空，返回不可申请的金额条件 |
| 初始登记 | NOT_MAKE_OUT，activeInvoiceId 为空，processingGeneration 为 0 表示尚未分配代次，validStatus 为 VALID。正式申请的占用入口另行设计 |
| 成功返回 | 登记 ID、已保存的可开与不可开金额、初始或既有登记摘要。验证接口使用技术主键，旧 applyFlowNo 编号合同留待接入 |

复合来源键在数据库唯一。同键同规范化交易返回原登记及保存结果，重放时先做来源授权，再读取原有快照。支付行排序及十进制等值应归一。业务字段或支付组成发生变化时返回冲突，原登记、项目及占用保持原值。现有登记的退款调整和同步更新通过后续独立规则承接。

输入行的稳定引用及来源域的交易流水唯一性需要上游契约补证。隔离 fixture 明确提供它们。旧协议若缺少稳定行引用，需明确输入重复的业务含义后接入。

## 3. 事务与实现映射

继续使用 invoice-approval-pilot、Java 8、SZ JPA、Hibernate 与 H2。已核对当前 90 个构建和源码文件与红票 C1 归档一致，七份报告的 34 项测试通过。本轮沿用该构建基线。[验证工程](../../../validation/invoice-ddd-pilot/README.md) [基线证据](slc-02-red-c1-evidence/test-results.json)

| 计划位置 | 责任 |
| --- | --- |
| application/OrderRegistrationService.java、登记命令和结果 | 授权、规范化输入、判重、选用规则快照、提交根和项目、提交后返回 |
| security/OrderRegistrationAccessPolicy.java | 可信来源、交易类型与组织范围核对 |
| domain/apply/RegistrationRuleProvider.java 及必要的值对象 | 提供已确认的支付分类、销方与商品规则。聚合行为按规则分组和精确求和，验证配置由显式适配器提供 |
| domain/apply/OrderApplyRecord.java、OrderApplyRecordRepository.java | 增加初始登记状态、复合来源键、规范化交易、采用的配置及金额快照。保留现有已占用状态的测试构造路径 |
| domain/apply/OrderApplyInvoiceItem.java 及 Repository | 项目以 orderApplyRecordId 归属根，保存商品、金额与采用的税务属性。登记 ID 与商品的组合唯一 |
| 登记集成与并发测试 | 使用真实 Spring 事务、H2 和显式来源规则，检查回放、缺少配置、项目失败及竞争 |

输入校验和授权完成后先查复合键。首到路径获得适用的本地规则快照并产生项目，在 TX-01 内先保存根获得 ID，再写项目。用精确加总保护根与项目合计相容。项目保存失败使整个登记回滚，保留异常给调用方。ES 投影及提交后通知属于后续接入。

并发首到由数据库复合唯一约束决定胜者。失败事务回滚后新开事务读取既有登记，按规范化输入返回原结果或冲突。锁定范围针对同一来源键。日后的额度占用和登记更新由根版本参与竞争，初始登记无需为不存在的申请写入占用。

验证工程中已有结果测试从已占用登记开始。新增来源字段和初始归属映射时，需保证那些 fixture 仍能表示已有登记，完成守卫也要能处理空归属。历史登记的真实回填、非空约束与索引迁移在目标 schema 确认后设计。

## 4. C1 验证计划

| 检查 | 预期 |
| --- | --- |
| RG-01 首次登记 | 根为 NOT_MAKE_OUT、无申请归属，保存来源、金额、销方及采用的配置快照 |
| RG-02 支付组成 | 同商品的多条可开支付汇总成项目，不可开项计入另一组。两组和项目总额可从保存事实核对 |
| RG-03 规则缺口及来源 | 未授权、缺支付分类、缺销方、缺商品规则、重复行引用或无效金额均无部分写入 |
| RG-04 重放 | 支付顺序变化及十进制等值返回原登记。配置变更后同交易仍返回原快照 |
| RG-05 同键异载荷 | 修改支付、交易组织或其他有效业务字段产生冲突，原根和项目保持原值 |
| RG-06 跨来源同号 | 两个已授权来源在隔离复合键范围内各自登记，且作用域不可由命令冒用 |
| RG-07 零可开金额 | 全部为不可开支付时保留登记及组成，项目为空且可开金额为零 |
| RG-08 原子写入 | 在根写入后用数据库约束阻断成员写入，独立事务观察整笔登记回滚。移除故障后同一请求可登记 |
| RG-09 并发及回归 | 两事务争用来源键，同载荷共用一份登记，异载荷形成可区分冲突。现有 34 项审核及结果测试全部通过 |

当前交付 C0 实现映射。评审点为复合来源键、正额已归一支付组成、全不可开登记和无占用初态。编码 skill 的 C0 约定为“展示结果后等待确认”。[gx-ddd-coding](C:/Users/63059/.codex/skills/gx-ddd-coding/SKILL.md)
