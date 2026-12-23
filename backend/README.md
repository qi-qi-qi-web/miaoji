# 喵籍后端（Spring Boot 4.1.1 / Java 17）

本目录是可启动的 Spring Boot 后端工程。当前已完成并实测的是 **基础配置、进程内会话与 Bearer 拦截、上传目录只读静态映射**；实体、Repository、Service、Controller 与统一异常仍未实现，除受保护的占位探测外没有可用业务 API。业务契约见 [接口清单](../docs/接口清单.md)，当前进度见 [DEVLOG E-016](../DEVLOG.md)。

## 环境与依赖

- 本机参考：`D:\WEB2\spring-mvc-pratice\pom.xml`；实际使用 JDK `17.0.1`、Maven `3.9.12`、Spring Boot `4.1.1`（覆盖早期文档的 4.0.8）。
- `pom.xml` 保留参考工程的 5 项直接依赖：`spring-boot-starter-webmvc`、`spring-boot-starter-thymeleaf`、`spring-boot-starter-data-jpa`、`mysql-connector-j`、测试作用域 `spring-boot-starter-test`。未引入 Spring Security、Lombok、MyBatis-Plus 等额外依赖。
- Boot 4 使用 Jackson 3（`tools.jackson`）；时间自定义在 `config/JacksonTimeConfig`，不是旧版 `jackson-databind` 的 `SimpleModule`。
- Windows 下 PATH 中的 `java` 可能不是 Java 17；构建前令 `JAVA_HOME=C:\Program Files\Java\jdk-17.0.1`，使用 `D:\IDEA\apache-maven-3.9.12\bin\mvn.cmd`。

## 配置与启动

1. 复制 `src/main/resources/application-example.properties` 为 `src/main/resources/application.properties`。真实文件被 `.gitignore` 忽略，**不要提交数据库口令或任何真实 Key**。
2. 用环境变量或本机忽略文件设置 `MIAOJI_DB_URL`、`MIAOJI_DB_USERNAME`、`MIAOJI_DB_PASSWORD`、`MIAOJI_UPLOAD_DIR`；数据库由项目负责人准备。当前项目库为 `miaoji`，连接串使用 `characterEncoding=UTF-8&serverTimezone=Asia/Shanghai`。`AMAP_WEB_KEY` 仅供后续 `AmapService` 从后端环境读取，本轮尚未调用高德。
3. 默认行为：`server.port=8080`；`spring.jpa.hibernate.ddl-auto=validate`（不自动 DDL，缺表或字段不匹配会启动失败）；`spring.jpa.open-in-view=false`；`show-sql=false`；未添加宽松 CORS。
4. 上传限制为单文件 `5MB`、单次请求 `20MB`；`miaoji.upload-dir` 默认 `./uploads`（相对启动工作目录），其下 `cats/` 用于文件；数据库将来只保存 `/uploads/cats/...` 相对路径。`backend/uploads/` 已被忽略，不应提交运行图片。
5. 在 `backend/` 下启动：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17.0.1'
$mvn = 'D:\IDEA\apache-maven-3.9.12\bin\mvn.cmd'
& $mvn -o test
& $mvn -o -DskipTests package
& "$env:JAVA_HOME\bin\java.exe" -jar target\miaoji-backend-0.0.1-SNAPSHOT.jar
```

若本地仓库尚未缓存 `maven-jar-plugin` / repackage 插件，需要先允许 Maven 联网下载一次；之后可离线运行。

## 已实现的配置行为

- `MiaojiApplication`：`@SpringBootApplication` 入口；已实测使用本地 MySQL 的现有 `miaoji` 库启动，Hikari 连接成功、Tomcat 监听 8080、`ddl-auto=validate` 未报错。**只做连接与只读校验，没有执行建库、建表、导入、增删改或修改现有表结构。**
- `config/StaticResourceConfig`：仅将配置的上传根目录映射到 `/uploads/**`，提供只读 GET/HEAD，禁用目录列表；本机实测已存在测试文件返回 200 `image/png`、`Cache-Control: max-age=3600, private`，`/uploads/` 与不存在文件返回 404，无 CORS 放行头。物理文件不在 Git 内。
- `JacksonTimeConfig`：`LocalDateTime` 统一 `yyyy-MM-dd HH:mm:ss`，时区 `Asia/Shanghai`，已做双向序列化单测。
- `AuthTokenStore` + `AuthInterceptor` + `WebConfig`：`/api/**` 除 `POST /api/auth/login` 均经过 Bearer 拦截；token 为 SecureRandom 32 字节 Base64URL，仅存进程内 `ConcurrentHashMap<String,Long>`；成功把 `userId` 写入 request attribute `userId`；缺失/无效/已撤销 token 返回 HTTP 200 + `{"code":401,"message":"未登录或登录已失效","data":null}`。该拦截器已启用，但 `AuthController/AuthService` 尚未实现，**目前还不能真正登录换 token**。全局异常与 Controller 暂为占位，因此未匹配路由的 404 仍是 Boot 默认 JSON，不代表最终统一错误格式。

## 目录与后续

- `controller`、`entity`、`repository`、`dto`、`common` 及其他 `service` 类仍是注释占位（`service/AuthTokenStore` 除外）。`config` 中 Jackson、StaticResource、AuthInterceptor、WebConfig 已实现；`templates/dashboard/cats.html` 仍为看板占位。
- 后续按 PLAN 实现五实体、五 Repository、Service/Controller、统一 `Result`/异常处理、文件上传、真实高德服务与测试；不得把本轮启动/拦截/静态映射验证写成业务接口已通过。
- 不启动 MuMu 或 App；调试优先真机。新增 Maven 依赖前先说明必要性并记录。

## 本轮验证

- `mvn -o -q test`：6 项通过（应用入口注解 1、Jackson 时间 1、静态路径配置 1、Bearer 拦截/撤销/401 共 3）。
- 实际启动 JAR：Boot 4.1.1、Tomcat 11.0.24、Hikari 连接 MySQL、JPA `validate` 初始化成功、Started in 7.584s；临时进程验证后已停止，8080 已释放。
- 证据与完整命令只保存在被忽略的 `.local-secrets/run`、`.local-secrets/previews`；对外记录见 DEVLOG E-016。截图/日志不得含本地口令或真实 Key。
