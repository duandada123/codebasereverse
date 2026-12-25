# 发票验证工程与发票中心样例对照

2026-11-13，按发票中心样例调整 `invoice-approval-pilot`。原验证代码采用顶层应用服务和按流程划分的包。本次按业务对象归置源码，根包采用 `com.sgcc.ywzt.invoice`。[发票中心样例](E:/work/gxzd/invoiceservices/gx-invoice-centersrv/src/main/java/com/sgcc/ywzt/invoice)

| 职责 | 调整后的代码 |
| --- | --- |
| 登记与可开项目 | `domain.applyrecord`。`OrderApplyRecordDomainService.handleOrderApply` 编排规则、重放和事务，`OrderApplyRecordServiceImpl` 持久化登记与项目 |
| 审核与红蓝票 | `domain.invoicerecord`。领域服务编排审核、结果和重开，`InvoiceRecordServiceImpl` 执行实体行为及保存 |
| 预览 | `InvoiceRecordDomainService.previewInvoice` 与 `getPreviewInvoice`。`InvoicePreviewServiceImpl` 保存和读取预览快照 |
| 审核后续 | `domain.invoicerecord.event.InvoiceRecordEventProcessor` 承接审核事件 |
| 请求、授权与投递 | 请求绑定归 `domain.request`。授权及规则适配归 `infrastructure.facade`，投递归 `infrastructure.mq` |

实体、Repository、状态枚举与转换器采用各自文件。输入和输出按 DTO、VO 命名。调用方应以调整后的包名和方法签名为准。[工程入口](../../../validation/invoice-ddd-pilot/README.md)

验证工程采用 SZ 依赖和 H2，预览快照、投递记录及红蓝票承接是本案例已有的业务设计。保存方法继续显式传播数据库异常，避免框架通用创建和更新链把异常转成空结果。跨对象写入沿用已验证的事务边界。使用同样风格在真实 GX 工程生成代码时，依赖与框架 API 需依据目标 POM 适配。[编码约定](../../../skills/gx-ddd-coding/references/invoice-center-style.md)

使用 Java 8 执行 `mvn -o -B -pl invoice-approval-pilot -am clean test`。与预览 C1 基线逐项核对，原 50 个测试方法全部通过，40 个框架文件指纹一致。历次切片报告保留当时类名和源码指纹，其中链接已指向当前实现。[本轮测试证据](invoice-center-style-test-results.json)
