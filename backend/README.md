# 喵籍后端（Spring Boot 4.1.1 / Java 17）

本目录是可启动的 Spring Boot 后端工程。**D3/D4/D6 业务代码已实现**：五实体/五 Repository、认证与内存 token、档案 CRUD、公开点位与附近点、投喂、图片上传/静态映射、统一响应与异常、后端高德 regeo 适配及只读 Thymeleaf 看板。当前库为空且本轮不写库，因此空库/未登录边界与单元测试有证据，真实授权写库和有数据看板仍待验收。契约见 [接口清单](../docs/接口清单.md)，证据与限制见 [DEVLOG E-019](../DEVLOG.md)、[当前状态](../README.md) 与 [TODO](../TODO.md)。

## 环境与依赖

- 本机参考：`D:\WEB2\spring-mvc-pratice\pom.xml`；实际使用 JDK `17.0.1`、Maven `3.9.12`、Spring Boot `4.1.1`（覆盖早期文档的 4.0.8）。
- `pom.xml` 保留参考工程的 5 项直接依赖：`spring-boot-starter-webmvc`、`spring-boot-starter-thymeleaf`、`spring-boot-starter-data-jpa`、`mysql-connector-j`、测试作用域 `spring-boot-starter-test`。未引入 Spring Security、Lombok、MyBatis-Plus、Validation 或 Mockito inline 等额外依赖；输入校验用显式代码，测试用 subclass mock maker。
- Boot 4 使用 Jackson 3（`tools.jackson`）；时间配置在 `config/JacksonTimeConfig`（`yyyy-MM-dd HH:mm:ss`、`Asia/Shanghai`）。
- Windows 下 PATH 中的 `java` 可能不是 Java 17；构建前令 `JAVA_HOME=C:\Program Files\Java\jdk-17.0.1`，使用 `D:\IDEA\apache-maven-3.9.12\bin\mvn.cmd`。

## 配置与启动

1. 复制 `src/main/resources/application-example.properties` 为 `src/main/resources/application.properties`。真实文件被 `.gitignore` 忽略，**不要提交数据库口令或任何真实 Key**。
2. 用环境变量或本机忽略文件设置 `MIAOJI_DB_URL`、`MIAOJI_DB_USERNAME`、`MIAOJI_DB_PASSWORD`、`MIAOJI_UPLOAD_DIR`。当前项目库名 `miaoji`，连接串带 `characterEncoding=UTF-8&serverTimezone=Asia/Shanghai`。`AMAP_WEB_KEY` 只由后端 `AmapService` 从环境读取，真实值不入库、不打印、不发前端。
3. 默认：`server.port=8080`；`spring.jpa.hibernate.ddl-auto=validate`（不自动 DDL，缺表/字段不匹配会启动失败）；`open-in-view=false`；`show-sql=false`；未添加宽松 CORS。`ddl-auto` 不得改为 update；不自行建库/建表/导种子/改数据。
4. 上传限制：单文件 `5MB`、单次请求 `20MB`；`miaoji.upload-dir` 默认 `./uploads`，其下 `cats/` 存图，数据库只存 `/uploads/cats/<uuid>.<ext>` 相对路径；`backend/uploads/` 已忽略。高德 regeo 的 HTTP 总超时 3000ms；有效 Key/坏 Key 探针已通过，超时故障注入未实测。
5. 在 `backend/` 下构建与启动（真实凭据通过本机忽略配置/环境，不在命令行历史或仓库记录）：

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-17.0.1'
$mvn = 'D:\IDEA\apache-maven-3.9.12\bin\mvn.cmd'
& $mvn -o test
& $mvn -o -DskipTests package
& "$env:JAVA_HOME\bin\java.exe" -jar target\miaoji-backend-0.0.1-SNAPSHOT.jar
```

若本地仓库尚未缓存所需 Maven 插件，先允许联网一次后离线运行。默认开发演示应使用 8080；本轮自动化空库冒烟临时使用 18080，不能据此声称正式端口进程仍在运行。

## 分层与行为

- **Entity/JPA**：`User`、`Cat`、`CatPhoto`、`Spot`、`FeedingLog` 的关联符合设计。为了保证真实库 `validate`，`Cat.sterilized`、`Spot.publicVisible` 以 Boolean 映射 `TINYINT(1)` 的 BIT JDBC 值，DTO 仍按契约输出 0/1。未修改数据库。
- **Repository**：五仓库继承 `JpaRepository`，使用派生查询、`Pageable` 与条件分页；仓储代码/启动/空态调用已验证，库空所以有数据结果与排序只能待验收。
- **Auth**：`AuthService` 使用 `PBKDF2WithHmacSHA256`、随机盐、120000 次迭代、256 bit；`AuthTokenStore` 用 `ConcurrentHashMap<String,Long>` 保存 SecureRandom token，退出撤销；`AuthInterceptor` 对 `/api/**` 除 `POST /api/auth/login` 外检查 `Authorization: Bearer`，缺失/无效统一 HTTP 200 + code 401。`AuthController` 提供 API-01/02 与当前用户解析。**尚未用真实账号完成成功登录换 token/带 token 写接口实测。**
- **档案/点位/投喂**：`CatService` 负责组合筛选、详情、创建、归属校验（仅创建者更新/删除）、封面/相册路径校验与替换；`SpotService` 仅返回公开点并计算在校猫数和 Haversine 距离；`FeedingLogService` 限制仅在校猫可投喂、`fedAt` 不晚于服务器当前时间+5分钟、分页/过滤。对应 Controller 只做参数/身份绑定并调 Service。
- **错误与响应**：`Result<T>`、`PageResult`、`ErrorCode`、`BusinessException`、`GlobalExceptionHandler` 统一 handled 响应为 code/message/data；显式校验替代 `@Valid`，本机无法保证 Jakarta Validation 提供者，因此不声称已使用注解校验。正常 multipart 的未登录请求实测返回 code401；HTTP 方法/媒体类型不支持由框架 405/415 处理。
- **上传**：`FileStorageService` 验证白名单、大小、魔数/图像类型、UUID 重命名和上传根目录边界；Controller 暴露 API-09。静态资源由 `StaticResourceConfig` 只读映射 `/uploads/**`。单测用临时目录，未污染真实库或提交测试图片；带 token 的上传成功尚未走真实 HTTP 联调。
- **高德**：`AmapService` 先算附近点，只在后端使用 `AMAP_WEB_KEY` 调 regeo；显式设置 3 秒总超时，校验 `status/infocode`，失败只降级 `addressResolved=false` 并返回 nearby spots，日志不输出 Key。真实适配器探针有效 Key 返回地址 592ms，无效 Key 降级 198ms；超时/断网故障注入与经过鉴权的完整 API-11 尚未实测。
- **看板**：`DashboardController` + `templates/dashboard/cats.html` 为只读 Thymeleaf，支持关键字/在校状态/公开点位筛选、计数、分页与空态，无新增/修改/删除 AJAX。对空库真实 HTTP 访问通过；有数据行/分页/计数待验收。

## 测试与当前边界

- `mvn -o test`：**20 项通过**，0 failures/errors/skipped。除原有应用入口、Jackson 时间、静态路径、Bearer 拦截外，新增 AuthService 2、CatService 6、FeedingLogService 4、FileStorageService 2；覆盖密码正反例、归属403/不存在404、枚举/路径校验、在校投喂/未来时间、上传重命名/魔数/大小/类型。测试配置位于 `src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker`。
- 打包 JAR 在临时 18080 启动，Boot 4.1.1/Tomcat、Hikari 连接真实 `miaoji` 库、JPA `validate` 成功。经只读确认五表均无数据；未执行 DDL/DML，未新增种子。
- 忽略区探针 `api_smoke_18080.mjs`：**16/16** 通过（未登录正常 multipart 为401；登录缺/错字段/坏 JSON/空库不成功为400或401；未知路由404、错误方法405；看板非法分页/空态/XSS输出来源转义）。它不代表授权写接口已通过。
- **仍未验证**：真实账号成功登录/token 请求、档案写入与编辑删除、真实上传回显、投喂落库、真实公开点位行/距离排序、有数据看板、故障注入、完整 App 联调、真机/高德 SDK/云打包。需用户准备数据或确认独立测试方案后再补 Apifox/Postman 证据；不要将忽略区日志或真实 Key 放进 Git。
