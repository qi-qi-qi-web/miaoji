# 喵籍 · 校园观猫档案管理应用

> **D2 设计基线已交付 · 前端原型骨架已可本地演示（mock） · 后端 D3/D4/D6 业务代码已实现，待真实数据端到端验收**

“喵籍”面向高校校园散养猫信息分散、观察记录缺乏沉淀的问题，以 **“一只猫一份可信档案”** 为核心：Android 端提供图鉴、详情、档案维护、公开观猫地图与投喂小记；Spring Boot 后端集中业务规则与数据访问；MySQL 8.4 保存五张核心表；同一数据库由 Thymeleaf **只读** 数据看板查询。

> 本仓库已交付编码前的需求与设计基线。2026-12-23 完成前端本地 mock 原型骨架；2026-12-24 按 TODO 实现后端五实体/五 Repository、认证、档案、点位、上传、投喂、统一异常、高德适配与只读 Thymeleaf 看板。20 项单测、真实空库启动、16 项只读/未登录/异常/看板冒烟与 AMap 探针已通过；但用户提供的 MySQL 仍为空且本轮不写库，**授权写入、真实投喂、有数据看板及 App↔真实 API 联调尚未验收**。前端仍默认 mock，H5 仅作界面验证；`docs/原型/` 是需求评审静态稿，不是 App 截图。没有 APK，不把 Mock/空库单测/探针写成端到端完成。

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
- **App**：经典 uni-app、Vue 3 Options API、JavaScript、无第三方 UI 库；工程在 [miaoji/](miaoji/)，当前是界面已精简的本地 mock 演示版，尚未接入真实后端或高德 SDK。
- **降级边界**：定位/逆地理为可选增强；定位失败回校园中心、逆地理上游失败仍返回公开观猫点；不以任何未声明方式把高德核心能力静默替换。

## 当前实现快照（2026-12-24）

- `backend/`：Spring Boot **4.1.1 / Java 17**，保留参考五项直接依赖。已实现 JPA 五实体/五 Repository、PBKDF2 认证与内存 token、档案 CRUD/归属校验、点位与附近点排序、投喂、图片上传、统一响应/异常、高德 regeo 适配和只读 Thymeleaf 看板。为保证 `ddl-auto=validate`，`sterilized/public_visible` 的实体类型适配 MySQL JDBC BIT 为 Boolean，响应仍为 0/1。字段校验在服务/控制器显式完成，未新增 Validation/Security 依赖。
- **后端验证**：`mvn test` 20 项通过；临时 18080 的打包 JAR 连上用户 `miaoji` 库且五表 validate 成功；16 项 HTTP 只读冒烟通过，覆盖未登录401、畸形 JSON/必填/枚举/缺失资源等错误、只读看板空态/转义/容错。真实 AMap 有效 Key 探针 592ms 返回地址，无效 Key 198ms 降级不阻塞。未执行 DDL/DML/导种子。验证进程停止后，最终记录见 DEVLOG E-019。
- `application-example.properties` 是环境变量占位模板；真实连接和 Key 只在本机忽略文件/环境，不进入 Git。`backend/uploads/` 已忽略。
- `miaoji/` 前端仍默认 `USE_MOCK=true`，六页三 Tab 与本地演示持久化已通过验证；2026-12-23 晚已精简界面说明性赘文和重复字段，最终 H5 重新编译且 5/5 烟测通过，补充编辑/投喂 Sheet 视觉回归。地图仍是 CSS 示意底图，不是高德 SDK 渲染；相册/相机/上传没有真机证据。演示账号 `qiqi / demo123` 只属于 mock。
- **尚待实测**：库空且本轮不写库，所以真实账号登录换 token、带 token 的新增/编辑/删除/上传/投喂与索引数据后的列表详情、公开点位实际行、有数据看板、超时/断网故障注入、App↔后端联调、真机 SDK/APK/录屏。任务书要求的接口工具截图待数据就绪后补；不能把本轮 HTTP 空库冒烟当逐接口全部通过。
- 交接细节、命令与证据见 [DEVLOG.md](DEVLOG.md) E-016～E-019 和 [backend/README.md](backend/README.md)；当前边界同步在 [PLAN.md](PLAN.md)、[TODO.md](TODO.md) 与 [Agent.md](Agent.md)。

## 设计交付物

| 交付物 | 位置 | 当前状态 |
|---|---|---|
| 需求分析与系统设计文档 | `docs/需求分析与系统设计文档.docx`（同内容 PDF 预览） | 已完成；需求章节 2–4 超过 2,000 字目标，含 6 幅插图/22 表 |
| 数据库设计 | `docs/database/schema.sql`、文档 §8、ER 图 | 已设计并静态核对；实体 validate 能读现有五表，未在本轮执行 DDL/DML |
| 接口契约 | `docs/接口清单.md`（14 REST + 1 看板 + 统一响应/错误码） | 已设计；JSON 样例已语法校验；后端 Controller 已实现，真实端到端工具验收待数据 |
| 架构/流程/ER 图 | `docs/diagrams/` | 系统总体、功能、业务流、请求时序、ER 五类图 |
| 交互原型 | `docs/原型/` | 7 页可点击 HTML、对应 PNG 与 `总览.png`；非 App 运行证据 |
| 工程实现 | `backend/`、`miaoji/` 下 pages/components/api/utils/mock | 后端业务代码/20项单测/空库冒烟；前端mock六页可演示；真实数据验收/真机联调待办 |
| 协作与追踪 | `PLAN.md`、`TODO.md`、`DEVLOG.md`、`Agent.md`、本 README | 已建立；后续实现按 DEVLOG 追加真实记录 |

## 配置与保密状态

- 已生成项目专用 Android 发布签名材料并读取发布证书指纹；高德控制台应用 `miaoji` 下已创建 Android Key `miaoji-android` 与后端 Web 服务 Key `miaoji-web`。
- 绑定信息：`PackageName = com.qiqiqi.miaoji`；发布版安全码 SHA1 = `8E:93:CB:DA:8C:01:32:76:2C:D7:3B:61:10:B4:C3:82:7B:50:BD:31`；调试版安全码 SHA1 = `F3:E2:2B:46:C9:F7:58:B8:3B:90:D2:AB:97:75:03:E0:BA:3A:8E:C6`。证书 SHA1 是公开指纹，**不要据此推断私钥或 Key 可公开**。
- 真实 Android/Web Key、Keystore 与密码、本地环境数据只保存在被忽略的 `.local-secrets/`，**不入库、不写入文档正文、不发到前端**。仓库只留变量名 `AMAP_ANDROID_KEY` / `AMAP_WEB_KEY` 或占位配置。
- 高德控制台绑定与探针只说明凭据可用和后端适配器能降级；SDK 底图、定位、云打包仍属于后续真机验收。

## 下一步

1. 与教师确认接口契约/范围（`TODO.md` 的确认门），保留变更记录。
2. 由用户准备符合 schema 的演示账号/测试数据（或确认独立测试数据方案）；验证授权成功链路和写库后，用课程指定工具补齐逐接口证据，再将前端 mock 分支逐项切到真实 Boot 并做真机联调。
3. 后续每个可验收阶段把真实命令/结果、截图/错误原文追加到 `DEVLOG.md`，同步更新 `TODO.md`；教师确认门、真机 SDK/定位/上传/云打包与高德完整 API-11 链路仍待完成。

## 代码托管

- HTTPS：`https://github.com/qi-qi-qi-web/miaoji.git`
- SSH：`git@github.com:qi-qi-qi-web/miaoji.git`
- 默认分支：`main`
