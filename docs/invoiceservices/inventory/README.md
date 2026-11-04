# 静态资产清单说明

源目录：`E:\work\gxzd\invoiceservices`。生成脚本：[Inventory-InvoiceSource.ps1](<E:/ai-work/codebase-reverse/scripts/Inventory-InvoiceSource.ps1>)。

```powershell
& 'E:\ai-work\codebase-reverse\scripts\Inventory-InvoiceSource.ps1' `
  -SourcePath 'E:\work\gxzd\invoiceservices' `
  -OutputPath 'E:\ai-work\codebase-reverse\docs\invoiceservices\inventory'
```

脚本读取源码，向输出目录生成索引，不修改源工程；相同输出目录中的生成文件会更新。

| 文件 | 内容和口径 |
| --- | --- |
| modules.csv | 10 个顶层工程、Java 文件数、main/test 数量、父 POM 坐标 |
| source-assets.csv | 898 个 Java 文件的模块、符号、粗分类、行数和 SHA-256；含测试、框架与 package-info |
| http-endpoints.md / .csv | 252 条本地 Controller 映射；含模块、HTTP 方法、路径、处理方法和源码行号 |
| entity-tables.csv | 30 个显式 `@Table(name=...)` 映射；不是所有数据库的物理表总量 |
| entity-fields.md / .csv | 291 个实体本类声明字段；不含基类继承字段，物理列名、SQL 类型和约束未核验 |
| automatic-triggers.csv | 62 条事件/订阅/启动注解和 Job/Runner/MessageListener 实现记录；一类可多条，不等于 62 个独立任务 |
| dependencies.csv | 顶层工程 POM 的直接 dependencies；不是解析后的 Maven 传递依赖树，也不含 profile 依赖和子 POM 全量依赖 |
| configuration-keys.csv | Java `@Value` 的配置键；不含配置值，也不等于全部 ConfigurationProperties 或 YAML 键 |
| sql-table-candidates.csv | SQL/JPQL 文本中的表或实体候选；含动态片段与误报，必须人工筛选 |
| summary.json | 数量汇总、生成时间和限制 |

正则索引用于发现和定位，不替代 Java AST、编译、数据库 DDL 或逐功能语义分析。HTTP 路径未加网关前缀，未补全从外部接口继承的映射。来源损坏、注解元编程、动态注册也可能影响识别结果。对象分类是按目录/注解的粗分类，尚未完成全部 DTO/VO/Event 的字段与消费者分析。

SQL 候选中的 `DB`、`handleMakingEvent` 和 `InvoiceReopenRecord` 等不能当作已确认物理表；分别可能来自动态查询片段、日志文字或 JPQL 实体。数据文档中的外部表清单已对主要条目做人工筛选。

当前覆盖结论：Java 文件扫描完成；主要业务链人工追踪完成；逐接口契约、逐功能需求、完整数据库物理模型及生产运行闭环未完成验证。这里不使用“全量功能逆向 PASS”作为结论。
