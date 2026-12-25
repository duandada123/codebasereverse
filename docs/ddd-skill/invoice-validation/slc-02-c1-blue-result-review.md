# SLC-02 C1 蓝票结果实现与验证

2026-11-06，在现有验证模块完成可信蓝票成功结果的去重与承接。首到结果在同一事务更新申请、登记并保存票据事实。测试范围为单申请、单登记和已确认的整单归属。[C0 合同](slc-02-c0-blue-result.md)

用 Java 8 在现有 reactor 执行 `mvn -o -B -pl invoice-approval-pilot -am clean test`，构建成功。12 项蓝票测试与 11 项审核回归共 23 项全部通过。测试报告与 80 个构建及源码文件的指纹已归档。[测试证据](slc-02-c1-evidence/test-results.json)

## 代码与设计对应

| 设计 | 实际实现 | 行为 |
| --- | --- | --- |
| EC-03、GAP-05 | BlueInvoiceResultService.accept、InvoiceResultSourcePolicy、InvoiceResultBinding | 从可信适配策略取得来源作用域，按来源与请求引用查找已有绑定，关联申请、登记和处理代次 |
| INV-14、AC-06 | InvoiceChangeRecord、BlueInvoiceDetails、existingOutcome | 按来源作用域与票据 ID 查找事实，同时核对请求绑定。两个数据库唯一约束分别保护票据身份和绑定。金额、税额按精确十进制规范化，票号和票据 ID 保留前导零及大小写 |
| BEH-13、TX-04 | InvoiceRecord.completeBlue、OrderApplyRecord.complete、acceptInTransaction | 检查申请为已审核且 WAITING 的纸质专票，检查登记当前归属、代次及整单绑定。按申请、登记、事实的顺序写入同一事务 |
| D5V-05 | existingOutcome、existingOrReview、事务失败后重读 | 完全一致的重送返回原事实。首次到达的旧归属或矛盾结果返回待核查。根版本或事实唯一约束竞争失败后，回滚并重新核对胜者 |

本次增加了三个直接映射表的实体，分别承载当前登记、请求绑定与票据事实。申请沿用首切片的 InvoiceRecord。金额和税额在验证表保存规范化十进制文本，处理代次独立于审核轮次。测试数据用已登记的整单绑定表达完成条件。

调用入口使用 READ_COMMITTED 和自身事务边界。授权发生在查询及写入前。服务返回 ACCEPTED、ALREADY_ACCEPTED 或带原因的 REVIEW_REQUIRED，持久化异常和未确定胜者的竞争分别抛出 PERSISTENCE_FAILED 与 RETRY_REQUIRED。[实现入口](../../../validation/invoice-ddd-pilot/invoice-approval-pilot/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/domainservice/InvoiceResultDomainService.java)

## 实际验证

| 计划 | 数据库与调用结果 |
| --- | --- |
| BT-01 首到 | 经现有审核服务通过申请后，使用预登记请求绑定承接蓝票。申请 COMPLETE，登记 HAS_MAKE_OUT，蓝票事实一条 |
| BT-02 重送 | 相同结果、换投递 ID、金额与税额等值三类输入复用事实 ID。申请及登记版本保持既有值 |
| BT-03 冲突 | 同票改绑、同请求换票、票号或金额改变均返回待核查。分属两个授权来源的相同渠道票据 ID 分别承接 |
| BT-04 旧归属 | 首次到达的旧代次及旧申请均无写入。归属变化后，已确认的旧票事实仍可原样重放 |
| BT-05 输入与前态 | 未授权、缺少绑定、未审、已完成及部分归属各自得到可区分的拒绝结果 |
| BT-06 回滚 | 两根 flush 后注入事实表 CHECK 失败，另开事务读到两根状态及版本均回滚，移除约束后同结果可承接 |
| BT-07 并发 | 同票并发共用一条事实，同请求不同票有一个胜者。跨绑定并发复用票据 ID 触发真实唯一约束，落败两根回滚。归属在读取后变化时，登记版本竞争使旧事务回滚，重试得到旧归属待核查 |
| BT-08 回归 | 原有 11 项审核、并发及投递恢复测试全部通过 |

并发试验在真实 Repository 读取后用测试屏障控制顺序，两个工作线程各持独立事务。归属变更由独立数据库写入提交。日志确认了 bt06_block_fact 与 uk_blue_ticket 约束故障。测试数据库配置由 Spring 负责关闭连接和清理 schema。

## 接入边界

来源身份和整单归属来自显式测试策略与预登记绑定。实际渠道接入需核验票据 ID 的唯一范围、请求回执如何建立绑定、消费确认和待核查持久化。隔离范围的登记状态仅覆盖开票中与已开票，拆票汇总、红票及后续重开仍依相应切片验证。生产 DDL、字符比较和约束异常映射需要目标数据库验证。

编码 skill 的 C1 约定为“完成后等待评审”。本轮交付实现与运行证据，下一阶段为 SLC-02 的 C2 验收与交接。[gx-ddd-coding](C:/Users/63059/.codex/skills/gx-ddd-coding/SKILL.md)
