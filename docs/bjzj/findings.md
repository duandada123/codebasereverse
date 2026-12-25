# 已定位的问题与待核对点

本页区分直接可见的代码事实与需运行验证的影响。问题均记录在本次源码快照范围。

## 接收后转存缺少实现

EntApplyAcceptExecutor.transferEntApplyAcceptInfoToEntApply 查询待处理记录后直接返回，业务转存代码保留为注释。当前可证明接收记录落库，无法从这条路径证明记录已写入 source_ent_apply 或已创建评价工单。这会影响“外部接收成功后是否进入评价”的闭环判断。[源码](C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/src/main/java/com/sinogale/data/intf/scheduled/EntApplyAcceptExecutor.java:57)

## 推送事务注解不能建立所写的新事务边界

EntApplyResultPushExecutor 在同一对象内直接调用 private pushEntApplyResult，该方法标注 REQUIRES_NEW。按当前可见的 Spring 代理调用方式，私有方法自调用不经过事务代理。远端 HTTP 成功后，本地日志或状态保存失败，仍需要有明确的幂等和恢复处理。[源码](C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/src/main/java/com/sinogale/data/intf/scheduled/EntApplyResultPushExecutor.java:95)

接收服务也有 @Transactional 方法捕获 Exception 后返回失败结果的代码。是否会留下部分已写数据，应通过故障注入核对具体数据库异常和事务状态。[源码](C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/src/main/java/com/sinogale/data/intf/service/EntApplyInfoService.java:47)

## 等级结果通知使用进程内异步事件

EventBusConfig 创建 AsyncEventBus，订阅者直接执行 HTTP 通知。当前路径未看到持久化投递记录或可靠重试扫描。应核对应用退出、队列拒绝和 HTTP 失败后由谁发现并重新通知，尤其是评价事务与远端流程已经分别推进的场景。[事件总线](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/infrastructure/config/EventBusConfig.java:24) [订阅者](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/infrastructure/event/AsyncEventListener.java:24)

## 同名规则存在两套内容

评价服务与 ccic-demo 的 architecture1、architecture2、architecture3、universal 四组共有 253 对同名规则类。原始字节及统一换行后逐行比较，253 对均不同。以 Source00001Rule1 为例，评价服务版本额外使用 JdbcTemplate 及来源表处理。

这是源码快照之间的差异，不能据此判断数据库中实际保存或运行的规则版本。规则解释还需连同 busi_idx_rule、标准关联及缓存加载路径核对。[规则清单](inventory/rule-classes.csv) [运行加载](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/infrastructure/cache/CacheManager.java:176)

## 客户端契约与本目录服务端路径不齐

IEntAppraiseFeginService 声明 gradeApply/appraiseManual、grade/applyAppraiseInfo 和 grade/applyAppraiseDetailInfo，当前评价服务路由中没有相同路径。人工提交控制器提供的是 gradeApply/manualAppraiseSubmit。若调用方使用这些客户端方法，需要核对部署版本、替代入口或缺失服务端实现。本轮未验证实际调用是否发生。[客户端](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service-api/src/main/java/com/sinogale/ccicevaluateservice/api/service/IEntAppraiseFeginService.java:25) [服务端](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/controller/AppraiseResultController.java:72)

## 定时发布的日期格式有差异

ApplicationPublishJob 将当前时间格式化为 yyyyMMddHHmm，将发布时间格式化为 yyyyMMddHHMM，再比较字符串。Java 日期格式中 mm 和 MM 分别表示分钟与月份，这会使发布时间匹配出现错误。该结论来自代码，未运行实际定时发布。[源码](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-job/src/main/java/com/sinogale/task/job/ApplicationPublishJob.java:32)

## 状态重置失败仍使用成功响应封装

EnterpriseApplyController.registerReview 捕获数据库更新异常后调用 OpenAPIResponse.success(ErrorCode.FAIL.getName())。外围若只检查成功码，可能将失败的状态重置识别为成功。需结合准确版本的 OpenAPIResponse 实现确认返回码。[源码](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/controller/EnterpriseApplyController.java:82)

## 并发和授权边界仍需运行证据

注册任务先查询 TASK_STATUS=0 再在线程池中执行，是否能避免重复派发需结合调度分片和状态竞争验证。人工保存与人工提交分别使用 applyId 加 Save、Submit 的不同锁键，这两个动作之间是否存在共享不变量也需核对。

证书门户已有 token 和 Redis 登录校验，但对象级授权需要继续沿 SQL 条件和外部 MBPM 参数核对。当前目录的角色注解扫描不能代表网关、外部流程服务及私有 starter 的授权行为。[注册任务](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-job/src/main/java/com/sinogale/task/job/RegisterBasicApplyJob.java:45) [人工入口](C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/controller/AppraiseResultController.java:72) [用户拦截器](C:/Users/63059/Downloads/bjzj/bjzj/data-certificate-api/src/main/java/com/sinogale/data/certificate/config/MyInterceptor.java:52)
