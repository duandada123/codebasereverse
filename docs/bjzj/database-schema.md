# 已发现 DDL 的字段设计

本页逐条列出 16 处建表语句中的 145 个字段定义。它们属于脚本快照，字段默认值与约束保留原文。评价核心其它表、实体继承字段、索引和实际 schema 的一致性仍需补证。

## mbpm.busi_standard_group

[ccic-evaluate-service/脚本/生产/已执行/已执行脚本_20221115.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/已执行/已执行脚本_20221115.sql:43>)

| 字段 | SQL 定义 |
| --- | --- |
| `table_id` | int(10) NOT NULL COMMENT '主键' |
| `group_name` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标准分组名称' |
| `group_key` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '标准分组关键值' |

## busi_appraise_result_data_ext

[ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:6>)

| 字段 | SQL 定义 |
| --- | --- |
| `table_id` | bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键' |
| `appraise_result_detail_id` | bigint(20) UNSIGNED NOT NULL DEFAULT 0 COMMENT '结果明细id' |
| `standard_idx_id` | int(11) NOT NULL COMMENT '标准指标关系主键' |
| `data_type` | tinyint(2) NOT NULL COMMENT '数据类型 1 源数据；2 中间数据；3 标准数据；' |
| `entity_class` | varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '数据标识KEY值，可与busi_appraise_page_link表的page_conf_key字段对应上' |
| `data_json` | text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '数据json' |
| `create_ts` | bigint(20) NOT NULL COMMENT '创建时间' |
| `update_ts` | bigint(20) NOT NULL COMMENT '更新时间' |

## busi_appraise_page_link

[ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:24>)

| 字段 | SQL 定义 |
| --- | --- |
| `table_id` | bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键' |
| `standard_idx_id` | int(11) NOT NULL COMMENT '标准指标关系主键' |
| `standard_id` | int(11) NOT NULL COMMENT '标准主键' |
| `data_type` | tinyint(2) NOT NULL DEFAULT 0 COMMENT '对应数据的类型 1: 源数据  2: 中间数据  3: 标准数据' |
| `page_conf_key` | varchar(24) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL DEFAULT '0' COMMENT '显示配置key值' |
| `page_conf_json` | text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '显示字段配置json串' |
| `create_ts` | bigint(20) NOT NULL COMMENT '创建时间' |
| `update_ts` | bigint(20) NOT NULL COMMENT '更新时间' |

## busi_mid_cert_safety_person

[ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:481>)

| 字段 | SQL 定义 |
| --- | --- |
| `table_id` | int(11) NOT NULL AUTO_INCREMENT COMMENT '主键' |
| `cert_seq` | varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资质序列' |
| `cert_type` | varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '资质类型' |
| `cert_lev` | varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '资质等级' |
| `standard_type` | tinyint(2) NOT NULL COMMENT '认证类型；1 咨询；2 材料；3 工程；4 通用' |
| `principal_num` | int(11) NULL DEFAULT NULL COMMENT '主要负责人数量' |
| `project_leader_num` | int(11) NULL DEFAULT NULL COMMENT '项目负责人数量' |
| `safety_officer_num` | int(11) NULL DEFAULT NULL COMMENT '安全员数量' |
| `create_ts` | bigint(20) NOT NULL DEFAULT 0 COMMENT '创建时间' |
| `update_ts` | bigint(20) NOT NULL DEFAULT 0 COMMENT '更新时间' |

## busi_mid_consulting_rating

[ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:640>)

| 字段 | SQL 定义 |
| --- | --- |
| `table_id` | bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键' |
| `credit_rating_type` | varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资信评价类别' |
| `lev` | varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '等级' |
| `professional_skill` | varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '专业技术力量' |
| `contract_performance` | varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '合同业绩' |
| `law_abiding_credit` | varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '守法信用记录' |
| `other_standard` | varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '其他标准' |
| `create_ts` | bigint(20) NULL DEFAULT NULL COMMENT '创建时间' |
| `update_ts` | bigint(20) NULL DEFAULT NULL COMMENT '更新时间' |

## busi_mid_exchange_rate

[ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:666>)

| 字段 | SQL 定义 |
| --- | --- |
| `table_id` | int(11) NOT NULL AUTO_INCREMENT COMMENT '主键' |
| `currency_code` | varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '币种编码' |
| `currency_cn` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '币种中文名称' |
| `currency_en` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '币种英文名称' |
| `exchange_rate` | decimal(20, 6) NOT NULL COMMENT '汇率' |
| `anti_exchange_rate` | decimal(20, 8) NULL DEFAULT NULL COMMENT '反向汇率' |
| `collect_date` | varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '采集时间' |
| `create_ts` | bigint(20) NOT NULL DEFAULT 0 COMMENT '创建时间' |
| `update_ts` | bigint(20) NOT NULL DEFAULT 0 COMMENT '更新时间' |

## busi_mid_industry_structure

[ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:856>)

| 字段 | SQL 定义 |
| --- | --- |
| `table_id` | int(11) NOT NULL AUTO_INCREMENT COMMENT '主键' |
| `policy_type_code` | tinyint(2) NULL DEFAULT NULL COMMENT '政策类型编码。1 鼓励类；2 限制类； 3 淘汰类' |
| `policy_type` | varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '政策类型' |
| `industry` | varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '行业' |
| `industry_key` | varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '行业编码' |
| `policy_content` | text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '政策内容' |
| `sort` | int(11) NULL DEFAULT NULL COMMENT '政策排序' |
| `create_ts` | bigint(20) NOT NULL DEFAULT 0 COMMENT '创建时间' |
| `update_ts` | bigint(20) NOT NULL DEFAULT 0 COMMENT '更新时间' |

## busi_mid_major_event_standard

[ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:878>)

| 字段 | SQL 定义 |
| --- | --- |
| `table_id` | int(11) NOT NULL AUTO_INCREMENT COMMENT '主键' |
| `event_type` | varchar(128) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '事件类型' |
| `event_standard` | text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '事件内容' |
| `create_ts` | bigint(20) NOT NULL DEFAULT 0 COMMENT '创建时间' |
| `update_ts` | bigint(20) NOT NULL DEFAULT 0 COMMENT '更新时间' |

## busi_mid_project_person_allocation

[ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:897>)

| 字段 | SQL 定义 |
| --- | --- |
| `table_id` | int(11) NOT NULL AUTO_INCREMENT COMMENT '主键' |
| `credit_type` | tinyint(2) NOT NULL COMMENT '资质类型' |
| `credit_type_desc` | varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '资质类型描述' |
| `industry_type` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '行业类型' |
| `professional_type` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '专业类型' |
| `professional_sub_type` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '专业子类型' |
| `credit_seq` | varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资质序列' |
| `design_type` | varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '设计类型' |
| `credit_lev` | varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '等级' |
| `due_num` | int(11) NULL DEFAULT NULL COMMENT '人数标准' |
| `create_ts` | bigint(20) NOT NULL DEFAULT 0 COMMENT '创建时间' |
| `update_ts` | bigint(20) NOT NULL DEFAULT 0 COMMENT '更新时间' |

## busi_mid_project_rating

[ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/脚本/生产/未执行/未执行脚本.sql:983>)

| 字段 | SQL 定义 |
| --- | --- |
| `table_id` | int(11) NOT NULL AUTO_INCREMENT COMMENT '主键' |
| `credit_type` | tinyint(2) NOT NULL COMMENT '资质类别 1-工程设计；2-工程勘察；3-工程监理' |
| `credit_type_desc` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '资质类别描述' |
| `credit_seq` | varchar(60) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资质序列' |
| `credit_sub_type` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资质子类别' |
| `credit_lev` | tinyint(2) NULL DEFAULT NULL COMMENT '资质等级 1-不分等级；2-甲级；3-乙级' |
| `credit_lev_desc` | varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '资质等级描述' |
| `credit_ability` | text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '资信能力' |
| `key_person` | text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '主要人员' |
| `project_performance` | text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '工程业绩' |
| `technological_lev` | text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '科技水平' |
| `contracting_scope` | text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '承包范围' |
| `remark` | text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '备注' |
| `create_ts` | bigint(20) NOT NULL DEFAULT 0 COMMENT '创建时间' |
| `update_ts` | bigint(20) NOT NULL DEFAULT 0 COMMENT '更新时间' |

## data_accept_record

[data-intf-api/sql/init_tables.sql](<C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/sql/init_tables.sql:24>)

| 字段 | SQL 定义 |
| --- | --- |
| `SEQ_NO` | int(11) NOT NULL AUTO_INCREMENT COMMENT '记录流水号' |
| `SYS_ID` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统编号（本方分配给外部系统的id号）' |
| `INTF_ID` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接口号' |
| `METHOD` | varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接口请求方法' |
| `URL` | varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接口请求路径' |
| `SRC_DATA_UUID` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统推送数据的主键' |
| `DATA` | varchar(2550) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '接收到的外部系统推送过来的数据(json)' |
| `ACCEPT_TIME` | datetime(0) NULL DEFAULT NULL COMMENT '接收时间 yyyy-MM-dd HH:mm:ss' |
| `CODE` | tinyint(255) NULL DEFAULT 1 COMMENT '请求响应状态，0 成功, 1 失败' |
| `MESSAGE` | varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '响应信息' |

## data_push_record

[data-intf-api/sql/init_tables.sql](<C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/sql/init_tables.sql:49>)

| 字段 | SQL 定义 |
| --- | --- |
| `SEQ_NO` | int(11) NOT NULL AUTO_INCREMENT COMMENT '记录流水号' |
| `SYS_ID` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统编号（本方分配给外部系统的id号）' |
| `INTF_ID` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接口号' |
| `METHOD` | varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接口请求方法' |
| `URL` | varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '接口请求路径' |
| `SRC_DATA_UUID` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '推送给外部系统的数据中的主键' |
| `DATA` | varchar(2550) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '推送给外部系统的数据(json)' |
| `PUSH_TIME` | datetime(0) NULL DEFAULT NULL COMMENT '推送时间 yyyy-MM-dd HH:mm:ss' |
| `CODE` | tinyint(255) NULL DEFAULT 1 COMMENT '请求响应状态，0 成功, 1 失败' |
| `MESSAGE` | varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '响应信息' |

## ent_apply_accept_info

[data-intf-api/sql/init_tables.sql](<C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/sql/init_tables.sql:74>)

| 字段 | SQL 定义 |
| --- | --- |
| `ACCEPT_UUID` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '本系统接收数据生成的uuid' |
| `APPLY_SOURCE_UUID` | varchar(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '外部系统申请数据主键' |
| `APPLY_DATE` | datetime(0) NULL DEFAULT NULL COMMENT '企业申请日期 yyyy-MM-dd' |
| `ENT_NAME` | varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '企业名称' |
| `ENT_UNICODE` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '统一社会信用代码' |
| `BUSINESS_CATEGORY` | varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '业务分类（建议采用双方交换用的统一码表）' |
| `ENT_INTRODUCTION` | varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '企业简介' |
| `MAIN_PRODUCT_OR_SERVICE` | varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '主要产品与服务' |
| `LEGAL_REPRESENTATIVE_NAME` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '企业法人代表姓名' |
| `CONTACT_PERSON_NAME` | varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人名称' |
| `CONTACT_PERSON_EMAIL` | varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人邮箱' |
| `CONTACT_PERSON_PHONE` | varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '联系人电话' |
| `ENT_CONTACT_ADDRESS` | varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '通讯地址' |
| `CREATE_TIME` | datetime(0) NULL DEFAULT NULL COMMENT '创建时间' |
| `STATUS` | int(2) NULL DEFAULT NULL COMMENT '数据状态，0 接受成功，1 待解析，2 已解析' |

## ent_apply_accept_record

[data-intf-api/sql/init_tables.sql](<C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/sql/init_tables.sql:97>)

| 字段 | SQL 定义 |
| --- | --- |
| `RECORD_ID` | int(11) NOT NULL AUTO_INCREMENT COMMENT '自增主键' |
| `APPLY_SOURCE_UUID` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '外部系统申请数据主键' |
| `DATA` | varchar(2550) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '外部系统推送的申请数据(json)' |
| `ACCEPT_TIME` | datetime(0) NULL DEFAULT NULL COMMENT '接收时间 yyyy-MM-dd HH:mm:ss' |
| `CODE` | tinyint(255) NULL DEFAULT 1 COMMENT '请求响应状态，0 成功, 1 失败' |
| `MESSAGE` | varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '响应信息' |

## ent_apply_results_push_info

[data-intf-api/sql/init_tables.sql](<C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/sql/init_tables.sql:111>)

| 字段 | SQL 定义 |
| --- | --- |
| `APPRAISE_SOURCE_UUID` | varchar(32) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '评价系统数据主键，用于申请系统反馈评价数据接收状态' |
| `APPLY_SOURCE_ID` | int(50) NULL DEFAULT NULL COMMENT '申请系统数据ID' |
| `COMPANY_NAME` | varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '企业名称' |
| `CREDIT_CODE` | varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '统一社会信用代码' |
| `APPRAISE_DATE` | datetime(0) NULL DEFAULT NULL COMMENT '评价日期 yyyy-MM-dd' |
| `APPRAISE_RESULT` | varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '本次评价结果编码，1 评价通过，2 评价不通过 \r\n' |
| `EXPIRY_DATE` | datetime(0) NULL DEFAULT NULL COMMENT '本次评价失效时间（如评价不通过，则没有失效时间）yyyy-MM-dd' |
| `CREATE_TIME` | datetime(0) NULL DEFAULT NULL COMMENT '创建时间' |
| `PUSH_STATUS` | int(1) NULL DEFAULT NULL COMMENT '推送状态码，-2 暂不推送，-1，待推送，0 成功，1 失败' |

## ent_appraise_push_record

[data-intf-api/sql/init_tables.sql](<C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/sql/init_tables.sql:127>)

| 字段 | SQL 定义 |
| --- | --- |
| `RECORD_ID` | int(11) NOT NULL AUTO_INCREMENT COMMENT '自增主键' |
| `APPRAISE_SOURCE_UUID` | varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '评价系统数据主键，用于申请系统反馈评价数据接收状态' |
| `APPLY_SOURCE_ID` | int(11) NULL DEFAULT NULL COMMENT '申请系统数据ID' |
| `DATA` | varchar(2550) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '推送外部系统的数据(json)' |
| `PUSH_TIME` | datetime(0) NULL DEFAULT NULL COMMENT '推送时间 yyyy-MM-dd HH:mm:ss' |
| `CODE` | int(255) NULL DEFAULT 1 COMMENT '请求响应状态，0 成功, 1 失败' |
| `MESSAGE` | varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '响应信息' |

