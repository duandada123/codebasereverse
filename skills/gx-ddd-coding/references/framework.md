# 框架适配

## 依据与定位

公开参考仓库：[duandada123/pom-parent](https://github.com/duandada123/pom-parent)。本轮核对的本地副本为 `E:\work\gxzd\invoiceservices\pom-parent`，修订 `5b333d5`。路径和修订是参考线索，开始任务时重新核实。

该副本根 GAV 为 `com.sinogale:pom-parent:2.0.0-SNAPSHOT`，Java 8、Spring Boot 2.1.14.RELEASE，模块为 sz-commons、sz-codegen、sz-boot-starters。旧发票／订单使用的 `com.sgcc.ywzt`、`com.bjgxzd`、gx-* 不可直接替换为 SZ 坐标；目标工程实际版本优先。

先核对：父 POM、Java／Spring 版本、API 包、配置前缀、处理器注册、生成类位置、数据库及 MQ 契约。新系统也不默认升级 Java、Boot 或 javax 命名空间。

## 框架能力与限制

| 能力 | 已观察位置／作用 | 编码约束 |
| --- | --- | --- |
| BaseJpaAggregate | `com.sinogale.jpa.support`；id、createdAt、updatedAt、@Version，继承 AbstractAggregateRoot | 技术基类不决定业务聚合身份；具备事件缓冲不等于可靠消息 |
| BaseRepository | 同包；JpaRepository、JpaSpecificationExecutor、QuerydslPredicateExecutor | 为业务行为提供定向查询，查实际方法及生成 Q 类 |
| BaseJpaService | 同包；Creator／Updater 辅助保存 | 部分异常经 Try 转为空 Optional，强一致流程必须明确传播失败，不能继续返回成功 |
| sz-codegen | DTO、Query、Vo、Updater 等处理器 | 生成物不是业务入口；先验证注解、忽略字段及生成路径 |
| sz-commons | 通用响应、异常、枚举转换、事件基础类型 | 不猜测泛型签名和错误码；DomainEvent 标记不提供投递协议 |
| starters | Web、安全、MQ、Redis、Nacos 等适配 | 实际类和配置键从选定版本核实，不复制旧环境值 |

已观察到的生成器风险：GenUpdaterProcessor 对参与生成的 primitive 字段有限制；BaseGenProcessor 接收 override 参数但写文件路径没有对应保护，默认 sourcePath 指向 src/main/java。开始使用时重新核对源码，在隔离输出位置试生成；不能仅相信 overrideSource=false，也不能为了生成器开放受保护状态 setter。

Boot 2.1 的自动配置沿用 spring.factories。可选设施按项目实际条件启用，不因引用 starter 就添加未经需要的网络依赖。

## 工程与验证

构造器注入、明确事务边界和专用业务命令优先；沿用既有异常／响应契约。金额、税率、精度和舍入由确认规则决定。

可按真实模块使用 `mvn -DskipTests compile`、目标测试、`mvn -pl <模块> -am test`；不要把这些命令原样用于不存在的 reactor。注解生成失败时先修复处理器，不直接手写同名生成类。

若代码仅反编译可用，先区分语法损坏、缺失生成物、依赖缺口和真实业务缺陷。用于新系统参考时无需先修复整个旧系统，也不把参考包中的凭据或内部地址带入新代码。

## 现有资料发现线索

本机可选：`E:\work\gxzd\发票`、`E:\work\gxzd\订单` 有原部署包及依赖线索；`E:\work\gxzd\code` 有额外源代码线索。报告在 `E:\ai-work\codebase-reverse\docs\invoiceservices` 与 `docs\orderservices`。

先核实实际存在的 JAR、原 POM 和版本再判断缺失；SNAPSHOT 文件名一致不证明二进制相同。无法访问这些路径不妨碍基于用户另行提供的框架工作。
