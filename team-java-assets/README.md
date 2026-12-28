# 团队 Java 研发资产收集

这里保存团队的原始输入。先准备一套版本一致、能够复现的开发环境和一个完整功能。可直接放入原件的副本，或在对应目录用 Markdown 记录已有路径、版本和运行命令。大型仓库只需登记一次，并在其他分类中标出具体子路径。

## 从原工程使用研发资产

本目录随 codebasereverse 一起提交。换机先读[项目交接](../docs/project-management/README.md)。

- [独立 Skill 源码](../skills/team-java-codegen/SKILL.md)以仓库当前版本为准，已在 04 阶段发布基线上补充逻辑聚合分包规则。安装时复制整个 team-java-codegen 目录，或直接把该目录作为验证脚本的参数。
- 01-framework/sources/ 存放本地原件和框架快照，未随本仓库提交。新环境需提供 com.bjzdph 构件和离线依赖。构件版本与校验信息见[生成器清单](04-code-generator/inventory/processors.json)。涉及原始资料的链接仅在配置了本地副本的环境中有效。
- 业务工程和测试输出写在独立临时目录。已具备 JDK 8、Maven、Python 及缓存依赖时，从本目录执行以下命令即可复验标准样例。

~~~powershell
python -B -X utf8 ./05-examples/verify.py ../skills/team-java-codegen
~~~

## 首批材料

| 目录 | 最有用的原始材料 |
| --- | --- |
| [01-framework](01-framework/) | 框架源码或可访问位置、提交号、父构建文件、实际依赖版本和构建命令 |
| [02-scaffold](02-scaffold/) | 可运行的空白工程、初始化命令、参数、预期目录结构 |
| [03-live-templates](03-live-templates/) | IDE 导出的模板定义、变量表达式、依赖脚本、一组展开前后的代码 |
| [04-code-generator](04-code-generator/README.md) | 自研注解、处理器、注册与构建配置、Lombok 版本与配置、示例输入和产物 |

## 选择一个真实功能

优先选择有主子表、状态迁移及事务的功能。将下面几项对应到同一个版本。保留样例的原目录结构，便于追踪依赖。

| 目录 | 收集内容 |
| --- | --- |
| [05-examples](05-examples/README.md) | 完整功能的入口、业务实现、持久化代码及认可的写法 |
| [06-standards](06-standards/) | 现有规范、格式化和代码检查配置、明确禁止的写法 |
| [07-database](07-database/) | 该功能的数据库物理设计、DDL、索引、约束与迁移文件 |
| [08-requirements](08-requirements/) | 已确认需求、领域设计、技术建议和验收场景 |
| [09-testing](09-testing/) | 原始测试、初始化数据、运行命令与预期结果 |
| [10-documents](10-documents/) | 已有框架说明、开发手册及已知限制 |

若某项材料暂缺，可先分析已有内容。生成用的技术标准和案例特例需分别核对。共享时使用可替换的环境配置。

## 继续提炼

在 codebasereverse 根目录打开工作会话，先读[交接记录](../docs/project-management/README.md)中的当前进度，再核对 05 样例的业务证据和评审问题。各阶段 README 中的相对命令以各自所在目录为起点。
