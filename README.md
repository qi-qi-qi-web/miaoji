# 喵籍 · 校园观猫档案管理应用

> **D2 设计基线已交付 · 后端基础配置已实现 · 前端原型骨架已可本地演示（mock）**

“喵籍”面向高校校园散养猫信息分散、观察记录缺乏沉淀的问题，以 **“一只猫一份可信档案”** 为核心：Android 端提供图鉴、详情、档案维护、公开观猫地图与投喂小记；Spring Boot 后端集中业务规则与数据访问；MySQL 8.4 保存五张核心表；同一数据库由 Thymeleaf **只读** 数据看板查询。

> 本仓库已交付编码前的需求与设计基线。2026-12-23 晚后端先完成基础配置并在用户提供的本地 `miaoji` 数据库上实际启动验证；随后按用户指示先实现前端原型骨架：`miaoji/` 六页三 Tab 已可点击演示，默认使用本地 mock 数据。AuthService/Controller、实体、Repository、统一异常、文件上传和高德调用等真实业务仍未编码；前端也未与真实后端/高德 SDK/真机联调。`docs/原型/` 是独立需求评审静态原型、`docs/diagrams/` 是设计图示，都不是 App 运行截图。没有 APK，不声称任何业务接口、真实地图 SDK 或数据库脚本已运行通过。

## 先看哪里

| 想了解 | 打开 |
|---|---|
| 任务书逐项复盘、范围与实施计划 | [PLAN.md](PLAN.md) |
| 需求分析、总体/功能架构、流程、ER、数据库、接口、安全、原型规范与验收 | [需求分析与系统设计文档.docx](docs/需求分析与系统设计文档.docx) · [PDF 预览](docs/需求分析与系统设计文档.pdf) |
| 14 条 REST + 1 条只读看板路由、请求/响应样例、错误码 | [接口清单.md](docs/接口清单.md) |
| 五张表的字段、约束、索引与种子数据说明 | [schema.sql](docs/database/schema.sql) |
| 五类设计图（四类附 DOT/SVG 源，时序图为 PNG） | [docs/diagrams](docs/diagrams/) |
| 7 个页面原型 HTML 与 PNG、总览 | [docs/原型](docs/原型/) |
| 当前状态、下一步与 AI/开发者接手规则 | [Agent.md](Agent.md) · [TODO.md](TODO.md) · [DEVLOG.md](DEVLOG.md) |

## 设计基线摘要

- **App 六页 + 三 Tab**：F01 登录、F02 图鉴、F03 详情、F04/F07 新建/编辑共用表单、F05/F06 观猫地图（含定位附近增强）、F09 我的。
- **功能编号**：F01 登录、F02 图鉴、F03 详情、F04 档案维护、F05 观猫地图、F06 定位附近、F07 观猫点选择、F08 投喂小记、F09 我的、F10 只读看板。
- **五项技术能力**：统一响应与异常；token 鉴权；图片上传与静态映射；JPA 关联/分页/派生查询；高德后端逆地理与超时降级。
- **数据表**：`user`、`spot`、`cat`、`cat_photo`、`feeding_log`；MySQL 8.4、InnoDB、`utf8mb4`。
- **后端**：JDK 17、Maven 3.9.x；按用户提供的本机参考 `D:\WEB2\spring-mvc-pratice\pom.xml` 固定 Spring Boot **4.1.1**（覆盖设计早期记录的 4.0.8），沿用 `spring-boot-starter-webmvc`、Thymeleaf、Spring Data JPA、MySQL 驱动与测试 5 项直接依赖；端口 8080。工程见 [backend/README.md](backend/README.md)。
- **App**：经典 uni-app、Vue 3 Options API、JavaScript、无第三方 UI 库；工程在 [miaoji/](miaoji/)，当前是已完成前端原型骨架的本地 mock 演示版，尚未接入真实后端或高德 SDK。
- **降级边界**：定位/逆地理为可选增强；定位失败回校园中心、逆地理上游失败仍返回公开观猫点；不以任何未声明方式把高德核心能力静默替换。

## 当前实现快照（2026-12-23 晚）

- `backend/`：可启动的 Spring Boot **4.1.1 / Java 17** 工程，保留参考的五项直接依赖。已实现 `MiaojiApplication`、`JacksonTimeConfig`、`StaticResourceConfig`、`AuthTokenStore`、`AuthInterceptor`、`WebConfig`；其余 Java 文件仍为占位，`AuthController/AuthService` 尚未实现，因此尚无真正可用的业务 REST，也不能登录换 token。
- **本轮实测**：`mvn -o -q test` 共 6 项通过；打包后 JAR 在 8080 启动，Hikari 连上用户已准备的本地 `miaoji` 库，`spring.jpa.hibernate.ddl-auto=validate`、`open-in-view=false`；`/uploads/cats/` 下测试文件只读 GET 返回 200，目录与不存在文件 404；`/api/**` 缺失/无效 Bearer 返回 HTTP 200 + code 401；未添加 CORS 放行，未执行 DDL/DML、未修改表结构。验证进程已停止。
- `application-example.properties` 是仅含环境变量占位的跟踪模板；真实连接配置只在本机忽略的 `backend/src/main/resources/application.properties`，凭据不进入 Git。`backend/uploads/` 为本地上传目录并已忽略。
- `miaoji/` 前端原型骨架：`pages.json` 已配置六页，`app-tabbar` 自绘三 Tab（图鉴/观猫地图/我的）；`cat-card`、`state-view`、`feeding-sheet` 是 easycom 组件。登录、图鉴搜索/筛选/分页、详情、新建/编辑、投喂、本地收藏与历史、模拟定位排序均可交互；登录入口演示账号 `qiqi / demo123` 仅用于本地 mock。
- 数据与边界：默认 `USE_MOCK=true` 使用 `mock/index.js` 的同源原创演示数据并持久化到本地存储；`api/` 与统一 `request.js` 保留真实请求分支但未联调。地图是 CSS 示意底图与公开点位卡，不是高德 SDK 渲染；相册/相机/上传也尚未做真机验证。切换真实环境时须另按接口清单配置 `BASE_URL`，不要把演示数据或 CSS 地图冒充真实结果。
- **前端验证**：SFC 静态校验失败 0；mock/API 运行时 20/20；用 HBuilderX 内置 uni-app/Vite 离线编译 H5 成功；390×844 CDP 浏览器烟测从登录、图鉴、详情到底部切地图/我的 5/5，无控制台错误或横向溢出。证据与限制见 [DEVLOG.md](DEVLOG.md) E-017；H5 编译仅作离线验证，不等同于 APK/真机验收。
- **后端验证边界**：数据库由用户准备并授权只读启动校验；未执行数据库 DDL/DML，未启动 MuMu，未运行真机 App；App 与业务接口尚未联调。
- 交接细节、命令与结果见 [DEVLOG.md](DEVLOG.md) E-016、E-017 和 [backend/README.md](backend/README.md)；当前边界同步在 [PLAN.md](PLAN.md)、[TODO.md](TODO.md) 与 [Agent.md](Agent.md)。

## 设计交付物

| 交付物 | 位置 | 本轮状态 |
|---|---|---|
| 需求分析与系统设计文档 | `docs/需求分析与系统设计文档.docx`（同内容 PDF 预览） | 已完成；需求章节 2–4 约 6,400 余汉字，含 6 幅插图/22 表 |
| 数据库设计 | `docs/database/schema.sql`、文档 §8、ER 图 | 已设计并做静态核对；**未在 MySQL 实际执行** |
| 接口契约 | `docs/接口清单.md`（14 REST + 1 看板 + 统一响应/错误码） | 已设计；JSON 样例已做语法校验；待教师确认后编码 |
| 架构/流程/ER 图 | `docs/diagrams/` | 系统总体、功能、业务流、请求时序、ER 五类图 |
| 交互原型 | `docs/原型/` | 7 页可点击 HTML、对应 PNG 与 `总览.png`；非 App 运行证据 |
| 工程实现进度 | `backend/`、`miaoji/` 下 pages/components/api/utils/mock | 后端基础配置/拦截/静态映射已实现并启动验证；前端本地 mock 原型六页可演示；真实业务接口/真机联调仍待办 |
| 协作与追踪 | `PLAN.md`、`TODO.md`、`DEVLOG.md`、`Agent.md`、本 README | 已建立；后续实现须按 DEVLOG 追加真实记录 |

## 配置与保密状态

- 已生成项目专用 Android 发布签名材料并读取发布证书指纹；高德控制台应用 `miaoji` 下已创建 Android Key `miaoji-android` 与后端 Web 服务 Key `miaoji-web`。
- 绑定信息：`PackageName = com.qiqiqi.miaoji`；发布版安全码 SHA1 = `8E:93:CB:DA:8C:01:32:76:2C:D7:3B:61:10:B4:C3:82:7B:50:BD:31`；调试版安全码 SHA1 = `F3:E2:2B:46:C9:F7:58:B8:3B:90:D2:AB:97:75:03:E0:BA:3A:8E:C6`（已保存并重新打开设置确认）。证书 SHA1 是公开指纹；**不要据此推断私钥或 Key 可公开**。
- 真实 Android/Web Key、Keystore 与密码、本地环境数据只保存在被忽略的 `.local-secrets/`，**不入库、不写入文档正文、不发到前端**。仓库只留变量名 `AMAP_ANDROID_KEY` / `AMAP_WEB_KEY` 或占位配置。
- 高德控制台与密钥可用性只说明“凭据已创建/平台已绑定”；SDK 底图、定位、云打包与 Web 服务请求是否成功仍属于后续真机/接口测试，不在本轮假称通过。

## 下一步

1. 与教师确认接口契约/范围（`TODO.md` 的确认门），保留变更记录。
2. 按模块继续实现真实业务：按冻结的接口清单与 schema 实现实体/Repository/Service/Controller、统一结果与全局异常、登录换 token、文件上传与真实业务接口测试；随后把前端 mock 分支逐项切到真实 Boot 并做真机联调。
3. 每个可验收阶段把真实命令/结果、截图/错误原文追加到 `DEVLOG.md`，同步更新 `TODO.md`；教师确认门与高德真机验证仍待完成。

## 代码托管

- HTTPS：`https://github.com/qi-qi-qi-web/miaoji.git`
- SSH：`git@github.com:qi-qi-qi-web/miaoji.git`
- 默认分支：`main`
