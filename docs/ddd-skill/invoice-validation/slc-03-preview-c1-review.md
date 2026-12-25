# SLC-03 C1 开票预览

2026-11-06，单笔登记的电子普票预览已在 SZ/JPA 隔离工程实现。调用方可从已登记交易创建预览，并按预览 ID 读取已保存的票头和票项。[C0 实现映射](slc-03-c0-preview.md)

用 Java 8 执行 `mvn -o -B -pl invoice-approval-pilot -am clean test`，新增 7 项预览测试和原有 43 项回归全部通过。已归档十份 Surefire 报告的结果和 114 个构建及源码文件指纹，40 个框架文件与上一阶段一致。[测试证据](slc-03-preview-c1-evidence/test-results.json)

## 实现对应

| 设计 | 实现 | 可观察行为 |
| --- | --- | --- |
| UC-04、SC04-01、BEH-05 | InvoicePreviewService.create、InvoicePreview、InvoicePreviewItem | 按登记 ID 加载可开项目，核对精确金额合计。保存购方抬头、销方、规则版本、币种及项目税务快照 |
| SC04-02、IM-04 | InvoicePreviewAccessPolicy、OrderApplyRecord.canPreview、PreviewError | 创建校验操作权和登记范围，再检查当前登记资格。缺金额或项目、无效输入和非法状态得到相应业务错误 |
| BR-07、INV-16 | InvoicePreviewService.read、InvoicePreviewView | 查询重新校验预览与登记范围，返回已有快照。登记后续被占用时，授权查询继续可用 |
| 同事务保存 | OrderApplyRecordRepository.findForPreview、两个预览 Repository | 创建时锁定一笔登记，先保存票头再保存票项。预览实体通过 ID 关联，事务失败整体回滚 |

预览保存在独立的 JPA 表，票头带登记 ID，票项带预览 ID。创建入口用一个事务直接协调保存，未注册新的 EVT-02 订阅者。登记状态、申请归属、代次和版本保持原值。查询使用只读事务，校验访问范围后才加载票项。不存在与越权共用 `NOT_ACCESSIBLE` 返回。[实现入口](../../../validation/invoice-ddd-pilot/invoice-approval-pilot/src/main/java/com/sgcc/ywzt/invoice/domain/invoicerecord/domainservice/InvoiceRecordDomainService.java)

## 实际验证

| 检查 | 结果 |
| --- | --- |
| PV-01 登记到预览 | 从真实登记入口产生两项可开项目。预览可按 ID 查询，金额 30.13001 与两项目合计相符，保存原币种、销方、税率及规则版本 |
| PV-02 授权 | 未认证、缺操作权限、缺登记范围或缺预览范围时拒绝访问。无权读取与不存在返回同一错误 |
| PV-03 资格与输入 | 无效票种、空抬头、不存在、无效或非未开票登记被拒绝。零金额、缺少项目及合计不符有对应错误 |
| PV-04 副作用 | 创建后登记仍未占用，版本未变化。正式申请、审核决定和渠道投递意图无新增 |
| PV-05 重复及历史 | 再次预览生成独立 ID，规则更新后仍沿用登记快照。模拟正式占用后，新预览被拒绝，历史预览仍可按权限读取 |
| PV-06 回滚 | H2 的 `pv06_block_second` 约束拒绝第二个项目，票头和第一个项目共同回滚。移除约束后可重新创建 |
| PV-07 并发及回归 | 另一连接尝试更新已被预览锁定的登记，H2 返回锁超时 50200。预览提交后同一更新成功，随后创建按最新状态拒绝。原有 43 项回归通过 |

## 接入边界

使用 H2 与显式测试授权，正式占用由测试 SQL 模拟。首轮票种为电子普票，购方抬头按验证库列长限制为 128 个字符。生产授权适配、预览保留期限、清理及接口重试去重留待确认。税额、价税拆分、分票和正式申请的 TX-02 占用各自验收。

编码 skill 的 C1 约定为“完成后等待评审”。下一阶段复核实现与证据，交付预览 C2 验收与正式申请切片入口。[gx-ddd-coding](C:/Users/63059/.codex/skills/gx-ddd-coding/SKILL.md)
