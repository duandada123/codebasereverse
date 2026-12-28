# 03 · 审核状态、事件和写入权限

> **评审中，仅供参考。** [ReviewDecided](demo/src/main/java/com/zdph/trial/domain/review/event/ReviewDecided.java) 已按[工程标准](../02-scaffold/standard.md)放入 `domain.review.event`。本例只覆盖单轮决策。发票驳回后允许修改重审，具体见[多轮审核评审](../../docs/project-management/05-review/resubmission.md)。

对应 S05、S08。适用于操作有明确前态、授权范围、状态变化及事件约定的场景。使用专用行为表达审核，避免普通更新接口绕过状态检查。

## 参考实现

| 发票服务定位 | 观察结果 |
| --- | --- |
| InvoiceReviewController.java 43–53 | 通过与驳回使用不同请求和 DTO |
| InvoiceReviewServiceImpl.java 228–246 | 调用域内应用服务，将捕获的异常转成通用失败响应。实际错误契约需要另核 |
| InvoiceRecordServiceImpl.java 250–262 | 加载记录并调用 auditPass 或 auditReject，使用 doUpdate 保存 |
| InvoiceRecord.java 176–199 | 初态随票种变化。通过分支拒绝已通过状态，驳回分支同时修改审核和开票状态，分别登记事件 |
| InvoiceRecordEventProcessor.java 35–58 | 两个通过事件监听方法分别发送消息和保存审核记录。驳回事件也保存审核记录 |
| InvoiceAuditRejectEventProcessor.java 37–50 | 查询关联申请，更新申请状态并尝试同步索引，索引异常进入日志 |

## 不应从参考代码推导的规则

- 拒绝重复通过并不能说明所有其他前态都允许通过。原驳回方法内也没有完整的前态检查。每个目标流程都需要自己的状态表。
- InvoiceRecord.java 115–119 的审核状态有 IgnoreDto，但未见 IgnoreUpdater。按当前框架筛选规则可能进入更新对象。实际旧系统的生成基类未核实。新增功能应核对 DTO、Updater、手写映射和权限四条写入路径。
- 原应用服务调用 execute() 后没有检查结果。需要核对当前框架保存返回值及回滚。普通 EventListener 也不能证明消息只在提交成功后发出或一定送达。

## 可执行样例的状态表

这是用于验证模式的合成需求。原系统票种、授权、发票状态和消息均未带入。

| 当前状态 | 命令 | 预期状态和事件 |
| --- | --- | --- |
| PENDING | 通过 | APPROVED，登记一次 ReviewDecided |
| PENDING | 驳回 | REJECTED，登记一次 ReviewDecided |
| APPROVED 或 REJECTED | 再次决策 | 拒绝，状态不变，不增加事件 |
| 任意 | 指定空目标或 PENDING | 拒绝，不登记事件 |

[Review 实体](demo/src/main/java/com/zdph/trial/domain/review/Review.java)封装前态判断，状态只提供读取方法。应用服务通过仓储保存，事件带主键与结果。示例继承版本字段，尚未做多线程竞争测试。

[approveOnlyOnce 和 cannotApproveRejected](demo/src/test/java/com/zdph/trial/ExampleTest.java)验证重复通过和驳回后再通过。监听器在内存中记录本地事件，未验证消息投递、生产权限和真实审计表。
