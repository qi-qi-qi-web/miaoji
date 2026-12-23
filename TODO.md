# TODO.md — 《喵籍》当前执行清单

- 版本：v1.5（2026-12-23 晚，按实际交付重置当前清单）
- 配套：[PLAN.md](./PLAN.md) · [DEVLOG.md](./DEVLOG.md) · [Agent.md](./Agent.md) · [README.md](./README.md)
- 状态：`[x]` 已完成并有证据　`[~]` 部分完成/仅 Mock 原型　`[ ]` 未完成　`[!]` 待外部确认或阻塞
- **当前结论**：D2 需求设计已交付；D3 后端基础配置、认证拦截与静态资源映射已实现并在本地数据库启动通过；D5 前端六页三 Tab 的 Mock 原型骨架已实现、编译并完成浏览器烟测。**下一主线是把真实 Spring Boot 业务与前端逐模块接通，随后做真机、地图 SDK、APK 与验收证据。**
- **口径**：`[x]` 只代表清单描述的那一层级；前端“Mock 完成”不等于真实接口、真实高德地图、Android 真机或 APK 已验证。以下取代旧版按教学日程预拆的未勾选清单；历史拆分与详细证据仍保留在 Git 历史、PLAN 和 DEVLOG。

---

## 1. 已完成 / 已验收

### D2 需求分析与设计基线
- [x] **D2-需求** 完成不少于 2000 字需求分析与系统设计 DOCX（44 页 PDF 预览，22 表 6 图）；角色、场景、F01–F10、业务规则、非功能、安全、验收标准齐全。
- [x] **D2-ER/DB** 五实体 `user/spot/cat/cat_photo/feeding_log` 的 E-R 图、字段字典、约束/索引与 MySQL 8.4 `schema.sql` 已冻结；文档、图、DDL 已相互核对。
- [x] **D2-架构/接口** 完成系统总体架构图、功能架构图、业务流程图、请求生命周期时序图、ER 图；完成 API-01～API-14 与只读看板路由契约。
- [x] **D2-原型** 完成七页静态评审原型（F04/F07 共用表单，F05/F06 共用地图）；HTML、PNG、总览齐全，仅作需求证据。
- [x] **D2-高德配置** 已取得包名 `com.qiqiqi.miaoji` 与证书指纹；高德 Android Key 已绑定发布/调试 SHA1，Web 服务 Key 已创建；真实 Key 不入库。
- [x] **D2-托管** 设计基线及后续文档纳入 GitHub `qi-qi-qi-web/miaoji`；`.local-secrets/` 与真实密钥被忽略。
- [ ] **D2-18** 请教师确认接口契约/范围并记录确认日期、反馈或变更；此门禁尚未完成。

### D3 后端基础配置（详见 DEVLOG E-016）
- [x] **D3-BASE-01** 按参考工程建立 Java 17 + Spring Boot 4.1.1（WebMVC/JPA/Validation/Thymeleaf/MySQL 驱动）Maven 工程，保持最小依赖集合。
- [x] **D3-BASE-02** Boot 启动入口、全局 `LocalDateTime` 时间格式配置已实现。
- [x] **D3-BASE-03** 上传目录静态资源映射 `/uploads/**` 已实现；目录/不存在路径返回 404。
- [x] **D3-BASE-04** `AuthTokenStore`、`AuthInterceptor`、`WebConfig` 已实现；`/api/**` 缺失或无效 Bearer token 返回 HTTP 200 + code 401，登录路径放行。
- [x] **D3-BASE-05** 后端 6 项单元测试通过；已实际启动连接用户准备的本地 `miaoji` 数据库，数据源连接、`ddl-auto=validate` 初始化、静态映射与 401 探针通过，未执行 DDL/DML。
- [x] **D3-BASE-06** 本地真实配置、上传文件与证书/Key 不入库；示例配置只保留占位。

### D5 前端原型骨架（Mock；详见 DEVLOG E-017）
- [x] **D5-MOCK-01** `pages.json` 配置登录、图鉴、猫详情、新建/编辑、观猫地图、我的一共六页；自绘 `app-tabbar` 实现图鉴/地图/我的三 Tab。
- [x] **D5-MOCK-02** `cat-card`、`state-view`、`feeding-sheet` 已实现 easycom、props 输入与 `$emit` 事件；不再使用占位模板。
- [x] **D5-MOCK-03** 图鉴搜索、状态/亲人筛选、加载更多、空态、错误重试、详情、本地收藏与搜索历史均已实现并接入 Mock。
- [x] **D5-MOCK-04** 详情页封面/相册/状态/档案/故事/观猫点/最近投喂与底部投喂入口可用；投喂 Sheet 可新增并刷新。
- [x] **D5-MOCK-05** 新建/编辑表单、前端校验、本地图片预览、观猫点选择、保存/更新、二次确认删除、403/404 业务分支已在 Mock 层实现。
- [x] **D5-MOCK-06** 地图页采用 CSS 校园示意底图，公开观猫点 markers、点位卡、该校猫列表、本地收藏、模拟定位、校园边界校验、失败回退中心与附近距离排序可演示。
- [x] **D5-MOCK-07** `utils/config.js` 为唯一 `BASE_URL` 配置入口；`utils/request.js`、`utils/format.js` 与 `api/auth|cats|spots|map|feeding` 按 API 契约实现，默认 `USE_MOCK=true`。
- [x] **D5-TEST-01** 静态 SFC 一致性检查 0 问题；Mock/API 行为测试 20/20 通过。
- [x] **D5-TEST-02** 已用 HBuilderX 的 uni-app 工具真实构建 H5；390×844 浏览器烟测 5/5，覆盖登录→图鉴筛选/空态→详情→投喂→编辑保存/删除→401/退出、地图定位降级/附近排序等路径并目视检查截图。
- [x] **D5-HOST-01** 前端原型骨架、文档与证据提交为 `69adac0 feat(frontend): implement interactive prototype skeleton`；Git 返回 `main -> main` 推送成功。
- [~] **D5-MOCK-08** 我的页原型统计/档案/投喂小记/本地收藏/退出均已展示；真实 API-08/API-14 汇总仍待接通。
- [~] **D5-INT-00** 以上为本地 Mock 原型成果；真实后端统一响应、真实 token、真上传、真实高德底图/SDK、真机相册相机与 APK 不在已完成范围内。

---

## 2. 下一阶段：后端真实业务与接口（优先）

### 数据模型与持久层
- [ ] **D3-03/04** 实现 `User`、`Cat`、`CatPhoto`、`Spot`、`FeedingLog` 五个 Entity、枚举与 `LocalDateTime/BigDecimal` 映射；建立 `@ManyToOne`/`@OneToMany` 双向关联，防 JSON 循环序列化。
- [ ] **D3-05** 实现五个 Repository、至少 3 个派生查询及 `Pageable/@Query` 条件分页；补运行测试证明返回结果正确。
- [ ] **D3-DATA-01** 核实用户已准备的 `miaoji` 库实际五表/种子/演示账号状态并记录只读证据；**不得自行建库、建表、导种子或改表数据**，如缺数据请用户处理后再验证。

### 统一响应、异常与业务分层
- [ ] **D3-09** 实现 `Result<T>`、`PageResult`、`ErrorCode`、`BusinessException`、`GlobalExceptionHandler`，覆盖参数校验/业务/未知异常，响应统一 `code/message/data`。
- [ ] **D3-06** 实现 `CatService` 与所需 DTO/VO：列表组合筛选分页、详情含相册/公开点、创建、本人编辑/删除、归属与不存在校验。
- [ ] **D3-07/08** 实现 `SpotService`、`CatController`、`SpotController`：API-03～API-08、API-10；Controller 只做绑定与委派。
- [ ] **D4-01/02** 完成真实 `AuthService/AuthController`：PBKDF2 密码校验、安全随机 token、登录/退出与当前用户解析；移除占位状态。
- [ ] **D4-03/04** 实现写操作归属 403/未登录 401/不存在 404 与 Jakarta `@Valid` 字段校验；任何人不能越权修改/删除他人档案。
- [ ] **D4-05/06** 实现 `POST /api/files/images` Multipart 上传、白名单/大小/空文件校验、UUID 重命名、路径穿越防护与统一错误；返回 `/uploads/...` 相对路径。
- [ ] **D4-07** 创建/编辑档案落库封面与相册相对路径并校验其合法性；详情/列表返回的图片可经静态映射实际访问。
- [ ] **D4-08/09** 实现 `AmapService` 与 API-11：仅后端读取 `AMAP_WEB_KEY`，总超时≤3s、校验 `status/infocode`、日志脱敏；上游失败仍返回 nearby spots 且 `addressResolved=false`。
- [ ] **D4-10/11** 实测正常 regeo、坏 Key/断网/超时降级、非法经纬度、只返回公开观猫点及 distanceMeters 排序，保存真实 JSON 证据。
- [ ] **D4-12/13** 实现 FeedingLog DTO/Service/Controller：API-12/API-13/API-14、仅在校猫可新增投喂、`fedAt` 上限、本人记录过滤、长度校验与分页。
- [ ] **D6-08/09** 实现只读 Thymeleaf 看板 `GET /dashboard/cats`：关键字/在校状态/公开观猫点筛选、计数、分页、空态；不提供任何写入入口。

### 后端验证
- [ ] **D3-11/12** 用课程指定真实工具（Apifox/Postman 待确认）逐项调用登录、档案 CRUD、筛选分页、观猫点、上传、投喂、附近排序；证据含方法/路径、HTTP 状态、响应 JSON。
- [ ] **D3-13** 逐项对照 `docs/接口清单.md` 与真实 Controller 映射/DTO/错误码；更新任何必要变更记录与文档。
- [ ] **D4-14** 汇总统一异常、401/403/404/400、成功响应、真实上传与 regeo 成功/降级证据；测试后不留临时进程或测试凭据。

---

## 3. 前端真实联调与 Android 真机（Mock 之后）

- [ ] **D5-INT-01** 按环境切换 `USE_MOCK=false` 并配置真机可达的 `BASE_URL`；保留 Mock 作为可重复演示与离线测试分支，不硬编码生产地址。
- [ ] **D5-INT-02** 用真实 Boot 验证登录/退出、Bearer、401 清 token 回登录；不再使用固定演示密码绕过真实鉴权。
- [ ] **D5-09/10** 图鉴/详情/维护改接真实 API-03～API-08：onShow 刷新、错误重试、真实归属错误提示、写后返回看到数据库新值；保存接口截图与页面证据。
- [ ] **D6-01/02** 真机相册/相机选择、真实 `uni.uploadFile` 上传、保存档案与重启回显；数据库只存相对路径，不把本地临时路径冒充上传成功。
- [ ] **D5-12** 将地图页 CSS 示意替换为真实 `<map>`/高德 Android SDK markers；验证底图、marker、点位卡、关联猫跳详情及定位失败仍可浏览。
- [ ] **D5-13/14** 真机 `uni.getLocation({type:'gcj02'})` 成功、越界、拒绝、超时与后端 regeo 降级全部实测；失败回校园中心且不清 markers，不把定位当强阻塞。
- [ ] **D6-03/06** 真机核验本地收藏/搜索历史/登录态重启持久化；将我的档案、我的投喂等 Mock 汇总切到真实聚合接口。
- [ ] **D6-10/11** 两个必演动作真实演练：接口写入→App onShow 看到；App 新建/编辑或投喂→接口查到。证据必须来自最终真实代码。
- [ ] **D6-13/14** 配置真实 Android Key/权限/网络后完成 HBuilderX 云打包并取得可安装 APK；全新安装验证登录、地图、定位、上传、提交数据，记录失败原文与重试。
- [ ] **D6-12** 按最终功能录制≤2分钟演示流程并留存 APK、录屏、真实截图。

---

## 4. 验收、文档与收尾

- [ ] **D7-01～D7-08** 对照任务书逐项实测：6页/3Tab、easycom props/events、闭环、校验错误、Loading/Empty/Error+重试、本地存储两项、真实鉴权、真机设备能力与图片上传。
- [ ] **D7-09～D7-17** 核对五表 JPA、四层调用、派生查询、统一异常、schema/ER/实际表一致、14 REST+只读看板、图片显示、Thymeleaf筛选、仓库零真实密钥。
- [ ] **D7-18～D7-20** 补齐 01–09 交付物、运行截图/接口验收截图、README 启动与账号说明、APK/录屏后按命名要求归档最终版本。
- [ ] **D7-21～D7-23** 排练两个必演动作与完整请求生命周期口述；逐条自查一票否决/必扣项；备份证据、最终 Git 提交/标签与答辩设备检查。
- [ ] **整理-01** 真实联调完成后更新 `README.md`、`PLAN.md`、`TODO.md`、`Agent.md`，并在 `DEVLOG.md` 追加对应 E-记录（只写实际执行证据）。
- [ ] **整理-02** 提交前敏感信息扫描、`git diff --check`、相关测试/构建、确认暂存内容只含本轮预期文件，再推送并核对远端提交。

---

## 5. 待确认门禁 / 风险（不阻塞可独立推进的后端编码）

- [!] **G-01 / D2-18** 教师对需求/接口/范围的确认待留存；代码与已冻结契约保持同版本，有变更必须回写文档。
- [!] **G-03** 班级统一的接口验收工具（Apifox 或 Postman）待确认；未确认前证据可按通用 HTTP 结果保存，不冒充最终验收截图。
- [ ] **高德-真调用** 后端 Web 服务 Key 的真实 regeo 成功与降级尚未实测；Android Key/SHA1 已绑定不等于真机底图/定位已通过。
- [ ] **打包-真设备** 尚未取得 H5 之外的 APK、真机相册/相机/定位运行证据或最终录屏；不得用 H5 原型截图替代。
- [ ] **数据-人工边界** 不自行执行 DDL/DML、不把 `ddl-auto` 改为 update、不启动 MuMu；后续优先真机，新增依赖或改变范围前先确认。

> 更新规则：完成一项即改对应状态并附 DEVLOG 证据；未达到验收层级只用 `[~]`，不要提前勾成 `[x]`。
