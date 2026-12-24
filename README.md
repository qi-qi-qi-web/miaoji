# 喵籍 · 校园观猫档案管理应用

> **2026-12-24 紧急修订 v1.2：开放同学自主注册；所有登录同学均可协作编辑档案并强制留痕；观猫点等基础数据仍由数据库预置。**

“喵籍”面向校园散养猫信息分散、观察难以沉淀的问题，以“一只猫一份可信档案”为核心。Android/uni-app 负责采集互动，Spring Boot 负责业务规则与数据访问，MySQL 8.4 持久化，Thymeleaf 提供同库只读看板。

## v1.2 权威口径

- **自主注册**：`POST /api/auth/register` 免 token，只接收 `username / nickname / password`，创建普通登录用户并立即签发 token；用户名等唯一性由服务校验与数据库约束保证。观猫点 `spot` 不开放用户写入，仅使用数据库预置数据。
- **全员协作编辑**：已登录同学均可调用 `PUT /api/cats/{id}` 修改任意已存在档案；实际编辑者从 Bearer token 解析，不接受客户端伪造。前端详情页所有登录用户显示「编辑」，编辑页不再以建档者限制保存。
- **强制留痕**：每次成功保存（包括没有改字段的保存）在同一事务追加 `cat_edit_history`，记录编辑者、时间、改动字段及脱敏的可读差异；详情页展示最近编辑记录，并支持分页查看。历史无修改/删除接口。
- **删除保留边界**：仅建档者 `created_by` 可删除档案，其他登录同学不可删除；删除档案级联清理相册、投喂和编辑历史，用户与观猫点不删除。前端仅对建档者显示删除按钮。
- **数据库**：现为六表 `user / spot / cat / cat_edit_history / cat_photo / feeding_log`；`schema.sql`、实体、Repository、Controller、接口清单与 v1.2 图示 XML 一致。数据库已初始化并获授权注入展示种子；不公开真实口令、密码哈希或 Key。

## 先看哪里

| 内容 | 位置 |
|---|---|
| 需求分析与系统设计 v1.2（按用户修订版模块） | [需求分析与系统设计文档.docx](docs/需求分析与系统设计文档.docx)（不再交付 PDF） |
| 16 个 REST + 1 只读看板、字段与错误码 | [接口清单.md](docs/接口清单.md) |
| 六表 DDL、迁移与种子说明 | [schema.sql](docs/database/schema.sql) · [数据库种子](docs/database/seed.sql) |
| v1.2 图示（可编辑 draw.io XML，未导出 PNG） | [图源说明](docs/diagrams/xml/README.md) |
| 8 个原型画面 HTML/PNG、总览与墨刀导入记录 | [原型说明](docs/原型/README.md) |
| 当前状态、计划、验收与真实证据 | [PLAN.md](PLAN.md) · [TODO.md](TODO.md) · [DEVLOG.md](DEVLOG.md) · [Agent.md](Agent.md) |

> 实际执行的命令、数据库与 API 验证、浏览器回归结果记录在 DEVLOG E-020。需求文档中的新图示因本轮要求以 XML 源交付，DOCX 只保留说明占位，不把 XML 冒充已渲染 PNG；文档未导出 PDF。

## 工程与验证

- **后端** `backend/`：JDK 17、Spring Boot 4.1.1、Maven 3.9.x。Controller→Service→Repository→Entity，统一 `Result{code,message,data}`、PBKDF2-HMAC-SHA256 密码哈希、内存 Bearer token、JPA 关联/派生查询/分页、Multipart 上传白名单与 UUID 重写、高德 regeo 超时降级、全局异常；无新增 Security/Lombok 等依赖。`mvn test` 结果见 DEVLOG E-020；授权与写库结果不以单测冒充。
- **前端** `miaoji/`：经典 uni-app，Vue 3 Options API，JavaScript。六页三 Tab，`pages/login/login` 支持登录/自主注册，`pages/cat/detail` 对任意登录用户显示编辑入口与编辑记录，`pages/cat/edit` 保存时提交服务端留痕，仅建档者显示删除。Mock 与真实 API 通过 `utils/config.js` 切换，H5/CDP 仅用于界面与接口回归，不代表真机运行证据。
- **原型** `docs/原型/`：8 个可点击 HTML 与静态 PNG（登录与注册、图鉴、详情含编辑记录、新建/编辑、地图、我的、看板）+ 总览。网页版墨刀项目 `https://modao.cc/proto/design/pb2my0yxxsz5byzzk` 已同步8屏；导入结果为可查看的 HTML 代码组件，需用户在墨刀内按需「转为可编辑元素」并导出，不宣称已完成原生图层重排或交互连线。
- **v1.2 图示** `docs/diagrams/xml/`：ER、系统总体、功能架构、业务流程、请求生命周期五份 draw.io XML 为可编辑图源；本轮没有从 XML 导出 PNG，也没有导出 PDF。旧 PNG 仅保留历史，不回写为已更新。
- **保密**：真实数据库口令、AMap Key、Keystore、token 仅在本机忽略的 `.local-secrets/` 或环境变量；仓库只留变量名 `AMAP_WEB_KEY` 等占位。禁止把 `backend/src/main/resources/application.properties` 或种子用户密码哈希写入文档或提交。
- **尚未完成**：真机高德 SDK/定位/相册/APK/录屏、完整故障注入和最终课程验收；不得以 H5 或静态原型替代真机交付。

## 代码托管

- HTTPS：`https://github.com/qi-qi-qi-web/miaoji.git`
- SSH：`git@github.com:qi-qi-qi-web/miaoji.git`
- 默认分支：`main`
