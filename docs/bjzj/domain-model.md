# 业务对象、状态与数据关系

## 评价核心的对象

| 对象 | 已观察职责 | 显式物理表 |
| --- | --- | --- |
| EntApply | 一次企业评价申请，记录信用代码、来源、申请标识及相关企业资料 | ent_apply |
| AppraiseResult | 某申请在某标准下的评价结果，分别保存自动、人工和最终结论 | busi_appraise_result |
| AppraiseResultDetail | 指标级自动及人工分数、结论、审核标记和说明 | busi_appraise_result_detail |
| AppraiseResultDetailLink | 评价明细与依据数据之间的关联 | busi_appraise_result_detail_data_link |
| CaptureConf | 采集 SQL、实体标识、属性与展示映射 | busi_standard_data_capture_conf |
| CaptureLinkRecord | 某标准评价结果的采集配置关联 | busi_appraise_result_data_link |
| CaptureData | 采集到的 JSON 数据快照和来源主键 | busi_appraise_result_data |
| Standard、StandardGroup | 评价标准与标准组 | busi_standard、busi_standard_group |
| StandardIndex、StandardCaptureLink | 标准指标结构与采集项关系 | busi_standard_idx、busi_standard_capture_link |
| Index、IndexRule、StandardRule | 指标库、规则源码或表达式以及标准级计算规则 | busi_idx_warehouse、busi_idx_rule、busi_standard_rule |
| CertificateInfo、CertificateHistoryInfo | 基础证书及历史信息 | busi_certificate、busi_certificate_history |
| GradeCertificate、GradeCertificateDetail | 等级证书票头及标准评价维度的证书明细 | busi_grade_certificate、busi_grade_certificate_detail |
| GradeCertificateDetailRef | 等级证书与明细的关联 | busi_grade_certificate_detail_ref |
| CertificateEnterpriseRef | 企业、证号、标准组和证号版本关联 | busi_certificate_enterprise_ref |
| CertificateCheck | 用于结果或证书查询校验的记录，保存 UUID 和 MD5 等信息 | busi_certificate_check |

表名由实体注解核对。上表按业务职责分组，完整的注解映射见[数据对象清单](database-inventory.md)，全部 Java 文件和类型候选见[对象清单](inventory/java-assets.csv)。

## 主要关系

```mermaid
erDiagram
    ent_apply ||--o{ busi_appraise_result : apply_id
    busi_standard ||--o{ busi_appraise_result : standard_id
    busi_appraise_result ||--o{ busi_appraise_result_data_link : result_id
    busi_appraise_result_data_link ||--o{ busi_appraise_result_data : appraise_result_data_link_id
    busi_appraise_result ||--o{ busi_appraise_result_detail : result_id
    busi_grade_certificate ||--o{ busi_grade_certificate_detail_ref : grade_certificate_id
    busi_grade_certificate_detail ||--o{ busi_grade_certificate_detail_ref : grade_certificate_detail_id
```

图根据 ID 字段和查询方法表达逻辑关联，多重性属于源码推断。完整数据库外键、索引和删除策略需结合实际 schema 核对。证书与企业、标准组及有效版本之间还存在服务层选择逻辑，不能仅以这张图判定唯一性。[字段候选](inventory/field-candidates.csv)

## 状态不能混用

| 维度 | 枚举及代码 | 含义 |
| --- | --- | --- |
| 评价业务状态 | ApplyStatusEnum，1 REGISTER、2 AUDIT_COMPELETED、3 WAIT_SUPPLEMENT、4 SUPPLEMENT_END、5 RECONFIRM | 未审核、审核完成、待补录、补录完成后再注册、再确认 |
| 任务执行状态 | RunStatusEnum，1 至 6 | 注册执行中、注册完成、注册失败、审核执行中、审核完成、审核失败 |
| 评价结论 | ResultEnum，-1 UNAPPRAISE、1 PASS、0 FAILED | 未评价、通过、不通过。自动、人工及最终结论分别保存在结果对象 |
| 证书有效及展示 | ValidStatus 等字段 | 有效性与是否展示分别存储，不能由结果 PASS 一项替代 |
| 来源任务与通知 | source_ent_apply 的 TASK_STATUS、result_notify_status 等 | 调度和外部协作使用的进度，需要按各任务 SQL 分别解释 |

AppraiseResult.init 初始化未评价并登记采集事件。autoBasicAppraise 只接受首次或补录完成的旧状态，按场景登记不同后续事件。autoGradeAppraise 同样检查旧状态，reviewGradeAppraise 要求 WAIT_SUPPLEMENT，人工通过时登记生成等级明细的事件。服务层还存在 Updater 和直接 SQL 更新路径，完整状态机需要将它们一起核对。[实体行为](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/appraiseresult/AppraiseResult.java:118)

## 与外部流程的关系

swf_cert_apply、swf_certificate_production 以及若干补录、资料确认对象属于流程协作数据。核心评价服务会直接写其中部分表，门户则通过 MBPM Feign 调用处理申请动作。这些路径提示评价与认证流程在数据层有较强协作，限界上下文与事务边界需结合缺失的流程服务确认。

本目录缺少准确版本的 BaseJpaAggregate 源码及完整目标数据库结构。继承主键、版本和审计字段的实际映射与所有表字段约束，继续按未知项保留。[依赖情况](dependencies.md) [已发现的 DDL 字段](database-schema.md)
