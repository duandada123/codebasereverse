# 静态索引口径

生成入口：[Inventory-OrderSource.ps1](<E:/ai-work/codebase-reverse/scripts/Inventory-OrderSource.ps1>)。它复用已有参数化 Java 扫描器，并追加 HSF、旧模型和资源扫描；不会重写发票系统报告。

```powershell
& 'E:\ai-work\codebase-reverse\scripts\Inventory-OrderSource.ps1' `
  -SourcePath 'E:\work\gxzd\orderservices' `
  -OutputPath 'E:\ai-work\codebase-reverse\docs\orderservices\inventory'
```

生成文件会覆盖该输出目录中的同名生成索引，源目录只读。

| 文件 | 数量与含义 |
| --- | --- |
| modules.csv | 10 个工程的文件数和父 POM |
| source-assets.csv | 1,263 个 Java 文件、粗分类、行数和 SHA-256，含生成源码及内部类导出 |
| resource-assets.csv | 82 个 POM/资源文件的路径、大小及 SHA-256；不复制配置值 |
| http-endpoints.md / .csv | 102 条本地 Controller 映射，未拼接网关前缀，也未补全外部接口继承映射 |
| hsf-bindings.csv | 显式 XML 中 13 条 provider、45 条 consumer；数量是绑定声明，不代表不同业务功能数 |
| rpc-methods.md / rpc-method-candidates.csv | 147 个候选公开方法；含可能的辅助方法，尚未按外部接口逐签名对齐 |
| entity-tables.csv | 20 个显式 JPA @Table 映射；非全部物理表 |
| entity-fields.md / .csv | 上述实体本类声明字段 355 个；不含基类继承字段，物理列/SQL类型/约束待核验 |
| legacy-model-fields.csv | entity 目录中无显式 @Table 的 53 个模型文件、1,909 个字段声明；含重复旧模型和 DTO 候选，不能直接据类名认定物理表 |
| sql-annotations.csv | 21 处 Java SQL 注解位置 |
| sql-table-candidates.csv | Java SQL/JPQL 的表或实体候选，需人工排除动态片段和非 SQL 文本 |
| mapper-statements.csv / mapper-table-candidates.csv | 本地 Mapper XML 中没有显式 CRUD 语句；CSV 当前只有表头/空内容，不代表 MyBatis-Plus 不执行 SQL |
| dependencies.csv | 顶层 POM 普通 dependencies，不是传递依赖树；不含 profile、插件或缺失父 POM 管理结果 |
| automatic-triggers.csv | 51 条事件/订阅/启动注解及 Job/Runner/MessageListener 实现记录；同类可能多条，非独立功能数 |
| configuration-keys.csv | Java @Value 中的配置键，不含值，也不是完整配置模型 |
| summary.json / supplement-summary.json | 生成时间、统计和限制 |

这些索引采用静态正则发现，不能代替 Java AST、编译或运行。Java、HSF XML、反编译内部类的重复内容可能同时被登记。JPA 字段、旧模型字段、SQL 候选是三种证据，不应直接相加成物理字段总量。

当前覆盖结论：文件登记与主要业务链梳理完成；完整接口契约、全量权限、逐功能规格、物理库表和全部异常分支尚未完成验证。本轮不声称达到“全量业务逆向 PASS”。
