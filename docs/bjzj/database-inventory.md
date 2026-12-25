# 数据对象清单

38 处显式 ORM 表映射对应 31 个原始表名，其中包含不同模块的重复映射。另从 SQL 文件识别到 16 条建表语句。显式映射、SQL 候选和实际部署表结构需要分别核对。

| 表名 | 映射模块与实体 | 源码 |
| --- | --- | --- |
| `busi_appraise_page_link` | ccic-evaluate-service / AppraisePageLink | [AppraisePageLink](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/appraiseresult/AppraisePageLink.java:20>) |
| `busi_appraise_result` | ccic-evaluate-service / AppraiseResult<br>data-certificate-api / EntApplyAuth | [AppraiseResult](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/appraiseresult/AppraiseResult.java:38>)<br>[EntApplyAuth](<C:/Users/63059/Downloads/bjzj/bjzj/data-certificate-api/src/main/java/com/sinogale/data/certificate/common/entity/EntApplyAuth.java:12>) |
| `busi_appraise_result_data` | ccic-evaluate-service / CaptureData | [CaptureData](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/capture/CaptureData.java:22>) |
| `busi_appraise_result_data_ext` | ccic-evaluate-service / AppraiseResultDataExt | [AppraiseResultDataExt](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/appraiseresult/AppraiseResultDataExt.java:20>) |
| `busi_appraise_result_data_link` | ccic-evaluate-service / CaptureLinkRecord | [CaptureLinkRecord](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/capture/CaptureLinkRecord.java:21>) |
| `busi_appraise_result_detail` | ccic-evaluate-service / AppraiseResultDetail | [AppraiseResultDetail](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/appraiseresult/AppraiseResultDetail.java:27>) |
| `busi_appraise_result_detail_data_link` | ccic-evaluate-service / AppraiseResultDetailLink | [AppraiseResultDetailLink](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/appraiseresult/AppraiseResultDetailLink.java:20>) |
| `busi_certificate` | ccic-evaluate-service / CertificateInfo<br>data-certificate-api / Certificate | [CertificateInfo](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/certificate/CertificateInfo.java:30>)<br>[Certificate](<C:/Users/63059/Downloads/bjzj/bjzj/data-certificate-api/src/main/java/com/sinogale/data/certificate/common/entity/Certificate.java:11>) |
| `busi_certificate_check` | ccic-evaluate-service / CertificateCheck<br>data-certificate-api / BusiCertificateCheck | [CertificateCheck](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/certificate/CertificateCheck.java:24>)<br>[BusiCertificateCheck](<C:/Users/63059/Downloads/bjzj/bjzj/data-certificate-api/src/main/java/com/sinogale/data/certificate/common/entity/BusiCertificateCheck.java:12>) |
| `busi_certificate_enterprise_ref` | ccic-evaluate-service / CertificateEnterpriseRef | [CertificateEnterpriseRef](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/certificate/CertificateEnterpriseRef.java:22>) |
| `busi_certificate_history` | ccic-evaluate-service / CertificateHistoryInfo | [CertificateHistoryInfo](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/certificate/CertificateHistoryInfo.java:27>) |
| `busi_failure_reason` | ccic-evaluate-service / FailReason | [FailReason](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/certificate/FailReason.java:21>) |
| `busi_grade_certificate` | ccic-evaluate-service / GradeCertificate | [GradeCertificate](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/certificate/GradeCertificate.java:32>) |
| `busi_grade_certificate_detail` | ccic-evaluate-service / GradeCertificateDetail | [GradeCertificateDetail](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/certificate/GradeCertificateDetail.java:31>) |
| `busi_grade_certificate_detail_ref` | ccic-evaluate-service / GradeCertificateDetailRef | [GradeCertificateDetailRef](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/certificate/GradeCertificateDetailRef.java:21>) |
| `busi_idx_rule` | ccic-demo / IdxRule<br>ccic-evaluate-service / IndexRule | [IdxRule](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-demo/ccic-demo/src/main/java/com/ccic/demo/domain/IdxRule.java:19>)<br>[IndexRule](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/index/IndexRule.java:25>) |
| `busi_idx_warehouse` | ccic-evaluate-service / Index | [Index](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/index/Index.java:24>) |
| `busi_idx_warehouse ` | ccic-demo / IdxWarehouse | [IdxWarehouse](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-demo/ccic-demo/src/main/java/com/ccic/demo/domain/IdxWarehouse.java:12>) |
| `busi_mid_holiday` | ccic-demo / MidHoliday | [MidHoliday](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-demo/ccic-demo/src/main/java/com/ccic/demo/domain/MidHoliday.java:19>) |
| `busi_standard` | ccic-evaluate-service / Standard | [Standard](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/standard/Standard.java:25>) |
| `busi_standard_capture_link` | ccic-evaluate-service / StandardCaptureLink | [StandardCaptureLink](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/standard/StandardCaptureLink.java:20>) |
| `busi_standard_data_capture_conf` | ccic-demo / BusiStandardDataCaptureConf<br>ccic-evaluate-service / CaptureConf | [BusiStandardDataCaptureConf](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-demo/ccic-demo/src/main/java/com/ccic/demo/domain/BusiStandardDataCaptureConf.java:18>)<br>[CaptureConf](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/capture/CaptureConf.java:15>) |
| `busi_standard_group` | ccic-evaluate-service / StandardGroup | [StandardGroup](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/standard/StandardGroup.java:16>) |
| `busi_standard_idx` | ccic-demo / StandardIdx<br>ccic-evaluate-service / StandardIndex | [StandardIdx](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-demo/ccic-demo/src/main/java/com/ccic/demo/domain/StandardIdx.java:12>)<br>[StandardIndex](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/standard/StandardIndex.java:29>) |
| `busi_standard_rule` | ccic-evaluate-service / StandardRule | [StandardRule](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/standard/StandardRule.java:21>) |
| `ent_apply` | ccic-evaluate-service / EntApply<br>data-certificate-api / EntApply | [EntApply](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/entapply/EntApply.java:30>)<br>[EntApply](<C:/Users/63059/Downloads/bjzj/bjzj/data-certificate-api/src/main/java/com/sinogale/data/certificate/common/entity/EntApply.java:11>) |
| `information_schema.COLUMNS` | ccic-demo / Columns | [Columns](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-demo/ccic-demo/src/main/java/com/ccic/demo/domain/Columns.java:16>) |
| `information_schema.TABLES` | ccic-demo / Tables | [Tables](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-demo/ccic-demo/src/main/java/com/ccic/demo/domain/Tables.java:16>) |
| `pc_online_feedback` | data-certificate-api / PcOnlineFeedbackUser | [PcOnlineFeedbackUser](<C:/Users/63059/Downloads/bjzj/bjzj/data-certificate-api/src/main/java/com/sinogale/data/certificate/common/entity/PcOnlineFeedbackUser.java:14>) |
| `pub_category_data` | data-certificate-api / PubCategoryData | [PubCategoryData](<C:/Users/63059/Downloads/bjzj/bjzj/data-certificate-api/src/main/java/com/sinogale/data/certificate/common/entity/PubCategoryData.java:12>) |
| `source_ent_apply` | data-certificate-api / SourceEntApply | [SourceEntApply](<C:/Users/63059/Downloads/bjzj/bjzj/data-certificate-api/src/main/java/com/sinogale/data/certificate/common/entity/SourceEntApply.java:12>) |

## SQL 建表来源

脚本目录包含“已执行”和“未执行”分类，此处登记文件内容，实际环境执行情况需由数据库或迁移记录确认。

| 表名 | 脚本 |
| --- | --- |
| `mbpm.busi_standard_group` | [ccic-evaluate-service/脚本/生产/已执行/已执行脚本_20221115.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/已执行/已执行脚本_20221115.sql:43>) |
| `busi_appraise_result_data_ext` | [ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:6>) |
| `busi_appraise_page_link` | [ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:24>) |
| `busi_mid_cert_safety_person` | [ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:481>) |
| `busi_mid_consulting_rating` | [ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:640>) |
| `busi_mid_exchange_rate` | [ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:666>) |
| `busi_mid_industry_structure` | [ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:856>) |
| `busi_mid_major_event_standard` | [ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:878>) |
| `busi_mid_project_person_allocation` | [ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:897>) |
| `busi_mid_project_rating` | [ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:983>) |
| `data_accept_record` | [data-intf-api/sql/init_tables.sql](<C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/sql/init_tables.sql:24>) |
| `data_push_record` | [data-intf-api/sql/init_tables.sql](<C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/sql/init_tables.sql:49>) |
| `ent_apply_accept_info` | [data-intf-api/sql/init_tables.sql](<C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/sql/init_tables.sql:74>) |
| `ent_apply_accept_record` | [data-intf-api/sql/init_tables.sql](<C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/sql/init_tables.sql:97>) |
| `ent_apply_results_push_info` | [data-intf-api/sql/init_tables.sql](<C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/sql/init_tables.sql:111>) |
| `ent_appraise_push_record` | [data-intf-api/sql/init_tables.sql](<C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/sql/init_tables.sql:127>) |

全部 SQL 引用另存[表名词法候选](inventory/table-candidates.csv)。2,208 条为出现位置数，包含重复引用、schema 限定名和待剔除误匹配。该数字不可作为物理表数量。实体字段候选见[字段清单](inventory/field-candidates.csv)。
