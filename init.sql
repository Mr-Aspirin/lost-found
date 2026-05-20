-- lost-found demo reset + seed script
-- 用途：
-- 1. 建库建表
-- 2. 清空旧数据
-- 3. 插入一批可重复执行的演示数据
--
-- 执行示例：
-- Get-Content -Raw D:\Projects\lost-found\init.sql | docker exec -i lost-found-mysql mysql -uroot -p123456
--
-- 演示账号（密码统一为 123456）：
-- admin01 / 123456
-- admin02 / 123456
-- student01 ~ student06 / 123456

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE DATABASE IF NOT EXISTS lost_found_user DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS lost_found_clue DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS lost_found_audit DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS lost_found_subscription DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS lost_found_notification DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE lost_found_user;
DROP TABLE IF EXISTS user_role;
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(64) NOT NULL,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(64) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_user_username UNIQUE (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE user_role (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    role_code VARCHAR(32) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_user_role UNIQUE (user_id, role_code),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES `user` (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `user` (id, username, password, nickname, status, created_at, updated_at) VALUES
(1, 'admin01',   '$2a$10$erBNpbcJ/Aer/X3.U408xOdiaE4lrKMI5cH8iPBiwrFmWapMpD01S', '系统管理员', 'ACTIVE', '2026-05-20 09:00:00', '2026-05-20 09:00:00'),
(2, 'student01', '$2a$10$erBNpbcJ/Aer/X3.U408xOdiaE4lrKMI5cH8iPBiwrFmWapMpD01S', '小林',       'ACTIVE', '2026-05-20 09:10:00', '2026-05-20 09:10:00'),
(3, 'student02', '$2a$10$erBNpbcJ/Aer/X3.U408xOdiaE4lrKMI5cH8iPBiwrFmWapMpD01S', '小周',       'ACTIVE', '2026-05-20 09:11:00', '2026-05-20 09:11:00'),
(4, 'student03', '$2a$10$erBNpbcJ/Aer/X3.U408xOdiaE4lrKMI5cH8iPBiwrFmWapMpD01S', '小陈',       'ACTIVE', '2026-05-20 09:12:00', '2026-05-20 09:12:00'),
(5, 'student04', '$2a$10$erBNpbcJ/Aer/X3.U408xOdiaE4lrKMI5cH8iPBiwrFmWapMpD01S', '小赵',       'ACTIVE', '2026-05-20 09:13:00', '2026-05-20 09:13:00'),
(6, 'student05', '$2a$10$erBNpbcJ/Aer/X3.U408xOdiaE4lrKMI5cH8iPBiwrFmWapMpD01S', '小孙',       'ACTIVE', '2026-05-20 09:14:00', '2026-05-20 09:14:00'),
(7, 'student06', '$2a$10$erBNpbcJ/Aer/X3.U408xOdiaE4lrKMI5cH8iPBiwrFmWapMpD01S', '小吴',       'ACTIVE', '2026-05-20 09:15:00', '2026-05-20 09:15:00'),
(8, 'admin02',   '$2a$10$erBNpbcJ/Aer/X3.U408xOdiaE4lrKMI5cH8iPBiwrFmWapMpD01S', '审核老师',   'ACTIVE', '2026-05-20 09:16:00', '2026-05-20 09:16:00');

INSERT INTO user_role (id, user_id, role_code, created_at) VALUES
(1, 1, 'ADMIN', '2026-05-20 09:00:00'),
(2, 1, 'USER',  '2026-05-20 09:00:00'),
(3, 2, 'USER',  '2026-05-20 09:10:00'),
(4, 3, 'USER',  '2026-05-20 09:11:00'),
(5, 4, 'USER',  '2026-05-20 09:12:00'),
(6, 5, 'USER',  '2026-05-20 09:13:00'),
(7, 6, 'USER',  '2026-05-20 09:14:00'),
(8, 7, 'USER',  '2026-05-20 09:15:00'),
(9, 8, 'ADMIN', '2026-05-20 09:16:00'),
(10, 8, 'USER', '2026-05-20 09:16:00');

USE lost_found_clue;
DROP TABLE IF EXISTS clue_like;
DROP TABLE IF EXISTS clue;

CREATE TABLE clue (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(128) NOT NULL,
    clue_type VARCHAR(32) NOT NULL,
    category VARCHAR(64) NOT NULL,
    location VARCHAR(128) NOT NULL,
    description TEXT NOT NULL,
    tags VARCHAR(255),
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    like_count INT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_clue_user_id (user_id),
    KEY idx_clue_status (status),
    KEY idx_clue_location (location),
    KEY idx_clue_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE clue_like (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    clue_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_clue_like UNIQUE (clue_id, user_id),
    CONSTRAINT fk_clue_like_clue FOREIGN KEY (clue_id) REFERENCES clue (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO clue (id, user_id, title, clue_type, category, location, description, tags, status, like_count, created_at, updated_at) VALUES
(1, 2, '图书馆丢失黑色钱包',         'LOST',  '日用品', '图书馆一楼自习区',  '黑色短款钱包，内有校园卡和少量现金，如有拾到请联系我。',                         '钱包,校园卡,黑色',        'PUBLISHED', 2, '2026-05-20 10:00:00', '2026-05-20 10:20:00'),
(2, 3, '图书馆捡到校园卡',           'FOUND', '证件',   '图书馆服务台',      '在图书馆服务台附近捡到一张校园卡，卡套是蓝色的。',                                     '校园卡,证件,图书馆',      'PUBLISHED', 1, '2026-05-20 10:30:00', '2026-05-20 10:45:00'),
(3, 4, '教学楼寻找蓝牙耳机仓',       'LOST',  '数码',   '二教 302',          '上午上课后发现耳机仓不见了，颜色是白色，可能掉在座位附近。',                           '耳机,蓝牙耳机,白色',      'PENDING',   0, '2026-05-20 11:00:00', '2026-05-20 11:00:00'),
(4, 2, '代考资料转让线索',           'LEAD',  '学习',   '宿舍楼下',          '有人私下传播代考资料，内容不适合在线索墙发布。',                                         '代考,资料',               'REJECTED',  0, '2026-05-20 11:20:00', '2026-05-20 11:35:00'),
(5, 3, '在食堂看到灰色电脑包',       'SEEN',  '数码',   '一食堂二楼',        '中午在一食堂二楼靠窗位置看到一个灰色电脑包，像是被人遗落。',                             '电脑包,食堂,灰色',        'RESOLVED',  1, '2026-05-20 12:10:00', '2026-05-20 13:30:00'),
(6, 4, '操场旁捡到雨伞无人认领',     'FOUND', '日用品', '东操场看台',        '一把深蓝色长柄雨伞已经放了两天，还没人来认领。',                                         '雨伞,深蓝色,操场',        'EXPIRED',   0, '2026-05-18 17:00:00', '2026-05-20 08:00:00'),
(7, 2, '宿舍楼下看到快递包裹散落',   'LEAD',  '其他',   '3 号宿舍楼门口',   '有几个快递包裹散落在宿舍楼门口，可能有人拿漏了。',                                       '快递,宿舍,包裹',          'PUBLISHED', 1, '2026-05-20 14:00:00', '2026-05-21 00:57:00'),
(8, 5, '实验楼门口遗失白色水杯',     'LOST',  '日用品', '实验楼 A 栋门口',  '白色保温杯，杯身有蓝色贴纸，可能落在实验楼门口长椅附近。',                               '水杯,保温杯,实验楼',      'PUBLISHED', 2, '2026-05-20 15:00:00', '2026-05-20 15:35:00'),
(9, 6, '教学区捡到机械键盘收纳袋',   'FOUND', '数码',   '一教 105 讲台旁',  '黑色机械键盘收纳袋，里面没有键盘，外层有一个白色贴纸。',                                 '键盘,收纳袋,黑色',        'PUBLISHED', 1, '2026-05-20 15:20:00', '2026-05-20 15:45:00'),
(10, 7, '快递站附近看到学生证',      'SEEN',  '证件',   '菜鸟驿站门口',     '晚饭后在快递站附近地上看到一张学生证，没有敢乱动。',                                       '学生证,快递站,证件',      'PUBLISHED', 0, '2026-05-20 16:00:00', '2026-05-20 16:10:00'),
(11, 5, '操场看台丢失运动手环',      'LOST',  '数码',   '西操场看台第三排', '黑色运动手环，腕带内侧刻了名字缩写，昨晚跑步后发现不见。',                                 '手环,运动,黑色',          'PUBLISHED', 3, '2026-05-20 19:20:00', '2026-05-20 20:00:00'),
(12, 6, '南门捡到宿舍门禁卡',        'FOUND', '证件',   '学校南门保安亭',   '门禁卡套是透明的，卡面贴了一个卡通贴纸，已暂时保管。',                                   '门禁卡,宿舍卡,南门',      'PUBLISHED', 1, '2026-05-20 20:10:00', '2026-05-20 20:25:00'),
(13, 7, '食堂自助区看到蓝色饭卡套',  'LEAD',  '证件',   '二食堂自助餐区',   '有人把蓝色饭卡套落在调料台边上，里面可能还有卡。',                                         '饭卡,卡套,蓝色',          'PUBLISHED', 0, '2026-05-20 20:30:00', '2026-05-20 20:38:00'),
(14, 3, '宿舍楼大厅寻找平板电脑',    'LOST',  '数码',   '5 号宿舍楼大厅',   '银色平板电脑，深灰色保护壳，下午回宿舍路上可能落在大厅沙发。',                             '平板,宿舍,银色',          'PENDING',   0, '2026-05-20 21:10:00', '2026-05-20 21:10:00'),
(15, 4, '行政楼前捡到车钥匙',        'FOUND', '其他',   '行政楼前台阶',     '一串带红色绳结的钥匙，上面有电动车遥控器。',                                               '钥匙,车钥匙,红色绳结',    'PUBLISHED', 0, '2026-05-20 21:40:00', '2026-05-20 21:55:00');

INSERT INTO clue_like (id, clue_id, user_id, created_at) VALUES
(1, 1, 3, '2026-05-20 10:25:00'),
(2, 1, 4, '2026-05-20 10:26:00'),
(3, 2, 2, '2026-05-20 10:50:00'),
(4, 5, 2, '2026-05-20 12:20:00'),
(5, 7, 3, '2026-05-20 14:30:00'),
(6, 8, 2, '2026-05-20 15:40:00'),
(7, 8, 6, '2026-05-20 15:45:00'),
(8, 9, 5, '2026-05-20 15:50:00'),
(9, 11, 2, '2026-05-20 19:40:00'),
(10, 11, 3, '2026-05-20 19:42:00'),
(11, 11, 7, '2026-05-20 19:44:00'),
(12, 12, 4, '2026-05-20 20:28:00');

USE lost_found_audit;
DROP TABLE IF EXISTS audit_record;
DROP TABLE IF EXISTS sensitive_word;

CREATE TABLE sensitive_word (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    word VARCHAR(128) NOT NULL,
    enabled TINYINT NOT NULL DEFAULT 1,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_sensitive_word UNIQUE (word)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE audit_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    clue_id BIGINT NOT NULL,
    submitter_user_id BIGINT NOT NULL,
    title VARCHAR(128) NOT NULL,
    clue_type VARCHAR(32) NOT NULL,
    category VARCHAR(64) NOT NULL,
    location VARCHAR(128) NOT NULL,
    description TEXT NOT NULL,
    tags VARCHAR(255),
    current_status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    audit_status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    audit_reason VARCHAR(255),
    auditor_user_id BIGINT,
    sensitive_hit_words VARCHAR(255),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    audited_at DATETIME NULL,
    CONSTRAINT uk_audit_record_clue UNIQUE (clue_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO sensitive_word (id, word, enabled, created_at, updated_at) VALUES
(1, '诈骗',   1, '2026-05-20 09:00:00', '2026-05-20 09:00:00'),
(2, '外挂',   1, '2026-05-20 09:00:00', '2026-05-20 09:00:00'),
(3, '代考',   1, '2026-05-20 09:00:00', '2026-05-20 09:00:00'),
(4, '违禁品', 1, '2026-05-20 09:00:00', '2026-05-20 09:00:00'),
(5, '黄牛',   1, '2026-05-20 09:00:00', '2026-05-20 09:00:00'),
(6, '刷单',   1, '2026-05-20 09:00:00', '2026-05-20 09:00:00');

INSERT INTO audit_record (id, clue_id, submitter_user_id, title, clue_type, category, location, description, tags, current_status, audit_status, audit_reason, auditor_user_id, sensitive_hit_words, created_at, updated_at, audited_at) VALUES
(1, 1, 2, '图书馆丢失黑色钱包',         'LOST',  '日用品', '图书馆一楼自习区',  '黑色短款钱包，内有校园卡和少量现金，如有拾到请联系我。',                         '钱包,校园卡,黑色',        'PUBLISHED', 'APPROVED', '信息完整，审核通过',                         1, NULL,     '2026-05-20 10:00:10', '2026-05-20 10:18:00', '2026-05-20 10:18:00'),
(2, 2, 3, '图书馆捡到校园卡',           'FOUND', '证件',   '图书馆服务台',      '在图书馆服务台附近捡到一张校园卡，卡套是蓝色的。',                                     '校园卡,证件,图书馆',      'PUBLISHED', 'APPROVED', '信息清晰，允许发布',                         1, NULL,     '2026-05-20 10:30:10', '2026-05-20 10:42:00', '2026-05-20 10:42:00'),
(3, 3, 4, '教学楼寻找蓝牙耳机仓',       'LOST',  '数码',   '二教 302',          '上午上课后发现耳机仓不见了，颜色是白色，可能掉在座位附近。',                           '耳机,蓝牙耳机,白色',      'PENDING',   'PENDING',  NULL,                                           NULL, NULL,     '2026-05-20 11:00:10', '2026-05-20 11:00:10', NULL),
(4, 4, 2, '代考资料转让线索',           'LEAD',  '学习',   '宿舍楼下',          '有人私下传播代考资料，内容不适合在线索墙发布。',                                         '代考,资料',               'REJECTED',  'REJECTED', '命中敏感词: 代考; 内容违规，不允许发布',      1, '代考',    '2026-05-20 11:20:10', '2026-05-20 11:34:00', '2026-05-20 11:34:00'),
(5, 5, 3, '在食堂看到灰色电脑包',       'SEEN',  '数码',   '一食堂二楼',        '中午在一食堂二楼靠窗位置看到一个灰色电脑包，像是被人遗落。',                             '电脑包,食堂,灰色',        'RESOLVED',  'APPROVED', '审核通过，后续已被失主确认',                 1, NULL,     '2026-05-20 12:10:10', '2026-05-20 13:30:00', '2026-05-20 12:18:00'),
(6, 6, 4, '操场旁捡到雨伞无人认领',     'FOUND', '日用品', '东操场看台',        '一把深蓝色长柄雨伞已经放了两天，还没人来认领。',                                         '雨伞,深蓝色,操场',        'EXPIRED',   'APPROVED', '审核通过，线索已过期',                       1, NULL,     '2026-05-18 17:00:10', '2026-05-20 08:00:00', '2026-05-18 17:10:00'),
(7, 7, 2, '宿舍楼下看到快递包裹散落',   'LEAD',  '其他',   '3 号宿舍楼门口',   '有几个快递包裹散落在宿舍楼门口，可能有人拿漏了。',                                       '快递,宿舍,包裹',          'PUBLISHED', 'APPROVED', '线索有效，允许发布',                         1, NULL,     '2026-05-20 14:00:10', '2026-05-20 14:18:00', '2026-05-20 14:18:00'),
(8, 8, 5, '实验楼门口遗失白色水杯',     'LOST',  '日用品', '实验楼 A 栋门口',  '白色保温杯，杯身有蓝色贴纸，可能落在实验楼门口长椅附近。',                               '水杯,保温杯,实验楼',      'PUBLISHED', 'APPROVED', '地点和物品特征明确，审核通过',               8, NULL,     '2026-05-20 15:00:10', '2026-05-20 15:18:00', '2026-05-20 15:18:00'),
(9, 9, 6, '教学区捡到机械键盘收纳袋',   'FOUND', '数码',   '一教 105 讲台旁',  '黑色机械键盘收纳袋，里面没有键盘，外层有一个白色贴纸。',                                 '键盘,收纳袋,黑色',        'PUBLISHED', 'APPROVED', '描述完整，允许发布',                         8, NULL,     '2026-05-20 15:20:10', '2026-05-20 15:33:00', '2026-05-20 15:33:00'),
(10, 10, 7, '快递站附近看到学生证',     'SEEN',  '证件',   '菜鸟驿站门口',     '晚饭后在快递站附近地上看到一张学生证，没有敢乱动。',                                       '学生证,快递站,证件',      'PUBLISHED', 'APPROVED', '线索表述清楚，允许发布',                     1, NULL,     '2026-05-20 16:00:10', '2026-05-20 16:09:00', '2026-05-20 16:09:00'),
(11, 11, 5, '操场看台丢失运动手环',     'LOST',  '数码',   '西操场看台第三排', '黑色运动手环，腕带内侧刻了名字缩写，昨晚跑步后发现不见。',                                 '手环,运动,黑色',          'PUBLISHED', 'APPROVED', '信息完整，审核通过',                         8, NULL,     '2026-05-20 19:20:10', '2026-05-20 19:36:00', '2026-05-20 19:36:00'),
(12, 12, 6, '南门捡到宿舍门禁卡',       'FOUND', '证件',   '学校南门保安亭',   '门禁卡套是透明的，卡面贴了一个卡通贴纸，已暂时保管。',                                   '门禁卡,宿舍卡,南门',      'PUBLISHED', 'APPROVED', '可辅助失主快速确认，审核通过',               1, NULL,     '2026-05-20 20:10:10', '2026-05-20 20:22:00', '2026-05-20 20:22:00'),
(13, 13, 7, '食堂自助区看到蓝色饭卡套', 'LEAD',  '证件',   '二食堂自助餐区',   '有人把蓝色饭卡套落在调料台边上，里面可能还有卡。',                                         '饭卡,卡套,蓝色',          'PUBLISHED', 'APPROVED', '线索有效，允许发布',                         8, NULL,     '2026-05-20 20:30:10', '2026-05-20 20:37:00', '2026-05-20 20:37:00'),
(14, 14, 3, '宿舍楼大厅寻找平板电脑',   'LOST',  '数码',   '5 号宿舍楼大厅',   '银色平板电脑，深灰色保护壳，下午回宿舍路上可能落在大厅沙发。',                             '平板,宿舍,银色',          'PENDING',   'PENDING',  NULL,                                           NULL, NULL,     '2026-05-20 21:10:10', '2026-05-20 21:10:10', NULL),
(15, 15, 4, '行政楼前捡到车钥匙',       'FOUND', '其他',   '行政楼前台阶',     '一串带红色绳结的钥匙，上面有电动车遥控器。',                                               '钥匙,车钥匙,红色绳结',    'PUBLISHED', 'APPROVED', '特征明显，允许发布',                         1, NULL,     '2026-05-20 21:40:10', '2026-05-20 21:52:00', '2026-05-20 21:52:00');

USE lost_found_subscription;
DROP TABLE IF EXISTS subscription_match_record;
DROP TABLE IF EXISTS subscription;

CREATE TABLE subscription (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    keyword VARCHAR(128),
    location VARCHAR(128),
    category VARCHAR(64),
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_subscription_user_id (user_id),
    KEY idx_subscription_keyword (keyword),
    KEY idx_subscription_location (location),
    KEY idx_subscription_category (category)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE subscription_match_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    subscription_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    clue_id BIGINT NOT NULL,
    clue_title VARCHAR(128) NOT NULL,
    clue_type VARCHAR(32) NOT NULL,
    category VARCHAR(64),
    location VARCHAR(128),
    matched_fields VARCHAR(128) NOT NULL,
    notification_created TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_subscription_match UNIQUE (subscription_id, clue_id),
    KEY idx_subscription_match_user_id (user_id),
    KEY idx_subscription_match_clue_id (clue_id),
    CONSTRAINT fk_subscription_match_subscription FOREIGN KEY (subscription_id) REFERENCES subscription (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO subscription (id, user_id, keyword, location, category, created_at, updated_at) VALUES
(1, 3, '校园卡',   '图书馆',     '证件',   '2026-05-20 10:05:00', '2026-05-20 10:05:00'),
(2, 4, '钱包',     '图书馆',     '日用品', '2026-05-20 10:06:00', '2026-05-20 10:06:00'),
(3, 2, '耳机',     '二教',       '数码',   '2026-05-20 10:07:00', '2026-05-20 10:07:00'),
(4, 5, '水杯',     '实验楼',     '日用品', '2026-05-20 14:40:00', '2026-05-20 14:40:00'),
(5, 6, '门禁卡',   '南门',       '证件',   '2026-05-20 18:50:00', '2026-05-20 18:50:00'),
(6, 7, '快递',     '宿舍楼',     '其他',   '2026-05-20 19:10:00', '2026-05-20 19:10:00'),
(7, 2, '手环',     '操场',       '数码',   '2026-05-20 19:15:00', '2026-05-20 19:15:00'),
(8, 3, '钥匙',     '行政楼',     '其他',   '2026-05-20 21:00:00', '2026-05-20 21:00:00');

INSERT INTO subscription_match_record (id, subscription_id, user_id, clue_id, clue_title, clue_type, category, location, matched_fields, notification_created, created_at) VALUES
(1, 1, 3, 2,  '图书馆捡到校园卡',         'FOUND', '证件',   '图书馆服务台',      'keyword,location,category', 1, '2026-05-20 10:43:00'),
(2, 2, 4, 1,  '图书馆丢失黑色钱包',       'LOST',  '日用品', '图书馆一楼自习区',  'keyword,location,category', 1, '2026-05-20 10:19:00'),
(3, 3, 2, 3,  '教学楼寻找蓝牙耳机仓',     'LOST',  '数码',   '二教 302',          'keyword,location,category', 0, '2026-05-20 11:01:00'),
(4, 4, 5, 8,  '实验楼门口遗失白色水杯',   'LOST',  '日用品', '实验楼 A 栋门口',  'keyword,location,category', 1, '2026-05-20 15:19:00'),
(5, 5, 6, 12, '南门捡到宿舍门禁卡',       'FOUND', '证件',   '学校南门保安亭',   'keyword,location,category', 1, '2026-05-20 20:23:00'),
(6, 6, 7, 7,  '宿舍楼下看到快递包裹散落', 'LEAD',  '其他',   '3 号宿舍楼门口',   'keyword,location',          1, '2026-05-20 14:19:00'),
(7, 7, 2, 11, '操场看台丢失运动手环',     'LOST',  '数码',   '西操场看台第三排', 'keyword,location,category', 1, '2026-05-20 19:37:00'),
(8, 8, 3, 15, '行政楼前捡到车钥匙',       'FOUND', '其他',   '行政楼前台阶',     'keyword,location,category', 1, '2026-05-20 21:53:00');

USE lost_found_notification;
DROP TABLE IF EXISTS notification;

CREATE TABLE notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    type VARCHAR(64) NOT NULL,
    title VARCHAR(128) NOT NULL,
    content VARCHAR(500) NOT NULL,
    related_clue_id BIGINT,
    read_status TINYINT NOT NULL DEFAULT 0,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    read_at DATETIME NULL,
    KEY idx_notification_user_id (user_id),
    KEY idx_notification_user_read (user_id, read_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO notification (id, user_id, type, title, content, related_clue_id, read_status, created_at, read_at) VALUES
(1,  2, 'AUDIT_RESULT',       '线索审核结果通知',   '你发布的线索《图书馆丢失黑色钱包》已审核通过，原因: 信息完整，审核通过',                         1, 1, '2026-05-20 10:18:10', '2026-05-20 10:40:00'),
(2,  3, 'SUBSCRIPTION_MATCH', '订阅线索匹配提醒', '线索《图书馆捡到校园卡》已发布，匹配到你的订阅条件: keyword、location、category',               2, 0, '2026-05-20 10:43:10', NULL),
(3,  2, 'AUDIT_RESULT',       '线索审核结果通知',   '你发布的线索《代考资料转让线索》已审核驳回，原因: 命中敏感词: 代考; 内容违规，不允许发布',     4, 0, '2026-05-20 11:34:10', NULL),
(4,  4, 'SUBSCRIPTION_MATCH', '订阅线索匹配提醒', '线索《图书馆丢失黑色钱包》已发布，匹配到你的订阅条件: keyword、location、category',             1, 0, '2026-05-20 10:19:10', NULL),
(5,  3, 'AUDIT_RESULT',       '线索审核结果通知',   '你发布的线索《在食堂看到灰色电脑包》已审核通过，原因: 审核通过，后续已被失主确认',             5, 1, '2026-05-20 12:18:10', '2026-05-20 13:35:00'),
(6,  5, 'AUDIT_RESULT',       '线索审核结果通知',   '你发布的线索《实验楼门口遗失白色水杯》已审核通过，原因: 地点和物品特征明确，审核通过',         8, 0, '2026-05-20 15:18:10', NULL),
(7,  6, 'SUBSCRIPTION_MATCH', '订阅线索匹配提醒', '线索《南门捡到宿舍门禁卡》已发布，匹配到你的订阅条件: keyword、location、category',             12, 0, '2026-05-20 20:23:10', NULL),
(8,  7, 'SUBSCRIPTION_MATCH', '订阅线索匹配提醒', '线索《宿舍楼下看到快递包裹散落》已发布，匹配到你的订阅条件: keyword、location',                 7, 0, '2026-05-20 14:19:10', NULL),
(9,  2, 'SUBSCRIPTION_MATCH', '订阅线索匹配提醒', '线索《操场看台丢失运动手环》已发布，匹配到你的订阅条件: keyword、location、category',             11, 0, '2026-05-20 19:37:10', NULL),
(10, 3, 'SUBSCRIPTION_MATCH', '订阅线索匹配提醒', '线索《行政楼前捡到车钥匙》已发布，匹配到你的订阅条件: keyword、location、category',               15, 1, '2026-05-20 21:53:10', '2026-05-20 22:10:00'),
(11, 4, 'AUDIT_RESULT',       '线索审核结果通知',   '你发布的线索《行政楼前捡到车钥匙》已审核通过，原因: 特征明显，允许发布',                       15, 0, '2026-05-20 21:52:10', NULL),
(12, 3, 'AUDIT_RESULT',       '线索审核结果通知',   '你发布的线索《宿舍楼大厅寻找平板电脑》已进入待审核队列，请留意后续处理结果。',                   14, 0, '2026-05-20 21:10:20', NULL);

SET FOREIGN_KEY_CHECKS = 1;
