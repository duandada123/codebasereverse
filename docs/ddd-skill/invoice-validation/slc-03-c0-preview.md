# SLC-03 C0 开票预览实现映射

2026-11-06，交易登记 C2 验收后进入开票预览 C0。首个候选验证一笔已登记交易如何形成一份可查询的预览，沿 UC-04、SC04-01／02、BR-07、BEH-05、IM-04 追踪。[登记交接](slc-03-registration-c2-acceptance.md) [用例规约](requirements.md) [实现设计](data-and-implementation.md)

## 旧系统证据

| 观察 | 对候选实现的影响 |
| --- | --- |
| Web 创建入口声明 `ROLE_PREVIEW_INVOICE`。同控制器的预览查询接收批次号，现有证据未确认查询时的数据范围 | 创建与查询都校验操作者及目标对象范围。岗位、组织与本人范围由策略提供 |
| centersrv 按请求生成批次号，遍历所选登记、走计算过滤链，再返回批次号。查询接口按批次读取票头和票项 | 保留生成后按 ID 查询的行为。单笔候选不依赖批次首笔锁，也不沿用生产批次号 |
| 登记只在 NOT_MAKE_OUT 时接受预览，仍保持该状态，将样式置为 PREVIEW 后登记本地事件 | 预览保存自己的内容，登记状态、归属和代次保持原值 |
| 预览监听器与正式办理共用保存逻辑，保存票头、票项和订单关联。专票分支还会处理旧票状态和邮寄资料 | 首轮只验电子普票，预览写入范围限于预览票头及项目。旧路径的专票联动需独立确认 |

证据见 [Web 权限声明](E:/work/gxzd/invoiceservices/gx-invoice-web/src/main/java/com/sgcc/ywzt/invoice/web/controller/MakeInvoiceController.java:55)、[预览编排](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/domainservice/InvoiceRecordDomainService.java:80)、[预览批次查询](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/hsf/MakeOutInvoiceHsfServiceImpl.java:157)、[登记行为](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/OrderApplyRecord.java:193)和[预览监听器](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/event/MakeOutInvoiceEventProcessor.java:76)。

## 隔离候选合同

- **输入与授权**。提交一个登记 ID、电子普票票种和非空购方抬头。可信身份由入口策略获取，预览能力和登记范围均需授权。按预览 ID 查询时重新鉴权，只有获准访问该预览和所关联登记的操作者可读取内容。生产范围的配置规则仍待确认。
- **资格与来源**。加载一笔有效、未开票且无当前申请归属的登记，以及按登记 ID 查询的可开项目。要求可开金额大于零、项目存在且合计一致。使用 TX-01 已保存的销方、规则版本、币种、项目金额、税收分类和税率。购方抬头来自本次输入。首轮金额沿用登记口径，税额、价税拆分、分票和正式购方资质校验另行设计。
- **留存与占用**。在 H2 保存一份预览票头和独立票项，以登记 ID 和预览 ID 表达关联。响应提供预览 ID 和可识别的预览摘要，支持再次查询。候选方案允许用户再次预览形成新快照，测试范围内可查询已保存结果。生产保留期限、清理及请求重试去重继续归 BLK-02。预览不占用额度，也不启动审核、交付或渠道提交。
- **状态变化**。已生成的快照保留生成时的金额及规则。登记后续被正式申请占用时，授权用户仍可查询原快照。正式申请须通过 TX-02 重新校验当前资格和占用，预览 ID 只可作为来源引用。

以上为隔离试验候选。持久化和不占用是本轮待评审的选择，实际产品预览期限与清理口径保留待定。[未决条件](design-review-and-handoff.md)

## 实现、事务与事件

继续使用现有 Java 8／SZ JPA／Hibernate／H2 验证模块。已复核 104 个构建及源码文件与登记 C1 归档一致，沿用 C2 的 43 项测试基线。[验证工程](../../../validation/invoice-ddd-pilot/README.md) [登记测试证据](slc-03-registration-c1-evidence/test-results.json)

| 计划位置 | 责任 |
| --- | --- |
| application/InvoicePreviewService 及输入、结果对象 | 创建预览与按 ID 查询。协调授权、资格、定向加载和事务，返回独立的预览视图 |
| security/InvoicePreviewAccessPolicy | 创建时校验操作权和登记范围，读取时校验预览及登记范围。测试用显式授权实现 |
| domain/apply 的现有实体与 Repository | 按 ID 加载登记，按登记 ID 加载项目。创建路径对单笔登记采用 JPA 行锁，检查当前资格 |
| domain/preview 的预览票头、票项与 Repository | 保存预览及采用的金额与规则快照。票头保存登记 ID，票项保存预览 ID。两类对象直接映射 JPA 表 |

创建入口在一个本地事务内锁定并检查登记，按需读可开项目，先保存预览票头，再保存票项。成员写入失败回滚整个预览。登记是资格和快照来源，预览写集合限于自己的票头与票项，因此正式申请的 InvoiceRecord、审核及结果入口不会接收到预览记录。行锁用于读取当时的资格和保存一致快照，事务提交即释放。后续 TX-02 仍需在每笔受影响登记上保护正式占用。

旧 EVT-02 的本地后续处理在候选中由预览服务同事务完成。当前范围无独立订阅者，也无需为了触发事件而更新未变更的登记。查询用只读事务，按预览 ID 读取保存结果，先验权再加载票项。生产异步协作如有需求，再明确提交时机和失败恢复。[行为与事件](behaviors-and-events.md)

## C1 验证计划

| 检查 | 预期 |
| --- | --- |
| PV-01 登记到预览 | 通过真实登记服务创建一笔带多个可开项目的交易，创建预览并按 ID 查询。票头与票项合计一致，金额、销方、规则版本及税率来自登记快照 |
| PV-02 操作与对象授权 | 无创建权限、无登记范围、无预览读取权限及越范围 ID 均无数据泄露或部分写入 |
| PV-03 资格与输入 | 不存在、已占用或状态不符、零可开、缺项目或合计不一致时拒绝。空抬头和不支持的票种得到明确错误 |
| PV-04 归属与副作用 | 成功创建后登记状态、归属、代次与版本相同，正式申请、审核记录及渠道投递意图无新增 |
| PV-05 重复生成及历史查询 | 再次发起可形成独立快照。规则变化后沿用已登记快照。登记模拟正式占用后，既有预览仍可按权限读取，新预览被拒绝 |
| PV-06 事务失败 | 用数据库约束阻断后续票项写入，验证票头与已保存票项回滚。移除故障后可重新生成 |
| PV-07 并发及回归 | 模拟同一登记的状态更新竞争，验证持锁读取当前资格且不会占用登记。原有 43 项测试全部通过 |

本轮交付 C0 映射和 C1 计划。评审范围为单笔电子普票预览、保存后可查、无额度占用、复用登记快照。编码 skill 要求 C0 展示后确认再实现。[gx-ddd-coding](C:/Users/63059/.codex/skills/gx-ddd-coding/SKILL.md)
