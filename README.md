# 喵籍 · 校园观猫档案管理应用

> **2026-12-24 紧急修订 v1.2：开放同学自主注册；所有登录同学均可协作编辑档案并强制留痕；观猫点等基础数据仍由数据库预置。**

> **2026-12-30 v1.12 权限与点位修订（DEVLOG E-027）**：拍照、相册选择、定位在 Android 端改为按需显式申请权限；拒绝时分别保留表单、提示错误或回退校园中心并保留公开点位。观猫点统一为三校区 9 个数据库预置点，真实库、种子 SQL 与离线 Mock 同步，猫咪档案与图片未改。

> **2026-12-30 v1.13 项目资产清理（DEVLOG E-028）**：前后端联调已完成，删除不再需要的离线 Mock 数据层与演示账号快捷入口；本地偏好/搜索历史独立保留，所有业务请求固定走真实 API。同步移除源码中的模拟定位与 Mock 分支，清理旧 IDE 输出并忽略 `out/`。猫咪档案、图片、观猫点数据及用户原型/设计附件未改。

> **2026-12-24 夜联调进展（DEVLOG E-022）**：Android 真机 Redmi 23117RK66C（Android 16）已通过 HBuilderX 5.24 标准调试基座运行，经 ADB reverse 与本机真实 Spring Boot/MySQL 连通。真机 WebView 完成真实登录（服务端 token）、图鉴、详情编辑历史、公开点位地图 Tab 与个人统计读取，5/5 通过。该结果仅为“真机+真实 API”可达性基线，不是独立 APK，也未验证原生高德底图/定位/上传/云打包；详见 [TODO](TODO.md) 与 [DEVLOG](DEVLOG.md) E-022。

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

> v1.2 数据与需求基线见 DEVLOG E-020；H5 与真实后端联调、受限 CORS 修复及浏览器回归见 **DEVLOG E-021**。用户后续已手工导出最新设计图与 DOCX；本仓库不再重导 PDF。

## 工程与验证

- **后端** `backend/`：JDK 17、Spring Boot 4.1.1、Maven 3.9.x。Controller→Service→Repository→Entity，统一 `Result{code,message,data}`、PBKDF2-HMAC-SHA256 密码哈希、内存 Bearer token、JPA 关联/派生查询/分页、Multipart 上传白名单与 UUID 重写、高德 regeo 超时降级、全局异常；无新增 Security/Lombok 等依赖。`mvn -o test` **26 项通过**（含受限 CORS 预检回归）。H5 跨域只开放 `miaoji.cors.allowed-origin-patterns` 配置的本机开发来源，默认仅 `http://localhost:*` 与 `http://127.0.0.1:*`，不使用允许任意站点的 `*`。
- **前端** `miaoji/`：经典 uni-app，Vue 3 Options API，JavaScript。六页三 Tab，`pages/login/login` 支持登录/自主注册，`pages/cat/detail` 对任意登录用户显示编辑入口并展示真实编辑记录，`pages/cat/edit` 保存时由后端留痕，仅建档者显示删除。v1.13 起已删除 `mock/` 和全部 `USE_MOCK` 分支，`utils/config.js` 的 `BASE_URL` 默认 `http://10.0.2.2:8080`，可由 `VITE_BASE_URL` 覆盖；不再有内置演示账号或模拟定位。本地收藏、搜索历史由 `utils/local-state.js` 独立保存。v1.14 已撤回导致“从相册选择”空相册的自定义权限前置层，恢复直接调用 `uni.chooseImage`/`uni.getLocation` 的稳定流程。清理后源码静态校验 0 失败、真实 API 契约/本地偏好测试 14/14；此前真实 H5 联调证据见 DEVLOG E-021/E-023，本轮记录见 E-029。
- **原型** `docs/原型/`：用户已用网页版墨刀重绘并回传 `画布 (3)` PNG；其中 7 张有效终稿已替换旧 PNG 并合成新总览，`F04-F07-新建编辑.png` 因用户回传的对应导出与猫咪详情字节重复，暂保留旧正确图，说明见 [原型说明](docs/原型/README.md)。
- **设计图示与文档**：用户已更新 `docs/diagrams/` 的图示 PNG/XML 与 v1.2 DOCX；新版本不重导 PDF，也不由 AI 再次覆盖用户手工修改的设计基线。
- **保密**：真实数据库口令、AMap Key、Keystore、token 仅在本机忽略的 `.local-secrets/` 或环境变量；仓库只留变量名 `AMAP_WEB_KEY` 等占位。禁止把 `backend/src/main/resources/application.properties` 或种子用户密码哈希写入文档或提交。
- **原生地图与点位（v1.11 → v1.13）**：Android App 分支使用 uni-app 原生 `<map>`/高德 SDK，H5 保留仅用于界面回归的 CSS 展示底图，不再注入模拟点位/模拟定位。三校区 9 处观猫点由数据库预置：怀远校区咖啡屋、菜鸟驿站、食堂后门小花坛、文萃校区图书馆、兰沁苑餐厅、德润楼、贺兰山校区餐厅、文荟楼、教学楼；坐标为数据库预置的 GCJ-02。真实 Android Key 只存在被忽略的本地配置，仓库 `manifest.json` 保留占位符。
- **设备能力（v1.14，替代 v1.12 自定义权限层）**：已删除 `utils/device-permission.js`，编辑/投喂选图与地图定位恢复直接调用 uni-app/系统原生 API，由系统在真正需要时自行处理授权；不再自建权限菜单/拒绝弹窗层。原因是用户确认本机此前早已授权，真机新增的 `chooseImageWithPermission` + Android 14+/16 部分相册权限前置流程出现“从相册选择”后无照片；v1.12 之前的直接调用流程曾被证实可正常上传。该回滚不改变业务接口、数据库、地图点位或 UI 风格。
- **尚未完成**：可安装 APK、定位超时与 regeo 降级、marker 点击跳详情、录屏；本轮权限层回滚后的真机选图/拍照上传复测因设备断开尚未完成，完整新建/编辑/删除/投喂真实写入回归与 401、故障注入仍待补证据；不得以 H5 或静态原型替代真机交付。

## 代码托管

- HTTPS：`https://github.com/qi-qi-qi-web/miaoji.git`
- SSH：`git@github.com:qi-qi-qi-web/miaoji.git`
- 默认分支：`main`

## 真机联调：重启后端后出现“网络连接失败，请检查后端服务是否可用”

这不是数据库名称或口令变更导致的报错。当前 Android 调试配置使用 `VITE_BASE_URL=http://127.0.0.1:8080`，手机上的 `127.0.0.1` 指向手机自己，必须由 **ADB reverse** 临时转发到电脑的 8080。该映射不是永久配置，HBuilderX 调试连接或设备重连后可能只剩它自己的 8000/8001，导致 App 的请求在到达后端前就进入 `uni.request.fail`，页面因此显示上述通用错误。IDEA 重启后端本身不会修改数据库配置。

重启或重连后依次处理：

1. 确认电脑端后端已启动：本机 `curl.exe -i http://127.0.0.1:8080/api/spots` 应收到 JSON（未带 token 时业务码为 401 属正常，说明 HTTP 服务可达）。
2. 用 HBuilderX 自带的 ADB 重新映射端口：`adb -s <设备序列号> reverse tcp:8080 tcp:8080`；再执行 `adb reverse --list` 确认有 `tcp:8080`。Redmi 23117RK66C 的序列号为 `5d668f13`，此命令也可直接运行于 `D:\HBuilderX\plugins\launcher-tools\tools\adbs\adb.exe`。
3. 回到 App 点“重试”或重新进入页面。若设备原本持有重启前的登录 token，后端会返回失效；前端应清除旧会话并回到登录页，重新登录即可。后端 `AuthTokenStore` 是进程内存储，重启后所有旧 token 失效是预期的安全行为，不等同于数据库登录失败。

### 自动恢复 8080 映射

可在连接真机后启动一次仓库内的监听脚本，由它在后台等价执行上面的第 2 步，不必再手工反复输入 `adb reverse`：

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\scripts\watch-android-reverse.ps1
```

脚本同时兼容 Windows PowerShell 5.1 与 PowerShell 7。每 2 秒检查一次：只要检测到状态为 `device` 的手机且电脑 `127.0.0.1:8080` 已能接受 TCP 连接，而当前 reverse 列表缺少 8080，就立即执行 `adb -s <序列号> reverse tcp:8080 tcp:8080` 并校验结果；IDEA 重启后端或 USB/HBuilderX 调试连接重建后会自动补齐，无需改后端业务代码。默认使用 HBuilderX 自带 ADB，可用 `-AdbPath`、`-Serial`、`-Port`、`-PollSeconds` 覆盖；Windows 下也可双击 `scripts\start-android-reverse-watcher.cmd`。运行状态写入 `%TEMP%\miaoji-adb-reverse-watch.log`。该脚本是当前登录会话内的轻量守护，不安装系统服务；电脑重启后重新启动一次即可，若需要登录自启可将其加入 Windows 启动项。

只读看板在后端启动后由同一 Spring Boot 提供，直接用电脑浏览器打开 `http://localhost:8080/dashboard/cats`（或 `http://127.0.0.1:8080/dashboard/cats`）；手机浏览器可访问 `http://<电脑局域网IP>:8080/dashboard/cats`（需放通防火墙），不要用手机的 `localhost`。看板根路径 `/dashboard` 不是页面入口。

若不再使用 USB 调试，可把 `.env.local` 的 `VITE_BASE_URL` 改为电脑的局域网地址、重新构建并放通对应防火墙端口；不要把真实口令、token 或本机 `.env.local` 提交到仓库。
