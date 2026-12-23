# TODO.md — 《喵籍》执行清单

- 版本：v1.4 状态说明（2026-12-23 晚）；下方 D1 以后条目沿用 v1.0 历史拆分，未重编号
- 配套：[PLAN.md](./PLAN.md) · [DEVLOG.md](./DEVLOG.md) · [Agent.md](./Agent.md)
- 状态图例：`[ ]` 未开始　`[~]` 进行中　`[x]` 已完成　`[!]` 阻塞/待决策
- **当前状态：D2 设计基线已落盘；D3 后端基础配置已实现；D5 前端原型骨架已先行实现并通过本地烟测。** 后端尚未实现业务接口；前端以默认 `USE_MOCK=true` 的本地演示数据实现六页三 Tab 交互，不代表已与真实 Boot、高德 SDK 或真机联调。
- **以此段为当前口径**：本轮设计交付物的清单、状态和证据见 `PLAN.md`、`DEVLOG.md`（E-008 起）及 `docs/`。下面旧 `[ ]` 不是对 D2 未完成的证明，也不是可直接施工的 v1.1 字段/路径说明；与 PLAN v1.1 或 `docs/` 冲突时以新基线为准。
- **已做（有产物可复核）**：需求/设计基线、五类设计图、七页原型、五表 schema 与接口契约；Android 包名/SHA1 与高德 Key 绑定；D3 已实现 Boot 入口、Jackson 时间、上传目录静态映射、SecureRandom token 存储和 `/api/**` Bearer 拦截，并新增 6 项通过的单元测试。已用用户提供的本地 `miaoji` 库实际启动 JAR，连接/validate/静态资源/401 响应均实测；临时进程已停止。见 DEVLOG E-016。
- **2026-12-23 晚最新前端进展**：用户要求先分模块实现前端原型骨架后，`miaoji/` 已实现登录、图鉴、猫详情、新建/编辑、观猫地图、我的六页和三 Tab；新增自绘 `app-tabbar`，完成 `cat-card`、`state-view`、`feeding-sheet` 的 props/事件，默认本地 mock 持久化演示数据，实现筛选分页、本地增删改、归属/在校校验、投喂、收藏、搜索历史和模拟定位排序。静态 SFC 校验通过、mock 20/20、真实 uni-app H5 构建成功、390×844 CDP 烟测 5/5。地图为 CSS 示意，登录/上传/定位均为 mock，非真机/真实高德/后端联调验收。详见 DEVLOG E-017；D5 条目保留原始拆分，真实 API/设备/SDK 部分仍未勾选。
- **仍需推进**：G-01 请教师确认接口契约并记录反馈；G-03 统一接口工具、G-05 撞题/隐私声明亦需确认。D1 的 JDK/Maven/MySQL/HBuilderX/模拟器版本核验、Boot 最小工程、App→自己 Boot 连通、地图/打包基线仍开放；D3 起才编码。旧条目提到的 `D:\期末实训`、`edu.nxu.miaoji` 后端骨架、早期枚举或交付根 `10-自查表` 均按 PLAN v1.1 更新，不应照抄。
- **2026-12-23 晚最新边界（优先于旧条目）**：用户已连接数据库并授权本轮只读启动校验，项目库名 `miaoji`；不得自行建库、建表、导种子、执行 DML/DDL 或把 `ddl-auto` 改为 update。真实凭据只存被忽略的本机配置。后续调试优先真机，禁止擅自启动 MuMu。Boot 4.1.1、沿用参考五项直接依赖；`AuthController/AuthService`、实体、Repository、统一异常、上传/高德/看板等仍未实现。前端已不再是纯注释占位，但仍为本地 mock 原型；本轮 H5 编译/烟测仅作离线验证，不作为 App 运行或验收交付。
- 每条记录证据时保留实际命令/结果与时间；没有证据的“应该可以”不算完成。新阶段待办可在下一轮按任务书与 PLAN D1–D8 细化，不抹掉本说明。

---

## 0. 第一天的三个决策门（先确认，再开工）

- [ ] **G-01 任务书版本**：D2 前与教师确认需求/ER/接口清单；把确认日期、教师反馈、任何口径变更写进 DEVLOG。接口确认后再改要重新确认。
- [ ] **G-02 工程路径**：源码在**纯英文、无空格路径**新建（如 `C:\course\miaoji`），`D:\期末实训` 只放规划与归档文档。检查 HBuilderX 项目、backend 都不在中文路径。
- [ ] **G-03 统一工具**：问清班级统一的接口测试工具到底是 Apifox 还是 Postman，只用那一个；接口验证截图必须同时含请求方法+路径、HTTP 状态码、响应 JSON。
- [ ] **G-04 范围冻结**：本轮基线只有 PLAN §3.2 的 P0；P1 一律进 backlog，不在 D5 前实现。投喂日志永远不当 Tab/首页；地图是特色但 `getLocation` 是可选增强，不得阻塞主流程。
- [ ] **G-05 撞题/隐私声明**：在需求文档写明“参考北大猫协公开报道的档案化思路，不复制素材/代码/文案；不公开精确猫窝、不存实时猫位置”；组会/教师抽查时能说明 `spot/cat_photo/map` 的自有设计。

---

## D1 — 环境回归、自建后端连通、地图预研（最高风险日）

### 环境与骨架

- [ ] **D1-01** 在纯英文路径建 backend/app，按交付结构建 `01-需求文档` ~ `10-自查表与排查记录` 骨架；`git init`，`.gitignore` 忽略真实配置、密钥、构建缓存和本机工具目录。
- [ ] **D1-02** 记录工具版本：`java -version`（JDK 17）、`mvn -v`（3.9.x）、`mysql --version`（8.4.11）、HBuilderX 实际版本、MuMu/真机型号与系统；截图或命令输出存入 `10-自查表与排查记录/D1-环境.md`。
- [ ] **D1-03** 按课程材料建 Spring Boot 4.0.8 工程；确认 Web 依赖 artifact 是 `spring-boot-starter-webmvc`（不是 `spring-boot-starter-web`）；Maven 设置阿里云镜像 `id=nxu-course-mirror`、`mirrorOf=central`；加 JPA、Validation、Thymeleaf、MySQL 驱动依赖（artifact 以课程第 16 课 pom 为准）。
- [ ] **D1-04** 创建 `application-example.properties` 模板；真配置放本地未跟踪文件/环境变量。填写 `server.port=8080`、`spring.datasource.url=...train_<学号>...characterEncoding=utf8`、非 root 的课程账号、`spring.jpa.hibernate.ddl-auto=validate`（或在 D2/D3 先 none，定稿 validate）。**不把真实密码提交到 Git。**
- [ ] **D1-05** 用课程账号建数据库 `train_<学号>`（utf8mb4）；验证最小权限账号能连接但不能使用 root 代替。保存验证命令/截图（不保存密码明文）。
- [ ] **D1-06** 写统一响应类 `Result<T>`（`code/message/data`，`code=0` 成功）及 `ErrorCode` 枚举/常量、`BusinessException`、`GlobalExceptionHandler` 空壳；定义 Jackson 的 `LocalDateTime` 格式 `yyyy-MM-dd HH:mm:ss`。
- [ ] **D1-07** 写一个仅用于连通的 `GET /api/ping`（或无鉴权 `/api/health`），返回统一 `Result`；用浏览器/curl 看 JSON。若最终保留，计入接口清单且和 Controller 一致；若移除，同步删除文档和 App 调用。
- [ ] **D1-08** 启动 Boot，记录启动日志关键行（端口 8080、无 datasource 错误）；若 Hibernate validate 暂时因无表失败，先按课程方法设 `none` 并记 TODO，不要用 `ddl-auto=update` 绕过。

### App → 自己的 Boot（D1 硬门槛）

- [ ] **D1-09** HBuilderX 新建经典 uni-app（Vue 3、JavaScript、Options API，非 uni-app x）项目 `app`；不放第三方 UI 库；确认不是 Composition API/TS/UTS。
- [ ] **D1-10** 建唯一 `utils/config.js`，定义 `BASE_URL`；MuMu 先填 `http://10.0.2.2:8080`；写最小 `utils/request.js` 封装 `uni.request`；页面不出现硬编码地址。
- [ ] **D1-11** 在 App 用 `uni.request` 请求 `GET /api/ping`，页面显示返回的 `code/message`；运行在 MuMu 或真机。
- [ ] **D1-12** **证据**：提交“App 界面显示自建 Boot 返回”的整窗截图，标 `D1-App连通.png`；记录成功 URL、日期、设备；D1 硬门槛未达成不得进入 D2 别的开发任务。
- [ ] **D1-13** 连通排障：先确认 Boot 监听 0.0.0.0/本机防火墙、路径是 `/api/...`、App 是 App 运行不是 H5 预览。MuMu 的 10.0.2.2 不通时改电脑局域网 IP；真机不通查 Windows 防火墙/校园网隔离，必要时手机热点。记录实际有效方案。

### 高德地图/定位预研（不迟于 D1）

- [ ] **D1-14** 注册高德开放平台开发者并完成所需认证；建两个独立应用/Key：**Web 服务 Key**（只给后端）和 **Android 平台 Key**（给 App）。记录 Key 名称/类型/绑定信息（**不记录完整 Key，不提交到 Git**）。
- [ ] **D1-15** 记录 HBuilderX `manifest.json` 的 App 应用标识（包名如 `uni.xxx`），用真实包名+签名证书 SHA1 去高德绑定 Android Key；确认 manifest 的 App 模块勾选 Maps(地图) 高德 SDK 与 Geolocation 高德定位。核对 appkey_android 填入位置。
- [ ] **D1-16** 建临时 `pages/map-test/map-test`（或地图页雏形）：`<map>` 设置一个固定校园 GCJ-02 测试点 marker；用 MuMu 或真机看底图与 marker 是否显示。**记录：底图是否出、marker 是否出、报错原文。** 若不出，先检查 Key/包名/SHA1/manifest，不先判高德不行。
- [ ] **D1-17** 在模拟器调用 `uni.getLocation({type:'gcj02'})` 至少 2 次；把成功/失败、经纬度、是否在广州/校园、是否卡顿记录进 DEVLOG。**任何一次结果都不能作为“已定位到校园”的证据。**
- [ ] **D1-18** 为 `utils/config.js` 定义校园默认中心 `CAMPUS_CENTER`、合法范围阈值（都使用 GCJ-02）；先在测试页验证：定位越界/失败时地图仍显示 seed 点，不用 error 占满屏。
- [ ] **D1-19** 做一次**最早期的云打包冒烟**（使用可用证书；任务书提示公共测试证书已失效、排队 37–67 分钟）。首要验证安装后地图 Key/明文 HTTP 是否正常，不等 D6 才第一次打包。若证书/打包排不上，记录并当天报告教师；排程尽早，别静默拖延。
- [ ] **D1-20** 用 Boot 写 `AmapService` 最小真调用（可以先用独立测试/临时端点）：从环境变量读 `AMAP_WEB_KEY`，调用 `https://restapi.amap.com/v3/geocode/regeo?key=...&location=...&extensions=base&output=JSON`。检查 `status=1`/`infocode=10000`，解析 `regeocode.formatted_address`。记录请求日期、输入坐标、返回地址、地址是否合理；错误处理保留原文 `info/infocode` 但日志脱敏 Key。
- [ ] **D1-21** 验证 AMap 失败不影响 App：故意用无效 Key 或断网做一次，确认抛成可捕获异常并返回可说明的 `addressResolved=false`（D4 完整实现，D1 记录已验证到哪一步）。
- [ ] **D1-22** **D1 末日验收会议（给自己 30 分钟）**：对照任务书 D1——Boot 能启动、统一响应已定义、App 能请求到自己的 Boot 并有截图；地图 Key/定位风险有实测结论。未达到的当日解决/向教师报告，不把唯一全新台阶拖到 D5。

---

## D2 — 设计文档与接口契约（全部交付物稿样一次成型）

### 需求文档 `01-需求文档/`

- [ ] **D2-01** 写项目名/一句话定位：图鉴为主体、地图为特色、投喂是附属；角色（登录同学）与范围内外；明确不做列表照搬 PLAN §1.3。
- [ ] **D2-02** 写全功能清单编号 **F01–F10**（沿用 PLAN §3.2 的 F 编号），每个说明操作者、前置条件、主流程、成功/失败；标注 P0/P1。
- [ ] **D2-03** 画/写核心业务流程：登录→图鉴→详情→新建/编辑→地图观猫→附属投喂；至少包含图鉴筛选→详情→维护的闭环。
- [ ] **D2-04** 专门写“观猫地图与隐私”：只展示公开点、粗略半径、在校猫；猫实时位置不存；`getLocation` 是可选增强；如何回退校园中心；AMap regeo 失败时怎么显示。
- [ ] **D2-05** **声明降级区**：把实际决定采用的所有降级写进 PRD（如 getLocation 仅增强、P1 功能不实现、某个 Key 或定位异常）；未采用的写“不降级”。统一响应/全局异常不设降级。
- [ ] **D2-06** 写设备能力策略：图片选择/拍照为主、需真机验证；MuMu 自动赋权不能算权限验证；不使用 getSetting/authorize/openSetting 死分支；不把 makePhoneCall 当硬指标。

### ER 图与 schema

- [ ] **D2-07** 用绘图工具输出 ER 图图片到 `02-ER图/`：5 表 `user/spot/cat/cat_photo/feeding_log`，画全字段名、类型、PK/FK、NOT NULL/UNIQUE/默认值/约束，标 1:N 关系与连线。
- [ ] **D2-08** 写 `schema.sql` 草案：5 张表可执行 DDL、utf8mb4、InnoDB、外键约束、索引（unique username、cat.spot_id、cat.created_by、cat_photo.cat_id、feeding_log.cat_id/user_id），字段与 ER 图逐项核对。检查 MySQL 8.4 兼容。
- [ ] **D2-09** 写字段字典/枚举表：gender/friendliness/health_status/life_status 的取值和含义（PLAN §4.2）；写清 `cover_path/photo.path/spot` 坐标都是 GCJ-02。画 ER 时不要漏 `relationship_note TEXT` 等长文本类型。
- [ ] **D2-10** 定 `seed.sql` 种子计划：≥6 只原创示例猫、3–4 个公开观猫点、1 个演示账号、每猫至少 1 张授权自拍/原创占位图；不搬北大猫协任何素材。D2 可不全量落库但名单与密码策略确定。

### 原型 `03-原型/`

- [ ] **D2-11** 用 Figma/墨刀/即时设计等画全 **6 个页面**：图鉴、地图、我的、登录、猫详情、新建/编辑档案；每页至少导出一张图，手机长宽一致，能看出 TabBar 与跳转关系。
- [ ] **D2-12** 原型标关键状态：图鉴 Loading/Empty/Error + 正常列表；地图有 marker、点位卡片、定位按钮/失败提示；表单有校验错误文案；详情含“投喂小记”入口且它不是主图标。
- [ ] **D2-13** 建原型走查表：每个页面对应 F 编号；画箭头/编号列出：登录→图鉴→详情→投喂小记 Sheet→返回；图鉴→地图→点 marker→详情；我的→新建→保存→列表看到。禁止出现原型没有但代码要做的 P0 页面（反之亦然）。

### 架构图与接口清单

- [ ] **D2-14** 输出 `04-功能架构图/` 一张总图：后端 `Entity / Repository / Service / Controller` 四层都出现（含代表类名），App `pages / components / utils / api` 四类目录都出现（含代表文件）；再画一条请求流/地图数据流，可拆两张。
- [ ] **D2-15** 输出 `05-接口清单/`：API-01 ~ API-14 每条有编号、方法、完整路径、参数位置/类型/必填、成功响应样例、错误码与场景；鉴权说明列清（仅登录免 token）；同时把 Thymeleaf `/dashboard/cats` 作为页面路由单列，别混成 REST。
- [ ] **D2-16** 接口清单写明 ≥8 REST、API-03 是条件+分页、API-09 是 multipart、API-11 是地图特色；核对每个路径对应的 Controller 类/方法在架构图中存在；未实现前不宣称“已通过”。
- [ ] **D2-17** 更新 PLAN/TODO/DEVLOG 的实际决策（若与 v1.0 有差异），把变更点写到 DEVLOG；冻结 API/schema/枚举 v1.0。
- [ ] **D2-18** 提交文档请教师确认（记录反馈），按反馈当天改；签字/聊天记录/反馈摘要放 `10-自查表与排查记录/D2-教师确认.md`。**≥8 接口清单未经教师确认不得宣告 D2 完成。**

---

## D3 — 数据库、后端骨架、≥8 接口调通

### 数据库与实体

- [ ] **D3-01** 运行手写 `schema.sql` 在 `train_<学号>` 建表；用 `SHOW CREATE TABLE`/DESC 保存每张表结果；核对与实际表逐字段一致（列名、类型、可空、默认、外键）。不要把 `ddl-auto=update` 生成结果作为 schema。
- [ ] **D3-02** 写并执行 `seed.sql`：演示用户/6+ 猫/3–4 观猫点/相册/少量投喂小记；密码为课程演示用 hash 或安全方案（不要把真实个人密码写入）；准备演示账号。记录 insert 行数/查询截图；数据原创且无隐私。
- [ ] **D3-03** 建 5 个 Entity（User/Cat/CatPhoto/Spot/FeedingLog）与枚举/字段映射；时间用 LocalDateTime；DECIMAL(10,6) 坐标；`food_type` 等列名一一对应。先启动 `ddl-auto=validate` 验证通过（不通过就改实体或 schema 并同步 ER）。
- [ ] **D3-04** 建关联：CatPhoto→Cat `@ManyToOne`、FeedingLog→Cat/User `@ManyToOne`、Cat→CatPhoto/FeedingLog `@OneToMany(mappedBy=...)`，至少 1 处双向可用；必要时 `@JsonIgnore`/VO 防循环序列化。写一个能同时读到猫相册/猫列表的验证。
- [ ] **D3-05** 写 Repository（JPA interfaces）：`UserRepository`；`CatRepository` 派生 `findBySpot_Id`、`findByCreatedBy_Id`、`findTop5BySpot_IdOrderByUpdatedAtDesc`、`countByLifeStatus` 等 ≥3；`CatPhotoRepository.findByCat_IdOrderBySortOrderAscIdAsc`；`SpotRepository.findByPublicVisibleTrueOrderByIdAsc`；`FeedingLogRepository.findByCat_IdOrderByFedAtDesc`/`findByUser_IdOrderByFedAtDesc`；分页方法用 Pageable，至少一个组合条件用 `@Query` 或 Specification。方法名能编译、运行返回正确。

### Service / Controller / 统一错误

- [ ] **D3-06** `CatService` 完成：分页+关键字/状态/性别/绝育/亲人程度/spotId 组合筛选（租户无关）、详情含相册与公开 spot、本人新建/编辑/删除。入参校正/trim/空值；删除前处理/级联照片/投喂外键；不存在抛 404 业务异常。
- [ ] **D3-07** `SpotService`：公开点列表（`publicVisible=1`）+ catCount（只计在校且公开点位的猫？至少与 PLAN 的 markers 口径一致并在文档说明）；`FileStorageService` 可先最小上传；`AuthService` 骨架（D4 完整）。
- [ ] **D3-08** `CatController` API-03 ~ API-08：GET 列表/详情/我的, POST/PUT/DELETE；`SpotController` API-10；先用 `@Valid` 或基础判空，保证返回 `Result`；不认证的部分明确标“临时 D4 接入 token”，最终截图时必须是认证后的代码。
- [ ] **D3-09** `Result<T>`/`PageResult` 完成：成功/失败静态工厂，所有 controller 返回统一三字段；`GlobalExceptionHandler` 能捕获 `BusinessException`、校验异常、未预期异常，返回一致的 JSON（HTTP 状态按课程约定，401 特例 HTTP200+code401 见 D4）。
- [ ] **D3-10** Controller 不写 SQL/业务，只做参数绑定→Service→Result；Service `@Transactional` 写操作；Repository 不返回裸 Entity 给 Controller 做越权操作（可用 DTO/VO，可接受 VO 简单映射但要讲清）。包名 `edu.nxu.miaoji`，四层目录齐全。

### 接口验证

- [ ] **D3-11** 用**全班统一**工具（Apifox 或 Postman 二选一）建项目/环境 `baseUrl=http://localhost:8080` + 登录 token 变量方案（D4 接上）；对已实现接口逐个补：请求方法/路径/参数/示例响应/错误码。
- [ ] **D3-12** 实际调用并留下证据：GET cats 正常/条件筛选/分页；GET cat detail 存在/不存在；POST 创建（示例 JSON）；PUT 改；DELETE 删；GET spots；GET mine 或上传（可 D4）。最终截图阶段重拍，确保截图与最终 Controller 一致。
- [ ] **D3-13** 核对接口清单 vs `@RequestMapping/@GetMapping...` 代码里的路径、方法、参数名逐项一致（写一个核对表）；发现不一致立刻改，**不留下“文档里有、代码里没有”的接口**。
- [ ] **D3-14** D3 日终检查：≥8 个 REST 在工具中调通、数据库有种子/实际写入数据、启动 validate 通过、三成完整。记录 D3 完成清单和失败项。

---

## D4 — 认证、校验、上传、高德后端、投喂接口

### 登录鉴权与异常

- [ ] **D4-01** `POST /api/auth/login`：按 username 查用户、校验密码（老师口径允许的简单方案要自证理解；不存明文是底线）；成功生成随机 token（UUID/安全随机），存内存 `Map<String, Long>` token→userId；返回 `{token,user}`。错误返回统一 code（如 401/400），不要泄露多余信息。
- [ ] **D4-02** `POST /api/auth/logout` 移除 token；建 `AuthInterceptor` 拦截 `/api/**`，放行 `/api/auth/login` 和必要时 `/api/ping`；从 `Authorization: Bearer <token>` 读取并校验，设置 request attribute 当前用户；失败 **HTTP 200 + `{"code":401,...}`**，并让前端收到。无 token/假 token/退出后 token 三场景测过。
- [ ] **D4-03** 越权：用户 A 不能改/删 B 的猫/投喂记录（Service 校验 createdBy/当前 user），返回 403 业务码；未登录 401；不存在 404。Controller 获取 userId 只能来自 token 解析的 attribute，不信请求体 userId。
- [ ] **D4-04** DTO 用 Jakarta `@NotBlank/@Size/@NotNull/@Pattern` 等：登录、创建/编辑猫、投喂 body；全局异常把字段错误转统一 JSON（`message` 可读，data 可含字段错误列表）；`@Valid` 在 Controller 参数上生效。400 示例响应写入接口清单。

### 图片上传与静态资源

- [ ] **D4-05** `POST /api/files/images`：`@RequestParam("file") MultipartFile`；校验非空、类型白名单（jpg/jpeg/png/webp 按实际支持）、大小上限（如 5MB，写进文档）；用 UUID 重命名避免路径穿越/覆盖；保存到外部绝对目录（由配置项给出，不写进仓库），返回 `{path:"/uploads/..."}` 相对路径。
- [ ] **D4-06** `WebConfig` 增加 `/uploads/**` → 本地存图目录静态资源映射；DB 只存相对 path。用浏览器/工具 `GET /uploads/...` 验证能显示；故意传 txt/空/过大被拒且返回统一错误；用 `../../` 之类文件名验证不能越界。
- [ ] **D4-07** `POST/PUT /api/cats` 接封面 `coverPath` 与 `photoPaths[]`（或既有 API 约定），Service 校验这些相对路径合法并落 `cat`/`cat_photo`；GET 详情/列表能正确返回图片；上传并立即读取同一张图成功。最终把上传接口截图为 API-09。

### 高德后端与附近排序

- [ ] **D4-08** 正式 `AmapService`：从 env `AMAP_WEB_KEY` 读 Key，用 Spring HTTP 客户端调 regeo；URL/参数正确，总超时≤3s，捕获连接/读超时/非 2xx；检查 `status=="1"` 且 `infocode=="10000"`，解析 `regeocode.formatted_address`（空数组/空串转 null）；日志脱敏不打印 key、完整响应按需只打 status/infocode。
- [ ] **D4-09** `GET /api/map/nearby`：`@Valid` 校验经度[-180,180]/纬度[-90,90]/limit 1–20（默认5）；`SpotRepository` 取 publicVisible=1，Service 用 Haversine 返回 `distanceMeters` 升序前 limit 并附 catCount；调 AmapService 得 `addressResolved/currentAddress`；**上游失败/超时也必须返回 spots + addressResolved=false**，记录日志。空结果/unknown 参数有明确响应。
- [ ] **D4-10** 测 `/api/map/nearby`：a) 校园真实坐标返回可读地址与由近到远点列表；b) 故意坏 Key/断网/超时返回 `addressResolved=false` 且 200/code0 仍有 spots；c) 非法经纬度返回 400 code。保存原始响应 JSON（可用于接口截图 API-11）。把 Key 不进 Git/日志检查一次（`git grep`/日志）。
- [ ] **D4-11** 测 `GET /api/spots`：只返回 `public_visible=1`，不返回私有点；markers 用的字段和 API-10 一致；若 seed 有 private_visible=0 做验证不会泄露。高德 POI 搜索/标记为 P1 不做，不扩接口。

### 投喂小记（附属）与日终

- [ ] **D4-12** `FeedingLogService/Controller`：POST `/api/feeding-logs` 校验 `catId` 存在、foodType 必填/长度、note 长度、fedAt 格式；userId 取自 token；GET `/api/feeding-logs?catId&page&size` 分页倒序；GET `/api/feeding-logs/mine` 只返回当前用户；DTO/VO 只给必要字段。
- [ ] **D4-13** 新增/查询投喂的 Apifox/Postman 成功与校验失败样例；确保它只是附属记录，不影响猫删除外键策略（说明级联/禁止删有投喂的猫并实现其一）。导出响应 JSON 留作接口清单样例。
- [ ] **D4-14** D4 日终：异常统一 JSON（@Valid/400/401/403/404/500 均有例子）；App 可登录（前端请求封装在 D5 但可先用工具/简单请求证明）；上传一张图可访问；regeo 成功/失败两条证据齐。把 D1 试跑代码整理/去掉临时代码，更新 DEVLOG。

---

## D5 — App 页面骨架、网络联调、地图页

### 页面/导航/组件/静态跑通（先用固定 JSON）

- [ ] **D5-01** 在 `pages.json` 配 6 个页面和 3 个 TabBar：图鉴(index)、地图(map)、我的(mine)；登录/login、猫详情/cat/detail、新建编辑/cat/edit。`manifest.json` 配 App 名称/标识/权限/高德 Map+Geolocation Key 后**不要提交 Key 明文**（用模板/本地替换并记录方法）；TabBar 需 2–3 项已满足。
- [ ] **D5-02** 搭所有页面的静态 UI（Vue 3 Options API、`data()/methods/onLoad/onShow`）；导航：TabBar 切换、列表项 `uni.navigateTo` 到详情、我的或图鉴到新建、编辑从详情进入传 id、保存后 `navigateBack`；先用本地固定 JSON 数组跑通不接网络。
- [ ] **D5-03** 做 `components/cat-card/cat-card.vue` easycom：props 至少 `cat`；点击 `$emit('select', cat.id)`；父页监听后跳详情；不同状态有不同展示（不写死数据）。做 `components/state-view/state-view.vue`：props `status=loading|empty|error`、`message`；emit `retry`；在父页正确切换。
- [ ] **D5-04** 图鉴列表静态：搜索框+筛选（状态/亲人程度/观猫点）UI；cat-card 列表、分页组件/“加载更多”；用固定 JSON 验证至少 6 张卡、Loading/Empty/Error 三态可切换（此时是假的，D5-08 接真）。
- [ ] **D5-05** 详情页静态：封面/相册轮播或横向列表、名字/状态/性别/毛色/性格/亲人程度/健康/绝育/关系文字/简介、观猫点卡片、底部“投喂小记”入口（不抢主视觉）；无 spot 显示“未公开点位”；长文本换行不溢出。
- [ ] **D5-06** 新建/编辑表单静态：名字、性别、毛色、性格、亲人程度、健康、绝育开关、生活状态、关系文字、故事、观猫点 picker、封面图选择/预览；实现前端校验：名字必填 1–20 字、必选 gender/lifeStatus、封面图必选（或按定稿），错误显示在字段下/统一汇总；无效时不发请求。

### 请求封装/鉴权/真实联调

- [ ] **D5-07** 完成 `utils/config.js`（唯一 `BASE_URL`、`CAMPUS_CENTER`、`CAMPUS_RANGE` 等）与 `utils/request.js`：封装 `uni.request` Promise；自动加 `Authorization: Bearer <token>`（登录/带 token）；`code===0` resolve data，非 0 reject；`code===401` 清 storage token 并 `uni.reLaunch` 登录页；网络 fail/超时给统一错误消息并记录 console（但验收靠界面）。
- [ ] **D5-08** 完成 `api/` 各文件（auth/cats/spots/map/feeding）：只放路径与参数字面量，不硬编码 host；登录页调 API-01，把 `token` 存 `uni.setStorageSync('token')` 和必要的 user 信息；重启 App 仍登录（直到后端重启 token 失效→401→登录页）；退出调 logout+清 storage。
- [ ] **D5-09** 图鉴接真 API-03：onLoad 首次加载、onShow 回来自动重新请求（答辩必演动作 1 的机制）；分页 page/size、关键字与筛选项转 query；`onReachBottom` 或加载更多加载下一页；无更多提示；错误时 state-view error+重试按钮；断网或关后端实测 Error→重试恢复。
- [ ] **D5-10** 详情接真 API-04（传 id）、新建接 API-05、编辑 API-06、删除 API-07（二次确认）其中至少新建/编辑或删除做全闭环；保存成功回列表/详情并由 onShow 刷新看到；失败显示 message；图片 URL=`BASE_URL + 相对path`（封装 helper），后端返回 null 用占位图。
- [ ] **D5-11** 我的页骨架：显示当前用户昵称/账号；入口“我创建的档案”接 API-08；入口“我的投喂小记”可留待 D6；退出登录可点；受保护页面未登录访问自动回登录。
- [ ] **D5-12** **地图页真实 markers（特色核心）**：`pages/map/map` onShow 调 API-10，把合法 GCJ-02 spots 映成 `<map :markers="markers">`（id 数值、name、latitude、longitude、iconPath 存在）；底图可用且 marker 显示；点 marker 弹/展开底部点卡片：点位名、地址/描述、猫缩略列表（API-03 `spotId` 或接口返回关联摘要）、点猫去详情；空数据显示空视图，失败 Error+重试。**即使定位全失败，这条链必须能演。**
- [ ] **D5-13** 地图“我的位置/附近”增强：用户点按钮才调 `uni.getLocation({type:'gcj02'})`（避免启动就卡）；成功时检查坐标在 `CAMPUS_CENTER` 合理范围（经纬度距离阈值）；合法才请求 API-11，显示 `currentAddress`（`addressResolved=true`）和附近点排序/距离；点击附近点移动地图/高亮 marker。
- [ ] **D5-14** 地图降级全部实测：拒绝/失败/超时/返回广州或其他城市 → toast 说明，回默认校园中心，不崩不清 markers；API-11 `addressResolved=false` → 仍显示点位和“地址暂不可用”；纯 map/定位失败若出现则按 PLAN §7.6 备案（staticmap 或列表方案）并在 PRD 声明。D5 日终地图主链+降级证据截图，记录 MuMu 与真机差别。

---

## D6 — 图片设备能力、本地存储、投喂 Sheet、Thymeleaf、打包

### App 收尾

- [ ] **D6-01** `pages/cat/edit` 接入 `uni.chooseImage`（相册+相机，count 按需、返回临时路径），选完立即预览；用 `uni.uploadFile` 调 POST API-09（带 token、字段名 `file`），成功拿 `{path}` 存表单，保存档案时只提交相对 path；失败 toast 可重选。**权限/拍照在真机验证并留证据**（MuMu 自动授权不算）。
- [ ] **D6-02** 图片完整链：真机拍/选图→上传→保存档案→图鉴/详情显示服务器图（非本地临时路径）；重启 App 仍显示；数据库只看到 `/uploads/...` 相对路径；删除/更换封面时有合理行为。
- [ ] **D6-03** 本地存储第二项：`miaoji_favorites` 收藏猫 id 可在详情切换、我的/图鉴展示本地收藏（可简单列表）；或搜索历史/表单草稿。用 `uni.setStorageSync/uni.getStorageSync` 并在重启 App 后仍存在（截图/说明）；不把 token 以外的业务数据全塞 storage。
- [ ] **D6-04** 投喂附属 Sheet `components/feeding-sheet/feeding-sheet.vue`：仅从详情页“投喂小记”入口打开；props `catId/visible`，emits close/saved；内部选择 foodType、note、fedAt（可默认当前）；提交 API-12，成功后刷新该猫最近投喂 API-13；展示最近 3–5 条；校验/加载/失败状态；取消关闭。
- [ ] **D6-05** 投喂位置克制检查：首页/TabBar/主导航没有投喂入口；详情页中“投喂小记”视觉权重低于档案/照片/地图；不做投喂排行榜/主 feed。找 1 位同学/自测 10 秒能说出“这是猫籍图鉴，地图是特色”。
- [ ] **D6-06** 我的页完整：我的档案列表（调 API-08，可删改跳转）、我的投喂小记（API-14）；空态；登录态展示；退出清 token 回登录；本地收藏入口（若做）。
- [ ] **D6-07** UI/交互收尾：统一色系/字体/间距/空图占位；按钮加载禁用防重复提交；列表断网 Error 重试；滚动分页无重复 key（`key` 用 cat.id）；时间显示按格式；Android 状态栏可见、不被标题栏挡；在 MuMu 和真机各跑一遍主要页面。

### Thymeleaf 数据看板

- [ ] **D6-08** `DashboardController` `GET /dashboard/cats`：参数 keyword/lifeStatus/spotId/page/size 可选；调用 Service/Repository 返回 Model（cats、page、筛选回显、spots、总数统计）；**不做**新增/编辑/删除按钮/表单（只读）。
- [ ] **D6-09** `templates/dashboard/cats.html`：列表展示（名字、状态、性别、毛色、观猫点、创建时间等）；条件查询表单（关键字、状态下拉、观猫点下拉、查询/重置）；分页链接保留条件；空数据提示；简单计数（如总猫数/在校数）。启动 Boot 用浏览器访问验证、截图。D6 完成看板。

### 全链路、打包、录屏

- [ ] **D6-10** 必演动作 1 真做：用 Apifox/Postman POST 创建一只猫（或投喂）→ App 重新进列表页（onShow）看到；留接口截图 + App 截图/录屏。
- [ ] **D6-11** 必演动作 2 真做：在 App 新建/编辑档案或写投喂提交 → 用对应 GET API 查到；留两边证据；保证不是直接改数据库而是走接口。
- [ ] **D6-12** 准备 ≤2 分钟演示脚本并排练：登录→图鉴筛选→详情→投喂小记（附属一句带过）→地图 markers→点 marker→看猫→定位/逆地理地址（或显示降级）→新建档案上传图片→返回列表看到。把实测录屏存 `09-APK与录屏/`。
- [ ] **D6-13** **打包 APK**：确认证书有效、manifest 含 Maps/Geolocation 高德配置/明文 HTTP 配置、API baseURL 是答辩演示可用地址；云打包提交并记录提交/完成时间；把可安装 APK 放 `09-APK与录屏/`；在 MuMu 或真机**全新安装**（不是只热重跑）→ 登录 → 地图 → 上传 → 提交数据流程验收。
- [ ] **D6-14** 若 APK 冒烟失败（地图空白/HTTP 被拦/Key 错），别等 D7：记录 errmsg、改 Key/SHA1/清单/证书/网络，重新排队；把阻塞和已尝试写入 DEVLOG，必要时向教师报告。D6 日终：APK 能装能跑；App 提交后端查得到；录屏在手。

---

## D7 — 自测、证据归档、答辩演练

### 任务书硬指标逐项自测（每行给出实际证据）

- [ ] **D7-01** App ≥5 页+2–3 Tab：`pages.json` 计数，6 页/3 Tab；截图每页至少 1 张。
- [ ] **D7-02** 自定义组件 easycom：`cat-card`、`state-view`（及 feeding-sheet 如有）在 `components/` easycom 目录；使用父页模板标签都有 props/事件绑定；说明 `$emit` 触发动作。
- [ ] **D7-03** 主闭环：列表→详情→新增→编辑或删除全部真实点过；有前后截图/录屏。
- [ ] **D7-04** 前端校验表单：不填名字/超长/不选性别等能看错误提示且不发请求；合法才成功；截错误+成功。
- [ ] **D7-05** 列表页三态：初始 Loading；空筛选 Empty；断网/停 Boot Error+点重试恢复；各一张证据（要能看出真实状态文案）。
- [ ] **D7-06** 本地存储：`uni.getStorageSync('token')` 使重启登录态；另至少收藏/历史/草稿一项自检，说明调用的 API；不把本地存储只讲成 token。
- [ ] **D7-07** 登录态：正确/错误密码；未登录访问 API 返回 HTTP200 code401；带 Bearer 成功；退出后旧 token 失效；App 401 清 token 回登录；截 Apifox/Postman 的 401 原始响应（HTTP 显示 200、JSON code401）。
- [ ] **D7-08** 设备能力：真实相册/相机选图在真机成功（如受设备限制，用真机测试并记录），截选取图/上传/回显；MuMu 授权成功不作为权限证据；未使用 getSetting/authorize/openSetting 死分支。
- [ ] **D7-09** 后端 ≥3 表+关联：`SHOW TABLES` 5 表；`SHOW CREATE TABLE` 看外键；代码指出 @ManyToOne/@OneToMany 的位置与查询验证。
- [ ] **D7-10** 三层齐全：四层包树截图/路径（Entity/Repository/Service/Controller），随机点一个接口能指出 Controller→Service→Repository 的调用点，无 Controller 直连 Repository。
- [ ] **D7-11** ≥3 派生查询+分页或 @Query：逐个在 Repository 指出方法名（findBy.../countBy...等），证明 API 列表用了 Pageable 分页与条件筛选；别把接口数当派生查询数。
- [ ] **D7-12** @Valid + @ControllerAdvice + 统一响应体：指出 DTO 注解、Controller 的 @Valid、Handler 类；用校验失败/不存在/未预期异常的响应体证明三字段。统一响应体无降级。
- [ ] **D7-13** schema.sql+seed+ER 三者逐字段核对：将 5 表的 `SHOW CREATE TABLE` 与 ER 图/schema.sql/实体 `@Column` 做对照表，列名/类型/可空/默认/索引全一致；任何变更四处同步并更新文档。**这是否决项，必须亲自核。**
- [ ] **D7-14** REST≥8：数最终 Controller 映射的数量与清单（API-01~14）一一对应；方法/路径/参数名/响应字段/错误码全部一致；截图与最终代码日期对得上。
- [ ] **D7-15** 图片上传：MultipartFile 接口真实在工具/APP调通；DB 里存 `/uploads/...`；静态映射通过 URL 能显示图片；截数据库字段、文件存在、HTTP 响应。
- [ ] **D7-16** Thymeleaf：浏览器访问 `/dashboard/cats`，显示列表；用关键字/状态/观猫点分别筛选有结果；页面无新增编辑删除；截至少正常+筛选结果。
- [ ] **D7-17** 凭据安全：Git 跟踪文件搜索无真实密码/完整 Key；仓库只有 `application-example.properties`，真实配置被忽略；`git status` 干净（或仅预期文件）；给教师能访问的 Git 地址（如要求）。

### 交付物归档与答辩

- [ ] **D7-18** 01 需求文档（角色、F01–F10、流程、所有降级声明）；02 ER 图图片+schema.sql；03 每页原型；04 架构图；05 接口清单；06 源代码 backend/app + README；07 App 截图按功能编号（F01…）带状态栏；08 接口验收截图按 API 编号（含方法/路径、HTTP 状态、JSON）；09 APK+≤2min 录屏；10 自查表与排查记录。缺一不可。
- [ ] **D7-19** 源代码内 README：后端启动步骤（JDK17/MySQL/schema+seed/环境变量/Boot 启动端口）、App 的 baseURL 填法（`utils/config.js`；MuMu 10.0.2.2:8080→局域网IP）、演示账号（用户名/密码按教师要求且不是真实敏感密码）、项目 Git 地址；app 是完整 uni-app 工程可导入 HBuilderX。README 也写高德两个 Key 类型/放置说明但不写真实 Key。
- [ ] **D7-20** 汇总为 `学号-姓名-项目名/` 目录，压缩包命名一致；确认 06 中是最终代码；删临时测试页/旧截图（不把与最终不符的截图混入）。若删了 `/api/ping` 同步删文档/证物引用。
- [ ] **D7-21** 答辩演练 3 分钟演示+2 分钟问答：随机抽到 2 个必演动作任意一个时能完成；口述完整请求生命周期（App 发请求→请求封装加 token/baseURL→Boot DispatcherServlet→Controller→Service→Repository→MySQL→统一 JSON→App 渲染）；口述地图链路（`<map>` 高德 SDK 渲染 markers/uni.getLocation GCJ-02→后端 /api/map/nearby→AmapService regeo→距离排序→App）；解释隐私边界（只公开粗略观猫点）。
- [ ] **D7-22** 最终 30 分钟自查：对照任务书 8.1 五个一票否决（App 能运行；Boot 能启动；ER 与实际一致；接口清单与代码一致；截图与最终代码一致）逐条勾；对照 8.2 三项（注释与代码一致、降级已声明、无真实密码）逐条勾；更新 DEVLOG 最终结果。
- [ ] **D7-23** 备份证据：APK/录屏/截图/文档拷到安全位置，Git 提交最终版并打标签（如 v1.0）；开始答辩前将演示设备打开、后端运行、数据库种子就绪，准备断网降级演示的恢复步骤。答辩后将教师反馈写进 DEVLOG。

---

## 剪切顺序（时间不够时按此砍，不要反过来砍基础设施）

1. 先砍全部 P1（收藏云端、观猫点提报、POI 搜索、下拉刷新、健康时间线等）。
2. 再砍附属投喂的图片、我的投喂汇总等非必需装饰（保留投喂小记最小可用，因为它已经是附属亮点；不影响主体）。
3. 再砍观猫地图的增强项：附近点列表/距离显示可简化为只显示当前地址；定位按钮自动隐藏（但 **markers→点猫→详情** 与后端 regeo 示例仍需在 PRD 里说明状态，能演特色就演）。
4. 不可砍：任务书所有硬指标、登录态、图片上传、三态、统一响应/异常、Thymeleaf 看板、两个必演动作、APK 与录屏、交付文档。

> 任何被砍/降级的功能**必须当天写进需求文档降级声明和 DEVLOG**。不声明就按必扣项处理。
