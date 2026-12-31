# Agent.md — 《喵籍》AI / 开发者协作指南（v1.14）

> **v1.14 最新状态（2026-12-31，优先于以下全部历史）**：用户澄清此前“没有权限弹窗”是因为本机早已授权，不是项目缺陷；真机点“从相册选择”进入空相册。经核对，问题来自 v1.12 自定义 `device-permission.js`/`chooseImageWithPermission` 与 `READ_MEDIA_VISUAL_USER_SELECTED` 等权限前置层，而此前直接调用 `uni.chooseImage` 的版本可正常选图上传。已定向回滚该权限层：删除 `miaoji/utils/device-permission.js`，恢复 `pages/cat/edit.vue`、`components/feeding-sheet/feeding-sheet.vue` 直接调用 `uni.chooseImage`，`api/map.js` 直接调用 `uni.getLocation`，移除 manifest 新增的三个媒体权限；后续清理的 `.env`、本地偏好、新点位和 seed 保留。静态校验 0 失败，隔离清理回归 14/14；设备在修复后已断开，**未完成修复后的真机相册复测**。MySQL 已备份后由官方 schema/seed 重建回初始 34 行与初始自增序列。详见 DEVLOG E-029/TODO v1.14。

> **v1.13 历史状态（2026-12-30 清理后）**：前后端已联调，用户要求清理过期演示资产。已删除 `miaoji/mock/index.js` 及所有 `USE_MOCK`/模拟定位/演示账号分支，API 一律走真实后端；本地收藏与搜索历史改由 `utils/local-state.js` 持久化并在清空时只清偏好。`utils/config.js` 仅剩真实 `BASE_URL`（可由 `VITE_BASE_URL` 覆盖）、校园范围和 Key 环境变量名。`.gitignore` 已加 `out/`，旧未跟踪 `out/` 已删除；HBuilderX 占用的空 `miaoji/mock` 目录不残留文件、不被 Git 跟踪。源码静态校验0失败，隔离 esbuild 真实 API/本地偏好回归14/14。HBuilderX 热重载一度报编译成功，但设备调试基座缺失，未获新真机结果；不要声称已做 APK 或新真机验收。当前说明见 DEVLOG E-028/TODO v1.13，下面文字均为历史版本口径。

> **v1.12 历史状态（2026-12-30；其中自定义权限层已于 v1.14 回滚）**：三校区预置观猫点9个及真实库/seed保留。曾新增的 `miaoji/utils/device-permission.js`、三处权限前置调用与 manifest 三个媒体权限已在 E-029 定向撤回；6只猫及其图片/历史原样保留。旧权限仿真测试和“拒绝仍待人工确认”仅属历史，不再是当前验收项。

> **v1.10 最新状态（2026-12-24 夜，优先于下文 v1.9）**：用户在 Android 真机连接后要求本轮截止在“确认真机、HBuilderX 与网络/后端可达性并推送”。已用 HBuilderX 5.24 标准调试基座在 Redmi 23117RK66C（Android 16，adb serial `5d668f13`）运行；忽略文件 `miaoji/.env.local` 设 `VITE_USE_MOCK=false`、`VITE_BASE_URL=http://127.0.0.1:8080`，通过 `adb reverse tcp:8080 tcp:8080` 访问用户本机真实 Boot。真机 WebView 实测 5/5：登录页、真实登录换 43 位服务端 token、图鉴真实 6 只/4 卡、详情真实建档者与编辑历史、真实公开点位列表及“我的”真实统计，0 异常/0 控制台错误；证据 `.local-secrets/android-real-smoke.log` 与 `.local-secrets/previews/android-*-real-cdp.png`。这是标准基座调试图，不是 APK；原生高德底图/定位、上传、投喂、401、云打包、录屏均未继续实现或验收。真机调试通过 WebView CDP 而非 ADB 注入。详见 DEVLOG E-022；v1.9 H5 结论是历史基线，不覆盖本轮真机口径。

> **v1.9 最新状态（2026-12-24 晚，优先于下文 v1.8 历史）**：用户已实际重绘墨刀原型并从画布（3）导出 PNG、重绘最终图示并修订 DOCX；AI 仅替换 7 张有效终稿和重合成总览，`新建编辑.png` 导出与 `猫咪详情.png` 重复，F04 暂留旧正确图（详见 `docs/原型/README.md`）。联调已完成 H5 本机范围：`miaoji/utils/config.js` 用 `VITE_USE_MOCK=false` + `VITE_BASE_URL` 切换真实后端，默认仍 Mock；`WebConfig` 对 `/api/**` 仅允许配置的 localhost/127.0.0.1 来源，Authorization/Content-Type、无 credentials。`mvn -o test` 26/26（含 `WebConfigCorsTest`）；真实 H5 登录并读图鉴/详情/地图/我的 5/5，无异常；真浏览器新用户注册→他人档案编辑→历史含真实新编辑者/旧新值 4/4，临时用户/历史/档案改动已清理。旧 E-020 中关于“真实 API H5”措辞不准确，Mock CDP 不能作真实联调证据，以 E-021 为准。尚未完成：Android 真机/高德 SDK/定位/相册/APK/录屏，H5 真实新建/删除/上传/投喂写入/401 自动回登录/故障注入。不要把 H5 结果当 APK 或全流程验收。

> **v1.8 紧急覆盖规则（2026-12-24，优先于以下历史状态）**：用户已授权写库和注入种子；已实现并验证普通同学自主注册 API-15（`POST /api/auth/register`，仅创建 user，观猫点由 DB 预置）；所有已登录同学可编辑任意档案 API-06，`editor_id` 强制取 token 用户；同一 `@Transactional` 写档案、相册、编辑历史，未改字段也记录，历史只追加；API-16 `GET /api/cats/{id}/edit-history` 任意登录用户可读，按 `editedAt DESC,id DESC`。**删除仍仅建档者**并可级联 history；前端所有登录同学显示编辑，只有建档者显示删除。实际数据库为六表、真实接口 16 REST+1只读看板；旧文“五表/14接口/仅本人可编辑/不做注册/禁写库/PDF预览/七页”为历史口径，不再作为当前任务约束。原型为8画面（HTML/PNG/总览，墨刀项目已导入8屏，为代码组件待人工按需转原生，未导出新图）；新图示源仅 `docs/diagrams/xml/` draw.io XML，不在本轮导出；需求 DOCX 已按用户版修订，PDF已删除且不要重导。最新证据、测试、种子与已知边界只认 DEVLOG E-020 和实际代码。

> 接手前先读完本文件，再读 [PLAN.md](PLAN.md) 的当前阶段与相关章节。**权威顺序：教师最新通知/课程材料 ＞ 冻结的 PLAN/需求文档/接口清单/schema ＞ 本协作摘要。** 如摘要与基线有细微出入，以 PLAN、文档和实际代码证据为准，并在 DEVLOG 记录更正。

## 1. 当前状态（2026-12-24）

- **阶段：D2 设计基线已交付；D5 前端原型骨架已去重精简；D3/D4/D6 后端真实业务代码已实现，待真实账号/测试数据完成端到端验收。** 2026-12-24 按 TODO 完成后端五实体/五 Repository、认证、档案、点位、上传、投喂、高德适配与只读 Thymeleaf 看板；20 项单测通过，真实空库启动及 16 项只读/鉴权/异常/看板冒烟通过，AMap 有效 Key 与坏 Key 降级探针通过。**用户提供的 MySQL 五表仍为空，本轮未建库/建表/写数据**；因此带 token 的 CRUD/上传成功、投喂写库、有数据看板分页/计数、超时故障注入、完整高德 API-11 链路尚未实测。前端仍默认 mock；不要声称 App 与真实 API 已联调、真机/高德 SDK 运行或 APK 已完成。
- 工作区 `D:\miaoji` 是 Git 根目录，默认 `main`；远端 `origin = https://github.com/qi-qi-qi-web/miaoji.git`（SSH：`git@github.com:qi-qi-qi-web/miaoji.git`）。交接版本以远端最终提交为准。
- 已交付：`PLAN.md`、`README.md`、`docs/需求分析与系统设计文档.docx`（44 页 PDF 预览）、`docs/接口清单.md`、`docs/database/schema.sql`、`docs/diagrams/`、`docs/原型/` 七页 HTML/PNG 与总览。原型是**需求评审静态示意**，不是 App 截图；schema 仅静态核对/可选语法校验，未对真实 MySQL 执行。
- `miaoji/` 是经典 uni-app（Vue 3 Options API、JavaScript）前端原型：`pages.json` 已配登录/图鉴/详情/编辑/地图/我的六页，底部三 Tab 由 `components/app-tabbar` 实现；`cat-card`、`state-view`、`feeding-sheet` 使用 props 入、事件出；`utils/config.js` 默认 `USE_MOCK=true`，`mock/index.js` 保存本地演示数据，`api/` 按此分支调用。演示账号 `qiqi / demo123` 仅本地 mock，地图为 CSS 示意，不是高德 SDK。验证见 E-017/E-018：SFC 静态、mock 运行时 20/20、真实 uni-app H5 构建与 390×844 CDP 烟测 5/5；精简说明性赘文/重复字段后重编译回归通过，这些不是真机/真 API 证据。忽略目录的 `.local-secrets/previews/h5-*-cdp.png` 为实际打包 H5 截图，`docs/原型/` 仍是独立需求原型。
- `backend/`：Boot 4.1.1 / Java 17，沿用参考五项直接依赖；`controller/service/repository/entity/dto/common` 与 `templates/dashboard/cats.html` 已是实际实现。`Cat.sterilized`、`Spot.publicVisible` 映射 Boolean 以适配 MySQL `TINYINT(1)`→JDBC BIT，接口仍输出0/1；不新增 Validation/Security 等依赖，Controller 用显式字段/枚举/文件校验。`mvn test` 20项通过；临时18080 JAR连真库并 validate 成功；`api_smoke_18080.mjs` 16/16仅证明空库边界。详见 [DEVLOG E-019](DEVLOG.md) 与 [backend/README.md](backend/README.md)。
- `application-example.properties` 是跟踪的环境变量占位模板；真实 `backend/src/main/resources/application.properties` 仅在本地忽略文件，含用户本地凭据，禁止读取到提交/文档/回复。`backend/uploads/` 已忽略。真实 Web Key 仅从后端环境 `AMAP_WEB_KEY` 读取；不要把 `.local-secrets/` 或探针日志入库。
- **下一步**：需要用户准备与设计一致的演示账号与测试数据（或授权独立测试方案）后，实测授权 login→token、CRUD/上传/投喂、有数据看板以及 Apifox/Postman 截图，再切换前端 `USE_MOCK=false` 与真机联调。遵守边界：不自行建库/建表/导种子/修改数据、不将 `ddl-auto` 改为 update、不启动 MuMu；后续调试优先真机；确需新增 Maven 包时先说明必要性，不默认扩张依赖。

## 2. 文档地图与操作协议

1. [PLAN.md](PLAN.md)：任务书复盘、范围、冻结字段/接口、地图方案、红线、D1–D8、交付矩阵。需要细节直接读对应章节。
2. [需求分析与系统设计文档.docx](docs/需求分析与系统设计文档.docx) / [接口清单.md](docs/接口清单.md) / [schema.sql](docs/database/schema.sql)：编码前基线；同一事实在字段、枚举、路径、权限上必须一致。
3. [TODO.md](TODO.md)：历史任务编号及 v1.1 当前状态说明；不要盲信 v1.0 旧条目的技术措辞。
4. [DEVLOG.md](DEVLOG.md)：真实执行历史与证据索引；每完成一个可验收阶段**追加** `E-xxx`，旧记录保留历史，不静默改结论。准确命令/输出、错误原文、截图/产物路径、决策原因、未解决项、下一步都要有。
5. 外部资料：任务书在线文档与高德/uni-app 官方文档链接见 DEVLOG；不复制北大猫协图片、猫名、数据、代码或文案。

**变更纪律**：先做影响分析 → 更新 PLAN/DEVLOG 与变更记录 → 同次同步文档图源、schema、实体/DTO/Service/Controller、接口清单与 App 调用 → 重跑测试、重截最终证据。任何真实降级必须先写入需求文档/PLAN 并与实际一致。不要写与行为不符的注释。

## 3. 任务书硬约束（不可“优化”掉）

- **技术栈**：JDK 17；Maven 3.9.x（镜像 id `nxu-course-mirror`、`mirrorOf=central`）；Spring Boot 按用户提供的参考 `D:\WEB2\spring-mvc-pratice\pom.xml` 固定 **4.1.1**（覆盖设计早期 4.0.8），Boot 4 Web artifact 是 `spring-boot-starter-webmvc`（不是 `spring-boot-starter-web`）；项目只保留参考工程的 `spring-boot-starter-webmvc`、`spring-boot-starter-thymeleaf`、`spring-boot-starter-data-jpa`、`mysql-connector-j`、测试作用域 `spring-boot-starter-test`，非必要不新增。MySQL **8.4.11**、3306、`utf8mb4`、`ddl-auto=validate`、非 root 最小权限账号、库 `train_<学号>`、连接串带 `characterEncoding=utf8`。后端端口 **8080**，时间 `yyyy-MM-dd HH:mm:ss`。
- **App**：经典 uni-app（非 uni-app x）、**Vue 3 Options API**、JavaScript；只用 `data/methods/computed/onLoad/onShow`，禁止 `setup()`、`ref/.value/reactive`、TS、UTS；禁止第三方 UI 库、Spring Security、MyBatis-Plus、Lombok 等未声明依赖。禁止 H5 预览作为运行/验收方式。
- **四项必做微课能力**：JPA 关联与分页；登录鉴权（内存 token Map、Bearer、storage key=`token`、失败 **HTTP 200 + JSON code 401**）；图片上传（MultipartFile + 静态映射 + DB 只存相对路径）；统一响应/全局异常。四者不得悄悄降级。
- **路径**：现有前端工程在 `D:\miaoji\miaoji\`，后端结构占位已建在 `D:\miaoji\backend\`。不要再用旧路径 `D:\期末实训` 或旧 `app/` 目录覆盖现有骨架。Android/HBuilderX 实际构建时留意工具对中文路径的限制，能实测才声明，勿擅移目录丢历史。
- **不可泄露**：真实数据库口令、AMap Web/Android Key、Keystore 与口令、token、签名私钥不进 Git/日志/前端响应/文档。真值只在 `.local-secrets/`（已忽略）或本机环境。密钥命名：`AMAP_ANDROID_KEY`、`AMAP_WEB_KEY`。`application-example.properties` 仅占位。

## 4. 冻结的产品与领域语义

- 产品：**喵籍 — 校园观猫档案管理应用**；Android 端采集/互动，后端唯一业务与数据出口，Web 看板只读。**档案/图鉴为主体；投喂只是详情附属；地图是特色，定位/逆地理是可选增强。**
- **F 编号**：F01 登录、F02 图鉴、F03 详情、F04 档案维护（新建/编辑/删除）、F05 观猫地图、F06 定位附近、F07 观猫点选择、F08 投喂小记、F09 我的、F10 只读看板。原型映射为 F01 登录；F02 图鉴；F03 详情（含 F08 入口）；F04/F07 共用新建编辑表单（F07 选择区块内嵌）；F05/F06 共用地图（F06 定位增强）；F09 我的；F10 桌面看板。F08 静态原型仅体现详情入口，不伪造独立运行表单。
- **六页 + 三 Tab**：`pages/index/index` 图鉴 Tab、`pages/map/map` 地图 Tab、`pages/mine/mine` 我的 Tab；`pages/login/login`、`pages/cat/detail`、`pages/cat/edit` 非 Tab。组件 `components/cat-card`、`state-view`、`feeding-sheet` 用 easycom；通信 props 入 / `$emit` 出。目录四类 `pages/components/utils/api` 齐全，`utils/config.js` 是唯一 baseURL 处。
- **数据模型五表**：`user`、`spot`、`cat`、`cat_photo`、`feeding_log`。完整列/类型以 `docs/database/schema.sql` 与文档 §8 为准；不要恢复早期 `health_record` 或编造旧字段 `password`。
- **枚举**（数据库 CHECK + DTO `@Pattern` 双重）：`gender` 公/母/未知；`friendliness` 亲人/可接近/警惕/怕人/未知；`health_status` 健康/需观察/治疗中/未知；`life_status` 在校/毕业/休学/喵星。`sterilized`、`public_visible` 为 TINYINT 0/1。
- **归属/投喂**：仅 `created_by` 本人可修改/删除档案；其他登录用户可读可投喂；不可改归属。仅可为存在且 `life_status='在校'` 的猫新增投喂；`fed_at` 不得晚于服务器当前时间 +5 分钟；`food_type` 1–30，`note` ≤500；成功投喂不得改变档案归属/更新时间（按契约实现）。
- **隐私/地图**：spot 是公开、粗略、带 `radius_m`（默认 80、20–500）的观猫点，坐标系 GCJ-02，不是猫咪实时定位，不存精确猫窝/轨迹，投喂不附 GPS。仅 `public_visible=1` 且猫 `life_status='在校'`、spot 非空才进入 markers/附近计数。定位失败回校园中心但保留公开 markers；Web 逆地理失败仍返回 nearby spots；不得静默替换为未声明降级。
- **密码/token**：PBKDF2-HMAC-SHA256（随机盐、120000 迭代、256 bit）编码入 `password_hash`；登录发 SecureRandom 32 字节 Base64URL token，存 `ConcurrentHashMap<String,Long>`，退出 remove，无 Spring Security/JWT；响应 DTO 永不返回哈希/token 以外的敏感值。

## 5. 后端实现提醒（D3+ 以基线为准）

- 包 `edu.nxu.miaoji`：Controller → Service → Repository → Entity；`dto` 校验输入，`vo/dto` 输出防懒加载/循环引用；Controller 不直接调 Repository/不写业务；Service 事务/归属/规则；Repository 继承 JpaRepository，至少 3 个派生查询 + Pageable/@Query；JPA 关联 `@ManyToOne`/`@OneToMany(mappedBy=...)` 必须真实使用。
- `/api/**` 统一 `Result<T>` 三字段 code/message/data；所有已处理响应（含业务/鉴权错误）HTTP 200；登录免 token，其余 `/api/**` 由 AuthInterceptor 校验 `Authorization: Bearer`；401 清除 App token 回登录，不能跳循环。未知路径/校验/上传超限/数据完整性等由全局异常转统一体，不泄露堆栈/SQL/Key。
- 图片：只存 `/uploads/cats/<uuid>.<ext>` 相对路径；服务端校验白名单（按契约）、UUID 重命名、外部目录、资源映射；封面必填且不进相册表；相册全量替换；禁止外链/`..`/反斜线/任意客户端磁盘路径；删旧文件 best-effort、不越界。
- 高德：仅 `AmapService` 从环境读取 `AMAP_WEB_KEY`；regeo `GET https://restapi.amap.com/v3/geocode/regeo?key=…&location=经度,纬度&extensions=base&output=JSON`，经度在前，总超时≤3s；校验 status=1/infocode=10000，失败返回已算好的 spots+`addressResolved=false`。日志脱敏 Key。Android Key 仅本地注入 `manifest.json` 的 App 配置，发布证书 SHA1 已绑定；debug 证书若不同另行登记，不冒用。
- schema 是权威 DDL；后续写 `seed.sql`、实体、测试均对齐字段/CHECK/FK/索引。数据库实际 `SHOW CREATE TABLE` 与 ER/schema/Entity 最终必须逐字段一致（一票否决）。

## 6. App 实现提醒（D5+）

- 严格 Options API；`utils/request.js` 封装 uni.request 自动 Bearer、code 归一、401 清 storage 跳登录（只一次）；`utils/config.js` 导出 BASE_URL/CAMPUS_CENTER/CAMPUS_RANGE。token storage key 固定 `token`；本地收藏 `miaoji_favorites` 等需真实展示。`onShow` 重新请求是闭环，不依赖下拉刷新。
- 列表三态 loading/empty/error+retry；地图页点位/附近同样有可重试状态。`uni.uploadFile` 手动带 token并解析 JSON；图片存返回的相对 path，显示拼 BASE_URL。不要 HTML localStorage、不依赖 H5。
- 地图 markers：id 必须 number，经纬度数值 GCJ-02，iconPath 为真实存在的静态图标；初始中心 `CAMPUS_CENTER`；点 marker 显示公开点与该校猫卡跳详情。定位仅点按钮触发 `uni.getLocation({type:'gcj02'})`，校验校园合理范围后调 nearby，失败回默认中心并保留 markers；不要强制定位阻塞 onLoad。
- 设备权限/拍照/打包/SDK 底图均需真机或模拟器实测；HBuilderX 云打包和证书以实际结果记录，勿编造。

## 7. 质量门与文档维护

- 一票否决：App 无法运行、后端无法启动、ER 与实际不符、接口清单与代码不符、截图与最终代码不符。必扣：注释与行为不符、未声明降级、仓库真实密码。不要靠改文档掩盖失败。
- **验证优先**：命令实际返回、页面/设备截图、接口请求+HTTP状态+JSON、DB查询结果才算证据；设计静态产物明确标注“设计/原型/未运行”。图片/原型可用作需求证据，不得冒充运行截图。
- **收尾五件套**：真实实现/测试或静态校验 → 文档/契约同步 → 证据归档且敏感脱敏 → DEVLOG 追加 → TODO/PLAN 状态更新。
- **D2 已完成（仅设计，历史成果）**：PLAN v1.1；需求设计 DOCX/PDF（章节 2–4 约 6,400 余汉字，22 表 6 幅插图）；接口清单 14 REST+1 看板及样例语法校验；schema 五表设计；系统总体/功能/业务流/时序/E-R 五类图；七页原型；AMap Android 发布 SHA1/包名绑定与 Web Key 创建；Git 仓库托管。详见 DEVLOG E-008 起。此后已进入编码：后端配置见 E-016，前端本地 mock 原型见 E-017。
- **仍开放**：教师确认；真实数据下的授权接口验收与前端真后端联调；真机/模拟器地图/定位/上传/云打包、APK/录屏/任务书要求的最终运行截图。不要在最终交付把设计、本地 Mock 或空库单测当成端到端完成。
