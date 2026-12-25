# 发票全生命周期 Skill 案例验证

日期为 2026-11-06。单票审核、蓝票结果和红票承接已完成隔离验收，交易登记 C0 待评审。

用户已将原首个小切片扩展为发票全生命周期，并要求检查接口角色权限。本轮据此建立验证案例，不再要求用户先重新定义新系统愿景。

## 本轮成果

- [生命周期事实与状态](lifecycle-facts.md)：业务链路、对象、状态、事件与源码证据。
- [权限来源与接口矩阵](permissions.md)：接口权限码、授权来源、未声明入口及实际生效的证据限制。
- [接口权限原始清单](endpoint-permissions.csv)：沿用既有 252 条本地 HTTP 声明，补充权限、审计、防重与源码指纹。
- [业务确认问题](business-questions.md)：需要业务判断的疑点，标明建议与验证影响。
- [用户答复后的补充核对](followup-evidence.md)：单 ID 审核、修改重审承接、旧记录作废、定时重发与人工介入的证据区别。
- [验证计划与实际进度](validation-plan.md)：案例确认、设计试用、编码验证的边界与达标条件。
- [本轮案例输入](case-input.md)：用户确认、现状观察和未知项分别记录。
- [D1 用例与场景规约](requirements.md)：v0.3 为 18 个用例、46 个场景及 17 个验收例草案；[v0.1](requirements-v0.1.md)、[v0.2](requirements-v0.2.md) 留档。
- [D1 试用记录](d1-review.md)：实际输出走查、结构检查和验证范围限制。
- [新总结资料对照](reference-review.md)：资料索引、需求调整和 6 项差异／缺口。
- [D2 对象与生命周期](objects-and-lifecycles.md)：对象／值对象候选、已有状态图、审核及恢复候选和实例关系草图。
- [D2 试用记录](d2-review.md)：本轮输出、资料利用与检查范围。
- [D3 行为与事件协作](behaviors-and-events.md)：行为、核心对象、事件、订阅者、失败承接和重点协作图。
- [本地事件监听声明](local-event-listeners.csv)：4 个模块的 35 处本地监听声明及源码指纹。
- [D3 试用记录](d3-review.md)：旧实现风险、需求回写和验证边界。
- [D4 上下文与逻辑聚合](contexts-and-aggregates.md)：上下文映射、根与成员、多重关系、本地事务及按需加载责任。
- [D4 试用记录](d4-review.md)：设计反例、边界检查与验证限制；[静态校验](d4-integrity.json)。
- [D5 数据与实现设计](data-and-implementation.md)：实例与表映射 ER、实体映射、并发、索引及可靠投递／恢复方案。
- [D5 字段字典](data-dictionary.md)：30 表／291 自身字段；[CSV](data-fields.csv) 与 [来源指纹](data-source-manifest.json)。
- [D5 评审记录](d5-review.md)：本轮证据、设计细化及限制；[静态校验](d5-integrity.json)。
- [D6 复核与编码交接](design-review-and-handoff.md)：概念修正、阻塞项、切片就绪判断和首切片合同候选。
- [D6 场景追踪](design-trace.csv)：46 场景及用例级规则／模型／数据对应；[覆盖口径](design-trace-summary.json)。
- [D6 评审记录](d6-review.md)：实际反馈修订及限制；[静态校验](d6-integrity.json)。
- [C0 首切片实现映射](c0-implementation-map.md)：单票审核通过与提交意图的合同、计划类、事务／事件和 8 项验证。
- [C0 试用记录](c0-review.md)：原框架基线失败、临时路径修正后的最小框架 compile 成功；[静态检查](c0-integrity.json)。
- [C1 实现与验证](c1-implementation-review.md)记录代码对应、11 项测试及接入边界。[测试证据](c1-evidence/test-results.json)
- [C2 验收与交接](c2-acceptance-and-handoff.md)记录已验收行为、真实接入条件和下一切片入口。
- [SLC-02 C0 蓝票结果承接](slc-02-c0-blue-result.md)记录旧代码证据、结果去重合同、事务及验证计划。
- [SLC-02 C1 实现与验证](slc-02-c1-blue-result-review.md)记录 12 项蓝票测试及 11 项审核回归。[测试证据](slc-02-c1-evidence/test-results.json)
- [SLC-02 C2 蓝票验收](slc-02-c2-blue-result-acceptance.md)记录已验收范围、接入条件与红票承接入口。
- [SLC-02 C0 红票承接](slc-02-c0-red-reopen.md)记录红票确认、后续申请与恢复的实现映射。
- [SLC-02 红票 C1 实现与验证](slc-02-red-c1-review.md)记录两步承接、11 项红票测试及 23 项回归。[测试证据](slc-02-red-c1-evidence/test-results.json)
- [SLC-02 红票 C2 验收](slc-02-red-c2-acceptance.md)记录验收范围、接入条件和交易登记切片入口。
- [SLC-03 交易登记 C0](slc-03-c0-registration.md)记录来源身份、支付组成、初态、事务和验证计划。
- [SLC-03 交易登记 C1](slc-03-registration-c1-review.md)记录登记实现、并发与回滚结果以及接入条件。
- [SLC-03 交易登记 C2](slc-03-registration-c2-acceptance.md)记录验收范围、生产接入条件与预览入口。
- [SLC-03 开票预览 C0](slc-03-c0-preview.md)记录旧预览路径、候选留存与占用规则以及实现验证计划。
- [SLC-03 开票预览 C1](slc-03-preview-c1-review.md)记录预览实现、权限、回滚和登记锁验证。
- [SLC-03 开票预览 C2](slc-03-preview-c2-acceptance.md)记录已验收行为、接入条件与正式申请入口。
- [发票中心样例对照](invoice-center-style-alignment.md)记录验证工程调整后的包、入口和事务写法。
- [阶段进度](progress.md)记录已验收切片及下一确认点。

## 证据与完成口径

旧系统证据来自静态核对。隔离验证工程已使用 Spring、Hibernate 和 H2 执行上列切片测试。旧系统的生产数据库、MQ、渠道和授权平台接入仍待各自验收。权限注解记录操作声明，实际岗位授权与数据范围需对应配置或业务确认。

静态完整性检查已通过：20 个生命周期案例标识无重复，252 行接口方法均已定位，59 处 web 权限注解与源码计数及权限码集合一致，56 个接口来源文件指纹复核一致，127 个本地文档链接及引用行号有效。结果见 [static-verification.json](static-verification.json)。这些检查不替代业务、授权或事务运行验证。

既有逆向清单作为发现起点，本轮重新核对关键生命周期类及权限路径。未逐一深挖所有 252 个 HTTP 方法；该数字是已有本地声明清单的覆盖数，不是完整运行 API 或业务用例数。HSF、Feign 继承接口和部署网关前缀不由该 CSV 自动补全。

原 [invoice-pilot](../invoice-pilot/requirements.md) 是从新愿景开始的试用工作稿，已被本案例验证方式取代；其中未确认的候选业务边界不构成本案例限制。

## 下一步

单票审核、蓝票结果、红票承接、交易登记和开票预览已完成隔离验收，累计 50 项测试通过。下一确认点是正式申请 C0。完整生命周期仍是最终范围，现有直接 AC 覆盖 16／46 场景。

用户已确认专票审核、单张／批量、驳回修改重审及冲红重试后人工介入原则。岗位与取消边界仍未知，不继续重复追问；据已确认规则和补充证据推进其余独立分析，不将整个案例标记为已完成业务确认。

历史：用户提供新总结目录并要求参考调整、继续后，完成 D2 候选并反向修订 D1。候选成果保留 C/O/D/P/U 与来源，不把所有文档或原型都视为当前运行规则。

2026-11-04 完成 D3 候选并反向补充需求。2026-11-05 完成 D4、D5 候选，用户对子域层次提出质疑后修订 D4 至 v0.2，随后完成 D6 交接候选。设计 skill 同步一项有针对性的模型检查修订。

2026-11-06，首个 C0 在临时副本修正父路径后验证了 commons／JPA starter 最小构建，随后进入隔离业务实现。各切片进展见[阶段进度](progress.md)。
