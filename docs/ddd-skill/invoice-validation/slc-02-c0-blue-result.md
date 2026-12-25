# SLC-02 C0 蓝票成功结果承接

2026-11-06，用户继续进入第二切片的 C0。本轮把可信蓝票成功结果的首到、重送、冲突和旧轮次行为落实为隔离验证合同。候选范围是一张已审核纸质专票、一个已登记渠道请求和一笔已确认整单归属的开票登记。[SLC-01 验收与接续条件](c2-acceptance-and-handoff.md)

需求依据为 UC-09、SC09-02 和 AC-06，设计依据为 BEH-13、INV-14、TX-04、IM-08、GAP-05 和 EC-03。本切片验证结果身份、申请和订单进度能否在同一事务正确承接。复杂分票、多个登记、红票和外部通知列入后续工作。[需求](requirements.md) [边界设计](contexts-and-aggregates.md) [数据实现设计](data-and-implementation.md)

## 1. 现有证据

| 观察 | 对实现的影响 |
| --- | --- |
| job 从渠道下载明细取 invId、invNo、invCode、金额和税额等字段，并发出结果 | invId 是渠道返回的票据 ID 候选。下载返回码的含义及票据身份唯一范围需通过实际契约补证 |
| 中心按结果的 orderNo 查询 InvoiceRecord.applyFlowNo，载荷没有显式来源作用域和处理轮次 | 旧 orderNo 可作为申请定位线索。轮次和整单归属需从先前的可信请求绑定及当前登记核验 |
| 蓝票分支先承接申请和票据，再遍历关系更新登记，随后记录结果及安排后续处理 | TX-04 应在一个明确的事务入口协调必要写入。拆票完成条件独立于单票结果 |
| 接收端在申请未找到及异常分支都返回 CommitMessage | 实际适配需区分已提交、待核查和暂时失败。持久化失败应交回可重试的消费路径 |

相关位置见 [下载任务](E:/work/gxzd/invoiceservices/gx-invoice-job/src/main/java/com/sgcc/ywzt/invoice/job/jobs/ElectronicInvoiceDownloadStatisticJob.java:53)、[中心结果载荷](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/third/SaveInvoiceInfoEvent.java:11)、[结果监听](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/infrastructure/mq/HandleInvoiceResultListener.java:63)、[申请完成入口](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/application/InvoiceRecordServiceImpl.java:104)。

旧登记完成方法写 HAS_MAKE_OUT，旧蓝票事实表包含 invoiceId、invoiceNo、invoiceCode 等字段。验证工程沿用 MAKING→HAS_MAKE_OUT 的登记状态语义，增加当前归属守卫。[登记完成行为](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/OrderApplyRecord.java:203) [票据事实字段](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/InvoiceChangeRecord.java:18)

## 2. 输入、身份和守卫

下列约束为隔离验证候选。生产渠道身份的唯一范围、请求回执格式和稳定性待补证。

| 内容 | 候选合同 |
| --- | --- |
| 来源 | 调用入口由明确的渠道结果适配策略提供可信 sourceScope，验证数据采用固定的渠道账号作用域。测试授权按来源和绑定显式配置 |
| 入参 | channelRequestRef、channelInvoiceId、invoiceNo、可选 invoiceCode、明确的蓝票成功结果和需要保留的日期、金额、税额。deliveryId 可供传输追踪 |
| 请求绑定 | 以 sourceScope＋channelRequestRef 定位已登记的请求。绑定含 invoiceRecordId、orderApplyId、processingGeneration 和已确认的整单归属 |
| 业务票据身份 | 验证数据中以 sourceScope＋channelInvoiceId 唯一识别蓝票，数据库设唯一约束。每个绑定最多承接一条蓝票成功事实 |
| 业务内容比较 | 比较归一后的绑定和票面事实字段，保留有意义的大小写及前导零。金额和税额按精确十进制比较，允许 60 与 60.00 表示相同值。下载 URL、投递次数和 deliveryId 属于传输资料 |
| 首到守卫 | 申请已通过审核且处于 WAITING。登记处于 MAKING，当前归属等于绑定的申请 ID 与处理代次，绑定明确覆盖整笔登记。数据来自已建立关系 |
| 历史重送 | 已保存事实与同一绑定和相同业务内容匹配时返回原事实 ID。即使登记已进入新轮次，历史重送也只读取既有结果 |
| 首到但已过期 | 绑定属于旧代次或当前登记已归属另一申请时，进入待核查，保留当前业务状态 |

审核轮次描述审核过程，processingGeneration 描述登记当前的开票承接归属。验证数据独立赋值并分别校验。渠道发票 ID、申请 ID 与 MQ 投递 ID 分别承担票据身份、业务对象定位和传输追踪。

金额使用验证载荷的原始值及其精确数值语义。整单归属是前置的业务约束，金额计算、舍入、税额重算与拆合票限额继续留待对应规则确认。候选实施可将规范化十进制文本直接保存到验证票据事实，实际生产列及精度由 DDL 契约决定。

## 3. 可观察结果与异常承接

| 情况 | 服务结果 | 预期持久效果 |
| --- | --- | --- |
| 首次合法结果 | ACCEPTED，返回票据事实 ID 和目标申请 ID | 票据事实新增一条，申请 COMPLETE，登记 HAS_MAKE_OUT |
| 同票同绑定且内容一致 | ALREADY_ACCEPTED，返回原事实 ID | 事实、根版本和登记进度保持既有值 |
| 同票改绑、同票内容冲突或同请求出现另一票 | REVIEW_REQUIRED，携带冲突原因 | 保留已有事实和状态供核查 |
| 未知来源、找不到绑定、非当前归属或状态冲突 | 未授权拒绝或 REVIEW_REQUIRED，携带明确原因 | 无业务状态提交 |
| 数据库异常或竞争后仍无法判定 | 抛出可识别的持久化／重试错误 | 事务回滚。交回调用方重试 |

验证适配器保留输入并观察待核查结果。实际 MQ 接入须落实原始结果的可靠暂存或人工承接，再决定消息确认和重试。生产异常分类、核查期限和人工终结属于 BLK-08 及恢复策略的接入条件。

## 4. 实现映射及事务

继续使用现有 invoice-approval-pilot Maven 模块和同一事务管理器。模块名沿首切片保留。框架来源为 5b333d5d24a162671773fd6c57317e06ed8f49ad，Java 8、SZ commons、JPA starter 和 QueryDSL 处理器继续使用。C0 比对了 65 个构建及源码文件与 C1 记录，三个 Surefire 报告相符，既有 11 项测试均通过。本轮使用已匹配的构建基线。[基线证据](c1-evidence/test-results.json) [验证工程](../../../validation/invoice-ddd-pilot/README.md)

| 计划文件／实体 | 责任 |
| --- | --- |
| application/BlueInvoiceResultService.java、BlueInvoiceResultCommand.java、BlueInvoiceResultOutcome.java | 受控结果入口，核对来源、身份、绑定和重放，编排跨聚合事务并返回可判定结果 |
| security/InvoiceResultSourcePolicy.java | 可信来源与请求作用域校验，验证配置明确授权范围 |
| domain/invoice/InvoiceRecord.java | 增加专用蓝票完成行为，保护审核通过和 WAITING 前态 |
| domain/apply/OrderApplyRecord.java 及 Repository | 直接映射隔离 order_apply_record，按当前申请、代次和整单归属完成登记 |
| domain/result/InvoiceResultBinding.java 及 Repository | 直接映射隔离 invoice_result_binding，保存可信请求与申请、登记的关系。sourceScope＋channelRequestRef 唯一，申请＋处理代次唯一 |
| domain/result/InvoiceChangeRecord.java 及 Repository | 直接映射隔离 invoice_change_record，保存票据身份、票面事实、绑定 ID 和代次。票据身份及绑定 ID 各有唯一约束，成功事实同时作为该切片的承接凭据 |
| BlueInvoiceResultIntegrationTest.java、BlueInvoiceResultConcurrencyTest.java | 检验事务后数据库内容、无副作用的重放、冲突、旧轮次及并发 |

按来源与请求引用读取绑定，再按票据身份或绑定 ID 查询已承接事实。合法重放在写入前返回。首到路径只加载目标申请和登记，按固定顺序更新申请、登记，再写票据事实。TX-04 由应用服务显式协调三项写入，成员直接以 ID 关联。只读原业务对象所需信息，通知在后续持久投递切片接续。

两根均使用基类版本字段，登记的所有者或代次变化参与版本竞争。事实唯一约束覆盖两个事务并发写入同票或同请求的窗口。竞争失败先回滚，再在新事务按绑定和票据身份核对胜者，分别返回同一事实、待核查或重试错误。数据库约束失败会传播至事务入口，供调用方区分业务冲突与暂时故障。

结果绑定与新表先以测试 fixture 建立。实际渠道提交回执如何写入绑定、历史数据如何补齐，以及旧系统中的 invoice_result 审计与通知如何迁移，随对应接入契约落实。

## 5. C1 验证计划

| 检查 | 预期 |
| --- | --- |
| BT-01 首次合法蓝票 | 通过真实代理提交后，保存一条事实，申请 COMPLETE，登记 HAS_MAKE_OUT |
| BT-02 重送及金额等值 | 相同投递或不同投递 ID 表达同一票据，返回原事实。数值等值载荷可重放，三类行与根版本无新增变化 |
| BT-03 身份和内容冲突 | 同票据 ID 换绑定、同绑定换票据 ID、同身份改变关键票面内容分别进入待核查，原事实保留 |
| BT-04 轮次与归属 | 首次到达的旧轮次结果不更新新归属。已有历史事实的精确重送返回原结果 |
| BT-05 来源与前态 | 不可信来源、未登记请求、非审核通过、非 WAITING 或非整单绑定均无业务写入 |
| BT-06 写入失败 | 在申请和登记写入后用数据库约束阻断事实插入，独立事务确认两根和事实整体回滚，修复后同结果可承接 |
| BT-07 并发 | 独立事务同时承接同票或同请求竞争结果，最多提交一条事实。相同内容得到同一结果，冲突者得到可区分结果 |
| BT-08 审核回归 | 现有 11 项 SLC-01 测试继续通过，审核 outbox 的目标及作用域保持原合同 |

用 H2、真实 Spring 事务和两组独立事务验证数据库结果。C1 使用当前 reactor 运行目标测试及现有审核回归。真实 MQ 确认、渠道请求身份、拆票以及红票原新承接分别保留接入和业务验收条件。

当前交付 C0 方案。评审点是确认上述可信来源与票据身份假设仅用于隔离验证，并采用单申请、单登记、整单归属的范围进入 C1。编码 skill 的 C0 约定为“展示结果后等待确认”。[gx-ddd-coding](C:/Users/63059/.codex/skills/gx-ddd-coding/SKILL.md)
