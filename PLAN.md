# PLAN.md — 《喵籍》全栈综合实训实施计划

> **v1.14 最新修订（2026-12-31 · 回滚空相册相关权限层并重置数据）**：用户确认此前无权限弹窗源于本机已授权而非项目问题；新增权限前置后真机“从相册选择”进入空位置。最小回滚 v1.12 自建的 `device-permission.js`、编辑/投喂/定位三处前置调用与 manifest 三媒体权限，恢复稳定直接调用 `uni.chooseImage`/`uni.getLocation`；保留 v1.13 清理、v1.12 的九点位/seed/业务改造。修复后真机因设备断开未复测。MySQL 已备份并由 `schema.sql` + `seed.sql` 重建，恢复 user3/spot9/cat6/cat_photo2/feeding_log8/cat_edit_history6 与初始自增。详见 DEVLOG E-029 与 TODO v1.14；以下版本条目为历史记录。

> **v1.13 最新修订（2026-12-30 · 联调后资产清理）**：离线 Mock 已完成历史使命，用户要求清理无用演示/生成资产。现行基线为真实 API：删除 `miaoji/mock/index.js` 及 `USE_MOCK`、模拟定位和演示账号逻辑，保留独立 `utils/local-state.js` 真实本地偏好；`.gitignore` 忽略 `out/` 并删除旧未跟踪产物。六页业务、数据库预置点、猫资料/图片、真实 Android 权限与高德接入、原型及设计文档均保留。验证 14/14 + 静态0失败，未取得清理后新真机/APK证据；详见 DEVLOG E-028 与 TODO v1.13，以下版本条目为历史记录。

> **v1.10 增量（2026-12-24 夜）**：按用户要求，本轮只做到真机/HBuilderX/网络与真实后端可达性确认并推送，不继续原生地图或新功能。Redmi 23117RK66C（Android 16）通过 HBuilderX 5.24 标准调试基座运行 miaoji，忽略 `.env.local` 构建为 `VITE_USE_MOCK=false`、`VITE_BASE_URL=http://127.0.0.1:8080`，借助 `adb reverse` 连通主机真实 Boot；真机 WebView 登录取得真实服务端 token，图鉴/详情历史/公开点位/我的真实数据 5/5 通过（0 异常）。未生成 APK，未实现/实测原生高德地图、定位、上传、投喂或 401 故障，不得将本轮可达性基线表述为最终验收。详见 DEVLOG E-022 与 TODO v1.10；以下旧阶段描述保留历史。

> 版本：v1.9（2026-12-24 晚：真实 H5 × Spring Boot/MySQL 联调与受限 CORS）　历史：v1.8 紧急协作修订、v1.6 后端业务实现、v1.5 前端去赘文、v1.4 前端骨架、v1.3 配置、v1.2 结构补记、v1.0
>
> **v1.9 增量与优先口径**：v1.2 协作业务和实际六表/种子继续有效；`utils/config.js` 仅在构建时 `VITE_USE_MOCK=false` 才走真实 API，`VITE_BASE_URL` 决定地址，未设置默认离线 Mock。真实 H5 跨源请求暴露浏览器 CORS 缺口的实际联调问题，已对 `/api/**` 开放显式配置的本机开发来源（默认仅 localhost/127.0.0.1，任意来源仍拒绝；凭据在 Header/Bearer 非 Cookie）。验证：后端26/26（含2项CORS回归）、静态0失败、真实H5登录与读取5/5、真实H5注册后跨用户编辑留痕4/4；临时账号/历史/档案已清理。H5联调不是真机/Android/高德SDK/APK证据；真实上传、建档、删除、投喂写、401回登录及故障注入仍未在H5全链闭合。详细证据和曾出现的缓存误导排查见 DEVLOG E-021。用户已重绘最终图示/DOCX/墨刀原型，AI 不回写其成品；仅原型替换中 F04 因重复错误导出暂留旧图。以下 L39–L43 及 L209/L219 关于空库、没有CORS、未真实联调的字句为历史。
>
> **v1.8 权威口径（优先于下文历史冻结口径）**：用户 12:06 明确授权修改/注入原始数据；平台开放普通同学自主注册（`POST /api/auth/register`，观猫点等仅数据库预置、不开放写接口）；**所有已登录同学**均可编辑任意猫咪档案（`PUT /api/cats/{id}`），实际编辑者取 token；每次成功保存同一事务写 `cat_edit_history`，无改字段也记“未修改字段”，历史只追加。删除仍仅建档者 `created_by`，其他登录用户403；建档者删除级联相册、投喂与历史。数据库升级为六表（新增历史），接口为 **16 REST+1看板**，前端六页三Tab、8个原型画面已同步。旧文中“五表、14接口、仅本人可编辑/删除、不做注册、禁写库、PDF预览、仅七页”均已被本节取代，仅保留历史记录；具体真实验证和边界见 DEVLOG E-020。本轮需求文档按用户修订版格式更新，新图示只交 `docs/diagrams/xml/` 可编辑 XML，未导 PNG/PDF，DOCX 对未得图处仅留占位说明。
> 项目：**喵籍** — 校园流浪猫图鉴与观猫地图　｜　工作区：`D:\miaoji`　｜　默认分支：`main`
> 远端：`origin = https://github.com/qi-qi-qi-web/miaoji.git`（SSH：`git@github.com:qi-qi-qi-web/miaoji.git`）
> **当前阶段：D2 设计基线已交付；D5 六页三 Tab 前端 mock 已实现并经界面精简回归；D3/D4/D6 后端业务代码已按 TODO 实现并完成20项单测、真实空库启动与16项只读边界冒烟。** 用户已提供并连接本地 `miaoji` 数据库，五表为空；边界是禁止本轮自行建库/建表/导种子/写数据。故真实账号授权写入、上传回显、投喂落库、有数据看板、超时故障注入、App↔真后端与真机验收尚未完成。用户最新指示为「按 todo 进入下一阶段」，本轮落实为可独立编码的业务实现，不等同全部验收通过。D1–D8 是教学日程，不是对已完成工作的声称；以文件、命令与运行证据为准。
>
> **2026-12-23 晚最新边界（优先于下文旧阶段措辞）**：用户已提供数据库并连接，授权本轮只读连接/启动校验；不得自行建库、建表、导种子、修改表数据或把 `ddl-auto` 改为 update。当前本地项目数据库名为 `miaoji`，真实凭据只存被忽略的本机配置。后续调试尽量使用真机，**不要启动 MuMu 模拟器**。后端 Spring Boot 版本以用户提供参考 `D:\WEB2\spring-mvc-pratice\pom.xml` 的 **4.1.1** 为准，覆盖设计早期记载的 4.0.8；沿用其 5 项直接依赖，不随意新增包。

---

## 0. 任务书复盘：v1.0 计划是否满足要求？

依据：[全栈综合实训任务书](https://datawits.feishu.cn/docx/Kxeidx254oT0k7xYKA9cukNinrf)（2026-12-23 读取核对，原始快照保存在本地忽略目录，不入库）。

**结论：v1.0 的产品范围、技术口径和 P0 功能方向基本正确，可作为基线；但只做到“开发计划”，不足以作为满足任务书的全部项目管理与交付计划。v1.1 保留正确部分，并补上下列缺口。**

| 任务书要求 | v1.0 的情况 | v1.1 的处理 |
|---|---|---|
| §2 最小功能集、§3 技术口径、§4 四项微课 | 覆盖充分：F01–F10、6 个 App 页面、3 Tab、组件、三态、token、上传、JPA、分页、统一异常等均有落点 | 保留；把“草案字段”冻结为可执行字段字典，并明确降级口径与验收证据 |
| §5 D1–D8 里程碑及当日退出条件 | 只列 D1–D7，无 D8 答辩，且把多项任务混排，未完整保留每日硬门槛 | 改为与任务书逐日对齐的 D1–D8 表；D6 明确上午提交/设备/本地存储，下午看板/联调/打包；D7 上午补救归档、下午答辩；D8 答辩 |
| §5.2 答辩两个必演动作与请求生命周期 | 有描述，但未形成验收脚本 | 写入第 9 节验收命令/演示步骤与证据清单：接口写入→App onShow 发现；App 提交→接口查询；口头解释 DispatcherServlet→Controller→Service→Repository→DB→JSON→渲染 |
| §6 交付物 01–09 与归档目录 | 有总述，未逐项映射到“编号＋路径＋责任阶段＋完成证据” | 新增第 10 节交付物矩阵，按 01–09 逐项规定命名、证据和门禁；最终打包名保留“学号-姓名-项目名”要求，学号姓名待本人补充 |
| §6 对 D2 的明确要求 | 仅列为“要画/要写”，没有规定输出物、完整性标准与检查方式 | 现在将 D2 物化为 `docs/` 下的文档、ER 图、schema.sql、7 页原型、功能架构图、14 条接口清单、系统总体/业务流程/时序图；字段、路径、示例统一 |
| §7 评分口径（100 分）与观察证据 | 完全未覆盖 | 新增第 8 节评分对照，把每个分值绑定到证据，不以“写了计划”当作完成 |
| §8 一票否决与必扣项 | 只散见于风险表，未列硬红线 | 新增第 7 节红线清单；特别约束 ER/schema/实际表一致、接口清单与 Controller 一致、截图与最终代码一致、仓库零真实密码 |
| §9 设备/打包实测偏差 | 提到部分地图定位与云打包风险，但未纳入全部已知偏差 | 更新风险表：不把定位当必做；不依赖 getSetting 等；MuMu 自动授权不能证明授权；APK 日志不可靠，以界面/接口证据为准；云打包早验证；Boot 4 artifact 提醒 |
| 安全码 SHA1 与包名 → 高德地图 | 仅列为 D1 待办，无实际配置状态与密钥管理计划 | 已完成：专用发布签名证书、调试证书指纹与包名 `com.qiqiqi.miaoji`；高德应用 `miaoji` 下已建 Android 地图 Key `miaoji-android`（发布版/调试版 SHA1 均已绑定并回读确认）和后端 Web 服务 Key `miaoji-web`。真实 Key 只进被忽略的 `.local-secrets/`，绝不进仓库/APK 源码外的提交物/文档；引用时用环境变量名 |
| Git 托管与可追溯 | 提及交付 Git，未列远端、分支、忽略与秘密检查 | 新增第 11 节：初始化 `main`、远端 origin、提交前 `git diff --cached`/敏感值扫描、推送后 `ls-remote` 与远端内容验证 |
| 版本/工作区漂移 | 原计划多次引用旧路径 `D:\期末实训`，而当前实际为 `D:\miaoji`；旧骨架目录名 `app/` 与当前 `miaoji/` 不一致 | 统一以本文件的项目路径为准：uni-app 现有工程在 `miaoji/`，后端将建在 `backend/`，设计物在 `docs/`；不再引用旧路径 |

### 0.1 本次设计阶段已经形成的事实与仍待验证的事项

- **已做（设计/配置）**：`docs/database/schema.sql`（5 表 DDL）；`docs/需求分析与系统设计文档.docx`（3,274,879 字节；PDF 预览 44 页；22 张表、6 幅插图；章节 2–4 共 6,425 汉字，超过 2,000 字要求）；`docs/diagrams/` 五类图 PNG（其中 ER/系统总体/功能架构/业务流程图附 DOT/SVG 图源）；`docs/接口清单.md`（14 REST+1 看板）；`docs/原型/` 七页可点击 HTML/PNG 与总览；本 PLAN；根 README/.gitignore；Git 提交并推送。
- **已做（外部平台）**：高德控制台的包名、发布版 SHA1 与调试版 SHA1 均已绑定到 Android Key，并重新打开设置确认保存；Web 服务 Key 已建，将来只由后端通过 `AMAP_WEB_KEY` 读取。调试指纹只用于本地 debug 包，不改变“发布签名与发布包以发布证书为准”的门禁。
- **已做（托管证据）**：设计提交 `638948556a16f33cd9cb3aeb9e4e0f35db776886` 已推送 `origin/main`，`git ls-remote` 与从公开远端浅克隆的树哈希均核对一致；本机 `.local-secrets/`、真实 Key/Keystore 均未入库。详见 DEVLOG E-013。
- **已做（D3 基础配置，2026-12-23 晚；后续实现见 E-019）**：`backend/` 已实现 `MiaojiApplication`、`JacksonTimeConfig`、`StaticResourceConfig`、`AuthTokenStore`、`AuthInterceptor`、`WebConfig`；截至 E-016 时其余业务分层/看板为占位，现已在 v1.6 更新为真实实现。`mvn -o -q test` 当时6项通过；JAR在8080启动，Hikari连接用户准备的`miaoji`库，`ddl-auto=validate`、`open-in-view=false`生效；上传目录只读GET200、目录/不存在404；`/api/**`缺失/无效token返回HTTP200+code401、无宽CORS。未执行DDL/DML。详见 E-016。
- **已做（D5 前端原型骨架，2026-12-23 晚）**：`miaoji/` 六页与三 Tab、`app-tabbar`、`cat-card`/`state-view`/`feeding-sheet`、`api/`、`utils/`、`mock/index.js` 已实现；默认 `USE_MOCK=true`，登录 `qiqi / demo123` 仅本地演示。已有 SFC 静态校验、mock 20 项运行测试、真实 uni-app H5 构建和 390×844 CDP 烟测 5/5 的证据；地图仍是 CSS 示意，未做真机/高德 SDK/真实上传与后端联调。详见 E-017。
- **已做（D5 清爽化回归，2026-12-23 晚）**：按用户要求精简登录/图鉴/详情/地图/我的/编辑/投喂 Sheet 的重复说明与说明性赘文，保留必要安全/占位声明；SFC 静态校验0失败、mock 20/20、最终 H5 重新编译、CDP 5/5及编辑/Sheet视觉回归通过。详见 E-018。
- **已做（D3/D4/D6 后端业务，2026-12-24 上午）**：五 Entity/枚举、五 Repository、统一响应/异常、真实 PBKDF2 登录/token/退出、档案 CRUD/归属校验、点位/附近排序、投喂、上传/静态映射、高德 regeo 适配与只读 Thymeleaf 看板已实现。`mvn test` 20项通过；临时18080 JAR连真实空库 validate 成功，16项只读/401/异常/看板冒烟通过；AMap 有效Key/坏Key探针通过。`sterilized/publicVisible` 实体适配 JDBC BIT 为 Boolean，DTO仍0/1；未改库表/写数据/新增依赖。详见 E-019。
- **仍待实际验证**：用户库目前为空且本轮禁止写库/造种子，因此真实口令成功登录换token、带token新增/编辑/删除/上传/投喂落库、公开点位实际行、有数据看板、超时/断网故障注入、App → 自己 Boot 的真实请求、真机页面/设备能力（相册相机/上传）、高德 Android SDK 地图/定位/云打包、APK/录屏均待验收；不要把空库单测/Mock/H5当端到端完成。
- **不是当前承诺的产物**：未实现功能、运行截图、APK、录屏仍属于后续；需求设计中的接口/字段是冻结契约，编码开始后不得静默偏离。

---

## 1. 产品定位与范围

### 1.1 一句话

像翻“猫咪户籍册”一样浏览校园猫咪的影像档案，再用高德地图找到**公开、粗略的观猫点**，而不是实时追踪猫的精确位置。

### 1.2 三条产品原则

1. **图鉴优先**：一猫一档的“证件照/封面 + 档案”，是首页主体。
2. **地图有存在感**：底部 TabBar 单独设“地图”页；高德地图展示公开点，后端用高德 Web 服务逆地理编码是差异化亮点。
3. **投喂是附属**：不放入 TabBar、不做排行榜/主信息流；只在详情页中以 Sheet 呈现最近记录与新增入口。

### 1.3 明确不做（范围边界）

- 不做实时猫定位/轨迹、精确猫窝坐标公开；只维护人工种子数据确定的公开观猫点。
- 不做领养交易、支付、即时聊天、评论广场、猫粮商城、AI 识猫、猫脸识别、复杂关系图谱。
- 不做完整 Web 管理后台；仅 1 个只读 Thymeleaf 数据看板。
- 不引入第三方前端 UI 库；不使用 Composition API、TypeScript、UTS、Spring Security、MyBatis-Plus。
- 不以 H5 预览作为运行或验收方式；目标是 Android App。仅用 `options` API 的 Vue 3 写法。
- 不做手机号/短信/找回密码/多角色权限；注册仅普通登录同学，观猫点由数据库预置；演示账号由种子数据提供（v1.8 已开放账号自主注册）。
- P1 选做不进基线：云端收藏、观猫点提报/管理、POI 周边搜索、下拉刷新、健康事件时间线、领养专区。

### 1.4 参考与原创边界

只学习公开报道中校园猫“图鉴/证件照/在校—毕业—休学—喵星”的信息架构，不复制北大猫协小程序（非官方/非合作）的图片、猫名、文案或代码。自有实体 `spot`、`cat_photo`、投喂小记和地图接口，种子数据全部原创。

---

## 2. 用户、功能与界面范围（基线不变）

- 唯一业务角色：**登录同学**。可浏览图鉴/详情/地图、维护自己创建的档案、为在校猫写投喂小记、查看个人数据。
- 未登录：App 启动无 token 时进入登录页；除 `POST /api/auth/login` 外，所有 `/api/**` 要求 `Authorization: Bearer <token>`。
- 种子 `spot` 由 SQL 初始化、看板只读；无独立管理员账号或管理端。
- D2 原型为 6 个 App 页面 + 1 个看板桌面页；6 个 App 页面均属于约定页面，不与“≥5 页”混淆。

| 编号 | 功能（P0） | 关键内容/验收点 |
|---|---|---|
| F01 | 登录与登录态 | 固定演示账号登录、退出、重启后失效由重新登录处理；内存 Map、统一 401 |
| F02 | 喵籍图鉴 | 列表 + 关键字/状态/亲人程度/观猫点等组合条件和分页；三态；卡片展示 |
| F03 | 猫咪档案详情 | 封面/相册、基础字段、公开观猫点卡片、最近投喂；编辑/删除入口按归属显示 |
| F04 | 档案维护 | 新建/编辑/删除自己的档案；前端校验、多图上传、只在编辑界面可选公开点 |
| F05 | 观猫地图 | `<map>` markers；点 marker 看公开点及该点在校猫卡片、可跳详情；可重试状态 |
| F06 | 我的位置与附近观猫点 | 定位(GCJ-02)→边界合理性检查→后端逆地理+距离排序；失败不阻塞地图主流程 |
| F07 | 观猫点选择与预览 | 表单从公开点选择或“不上地图”；只读小地图与“粗略位置不代表实时位置”提示 |
| F08 | 投喂小记（附属） | 详情 Sheet：新增、最近记录；所有登录同学可记录；仅在校猫可新增 |
| F09 | 我的 | 登录用户信息；我的档案、我的投喂小记、本地收藏等入口；退出 |
| F10 | 喵籍数据看板 | Thymeleaf：只读列表 + 条件查询 + 简单计数，无新增/编辑/删除 |

### 2.1 App 页面、组件与本地存储

| 页面 | 路径 | 类型 | 主要职责 |
|---|---|---|---|
| 图鉴 | `pages/index/index` | Tab 1 | 搜索/筛选/分页/卡片列表/三态；onShow 刷新 |
| 观猫地图 | `pages/map/map` | Tab 2 | 高德地图 markers、点位卡片、定位按钮/附近卡片 |
| 我的 | `pages/mine/mine` | Tab 3 | 用户信息、我的档案/投喂入口、本地收藏、退出 |
| 登录 | `pages/login/login` | 非 Tab | 用户名/口令、前端校验、保存 token=storage key `token` |
| 猫咪详情 | `pages/cat/detail` | 非 Tab | 封面相册、完整档案、公开点位、投喂 Sheet、归属操作 |
| 新建/编辑档案 | `pages/cat/edit` | 非 Tab | 带校验表单、图片选择/上传、从公开点选择 spotId |

- easycom 组件：`components/cat-card/cat-card.vue`（`props: ['cat']`，`$emit('select', cat.id)`）；`components/state-view/state-view.vue`（`props: ['status','message']`，`$emit('retry')`）；`components/feeding-sheet/feeding-sheet.vue`（`props: ['catId','visible']`，`$emit('close')`、`$emit('saved')`；至少前两个必须完成，P0 仍以功能清单为准）。
- 本地存储：必须 `token`；`miaoji_favorites`（本地收藏猫 id 数组）；可选 `miaoji_search_history` 或 `miaoji_edit_draft` 至少一项。收藏仅本地不参与推荐/权限。
- 设备能力：`uni.chooseImage` 相册/相机；按任务书真机验证授权/拒绝/选择/上传回显。定位仅为地图增强，不作为满足“设备能力”的唯一证据。

---

## 3. 冻结的数据模型（v1.1，与 ER 图/schema.sql/文档一致）

### 3.1 表与字段

完整类型、默认值、CHECK/FK/索引见 [docs/database/schema.sql](./docs/database/schema.sql)；ER 图见 [docs/diagrams/ER图.png](./docs/diagrams/ER图.png)。以下仅列字段名，表是权威 DDL。

| 表 | 字段 | 用途 |
|---|---|---|
| `user` | `id`, `username`, `password_hash`, `nickname`, `avatar_path`, `created_at` | 登录用户；`username` UNIQUE；口令仅存 PBKDF2 编码串 |
| `spot` | `id`, `name`, `address`, `longitude`, `latitude`, `radius_m`, `public_visible`, `description`, `created_at` | 公开粗略观猫点；经度/纬度 `DECIMAL(10,6)`，GCJ-02；`radius_m` 默认 80，限制 20–500 |
| `cat` | `id`, `name`, `gender`, `coat_color`, `personality`, `friendliness`, `health_status`, `sterilized`, `life_status`, `relationship_note`, `story`, `cover_path`, `spot_id`, `created_by`, `created_at`, `updated_at` | 核心档案；`spot_id` 可空；`cover_path` 必填且只存 `/uploads/...` 相对路径；`relationship_note` 为 VARCHAR(500)，`story` 为 TEXT |
| `cat_photo` | `id`, `cat_id`, `path`, `caption`, `sort_order`, `created_at` | 相册附属（不含封面），按 `(sort_order,id)` 升序 |
| `feeding_log` | `id`, `cat_id`, `user_id`, `food_type`, `note`, `photo_path`, `fed_at`, `created_at` | 附属投喂记录；`photo_path` 可空；`fed_at` 为业务发生时间 |

### 3.2 关系、约束与语义

- 关系：`spot 1—N cat`（`cat.spot_id` NULL 允许）；`user 1—N cat`（`created_by`）；`cat 1—N cat_photo`；`cat 1—N feeding_log`；`user 1—N feeding_log`（`user_id`）。
- DDL 删除规则：`cat` 删除 → `cat_photo`、`feeding_log` 级联删除；`spot` 删除 → `cat.spot_id` SET NULL；`user` 被引用时 RESTRICT（接口不提供删除用户）。应用层无歧义写清。
- 枚举（数据库 CHECK + 请求 DTO @Pattern 双重约束）：`gender`: 公/母/未知；`friendliness`: 亲人/可接近/警惕/怕人/未知；`health_status`: 健康/需观察/治疗中/未知；`life_status`: 在校/毕业/休学/喵星。`sterilized` 用 TINYINT(1) 0/1（Java `Integer`，JSON 数值 0/1，避免与数据库类型校验冲突）；`public_visible` 同理 1公开/0隐藏。
- 地图准入：返回 markers 或附近点位时，只统计/呈现 `public_visible=1` 且 `life_status='在校'` 的猫；`spot_id IS NULL`、隐藏点、非在校猫绝不进地图；图鉴/详情仍可浏览非在校档案（隐藏点关联在普通用户详情响应中视为不公开）。
- 投喂规则：只能为数据库中存在且 `life_status='在校'` 的猫新增；`fed_at` 必填格式 `yyyy-MM-dd HH:mm:ss`，不得晚于服务器当前时间 5 分钟；`food_type` 1–30 字；`note` ≤500 字。所有登录同学可读某猫记录、可写；`GET /api/feeding-logs/mine` 按 user_id 过滤。
- 归属规则：仅 `created_by` 本人可 PUT/DELETE 该 `cat`；其它登录用户 403；`created_by` 不因请求体改变；记录创建后不可改归属。
- 图片规则：只存相对 `/uploads/cats/<uuid>.<ext>`；`coverPath` 必填、`photoPaths` 为附加相册（可以为空数组）；编辑为全量替换相册；`coverPath`/`photoPaths` 必须匹配上传接口返回的相对路径、不得为外链、不得含 `..`/反斜线；服务端不信任客户端任意路径，严格正则/白名单校验且确认真实文件位于上传根。封面不进 `cat_photo`，更新时清掉的旧附属文件做 best-effort 清理并记录日志，失败不阻断事务返回。
- 数据库保持 InnoDB、utf8mb4、`COLLATE utf8mb4_0900_ai_ci`；`ddl-auto=validate`；schema.sql 手写，后续 seed.sql 必须与其一致。
- 设计草案到冻结的变更：`user.password` → `user.password_hash`（明确编码与不返回）；`cat.relationship_note` 改为 `VARCHAR(500)`；`cat.name` 数据库可存 30 字，前端输入上限 30 保持一致；以上已同步计划、文档、ER 与 schema。

### 3.3 演示数据（D3 实现，不在当前阶段伪称已写）

- 原创至少 6 只猫（不同状态、性别、亲人程度、健康状态；包含非在校/不公开示例）、3–4 个公开观猫点、1 个演示账号；图片用原创/授权的占位素材，不搬用任何他人猫片。
- 演示账号的明文仅作为演示凭据写入根 README；`seed.sql` 只含 PBKDF2 编码串，不写数据库 root 密码/真实环境密码/高德 Key。
- 坐标用高德 GCJ-02；种子点位必须真实可用且为经许可的公开、粗略点位，不得公开私人猫窝。

---

## 4. 技术架构与工程口径

**不可协商的课程口径**：JDK 17；Maven 3.9.x（阿里云镜像 id `nxu-course-mirror`，mirrorOf 保持 `central`）；Spring Boot 以用户 2026-12-23 提供参考 pom 的 **4.1.1** 为准，Boot 4 Web artifact 是 `spring-boot-starter-webmvc`；直接依赖固定为参考的 `spring-boot-starter-webmvc`、`spring-boot-starter-thymeleaf`、`spring-boot-starter-data-jpa`、`mysql-connector-j`、测试作用域 `spring-boot-starter-test`，非必要不新增。MySQL 8.4.11、3306、utf8mb4，库 `train_<学号>`，沿用课程最小权限账号（不能用 root），连接串带 `characterEncoding=utf8`；但**当前由项目负责人自己建库、配置与连接，不由开发方操作**。后端 8080；`ddl-auto=validate`；时间统一 `yyyy-MM-dd HH:mm:ss`。

```
Android App（经典 uni-app / Vue 3 Options API / JavaScript）
  pages + components ──> api/*.js ──> utils/request.js ── HTTP/JSON，Authorization: Bearer <token>
       │                                    │
       └─ <map> / uni.getLocation           └─ 登录接口免 token；其余 /api/** 受 AuthInterceptor 保护
          （高德 Android SDK）                                 │
                                                               ▼
Spring Boot 4.1.1（参考本机 pom） :8080
  Controller → Service → Repository → MySQL 8.4.11
  Service ── HTTPS ──> 高德 Web 服务 API（仅后端环境变量 AMAP_WEB_KEY）
  Controller ──> Thymeleaf 只读看板 /dashboard/cats
```

### 4.1 后端四层包结构（约定）

```
backend/src/main/java/edu/nxu/miaoji/
├── controller/   AuthController, CatController, FileController, SpotController,
│                 MapController, FeedingLogController, DashboardController
├── service/      AuthService, CatService, FileStorageService, SpotService,
│                 AmapService, FeedingLogService
├── repository/   UserRepository, CatRepository, CatPhotoRepository, SpotRepository, FeedingLogRepository
├── entity/       User, Cat, CatPhoto, Spot, FeedingLog
├── dto/          LoginRequest, CatSaveRequest, FeedingLogRequest, ...（请求与响应 DTO，不返回实体图）
├── common/       Result<T>, PageResult<T>, ErrorCode, BusinessException
├── config/       WebConfig, AuthInterceptor, StaticResourceConfig, JacksonTimeConfig
└── MiaojiApplication.java
backend/src/main/resources/
├── application-example.properties   # 只含占位/环境变量引用，无真实密码或 Key
├── schema.sql / seed.sql
└── templates/dashboard/cats.html
```

- Controller 只负责参数绑定/调用 Service/包装响应，不直接调 Repository；Service 内 @Transactional 处理写操作和归属/业务规则；Repository 继承 JpaRepository。
- 至少 3 个派生查询 + 至少 1 个 Pageable 或 @Query：如 `CatRepository.findByCreatedBy_Id(Long,Pageable)`、`findBySpot_Id(Long,Pageable)`、`findTop5BySpot_IdOrderByUpdatedAtDesc(Long)`、`long countByLifeStatus(String)`；动态组合条件用 @Query 或 Specification；`FeedingLogRepository.findByCat_IdOrderByFedAtDesc(...,Pageable)`、`findByUser_IdOrderByCreatedAtDesc(...)`、`countByCat_Id`；`CatPhotoRepository.findByCat_IdOrderBySortOrderAscIdAsc(Long)`；`SpotRepository.findByPublicVisibleTrueOrderByIdAsc()`。最终方法名以实体字段为准，并在代码评审时核对。
- JPA 必须真实落地 `@ManyToOne`（CatPhoto→Cat、FeedingLog→Cat/User、Cat→Spot/User）与 `@OneToMany(mappedBy="cat")`（Cat 的 photos/logs）；接口只用 DTO 防懒加载/循环序列化。
- `Result<T>`：`code/message/data`；业务/鉴权错误也返回统一 JSON。为便于 App 统一处理，约定 `/api/**` 所有已处理响应使用 HTTP 200（含 code 非 0），鉴权失败必须 HTTP 200 + code 401。未知路径/解析错误也由全局处理或控制器兜底成统一结构（无法进入 MVC 的容器级错误除外）。
- AuthInterceptor：白名单仅登录、静态资源/看板；解析 `Authorization: Bearer <token>`；缺失/无效/失效 → 写入 HTTP 200 JSON code 401；成功后请求属性带 userId。不生成 Session、不引 Spring Security。
- `@RestControllerAdvice` 统一捕获参数校验（MethodArgumentNotValidException、ConstraintViolationException、BindingException）、JSON 解析、类型转换、404、405、BusinessException、MaxUploadSizeExceededException、DataIntegrityViolationException、其余 Exception；记录脱敏日志，响应不暴露堆栈/SQL/密码/Key。

### 4.2 App 四类目录（任务书 04 的关键）

```
miaoji/  # 现有 uni-app 工程（项目根同名子目录，保留以便 HBuilderX 打开）
├── pages/index/index.vue、map/map.vue、mine/mine.vue、login/login.vue、cat/detail.vue、cat/edit.vue
├── components/cat-card/cat-card.vue、state-view/state-view.vue、feeding-sheet/feeding-sheet.vue
├── api/auth.js、cats.js、spots.js、map.js、feeding.js
├── utils/config.js（唯一 baseURL 配置）、request.js（uni.request 封装/Token/401/错误归一）、format.js
├── static/（图标、默认占位图、marker 图标；原创/授权素材）
├── App.vue、main.js、uni.scss、pages.json、manifest.json
└── package.json（如课程工程需要；不引入第三方 UI 库）
```

- baseURL 只在 `utils/config.js`：后续调试**优先真机**，用电脑局域网 IP 的 8080，确保同一网络/防火墙放行；**当前不启动 MuMu 模拟器**，历史 10.0.2.2 记录不再作为当前操作步骤。占位文件暂不填 baseURL 或账号。文档与错误提示不散落 URL；演示账号只写 README。
- `utils/request.js`：统一拼 `BASE_URL + path`、自动带 `Authorization: Bearer ${token}`、对 code 401/403 等统一处理（401 清 token 并跳登录），loading/错误由页面三态承接；`uni.uploadFile` 单独封装也要带 token 并解析统一响应。token 的本地 key 必须为 `token`（`uni.setStorageSync('token', ...)` / `getStorageSync`）。
- 仅 Vue 3 Options API：`data()`、`methods`、`computed`、`onLoad/onShow`；不写 `setup()`、`ref`、`.value`、TS、UTS。所有页面使用内置组件 + 手写 CSS。
- `pages.json`：3 个 TabBar（图鉴/地图/我的）；非 Tab 页不能出现在 TabBar。`manifest.json` 配 Android 包名 `com.qiqiqi.miaoji`、高德 Android 地图/定位 SDK Key/模块，发布证书本地保管，真实配置不提交。
- 列表 onShow 重新请求；`state-view` 在有旧数据时刷新不强制清空（避免闪烁），首次加载/失败/空数组三态明确；Error 有重试；断网验收在真机/模拟器用关闭服务或禁网验证。
- 图片：`uni.chooseImage({count:...})` → `uni.uploadFile` → 返回相对 path → 入库；显示 `BASE_URL + path`（本地设置 BASE_URL 的图片域名同源；不把磁盘绝对路径写库）。跨域不处理，因为 App/模拟器不是浏览器 H5。
- 地图 manifest：高德 Android Key `appkey_android` 使用已建的 `miaoji-android`，包名 `com.qiqiqi.miaoji` 与发布证书 SHA1、调试版 SHA1 均已绑定；debug 调试包使用调试证书与对应指纹，发布包使用专用发布证书，不冒用发布证书。任何真实 Key 不写进源码提交；由 HBuilderX 本地/忽略的配置注入。地图组件渲染失败时按 §6.5 降级声明处理。

### 4.3 安全与隐私设计

- 口令：PBKDF2-HMAC-SHA256，每用户随机 16 字节盐、迭代 120,000、输出 256 bit；存 `pbkdf2_sha256$120000$Base64(salt)$Base64(hash)` 于 `password_hash`；校验用常量时间比较；不存明文、不日志、不在任何响应/文档示例放真实口令。演示账号口令只作为 README 的公开演示凭据。
- Token：登录成功 `SecureRandom` 32 字节 → Base64 URL 无填充（43 字符），服务器内存 `ConcurrentHashMap<String,Long>`；重启全部失效为设计行为；退出 remove；客户端存 storage `token`。不支持多端踢出/刷新 Token（范围外）。不把 token 写日志。
- 越权：所有修改/删除的 owner 校验在 Service；查询 mine 按当前 userId，不信任请求里的 userId；详情不返回隐藏点坐标。
- 上传：`file` 字段；仅接收 jpg/jpeg/png/webp；校验扩展名白名单、Content-Type 与实际可解码图像（ImageIO/文件魔数按实现统一），限制单文件 5MB，请求总大小 ≤20MB；文件名 UUID 重写；保存在配置的本地目录的 `cats/` 下；静态映射只读 `/uploads/**`，禁用目录浏览；不接受用户传路径进行写操作；错误统一 code 400，不泄露服务器物理路径。
- 密钥：数据库口令/高德 Android Key/Web Key 只放环境变量/本地忽略配置；`application-example.properties` 仅占位。仓库扫描必须零命中。
- CORS：本项目不发 H5 请求，不额外写宽松 `*`；若仅本机浏览器看板静态资源同源即可。

---

## 5. 冻结的 REST 契约（14 条 + 1 看板）

详细入参、示例与错误码见 [docs/接口清单.md](./docs/接口清单.md) 及主设计文档第四章。这是 D2 契约；D3 的 Controller 必须逐一对应，接口清单与实际代码不符是一票否决。

### 5.1 通用约定

- 响应 `{"code":0,"message":"ok","data":...}`；成功 message `ok`，失败中文简短原因；错误码 0/400/401/403/404/405/409/500/502（502 仅高德上游，当前附近接口采用“降级成功返回”时不会把整个请求判 502；保留码用于真正不可恢复的上游场景）。
- 分页 data：`{list,total,page,size,pages}`；`page` 从 1 起，`size` 默认 10、最大 50；越界 page 返回空 list 不报错；size/page 非整数或越界 code 400。
- 时间：请求/响应 `yyyy-MM-dd HH:mm:ss`；Longitude/Latitude 用十进制数（最多 6 位小数），radius 等整数。
- 字段名 camelCase 输出；请求 DTO 校验失败 code 400，message 指出第一处可读错误。
- 除登录外全部 `/api/**` 需 Bearer token。登出后旧 token 立即 401。

### 5.2 接口表

| 编号 | 方法 | 路径 | 用途 / 关键参数 |
|---|---|---|---|
| API-01 | POST | `/api/auth/login` | 登录，body `{username,password}`；免 token |
| API-02 | POST | `/api/auth/logout` | 移除当前 token；需 token |
| API-03 | GET | `/api/cats` | 图鉴条件+分页：`page,size,keyword,spotId,lifeStatus,healthStatus,gender,sterilized,friendliness` |
| API-04 | GET | `/api/cats/{id}` | 详情：档案 + 相册 + 公开 spot + 最近3条投喂 + 归属信息 |
| API-05 | POST | `/api/cats` | 新建；body 含完整档案字段、`coverPath`、`photoPaths[]`、`spotId` |
| API-06 | PUT | `/api/cats/{id}` | 全量更新自己的档案（字段及图片归属规则同 §3） |
| API-07 | DELETE | `/api/cats/{id}` | 删除自己的档案；DB 级联；data=null |
| API-08 | GET | `/api/cats/mine` | 当前登录用户创建的档案分页 `page,size` |
| API-09 | POST | `/api/files/images` | multipart `file`；返回 `{path}`；白名单/5MB；图片上传 |
| API-10 | GET | `/api/spots` | 公开观猫点列表，含在校猫数量 `catCount`；地图/表单选择 |
| API-11 | GET | `/api/map/nearby` | 必填 `longitude,latitude`，`limit` 默认 5、1–10；逆地理+公开点 Haversine 距离排序 |
| API-12 | POST | `/api/feeding-logs` | 新增投喂 `{catId,foodType,note?,photoPath?,fedAt}`；仅在校猫 |
| API-13 | GET | `/api/feeding-logs` | 必填 `catId`，`page,size`；某猫投喂分页（按 fedAt DESC,id DESC） |
| API-14 | GET | `/api/feeding-logs/mine` | 我的投喂分页 `page,size`（按 createdAt DESC,id DESC） |

**Thymeleaf（不是 REST）**：`GET /dashboard/cats?keyword=&lifeStatus=&spotId=&page=&size=` → `templates/dashboard/cats.html`；只读列表、条件筛选、分页、简单汇总；不提供任何写按钮/写接口。访问无需 token（只读且不暴露账号敏感信息），若后续需保护需在设计变更记录中声明。

### 5.3 关键查询/算法约定

- API-03 各条件 AND 组合；`keyword` trim 后按 `name LIKE %keyword% OR coat_color LIKE %keyword%`（可选故事不参与避免慢）；`spotId` 等值；`sterilized` 0/1；空字符串视为未传；排序 `updatedAt DESC,id DESC`；列表摘要只返回 id/name/gender/coatColor/friendliness/healthStatus/sterilized/lifeStatus/coverPath/spotId/spotName/createdBy/updatedAt。非在校仍列出，由前端标签区分。
- API-04：存在但 `public_visible=0` 的 spot 对普通接口视为 `null`；相册按 sort_order,id 升序；recentFeedings 最多 3 条（fedAt DESC,id DESC）；creator 只有 id,nickname；不返回隐藏/敏感字段。
- API-08：`createdBy.id = currentUserId`，同列表摘要 DTO + 分页；排序 createdAt DESC,id DESC。
- API-10：只返回 `public_visible=1`；`catCount` 统计该点 `life_status='在校'` 的猫（用于地图可发现性，不代表实时出现）。地图页 markers 由这些点生成；点某点后用 API-03 `spotId=该点` + `lifeStatus=在校` 取猫卡片，避免把非在校放进地图。
- API-11：Haversine 地球半径取 6371000m；`distanceMeters` 四舍五入到整数；只对 public_visible=1 点位计算并从小到大取 limit；仍返回全部公开点中前 limit 个（若没有则为 []），不因定位离得远返回 400。`currentAddress` 可为 null；`addressResolved=false` 但仍带 `spots`。高德 regeo：`GET https://restapi.amap.com/v3/geocode/regeo?key=<AMAP_WEB_KEY>&location={lon},{lat}&extensions=base&output=JSON`；连接+读取总超时约 3s；status=1 且 infocode=10000 才取 `regeocode.formatted_address`（空→null）；任何超时/网络/配额错误不导致整个 API 失败，记录脱敏日志。Key 只从后端环境变量读，绝不进响应/日志；可用按经纬度四舍五入到4位的内存缓存作为可选优化。
- API-02 幂等：重复调用但 token 已移除则请求先被拦截返回401（可文档写清：仅成功登出后第一次调用返回0）。前端清本地 token 不依赖登出成功。

---

## 6. 高德地图方案、降级与真实验证状态

### 6.1 已配置事实（2026-12-23）

- Android 工程包名（PacketName）确定为 **`com.qiqiqi.miaoji`**，写入 `miaoji/manifest.json` 目标配置；本地发布签名使用专用自签证书（keystore 与随机口令保存在 `.local-secrets/signing/`，不进仓库）。发布证书 SHA1 为 `8E:93:CB:DA:8C:01:32:76:2C:D7:3B:61:10:B4:C3:82:7B:50:BD:31`（仅用于高德绑定/校验，非私钥秘密）；SHA256 记录在本地签名记录中。
- 高德控制台应用 `miaoji` 下已创建 Android 平台 Key `miaoji-android`，绑定该发布 SHA1、调试版 SHA1 `F3:E2:2B:46:C9:F7:58:B8:3B:90:D2:AB:97:75:03:E0:BA:3A:8E:C6` 与包名；可用服务包含 Android 地图 SDK 等。两项指纹均为可公开证书指纹，私钥/Keystore 口令与 Key 本身仍仅存本地忽略目录。
- 已创建 Web 服务 Key `miaoji-web`（仅后端逆地理使用）；与 Android Key **不可混用**。两把 Key 只写 `.local-secrets`，文档仅出现环境变量名 `AMAP_ANDROID_KEY`、`AMAP_WEB_KEY`；根 `.gitignore` 排除 `.local-secrets/` 及 keystore/真实配置文件。
- 尚未验证：打包后的地图/定位行为、debug 包签名差异、高德额度和商业授权条款以实际控制台为准。

### 6.2 三链路

| 链路 | 能力 | 关键点 |
|---|---|---|
| 地图页看公开点 | uni-app 内置 `<map>`（App 端高德 Android SDK，manifest Maps） | markers 来自 API-10；粗略公开点；不往 app 塞 Web Key |
| 我的位置/附近 | `uni.getLocation({type:'gcj02'})`（Geolocation/高德定位配置） | 位置成功且合理→API-11；失败/超范围→默认校园中心，不清 markers |
| 地址/附近距离 | 后端 AMap Web 服务 regeo + Haversine | Key 只在后端 `AMAP_WEB_KEY`；超时/失败降级 `addressResolved=false`，不阻塞排序 |

### 6.3 地图页状态与隐私

- onShow 取 API-10；初始中心取 `utils/config.js` 的 `CAMPUS_CENTER`（实现时填真实 GCJ-02 坐标）。点 marker → 底部点位卡片（名称、粗略地址、猫数量、在校猫卡片列表→详情）；再点“我的位置”：定位→边界合理性校验→API-11→显示“当前约在 xx 附近”和距离排序点位；点附近卡移动到 marker。加载/空/错误重试；定位失败 toast + 回默认中心。
- **最低可用路径不依赖定位**：即使定位全失败，仍能显示 seed 公开点并 marker→看猫→详情。
- 隐私：不存“猫实时坐标”、不附 GPS 到投喂；隐藏点/空 spot/非在校不进地图；文案“观猫不打扰、不追逐、不公开窝点”“公开点位为粗略位置，半径约 80m，不代表猫此刻在这里”。

### 6.4 观猫点选择（F07）

`pages/cat/edit` 只允许从 API-10 的公开点选 `spotId` 或“不在地图展示”=null；选中后只读小地图预览与粗略半径说明。观猫点由种子 SQL 维护，本轮不开放新增/管理 API（P1）。

### 6.5 降级备案（必须在需求文档声明实际采用项，禁止静默降级）

- D1/D2 尽早做带地图模块的基线/测试包验证，不拖到 D6；若标准基座显示异常，优先查包名/SHA1/Key 类型、Maps/定位模块是否勾选、debug 证书是否需登记。
- 若定位返回异地/时灵时不灵：保留地图 markers 与手动选点，“我的位置/附近”作为可选增强，实际降级必须写入需求文档并保留主硬指标。
- 若高德地图 SDK 在最终目标包整体不可用：备用方案为公开观猫点地址列表/静态示意图（若静态图需额外 Key 则只由后端代理/本地图片，不硬编码 Key），并在 PRD/README 变更记录中声明；主硬指标（页面、表单、上传、登录、三态等）仍须独立完成。**当前设计文档已声明“定位增强可降级；地图 SDK 不静默降级”，实际采用待 D1 实测更新，不在本轮假称已验证。**

---

## 7. 红线与质量门禁（一票否决/必扣项）

**一票否决**：App 无法运行；后端无法启动；ER 图与实际表不一致；接口清单与实际代码不符；截图与最终代码不符。  
**必扣项**：注释与代码结构不符；未在需求文档声明的降级；仓库提交真实数据库密码。

项目自检（每个里程碑及最终提交前）：
1. 技术只读清单：无 Composition API/ref/.value/TS/UTS、无 Spring Security/MyBatis-Plus、无第三方前端 UI 库、无 H5 验收、无 `ddl-auto=update`、Web 依赖 `spring-boot-starter-webmvc`。评审时以实际 pom/package.json/源码为准。
2. 一致性：schema.sql ⇄ ER ⇄ 实体 @Column/表名 ⇄ 接口请求响应字段/路径 ⇄ 文档。用 DDL 元数据与实体 validate 核对；ER 由同一字段字典生成。
3. 秘密扫描：提交前扫描 `application*.properties`、`manifest.json`、文档、历史；仅占位/环境变量。若误提交需在评估同时考虑 Git 历史；本计划零容忍。
4. 运行证据：后端 Run 输出启动成功/端口、接口工具截图、App 模拟器/真机带状态栏截图、APK 可安装、录屏 ≤2 分钟；每个证据对应最终代码版本/提交；不制造、不重用他人截图。
5. 注释只写真实行为；不写与代码不符的课程模板注释。异常统一 JSON；Auth 401 必须 HTTP 200 + code 401。D1 的连通/地图风险优先解决。

---

## 8. 评分口径映射（任务书 §7，总分 100）

| 维度 | 权重 | 计划中如何产出观察证据 |
|---|---:|---|
| App 可运行与功能完整性 | 25 | 6 页、3 Tab、图鉴→详情→新增→编辑/删除闭环、投喂附属；模拟器/真机运行录屏、按 F 编号截图、APK |
| App 交互质量 | 12 | state-view 三态/断网重试、token 存储/401、本地收藏/搜索历史、cat-card/feeding-sheet 组件、chooseImage/拍照上传、校验 |
| 后端 API 正确性与分层规范 | 20 | 四层职责、14 接口、统一响应/全局异常、JPA 关联分页、派生查询、校验、Bearer 拦截、Apifox/Postman 逐接口截图 |
| 数据库设计与 ER 一致性 | 8 | 5 表 DDL/ER 字段逐项一致；外键/CHECK/索引/级联；实际建表 SHOW CREATE TABLE 对照；validate 启动 |
| 数据看板页 | 5 | `/dashboard/cats` Thymeleaf 列表+条件查询+分页/计数，只读，截图 |
| 需求、原型、架构图、接口清单 | 12 | D2 包完整性/字数/图示/原型全部页面/接口≥8 且含路径方法参数响应样例错误码；内部一致、可阅读 |
| 交付证据 | 8 | 01–09 归档、Apifox/Postman 与截图、录屏 APK、README 含启动/baseURL/演示账号/Git、`git ls-remote` 与远端浏览验证 |
| 答辩与机制解释 | 10 | 两个必演动作；完整请求生命周期口述；高德两 Key 两链路解释；限时演练 |

---

## 9. D1–D8 实施里程碑与验收（对齐任务书 §5）

> 日期以实际开始日顺延；D2 文档包为本轮产物，待教师确认接口后才能关闭 D2。以下为滚动执行基线，不表示 D3 以后已完成。

| 里程碑 | 主题 | 本项目必须产出 | 退出条件/证据 |
|---|---|---|---|
| D1 | 环境回归；App→自己 Spring Boot 连通 | 核验 JDK17/Maven3.9/MySQL8.4/HBuilderX/模拟器；Boot 空项目：`spring-boot-starter-webmvc`、统一 `Result`、`/api/health` 或最小接口；App 用 `utils/request` 请求 8080（10.0.2.2 或局域网 IP）；打开高德控制台确认两个 Key；尽早带地图模块测试一次 | Boot 启动截图；App 成功请求自己电脑 Boot 的带状态栏截图（D1 硬门槛，未过当天解决）；DEVLOG 记录 HBuilderX 版本、baseURL 可用值、地图/HTTP 明文实测、debug 证书需求 |
| D2 | 设计文档与接口契约 | 本 PLAN v1.1；需求分析与系统设计 DOCX（需求叙述>2000字、角色/功能 F 编号/流程/降级声明/非功能）；ER图+schema.sql（5表关联）；7 页原型 HTML/PNG；功能架构图（App pages/components/utils/api + 后端 Controller/Service/Repository/Entity）；系统总体/业务流程/时序图；接口清单 14 条含路径方法参数响应样例错误码 | ER≥3 表含关联；接口≥8 且约教师确认；文档字段/路径与 schema 逐项一致；所有文件在 docs 可打开，敏感值零泄露；填变更记录若有 |
| D3 | 后端骨架与微课① | resources/schema.sql 与 seed.sql；实体/Repository/Service/Controller；主实体 Cat CRUD；Spot 初始化查询；JPA 关联+Pageable/派生查询；接口工具导入集合 | MySQL 实际建表；用接口工具 ≥8 个接口全部调通各留截图（按 API 编号）；字段 validate 成功；差异写入 DEVLOG 并同步文档 |
| D4 | 后端进阶与微课②③ | @Valid 全局异常；登录 token+拦截器；图片上传/静态映射；AMapService regeo+附近排序降级；投喂 API 完成 | 异常返回统一 JSON；App 能登录；上传一张图并可显示；API-01~14 Apifox/Postman 全测截图；Nearby 地址成功与失败降级均记录 |
| D5 | App 页面骨架与网络联调 | 上午：6 页结构/导航/3 TabBar/cat-card/state-view/feeding-sheet/表单校验/本地收藏搜索历史，先固定 JSON 跑通。下午：request token 注入、401 处理、列表分页筛选、详情、三态、图片回显 | 断网列表 Error 态且重试可恢复（截图/录屏）；先固定数据后真实接口；地图页可显示公开 marker；未把网络问题与页面问题混在一起 |
| D6 | 收尾、联调与打包 | 上午：编辑表单提交、chooseImage 权限/拍照上传、本地存储。下午前 2 学时：Thymeleaf 看板+全链路；后 2 学时：云打包 APK（提交排队早安排）；onShow 刷新；≤2 分钟录屏 | APK 能装能跑（真机/模拟器实际）；App 提交→接口能查；接口写→App 看到；看板列表条件查询截图；保留 D7 上午缓冲 |
| D7 | 自测、补救归档 | 上午：按第39课质量检查及第7节红线逐项自测、缺陷修复、01–09 材料归档/命名；下午：答辩演练与随机功能抽测 | 无一票否决；两个必演动作顺畅；所有交付证据与最终代码一致；随机抽功能演示成功 |
| D8 | 答辩 | 最终展示/问答；按要求最终提交 | 完整请求生命周期解释清楚；最终 Git 提交/交付包可复核 |

**关键路径**：D1 连通性是唯一全新台阶，最高风险；打包 D6 提前且早试；设备能力与上传不要拖到 D7；每天最后 30 分钟验收。地图特色从 D1 开始冒烟，但绝不挤占登录、上传、三态、分页、跨端联调。

### 9.1 两个必演动作与请求生命周期标准答案（实现后演练）

1. 用 Apifox/Postman 写入一条投喂小记（或猫档案）→ App 返回列表/详情，在 `onShow` 重新请求后看到新记录；选投喂小记好处是不用 Mock 上传封面，使用已有猫 id 即可。
2. App 表单提交一条新投喂/新档案 → Apifox/Postman 用对应 GET（按 `id` 查详情或列表 `keyword`）查到同一数据并展示响应 JSON。
- 口述应覆盖：`uni.request`/`utils/request.js` 组装 baseURL+path+Bearer → HTTP 到 Spring Boot 8080 → Tomcat/DispatcherServlet 按 HandlerMapping 找到 Controller 方法 → 拦截器检查 token → Controller 参数绑定/@Valid → 调用 Service（业务/事务）→ Repository/JPA → MySQL SQL → 返回实体/DTO → Jackson 序列化统一 `Result` JSON → Filter/拦截器返回 → App success 回调判断 code，setData 响应式渲染页面；异常由 @RestControllerAdvice 统一转 code/message/data。再补高德：`<map>`/定位 SDK（Android Key）→ 坐标 gcj02 → `/api/map/nearby` → 后端用 AMap Web 服务 Key → regeo/Haversine → JSON → App markers/地址。

---

## 10. 交付物、证据与归档

开发期按任务书编号组织，根仓库保留源代码/设计源；最终材料复制到 `学号-姓名-项目名/` 压缩包（学号姓名本人补充）：
01-需求文档、02-ER图（图片+schema.sql）、03-原型、04-功能架构图、05-接口清单、06-源代码（backend README + app）、07-截图-App、08-截图-接口验证、09-APK与录屏。另可附 10-自查表/验收记录（前版计划提过；任务书未强制，作为加分组织方式，不写成任务书要求）。

| 交付编号 | 具体要求 | D2 可交付现状（实际文件） | 后续责任/验收 |
|---|---|---|---|
| 01 产品需求设计文档 | 角色、功能编号 F01 起、业务流程；所有降级声明 | `docs/需求分析与系统设计文档.docx`：需求章节>2000字；F01–F10、规则、非功能、业务流程、降级声明 | D3–D6间如有接口/降级变更同步修订并记录；最终与源码一致 |
| 02 ER图与建表脚本 | ER含字段/类型/主外键/约束；schema.sql；实际表一致 | `docs/diagrams/ER图.png`+`.dot`；`docs/database/schema.sql`；第三章字段字典 | D3实际建表截图/SHOW CREATE对照；任何字段变更先改设计再改代码 |
| 03 App原型 | 每页至少1张、能看出跳转；F10看板 | `docs/原型/*.html` 7 页、PNG 7 张、总览；含登录→图鉴→详情→编辑和Tab跳转 | D5实现以原型为参照；不把原型当运行截图 |
| 04 功能架构图 | 后端 Entity/Repository/Service/Controller 四层 + App pages/components/utils/api 四类 | `docs/diagrams/功能架构图.png`+`.dot`；另有系统总体架构图 | 代码包结构按此落地，评审名称/目录真实 |
| 05 接口清单 | 编号/路径/方法/参数/响应样例/错误码；≥8；与实际 Controller 一一 | `docs/接口清单.md`（14 REST + dashboard + 通用错误/示例）；主文档第四章 | D3实现按 API 编号一一对应；Apifox/Postman逐接口证据 |
| 06 源代码 | backend含README启动/baseURL/演示账号/Git；app完整uni-app | `miaoji/` 六页mock原型已实现；`backend/` D3/D4/D6业务代码与20项单测已实现，真实数据端到端验收待办 | 依TODO补齐真实数据验收；README写清晰，不提交真实密码；根 `README.md` 同步 |
| 07 App界面截图 | 按 F 编号、带设备状态栏 | 暂无；原型非截图 | D4–D6真机/模拟器保存最终版截图 |
| 08 接口验证截图 | 工具全班统一；每接口一张，方法路径/HTTP状态/JSON齐全，按API编号 | 暂无 | D3–D4逐接口产出并核对最终Controller |
| 09 APK与录屏 | 可安装APK；≤2分钟演示录屏 | 暂无 | D6打包/录制，D7归档；签名证书本地保管 |

### 10.1 证据命名约定（执行时遵守）

- App 截图：`F02-图鉴列表-Loading.png`、`F02-图鉴列表-空.png`、`F02-图鉴列表-断网Error重试.png`、`F04-新增表单校验.png`、`F05-地图markers.png` 等，按功能编号；保留模拟器/真机状态栏。
- 接口截图：`API-03-猫列表条件分页.png` 等；必须同时看到方法、URL/路径、HTTP状态码、响应 JSON；身份认证/错误码另补 `API-01-登录.png`、`auth-401.png`、上传等。
- 录屏 ≤2min：登录→图鉴加载/筛选→详情→新增/编辑→上传图片→地图 marker→投喂→App提交→接口查询→另一条接口写→App onShow看到；另屏看板或剪入。录屏画面是最终构建版本的 App。

---

## 11. Git 托管、分支与提交检查

- 本地根 `D:\miaoji` 是仓库根；默认分支 `main`；远端 `origin` 为任务书指定 HTTPS（SSH 等同仓库）；提交作者沿用本机全局配置，不伪造他人身份。
- `.gitignore` 必须排除：`.local-secrets/`（全部证书、真实 Key、身份映射、调研快照、构建临时文件）、`*.jks/*.keystore/*.p12`、真实 `application-local.properties`/`.env*`、后端 `target/`、前端 `unpackage/`、`node_modules/`、IDE 本地文件、`*.apk`/录屏大文件按归档另行交付（不盲目把大二进制塞仓库；若课程最终要求可另行确认）。保留 `application-example.properties` 占位。
- 提交前：`git status --short` 人工过目；`git diff --cached --stat`/必要 diff；`git grep -nIiE` 对密钥模式（只输出文件名/行号，不回显秘密）检查；确认没有临时报告/Reference docx副本入库。若误提交：立即轮换并重写/清理历史，不能只删工作区。
- 推送流程：初始化仓库→设置 `origin`→提交设计阶段版本→`git push -u origin main`→`git ls-remote origin refs/heads/main` 得到远端 SHA→用浏览器/API核对仓库内容/README 可见。若 CLI 网络证书/凭据受环境限制，先只读验证原因，再以最小范围解决；不把凭据写入仓库/URL。最终报告如实给出推送结果和提交 SHA。
- 提交粒度：D2 设计一个清晰 commit；D3 后按后端骨架/App 页面等逻辑提交，不要求每行一提交；保留可审计历史。

---

## 12. 风险与应对（任务书已知偏差为硬提醒）

| 风险 | 应对 |
|---|---|
| D1 模拟器/真机连不上 Boot；MuMu 情况 | 先 10.0.2.2:8080，再局域网 IP；Windows 防火墙 8080；校园网 AP 隔离用手机热点；D1 即解决勿拖 D5 |
| 明文 HTTP Android9+ 可能受限，尚未实测 | D1 用目标设备验证；确需 networkSecurityConfig 只允许最小范围调试，不静默改变；记录结果；完整 APK 早测 |
| getLocation 在广州/时灵时不灵；getSetting authorize openSetting 在 App 端缺失（auth deny 死分支）；MuMu 自动授权 | 优先图片选择/拍照作设备能力；定位仅增强，不设为主流程；不写 auth deny 分支；真机验证权限拒绝/再次选择；MuMu 自动授权不作为授权证据 |
| makePhoneCall 在 MuMu 崩/假成功 | 不选拨号，设备能力用 `uni.chooseImage` |
| APK 里日志打不出来 | 验收靠模拟器/真机界面截图和接口工具响应，不靠日志当唯一证据 |
| 云打包排队37–67min、公共测试证书失效 | 已生成并保管专用签名证书；D1/D2 早尝试带地图模块测试云打包，D6 提前提交，D7上午缓冲；高德 Android Key 绑定发布证书 SHA1 与包名，debug 不同另登记 |
| 高德 Key 类型/包名/SHA1 不匹配、地图空白 | Android Key 用于 App `<map>`/定位；Web Key 仅后端；检查 manifest、模块、证书；D1 实测，失败按 §6.5 声明降级 |
| AMap Web 超时/配额/无网 | 后端 ~3s timeout、脱敏日志、可选缓存；降级 addressResolved=false，仍返回附近排序；App 显示地址暂不可用 |
| 范围膨胀/投喂喧宾夺主 | 图鉴优先，投喂只在详情 Sheet；P1不排进基线；每日退出条件验收 |
| 中文路径/构建异常 | 当前工作区 D:\miaoji 为纯英文路径；uni-app 工程 `miaoji/`/后端 `backend/` 不新建含中文/空格路径；中文文档目录只存设计/归档，不作为 Android 构建路径 |
| ER/schema/实际表/接口漂移 | 同一字段字典；先改设计→schema→实体/代码→文档；validate；D3建表对照；最终逐 API 对 Controller |
| 注释/代码不符、用禁用技术 | 编码前重读 Agent.md、PLAN；评审 pom/package/源码；只写真实注释；不得引用不存在的框架行为 |
| 撞题/雷同 | 原创命名、图片、文案；保留 spot/cat_photo/地图接口独特模型；不复制开源项目代码；保留提交历史 |
| 图片无法回显/路径错 | DB 只存 `/uploads/...` 相对；BASE_URL 集中；静态映射；Android 返回正确主机/防火墙；上传后立即真机/模拟器验收 |
| Git/网络/凭据环境问题 | 不将真实凭据写入命令报告或仓库；解决 HTTPS/凭据后推送；未成功不宣称成功；任务书要求 GitHub 托管列最终门禁 |

---

## 13. 资料来源、术语与维护

- 任务书：[全栈综合实训任务书](https://datawits.feishu.cn/docx/Kxeidx254oT0k7xYKA9cukNinrf)（本次核对日 2026-12-23）。
- 产品灵感（非官方/非合作）：公开报道中的校园猫图鉴/北大猫协小程序；只借概念，不复制数据/素材/代码。原 PLAN 所列报道链接保留为调研参考，新设计不宣称任何合作或当前功能细节。
- 高德：Android 地图 SDK/定位 Key 与 uni-app `<map>`、`getLocation({type:'gcj02'})`、Web 服务逆地理 `v3/geocode/regeo`；额度/授权条款以控制台及官方文档为准，尚未实测。
- 术语：GCJ-02 国测局坐标系；“观猫点”为人工公开的粗略地点，不是实时猫位；“在校”仅状态枚举，不表示保证遇见。
- 文档维护：PLAN 是执行基线；D2 文档/接口/ER 是冻结契约。需求/接口/字段/降级变更须在提交说明和 DEVLOG 记录，并同步所有受影响产物；实测结果以 DEVLOG 为准，不用推测填实测表。本轮完成标准：需求与设计文件、图示、数据库设计、原型、接口清单全部形成并可打开；PLAN 更新；项目推送到 GitHub 并验证。
