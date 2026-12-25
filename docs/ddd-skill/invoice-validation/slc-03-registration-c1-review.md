# SLC-03 C1 交易登记

2026-11-06，交易登记在现有 SZ/JPA 验证工程实现。应用入口按可信来源授权，使用支付分类和销方规则计算可开金额，在同一事务保存登记和项目。[C0 实现映射](slc-03-c0-registration.md)

用 Java 8 执行 `mvn -o -B -pl invoice-approval-pilot -am clean test`。9 项登记测试和原有 34 项回归全部通过。已归档九份 Surefire 报告的结果和 104 个构建及源码文件指纹，其中 40 个框架文件与上一阶段一致。[测试证据](slc-03-registration-c1-evidence/test-results.json)

## 设计与实现

| 设计 | 实际实现 | 可观察行为 |
| --- | --- | --- |
| UC-02、BEH-03、IM-02 | OrderRegistrationService.register、OrderRegistrationAccessPolicy、RegistrationTrade | 从可信调用身份取得来源，核对交易类型和组织，规范化支付行后按来源、交易类型、交易流水查询 |
| AG-01、INV-01 | RegistrationPlan、OrderApplyRecord、OrderApplyInvoiceItem | 用 BigDecimal 分别求可开和不可开金额，按商品汇总可开项目，保存规则版本、销方、输入、可开行和项目税务属性 |
| TX-01 | OrderRegistrationService 的事务模板与两个 JPA Repository | 先生成登记 ID，再按 ID 保存独立项目。登记初态为 NOT_MAKE_OUT，无申请归属，处理代次为 0 |
| INV-16 | 复合唯一约束、规范化载荷比较和失败事务后的读取 | 等值请求返回已有登记与历史金额。同键异载荷返回业务冲突。竞争失败的一方回滚后在新事务读取胜者 |

逻辑聚合的写入经登记服务统一执行。项目以登记 ID 关联，重放只读取登记根。兼容验证工程已有已占用登记的测试路径，新增来源字段允许旧 fixture 为空，旧登记的归属守卫可处理空值。[实现入口](../../../validation/invoice-ddd-pilot/invoice-approval-pilot/src/main/java/com/sgcc/ywzt/invoice/domain/applyrecord/domainservice/OrderApplyRecordDomainService.java)

## 实际验证

| 检查 | 结果 |
| --- | --- |
| RG-01 首次登记 | 保存可信来源、交易字段、规则版本和销方，初始有效且未开票，无申请归属 |
| RG-02 支付组成 | 两个可开项目共计 31.13001，不可开支付共计 0.1，登记与项目加总一致 |
| RG-03 授权和校验 | 拒绝无权来源或组织、缺失分类或商品规则、无效规则快照、重复支付行引用及无效金额，无部分写入 |
| RG-04 等值重放 | 调换支付顺序、改变等值十进制文本及更新配置后，返回原登记和原金额。重放重新校验授权，无规则重算 |
| RG-05 同键异载荷 | 修改支付或组织触发冲突。冲突和等值重放均保留已占用登记的归属、状态、代次和版本 |
| RG-06 跨来源 | 两个独立授权来源可使用同一交易流水，各自保存登记与项目 |
| RG-07 全部不可开 | 保留登记与不可开金额，可开金额为零，项目为空 |
| RG-08 事务回滚 | 数据库拒绝第二个项目后，登记及第一个项目一并回滚。撤销测试约束后可重新登记 |
| RG-09 并发及回归 | 两笔同载荷并发共用一个登记 ID，同键异载荷仅胜者保存。两组竞争均触发复合唯一约束。34 项既有测试通过 |

首次构建在并发测试的身份清理方法名处编译失败。修正为 `clearIdentity()` 后重跑完整构建，全部通过。

## 接入边界

本轮使用 H2、测试授权和显式规则快照。金额按同币种正额支付精确求和。真实接入仍需确认可信来源及稳定支付行标识、历史交易编号和唯一键迁移、CF-03 金额口径、退补与折扣规则。正式申请占用、ES 投影和外部事件承接由各自切片验证。

编码 skill 的 C1 约定为“完成后等待评审”。下一阶段复核当前实现与证据，交付交易登记 C2 验收及下一切片入口。[gx-ddd-coding](C:/Users/63059/.codex/skills/gx-ddd-coding/SKILL.md)
