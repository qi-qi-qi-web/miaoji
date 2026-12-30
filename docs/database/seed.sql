-- 喵籍原始演示数据。只保存 PBKDF2 编码串，不保存明文口令。
-- 演示账号：qiqi / linya / chenyu，公开测试口令均为 demo123。
-- 首次初始化用；INSERT IGNORE 保证重复执行不会覆盖已有档案、编辑或投喂。
SET NAMES utf8mb4;
use train_12024242337;

-- 用户（自主注册写入同一张表，普通用户无角色字段）
INSERT IGNORE INTO `user` (id, username, password_hash, nickname, avatar_path) VALUES (1, 'qiqi', 'pbkdf2_sha256$120000$H75oZ1qKLdCgraPE7EAxeg==$ZyJQY8IVux8eUZ0UbqZNRkTX/0C+v79L3somliKCD28=', '齐同学', NULL);
INSERT IGNORE INTO `user` (id, username, password_hash, nickname, avatar_path) VALUES (2, 'linya', 'pbkdf2_sha256$120000$1sTk73oDpZaWiecuYzCDzA==$dT+5aTwCokEUAmBoAtjE2Id7g2lI3lDzhCvnZZHbjz8=', '林同学', NULL);
INSERT IGNORE INTO `user` (id, username, password_hash, nickname, avatar_path) VALUES (3, 'chenyu', 'pbkdf2_sha256$120000$MDTixfq+l3mXtiBE33LEOQ==$OaUd6ma8o/zOBh+ErJepyy4iB3COCQU+fMpSf0RqwDw=', '陈同学', NULL);

-- 公开观猫点：仅由 SQL 预置，应用不提供新增、修改、删除接口
INSERT IGNORE INTO `spot` (id, name, address, longitude, latitude, radius_m, public_visible, description) VALUES (1, '怀远校区咖啡屋', '怀远校区 · 文萃北街217号', '106.139848', '38.495205', 70, 1, '校区内的咖啡店周边，常有猫在安静角落歇脚；请远观，不追摸、不投喂人类食物。');
INSERT IGNORE INTO `spot` (id, name, address, longitude, latitude, radius_m, public_visible, description) VALUES (2, '菜鸟驿站', '怀远校区 · 8号公寓对面', '106.139560', '38.493220', 60, 1, '同学们取寄快递的必经处，来往较多；请留出通道，不要围堵休息的猫。');
INSERT IGNORE INTO `spot` (id, name, address, longitude, latitude, radius_m, public_visible, description) VALUES (3, '食堂后门小花坛', '怀远校区 · 兰竹苑餐厅后门', '106.140162', '38.494972', 60, 1, '食堂后门的小花坛，常用餐后经过；可远观，不提倡随意投喂人类食物。');
INSERT IGNORE INTO `spot` (id, name, address, longitude, latitude, radius_m, public_visible, description) VALUES (4, '文萃校区图书馆', '文萃校区 · 图书馆', '106.136031', '38.501761', 70, 1, '图书馆外的安静角落，常有猫在绿荫下歇脚；请轻声观察，不追逐。');
INSERT IGNORE INTO `spot` (id, name, address, longitude, latitude, radius_m, public_visible, description) VALUES (5, '文萃校区兰沁苑餐厅', '文萃校区 · 兰沁苑餐厅', '106.132425', '38.503425', 65, 1, '餐厅周边的绿化带，来往同学较多；请在步道外侧轻声观察。');
INSERT IGNORE INTO `spot` (id, name, address, longitude, latitude, radius_m, public_visible, description) VALUES (6, '文萃校区德润楼', '文萃校区 · 德润楼', '106.133725', '38.501925', 60, 1, '教学楼外的安静角落，常有猫在树荫下休息；请勿追逐或惊醒它们。');
INSERT IGNORE INTO `spot` (id, name, address, longitude, latitude, radius_m, public_visible, description) VALUES (7, '贺兰山校区餐厅', '贺兰山校区 · 餐厅', '106.145149', '38.504338', 65, 1, '餐厅周边的开阔绿地，饭点人来人往；请与猫咪保持距离，不妨碍通行。');
INSERT IGNORE INTO `spot` (id, name, address, longitude, latitude, radius_m, public_visible, description) VALUES (8, '贺兰山校区文荟楼', '贺兰山校区 · 文荟楼', '106.146703', '38.504516', 70, 1, '文荟楼外的绿化带，适合远远观察；请保持安静，不打扰猫咪休息。');
INSERT IGNORE INTO `spot` (id, name, address, longitude, latitude, radius_m, public_visible, description) VALUES (9, '贺兰山校区教学楼', '贺兰山校区 · 教学楼', '106.140320', '38.502167', 60, 1, '教学楼附近的草坪与步道，请只远观，不聚集、不追逐。');

-- 六只示例猫：created_by 是首建者；updated_by/编辑留痕在 cat_edit_history，不覆盖首建者
INSERT IGNORE INTO `cat` (id, name, gender, coat_color, personality, friendliness, health_status, sterilized, life_status, relationship_note, story, cover_path, spot_id, created_by, created_at, updated_at) VALUES (101, '橘子', '公', '橘白', '贪吃、慢热、爱贴贴', '亲人', '需观察', 1, '在校', '常驻图书馆南门，和奶盖是好饭搭子', '第一次见是在图书馆南门的银杏树下，它很自然地在台阶上坐下，像在等一份午饭。现在听到开罐头的动静就会小跑过来。最近吃饭有一点慢，已提醒同伴多观察它的口腔情况。', '/uploads/cats/seed_orange.png', 1, 1, '2026-12-19 10:20:00', '2026-12-23 09:18:00');
INSERT IGNORE INTO `cat` (id, name, gender, coat_color, personality, friendliness, health_status, sterilized, life_status, relationship_note, story, cover_path, spot_id, created_by, created_at, updated_at) VALUES (102, '小橘灯', '母', '橘色', '胆大、好奇、爱巡逻', '警惕', '健康', 0, '在校', '常在食堂后门等同学，但不喜欢被突然抱起', '有一双像小橘灯一样亮的眼睛。它喜欢沿着食堂后门的矮墙散步，听到脚步会停下来观察一会儿，再把尾巴翘得高高的。', '/uploads/cats/seed_xiaojudeng.png', 3, 2, '2026-12-18 12:05:00', '2026-12-22 19:02:00');
INSERT IGNORE INTO `cat` (id, name, gender, coat_color, personality, friendliness, health_status, sterilized, life_status, relationship_note, story, cover_path, spot_id, created_by, created_at, updated_at) VALUES (103, '奶盖', '母', '白色', '温柔、安静、慢条斯理', '亲人', '需观察', 1, '在校', '下午常在图书馆南门花坛边晒太阳', '通身雪白，只有耳朵尖有一点点浅橘。它吃饭总是慢条斯理，喜欢在离人群两步远的地方坐下，等一小块鸡肉。', '/uploads/cats/seed_naigai.png', 1, 3, '2026-12-17 15:30:00', '2026-12-21 17:45:00');
INSERT IGNORE INTO `cat` (id, name, gender, coat_color, personality, friendliness, health_status, sterilized, life_status, relationship_note, story, cover_path, spot_id, created_by, created_at, updated_at) VALUES (104, '煤球', '公', '纯黑', '谨慎、机敏、夜行', '怕人', '健康', 1, '在校', '听见脚步会躲进灌木丛，请远远观察', '一身乌黑的短毛，在夜色里只剩一对亮亮的眼睛。它胆子小，适应了图书馆东侧安静的环境，请不要追它，也不要强行靠近。', '/uploads/cats/seed_meiqiu.png', 4, 2, '2026-12-16 21:00:00', '2026-12-20 20:11:00');
INSERT IGNORE INTO `cat` (id, name, gender, coat_color, personality, friendliness, health_status, sterilized, life_status, relationship_note, story, cover_path, spot_id, created_by, created_at, updated_at) VALUES (105, '年糕', '母', '三花', '黏人、话痨、爱晒太阳', '亲人', '健康', 1, '在校', '喜欢在教学楼东门长廊午睡', '三花长毛，像一块软软的年糕，是教学楼东门的长住居民。它喜欢晒着太阳打盹，也会冲着熟悉的人轻轻叫两声。', '/uploads/cats/seed_niangao.png', 2, 1, '2026-12-15 16:10:00', '2026-12-20 16:30:00');
INSERT IGNORE INTO `cat` (id, name, gender, coat_color, personality, friendliness, health_status, sterilized, life_status, relationship_note, story, cover_path, spot_id, created_by, created_at, updated_at) VALUES (106, '橘座', '公', '橘白', '沉稳、淡定、爱吃', '亲人', '健康', 1, '在校', '食堂后门的资深“学长”', '不急不躁的橘白大猫，见到熟悉的人会慢悠悠地走过来坐下。即使被其他小猫抢了先，也依然保持自己的节奏。', '/uploads/cats/seed_juzuo.png', 3, 3, '2026-12-14 08:30:00', '2026-12-19 10:06:00');

-- 相册（封面不入相册；文件来自随包种子插画）
INSERT IGNORE INTO `cat_photo` (id, cat_id, path, caption, sort_order, created_at) VALUES (501, 101, '/uploads/cats/seed_orange_sun.png', '银杏树下的午后', 0, '2026-12-19 10:21:05');
INSERT IGNORE INTO `cat_photo` (id, cat_id, path, caption, sort_order, created_at) VALUES (502, 105, '/uploads/cats/seed_niangao_nap.png', '午后打了个盹', 0, '2026-12-15 16:12:30');

-- 投喂小记：任何已登录同学均可新增，记录人保留真实用户
INSERT IGNORE INTO `feeding_log` (id, cat_id, user_id, food_type, note, photo_path, fed_at, created_at) VALUES (1, 101, 1, '鸡肉罐头', '吃得挺香，碗边留了一点', NULL, '2026-12-23 08:42:00', '2026-12-23 08:43:00');
INSERT IGNORE INTO `feeding_log` (id, cat_id, user_id, food_type, note, photo_path, fed_at, created_at) VALUES (2, 105, 1, '猫草棒', '闻了闻就开心地吃起来', NULL, '2026-12-23 07:55:00', '2026-12-23 07:56:00');
INSERT IGNORE INTO `feeding_log` (id, cat_id, user_id, food_type, note, photo_path, fed_at, created_at) VALUES (3, 101, 2, '猫饭', '食欲正常，旁边有清水', NULL, '2026-12-22 18:05:00', '2026-12-22 18:06:00');
INSERT IGNORE INTO `feeding_log` (id, cat_id, user_id, food_type, note, photo_path, fed_at, created_at) VALUES (4, 102, 1, '湿粮包', '小橘灯有点警觉，放远后才吃', NULL, '2026-12-22 12:10:00', '2026-12-22 12:11:00');
INSERT IGNORE INTO `feeding_log` (id, cat_id, user_id, food_type, note, photo_path, fed_at, created_at) VALUES (5, 105, 1, '猫条', '吃完主动蹭了蹭手', NULL, '2026-12-21 17:35:00', '2026-12-21 17:36:00');
INSERT IGNORE INTO `feeding_log` (id, cat_id, user_id, food_type, note, photo_path, fed_at, created_at) VALUES (6, 101, 1, '冻干小零食', '只吃了两口，有点慢', NULL, '2026-12-21 12:20:00', '2026-12-21 12:21:00');
INSERT IGNORE INTO `feeding_log` (id, cat_id, user_id, food_type, note, photo_path, fed_at, created_at) VALUES (7, 103, 2, '鸡胸肉', '奶盖慢条斯理，吃得干干净净', NULL, '2026-12-21 09:20:00', '2026-12-21 09:21:00');
INSERT IGNORE INTO `feeding_log` (id, cat_id, user_id, food_type, note, photo_path, fed_at, created_at) VALUES (8, 106, 3, '猫粮', '橘座正在认真干饭', NULL, '2026-12-20 08:05:00', '2026-12-20 08:06:00');

-- 初始协作编辑留痕：记录编辑者、改动字段及旧值→新值；创建者仍是 created_by
INSERT IGNORE INTO `cat_edit_history` (id, cat_id, editor_id, changed_fields, change_detail, edited_at) VALUES (1, 101, 2, '健康状况', '健康状况：「健康」→「需观察」', '2026-12-23 09:18:00');
INSERT IGNORE INTO `cat_edit_history` (id, cat_id, editor_id, changed_fields, change_detail, edited_at) VALUES (2, 102, 1, '关系备注', '关系备注：「常在食堂后门等同学」→「常在食堂后门等同学，但不喜欢被突然抱起」', '2026-12-22 19:02:00');
INSERT IGNORE INTO `cat_edit_history` (id, cat_id, editor_id, changed_fields, change_detail, edited_at) VALUES (3, 103, 1, '健康状况', '健康状况：「健康」→「需观察」', '2026-12-21 17:45:00');
INSERT IGNORE INTO `cat_edit_history` (id, cat_id, editor_id, changed_fields, change_detail, edited_at) VALUES (4, 104, 3, '亲人性', '亲人性：「警惕」→「怕人」', '2026-12-20 20:11:00');
INSERT IGNORE INTO `cat_edit_history` (id, cat_id, editor_id, changed_fields, change_detail, edited_at) VALUES (5, 105, 2, '健康状况', '健康状况：「需观察」→「健康」', '2026-12-20 16:30:00');
INSERT IGNORE INTO `cat_edit_history` (id, cat_id, editor_id, changed_fields, change_detail, edited_at) VALUES (6, 106, 1, '性格关键词', '性格关键词：「沉稳、爱吃」→「沉稳、淡定、爱吃」', '2026-12-19 10:06:00');
