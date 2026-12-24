
SET NAMES utf8mb4;

use train_12024242337;

CREATE TABLE `user` (
  `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户主键',
  `username`      VARCHAR(50)  NOT NULL COMMENT '登录名，唯一',
  `password_hash` VARCHAR(255) NOT NULL COMMENT 'PBKDF2-HMAC-SHA256 编码串，不保存明文口令',
  `nickname`      VARCHAR(50)  NOT NULL COMMENT '显示昵称',
  `avatar_path`   VARCHAR(255) NULL     COMMENT '头像相对路径，可为空',
  `created_at`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='登录用户';

CREATE TABLE `spot` (
  `id`             BIGINT        NOT NULL AUTO_INCREMENT COMMENT '观猫点主键',
  `name`           VARCHAR(80)   NOT NULL COMMENT '公开点位名称',
  `address`        VARCHAR(255)  NOT NULL COMMENT '面向同学的粗略地址',
  `longitude`      DECIMAL(10,6) NOT NULL COMMENT 'GCJ-02 经度',
  `latitude`       DECIMAL(10,6) NOT NULL COMMENT 'GCJ-02 纬度',
  `radius_m`       INT           NOT NULL DEFAULT 80 COMMENT '公开显示半径（米）',
  `public_visible` TINYINT(1)    NOT NULL DEFAULT 1 COMMENT '1公开；0隐藏',
  `description`    VARCHAR(500)  NULL     COMMENT '观猫提示与保护说明',
  `created_at`     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_spot_name` (`name`),
  CONSTRAINT `chk_spot_longitude` CHECK (`longitude` BETWEEN -180.000000 AND 180.000000),
  CONSTRAINT `chk_spot_latitude`  CHECK (`latitude`  BETWEEN  -90.000000 AND  90.000000),
  CONSTRAINT `chk_spot_radius`    CHECK (`radius_m` BETWEEN 20 AND 500),
  CONSTRAINT `chk_spot_visible`   CHECK (`public_visible` IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='公开观猫点（粗略位置）';

CREATE TABLE `cat` (
  `id`                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '猫咪档案主键',
  `name`              VARCHAR(30)  NOT NULL COMMENT '猫名，1–30 个字符',
  `gender`            VARCHAR(10)  NOT NULL DEFAULT '未知' COMMENT '公/母/未知',
  `coat_color`        VARCHAR(50)  NOT NULL COMMENT '毛色与外观摘要',
  `personality`       VARCHAR(255) NULL     COMMENT '性格描述',
  `friendliness`      VARCHAR(10)  NOT NULL DEFAULT '未知' COMMENT '亲人/可接近/警惕/怕人/未知',
  `health_status`     VARCHAR(10)  NOT NULL DEFAULT '未知' COMMENT '健康/需观察/治疗中/未知',
  `sterilized`        TINYINT(1)   NOT NULL DEFAULT 0 COMMENT '是否绝育：0否1是',
  `life_status`       VARCHAR(10)  NOT NULL DEFAULT '在校' COMMENT '在校/毕业/休学/喵星',
  `relationship_note` VARCHAR(500) NULL     COMMENT '猫际关系文字，不做关系图谱',
  `story`             TEXT         NULL     COMMENT '校园故事与观察记录',
  `cover_path`        VARCHAR(255) NOT NULL COMMENT '封面图片相对路径（/uploads/...）',
  `spot_id`           BIGINT       NULL     COMMENT '公开观猫点；NULL 表示不上地图',
  `created_by`        BIGINT       NOT NULL COMMENT '建档用户',
  `created_at`        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at`        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '最后更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_cat_spot_id` (`spot_id`),
  KEY `idx_cat_created_by` (`created_by`),
  KEY `idx_cat_life_status` (`life_status`),
  KEY `idx_cat_name` (`name`),
  CONSTRAINT `fk_cat_spot` FOREIGN KEY (`spot_id`) REFERENCES `spot` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT,
  CONSTRAINT `fk_cat_creator` FOREIGN KEY (`created_by`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chk_cat_gender`       CHECK (`gender` IN ('公', '母', '未知')),
  CONSTRAINT `chk_cat_friendliness` CHECK (`friendliness` IN ('亲人', '可接近', '警惕', '怕人', '未知')),
  CONSTRAINT `chk_cat_health`       CHECK (`health_status` IN ('健康', '需观察', '治疗中', '未知')),
  CONSTRAINT `chk_cat_life_status`  CHECK (`life_status` IN ('在校', '毕业', '休学', '喵星')),
  CONSTRAINT `chk_cat_sterilized`   CHECK (`sterilized` IN (0, 1))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='猫咪档案';

CREATE TABLE `cat_edit_history` (
  `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '编辑记录主键，只追加',
  `cat_id`         BIGINT       NOT NULL COMMENT '被编辑的猫咪档案',
  `editor_id`      BIGINT       NOT NULL COMMENT '实际执行编辑的登录用户',
  `changed_fields` VARCHAR(500) NOT NULL COMMENT '本次改动字段标签，顿号分隔；无改动记“未修改字段”',
  `change_detail`  TEXT         NOT NULL COMMENT '改动明细：字段「旧值」→「新值」，每行一项',
  `edited_at`      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '编辑提交时间',
  PRIMARY KEY (`id`),
  KEY `idx_cat_edit_history_cat_time` (`cat_id`, `edited_at`),
  KEY `idx_cat_edit_history_editor` (`editor_id`),
  CONSTRAINT `fk_cat_edit_history_cat` FOREIGN KEY (`cat_id`) REFERENCES `cat` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_cat_edit_history_editor` FOREIGN KEY (`editor_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='猫咪档案协作编辑留痕（不可改删）';

CREATE TABLE `cat_photo` (
  `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '照片主键',
  `cat_id`     BIGINT       NOT NULL COMMENT '所属猫咪',
  `path`       VARCHAR(255) NOT NULL COMMENT '图片相对路径（/uploads/...）',
  `caption`    VARCHAR(100) NULL     COMMENT '照片说明',
  `sort_order` INT          NOT NULL DEFAULT 0 COMMENT '升序展示顺序',
  `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`id`),
  KEY `idx_cat_photo_cat_order` (`cat_id`, `sort_order`),
  CONSTRAINT `fk_cat_photo_cat` FOREIGN KEY (`cat_id`) REFERENCES `cat` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='猫咪相册（一猫多图，不含封面）';

CREATE TABLE `feeding_log` (
  `id`         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '投喂小记主键',
  `cat_id`     BIGINT       NOT NULL COMMENT '被投喂的猫',
  `user_id`    BIGINT       NOT NULL COMMENT '记录人',
  `food_type`  VARCHAR(30)  NOT NULL COMMENT '食物类型或简短描述',
  `note`       VARCHAR(500) NULL     COMMENT '补充观察',
  `photo_path` VARCHAR(255) NULL     COMMENT '可选图片相对路径',
  `fed_at`     DATETIME     NOT NULL COMMENT '投喂发生时间（yyyy-MM-dd HH:mm:ss）',
  `created_at` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录写入时间',
  PRIMARY KEY (`id`),
  KEY `idx_feeding_cat_time` (`cat_id`, `fed_at`),
  KEY `idx_feeding_user_time` (`user_id`, `created_at`),
  CONSTRAINT `fk_feeding_cat` FOREIGN KEY (`cat_id`) REFERENCES `cat` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT,
  CONSTRAINT `fk_feeding_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='附属投喂小记';
