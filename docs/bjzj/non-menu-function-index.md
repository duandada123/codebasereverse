# 任务、事件与启动入口

按声明清点 23 处，包含一处测试 SimpleJob，以及一处当前类组件注解被注释的启动轮询方法。此清单登记源码入口，生效状态需结合组件注册和环境配置。

| 模块 | 触发类型 | 方法 | 注册或运行条件 |
| --- | --- | --- | --- |
| ccic-demo | SpringBootApplication | [CcicDemoApplication.main](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-demo/ccic-demo/src/main/java/com/ccic/demo/CcicDemoApplication.java:12>) | 启动入口 |
| ccic-evaluate-job | SpringBootApplication | [CcicEvaluateJobApplication.main](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-job/src/main/java/com/sinogale/task/CcicEvaluateJobApplication.java:15>) | 启动入口 |
| ccic-evaluate-job | ElasticJob SimpleJob | [ApplicationPublishJob.execute](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-job/src/main/java/com/sinogale/task/job/ApplicationPublishJob.java:32>) | 调度配置需与运行环境核对 |
| ccic-evaluate-job | ElasticJob SimpleJob | [AutoBasicAppraiseApplyJob.execute](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-job/src/main/java/com/sinogale/task/job/AutoBasicAppraiseApplyJob.java:41>) | 调度配置需与运行环境核对 |
| ccic-evaluate-job | ElasticJob SimpleJob | [AutoBasicNotifyJob.execute](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-job/src/main/java/com/sinogale/task/job/AutoBasicNotifyJob.java:47>) | 调度配置需与运行环境核对 |
| ccic-evaluate-job | ElasticJob SimpleJob | [AutoGradeAppraiseApplyJob.execute](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-job/src/main/java/com/sinogale/task/job/AutoGradeAppraiseApplyJob.java:40>) | 调度配置需与运行环境核对 |
| ccic-evaluate-job | ElasticJob SimpleJob | [RegisterBasicApplyJob.execute](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-job/src/main/java/com/sinogale/task/job/RegisterBasicApplyJob.java:45>) | 调度配置需与运行环境核对 |
| ccic-evaluate-job | ElasticJob SimpleJob | [RegisterGradeApplyJob.execute](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-job/src/main/java/com/sinogale/task/job/RegisterGradeApplyJob.java:45>) | 调度配置需与运行环境核对 |
| ccic-evaluate-job | ElasticJob SimpleJob | [TestCronJob.execute](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-job/src/test/java/com/sinogale/task/TestCronJob.java:49>) | 测试入口 |
| ccic-evaluate-service | SpringBootApplication | [CcicEvaluateServiceApplication.main](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/CcicEvaluateServiceApplication.java:15>) | 启动入口 |
| ccic-evaluate-service | EventListener | [AutoBasicAppraiseCompleteProcessor.handleEventForAutoBasicAppraiseToMakeBasicCert](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/appraiseresult/event/AutoBasicAppraiseCompleteProcessor.java:60>) | 当前类可见组件声明 |
| ccic-evaluate-service | EventListener | [AutoBasicAppraiseCompleteProcessor.handleEventForAutoBasicAppraiseToRemakeCert](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/appraiseresult/event/AutoBasicAppraiseCompleteProcessor.java:99>) | 当前类可见组件声明 |
| ccic-evaluate-service | EventListener | [AutoGradeAppraiseCompleteProcessor.handleEventForAutoGradeAppraiseToNotice](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/appraiseresult/event/AutoGradeAppraiseCompleteProcessor.java:32>) | 当前类可见组件声明 |
| ccic-evaluate-service | EventListener | [HandleGradeAppraiseCompleteProcessor.handleEventForMakeGradeCertDetail](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/appraiseresult/event/HandleGradeAppraiseCompleteProcessor.java:51>) | 当前类可见组件声明 |
| ccic-evaluate-service | EventListener | [EntApplyRegisterProcessor.appraiseOrderDataCapture](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/entapply/event/EntApplyRegisterProcessor.java:58>) | 当前类可见组件声明 |
| ccic-evaluate-service | EventListener | [EntApplyRegisterProcessor.reAppraiseOrderDataCapture](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/domain/entapply/event/EntApplyRegisterProcessor.java:79>) | 当前类可见组件声明 |
| ccic-evaluate-service | Subscribe | [AsyncEventListener.noticeForAutoAppraiseEnd](<C:/Users/63059/Downloads/bjzj/bjzj/ccic-evaluate-service/src/main/java/com/sinogale/serivce/infrastructure/event/AsyncEventListener.java:23>) | 当前类可见组件声明 |
| data-certificate-api | SpringBootApplication | [CertificateApplication.main](<C:/Users/63059/Downloads/bjzj/bjzj/data-certificate-api/src/main/java/com/sinogale/data/certificate/CertificateApplication.java:15>) | 启动入口 |
| data-certificate-api | PostConstruct | [EnterRealNameResultJob.scheduleRun](<C:/Users/63059/Downloads/bjzj/bjzj/data-certificate-api/src/main/java/com/sinogale/data/certificate/job/EnterRealNameResultJob.java:46>) | @Component 已注释，实例注册未确认，方法内自建线程轮询 |
| data-certificate-api | Scheduled | [WebExternalServiceImpl.accessToken](<C:/Users/63059/Downloads/bjzj/bjzj/data-certificate-api/src/main/java/com/sinogale/data/certificate/service/impl/WebExternalServiceImpl.java:299>) | 当前类可见组件声明 |
| data-intf-api | SpringBootApplication | [Application.main](<C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/src/main/java/com/sinogale/data/intf/Application.java:11>) | 启动入口 |
| data-intf-api | Scheduled | [EntApplyAcceptExecutor.transferEntApplyAcceptInfoToEntApply](<C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/src/main/java/com/sinogale/data/intf/scheduled/EntApplyAcceptExecutor.java:57>) | 当前类可见组件声明 |
| data-intf-api | Scheduled | [EntApplyResultPushExecutor.pushEntApplyResults](<C:/Users/63059/Downloads/bjzj/bjzj/data-intf-api/src/main/java/com/sinogale/data/intf/scheduled/EntApplyResultPushExecutor.java:63>) | 当前类可见组件声明 |

六个业务任务分别负责基础注册、等级注册、基础自动评价、等级自动评价、基础结果通知和内容发布。具体 cron 及批量条数依各环境配置。业务事件和外部通知的区别见[核心流程](core-flows.md)。
