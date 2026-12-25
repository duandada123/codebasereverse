# C0 Coding Skill 试用记录

日期：2026-11-06；状态：实现映射候选已输出，待确认后 C1。用户“继续”从 D6 推进当前 C0，使用 gx-ddd-coding；未开始业务编码。

## 实际工作与结果

[实现映射](c0-implementation-map.md) 明确单票审核通过与提交意图的输入、前态、幂等、返回、错误、具体计划类、数据约束、同事务事件顺序、投递恢复及 8 项验证计划。实体直接映射隔离数据库，不建立聚合容器、导航对象图或第二套持久化实体。

原框架提交为 5b333d5d24a162671773fd6c57317e06ed8f49ad。临时副本的未改动编译失败，定位两处父路径；路径调整后的离线构建缺公开依赖缓存；联网解析后选中 JPA 最小 reactor 编译成功。三个结果分别记录，未把修正后的成功称为原框架基线通过，原仓库工作区保持未修改。

公开依赖 spring-data-commons:2.1.14.RELEASE 已能由 Maven 解析，无需用户再提供该 JAR。旧 GX 基类及部署包不作为替代 SZ 坐标的伪依赖。codegen 与其他 starter 未构建，不扩大结论。

旧 InvoiceRecord 的 validStatus 初始 INVALID，存在独立有效／无效维护接口；其业务语义仍不足，C0 没有默认新增 VALID 审核守卫。审核资格由明确策略和已确认的待审合同承担，真实策略接入另行核验。

## 证据索引

- [未改动离线基线](c0-evidence/framework-baseline.json)／[日志](c0-evidence/framework-offline-build.log)。
- [临时路径补丁](c0-evidence/parent-relative-path-proposal.patch)／[调整离线探查](c0-evidence/framework-parent-path-probe.json)。
- [调整联网探查](c0-evidence/framework-online-probe.json)／[成功日志](c0-evidence/framework-online-probe.log)。
- [C0 静态完整性](c0-integrity.json)：引用、来源指纹、合同与验证映射；不证明业务行为通过。

脚本 scripts/check_invoice_c0_baseline.py 可重建未改动及路径调整后的离线探查；联网探查命令参数保存在 JSON，移除 -o 并加有界网络超时。日志内仓库 URL 脱敏；没有复制或展示账号密码。

## 验证状态

本轮仅通过调整后最小框架 compile，未执行任何 CT-01—CT-08 或 Java 业务测试。VC-06 框架适配推进为部分验证；生成器输出、业务模块、真实数据库及 MQ 仍未验证。其余 VC 项仍未执行，SV-08 也明确只计划验证生产者侧，不能称跨服务去重闭环完成。

未发现足以要求修改 coding skill 指令的新行为问题，因此本轮不改技能。框架 POM 缺陷、原业务疑点和 skill 行为问题分别记录。

按用户已选阶段方式及 [编码 skill](C:/Users/63059/.codex/skills/gx-ddd-coding/SKILL.md) 的“展示结果后等待确认”，当前停在 C0 具体方案。下一步是确认该切片合同后 C1，在独立工程实现并验证，不直接改动反编译系统。
