# 02 · 主表与明细的原子写入

对应 S03、S07。适用于同一数据源下，表头和全部明细必须共同成功的场景。先决定主记录定位键、明细合并键、金额精度、空集合规则和重放语义。

## 参考实现

1. 发票服务 OrderApplyRecordServiceImpl.java 79–89 加载申请，检查存在性与金额。OrderApplyRecord.java 167–175 检查前态，改变开票状态并登记事件。
2. MakeOutInvoiceEventProcessor.java 68–74、102–181 接收事件，创建票据主记录，按票种处理附加信息，读取原申请明细，逐行绑定主记录 ID，最后保存关联记录。84–92 行另有搜索索引更新。
3. InvoiceRecordServiceImpl.java 73–95、InvoiceRecordRepository.java 12 以批次、序号、组织定位主记录。若已存在，通过 InvoiceRecord.java 256–258 的行为累加金额。
4. InvoiceRecordItemServiceImpl.java 38–52、InvoiceRecordItemRepository.java 11 以主记录 ID 和商品码定位明细。InvoiceRecordItem.java 50–57 初始化数量或累加数量和金额。

## 选用原则

| 必须由需求决定的事项 | 代码实现与核验 |
| --- | --- |
| 相同商品的两行是保留、合并还是拒绝 | 在设计中显式给出分组键。名称、税率或单位不同时，不得仅凭商品码合并 |
| 哪些写入必须同时成功 | 单一应用服务方法声明本地事务，写入失败向外传播。核对保存返回值、主键及数据库约束 |
| 同一请求再次到达的结果 | 同一请求内部的行合并与请求幂等分开设计。累加金额本身不能防止重复入账 |
| 是否涉及外部副作用 | 单独定义搜索索引、消息、外部调用的时机、失败与恢复策略。仅凭监听器和事务注解无法确认原系统整体原子性 |

原明细服务第 51 行同样读取保存前的 Optional。处理空值和失败时不能简单沿用原返回值。参考工程的真实 DDL、事务传播和并发执行结果未核实。

## 可执行样例

[提交接口](demo/src/main/java/com/zdph/trial/domain/review/application/IReviewService.java) · [事务实现](demo/src/main/java/com/zdph/trial/domain/review/application/ReviewServiceImpl.java) · [明细约束](demo/src/main/java/com/zdph/trial/domain/review/ReviewLine.java) · [集成测试](demo/src/test/java/com/zdph/trial/ExampleTest.java)

示例限定一次提交创建一张审核单，行金额为正，最多精确到分，不做隐式舍入。请求内同码累加，保存表头后以其 ID 写入行，数据库约束同一表头下的编码唯一。

- mergeLinesAndCheckTotal 将 A 的 1.10 和 0.20 合并为 1.30，B 为 2.00，最终两行合计 3.30。
- failedSecondLineRollsBackHeaderAndFirstLine 让第二行编码超出列长度，触发 H2 的 22001。测试自身不加事务，异常返回后重新统计表头和明细，二者均与提交前相同。

样例只验证本地事务。未提供跨请求防重、跨数据库事务或发票重开功能。
