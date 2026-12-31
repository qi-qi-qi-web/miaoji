# DEVLOG.md — 《喵籍》开发日志

- 项目全名：**《喵籍》——校园流浪猫影像档案与观猫地图**
- 工程代号：`miaoji`
- 日志维护人：本项目开发者（学号/姓名待填）
- 配套：[PLAN.md](./PLAN.md) · [TODO.md](./TODO.md) · [Agent.md](./Agent.md)
- 记录起始：2026-12-16（Asia/Shanghai）

> 这份日志按时间顺序记录**实际发生的事、决策及理由、验证证据、报错原文与下一步**。它不是“计划复述”：计划见 PLAN，可勾选任务见 TODO。没有实际执行的环境/接口/打包不写“已通过”。

---

## 0. 记录约定

- 每条新记录放文末，编号连续（E-001、E-002…），标题格式：`E-xxx | 日期 时段 | 阶段 | 一句话`。
- 每条尽量包含：目标 → 做了什么 → 证据/输出 → 结论或决策 → 遗留/下一步。
- 报错保留原文关键行（尤其是 `infocode`、HTTP 状态、Boot 启动异常、HBuilderX/云打包错误），不要只写“报错了”。
- 外部资料写“来源 + 访问日期 + 是否实测”；自己的环境/代码写“命令/页面 + 实际输出截图”；两者不能混。
- 任何降级、范围变化、接口/schema/ER 变更，单独写 Decision 并在 PRD 留痕。
- **不写入**真实数据库密码、完整高德 Key、token、个人手机号等敏感信息；Key 只记名称/类型/状态。

---

## 1. 关键时间线（规划期）

| 日期/时段 | 事件 | 结果 | 性质 |
|---|---|---|---|
| 2026-12-16 上午 | 阅读飞书《全栈综合实训任务书》 | 明确硬指标、技术口径、D1–D7、交付物与评分 | 已实际完成 |
| 2026-12-16 上午 | 第一次题目构思 | 选定《喵籍》，最初副标题含“投喂日志平台” | 已被后续方向迭代 |
| 2026-12-16 上午 | 用户反馈新方向 | 参考北大猫协小程序；投喂日志只附属；**高德 API 地图定位作为特色** | 需求变更，已采纳 |
| 2026-12-16 上午 | 调研参考对象、uni-app 地图、高德 Web 服务 | 形成“图鉴主体+观猫地图特色+投喂附属”的方案 | 桌面调研，未做环境实测 |
| 2026-12-16 上午 | 编写 PLAN.md / TODO.md | 范围、数据、接口、地图、里程碑、验收清单落盘 | 文档已生成；见 E-006/E-007 |

---

## E-001 | 2026-12-16 上午 | 资料输入 | 读取任务书，提取硬约束

**目标**：准确掌握课程对全栈实训的要求，不凭记忆做题。

**事实来源**：飞书文档《[全栈综合实训任务书](https://datawits.feishu.cn/docx/Kxeidx254oT0k7xYKA9cukNinrf)》，页面显示最近修改约 24 分钟前，最后读取日期 2026-12-16。读取到的是当时版本，若教师之后更新，以教师最新通知为准并在本日志记变更。

**读取方式与排障**：直接 Web 抓取被飞书登录页拦截；改为在已登录的桌面 Edge 任务书窗口通过辅助功能树/滚动读取全文，再复制为临时纯文本核对（临时文本只在系统临时目录，未作为交付物；复制后恢复剪贴板）。没有把登录信息/凭证写进项目。

**与实际编码有关的硬口径（原文摘要）**：

- 环境：JDK 17、Maven 3.9.x、Spring Boot 4.0.8、MySQL 8.4.11、HBuilderX、Android 模拟器或真机；后端统一端口 **8080**。
- 依赖口径：Boot 4 的 Web 依赖 artifact 是 **`spring-boot-starter-webmvc`**，不是 `spring-boot-starter-web`；最终以课程第 1、16 课 `pom.xml` 为准；JPA/MySQL artifact 名称也以第 16 课 pom 为准。
- 数据库：库名 **`train_<学号>`**，`utf8mb4`，课程专用最小权限账号，**不用 root** 连接 Spring Boot；连接串带 `characterEncoding=utf8`；建表用**手写 schema.sql**，`ddl-auto` 设为 `validate` 或 `none`，**不要 `update`**。
- 统一响应体 `{"code":0,"message":"ok","data":...}`；code=0 成功；LocalDateTime JSON 格式统一配置。
- 禁止引入：Composition API、`ref/.value`、TypeScript、UTS、Spring Security、MyBatis-Plus、任何第三方前端 UI 库（确需引入要在需求文档声明并自证理解）；**不用 H5 预览运行**。
- App 硬指标：≥5 页含 2–3 个 TabBar 页；≥1 个 easycom 自定义组件用 props/$emit；列表→详情→新增→（编辑或删除）闭环；≥1 前端校验表单；列表 Loading/Empty/Error 三态；≥1 处 `uni.setStorage`；登录态**后端内存 Map token**、请求头 `Authorization: Bearer`、App storage key **`token`**、**鉴权失败返回 HTTP 200 且 code=401**；≥1 项设备能力，优先图片选择/拍照，涉及权限的**必须真机验证**。
- 后端硬指标：≥3 张表、≥1 处 @ManyToOne/@OneToMany；Controller/Service/Repository 三层；JpaRepository 派生查询 ≥3 个，另 ≥1 个分页或 @Query；@Valid+@ControllerAdvice+统一响应体；手写 schema.sql+种子数据与 ER 逐字段一致；≥8 REST 含条件查询和分页；MultipartFile 图片上传+静态资源映射+DB 只存相对路径。
- 数据看板：1 个 Thymeleaf 页面，列表+条件查询，**不做增删改**，不考核美观。
- 微课四项可降级项（需声明）：JPA 关联/分页、登录鉴权、图片上传；**统一响应体与全局异常不设降级**。
- 交付目录：`学号-姓名-项目名/` 下 `01-需求文档`、`02-ER图`（ER 图+schema.sql）、`03-原型`、`04-功能架构图`、`05-接口清单`、`06-源代码/backend+app`、`07-截图-App`、`08-截图-接口验证`、`09-APK与录屏`、`10-自查表与排查记录`。
- 证据：接口验证截图 Apifox 或 Postman **二选一，全班统一**，每接口一张，含请求方法+路径、HTTP 状态码、响应 JSON，按接口编号命名；App 截图按功能编号命名且带模拟器或真机状态栏；APK 与 ≤2 分钟录屏；截图与最终代码一致。
- 一票否决：App 无法运行；后端无法启动；ER 图与实际表结构不一致；接口清单与代码不符；截图与最终代码不符。必扣：注释与代码不一致、未声明降级、仓库提交真实数据库密码；ER/接口/源码任一雷同按雷同处理。

**任务书已实测偏差（必须按实测处理）**：

- MuMu 上 `makePhoneCall` 会崩溃或假成功 → 不把拨号当必做；
- `getLocation` 在 MuMu 曾返回广州而非本地，权限下时灵时不灵 → **不要作为必做项**；
- `getSetting`、`authorize`、`openSetting` 在 App 端缺失，auth deny 是死分支 → 权限必须真机验证；
- MuMu 自动授权，其“授权成功”不能作权限证据；
- APK 里日志打不出来 → 界面截图验收，不能只靠日志；
- 云打包排队 37–67 分钟，公共测试证书失效 → 打包提前，留缓冲；
- 模拟器连不上后端先试 `10.0.2.2:8080`，再换局域网 IP；真机不通检查 Windows 防火墙 8080、校园网 AP 隔离可用热点；明文 HTTP 是否受限尚未实测，D1 后尽早打包验证；
- baseURL 必须集中在唯一配置文件；Boot Web 依赖是 `spring-boot-starter-webmvc`。
- 验收必演：①接口工具写入→App 重新进列表看到（用 `onShow` 重新请求，不依赖下拉刷新）；②App 提交→接口查询查到；口头解释请求进入 DispatcherServlet→Controller→Service→Repository→DB→JSON→App 渲染。
- 流程硬门槛：D1 App→自己 Boot 连通并有截图；D2 全部文档+接口清单≥8 经教师确认；D3 ≥8 接口调通并截图；D4 校验/异常/登录/上传图；D5 断网三态可重试；D6 APK 能装能跑且 App 数据后端可查；D7 现场随机功能演示。

**遗留**：以上是任务书内容摘录，不是本项目完成证据；每项实施结果须在下面的 D1–D7 记录实测。

---

## E-002 | 2026-12-16 上午 | 选题 | 初版《喵籍》与用户偏好

用户先要一个基于任务书、有区分度的 project title。比较多个方向后，用户明确更偏好 **《喵籍》**——最初用副标题“校园流浪猫影像档案与投喂日志平台”，把一猫一档案作为核心。

**初版想法（历史，仅用于理解迭代）**：以猫籍为主体，设想过 `user/cat/feeding_log/health_record` 四表和投喂记录主功能。此版本**已被 E-003 取代**，尤其是“投喂日志是核心闭环”“health_record 表”不再是当前计划。

---

## E-003 | 2026-12-16 上午 | 需求变更 | 投喂降级为附属，高德地图成为特色

**用户新要求（原意）**：参考北大猫协的小程序，**不要把投喂日志作为主要功能点**，可以做一个附属内容；希望把**调用高德 API 的地图定位**作为一个特色功能；产出 PLAN.md、TODO.md、DEVLOG.md 和 Agent.md。

**Decision-001：项目全名/副标题同步调整**

- 旧：《喵籍》——校园流浪猫影像档案与投喂日志平台
- 新：**《喵籍》——校园流浪猫影像档案与观猫地图**
- 理由：标题必须一眼体现“图片档案主体 + 地图特色”，不把投喂放在标题第一印象；也符合用户对区分度的要求。

**Decision-002：三层的功能主次**

- **主体**：猫咪证件照/相册 + 档案（图鉴列表、详情、维护）——最主要的浏览和记忆点。
- **特色**：地图/定位（TabBar 独立“地图”页）。
- **附属**：投喂小记——仅详情页底部 Sheet 入口，不做 Tab、不做首页 feed、不做排行榜。`feeding_log` 表保留，是低权重的附属 UGC，不是主功能。
- 理由：北大猫协参考的核心是图鉴档案化；若把投喂日志当主功能，与一般投喂打卡项目同质，也违背用户要求。

**Decision-003：增加 `spot` 与 `cat_photo` 等自有模型**

- 图鉴以影像为主体，故一猫多张相册照片（`cat_photo`）；观猫点独立为 `spot`（GCJ-02 坐标、半径、公开标记），猫通过可空 `spot_id` 关联。
- 早期 `health_record` 不进入当前五表基线（当前为 `user/spot/cat/cat_photo/feeding_log`）；除非后续变更并经文档同步，否则不新增。

**范围影响**：新增地图页、附近点接口、地图隐私规则；减少投喂功能优先级；文档和 TODO 以新方向为准。

---

## E-004 | 2026-12-16 上午 | 桌面调研 | 北大猫协参考对象：学什么、不学什么

**问题**：用户希望参考北大猫协的小程序，但不能抄、也不能与“保护猫不公开精确位置”的公开做法冲突。

**资料**（公开报道/检索摘要，访问日期 2026-12-16；非本项目实测）：

- 人民号转北京晚报等《北大学生为校园流浪猫做图谱 一小时引60万次网友“赏猫”》<https://www.peopleapp.com/rmharticle/30015746668>：北京大学的“北大猫咪图鉴”（又名“燕园猫速查手册”），收录约百只校园猫，以猫咪证件照/档案为主，含名字、外貌、性格、猫咪间关系等拟人化信息。
- 微信公众号《燕园猫速查手册》<https://mp.weixin.qq.com/s/H_kiZSGnBkjkZqelw4401g>：仅检索摘要可读，正文需验证；摘要提到证件照、名字、毛色、性别、绝育、送养、亲人状况等。
- 新浪转载报道 <https://news.sina.cn/2020-04-20/detail-iircuyvh8882800.d.html>：报道用“在校/毕业/休学/喵星”描述猫（毕业=被送养、休学=失踪、喵星=去世），并称出于保护考虑不公开猫咪出没地点、不收录很难接近的猫。

**可靠度说明**：这些主要是 2020 年前后公开报道/检索摘要，**不代表该小程序当前完整功能**，也无法核验其最新界面；本项目不声称与北大猫协有任何合作。

**采纳的启发**：

1. 以“证件照 + 档案”为主，姓名/毛色/性格/亲人程度/绝育/健康/状态等；
2. 状态语义用“在校/毕业/休学/喵星”；
3. 关系用文字（`relationship_note`）描述，不做复杂图谱；
4. 版面可以让档案“有温度”，但代码/素材必须原创。

**不照搬与改造**：

- 不复制其图片、猫名、文字、数据、UI 或代码；种子数据全部原创。
- 公开报道说不公开出没地点：我们不在产品里公开精确猫窝或实时位置；地图只显示**由 seed 管理、公开、粗略的观猫点**（带半径、`public_visible`）；不把定位与猫实时轨迹绑定。这样既保留保护猫的内核，又让高德地图特色有合理边界。
- 我们的差异化：五表模型中的 `spot`、`cat_photo`；TabBar 地图页；REST `/api/spots`、`/api/map/nearby`；后端高德逆地理与 GCJ-02 距离排序；详情附属投喂 Sheet。

---

## E-005 | 2026-12-16 上午 | 技术预研 | uni-app 地图/定位与高德 Web 服务约束

**来源与实测性质**：以下为官方文档/平台文档桌面阅读（2026-12-16），**不是本项目真机实测**；本项目是否能出图、能否定位、Key 是否可用，要在 D1 记录实测结果。

**uni-app 文档要点**

- 来源 <https://uniapp.dcloud.net.cn/tutorial/app-maps.html>：使用地图功能需在 `manifest.json` 的“App 模块配置”勾选 Maps(地图) 并按实际勾选三方地图 SDK；高德要配置 `appkey_android`（Android 平台 Key），包名/证书必须匹配。HBuilderX 标准基座默认使用某地图 SDK（对高德 marker 测试预期可用但未经本项目验证）；部分功能需云打包/自定义基座，Key 配置不能只在模拟器热重跑里“看起来有”。
- 来源 <https://uniapp.dcloud.net.cn/api/location/location.html>：`uni.getLocation` 在 App 端用高德等三方定位需要申请 SDK Key 并填在 manifest SDK 配置；`type:'gcj02'` 可用于 `map` 组件与 `uni.openLocation`；需注意包名/Key/证书匹配。App 上有 `uni.chooseLocation`，但本轮不作必做。
- 任务书实测优先：MuMu `getLocation` 返回广州/时灵时不灵；getSetting/authorize/openSetting 在 App 端缺失；MuMu 自动授权不可作为权限证据。

**高德 Web 服务要点**

- 来源：<https://lbs.amap.com/api/webservice/guide/api/georegeo>（高德官方“地理/逆地理编码”）；逆地理请求示例 `https://restapi.amap.com/v3/geocode/regeo?key=<Web服务Key>&location=116.310003,39.991957&radius=1000&extensions=base&output=JSON`。需要“Web服务 API”类型的 Key；Web 服务 Key 不能拿去当 Android SDK Key 用（类型不同）。
- 官方文档提示响应看 `status`、`info`、`infocode`（成功 `status=1`，`infocode=10000`）；`regeocode.formatted_address` 为结构化地址。失败/超时/空地址必须走降级而不是 NullPointer。
- 其他 Web API（地理编码 `/v3/geocode/geo`、POI 搜周边 `/v3/place/around`、静态图 `/v3/staticmap`）只在需要时备用；POI 搜索属 P1 非基线；静态图仅作为地图 SDK 整体不可用时的备案，要报告教师并写 PRD 降级声明。
- 经度在前、纬度在后；GCJ-02 坐标系与 uni-app map/高德定位一致，不混用 WGS-84 坐标；后端只计算距离不自行转换或仅以 GCJ-02 为口径，写入文档。

**Decision-004：高德“两条 Key、两条链路”**

- **Android 端**：`map` 官方组件 + 高德 Android SDK Key 渲染底图和观猫点 markers；增强用 `uni.getLocation({type:'gcj02'})`，高德定位 SDK 配置在 manifest。
- **后端**：`AmapService` 用 **Web 服务 Key（环境变量 `AMAP_WEB_KEY`）** 调逆地理，供 `/api/map/nearby` 返回可读地址；Key 不写进 App、不进 Git、不进日志。
- 理由：不同 Key 类型/平台不能混；Web Key 放后端可避免泄露。

**Decision-005：定位是特色但不得作为脆弱硬依赖**

- 地图页 onShow 先拉 `/api/spots` 渲染公开 markers（不依赖定位）；用户点定位按钮才调 `uni.getLocation`；成功且坐标在 `utils/config.js` 的 `CAMPUS_CENTER` 合理范围内才请求 `/api/map/nearby` 显示地址/附近点。
- 定位失败/越界/返回广州或 `addressResolved=false`：toast + 回校园默认中心；仍显示点位、点猫→详情。getLocation 的失败是已声明降级路径，不冒充成功。
- 理由：直接响应任务书 D1/D5 的实测警告；同时保留高德地图作为有存在感的特色（markers+Sdk，regeo 成功时可演示）。
- D1 必验：高德 Android Key 绑定/云打包后地图是否显示；getLocation 实测两次原样记录；AMap regeo 直接真调用核对 status/infocode/地址。

---

## E-006 | 2026-12-16 上午 | 设计 | 整体方案、数据与接口定稿为 v1.0 文档

**产出**：创建 [PLAN.md](./PLAN.md) v1.0（2026-12-16）。要点：

- 工程 `miaoji`，Java 包名 `edu.nxu.miaoji`；源码将来放纯英文路径（如 `C:\course\miaoji`），当前工作区 `D:\期末实训` 仅文档。
- 6 个页面：TabBar 3 个（图鉴/地图/我的）+ 登录、猫详情、新建编辑；easycom 组件 `cat-card`、`state-view`、可选 `feeding-sheet`。
- 5 张表：`user`、`spot`、`cat`、`cat_photo`、`feeding_log`；枚举：gender 公/母/未知；friendliness 亲人/可接近/警惕/怕人/未知；health_status 健康/需观察/治疗中/未知；life_status 在校/毕业/休学/喵星；地图只取在校 + 非空 spot_id + 公开点。字段及类型见 PLAN §4。`cover_path/相册 path` 存相对路径。
- 14 个 REST 草案：API-01 登录、02 登出、03 猫列表（条件+分页）、04 猫详情、05 新建、06 编辑、07 删除、08 我的猫、09 图片上传、10 观猫点列表、11 附近/逆地理、12 新增投喂、13 投喂列表、14 我的投喂；另 Thymeleaf `/dashboard/cats` 只读列表+条件查询。统一响应 code/message/data；鉴权 HTTP200 code401；状态码/时间/分页约定见 PLAN。
- 高德 `/api/map/nearby`：入参经度/纬度/limit，Haversine 算公开点距离排序并返回 catCount；调用 regeo 解析 formatted_address；超时≤3s；上游失败仍返回 spots + addressResolved=false；缓存可选。所有 Key 在环境变量/未跟踪配置，不进库。
- 里程碑按任务书 D1–D7 对齐：D1 连通+地图预研是硬门槛，D2 文档经教师确认，D3 ≥8 接口调通，D4 登录/上传/异常/AMap，D5 三态+真实列表/地图，D6 打包+录屏，D7 答辩归档。
- 验收底线：所有声明降级必须写 PRD；接口清单/ER/schema/实际代码截图必须一致；投喂永远附属；不做第三方 UI/Composition API/TS/UTS 等禁项。

**为何现在写文档**：任务书从 D2 要求文档，实训强调“文档与实现一致”，先把范围、数据、契约和风险写清，后续每个里程碑可在 DEVLOG 追加验证证据。

---

## E-007 | 2026-12-16 上午 | 文档产出 | PLAN、TODO、DEVLOG、Agent 四份规划文档落盘

**实际文件状态（本日志写入时）**：

- [PLAN.md](./PLAN.md)：已创建 v1.0；后续仅按实际变更更新并在本日志记录原因。
- [TODO.md](./TODO.md)：已创建 v1.0；全部任务 `[ ]`，G-01~G-05 为开工前决策门，D1–D7 按任务书排列并附证据要求与剪切顺序。
- [DEVLOG.md](./DEVLOG.md)：即本文件，记录规划期 E-001 至 E-007。
- [Agent.md](./Agent.md)：已随本套文档落盘，内容为后续接手的 AI/开发者必读约束、读文件顺序、编码禁令、命令/测试约定与当前状态；它是工程协作约定，不是执行结果。

**明确未做（不要误读）**：还没有创建源代码工程、没写后端/前端代码、没在本机实际运行 `java`/`mvn`/HBuilderX/云打包/高德请求；PLAN 中的数据模型、接口路径、页面名称、技术方案是待实现的设计草案/D2 必须请教师确认的契约，不是“已存在功能”。

**下一步（按顺序，详见 TODO）**：

1. D1-start：在纯英文路径建工程/Git，验环境版本；`application-example.properties`；统一响应；`/api/ping`；App `utils/config.js` + 请求封装 → 自建 Boot；截图留证。
2. D1-map：高德账号/两把 Key/包名 SHA1，manifest Maps+Geolocation；地图 marker 冒烟、getLocation 两次实测原样记、regeo 真调用；极早测试云打包，不等 D6。
3. D2：补齐 01 需求、02 ER/schema、03 六页原型、04 架构图、05 接口清单并请教师确认；G-01~G-05 决策记录。
4. 之后顺 D3–D7 与 TODO，每完成一项用实际证据更新本日志（追加新 E 编号，不改旧记录结论；如更正写更正说明）。

**目前已知待验证假设**：MuMu/真机地图底图与 marker 是否显示；Android Key+包名/SHA1+证书绑定是否成功；云打包排队时间与证书是否可用；`getLocation` 返回何值；AMap Web 服务 Key 能否调用、地址是否合理；明文 HTTP 在目标设备是否受限。以上只能由 D1 实测决定，不能从文档推断已通过。

---

## E-008 | 2026-12-23 上午 | D2 复盘 | 对照任务书补齐 PLAN v1.1，明确编码前需求设计

**目标**：核对 2026-12-16 的 v1.0 计划是否覆盖最新任务书；把未覆盖处写进 PLAN，先完成需求分析与设计再编码。

**实际执行**：读取[全栈综合实训任务书](https://datawits.feishu.cn/docx/Kxeidx254oT0k7xYKA9cukNinrf)并保存本地只读快照（忽略目录，不入库）；对照原 PLAN/TODO。识别缺口包括仅到 D7 缺 D8、两个必演动作与请求生命周期无验收脚本、D2 交付矩阵/证据/评分口径/一票否决不完整、设备与云打包偏差未全纳入、地图 Key 状态和 Git 托管无可执行计划、字段/枚举/角色口径待冻结。

**处理**：PLAN v1.1 保留“图鉴/档案为主体、投喂只附属、地图为特色”的正确方向；补 D1–D8 当日退出条件、两个必演闭环、口头解释标准链路、交付物证据矩阵、评分映射、红线、资料/版本/路径漂移与风险。冻结角色、F01–F10、六页三 Tab、五表字段/外键/枚举/删除规则、按 App 四类目录与后端四层分工、14 REST+1 看板、统一 Result/401 语义、隐私与降级边界。

**证据/结论**：`PLAN.md` v1.1；`TODO.md`/`Agent.md` 顶部状态已更新，旧清单保留为历史并明确以 v1.1 为准。PLAN 修订不等于功能已实现；后续编码从 D1 实际环境核验开始。

**下一步**：把需求/设计变成可检查的文档、图、数据库 DDL 与接口清单，并完成托管。

## E-009 | 2026-12-23 上午 | D2 配置 | 获取发布签名指纹/包名并完成高德 API Key 配置

**目标**：并行取得 Android 发布签名 SHA1 与 PacketName，用真实身份创建高德地图 API Key。

**实际执行**：生成项目专用发布签名证书（`keytool`，PKCS12，别名 `miaoji`）；证书、随机口令、签名身份记录只保存在 `.local-secrets/signing/`。Android 包名确定为 **`com.qiqiqi.miaoji`**；发布版证书安全码 **SHA1 `8E:93:CB:DA:8C:01:32:76:2C:D7:3B:61:10:B4:C3:82:7B:50:BD:31`**（公开指纹，不是私钥秘密）。通过本机 Edge 已登录的高德控制台，在应用 `miaoji` 中创建并核对：

- `miaoji-android`：Android 平台，绑定上述发布版 SHA1 与 PackageName，可用 Android 地图/定位等 SDK（调试版 SHA1 补绑与回读见 E-014）；
- `miaoji-web`：Web 服务 Key，供后续 Spring Boot 后端服务器端调用，拟经环境变量 `AMAP_WEB_KEY` 注入（Android 端不使用 Web Key）；
- Key 实际值只落 `.local-secrets/amap.env` / `amap-*.json` / 忽略证据截图，仓库只保留环境变量名与占位说明；不在此贴出明文。

**验证范围**：已在高德控制台对象列表/表单确认创建成功并记录 SHA1、包名与平台。未调用 Web 服务 API、未构建/安装 APK、未验证 Android SDK 底图或定位，因此只记“Key 已创建、配置已绑定”，不宣称地图链路通过。

**下一步**：D1 把 Android Key 以本地忽略配置注入 HBuilderX，检查证书/包名/模块与真机地图表现；后端实现时用环境变量测试 regeo 成功与降级。

## E-010 | 2026-12-23 上午 | D2 数据库与接口 | 冻结五表 DDL 与 14 REST+1 只读看板契约

**目标**：让数据库设计、E-R 图、接口清单和未来代码能逐项对照，不复用早期草稿不一致的字段。

**实际执行/产物**：

- `docs/database/schema.sql`（6,675 字节，SHA-256 `44f96eafe00b55c914bac7858278ae4db11cf1b591d0b78e1ee92dd640103cf5`）：MySQL 8.4 InnoDB/utf8mb4，`user`、`spot`、`cat`、`cat_photo`、`feeding_log` 五表；明确主键、唯一键、外键与 ON DELETE 规则、CHECK 枚举/数值范围、必要索引；`password_hash` 而非明文密码，`cover_path` 与附加相册分离。
- `docs/接口清单.md`（35,822 字节，SHA-256 `e7d8e1f0f30aff813e5a18a1749ba170755c9bb581eaf9b7916e7cf7804f4a1a`）：统一三字段响应/错误码/认证/分页/时间格式，14 条 `/api/**` REST 与 `GET /dashboard/cats` Thymeleaf 只读页；逐接口约定角色/归属、输入校验、成功与错误响应。共 15 个 JSON 示例代码块，最终脚本逐一 `json.loads` 通过。
- `docs/diagrams/ER图.png/.svg/.dot`：五实体表格式 ER 与关系，图例已移入正文避免图边界裁切；字段、类型、约束与 schema/文档 §8 静态核对一致。

**边界**：DDL 仅设计/静态核对，未在 MySQL 8.4 实例执行，也未与实际后端实体运行 `ddl-auto=validate`；接口为冻结前草案样例，需教师确认后编码；JSON 仅检查语法，未发真实请求。

## E-011 | 2026-12-23 上午 | D2 需求与设计文档 | 完成需求分析、架构/流程/时序/E-R 配图及 DOCX 格式审查

**目标**：交付编码前需求设计，需求描述不少于 2,000 字；格式参考 `D:\智能监护终端\es32-s3\docs\设计文档.docx` 的封面/标题层级/正文/表格组织，并包含 E-R 图、数据库设计、系统架构图等。

**实际执行/产物**：

- `docs/需求分析与系统设计文档.docx`（3,274,879 字节，SHA-256 `4b55353e18acc1b62ec2bf37fc7a3854e6f90015d7be28c5f5e0f3abeec65d07`）：封面、摘要、目录、14 章、附录需求追踪矩阵；22 张表、6 幅内嵌图；264 段（252 非空）、无宏。包含项目背景/定位/范围、干系人与角色、场景/用例、F01–F10 逐项需求与异常、业务规则、非功能、五类设计图、五表字段字典、接口契约、安全隐私、原型规范、验收、降级声明、配置/修订记录。
- `docs/diagrams/`：系统总体架构图、功能架构图、业务流程图、请求生命周期时序图、ER 图；PNG 用 Graphviz/Viz.js 实际渲染并查看；其中前四类架构/功能/流程/ER 同时有 `.dot`/`.svg` 图源，时序图为 PNG。查看后修正图例裁切、节点文字溢出、同层横向过宽与箭头穿越标题等问题。
- `docs/原型/`：7 个可点击 HTML 与 PNG：`F01-登录`、`F02-图鉴`、`F03-观猫地图`、`F04-猫咪详情`、`F05-新建编辑`、`F06-我的`、`F10-数据看板`，加 `总览.png/.html`、`README.md`。编号按 PLAN 的 F01–F10 统一（F04/F07 共用表单、F05/F06 共用地图、F03 详情内嵌 F08 入口）。逐张查看后用无头 Edge 重渲染，修掉详情/表单底部操作区与地图卡片被裁切、总览说明重叠等版式问题。原型仅需求评审静态示意，地图为 CSS 示意/emoji 猫，非 SDK/接口/App 实机证据。
- **DOCX 实测验收**：需求章节 2–4 共 6,425 汉字（含标点/拉丁的非空白字符 9,692，已超过 2,000 字）；F01–F10 功能叙述 3,350 汉字。用 `python-docx` 读取与 LibreOffice `document_convert` 转 PDF，44 页；用 Poppler 渲染逐页查看封面/摘要/目录/正文/图表/附录，修复首版封面后空白页、目录溢出和图片大片留白。最终 `docs/需求分析与系统设计文档.pdf`（44 页，3,198,114 字节，SHA-256 `67b3cd97257e37555aaa789da7f44ba49bd95782642fc61f0ee0720884f37f56`）作为同内容便携预览，DOCX 为编辑源；渲染时字体提示替代不改变中文可读性，最终版式已目视核对。

**结论**：设计文档与可检查设计物已形成。无任何后端、App、数据库脚本或真实高德请求的运行结果；不把本阶段设计验收写成代码/接口验收。

## E-012 | 2026-12-23 上午 | D2 托管准备 | 根目录说明、忽略规则与文档状态收尾

**目标**：让接手者能打开并理解交付物，保证真实密钥与工作草稿不进入 Git，准备首次提交与推送。

**实际执行**：新增根 `README.md`（看板入口、设计基线、交付物/配置/边界）与根 `.gitignore`（忽略 `.local-secrets/`、真实 Key/证书/环境文件、构建产物与编辑器缓存）；把分析时位于根的三份任务书/参考抽取文本移入忽略目录 `.local-secrets/refs/`，不提交受版权保护的原参考文档；`Agent.md` 重写为 v1.1 交接状态，`TODO.md` 顶部声明 v1.1 完成项与旧清单历史地位；修正文档链接为实际 `docs/database/schema.sql`。

**下一步**：初始化 Git、核对跟踪清单并扫描真实 Key/口令未入库，提交并推送至 `origin/main`，随后以 `git ls-remote`、最终提交/提交清单与公开远端只读响应复核。

## E-013 | 2026-12-23 上午 | D2 首次托管 | 设计基线已提交并推送 GitHub，公开远端与本地树一致

**实际执行**：

1. 在 `D:\miaoji` 执行 `git init -b main`、`git add -A`；提交前对全部候选文件扫描实际本地 AMap Key 值（从忽略配置读取，仅报告匹配数）及明显口令赋值模式；对 DOCX XML 与 PDF 文本一并检索，结果 **52 个候选文件、3 个本地敏感值参与比对、泄露 0、可疑赋值 0**。确认 `.local-secrets/amap.env` 被 `.gitignore:2` 忽略，根快照/参考抽取文本已移入忽略目录。
2. 首次设计基线提交：`638948556a16f33cd9cb3aeb9e4e0f35db776886`（`docs: freeze D2 requirements and system design baseline`，52 files，含根文档、五表 schema、设计文档 DOCX/PDF、五类图、七页原型与原型总览、现有 uni-app 骨架）。
3. `origin` = `https://github.com/qi-qi-qi-web/miaoji.git`，`git push -u origin main` 成功（new branch `main -> main`）。本机默认 schannel/OpenSSL 校验与凭据助手受环境证书/管道限制，实际使用系统已保存的 GitHub 凭据与 Git 单次传输参数完成；不把任何凭据写入仓库/命令产物。不记录或粘贴访问令牌。
4. 复核：`git ls-remote origin refs/heads/main` 返回 `638948556a16f33cd9cb3aeb9e4e0f35db776886`，与本地 `HEAD` 相等；另从公开 HTTPS 远端浅克隆到忽略验证目录 `.local-secrets/verify-clone-6389485`，远端克隆 HEAD 同上、树哈希 `06a0205f93ef008e2ac866aa4bca07caee5a5fe9` 与本地相等，远端跟踪 **52** 文件、README 首行正确、无 `.local-secrets`/Key/证书路径。

**结论**：D2 需求与设计交付物已实际推送并可公开取得；项目仍处于设计阶段，尚未编码或运行验证。后续修正/交接记录作为后续提交推送，最终 `origin/main` 以仓库当前提交为准。

## E-014 | 2026-12-23 上午 | D2 高德指纹补全 | Android Key 追加绑定调试版 SHA1，回读确认三项绑定值持久化

**目标**：创建调试签名时只绑定了发布版指纹；为使后续开发用 debug 包也能通过高德 Android SDK 的包名/签名校验，补录本机调试证书 SHA1（不改变包名，也不冒用发布证书）。

- 调试证书来自本机标准 Android Debug 证书，其公开 SHA1 为 `F3:E2:2B:46:C9:F7:58:B8:3B:90:D2:AB:97:75:03:E0:BA:3A:8E:C6`；不是签名私钥，也不代表高德 Key 可公开。
- 在高德控制台应用 `miaoji` → Key `miaoji-android` → 设置，填写“调试版安全码SHA1”；提交时按控制台提示确认“修改可能影响已绑定应用”，随后重新打开设置，**发布版 SHA1、调试版 SHA1 与 `PackageName = com.qiqiqi.miaoji` 三项均仍显示，保存成功**。验证截图保存在被忽略的 `.local-secrets/evidence/amap-android-bindings-verified.png`，本地密封台账 `amap-android.json` 追加 `debugSha1` 与核对标记；仓库/文档不写真实 Key。
- `README.md` 配置状态、`PLAN.md` §0.1/§1.1/D1 清单同步为发布+调试均绑定。验证范围仅为控制台绑定持久化；SDK 底图、定位与真正 APK 的签名校验须在后续编码/真机阶段实测。

---

## E-015 | 2026-12-23 傍晚 | D3 结构准备 | 仅建立后端/App 占位与最小 Maven 依赖，不实现业务、不操作数据库、不启动设备

**目标（用户最新指令）**：现在只搭项目结构和对应文件、导入 Maven 依赖；以文件名占位，暂不实现具体编码。数据库由用户自行建立并连接，不得开发方操作；不要启动 MuMu，以后优先真机；尽量沿用本机 `D:\WEB2\spring-mvc-pratice\pom.xml` 的 Maven 组件，非必要不加新包。

**实际执行与产出**：

1. 读取参考 pom：parent `spring-boot-starter-parent:4.1.1`、`java.version=17`，直接依赖为 `spring-boot-starter-webmvc`、`spring-boot-starter-thymeleaf`、`spring-boot-starter-data-jpa`、`mysql-connector-j`、测试作用域 `spring-boot-starter-test`。新建 `backend/pom.xml`，仅改本项目坐标/描述并显式设源码编码 UTF-8，保留上述五项与 `spring-boot-maven-plugin`；没有新增校验、Security、Lombok、MyBatis 等依赖。用户最新指定覆盖 D2 文档的 4.0.8 记载，以 4.1.1 为后续编码口径；本节不改写历史设计交付记录。
2. 新建 `backend/src/main/java/edu/nxu/miaoji/` 分层占位：入口 1、controller 7、service 6、repository 5、entity 5、dto 12、common 5、config 4，共 45 个主文件；测试占位 1 个；`application-example.properties` 与 `templates/dashboard/cats.html` 仅注释。全部 Java 无类型/成员/注解/Bean，只有 `package` 与 TODO，资源不含真实配置或模板实现。
3. 在现有 HBuilderX `miaoji/` 中新增页面占位 5（map/mine/login/cat.detail/cat.edit）、组件占位 3（cat-card/state-view/feeding-sheet）、API 占位 5（auth/cats/spots/map/feeding）、工具占位 3（config/request/format），共 16 个，仅注释。保留原默认 `App.vue`、`main.js`、`pages/index/index.vue`、`pages.json` 与 `manifest.json` 不动；不新增前端依赖、不写页面脚本/样式。
4. `backend/README.md` 记目录职责与边界；根 `.gitignore` 追加 `application-local.properties`、`backend/src/main/resources/application.properties` 与被 Word 打开的 `~$*` 锁文件规则。`README.md`、`PLAN.md`、`TODO.md`、`Agent.md` 仅同步当前阶段、版本覆盖、真机优先/禁自行 DB 与占位事实，历史设计章节不重写。

**实际验证（2026-12-23 18:03 左右，JDK17.0.1、Maven3.9.12，仅本机离线）**：

- 设置 `JAVA_HOME=C:\Program Files\Java\jdk-17.0.1` 后运行 `mvn.cmd -B -ntp -o -DskipTests test-compile`：`Compiling 45 source files`、`Compiling 1 source file`、`BUILD SUCCESS`，总耗时 16.535 s；`target/classes` 与 `target/test-classes` 的 `.class` 总数 **0**，说明只是可解析的空占位，没有生成可运行组件。
- 运行 `mvn.cmd -B -ntp -o dependency:tree`：`BUILD SUCCESS`；解析到 Boot 4.1.1 的 WebMVC/Tymeleaf/JPA/Test、Spring 7.0.9、Tomcat 11.0.24、Hibernate 7.4.5.Final、Thymeleaf 3.1.5.RELEASE、MySQL Connector/J 9.7.0 等传递依赖（版本由 Boot parent 管理）；XML 对比参考 pom 的五项直接依赖 groupId/artifactId/scope 完全一致。该命令仅解析本机已有缓存，不是联网部署或运行验证。
- 扫描新增文件：66 个新增文件中 64 个为占位（46 Java + 8 Vue + 8 JS + 2 resources），其余为 `pom.xml`、`backend/README.md`；新增 Vue/JS 全为注释，新增 Java 除 `package` 外全为注释。临时 Maven 日志与 `target/` 位于忽略区，不入库。

**明确未做**：未编写任何业务逻辑、接口函数、类型、映射或路由；未启动 Spring Boot（无 main/无业务 Bean）、未运行 App/HBuilderX、未启动 MuMu 或真机；未连接网络数据库、未建库/建表/导入种子、未执行 SQL 或访问 `schema.sql` 的真实数据库；未新增或修改任何数据库对象。真实高德 Key/签名仍只在忽略区，未进入本次新增文件或日志。

**结论/下一步**：工程结构与依赖声明已就绪，功能性实现仍全部待办。等用户下一步明确编码范围后再分层实现；数据库由用户建立并连接，调试优先真机，必要时新增包先说明理由。

---

## E-016 | 2026-12-23 晚 | D3 配置实现 | Spring Boot 入口、认证拦截、上传静态映射与数据库启动验证通过

**目标与边界**：用户告知「数据库已连接，现在实现Spring Boot配置」。在用户已提供的本地 `miaoji` 库上实现真实可启动的 Boot 配置；不自行建库/建表/导种子/执行 DDL/DML，不改变表结构，不改为 `ddl-auto=update`，不新增 Maven 依赖，不启动 MuMu/App。

**实际实现**：

1. `MiaojiApplication` 声明 `@SpringBootApplication` 并调用 `SpringApplication.run`；`config/JacksonTimeConfig` 用 Boot 4 的 `JsonMapperBuilderCustomizer` 注册 Jackson 3 的 `LocalDateTimeSerializer/Deserializer`，统一 `yyyy-MM-dd HH:mm:ss`、`Asia/Shanghai`；`config/StaticResourceConfig` 将 `miaoji.upload-dir` 只读映射到 `/uploads/**`，规范化绝对目录、缓存 1 小时 private、不使用目录列表。
2. `service/AuthTokenStore` 新增：`SecureRandom` 32 字节、Base64URL 无填充、进程内 `ConcurrentHashMap<String,Long>`，支持同用户多 token、按 token 查 userId 和撤销当前 token；`config/AuthInterceptor` 校验 `Authorization: Bearer <token>`（scheme 不区分大小写），成功写 request attribute `userId`，失败 HTTP 200 + `{"code":401,"message":"未登录或登录已失效","data":null}`；`config/WebConfig` 注册 `/api/**` 并排除 `/api/auth/login`。未加宽松 CORS。
3. 本机 `application.properties`（忽略、不入库）备份后更新为 `miaoji` 驱动连接、`port=8080`、UTF-8、`ddl-auto=validate`、`open-in-view=false`、`show-sql=false`、multipart 单文件 5MB/请求 20MB、Jackson 时间/时区/未知字段拒绝、`miaoji.upload-dir`；保留用户提供的本机账号口令，仅记录在本机、不输出到文档。新增跟踪模板 `application-example.properties`（只含 `MIAOJI_DB_*` / `MIAOJI_UPLOAD_DIR` 等变量占位），`.gitignore` 追加 `backend/uploads/`。
4. 重写 `backend/README.md` 为真实启动/配置/实现范围；同步 `README.md`、`PLAN.md`、`TODO.md`、`Agent.md` 当前状态。未实现 `AuthController/AuthService`，因此登录换 token 与业务 API 仍待办；其余分层、看板、App 占位未动。

**验证证据（2026-12-23 18:32–18:36，Asia/Shanghai）**：

- 测试：在 `backend/` 设置 `JAVA_HOME=C:\Program Files\Java\jdk-17.0.1` 后运行 `mvn.cmd -o -q test` 成功；surefire 报告 `AuthInterceptorTest` 3、`JacksonTimeConfigTest` 1、`StaticResourceConfigTest` 1、`MiaojiApplicationTests` 1，共 **6/6 通过**。首次测试暴露 `setContentType` 实际值为 `application/json;charset=UTF-8`，已把断言改为兼容 `application/json` 类型并复测通过。
- 环境排障：首次 `mvn -o test` 报 `maven-surefire-plugin:3.5.6 ... has not been downloaded`；联网解析时沙箱对工作区外本地仓库 `D:\IDEA\mvnrep` 报 `AccessDeniedException`；经允许访问本地仓库后插件解析成功。随后 `package` 首次也缺 `maven-jar-plugin:3.5.1`，联网解析后产出 `target/miaoji-backend-0.0.1-SNAPSHOT.jar`（54,033,333 字节）。这些是本地 Maven 缓存问题，不改项目依赖。
- 真启动：以 JDK17 在 `D:\miaoji\backend` 运行打包 JAR。日志：Boot v4.1.1、Tomcat initialized with port 8080、HikariPool-1 Added connection、Hibernate processing、EntityManagerFactory initialized、Tomcat started on port 8080、`Started MiaojiApplication in 7.584 seconds`；未报数据源或 validate 错误。临时进程已终止，随后端口 8080 无监听。
- HTTP 探针（`127.0.0.1:8080`，证据 `.local-secrets/previews/spring-boot-config-http-smoke.txt`）：放一个 Pillow 生成的 16×16 PNG 在忽略目录 `backend/uploads/cats/config-smoke.png`，`GET /uploads/cats/config-smoke.png` → **200**、92 字节、`image/png`、`Cache-Control: max-age=3600, private`；`GET /uploads/` 与 `/uploads/cats/missing.png` → **404**；`GET /api/ping`、`GET /api/cats`（无效 Bearer）、`OPTIONS /api/cats` → **200**、`application/json;charset=UTF-8`、code **401** 固定 JSON；均无 `Access-Control-Allow-Origin`。`GET`/`POST /api/auth/login` 此时因 Controller 尚未实现返回 Boot 默认 404，未冒充统一异常完成；也没有真实有效 token 可换取。

**结论**：基础配置层已真实实现、可启动、可连用户数据库，单元与 HTTP 验证通过；仅证明本轮配置与拦截行为，不代表任何业务接口、统一异常、App、地图或数据库表已实现/通过。未执行任何 SQL 写入或 DDL。

**下一步**：继续实现统一 `Result`/异常、登录换 token、五实体与 Repository/Service/Controller、文件上传与真实业务 API 测试；后续再联调 App 与高德。

---

## E-017 | 2026-12-23 晚 | D5 前端原型骨架 | 六页、三 Tab、easycom 组件与可持久化本地演示数据完成，H5 编译与 390×844 烟测通过

**目标**：用户指示「现在可以开始分模块编码了，首先实现前端的原型骨架」。本轮先把 `miaoji/` 从注释占位做成可点击、可重复演示的前端原型；不提前声称真实登录、后端业务接口、高德 SDK 底图/定位、相册/相机或真机运行已验收。

**实际实现/产物**：

1. `miaoji/pages.json` 配六个页面；`pages/login/login` 为入口，`pages/index/index`、`pages/map/map`、`pages/mine/mine` 为底部固定 Tab，`pages/cat/detail` 为详情、`pages/cat/edit` 为新建/编辑共用表单。`App.vue` 与公共样式统一暖米色/珊瑚橙/墨绿、页面安全区和 `page-with-tab` 留白。新增 `components/app-tabbar/app-tabbar.vue` 自绘 TabBar，以 `getCurrentPages()` 的当前路由标记当前项并用 `reLaunch` 切 Tab。
2. `components/cat-card/cat-card.vue` 与 `state-view/state-view.vue` 实现 easycom 的 props 输入、`$emit('select')`/`$emit('retry')` 事件；`feeding-sheet/feeding-sheet.vue` 是详情底部附属投喂表单，可关闭、前端校验、提交并刷新记录。首页用 `state-view` 展示加载/空/错误重试；卡片数据不是静态写死。
3. 六页真实可交互：登录页演示账号校验与 token 存储；图鉴页有搜索/状态筛选/排序、每页四条的“看下一页”、空态/错误态、新建与进入详情；详情页有封面/相册占位、属性/故事/观猫点/最近投喂、收藏、本人档案编辑删除入口，普通用户仅读可投喂；表单页复用于新建/编辑，校验名字/毛色/性别/必填项并维护封面与相册顺序；地图页为**CSS 示意底图**与公开点位、点位卡片、猫卡，点击“定位并排序”走模拟定位后按其距离排序；我的页显示档案、投喂、本地收藏与退出登录。
4. `miaoji/mock/index.js` 是本地演示数据层：同源 6 只原创示意猫、4 个公开观猫点、一个演示账号 `qiqi / demo123`、相册及投喂记录；保存到带版本号的本地存储。图鉴分页/筛选、详情、新建/编辑、删除、归属校验、在校才能投喂、投喂倒序、收藏去重、搜索历史上限、模拟定位排序等服务流程都在本地可重复执行。`api/auth|cats|feeding|map|spots.js` 在 `utils/config.js` 的 `USE_MOCK` 分支调用它；默认 `USE_MOCK = true`，演示密码仅用于本地 mock，不是后端正式凭据，也不写入高德 Key。`utils/request.js` 保留统一请求封装；`utils/format.js` 提供日期、距离、统计、视觉占位与坐标范围辅助。真实后端接口、相册相机、高德 Android/Web Key 均未在本轮接入或验证。

**验证证据（真实运行，不只静态浏览）**：

- 静态编译校验：用 HBuilderX 随附 Vue `compiler-sfc` 解析全部 11 个 `.vue` 与 11 个 JS 模块（含语法检查），失败 0；模板标签、Options API 结构和 easycom 路径检查通过。
- 模拟数据层运行时：Node esbuild 打包真实 `mock/api/format/request` 模块后 `node` 执行，20/20 通过；覆盖登录成功/失败、分页与筛选、点位统计、详情/相册/最近投喂、新建/编辑/删除、归属 403、投喂 409/400/404、级联删除、收藏/历史、附近排序、退出与数据重置。结果 `RUNTIME_TEST_SUMMARY {"passed":20,"failed":0,"total":20}`。其余脚本、完整日志位于被忽略的 `.local-secrets/build/`。
- 真正 uni-app H5 构建：使用 HBuilderX 自带 Vite 插件（`HX_APP_ROOT=D:\HBuilderX`）在临时副本离线构建，63 modules transformed，退出 0，输出六页异步 chunk、公共组件与样式；这证明 uni-app 编译链能产出可运行 H5，不等同于 APK/真机或后端联调证据。临时构建副本后来删除，构建产物保留在忽略目录 `.local-secrets/h5-dist/`。
- 真实浏览器烟测：用临时无头 Edge 配合 CDP 将视口设为 390×844（Windows 无头窗口最小宽度 500 会裁切 CLI 截图，所以采用设备指标模拟），打开打包后的页面；从登录页实际输入并点击，真实 hash 路由进入图鉴（4 张首屏卡、找到 6 只、token 已存储），点击首卡进入 `detail?id=101`，返回后通过底部 Tab 到地图与我的，均出现对应内容。最终 `CDP_SMOKE_SUMMARY {"passed":5,"exceptions":0,"consoleErrors":0}`。真实 H5 截图留在忽略目录 `.local-secrets/previews/h5-*-cdp.png`。临时静态服务器、无头浏览器和构建副本均已清理。

**边界与下一步**：本轮只是前端原型骨架，可演示数据是本地 mock，地图是 CSS 示意，不显示真实高德底图或实时定位，也没有真实上传/设备权限证据；未完成 HBuilderX 真机预览、HTTP 连接自建 Boot、真实高德 SDK、云打包 APK。下一步待前端骨架确认后再逐模块接真实后端与真机；不得把本页中的演示记录当作 MySQL 查询或接口验收结果。

---

## E-018 | 2026-12-23 晚 | D5 前端界面清爽化 | 精简页面说明和重复信息，保留校验、权限、降级与原型边界，重新构建并做真实浏览器回归

**目标**：用户要求「优化前端页面，减少页面中的“碎碎念”，使界面更加清爽」。本轮仅优化已实现 Mock 原型的文案、信息层级与视觉噪声，不改接口数据契约、Mock 行为、页面路由或真机/后端验收边界。

**实际修改**（`miaoji/` 下 10 个前端文件，新增 118 行、删除 246 行，净减 128 行）：

- 登录页去掉表单内说明和底部多行框架声明，仅保留短品牌标语与演示账号提示；图鉴页卡片只保留名字、毛色、公开去处与状态标签，去掉重复的性别小字、亲人性重复文案和部分说明性副标题；我的页去掉个人简介/本地收藏说明及多余尺寸文案。
- 详情页去掉副标题、封面/相册/投喂区的冗余解释与原型脚注，缩短空态、按钮、提示与成功/失败消息；故事卡仅保留一段关系备注，不再在姓名行重复展示。
- 新建/编辑页移除整张“前端校验”说明卡、长篇图片、亲人性、观猫点说明、模式标签和底部原型脚注；保留必填星号、图片数量上限、真实校验错误、删除二次确认与恢复入口。
- 地图页仅保留短提示、示意底图、点位卡、定位按钮与点位关联猫；删除重复的操作说明与底部开发脚注，保留“示意底图 / 公开点位非实时位置”的边界声明。
- 投喂 Sheet、StateView 与猫卡组件同步缩短空态、按钮、校验错误、上传提示和占位文案；删除未再使用的样试点。所有功能逻辑与 `api/mock/utils` 文件未改。

**验证证据**：

- 静态一致性：`validate_frontend_skeleton.cjs` 对最终源码通过；`VALIDATION_SUMMARY {"counts":{"vue":11,"js":25,"styles":11,"templates":10},"failures":0}`。
- Mock/API 运行时：用 HBuilderX 随附 esbuild 重新打包真实 `mock/api/format/request` 模块并由 Node 执行，20/20 通过：`RUNTIME_TEST_SUMMARY {"passed":20,"failed":0,"total":20}`。
- 真正 uni-app H5 构建：在隔离副本中用 HBuilderX 自带 `uni.js build -p h5` 重新编译最终源码成功（25 个构建文件，约 1.0 MB）；临时副本 `h5-build-tmp/`、旧构建产物与专用浏览器 profile 在验证后清理，构建输出仅留忽略区。
- 真实浏览器回归：临时无头 Edge 以 390×844 设备指标打开重新编译的最终 H5。原 5 项烟测全部通过（登录→图鉴→详情→地图→我的，`CDP_SMOKE_SUMMARY {"passed":5,"exceptions":0,"consoleErrors":0}`）；补充检查详情页不再有重复关系备注，编辑页（已有档案回填）与投喂 Sheet 均可正常渲染并打开，390px 视口 `scrollWidth=390` 无横向溢出，异常/控制台错误均为 0。截图在忽略区 `.local-secrets/previews/h5-*-cdp.png`，未作为正式真机或接口验收证据。
- 过程排障：首次重编译后的详情截图仍出现旧的关系备注，是复用了测试浏览器缓存；仅重启本轮专用临时 Edge 并清空其 profile 后重新烟测，确认最终构建已移除重复行。该问题不涉及业务代码或契约变更。

**边界与下一步**：本轮只是 Mock 原型的界面与文案清爽化，仍不包含真实 API 联调、真实高德 SDK 底图/定位、真机设备能力或 APK；后端业务接口、真实上传与真机验收继续按 TODO 分模块推进。

---

## E-019 | 2026-12-24 上午 | D3/D4/D6 后端真实业务实现 | 五实体/仓储、认证、档案/投喂/点位/上传/只读看板代码落地；实机只读冒烟与单元测试通过，授权写链路待库内数据

**目标（对应 TODO ID）**：用户指示「按 todo 进入下一阶段」。按 TODO §2 推进后端真实业务与接口：D3-03～09、D4-01～09/12/13、D6-08/09 的实现、单元测试与当前数据边界内可执行的验证。保持既有约束：数据库由用户准备，本轮不建库/建表/导种子/写数据，不改表结构；前端仍默认 Mock，不冒充联调或真机验收。

**实际修改**：
- 持久层：完成 `User/Cat/CatPhoto/Spot/FeedingLog` 实体关联和 `CatEnums`（4 枚举中文 label）；完成 5 个 Repository（含派生查询、条件分页）。实机 `ddl-auto=validate` 发现 MySQL JDBC 对 `TINYINT(1)` 报告为 BIT，与初始 Integer 映射不兼容；仅将 `Cat.sterilized`、`Spot.publicVisible` 改为 Boolean，DTO 仍按契约返回 0/1，未改数据库表或数据。
- 业务层与接口：完成 `Result/PageResult/ErrorCode/BusinessException/GlobalExceptionHandler`、PBKDF2 认证与退出、档案筛选分页/详情/创建/本人更新删除、归属校验、公开点位、Haversine 附近点、投喂新增与分页、图片上传白名单与魔数校验、高德 regeo 3 秒总超时与降级。Controller 对应 API-01～14 与 `/dashboard/cats`；`dashboard/cats.html` 为只读 Thymeleaf 列表/筛选/计数/分页/空态，无写入入口。

**实际输出/证据**：
- `mvn test`：20 项通过，0 failures/errors/skipped（原 6 项 + 新增 AuthService 2、CatService 6、FeedingLogService 4、FileStorageService 2）；覆盖 PBKDF2 正反例、归属 403/404、字段与路径校验、在校投喂限制及未来时间、上传重命名/魔数/大小/类型。新增 `src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker` 使用 subclass mock maker，规避本机 Mockito inline agent 自附加失败；未新增 Maven 依赖。
- 打包后的 JAR 在临时 18080 启动，Hikari 连接真实 `miaoji` 库且 JPA validate 成功；只读核对五表当前均无数据，未执行 DDL/DML。`api_smoke_18080.mjs` 实测 16/16 通过：未登录接口（含正常 multipart 上传）为 HTTP200+code401；缺字段/畸形 JSON 为 code400、错误方法 405、空库登录不成功为统一 401；只读看板可无 token 访问，空态/转义/非法分页容错通过。
- 真实 AMap 适配器探针（忽略目录，Key 从本机环境读取且不回显）：有效 Key 对校区附近坐标 regeo 返回非空地址，耗时 592ms；无效 Key 返回空并耗时 198ms，满足失败不阻塞的降级设计。超时/断网/总 3 秒上限未以故障注入单独实测；真实业务授权成功链路、写库、数据行渲染/分页因库空且本轮不写库，尚未做端到端验收。
- 看板空态截图：`.local-secrets/previews/backend-dashboard-empty.png`（忽略）；未将临时测试进程或测试上传文件纳入提交。完整日志/临时探针仅在忽略区。

**问题与排障**：首次 JAR 启动因 bit/integer schema 校验失败，按实际 JDBC 类型修正实体后启动成功且 20 项单测通过。未登录且没有 multipart 的探针请求先触发 415 内容协商；改用正常 multipart 文件请求后确认由认证拦截返回 code401，符合真实请求路径。

**结论与下一步**：后端真实业务代码与可独立验证的证据已交付；空库下无法验证的授权 CRUD、真实投喂落库、公开点位/高德经 Controller 的完整返回以及有数据看板仍标 `[~]`。需用户准备与设计一致的测试数据/账号（或授权测试方案）后再做 Apifox/Postman 逐接口验收、更新任务书交付截图与联调；不把本轮单测/401探针写成完整端到端通过。

---

## 2. 后续记录模板（D1–D7 每完成一段复制填写）

```
## E-xxx | YYYY-MM-DD 上午/下午 | Dx 阶段 | 一句话结果

**目标（对应 TODO ID）**：Dx-xx

**实际执行**：
1. 命令/操作（精确到命令或页面路径）：
2. 预期：

**实际输出/证据**：
- 证据文件：`10-自查表与排查记录/...`（截图/日志/JSON/命令输出）
- 关键原文：
  - Boot 日志/异常：
  - HTTP 状态/响应：
  - 页面截图看到：

**问题与排障**：
- 现象 / 报错原文：
- 原因假设 → 验证动作 → 结果：
- 最终解法（或仍阻塞、已向谁报告）：

**决策/变更**：改了什么文档/表/接口，为何；是否写 PRD 降级声明；是否需重新教师确认

**结论**：本任务是否真的完成？还差什么？

**下一步**：Dx-yy ……
```

---

## 3. 证据索引（随开发补充）

| 证据 ID | 内容 | 文件/截图 | 状态 |
|---|---|---|---|
| EV-001 | 任务书原文与口径 | 飞书在线文档（链接见 E-001）；未复制入仓库 | 已读，2026-12-16 |
| EV-002 | 北大猫协公开资料 | 见 E-004 链接；仅桌面检索 | 已参考，未实测小程序 |
| EV-003 | uni-app/高德官方文档要点 | 见 E-005 链接 | 已读，未实测 |
| EV-004 | PLAN/TODO/DEVLOG/Agent 四份规划文档 | 工作区根目录同名文件 | 规划文档，已生成 |
| EV-005 | 任务书复盘后的 PLAN v1.1 | `PLAN.md`；DEVLOG E-008 | 已完成，待教师确认契约 |
| EV-006 | 发布签名证书身份、高德 Android/Web Key 创建证据 | `.local-secrets/signing/`、`.local-secrets/evidence/`（忽略，不粘贴真实 Key） | 已创建/绑定；运行链路未测 |
| EV-007 | 五表 DDL 与接口契约 | `docs/database/schema.sql`、`docs/接口清单.md`；E-010 | 静态设计；JSON 样例语法校验通过；未跑 DB/API |
| EV-008 | 需求分析与系统设计 DOCX、PDF、五类设计图 | `docs/需求分析与系统设计文档.*`、`docs/diagrams/`；E-011 | 已完成并审查；非运行证据 |
| EV-009 | 7 页可点击 HTML/PNG 原型与总览 | `docs/原型/`；E-011 | 评审静态原型；非 App 截图 |
| EV-010 | Git 首次提交/远端核对 | E-013；设计提交 `6389485`；回读远端树哈希与本地一致 | 已推送验证；后续文档提交以 `origin/main` 为准 |
| EV-011 | D3 结构占位、参考 pom 依赖与离线编译验证 | `backend/`、`miaoji/` 新增占位；DEVLOG E-015；Maven 日志仅在忽略区 | 仅依赖解析/结构通过；无实现、无 .class、无 DB/App 运行 |
| EV-012 | D3 Boot 配置实现、单元测试、真启动与 HTTP 探针 | DEVLOG E-016；`backend/src/main/java/.../config`、`service/AuthTokenStore`、`backend/src/test/...`；忽略区 `.local-secrets/previews/spring-boot-config-*.log` 与 `-http-smoke.txt` | 6 测试通过；真 MySQL 启动/静态映射/401 通过；业务 API/App 未实现 |
| EV-013 | D5 前端原型骨架：六页三 Tab、组件、本地 mock 与运行测试 | `miaoji/` 页面/组件/API/mock/utils；DEVLOG E-017；忽略区 `.local-secrets/build/frontend_skeleton_*`、`h5_cdp_smoke_test.mjs` 与 `previews/h5-*-cdp.png` | SFC 静态校验通过；mock 20/20；真实 H5 构建成功；CDP 烟测 5/5；非真机/非真实 API/非高德 SDK 验收 |
| EV-014 | D5 前端界面文案精简与回归 | DEVLOG E-018；`miaoji/` 页面与展示组件；忽略区 `.local-secrets/build/h5_cdp_extra_visual_check.mjs`、`previews/h5-{login,index,detail,map,mine,edit,feeding-sheet}-cdp.png` | 静态校验 0 失败；Mock 20/20；最终 H5 重编译；CDP 5/5 + 编辑/投喂 Sheet 补充检查无异常；仅 Mock 原型 |
| EV-015 | D3/D4/D6 后端业务实现、单测与当前空库边界内冒烟 | DEVLOG E-019；`backend/src/main/java/**`、`backend/src/test/java/**`；忽略区 `.local-secrets/build/api_smoke_18080.mjs`、`.local-secrets/tmp/amap-live-probe.txt`、`.local-secrets/previews/backend-dashboard-empty.png` | 20 项单测通过；JAR 连真实库启动；16 项只读/401/异常/看板冒烟通过；AMap 有效/坏 Key 探针符合降级；写库与有数据验收待完成 |
| — | 环境、连通、接口、截图等 | 待 D1/D3 起补 | 未开始 |

---

## 4. 变更记录（文档/契约）

| 版本/日期 | 变更 | 理由 | 影响文件 |
|---|---|---|---|
| 2026-12-16 v1.0 | 初次创建四份规划文档；项目全名改为《喵籍》——校园流浪猫影像档案与观猫地图；投喂日志由早期主功能降为详情附属；新增 spot/cat_photo/地图接口，高德为特色；对齐任务书 JDK17、纯英文源码路径、Boot 4 web artifact 等口径 | 用户新要求 + 任务书约束 + 桌面调研 | PLAN.md / TODO.md / DEVLOG.md / Agent.md |
| 2026-12-23 v1.1 | 按任务书复盘计划；统一 F 编号、角色、枚举、字段/接口/安全与降级声明；形成需求设计文档、五表 schema、14 REST+1 看板、五类图、七页原型；记录发布 SHA1/包名与高德 Key 配置事实；更新交接状态与托管 | 用户 2026-12-23 要求：编码前完成需求分析及设计，补齐未覆盖计划，配置高德 API 并托管 | PLAN.md / TODO.md / DEVLOG.md / Agent.md / README.md /.gitignore / docs/** |
| 2026-12-23 v1.2 | 当前阶段改为 D3 仅结构占位；记 Boot 4.1.1 覆盖 4.0.8、沿用参考五依赖；明确不自行 DB、不启动 MuMu、优先真机；记录 66 新增文件与离线依赖/编译验证 | 用户 2026-12-23 晚：只搭结构/占位/导入依赖，数据库由用户操作，真机优先，继承本机 pom | PLAN.md / TODO.md / DEVLOG.md / Agent.md / README.md / .gitignore / backend/** / miaoji/** |
| 2026-12-23 v1.3 | D3 进入配置实现：Boot 入口、Jackson 时间、上传只读映射、token 存储/Bearer 拦截已实现并实测；记录 6 项单测、真实启动与 HTTP 结果；业务接口仍未实现 | 用户 18:26 告知数据库已连接并要求实现 Spring Boot 配置 | PLAN.md / TODO.md / DEVLOG.md / Agent.md / README.md / backend/README.md / backend/** / .gitignore |
| 2026-12-23 v1.4 | 前端骨架从占位进入可运行原型：六页、三 Tab、easycom 组件、本地 mock 与交互；记录 SFC 校验、mock 运行时、H5 构建及 CDP 证据与降级边界 | 用户 21:34 指示先分模块实现前端原型骨架 | PLAN.md / TODO.md / DEVLOG.md / Agent.md / README.md / miaoji/** |
| 2026-12-23 v1.5 | D5 原型界面去说明性赘文与重复信息，收紧信息层级和空态/提示，回归最终 H5 构建与浏览器交互；不改变接口、mock 数据或其他范围 | 用户 22:11 要求“优化前端页面，减少不必要的说明性文字，使界面更加清爽” | DEVLOG.md / TODO.md / miaoji/** |
| 2026-12-24 v1.6 | D3/D4/D6 后端业务从占位落地到实现；记录 schema Boolean 修正、20 项单测、真实空库启动、16 项只读冒烟与 AMap 探针；明确写库/授权成功/有数据看板未验收 | 用户“按 todo 进入下一阶段”；数据库为空且既有边界禁止本轮写库/造种子 | DEVLOG.md / TODO.md / PLAN.md / Agent.md / README.md / backend/** |

> 后续若有接口清单/ER 变更：先记录本表，再改文档，再改代码，再做证据重拍；D2 已确认接口若变更须重新请教师确认（任务书要求）。

---

## E-020 · 2026-12-24 · v1.2 紧急协作修订：自主注册、全员编辑留痕与六表数据

- **触发与授权**：用户 12:06 紧急要求“平台允许用户自主注册、观猫点仍由数据库预置；猫咪档案不再仅创建者维护，所有登录同学均可编辑但必须留下编辑记录”，并明确授权修改数据库、注入原始数据。最小改动原则；本文及 PLAN/TODO/Agent/README v1.8 覆盖旧版“五表/14接口/不做注册/仅本人编辑/空库禁写”等历史口径。
- **后端与契约（实际文件）**：新增 `RegisterRequest`、`CatEditHistory`、`CatEditHistoryRepository`、`CatEditHistoryView`；`AuthService.register` 业务校验+PBKDF2 入库并签发 token，`WebConfig` 放行注册；`CatService.update` 不比较 `created_by`，以 token 的 `userId` 作为编辑者，在同一事务中更新档案/相册并追加差异历史；字段无变化也追加“未修改字段”；`delete` 仍仅 `created_by` 并级联 history。`CatController` 增 `GET /api/cats/{id}/edit-history`（倒序分页），`docs/接口清单.md` 同步为 16 REST+1 看板，附 API-15/16 与变更记录。
- **数据库**：`docs/database/schema.sql` 与真实库同步为六表（新增 `cat_edit_history`，FK `cat_id` CASCADE、`editor_id` RESTRICT；`changed_fields` 与 `change_detail` 为实际留痕列）；`docs/database/seed.sql` 与随包种子封面准备三条演示账号、公开观猫点、六只示例猫、相册、投喂及协作历史。按用户授权执行初始化与种子注入，应用保持 `ddl-auto=validate`；不记录真实库口令或账密哈希。
- **验证**：`mvn test` 最终 **24 项全部通过**（新增注册与协作留痕覆盖）；真实 HTTP/MySQL 授权集成脚本 `.local-secrets/build/backend_collab_e2e.mjs` **13/13 PASS**（普通用户注册、另一登录用户编辑授权档案并留痕、无变化留痕、历史倒序、仅建档者删除与级联清理等）；前端静态校验通过，Mock 运行及真实 API H5 注册→建档→另一用户编辑留痕→建档者删回归通过。实际输出日志仅在忽略目录 `.local-secrets/`，不将种子账号之外的测试数据留作正式数据。
- **前端**：`pages/login/login.vue` 登录/自主注册切换；`pages/cat/detail.vue` 所有登录用户显示编辑、展示编辑记录并分页；`pages/cat/edit.vue` 不再限制建档者保存、仅建档者显示删除、保存提示留痕；`api/auth.js` 增注册，`api/cats.js` 增历史查询，`mock/index.js` 同口径；前端骨架源码仍可 H5 回归，不以此充当真机截图。
- **原型与墨刀**：重绘 `docs/原型/` F01登录/新增F01注册、F03详情（编辑记录）、F04-F07新建编辑（协作/建档者删除边界）、共享样式与总览，共 8 个 HTML/PNG、总览 1920×1920；其它画面保持原视觉风格。网页版墨刀 `https://modao.cc/proto/design/pb2my0yxxsz5byzzk` 通过 HTML 转墨刀导入，刷新后实际持久化页面1..8（映射见 `docs/原型/README.md`）。导入是**代码组件**，未宣称原生重排、点击交互已连线或 PNG 已导出；需用户手动按需「转为可编辑元素」/导出。
- **图示与文档**：新增 `docs/diagrams/xml/` 五份可编辑 draw.io XML（ER、总体、功能、业务流程、请求生命周期 v1.2）及说明，lxml 校验 well-formed，**未导出新 PNG**，旧 PNG 保留历史；DOCX 在用户修改版基础上按原模块修订（注册/协作/留痕/新表/权限/测试与追溯），新增图处为占位说明、无新增内嵌图；`docs/需求分析与系统设计文档.pdf` 删除且不导出 PDF；`docs/diagrams/xml/README.md` 已对齐真实六字段。
- **可验证命令与位置（忽略区）**：`.local-secrets/build/backend_collab_e2e.mjs`、`.local-secrets/build/make_drawio_v12.py`、`.local-secrets/build/revise_doc_v12.py`、`.local-secrets/previews/h5-*-cdp.png`、`.local-secrets/evidence/`；墨刀映射与实际导入见原型说明。
- **边界与未完成**：未进行真机 Android SDK/高德底图/定位/相册上传/云打包 APK/录屏；墨刀目前是导入的可查看代码组件而非人工原生组件精排，需手动处理导出；旧 `out/` 与已有未提交配置删除不混入本轮提交。后续验收使用上述真实接口与六表，不再引用空库五表旧限制。

| 日期 | 版本 | 变更/理由 |
|---|---|---|
| 2026-12-24 | 文档/契约 v1.7 | v1.2 紧急修订：账号自主注册、观猫点DB预置、所有登录同学可编辑并强制历史；同步实体/权限/接口/DOCX/原型与XML图源 |

> EV-016：自主注册+协作编辑留痕、六表种子、24项单测、13/13真实授权集成、8屏原型/墨刀导入与修订DOCX；证据为本地忽略日志与源码，待最终Git提交即可交接。

## E-021 · 2026-12-24 晚 · H5 × 真实 Spring Boot/MySQL 联调：受限 CORS 修复与真实浏览器两条链路

- **目标与授权**：用户要求按 TODO 推进下一阶段，优先 H5/uni-app 与真实后端联调，记录真实问题/修复/测试并提交，诚实保留真机等未完成项。全程不在业务源码硬编码临时主机地址；真实联调使用忽略目录 `.local-secrets/h5-real-src` 的隔离副本、`.local-secrets/h5-real-dist` 与 JDK17 构建产物，验证后停止自建测试进程。
- **配置改动**：`miaoji/utils/config.js` 从固定 `USE_MOCK=true`/固定主机改为 `const env = import.meta.env || {}`；`USE_MOCK = env.VITE_USE_MOCK !== 'false'`，未设置时仍离线 Mock；`BASE_URL = env.VITE_BASE_URL || 'http://10.0.2.2:8080'`。使用 HBuilderX `uni.js build -p h5` 注入了 `VITE_USE_MOCK=false` 和本机测试端口，编译产物经核对不再持有旧联调地址。业务源码默认零配置仍可离线演示。
- **真实问题 1（阻断）**：390×844 H5 点击演示账号 qiqi 登录后停留登录页并显示“网络连接失败，请检查后端服务是否可用”。CDP Network 记录浏览器先预检 `OPTIONS http://127.0.0.1:8080/api/auth/login`，HTTP200 却缺少 `Access-Control-Allow-Origin`；后端 `WebConfig` 当时仅排除了登录/注册拦截，没有跨源响应头。原注释/PLAN“不发 H5 请求所以不需要 CORS”只在纯 Android 目标成立，H5 联调需要浏览器策略支持。
- **修复**：`backend/src/main/java/edu/nxu/miaoji/config/WebConfig.java` 增加可配置 `miaoji.cors.allowed-origin-patterns`，默认仅 `http://localhost:*,http://127.0.0.1:*`；仅映射 `/api/**`，允许 GET/POST/PUT/DELETE/OPTIONS 与 Authorization/Content-Type 头，`allowCredentials(false)`、maxAge 3600。没有 `*` 任意来源，没有放开 Cookie/表单 CSRF 范围；真正业务鉴权仍由 `AuthInterceptor` 的 Bearer token 完成。外部联调可显式改配置，不将临时端口写死代码。
- **真实问题 2（测试误导，不是产品缺陷）**：修复并重建后首次烟测仍请求旧的 `http://127.0.0.1:8080/api/auth/login`。原因是 CDP 测试从已经打开的同源同 hash 路径 `#/pages/login/login` 再 `Page.navigate` 没有真正加载新的入口脚本；Network 报出的旧脚本 hash 暴露了残留页面，而非新 CORS 失效。测试改为禁缓存并先 `about:blank` 再导航，重新请求新编译脚本和 `127.0.0.1:18081`。这条排查说明仅看界面/HTTP单测不足，必须核对浏览器实际请求 URL 与编译产物指纹。
- **后端回归**：新增 `backend/src/test/java/edu/nxu/miaoji/config/WebConfigCorsTest.java`：本机 H5 来源可预检 Bearer/JSON API、无关网站来源被拒；首次测试用了旧 Spring API 编译失败后调整到当前 Boot4/Spring7 的 `HttpMethod` 与 `CorsRegistry` 读取方式。`mvn -o test` 最终 **26 项通过**（0 fail/error/skip）：原有24 + CORS 2；`mvn -o -DskipTests package` 重建JAR成功。测试进程用隔离端口18081连接真实六表库 validate 成功；未停止或修改用户原8080进程。
- **真实浏览器回归 A（5/5）**：`.local-secrets/build/h5_real_smoke_test.mjs`（忽略脚本）在 390×844 CDP 真实模式下，后端 `127.0.0.1:18081`，前端静态预览 `127.0.0.1:8766`。通过真实 qiqi/demo123 → `POST /api/auth/login` → 服务端 token（非 mock-token）存储 → 路由图鉴显示6只/4卡；点击首卡真实详情 `id=101` 显示橘子、编辑记录林同学/健康→需观察、照片投喂等；真实公开地图显示点位与在校猫；我的显示真实统计2档案/5投喂等。日志：`PASS 5`、`exceptions:0`、`consoleErrors:0`；证据截图更新在忽略区 `.local-secrets/previews/h5-*-cdp.png`（其中真实运行截图与 Mock 原型风格一致但数据来自 Boot/MySQL）。
- **真实浏览器回归 B（4/4，授权可回滚写库）**：`.local-secrets/build/h5_real_collab_cdp_test.mjs` 在真实 H5 上切到注册，填写昵称小满 / 用户名xiaoman / 密码orange123 / 确认密码，提交后 Boot 创建临时用户 id=8 并签发真实 token，自动路由图鉴。新用户进入非本人创建的橘子#101 可见编辑入口；进入编辑页看不到删除按钮（删除仍仅建档者）；通过表单把性格关键词从“贪吃、慢热、爱贴贴”改为“贪吃、慢热、爱贴贴、亲人”，保存返回详情。真实 DB 回读/API 详情历史从1变2，最新编辑者为小满，第一详情为“性格关键词：「贪吃、慢热、爱贴贴」→「贪吃、慢热、爱贴贴、亲人」”。日志 `PASS 4 exceptions:0 consoleErrors:0`，截图 `h5-register-cdp.png`、`h5-index-cdp.png`、`h5-history-before-cdp.png`、`h5-history-after-edit-cdp.png` 等均在忽略目录。
- **清理与证据边界**：测试后通过忽略的本地 DBA 辅助工具按快照回滚，删除临时用户xiaoman(id8)及其唯一历史行(id9)，恢复 cat#101 的 `personality='贪吃、慢热、爱贴贴'` 与 `updated_at='2026-12-23 09:18:00'`；回读用户恢复为3个种子、历史6行、cat#101其余字段未变。自增序列正常留下空号，不影响数据一致性。E-020 中“真实 API H5 注册→编辑”措辞不准确：当时文件中的 CDP 显示的是 Mock token（mock-token-xiaoman），应归为 Mock 回归；本次 E-021 才是真实服务端 token 及数据库落库证据。Mock 运行/旧原型截图不能充当本次真实联调证据。
- **前端静态检查**：`validate_frontend_skeleton.cjs` 更新为允许 `VITE_USE_MOCK` 环境开关但仍断言未设置默认离线 Mock；`VALIDATION_SUMMARY` 0 failures。
- **原型图片替换（用户回传成品）**：用户已完成新版图示/DOCX/墨刀原型，并回传 `docs/原型/画布 (3)/`。AI 将登录/注册/图鉴/猫咪详情/观猫地图/我的/数据看板共7张有效终稿覆盖旧 PNG（470px手机/1920桌面），按当前文件重新合成 `docs/原型/总览.png`。**用户回传的 `画布 (3)/新建编辑.png` 与 `画布 (3)/猫咪详情.png` 完全相同（SHA-256 278575ad10ba…）且目视为详情，不是编辑表单**；未拿错误详情图冒充 F04，暂保留旧正确编辑表单 PNG，README 明示待用户补发正确导出。源 HTML 保留作为交互参考，不宣称与新图逐像素一致。未改用户已完成的设计图示/DOCX。
- **尚未验证/诚实保留**：真实 H5 的新建档、仅建档者删除、真实 multipart 上传回显、投喂真实 POST落库、退出/过期401清token自动回登录、高德超时/断网故障注入仍未在 H5 全链完成；Android/uni-app 真机或模拟器运行、原生高德 `<map>` SDK/定位权限、相册相机、APK 云打包、录屏与教师最终验收未完成。后端此前授权集成和本次浏览器两条链路不等于全部端到端验收。

| 日期 | 版本 | 变更/理由 |
|---|---|---|
| 2026-12-24 晚 | 联调 v1.9 | H5 真实 API 开关和受限 CORS；26 项单测、真实 H5 5/5 + 协作4/4，临时数据回滚，保留真机与未覆盖 H5 写链路待办 |

> EV-017：真实 H5 跨域问题已定位并修复（本机来源预检通过），真实浏览器已登录读取种子数据并用自主注册新用户完成他人档案协作编辑与历史回读；临时用户/历史/档案字段回滚；仅原型替换7张有效 PNG 并重新合成总览，F04缺用户正确导出。

## E-022 · 2026-12-24 夜 · Android 真机 × HBuilderX × 真实后端可达性首轮基线

- **范围与停止点**：用户先要求利用当前已连接安卓真机推进下一步；取得真机真实 API 5/5 基线后又明确“将工作截止在确认真机、HBuilderX 与网络/后端可达性并进行一次推送”。本轮据此停止在可达性基线，不继续实现原生地图或打包；目标文档与提交同步到该边界。
- **真机与 HBuilderX**：ADB `D:\HBuilderX\plugins\launcher-tools\tools\adbs\adb.exe` 识别设备 serial `5d668f13`，型号 Redmi 23117RK66C（manet），Android 16。通过 CUA 操作 HBuilderX 5.24 的菜单“运行→运行到手机或模拟器→运行到Android App基座”，设备选择窗显示 Redmi 正在 miaoji；选择标准基座 `io.dcloud.HBuilder` 并重新运行。HBuilderX 控制台显示 `项目 miaoji 编译成功`、`ready in 7548ms`、同步手机端程序文件成功、标准基座最新及启动；ADB 截屏 `android-real-launch.png` 为重新构建后的真实登录页。**这是标准 HBuilderX 调试基座，不是独立 APK。**
- **配置与网络**：新增本地忽略配置 `miaoji/.env.local`：`VITE_USE_MOCK=false`、`VITE_BASE_URL=http://127.0.0.1:8080`（不发入仓库）；`adb reverse tcp:8080 tcp:8080` 打通真机回环至电脑用户自启的后端8080。真机调试构建 `unpackage/dist/dev/app-plus/app-service.js` 核对 `define_import_meta_env_default` 实际为 `VITE_USE_MOCK:"false"`、`VITE_BASE_URL:"http://127.0.0.1:8080"`。后端8080不是本轮启动，未停用户进程；未改业务源码或新增原生SDK配置。
- **真机自动化方式与真实问题**：MIUI 禁止 `adb shell input tap/text`（INJECT_EVENTS），改用 Android WebView 调试协议：发现 abstract socket `webview_devtools_remote_41097`，`adb forward tcp:9333` 后经 `/json/list` 与 WebSocket 在真实 WebView 执行点击、输入事件、读取页面与截图。app-plus 路由切页会重建 target（旧 connect 报 not found），脚本改为按 document.title 动态轮询重连；plus 端 token 位于 `plus.storage` 而非 localStorage，清会话用 `plus.storage.clear()+localStorage.clear()+plus.runtime.restart()`；`uni.switchTab` 不适用自定义Tab，改为返回后点击 `.tab-item`（源码最终 reLaunch）。开发脚本在忽略区 `.local-secrets/build/android_real_smoke_test.mjs`，临时调试证据均在忽略区。
- **真机实测（开发构建+真实Boot/MySQL）**：`.local-secrets/android-real-smoke.log` 最终 `ANDROID_SMOKE_SUMMARY {"passed":5,"exceptions":0,"consoleErrors":0}`。逐项：① Android 16 WebView UA（uni-app Html5Plus）真实渲染登录页，412×898 CSS 视口；② 输入演示账号后登录路由到 `pages/index/index`，`plus.storage` token 长度43、非 mock，图鉴真实6只/4卡（橘子、小橘灯、奶盖、煤球，加载更多还有2只）；③ 真机详情显示齐同学建档、林同学“健康→需观察”真实编辑历史、故事、相册、三条投喂；④ 地图 Tab `pages/map/map` 显示真实公开点位“图书馆南门花坛/银杏大道”等与后端返回的2只在校猫；⑤ 我的 Tab `pages/mine/mine` 显示真实齐同学 @qiqi、我的档案2、我的投喂5、本地收藏4及实际记录。证据截图：`.local-secrets/previews/android-login-cdp.png`、`android-index-real-cdp.png`、`android-detail-real-cdp.png`、`android-map-real-cdp.png`、`android-mine-real-cdp.png`。真实来源由引导配置、真实 token 形态、后端/种子数据字段及真实会话共同印证；CDP Network 事件在切页旧 target 销毁后未保留，不宣称记录了独立抓包。
- **明确未做/边界**：本轮未启用高德 Android 原生 `<map>` 或验证 SDK 底图，地图仍是应用内示意底图叠加真实 API 返回的点位/在校猫；未做原生定位、权限拒绝/超时/regeo 降级、相册相机与真实上传、新建/删除/投喂写入表单、401 自动退出、云打包 APK、全新安装、录屏或教师验收。H5/浏览器/mock 截图和上一轮结果不作为真机证据，本轮真机结果也不外推为上述未测链路。

| 日期 | 版本 | 变更/理由 |
|---|---|---|
| 2026-12-24 夜 | 真机可达性 v1.10 | 真机+HBuilderX 标准基座+真实后端登录读取5/5；只记录基线，原生SDK/上传/APK等保留待办 |

> EV-018：Android 真机标准基座实际编译运行并经 adb reverse 访问真实 Spring Boot，真机 WebView 5/5、0异常/0 console error；授权范围已截止在可达性确认并推送，不宣称原生地图/APK 完成。

## E-023 · 2026-12-24 夜 · Android 真机返回导航框架异常定位与最小修复

- **问题现象**：HBuilderX 控制台/真机 logcat 在从猫咪详情返回时出现 `Failed to execute the callback function: TypeError: Cannot convert undefined or null to object`，栈经过 `uni-jsframework.js` 的 `plusMessage → subscribeHandler → emit → invokeServiceApi`。错误发生前页面可正常渲染，但返回动作实际没有离开详情页。
- **定位过程**：从设备标准基座 APK 提取并解码 `uni-jsframework-vue3-dev.js`；偏移 `45:218289` 对应 `nI()` 注册的导航 API 处理回调，其中 `J.extend(t,{fail...})` 在 `t` 缺失时抛错。对照实验：真机 `uni.navigateBack()` 无参数可稳定复现，logcat 报同栈异常且页面停留；`uni.navigateBack({ delta: 1 })` 或点击修复后返回控件则正常回到图鉴且无异常。
- **修复**：`miaoji/pages/cat/detail.vue` 的返回，`miaoji/pages/cat/edit.vue` 的返回及编辑保存成功后的返回，共 3 处统一显式传入 `{ delta: 1 }`；其余导航调用原本均带对象参数，无需修改。这是 HBuilderX 5.24 / Vue 3 标准基座运行时的参数健壮性问题，不涉及后端接口或数据。
- **真机回归**：热重编译后 `app-service.js` 已包含 3 处新参数；真机图鉴→详情→编辑→返回均正常，期间 TypeError 为 0。修正真机烟测脚本为点击真实 `.nav-back` 控件（不再由脚本调用裸 `uni.navigateBack()` 掩盖产品回调），最终 `ANDROID_SMOKE_SUMMARY {"passed":5,"exceptions":0,"consoleErrors":0}`，同时扫描原生 logcat 的 `TypeError|Failed to execute the callback|reportJSException` 计数为 0。证据在忽略区 `.local-secrets/android-real-smoke-after-backfix.log`、`.local-secrets/previews/android-back-fixed.png`、`.local-secrets/previews/android-back-with-delta.png`、`.local-secrets/logcat-2241.txt`。
- **未扩大范围**：仅修复真机返回参数并重跑已确认的真实接口读取链路；原生 `<map>`、定位、相册上传、APK 云打包等仍按原 TODO 待办。

## E-024 · 2026-12-24 夜 · IDEA 重启后 App 显示“加载失败”的排障：ADB reverse 丢失，不是数据库配置错误

- **现象与核实**：用户告知数据库已改名为 `train_12024242337` 并提供口令（秘密不记录），询问为何每次在 IDEA 重启后端后 App 显示加载失败。核对本地忽略的 `backend/src/main/resources/application.properties` 与 `target/classes/application.properties`，两者均已指向该库；未复述或提交凭据。对 22:56 启动的真实后端使用种子演示账号重新 POST `/api/auth/login` 成功，随后带新 token 读取 `/api/cats?page=1&size=4`、`/api/spots`、`/api/feeding-logs/mine?page=1&size=2` 均为业务 `code=0`，证明 DB 连接与数据可用。
- **真机证据**：ADB 截屏 `android-after-backend-restart.png` 的“我的”页显示“加载失败 / 网络连接失败，请检查后端服务是否可用”。`adb reverse --list` 只有 HBuilderX 自建 `tcp:8000/tcp:8001`，没有8080。该文案来自 `miaoji/utils/request.js` 的 `uni.request.fail`，表示请求未到后端（若是 DB 口令错误，后端启动会失败/接口会返回业务错误，不会是客户端网络失败）。根因是手机连接 `127.0.0.1:8080` 依赖临时 ADB reverse，重启/重连调试会话后映射会丢失。
- **恢复与回归**：执行 `adb reverse tcp:8080 tcp:8080` 后 `reverse --list` 含8080；用 `monkey -p io.dcloud.HBuilder -c android.intent.category.LAUNCHER 1` 恢复 App 触发 onShow 请求，真机 `android-after-reverse-retry.png` 自动回到登录页（说明网络恢复后旧 token 被401拒绝，`request.js` 的 `handleUnauthorized` 清会话并回登录；非数据库账号错误）。无需修改或重启用户 IDEA 后端，本轮无业务源码变更。
- **操作说明**：README 增补真机联调排障：每次重启/重连后先确认后端本机 HTTP 可达，再重新 `adb reverse tcp:8080 tcp:8080`、确认映射、点重试并用最新账号密码重新登录；后端进程内存 token 重启自然失效。替代方案是改 Wi-Fi/局域网仓库外配置并重建；不提交口令。

## E-025 · 2026-12-24 夜 · 自动维护真机 8080 反向映射

- **需求**：用户希望 IDEA 重启后端后不再手工重复 `adb reverse tcp:8080 tcp:8080`，并询问只读看板地址。
- **实现**：新增 `scripts/watch-android-reverse.ps1`（Windows PowerShell 5.1 兼容）与双击入口 `scripts/start-android-reverse-watcher.cmd`。脚本仅在“存在 ready 的 ADB 设备且本机 tcp:8080 可连接”时检查 `adb -s <serial> reverse --list`，缺少映射才执行并复核 `adb reverse tcp:8080 tcp:8080`；用本地互斥量防止重复启动，默认每 2 秒轮询，状态变化写入 `%TEMP%\miaoji-adb-reverse-watch.log`，不改后端业务源码和凭据。
- **验证**：实际启动后日志记录 `5d668f13 backend up; reverse mapped=True`；人为执行 `adb -s 5d668f13 reverse --remove tcp:8080` 使列表只剩8000/8001，等待下一轮轮询后日志记录 `backend ready; restoring adb reverse tcp:8080`、`mapping restored: tcp:8080 -> tcp:8080`，`reverse --list` 再次包含8080。电脑端同时实测 `GET http://127.0.0.1:8080/dashboard/cats` 返回 HTTP 200、`text/html;charset=UTF-8`；`GET /api/spots` 未带令牌 HTTP 200（业务401）。未停止或重启用户正在使用的 IDEA 后端。
- **看板地址**：本机 `http://localhost:8080/dashboard/cats`；手机浏览器走局域网 `http://<电脑局域网IP>:8080/dashboard/cats`。`/dashboard` 根路径没有映射，可选查询参数 `keyword`、`lifeStatus`、`spotId`、`page`、`size`。

## E-026 · 2026-12-25 晨 · Android 原生高德地图与定位入口

- **范围**：用户明确只做原生高德 `<map>`/定位 SDK，其他未完成项暂不做。H5/Mock 继续使用 CSS 示意底图，不破坏离线演示。
- **实现**：`miaoji/manifest.json` 增加 Maps、Geolocation 模块及定位权限/AMap 配置；仓库保留 `__REPLACE_WITH_LOCAL_AMAP_ANDROID_KEY__`，构建前由被忽略的 `.local-secrets/amap.env` 注入真实 Android Key。`miaoji/pages/map/map.vue` 的 `#ifdef APP-PLUS` 分支改为原生 `<map>`，绑定数据库公开 spot 的 GCJ-02 markers、选中范围圆与定位按钮；marker 图标为 `miaoji/static/markers/*.png`，不引入远程图标。
- **真机证据**：Redmi 23117RK66C / HBuilderX 5.24 标准调试基座成功编译运行；logcat 显示 AMap `libAMapSDK_MAP_v10_0_700.so` 已加载，物理截屏可见高德底图水印、校园道路与 4 个点位，证明不是 H5 的 CSS 示意底图。反复出现的 `HighText/System.err` 仅是高德 SDK 在 Android 16 上读取无障碍高对比度设置的可选调用异常，未阻止地图绘制。
- **数据修复**：核验发现旧预置点位（约 113.617,22.721）落在广州南沙龙穴岛水域，地图虽正常但只见海面；四个点与 `CAMPUS_CENTER`、`CAMPUS_RANGE`、Mock、种子 SQL、接口清单示例同步改为宁夏大学怀远校区真实 GCJ-02 地标（逸夫图书馆、德厚楼教学楼、兰竹苑餐厅、文化广场附近），并通过授权连接更新了本机数据库 `spot` 的 4 行；未改表结构。
- **覆盖物**：原生地图 Surface 会盖住普通 WebView 按钮，定位入口改用 `cover-view` 后真机截图右上角浮钮可见；通过 ADB appops 授予了标准基座定位权限。
- **真实定位闭环**：MIUI shell 禁止注入原生触摸，改用 WebView CDP 对页面内可见的 `.locate-sort-btn` 触发同一 Vue 处理链。首次实测暴露并修复两个真实缺陷：`refreshNearby` 向 `/api/map/nearby` 传 `limit:20`，被后端 1–10 的校验拒绝；改为 `limit:10` 并同步 Mock 上限。随后真机 logcat 可见系统定位回调，页面显示“当前约在 校园内 / 距你约 153 m”，四点为图书馆南门花坛 153 m、教学楼东门长廊 242 m、学生活动中心北侧 333 m、食堂后门小花坛 493 m，已按距离重排。修复 scroll-view 内距离胶囊 `flex-shrink` 导致的纵排换行后，`android-location-sorted-fixed.png` 显示正常横向排名。真实定位成功与附近排序已验证；原生浮钮物理点击、权限拒绝/超时及 regeo 降级、marker tap 跳转仍未人工验收。未导出新 APK/录屏。

## E-027 · 2026-12-30 · 权限显式授权与三校区预置观猫点修订

- **用户需求（m06012）**：用户反馈拍照有系统授权弹窗，但相册选图、定位未出现授权环节，也就无法验证拒绝降级；要求观猫点为怀远校区咖啡屋、食堂后门小花坛、菜鸟驿站，文萃校区与贺兰山校区各2–3个；要求优先用指定微信小程序猫种子/图片，首次访问失败就停止。已尝试系统关联 `#小程序://狐友/YSnLWkWjFsN9Ahh` 失败一次即停止，没有重试、绕过或改动任何猫资料/图片；本轮只做权限与预置点。
- **Android 权限实现**：新增 `miaoji/utils/device-permission.js`。通过 `plus.android.requestPermissions` 按需申请：相机 CAMERA；相册 Android14+ 为 READ_MEDIA_IMAGES + READ_MEDIA_VISUAL_USER_SELECTED（plus.os.version 是版本号，不能与 API level 33/34 混用）；Android13 为 READ_MEDIA_IMAGES；更早为 READ_EXTERNAL_STORAGE；定位 FINE+COARSE。编辑档案的 `pickImages`（封面/相册共用）及投喂 Sheet 的 `choosePhoto` 改为先 `uni.showActionSheet` 选来源，再申请对应权限，然后才调用 `uni.chooseImage(sourceType:['camera']或['album'])`。取消不算权限错误；相机/相册拒绝给出具体错误，不打开对应选择器。定位 `api/map.js locateUser` 先申请权限再 `uni.getLocation(gcj02)`；拒绝时页面沿用校园中心、清空附近排序与距离、保留已加载公开 markers。manifest 增补三个媒体权限（旧 READ_EXTERNAL_STORAGE 限 maxSdkVersion=32）；真实 Android Key 只在本地工作副本，不会进入提交版。
- **观猫点数据**：使用高德 POI 核对坐标（GCJ-02）后确定三校九点：怀远校区咖啡屋(106.139848,38.495205,r70；校内兰山咖啡现实POI定位)、菜鸟驿站(106.139560,38.493220,r60)、食堂后门小花坛(106.140162,38.494972,r60)；文萃校区图书馆(106.136031,38.501761,r70)、兰沁苑餐厅(106.132425,38.503425,r65)、德润楼(106.133725,38.501925,r60)；贺兰山校区餐厅(106.145149,38.504338,r65)、文荟楼(106.146703,38.504516,r70)、教学楼(106.140320,38.502167,r60)。`docs/database/seed.sql` 与原MOCK同步，两个后置校区是小程序用户未点名的新增项；原六只猫仍保留，引用重映射：101/103→怀远咖啡屋，105→菜鸟驿站，102/106→食堂，104→文萃图书馆。猫故事/关系备注里的旧地名为历史文案，本轮按最小修改未重写。
- **真实数据库迁移**：备份旧spot4行至 `.local-secrets/backup/spots-before-20261230.tsv`，生成事务SQL `.local-secrets/run/replace_spots_20261230.sql`，用 DbTool `-f` 执行 UPDATE id1–4 + INSERT id5–9，`-- affected=9 statements=12`。只读核验9行均为公开新点；cat映射正确，计数 spots=9/cats=6/photos=2/histories=8/feedings=8。未改schema、未改任何cat/cat_photo数据。
- **验证**：esbuild 打包 `.local-secrets/build/device_permission_test_entry.mjs`，`DEVICE_PERMISSION_TEST_SUMMARY {"passed":7,"failed":0,"total":7}`（Android14相册细分权限、Android13及以下、定位拒绝、选图来源、相机拒绝/取消、H5契约）。`frontend_skeleton_runtime_test_entry.mjs` 前11用例通过，之后旧 v1.1 “非本人不可编辑”断言已过时（现契约全员可编辑仅建档者删除），未将其当成本轮回归，也未为旧测试回退业务。HBuilderX 5.24真机重编译成功并同步启动；Android真机实拍 `.local-secrets/previews/android-updated-spots-live.png` 图鉴显示新点位和真实上传照片，`.local-secrets/previews/android-updated-map-live.png` 原生高德图显示“怀远校区咖啡屋/约70 m/共2只档案”，数据库API已读到新点。真机运行时所有目标权限已授予；尝试 `adb shell pm revoke`/`pm clear` 均被该MIUI/Android16 shell的签名权限拒绝，`adb shell input`也受限，因此本轮不伪造权限弹窗/拒绝截图，也不声称已完成真机拒绝实测；该验收项在TODO保留 `[~]`，需要用户在手机设置撤销权限后手动确认。
- **边界**：未改后端业务代码、数据库结构、猫/图片；未重新打包APK/录屏。保留用户原有未提交的docs/原型及schema修改、staged `application-example.properties` 删除、`out/`；不提交真实manifest Key/.env.local/数据库凭据。

## E-028 · 2026-12-30 · 联调完成后清理离线 Mock、演示入口与生成物

- **触发与边界**：用户确认前后端联调已完成，要求整理删除过期/无用页面和文件。清理范围限定为离线演示资产及其分支：保留六页业务、全部后端接口、数据库预置观猫点、真实高德/定位/权限、用户原型及设计文件；不改 `cat`、`cat_photo`、`feeding_log` 等业务数据。
- **Mock 彻底下线**：删除 `miaoji/mock/index.js`；`api/auth.js`、`api/cats.js`、`api/feeding.js`、`api/spots.js`、`api/map.js` 移除 `USE_MOCK` 条件分支及对 mock 的 import，请求/上传始终经过真实接口；`utils/request.js` 移除上传短路，`utils/format.js` 移除 `mock://` 图片分支，`utils/config.js` 删除 `USE_MOCK`、`MOCK_LOCATION`、演示账号常量，保留可由 `VITE_BASE_URL` 覆盖的真实默认地址、校园范围与地图 Key 环境变量名。
- **真实本地偏好保留**：新增 `miaoji/utils/local-state.js`，提供 `getFavoriteIds/saveFavoriteIds/getSearchHistory/pushSearchHistory/clearLocalPreferences`；仍使用本机 `miaoji_favorites` 与 `miaoji_search_history`，空存储返回空而不是假收藏，保存去重/过滤非法值，历史 trim、去重前置且最多5条。图鉴、我的、详情、编辑均由该 utility 取数；清理仅删本机偏好，不影响服务端账号、token 或观猫数据。
- **页面演示残留清理**：`pages/login/login.vue` 去除演示账号提示/默认 `qiqi`、演示密码、Mock 注册说明和对应样式，登录/注册表单初始为空；`pages/map/map.vue` 移除模拟定位状态、模拟成功提示、sim 标签与假位置文案，只保留真实定位成功与失败降级；`utils/device-permission.js` 清理过时“Mock”注释。H5 保留有意设计的 CSS 示意地图（无需原生 SDK），但不再提供模拟定位结果；真实 Android 分支持续使用原生高德 `<map>`。
- **旧产物**：删除未跟踪的 `out/` IDE 输出目录（含旧本机构建配置副本，本来就不应交付）；`.gitignore` 新增 `out/`，保留已有 `unpackage/` 等忽略规则。`miaoji/mock` 空目录因 HBuilderX 进程占用暂未能物理移除，目录内无文件且 Git 不跟踪空目录；源码扫描确认不存在对 mock 的依赖。
- **验证**：`node .local-secrets/build/validate_frontend_skeleton.cjs` 排除构建输出后扫描真源码，`PAGES_OK` 六页，`VALIDATION_SUMMARY {"vue":11,"js":12,"styles":11,"templates":10,"failures":0}`。以 HBuilderX 自带 esbuild 打包忽略区 `frontend_cleanup_test_entry.mjs` 后由 Node 运行，结果为 `CLEANUP_TEST_SUMMARY {"passed":14,"total":14,"failed":[]}`：空偏好、收藏规范化、搜索历史上限与前置、清空、16 个 API 真实端点、multipart 上传、定位返回结构不含 simulated、真实上传图片地址解析。测试桩只在忽略区，产品源码无 Mock 回退。
- **构建边界**：运行中的 HBuilderX 热重载已提示 `项目 miaoji 编译成功`，但其后同步启动返回 `Error type 3 ... Activity class {io.dcloud.HBuilder/io.dcloud.PandoraEntry} does not exist.`，说明当前设备调试基座不可用，不是本轮源码依赖错误；未伪称完成新真机验证。尝试用本地 CLI 重建独立 H5 时，外部 runner 也出现模块解析/环境限制，不作为通过证据，不将临时输出提交。需要时在 HBuilderX 重新安装调试基座并恢复 ADB reverse，真实验证登录无演示提示、地图真实定位、相册/相机权限与上传投喂。
- **资产与提交边界**：保留用户已有未提交的原型/设计文档变更、`miaoji/manifest.json` 本地真实 Key 以及暂存的 `application-example.properties` 删除；只暂存本轮源码/文档/忽略规则及 Mock 文件删除，不提交真实 Key、数据库凭据、`.local-secrets/`、旧 `out/`。

## E-029 · 2026-12-31 · 回滚导致相册空列表的权限前置层，并将数据库重置为初始种子

- **用户新信息**：之前看不到拍照/定位授权弹窗是本机早已授予相关权限，并非项目缺陷；今日重新联调，上传照片点“从相册选择”进入的位置没有任何可选照片。要求排查，无法处理则回滚相关文件，并将数据库重置为初始状态。
- **现场与范围**：故障发生时 HBuilder 标准调试基座 `io.dcloud.HBuilder`（versionName 15.24、targetSdk28、Android16/API36）已持有 CAMERA、READ_MEDIA_IMAGES、READ_MEDIA_VISUAL_USER_SELECTED 等权限，媒体库有照片，用户此前也确实通过旧版成功上传过真实照片。对照 v1.12 的提交 `d46cf8b`：旧的直接 `uni.chooseImage` 流程可用；新增层先自建 ActionSheet「拍照/从相册选择」，再 `plus.android.requestPermissions` 申请媒体细分权限，随后仅传 `sourceType:['album']` 或 `['camera']`。Android14+同时申请 READ_MEDIA_VISUAL_USER_SELECTED 会触发系统部分相册访问模型；该自定义权限前置/受限来源路径是最可能引入“从相册选择”空列表的相关变化，不能归为项目未申请权限。现场证据：`.local-secrets/previews/gallery-issue-current.png`、本轮 `adb dumpsys package io.dcloud.HBuilder`。设备随后从 ADB 消失，未取得点击后的新 Logcat/复现录屏，因此不将具体底层归因写成已证明。
- **最小回滚（保留后续全部业务/点位清理）**：删除 `miaoji/utils/device-permission.js`；`miaoji/pages/cat/edit.vue` 的 `pickImages(count)` 恢复 `new Promise` 直接调用 `uni.chooseImage({count,sizeType:['compressed'],sourceType:['album','camera'],success,fail})`；`miaoji/components/feeding-sheet/feeding-sheet.vue` 的 `choosePhoto()` 恢复直接 `uni.chooseImage` 并在 success 中取 tempFilePaths[0] 上传；`miaoji/api/map.js locateUser()` 恢复直接 `uni.getLocation({type:'gcj02',isHighAccuracy:true,...})`，失败仍由页面回退校园中心。`miaoji/manifest.json` 仅移除本层新增的 READ_MEDIA_IMAGES、READ_MEDIA_VISUAL_USER_SELECTED、READ_EXTERNAL_STORAGE(maxSdk32)，原有 CAMERA/定位/网络权限保留。未回滚 v1.12 的九观猫点/seed、v1.13 的 Mock清理/本地偏好，也未改任何猫文案/图片、UI布局、后端接口或数据库结构。
- **自动验证**：`node .local-secrets/build/validate_frontend_skeleton.cjs` → `PAGES_OK` 六页，`VALIDATION_SUMMARY {"vue":11,"js":11,"styles":11,"templates":10,"failures":0}`。使用 HBuilderX 自带 esbuild 重新打包 `.local-secrets/build/frontend_cleanup_test_entry.mjs` 后 Node → `CLEANUP_TEST_SUMMARY {"passed":14,"total":14,"failed":[]}`。旧 `device_permission_test_entry.mjs` 只验证已删除层，不再运行/不作为回归。未改产品测试或把忽略区测试纳入仓库。
- **真机边界**：修复落盘前 ADB 已无设备，未能对修复后的构建再次真机点选相册/拍照/定位。此次选择是按用户授权回滚到此前真机已证实可上传的直接调用版本，不伪称新真机复测通过；用户重连后仍需确认相册、拍照和定位，若仍异常则继续查系统/HBuilder基座。
- **数据库重置**：重置前用 DbTool 将六表完整备份到忽略区 `.local-secrets/backup/db-before-reset-20261231/`（user6、spot9、cat6、cat_photo1、feeding_log8、cat_edit_history9，仅本地）。仅 TRUNCATE 后 counter 未归零，且试验性清空子表未改结构；随后获授权范围内按仓库 `docs/database/schema.sql` 重建六表并完整执行 `docs/database/seed.sql`（34 行业务种子，`-- affected=34 statements=36`）。最终 user3(id1–3)、spot9(id1–9)、cat6(id101–106)、cat_photo2(id501–502)、feeding_log8(id1–8)、cat_edit_history6(id1–6)；`information_schema.TABLES.AUTO_INCREMENT` 为 user4/spot10/cat107/cat_photo503/feeding_log9/cat_history7；四个跨表孤儿计数均0。猫封面/相册恢复 `seed_*.png` 初始种子记录，旧数据仍只在本地备份，未删磁盘 uploads 或用户文件。schema/seed 文件未修改、未提交。
- **保留与提交边界**：用户原有未提交 docs/原型、接口清单、DOCX、manifest真实Key、staged `application-example.properties` 删除等保持未动；`.env.local`、数据库口令、备份、截图、测试桩均忽略。仅本次回滚源码/文档及待决定的提交另记；不提交/推送运行数据或真实密钥。
