# TODO.md — 《喵籍》当前执行清单

- 版本：v1.14（2026-12-31 回滚导致空相册的自定义权限层，数据库重置为原始种子；v1.13 及以下为历史记录）
- 配套：[PLAN.md](./PLAN.md) · [DEVLOG.md](./DEVLOG.md) · [Agent.md](./Agent.md) · [README.md](./README.md)
- 状态：`[x]` 已完成并有证据　`[~]` 部分完成/仅 Mock 原型　`[ ]` 未完成　`[!]` 待外部确认或阻塞
- **v1.10 历史结论**：用户要求本轮截止在“确认真机、HBuilderX 与网络/后端可达性并推送”。已通过 HBuilderX 标准调试基座在 Redmi 23117RK66C（Android 16）真机运行 miaoji，忽略配置 `.env.local` 构建后实际使用 `VITE_USE_MOCK=false`、`VITE_BASE_URL=http://127.0.0.1:8080`；经 `adb reverse tcp:8080` 访问本机用户运行的真实 Spring Boot。Android WebView 实测 5/5：登录页渲染、登录获真实服务端 token、图鉴真实 6 只/4 卡、详情真实建档者与编辑历史、真实公开点位地图 Tab、真实个人统计均可达，0 未捕获异常/0 console error；详见 DEVLOG E-022。此为**标准基座 + 真实 API**首轮基线，不是可安装 APK，也未实现或验证原生高德底图/定位/上传/云打包。原生地图 SDK、定位与权限、上传投喂、401、APK/录屏仍待办。
- **v1.11 历史增量**：按用户“只做原生高德 `<map>`/定位 SDK，其他未完成项先不做”，App 分支已接入 uni-app 原生 `<map>`、AMap Android SDK、真实 markers/选中圈/定位按钮，并修正预置点位原为海域坐标的问题；真机已见宁夏大学校园底图、4 个公开点位。进一步触发真实 `uni.getLocation(gcj02)` 成功，页面显示“当前约在 校园内”，后端按实际位置返回四点的距离并按 153/242/333/493 m 排序；顺带修复 nearby 请求 `limit:20` 超出后端 1–10 校验与距离胶囊在真机纵向换行两处缺陷。APK 打包、权限拒绝/超时与 regeo 降级、marker 点击、上传、401、录屏仍未验收；详见 DEVLOG E-026。

## 0. v1.14 相册选择回滚与数据库重置（2026-12-31）

- **用户澄清与故障**：此前无权限弹窗是本机早已授权，不是项目问题。前后端联调时点上传照片的“从相册选择”进入的位置没有可选照片。对照 v1.12 前后代码，稳定版曾直接调用 `uni.chooseImage({sourceType:['album','camera']})` 且实测能上传；v1.12 后来新增的自建 ActionSheet、`plus.android.requestPermissions`、Android 14+/16 `READ_MEDIA_VISUAL_USER_SELECTED` 分支及受限 `sourceType:['album']` 是唯一相关变量。设备上的系统照片与 HBuilder 权限存在，故障在新增权限前置流程与系统选择器/部分相册授权的交互，不能归为未授权。
- [x] **FIX-GALLERY-01 最小回滚**：删除 `miaoji/utils/device-permission.js`；`pages/cat/edit.vue` 的 `pickImages` 与 `components/feeding-sheet/feeding-sheet.vue` 的 `choosePhoto` 恢复直接 `uni.chooseImage`；`api/map.js locateUser` 恢复直接 `uni.getLocation(gcj02)`；manifest 移除三条新增媒体权限。保留 v1.13 真实 API/本地偏好清理、三校区9点、猫资料与后续 UI，不回退数据库业务。
- [x] **VERIFY-GALLERY-01 自动回归**：源码静态校验 `VALIDATION_SUMMARY {"vue":11,"js":11,"styles":11,"templates":10,"failures":0}`；HBuilderX esbuild 重新打包隔离真实 API/本地偏好回归 `CLEANUP_TEST_SUMMARY {"passed":14,"total":14,"failed":[]}`。先前针对已删权限层的 7 项单测属于过时测试，不再作为现行验收。
- [!] **VERIFY-GALLERY-02 真机复测**：修复落盘前 Redmi 设备已断开 (`adb devices` 空)，无法在设备上重新点“从相册选择”或测试拍照；已回滚到此前真机可正常选图上传的直接调用版本，但不把旧证据/自动测试冒充修复后的真机复测。待用户重连后确认相册/拍照及定位。
- [x] **DATA-RESET-01 重置数据库**：备份旧数据至 `.local-secrets/backup/db-before-reset-20261231/`，按已跟踪 `docs/database/schema.sql` 重建六表并载入 `docs/database/seed.sql`。最终 user3/spot9/cat6/cat_photo2/feeding_log8/cat_edit_history6，外键孤儿检查0，自增下一步 user4/spot10/cat107/cat_photo503/feeding_log9/cat_edit_history7。详见 DEVLOG E-029。


## 0. v1.13 前后端联调后的项目资产清理（2026-12-30）

- **范围与原则**：用户确认前后端已联调，要求整理并删除过期无用页面/文件。只删无用的演示与生成资产，不删六页业务代码、后端接口、数据库预置点、原型/设计图/需求文档，也不改猫咪种子与图片；保留本地收藏/搜索历史和真实设备权限流程。
- [x] **CLEAN-01 下线离线 Mock**：删除 `miaoji/mock/index.js`；`api/auth|cats|feeding|spots|map.js`、`utils/request.js`、`utils/format.js` 移除 `USE_MOCK` 分支，业务请求、上传、图片解析固定使用真实 API。删除 `utils/config.js` 的 Mock 标志、演示账号、模拟位置配置，仅保留可被 `VITE_BASE_URL` 覆盖的真实地址默认值、校园中心/范围及地图 Key 环境变量名。
- [x] **CLEAN-02 清理 UI 演示残留**：登录页移除 `qiqi/demo123` 提示、默认填充及 Mock 注册说明；地图页移除模拟定位标识、模拟成功提示和伪造定位分支；图鉴/我的/详情/编辑不再从 mock 引用收藏或搜索历史。
- [x] **CLEAN-03 保留真实本地偏好**：新增 `utils/local-state.js` 承载本地收藏和最近5条搜索历史，空存储返回空列表；删除/清理时只清这些偏好，不触碰真实 token。地图真实定位失败仍回退校园中心并保留公开点位。
- [x] **CLEAN-04 生成物与旧输出**：删除旧的未跟踪 `out/`（IDE 产物，曾含本地环境副本）；`.gitignore` 增加 `out/`，后续生成物不进入版本库。源码目录扫描无 `USE_MOCK`/`mock` 等过期引用；`miaoji/mock` 空目录受运行中 HBuilderX 文件锁保留，不被 Git 跟踪，不构成代码依赖。
- [x] **VERIFY-CLEAN-01** `validate_frontend_skeleton.cjs`：`PAGES_OK` 六页；`VALIDATION_SUMMARY {"vue":11,"js":12,"styles":11,"templates":10,"failures":0}`。
- [x] **VERIFY-CLEAN-02** 隔离 esbuild 回归：空收藏/搜索、收藏过滤去重、搜索历史 trim/去重/前置/上限5、清空偏好、16 个真实 API 端点、multipart 上传、真实定位结果无 simulated、图片地址解析，共 **14/14 通过**；测试桩仅位于忽略区，不进入产品。
- [~] **VERIFY-CLEAN-03** HBuilderX 增量编译已报告编译成功；随后标准基座启动提示设备上 `io.dcloud.HBuilder` 入口不存在，故本轮未生成新的真机截图，也不以静态/Node 回归冒充真机。需先确保调试基座已安装并恢复 ADB reverse，再复测登录页（无演示账号快捷提示）、地图真实定位与上传/投喂。
- **历史说明**：下方 v1.12/v1.11 条目的“离线 Mock 同步”等表述为当时已完成事实；Mock 已于本版本删除，当前运行以前述 v1.13 条目为准。

## 0. v1.12 Android 权限与三校区点位（2026-12-30，历史；自定义权限层已于 v1.14 回滚）

- **v1.12 当前增量**：用户要求补上拍照/相册/定位的显式权限申请与拒绝降级，并把观猫点替换为三校区预置点。新增 `miaoji/utils/device-permission.js`；`pages/cat/edit.vue` 的封面/相册、`components/feeding-sheet/feeding-sheet.vue` 的投喂选图统一走权限前置的 `chooseImageWithPermission`，`api/map.js` 定位先申请 FINE+COARSE。Android 14+ 相册申请 READ_MEDIA_IMAGES + READ_MEDIA_VISUAL_USER_SELECTED，Android 13 申请 READ_MEDIA_IMAGES，Android 12 及以下申请 READ_EXTERNAL_STORAGE。拒绝相册/相机时页面保留输入并显示对应错误；拒绝定位时沿用校园中心、清空附近排序、保留公开 markers。非 Android/H5 不申请原生权限。
- [x] **D5-PERM-01** `device_permission_test_entry.mjs`（esbuild Node 仿真）7/7：Android 14 相册细分权限、Android 13 及以下分支、FINE+COARSE 拒绝、选图来源菜单、拒绝拍照不调相机、取消不算权限错误、H5 契约不变。
- [x] **D5-DATA-01** 真实 MySQL `spot` 由4行更新为9行并事务提交；只改观猫点，没有改 `cat`、`cat_photo`、`feeding_log`、`cat_edit_history`。备份在忽略区 `.local-secrets/backup/spots-before-20261230.tsv`，执行SQL在 `.local-secrets/run/replace_spots_20261230.sql`。核对：spots=9、cats=6、photos=2。
- [x] **D5-DATA-02** `docs/database/seed.sql`、`miaoji/mock/index.js`、`utils/config.js` 校园范围/中心与 `pages/map/map.vue` markerStyle 同步；六只猫 id/名称/文案/图片未变，关联重映射为101/103→怀远校区咖啡屋，105→菜鸟驿站，102/106→食堂后门小花坛，104→文萃校区图书馆。新点位：怀远校区咖啡屋、菜鸟驿站、食堂后门小花坛；文萃校区图书馆、兰沁苑餐厅、德润楼；贺兰山校区餐厅、文荟楼、教学楼。
- [x] **D5-EVIDENCE-01** HBuilderX 5.24 于2026-12-30重编译并同步 Redmi 23117RK66C 成功（12:23:39编译成功、12:23:44启动）；真实设备原生地图页显示“怀远校区咖啡屋/约70 m/共2只档案”，图鉴显示6只且新点位与用户上传的橘子皮照片可见。设备旧授权全部已授予，MIUI/Android 16 shell 的 `pm revoke` 返回 `SecurityException: Neither user 2000 nor current process has android.permission.REVOKE_RUNTIME_PERMISSIONS`，故**未获得真机权限弹窗/拒绝截图**。
- [~] **D5-PERM-02** 真机主动手动验收：在手机 设置→应用→HBuilder→权限管理 中撤销相机、照片/视频、位置后，分别点封面/相册拍照、投喂选图、定位并排序，确认系统弹窗与拒绝降级；本轮受限不能代点，保留待用户真机确认。
- [ ] **D5-PERM-03** 可安装 APK/录屏、marker点击、401、定位超时/regeo降级不在本轮完成范围。猫咪源 `#小程序://狐友/YSnLWkWjFsN9Ahh` 首次系统打开失败即停止，未尝试绕过或修改猫种子/图片，待用户手动处理。

## 0. v1.10 Android 真机可达性（2026-12-24 夜）

- [x] **D5-ANDROID-01** 确认真机在线：adb serial `5d668f13`，Redmi 23117RK66C，Android 16；HBuilderX 5.24 可识别并运行项目 `miaoji`（标准基座 `io.dcloud.HBuilder`），编译同步成功。
- [x] **D5-ANDROID-02** 真实网络链路可达：`.env.local`（已忽略）指向 `http://127.0.0.1:8080`，ADB reverse 将设备 8080 转发到电脑；真机 WebView 经真实后端登录获得 43 位非 mock token，图鉴、详情历史、地图公开点与我的真实数据均读取成功；5/5 PASS、0 异常、0 控制台错误。
- [~] **D5-12/13/14** 本轮按要求截止于可达性验证，**未继续**原生高德 `<map>`/定位权限、相册相机上传、401 故障、云打包 APK、安装包、录屏或完整验收。当前真机地图仍为 App 内示意底图叠真实数据库点位，不宣称原生 SDK 底图完成。
- [x] **D5-EVIDENCE** 真机截图与日志仅保留在忽略区 `.local-secrets/previews/android-*-real-cdp.png`、`.local-secrets/previews/android-login-cdp.png`、`.local-secrets/android-real-smoke.log`；记录 DEVLOG E-022。旧 H5、Mock、原型的截图不作为真机证据。
- [ ] **后续（进入新阶段前需用户确认）**：配置高德 Android Key 与真实 SDK 地图、定位/拒绝降级、相册相机与真实上传回显、新建/删除/投喂全链、401、APK 云打包/真机全新安装与录屏。
- [ ] **资产待补（不变）** `docs/原型/画布 (3)/新建编辑.png` 是详情重复导出，应请用户从墨刀补导正确的新建/编辑表单 PNG。

## 0.1 v1.9 历史：H5 本轮完成与待办

- [x] **D5-INT-01** `miaoji/utils/config.js` 改为构建环境开关：仅 `VITE_USE_MOCK=false` 启用真实 API，`VITE_BASE_URL` 注入当前联调地址；未设置时继续默认离线 Mock。
- [x] **D5-INT-02（H5 范围）** 真实 Boot/MySQL 上，H5 使用服务端 token 登录成功进入图鉴，详情真实历史、地图真实公开点与我的真实统计均可读取；5/5 断言、0 未捕获异常、0 console error。真 Android 运行仍需后续设备验证，不能用 H5 冒充。
- [x] **D5-INT-03** 真浏览器以新账号注册（后端签发真实 token），打开非本人创建的 cat#101，成功编辑性格关键词并由服务端记录“小满 / 时间 / 性格关键词旧→新值”；4/4 断言，随后已清理临时用户、历史和恢复档案。
- [x] **D5-INT-04** 修复浏览器跨域：`WebConfig.addCorsMappings` 只对 `/api/**` 开放配置的本机开发来源，方法 GET/POST/PUT/DELETE/OPTIONS，Header Authorization/Content-Type，无 credentials；新增 2 项预检测试。
- [~] **D5-09/10（真实 H5 范围）** 已验真实登录态档案列表/详情/他人协作编辑保存；新建、本人删除、封面/相册真实上传回显、投喂真实 POST 尚未逐个经 H5 表单验收，后端相应能力此前有授权集成证据，不外推为 H5 全流程已完成。
- [ ] **D5-INT-05** 真实 H5 的退出与过期 401 清 token 回登录、上传 multipart、投喂落库与异常降级故障注入待补。
- [ ] **D5-12/13/14** 真 Android 高德底图、定位、权限拒绝/超时、regeo 降级、相册相机、云打包 APK、录屏与最终验收仍未完成。
- [ ] **资产待补** `docs/原型/画布 (3)/新建编辑.png` 实际是猫咪详情重复导出；请用户从墨刀补导正确的 F04/F07 新建编辑表单 PNG 后再替换旧图。

## 0.2 v1.8 已完成（历史）

- [x] **AUTH-REG** 自主注册：后端 API-15、登录页登录/自主注册切换；用户名格式唯一、昵称长度、密码哈希；注册即登录；观猫点仍仅预置。
- [x] **CAT-COOP** 所有登录同学可编辑任意档案并改名/改状态/换封面等；实际编辑者取 token；前端详情全员开放编辑，仅建档者可见删除。
- [x] **CAT-HISTORY** 新增 `cat_edit_history` 六表与种子；API-06 同一事务写差异，未改字段保存也记；API-16 倒序分页；详情展示编辑记录，Mock 同样留痕。
- [x] **DOCS-V12** 用户修订版 DOCX 模块同步（无 PDF、无新增内嵌 PNG，图占位）；接口清单 16 REST+1看板；五份 draw.io XML 仅图源；8个原型画面与总览重绘；网页墨刀项目已持久化8屏，导入为代码组件（需用户在墨刀内按需转可编辑元素/导出，未宣称原生图层或流程连线完成）。
- [x] **DATA-V12** 用户授权下注入原始猫/点/用户/投喂数据，保留种子初始化，已跑测试与真实接口/浏览器回归；详见 DEVLOG E-020（不把未测真机当完成）。
- [ ] **后续**：真机高德SDK/定位/相册上传/APK/录屏、墨刀原生交互精修与最终验收；PDF本轮不导出。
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
- [x] **D5-UI-01** 原型页面去除不必要的说明性文字与重复信息，保留必要校验、权限/降级/原型提示；静态校验 0 失败、Mock 20/20、最终 H5 重新构建、CDP 5/5 及编辑/投喂 Sheet 回归通过（DEVLOG E-018）。
- [~] **D5-MOCK-08** 我的页原型统计/档案/投喂小记/本地收藏/退出均已展示；真实 API-08/API-14 汇总仍待接通。
- [~] **D5-INT-00** 以上为本地 Mock 原型成果；真实后端统一响应、真实 token、真上传、真实高德底图/SDK、真机相册相机与 APK 不在已完成范围内。

---

## 2. 下一阶段：后端真实业务与接口（优先）

### 数据模型与持久层
- [x] **D3-03/04** 实现 `User`、`Cat`、`CatPhoto`、`Spot`、`FeedingLog` 五个 Entity、枚举与 `LocalDateTime/BigDecimal` 映射；建立 `@ManyToOne`/`@OneToMany` 双向关联，防 JSON 循环序列化。（E-019；JPA validate 通过；布尔列按 JDBC BIT 映射为 Boolean，DTO 仍输出 0/1。）
- [~] **D3-05** 实现五个 Repository、至少 3 个派生查询及 `Pageable/@Query` 条件分页；补运行测试证明返回结果正确。（E-019：实现、单测及空态查询通过；库空，尚不能证明有数据结果/排序分页。）
- [x] **D3-DATA-01** 核实用户已准备的 `miaoji` 库实际五表/种子/演示账号状态并记录只读证据；**不得自行建库、建表、导种子或改表数据**，如缺数据请用户处理后再验证。（E-019：五表结构 validate 通过；目前为空，无账号/种子/业务数据。）

### 统一响应、异常与业务分层
- [x] **D3-09** 实现 `Result<T>`、`PageResult`、`ErrorCode`、`BusinessException`、`GlobalExceptionHandler`，覆盖参数校验/业务/未知异常，响应统一 `code/message/data`。（E-019；空库只读冒烟实际覆盖 400/401/405、畸形 JSON 与看板；授权写链路未做完整工具验收。）
- [x] **D3-06** 实现 `CatService` 与所需 DTO/VO：列表组合筛选分页、详情含相册/公开点、创建、本人编辑/删除、归属与不存在校验。（E-019；单测覆盖创建规格化、非本人403、缺失404与非法路径；真实写库待数据门禁。）
- [x] **D3-07/08** 实现 `SpotService`、`CatController`、`SpotController`：API-03～API-08、API-10；Controller 只做绑定与委派。（E-019；公开点过滤、距离排序与在校计数已编码/启动校验，真数据结果待验证。）
- [~] **D4-01/02** 完成真实 `AuthService/AuthController`：PBKDF2 密码校验、安全随机 token、登录/退出与当前用户解析；移除占位状态。（E-019：代码/哈希单测与空库失败登录、未登录 401 实测；库空，正确口令换 token/带 token 请求尚未实测。）
- [~] **D4-03/04** 实现写操作归属 403/未登录 401/不存在 404 与 Jakarta `@Valid` 字段校验；任何人不能越权修改/删除他人档案。（E-019：业务层归属403/404与字段校验有单测；用显式校验避免新增 Maven 依赖，未使用 `@Valid`；真实授权写接口未联调。）
- [~] **D4-05/06** 实现 `POST /api/files/images` Multipart 上传、白名单/大小/空文件校验、UUID 重命名、路径穿越防护与统一错误；返回 `/uploads/...` 相对路径。（E-019：服务单测验证真实写临时目录、重命名/魔数/大小/类型；仅实测未登录 multipart 被401拦截，授权上传待有账号后验收。）
- [~] **D4-07** 创建/编辑档案落库封面与相册相对路径并校验其合法性；详情/列表返回的图片可经静态映射实际访问。（E-019：路径白名单、封面去重、相册保序单测通过；写库与上传回显待有数据后联调。）
- [~] **D4-08/09** 实现 `AmapService` 与 API-11：仅后端读取 `AMAP_WEB_KEY`，总超时≤3s、校验 `status/infocode`、日志脱敏；上游失败仍返回 nearby spots 且 `addressResolved=false`。（E-019：有效 Key 探针返回地址592ms、无效 Key 降级198ms；超时/断网故障注入与带鉴权 API-11 整链未实测。）
- [ ] **D4-10/11** 实测正常 regeo、坏 Key/断网/超时降级、非法经纬度、只返回公开观猫点及 distanceMeters 排序，保存真实 JSON 证据。
- [x] **D4-12/13** 实现 FeedingLog DTO/Service/Controller：API-12/API-13/API-14、仅在校猫可新增投喂、`fedAt` 上限、本人记录过滤、长度校验与分页。（E-019：服务/分页参数/非在校409/未来时间单测通过；真实写库与授权HTTP待数据。）
- [~] **D6-08/09** 实现只读 Thymeleaf 看板 `GET /dashboard/cats`：关键字/在校状态/公开观猫点筛选、计数、分页、空态；不提供任何写入入口。（E-019：模板已实现，真实 HTTP 空态/转义/非法分页和截图通过；有数据行的筛选/计数/分页待验证。）

### 后端验证
- [ ] **D3-11/12** 用课程指定真实工具（Apifox/Postman 待确认）逐项调用登录、档案 CRUD、筛选分页、观猫点、上传、投喂、附近排序；证据含方法/路径、HTTP 状态、响应 JSON。**当前阻塞：用户库为空且本轮禁止写库/造种子，需用户准备账号与测试数据，或确认独立测试数据方案。**
- [ ] **D3-13** 逐项对照 `docs/接口清单.md` 与真实 Controller 映射/DTO/错误码；更新任何必要变更记录与文档。
- [ ] **D4-14** 汇总统一异常、401/403/404/400、成功响应、真实上传与 regeo 成功/降级证据；测试后不留临时进程或测试凭据。

> 2026-12-24 D3/D4/D6 实现记录见 DEVLOG E-019：代码与单测/空库边界内证据已落盘；`[~]` 表示代码已实现但真实授权、写库、有数据或故障注入的验收尚未完成，不等同最终完成。

---

## 3. 前端真实联调与 Android 真机（Mock 之后）

- [x] **D5-INT-01** 按环境切换 `USE_MOCK=false` 并配置当前可达的 `BASE_URL`；保留 Mock 作为可重复演示与离线测试分支，不硬编码生产地址。（v1.9：H5 本机实测；真机地址待真机阶段）
- [~] **D5-INT-02** 真实 Boot 已验证 H5 登录→真实 token→Bearer 受保护数据读取；退出、过期 401 清 token 回登录仍待 H5 回归补证。不再使用固定演示密码绕过真实鉴权。
- [x] **D5-INT-03** 真机返回导航最小修复：详情/编辑共 3 处 `navigateBack()` 改为显式 `{ delta: 1 }`，消除 HBuilderX 标准基座的 `TypeError`；真机点击返回实际回到上一页，完整烟测 5/5 且原生 logcat 无框架异常（DEVLOG E-023）。
- [ ] **D5-09/10** 图鉴/详情/维护改接真实 API-03～API-08：onShow 刷新、错误重试、真实归属错误提示、写后返回看到数据库新值；保存接口截图与页面证据。
- [ ] **D6-01/02** 真机相册/相机选择、真实 `uni.uploadFile` 上传、保存档案与重启回显；数据库只存相对路径，不把本地临时路径冒充上传成功。
- [~] **D5-12** 已替换为 APP-PLUS 原生 `<map>`/AMap markers；真机底图、公开点位与选中卡可见。marker 点击、关联猫跳详情仍待人工回归。
- [~] **D5-13/14** 真机 `uni.getLocation({type:'gcj02'})` 成功及后端附近距离排序已验证（153/242/333/493 m）；越界、拒绝、超时与 regeo 降级仍待实测；失败回校园中心且不清 markers，不把定位当强阻塞。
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
