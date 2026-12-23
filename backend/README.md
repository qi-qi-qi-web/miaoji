# 喵籍后端结构占位

本目录当前只确定 Maven 工程与后续分层文件位置。Java、模板与配置文件均为注释占位，没有业务实现、Spring Bean、JPA 映射、Controller 路由或可启动类；因此还不能启动后端或调用接口。

## 依赖口径

- 参考：`D:\WEB2\spring-mvc-pratice\pom.xml`，Spring Boot `4.1.1`、Java `17`、Maven `3.9.x`。
- 保留参考工程的五个依赖：`spring-boot-starter-webmvc`、`spring-boot-starter-thymeleaf`、`spring-boot-starter-data-jpa`、`mysql-connector-j`、测试作用域的 `spring-boot-starter-test`。
- 暂不加入 Spring Security、MyBatis-Plus、Lombok、第三方工具或额外校验 starter；后续确需新增依赖时先说明必要性并记录。
- 本机 PATH 里的 `java` 可能是 Java 8；运行 Maven 时使用本机 `JAVA_HOME` 指向的 JDK 17，不修改项目依赖来迁就 Java 8。

## 目录约定

- `src/main/java/edu/nxu/miaoji/controller`：认证、猫咪档案、文件、观猫点、地图、投喂、看板控制器占位。
- `service`、`repository`、`entity`：业务服务、数据仓库与实体文件占位。
- `dto`、`common`、`config`：输入/输出模型、统一结果与异常、Web 配置占位。
- `src/main/resources/templates/dashboard/cats.html`：F10 只读看板模板占位。
- `src/test/java/edu/nxu/miaoji`：测试源码位置占位，尚无测试。

## 数据库与本阶段边界

- **不建库、不建表、不导入种子数据、不连接数据库、不启动应用。** 数据库由项目负责人自行建立、配置并连接；后续实现只使用约定的五表结构，不保留数据库脚本执行副本。
- `application-example.properties` 仅为说明性占位，不含连接串、用户名或口令；本机真实配置将来放被忽略的 `application.properties` 或本地 profile，不提交。
- 当前不启动 MuMu 模拟器，也不运行 App；后续调试以真机为主。

## 当前可做的静态检查

在已安装的 JDK 17 与 Maven 3.9 环境执行 `mvn -o -DskipTests test-compile` 或 `mvn -o -DskipTests compile`，只验证 POM、依赖解析与占位源码结构，不会创建数据库或启动 Spring Boot。
