# SLC-02 C0 红票事实确认与后续申请承接

2026-11-06，用户继续进入红票子切片 C0。隔离验证从已核实的原蓝票、已登记的重开请求和可信红票成功结果开始。先提交红票事实和待承接状态，再用独立事务建立一张后续申请并转移登记归属。第二步失败后可用同一请求恢复。[蓝票交接](slc-02-c2-blue-result-acceptance.md)

需求依据为 SC14-03、SC14-04、AC-07 和 AC-17。设计对应 BEH-14、BEH-22、INV-15、TX-05、TX-06、GAP-04、GAP-05 和 D5V-07。范围限定一张原蓝票、一次整票冲红、一张后续纸质专票和一笔登记。[需求](requirements.md) [边界设计](contexts-and-aggregates.md) [数据与实现](data-and-implementation.md)

## 1. 旧实现证据

| 代码观察 | 对本轮设计的影响 |
| --- | --- |
| 冲红请求监听器保存原申请流水、请求 JSON、原因及附件位置，再发送冲红请求 | 已有重开记录可作 AG-04 的来源。稳定请求 ID、原票身份、承接阶段和后续申请关联需要明确存储 |
| 红票结果监听先更新原申请，再按原申请流水取最新重开记录并调用 realDoReopen | 晚到结果需要和先前登记的具体请求绑定。按最新记录选请求存在错配窗口 |
| 下载任务的发送监听对红票订单号去掉首字符 | 这是旧适配观察。实际前缀及稳定请求引用仍需渠道契约验证 |
| realDoReopen 重跑申请规则并把登记置为 REMAKING，随后红票成功事件尝试执行 invoiceDiscard | 后者要求登记处于 HAS_MAKE_OUT 才能置回 NOT_MAKE_OUT。该调用顺序可能与后续申请进度冲突，需用明确事务和归属守卫承接 |

证据来自 [重开请求监听](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/event/InvoiceReopenEventProcessor.java:32)、[红票结果分支](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/HandleInvoiceResultListener.java:88)、[红票订单号转换](E:/work/gxzd/invoiceservices/gx-invoice-job/src/main/java/com/sgcc/ywzt/invoice/job/infrastructure/event/listener/AsyncEventListener.java:54)、[后续申请行为](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/domainservice/InvoiceRecordDomainService.java:144)、[成功事件处理](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/event/InvoiceResultEventProcessor.java:38)及 [登记守卫](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/OrderApplyRecord.java:208)。这些证据定位旧实现风险，运行影响仍需真实环境验证。

## 2. 隔离合同与身份

| 项目 | 候选合同 |
| --- | --- |
| 重开请求 | 预先登记 reopenRequestId、可信来源作用域、渠道冲红请求引用、原蓝票事实 ID、原申请 ID、登记 ID、原处理代次和已校验的后续申请资料 |
| 红票输入 | 从可信来源策略取得作用域，按冲红请求引用定位重开记录。载荷含渠道红票 ID、可验证的原票引用和票面事实。校验请求所指原票与已保存蓝票一致 |
| 票据身份 | 验证库用来源作用域＋票据种类＋渠道票据 ID 唯一识别事实。红票记录保留原蓝票事实 ID 及重开记录 ID。当前整票范围内，每个请求及每张原蓝票各至多承接一条红票成功事实 |
| 重送与冲突 | 相同红票身份、请求及规范化事实返回原事实与已承接状态。跨请求使用同一红票 ID、同请求换票、修改关键内容或原票不匹配进入待核查 |
| 后续申请 | 由同一请求的已校验资料建立一张新的纸质专票申请，保存原申请和重开记录 ID。后续申请流水在验证 fixture 预先提供并设唯一约束 |
| 待审与代次 | 新申请首轮 UNDER_REVIEW、WAITING。登记当前归属切换为新申请，处理代次按隔离模型递增。审核轮次独立于处理代次 |
| 授权 | 红票确认采用可信渠道来源策略及请求作用域。后续承接采用可信内部调用及请求范围校验，验证配置显式提供授权 |

本轮验证资料用预登记草案提供所需字段。实际修改边界、额度、票项、金额和税额按相应业务规则补证。旧票资料的合法复用、冲红金额校验、重开准入、冲红失败重试及人工处置分别留给对应切片。

## 3. 两个事务及恢复合同

| 事务 | 前置、读写与结果 |
| --- | --- |
| TX-05 红票确认 | 确认可信来源、已登记请求、原蓝票和原申请。原申请从 MAKING_RED 进入 DISCARD，插入红票事实，重开记录由 WAITING_RED 进入 RED_CONFIRMED_PENDING。三项写入同事务提交 |
| TX-06 后续承接 | 读取已确认红票、待承接请求、原申请及登记。登记仍归属原申请和原代次且处于 HAS_MAKE_OUT 时，创建新申请，转移登记归属与代次并设为 REMAKING，写回后续申请 ID，重开记录进入 FOLLOW_UP_CREATED。三项写入同事务提交 |

TX-05 返回红票已确认及当前承接阶段。已保存事实的精确重放优先返回原事实，即使后续申请已经形成。隔离合同的首到须匹配原请求和原申请冲红前态。若可信红票的归属关系异常，调用方得到待核查结果并保留输入。

TX-05 只更新原票、红票事实及重开过程。登记仍保留原申请归属，等待 TX-06。若登记已转到其他申请或代次，TX-06 返回归属冲突待核查并保留已确认事实和待承接状态。恢复入口按请求 ID 查待承接记录，由调用方按结果安排恢复或核查。

TX-06 失败时，新申请、登记转移和完成标记整体回滚。原申请 DISCARD 和红票事实仍可查。再次调用同一承接入口，成功后得到同一个后续申请 ID。恢复执行从已确认事实继续，外部冲红请求由既有事实与请求身份约束。

两事务均在独立代理入口提交结果后返回。用重开根及登记版本参与竞争，以票据、请求和后续申请的唯一约束兜底。并发失败后在新事务核对胜者，能识别已完成时返回相同 ID，尚无确定结果时交回重试。待承接状态由数据库保存，验证入口可按请求恢复。真实调度、次数及人工终结策略另行落实。

## 4. 计划修改位置

继续使用 invoice-approval-pilot 模块、Java 8、SZ JPA 和 H2。C0 已核对当前 80 个构建及源码文件与蓝票证据指纹，五份报告中的 23 项均通过。本轮采用该构建基线。[验证工程](../../../validation/invoice-ddd-pilot/README.md) [基线证据](slc-02-c1-evidence/test-results.json)

| 计划位置 | 职责 |
| --- | --- |
| application/RedReopenService.java 及专用命令、结果 | confirmRed 和 resumeFollowUp 两个入口，分别承接 TX-05 与 TX-06。冲突、重放和失败返回明确 |
| domain/result/InvoiceReopenRecord.java 及 Repository | 直接映射 invoice_reopen_record，保存请求身份、原票及登记关联、阶段、红票事实 ID 和后续申请 ID |
| domain/result/InvoiceChangeRecord.java 及 Repository | 现有票据事实扩展红票类型、原蓝票引用与重开请求关联。红蓝分别使用明确归属，原蓝票的既有绑定与重放继续覆盖 |
| domain/invoice/InvoiceRecord.java | 原票冲红状态迁移及后续申请初始化。使用可核验的来源 ID，按重开记录 ID 对后续申请建立唯一约束 |
| domain/apply/OrderApplyRecord.java | 在原归属和代次匹配时转移到新申请并进入 REMAKING |
| BlueInvoiceResultService.java | 校验新申请的重开关联、当前登记归属及处理代次后，允许 REMAKING 中的后续蓝票按原承接事务完成 |
| security/ 的承接授权策略 | 对恢复调用进行请求范围校验。渠道授权沿用结果来源策略 |
| 红票集成与并发测试 | 使用预登记请求和草案，检验三项原子写入、两步恢复、唯一约束及旧回传保护 |

沿用独立 JPA 实体与 ID 关联，按行为加载原票、请求和登记。票面共同字段可复用中性值对象。现有蓝票的唯一键和查询随票据类型调整，C1 同时运行原 23 项回归。生产列、历史迁移、真实消息确认和待核查持久化以接入契约为依据。

## 5. C1 验证计划

| 检查 | 预期 |
| --- | --- |
| RT-01 红票首到 | 原票 DISCARD、红票事实和待承接阶段一起保存，登记归属保留 |
| RT-02 重送和冲突 | 同事实重送返回同一红票 ID。换票、换请求或改关键内容进入待核查 |
| RT-03 关联与授权 | 原票不匹配、未知请求、缺授权或原票前态不符均无业务写入 |
| RT-04 TX-05 回滚 | 注入红票事实或阶段写入失败，原票状态、事实和阶段一起回滚 |
| RT-05 TX-06 成功 | 新申请待审，关联原票与请求，登记转移到新代次并进入 REMAKING |
| RT-06 AC-07 恢复 | TX-05 已提交后注入 TX-06 数据库失败，红票事实与待承接阶段保留。移除故障后用同请求恢复一次 |
| RT-07 AC-17 晚到 | 新申请形成后重送旧红票，返回原事实与已有后续申请，当前登记及根版本无写入 |
| RT-08 并发及归属竞争 | 并发确认或承接只保存一份事实和一张后续申请。登记归属已变化时，旧承接进入待核查 |
| RT-09 后续蓝票 | 对后续专票执行审核，再按预登记的新请求承接蓝票。当前归属和代次匹配时完成登记，旧代次无法覆盖 |
| RT-10 回归 | 保持蓝票与审核的 23 项既有验证通过 |

本轮交付 C0 候选方案。评审点为两事务边界、整票冲红与单张后续专票的隔离范围，以及预登记草案和授权策略的验证假设。编码 skill 对 C0 的约定为“展示结果后等待确认”。[gx-ddd-coding](C:/Users/63059/.codex/skills/gx-ddd-coding/SKILL.md)
