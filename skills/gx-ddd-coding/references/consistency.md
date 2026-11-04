# 事件、事务与按需加载

## 受控写入路径

每个写行为明确：核心操作对象、入口领域服务、规则、读取、查询／汇总、写集合、锁／约束、事务边界、事件及失败结果。允许成员分别查询保存，不允许凭实体有 Repository 就跳过所属聚合规则。

根版本只有在相关写入确实参与根版本更新／检查时才能保护成员并发。跨明细金额、数量或唯一性需要匹配的锁、约束或竞争机制；先查后写本身不提供并发保证。

事务可以位于应用服务或业务领域服务的实际受代理入口，写明唯一责任及传播。检查自调用绕过代理、多数据源、REQUIRES_NEW、异常类型和被吞异常；需要强一致时必须以失败试验验证整体结果。

## 本地同步事件

当前参考 BaseJpaAggregate 继承 Spring Data AbstractAggregateRoot。实体业务方法登记事实后，经所选版本支持的 Repository 保存调用发布事件，不能把“改了托管实体”直接等同“已发布事件”。JPA 脏检查、批量更新及直接 EntityManager 操作是否经过发布链需要分别核实。

同步 @EventListener 在默认派发方式下可共享发布线程事务上下文；使用异步执行器、@Async、不同数据源或新事务会改变语义。同聚合内必须同时成功的事件后续处理，需要在同一个尚未提交的事务中完成，且失败按约定触发整体回滚。

业务行为登记事件前须满足其局部前置条件；一个事务内的后续步骤完成后整体仍须满足聚合不变量。依赖次序时显式协调，不依赖多个监听器的偶然顺序。

不要把 JPA @PostPersist／@PostUpdate 生命周期回调等同于提交成功或可靠业务事件；不要把 registerEvent 等同立即投递。检查 flush、生成 ID、merge 返回对象及事件载荷的实际语义。

## 事务阶段与异步处理

@TransactionalEventListener 的阶段是设计决定：BEFORE_COMMIT 可参与提交前处理；默认 AFTER_COMMIT 不承担原事务回滚责任。提交后若需要写数据库，明确新的事务和失败恢复，不能依赖原事务残留资源。发布时没有事务的监听行为及 fallbackExecution 也要核实。

Guava EventBus／AsyncEventBus 是进程内机制，不能用于跨进程传输；线程切换不携带原数据库事务。跨服务使用真正的消息设施或其他明确的集成契约。

本地非关键通知可以按允许的丢失／重试语义简化；关键异步业务需要持久的失败发现与恢复。用明示载荷／标识或快照，不让异步处理依赖托管实体及懒加载上下文。

## 跨服务消息

逐场景选择可靠性方案并说明成本：本地提交与消息发送有故障窗口；直接发送、提交后发送都不自动提供原子可靠性。可采用项目支持的事务消息、outbox 或其他经过验证的机制，不无条件为所有事件新增基础设施。

记录请求／事件 ID、业务关联 ID、版本、生产者、订阅者、重复／乱序、超时查询、重试边界、补偿及人工干预。事件确认应与消费结果匹配，不因捕获异常就确认成功。

外部调用成功后本地事务回滚不能撤销外部事实。根据已确认业务设计保留请求、处理中状态及恢复线索，避免数据库锁跨远程调用长期占用。

## 检查证据

| 风险 | 有意义的检查 |
| --- | --- |
| 同聚合部分提交 | 在后续写入／同步监听中制造失败，验证涉及行全部回滚 |
| 并发破坏不变量 | 两个业务操作使用同一初始条件竞争，验证约束仍成立及冲突反馈 |
| 事件未发布 | 沿真实 Repository／脏检查路径分别验证事件发生次数 |
| 重复或晚到结果 | 相同事件重复、旧版本晚到时不重复副作用，不非法倒退 |
| 发送和提交不一致 | 验证选定机制能发现故障窗口并恢复，而不是只测发送成功 |

基础语义来源：[Spring Data 2.1 领域事件](https://docs.spring.io/spring-data/jpa/docs/2.1.18.RELEASE/reference/html/#core.domain-events)、[Spring 5.1 本地事件](https://docs.spring.io/spring-framework/docs/5.1.20.RELEASE/spring-framework-reference/core.html#context-functionality-events)、[Spring 5.1 事务事件](https://docs.spring.io/spring-framework/docs/5.1.20.RELEASE/spring-framework-reference/data-access.html#transaction-event)、[Guava EventBus](https://github.com/google/guava/wiki/EventBusExplained)。落地时仍以目标版本和实际配置验证。
