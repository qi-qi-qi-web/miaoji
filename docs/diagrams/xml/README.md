# v1.2 图示 XML 交付说明

本目录是本次「自主注册 + 全员协作编辑留痕」变更对应的可编辑图示源，不包含导出的 PNG/PDF，也不需要构建或运行代码即可打开。

## 文件

| XML 文件 | 内容 | 本次更新要点 |
|---|---|---|
| `ER图-v1.2.xml` | 六实体逻辑/物理模型 | 新增 `cat_edit_history` 及字段字典；保留 `cat.created_by` 作为建档者；历史表 `editor_id` 记录实际修改人 |
| `系统总体架构图-v1.2.xml` | 端到端分层架构 | AuthService 增加注册；CatService 全员协作更新与事务留痕；响应展示编辑历史 |
| `功能架构图-v1.2.xml` | App 目录与后端分层 | F01 登录/注册；F03 详情+编辑记录；F04/F07 协作表单；新增历史 DTO/Repository |
| `业务流程图-v1.2.xml` | 核心业务闭环 | 注册即登录；任意登录同学编辑；保存档案与追加历史同一事务；仅建档者删除；删除级联清历史 |
| `请求生命周期时序图-v1.2.xml` | 一次已登录保存档案请求 | Bearer token 解析实际编辑者；Controller→Service→Repository→MySQL；历史和档案在事务中提交后返回 |

## 如何手动导出

1. 在浏览器打开 [diagrams.net](https://app.diagrams.net/) 或桌面版 draw.io，选择 **文件 → 导入从 → 设备**，打开任意 `*-v1.2.xml`（根节点为 `<mxfile>`，每份只有一个 `<diagram>`，可用 draw.io 原生编辑）。
2. 逐份检查换行、字体和整体版式；如本机缺字体，可在 draw.io 选择 **编辑 → 选择全部 → 字体 → Microsoft YaHei / 微软雅黑**。ER 表是多行 HTML 标签，建议使用 draw.io 桌面版或最新网页版。
3. 手动导出 PNG/SVG：推荐 ER 与流程图宽约 1600–2000 px，系统图/功能架构约 1400–1600 px；随后按《需求分析与系统设计文档》对应“【图示占位】”块的说明替换。文档占位块标注了图1–图5及各自 XML 文件。
4. 旧版 v1.1 的 `.dot` 与 PNG 仅留在仓库作上一版基线；v1.2 图示以本目录 XML 为准，不把旧 PNG 冒充新图。

## 数据模型口径（与 `docs/database/schema.sql`、JPA 实体一致）

- `user`：1—N `cat`（`created_by`，建档者）；1—N `feeding_log`；1—N `cat_edit_history.editor_id`。
- `spot`：0—N `cat`；`cat.spot_id` 可空，只读预置，不新增公开点位写接口。
- `cat`：1—N `cat_photo`（相册，封面另存 `cat.cover_path`）；1—N `feeding_log`；1—N `cat_edit_history`。
- `cat_edit_history`：`id` 自增主键、`cat_id` 非空外键（`ON DELETE CASCADE`）、`editor_id` 非空外键（`ON DELETE RESTRICT`）、`changed_fields` VARCHAR(500) 由顿号分隔的改动字段标签、`change_detail` TEXT 逐行“字段：「旧值」→「新值」”摘要、`edited_at` DATETIME；展示时通过 `editor_id` 关联用户当前昵称，不保存昵称快照或旧文件二进制。
- 留痕范围是档案主表业务字段、封面/相册路径与公开点；投喂记录独立保存，不复制进每次档案差异。新建档案本身不写初始历史；首次保存修改后产生历史。未改字段点击保存也写“未修改字段”；历史表应用层只追加，无更新/删除接口，随档案删除清理。
- 旧 `created_by` 不迁移：历史数据保留原创建者，已有档案自然可由任意已登录用户协作编辑。

## 维护提示

- XML 由 `.local-secrets/build/make_v12_drawio.py` 生成（工作区内部工具，不入库）；直接手改 XML 后再运行生成器会覆盖，请先另存或修改生成器。
- `*.xml` 中不含真实数据库口令、高德 Key、Token 或签名文件。真实配置只放在被忽略的 `.local-secrets/` / `application-local.properties`。
