# 源码资产台账

范围为整个用户提供目录，排除 .idea、.git、target 和 node_modules，分别对应 IDE 元数据、版本控制内部数据、构建产物及第三方依赖。根目录两个 .iml 文件登记为元数据。

| 清单 | 记录数 | 解释 |
| --- | ---: | --- |
| [source-files.csv](inventory/source-files.csv) | 1282 | 文件路径、大小及 SHA-256，覆盖全部范围内文件 |
| [java-assets.csv](inventory/java-assets.csv) | 1158 | 每个 Java 文件一行，包含类型、包、候选类别及测试标记 |
| [interfaces.csv](inventory/interfaces.csv) | 122 | 服务端及 Feign 路由声明 |
| [automatic-entries.csv](inventory/automatic-entries.csv) | 23 | 事件、调度、启动及测试入口候选 |
| [data-access-candidates.csv](inventory/data-access-candidates.csv) | 88 | 含 Repository、SQL Mapper 与对象转换 Mapper，尚未逐一语义分类 |
| [table-candidates.csv](inventory/table-candidates.csv) | 2208 | 显式表映射与 SQL 词法候选位置，含重复和误匹配 |
| [field-candidates.csv](inventory/field-candidates.csv) | 1599 | Java 字段候选，不等于物理字段集合 |
| [config-keys.csv](inventory/config-keys.csv) | 704 | 配置定义键和 Java 引用位置，省略配置值 |
| [pom-dependencies.csv](inventory/pom-dependencies.csv) | 116 | 父 POM、直接及依赖管理声明 |
| [rule-classes.csv](inventory/rule-classes.csv) | 562 | rule 目录中的类，包含工具、模板和具体规则 |
| [rule-comparison.csv](inventory/rule-comparison.csv) | 253 | 两处同名具体规则的逐字节与逐行比较 |
| [ddl-tables.csv](inventory/ddl-tables.csv) | 16 | SQL 建表语句 |
| [ddl-fields.csv](inventory/ddl-fields.csv) | 145 | 建表字段原文 |

清单由[扫描脚本](../../scripts/inventory_bjzj.py)生成。记录状态是已发现，功能归属和运行证明尚未全部完成。扫描使用词法规则，已去除注释，但对继承方法、动态 SQL、条件 Bean 和外部注入的识别仍有边界。
