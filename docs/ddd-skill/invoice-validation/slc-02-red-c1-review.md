# SLC-02 C1 红票确认与后续申请

2026-11-06，红票承接子切片在现有验证工程实现。TX-05 提交红票事实与待承接状态，TX-06 独立创建后续申请并转移登记归属。第二步失败后可从已提交的红票事实继续。[C0 合同](slc-02-c0-red-reopen.md)

用 Java 8 执行 `mvn -o -B -pl invoice-approval-pilot -am clean test`，构建成功。11 项红票测试与 23 项蓝票及审核回归全部通过。已归档七份 Surefire 报告的结果和 90 个构建及源码文件指纹。[测试证据](slc-02-red-c1-evidence/test-results.json)

## 设计与实现

| 设计 | 实际实现 | 可观察行为 |
| --- | --- | --- |
| BEH-14、TX-05、GAP-05 | RedReopenService.confirmRed、InvoiceRecord.confirmRed、InvoiceChangeRecord.red | 由可信来源和请求引用定位重开记录，检查原蓝票及其绑定。原申请、红票事实和待承接阶段一同提交 |
| BEH-22、TX-06、GAP-04 | RedReopenService.resumeFollowUp、InvoiceRecord.createFollowUp、OrderApplyRecord.transferToFollowUp | 从已确认红票恢复，生成首轮待审专票，保留原申请及重开 ID。登记转移至新处理代次，重开请求记下同一后续申请 |
| INV-15、AC-07、AC-17 | InvoiceReopenRecord、事实与申请唯一约束、根版本检查 | 承接失败保留待恢复事实，重复结果或重复恢复读取已有 ID。旧回调保持当前登记归属 |
| RT-09 | InvoiceRecord.isFollowUp、登记 REMAKING 守卫及原蓝票服务 | 后续专票经审核并具备新绑定时，可以完成匹配的登记代次。旧代次进入待核查 |

红蓝票共用 invoice_change_record 和 InvoiceFaceDetails。隔离库以来源作用域、票据种类和渠道票据 ID 建立唯一键。红票另设请求与原蓝票唯一约束，适配整票一次冲红范围。原蓝票查询按票据类型隔离，重复票据 ID 在不同票据类型下分别保存。红票关联通过 ID 表达。[实现入口](../../../validation/invoice-ddd-pilot/invoice-approval-pilot/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/domainservice/InvoiceReopenDomainService.java)

两入口各拥有一个提交边界。红票确认与后续恢复分别校验调用权限。已有事实先按规范化票面内容和请求关系核对。遇到可识别的版本或唯一键竞争，在失败事务回滚后查询胜者。承接请求、红票事实和后续申请的关系由数据库保存。

## 实际验证

| 计划 | 结果 |
| --- | --- |
| RT-01 红票首到 | 原票 DISCARD、红票事实及 RED_CONFIRMED_PENDING 一起提交。登记仍归属原票 |
| RT-02 重送和冲突 | 同一事实及金额文本等值返回同一红票 ID。换票、跨请求复用或改金额返回事实冲突 |
| RT-03 关联与授权 | 未登记请求、原票或登记绑定不一致、原票前态不符、来源无权及恢复无权均得到明确结果 |
| RT-04 TX-05 回滚 | 在写入红票事实后阻断重开阶段写入，原票仍为 MAKING_RED，红票事实及阶段变化回滚 |
| RT-05 TX-06 成功 | 新专票待审，记录原申请和请求，登记进入 REMAKING 并转到新代次。同请求重放返回原后续申请 |
| RT-06 AC-07 恢复 | 写入新申请及登记后阻断完成阶段更新，第二步回滚。已确认红票和待承接阶段保留，移除故障后恢复成功 |
| RT-07 AC-17 晚到 | 后续申请形成后重送旧红票，返回已有红票和后续申请 ID，当前归属及根版本保持原值 |
| RT-08 并发 | 同步屏障控制两个独立事务。并发确认只保存一条红票，并发恢复只创建一张后续申请。另验证既有登记归属变化时阻止旧请求转移 |
| RT-09 后续蓝票 | 后续专票沿既有审核入口通过后，用预登记新绑定完成蓝票结果。旧代次无法完成登记 |
| RT-10 回归 | 23 项蓝票及审核测试全部通过 |

数据库日志记录了 rt04_block_pending、rt06_block_created 和并发恢复时的 uk_invoice_flow 约束故障。后续申请的请求唯一约束也已映射，当前并发试验先触发流水唯一约束。

## 接入边界

当前使用 H2、预登记重开请求、已校验的专票草案和显式测试授权。fixture 提供后续申请流水和原票冲红前态。后续申请覆盖验证工程的申请骨架，真实修改资料、金额、额度、票项、重开准入及渠道回执需要接入契约。恢复由内部入口按请求调用，实际调度、冲红失败重试和人工处置依后续切片落实。

编码 skill 的 C1 约定为“完成后等待评审”。本轮交付红票实现和运行证据，下一阶段为本子切片的 C2 验收与交接。[gx-ddd-coding](C:/Users/63059/.codex/skills/gx-ddd-coding/SKILL.md)
