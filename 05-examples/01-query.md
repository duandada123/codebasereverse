# 01 · 字典详情与条件分页

对应建设方案 S01、S02。适用于单对象读取、可选等值条件、固定排序。入口存在独立契约时，先完成请求和响应转换。只在允许直接公开查询对象与 VO 时选择内置 Controller。

## 参考实现

| 发票服务定位 | 实际职责 |
| --- | --- |
| ConfigDict.java 16–37 | 字典实体声明四类生成注解。dictKey 标为 QueryItem |
| ConfigDictController.java 49–72 | 把外部查询请求转成领域查询对象，复制分页参数并将 VO 转成外部响应。详情通过 ID 读取 |
| ConfigDictMapper.java 17–33 | 手写映射签名，日期和枚举转换由辅助类参与 |
| ConfigDictServiceImpl.java 57–72 | 详情缺失抛出异常。按键拼 QueryDSL 条件，输入页码减一后交给 PageRequest，按创建时间倒序 |
| ConfigDictRepository.java 9–18 | 继承 BaseRepository，并声明按键和值读取的定向方法 |

## 应当保留的分工

1. 从需求列出允许查询及允许返回的字段。QueryItem 只决定查询对象的形状，具体谓词和数据权限仍需实现。
2. 由服务完成页码换算，规定空条件给出什么范围。排序值相同的记录需要稳定的次排序键。
3. 若调用方依赖外部 Response、PageResult、错误码或排序参数，按接口约定映射。原实现把 sorts 传给服务，但服务固定按 createdAt 排序。应核对契约后再决定是否接受自定义排序。

## 易误用的写法

- 原服务第 70 行在判断键是否为空前先对 getBean() 解引用，空请求体中的 bean 需要单独处理。
- 原服务第 41–47 行用保存前的 Optional 决定返回值。走新增分支时即使保存成功也返回 0。若业务要求返回新 ID，应使用保存结果，并明确空结果如何处理。
- 查询与写入分开授权。上游没有新增需求时，不生成写入入口。

## 可执行样例

[输入计划](demo/dictionary.json) → [实体](expanded/com/zdph/trial/domain/dictentry/DictEntry.java) → [服务实现](expanded/com/zdph/trial/domain/dictentry/application/DictEntryServiceImpl.java) → [HTTP 入口](expanded/com/zdph/trial/controller/DictEntryController.java)。

本例仅生成详情和分页。示例数据没有租户隔离，未传键时允许全量分页。按 createdAt 和 id 倒序排列。示例直接返回 Page，不能用于要求其他响应结构的接口。

[filterPageAndExcludeWrites](demo/src/test/java/com/zdph/trial/ExampleTest.java) 插入 A、A、B，按 A 查询第一页，每页一条。断言总数为 2，返回一条 A，新增路径返回 404。未覆盖真实鉴权与原系统的接口兼容性。
