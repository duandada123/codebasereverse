# 20 个 IDEA 模板逐项评审

[迁移后的 XML](../01-framework/sources/settings/templates/phzd.xml) · [正文、变量、上下文及指纹](inventory/templates.json) · [试验说明](README.md)

以下记录原始输入。现行规则以[团队模板说明](README.md)为准。HSF 仅保留历史记录，不进入本期生成。

“试编”仅指抽取出来的按 ID 查询样例。原始模板没有整体通过编译认证。“交接”只使用方法签名。其他行是静态评审结果。

| 模板 | 用途 | 处理 | 输入及推导 | 适用条件与需要调整的地方 |
| --- | --- | --- | --- | --- |
| ph-entity | 实体 | 试编 | entity、package=currentPackage()、tableName | 使用实际框架导入，补 GenMapper 导入，首次生成后立即停用。表、字段、注解依物理设计选择。 |
| ph-rep | 仓储 | 试编 | entity | 补实体导入。仅在主键类型为 Long 且继承约定一致时复用。 |
| ph-service | 应用服务接口 | 试编 | entity | 仅保留需求明确的方法。示例只查详情。接口名含 I 前缀。 |
| ph-impl | 应用服务实现 | 试编 | entity、camelEntity=camelCase(entity) | 补异常、错误码和业务类型导入。原文默认 validStatus、创建失败返回 0、分页条件留空，禁止直接套用。 |
| ph-controller | HTTP 入口 | 试编 | entity、lowerEntity=camelCase(entity) | 仅选择确认的契约。显式绑定路径参数。与 HSF 转接入口同名，避免重复类。 |
| ph-mapper | 转换方法 | 交接 | entity | 仅参考 dtoToEntity 和 entityToVo 签名，在已有接口补充需要的方法。日期转换另核对。 |
| ph-enum | 枚举 | 按需 | name、first | 核对 BaseEnum、Optional 导入。代码值和显示名来自字典，删除示例占位值。 |
| ph-converter | 枚举持久化 | 按需 | entity、lowCase=camelCase(entity) | 原文未处理空枚举，未知编码会返回 null。确认空值、非法编码与 JPA 注册方式。 |
| iv | 字段 | 片段 | 无 | IgnoreVo 仅影响 VO 派生，按返回契约确定。 |
| ic | 字段 | 片段 | 无 | 同时排除 Updater 和 DTO。仅禁止修改时单用 IgnoreUpdater。 |
| fd | 字段 | 片段 | name | FieldDesc 名称来自字段说明。 |
| ap | 接口文档 | 片段 | name | ApiModelProperty 需要对应 Swagger 注解依赖。 |
| ao | 接口文档 | 片段 | a、b | ApiOperation 的标题和说明来自接口契约。 |
| am | 接口文档 | 片段 | 无 | ApiModel 用于手写模型。先检查生成器是否已添加。 |
| pm | HTTP 路由 | 片段 | a | PostMapping 的路径和请求类型由契约指定。 |
| gm | HTTP 路由 | 片段 | a | GetMapping 的路径和参数绑定由契约指定。 |
| enum-dict | 字典查询 | 待核 | entity、lowEntity=camelCase(entity) | 返回 JsonObject，与其他模板的 OpenAPIResponse 不同。核实公开范围和返回类型。 |
| ph-hsf-controller | HSF 转接 | 忽略 | entity、lowerEntity=camelCase(entity) | 依赖 HSF 接口、版本化路由与请求响应模型。和同名直接入口按契约择一。 |
| ph-hsf-service | HSF 接口 | 忽略 | entity | 需要 API 模块、版本和 DTO 契约。清理固定的“更新用户”注释。 |
| ph-hsf-impl | HSF 实现 | 忽略 | entity、lowerEntity=camelCase(entity) | 核实服务注册、分页起始值与四个转换方法。原 ph-mapper 未提供对应签名。 |
