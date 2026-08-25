-- ============================================
-- 健身记录 App 数据库表结构（H2 MODE=MySQL / MySQL 8 兼容）
-- ============================================

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(64)  NOT NULL COMMENT '登录用户名',
    password_hash VARCHAR(100) COMMENT 'BCrypt 密码哈希',
    nickname      VARCHAR(64),
    avatar_url    VARCHAR(512),
    gender        TINYINT      DEFAULT 0 COMMENT '0未知 1男 2女',
    height_cm     DECIMAL(5, 1),
    target_goal   VARCHAR(32)  COMMENT '增肌/减脂/力量',
    deleted       TINYINT      DEFAULT 0,
    created_at    DATETIME     DEFAULT CURRENT_TIMESTAMP,
    updated_at    DATETIME     DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_users_username (username)
);

-- 动作库（内置 + 用户自定义）
CREATE TABLE IF NOT EXISTS exercises (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(64)  NOT NULL,
    name_en      VARCHAR(64),
    category     VARCHAR(16)  DEFAULT '训练' COMMENT '热身/训练/拉伸',
    tracking_type VARCHAR(16) DEFAULT 'strength' COMMENT 'strength/reps/duration/cardio/stretch',
    muscle_group VARCHAR(16)  COMMENT '胸/背/腿/肩/臂/核心/全身/臀/小腿/前臂',
    muscle_secondary VARCHAR(64) COMMENT '次要部位(逗号分隔)',
    equipment    VARCHAR(16)  COMMENT '杠铃/哑铃/器械/自重/绳索/壶铃/弹力带/其他',
    description  VARCHAR(512),
    image_url    VARCHAR(512),
    is_custom    TINYINT      DEFAULT 0 COMMENT '0内置 1用户自定义',
    user_id      BIGINT       COMMENT '自定义动作归属用户，内置为NULL',
    deleted      TINYINT      DEFAULT 0,
    created_at   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    KEY idx_exercise_user (user_id, is_custom)
);
UPDATE exercises SET tracking_type = CASE WHEN category = '有氧' THEN 'cardio' WHEN category = '拉伸' THEN 'stretch' ELSE 'strength' END
WHERE (category = '有氧' AND (tracking_type IS NULL OR tracking_type = '' OR tracking_type = 'strength'))
   OR (category = '拉伸' AND (tracking_type IS NULL OR tracking_type = '' OR tracking_type = 'strength'))
   OR (category NOT IN ('有氧', '拉伸') AND (tracking_type IS NULL OR tracking_type = ''));

-- 训练会话（一次训练）
CREATE TABLE IF NOT EXISTS sessions (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id      BIGINT       NOT NULL,
    plan_id      BIGINT,
    plan_day_id  BIGINT,
    started_at   DATETIME     NOT NULL,
    ended_at     DATETIME,
    duration_min INT          COMMENT '时长(分钟)',
    note         VARCHAR(512),
    status       TINYINT      DEFAULT 1 COMMENT '1进行中 2已完成',
    created_at   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    KEY idx_session_user (user_id, started_at)
);

-- 组记录（会话内的每一组）
CREATE TABLE IF NOT EXISTS session_sets (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id   BIGINT       NOT NULL,
    exercise_id  BIGINT       NOT NULL,
    client_id    VARCHAR(64),
    exercise_name_snapshot VARCHAR(64),
    muscle_group_snapshot VARCHAR(16),
    muscle_secondary_snapshot VARCHAR(64),
    tracking_type_snapshot VARCHAR(16),
    set_no       INT          NOT NULL COMMENT '该动作第几组',
    group_type   VARCHAR(16)  DEFAULT 'training' COMMENT 'warmup热身/training训练/stretch拉伸',
    weight_kg    DECIMAL(6, 2) COMMENT '重量(kg)',
    reps         INT          COMMENT '次数',
    rpe          DECIMAL(2, 1) COMMENT 'RPE 6-10',
    duration_sec INT          COMMENT '有氧时长(秒)',
    distance_km  DECIMAL(6, 2) COMMENT '有氧距离(km)',
    note         VARCHAR(255),
    created_at   DATETIME     DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_session_set_client (session_id, client_id),
    KEY idx_set_session (session_id)
);

-- 训练计划（计划 -> 天 -> 动作）
CREATE TABLE IF NOT EXISTS plans (
    id                 BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id            BIGINT      NOT NULL,
    name               VARCHAR(64) NOT NULL,
    description        VARCHAR(512),
    frequency_per_week INT         COMMENT '每周训练次数',
    is_active          TINYINT     DEFAULT 0 COMMENT '是否当前使用中',
    current_day_no     INT         DEFAULT 1 COMMENT '当前应训练的计划日',
    created_at         DATETIME    DEFAULT CURRENT_TIMESTAMP,
    updated_at         DATETIME    DEFAULT CURRENT_TIMESTAMP,
    KEY idx_plan_user (user_id)
);

CREATE TABLE IF NOT EXISTS plan_days (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    plan_id BIGINT      NOT NULL,
    day_no  INT         NOT NULL COMMENT '第几天(1-N)',
    name    VARCHAR(64) COMMENT '如：胸+三头'
);

CREATE TABLE IF NOT EXISTS plan_items (
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    plan_day_id   BIGINT NOT NULL,
    exercise_id   BIGINT NOT NULL,
    sets          INT    DEFAULT 3 COMMENT '目标组数',
    reps_target   INT    COMMENT '目标次数',
    sort_order    INT    DEFAULT 0
);

-- 体重记录
CREATE TABLE IF NOT EXISTS weights (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id     BIGINT      NOT NULL,
    weight_kg   DECIMAL(5, 1) NOT NULL,
    record_date DATE        NOT NULL,
    note        VARCHAR(255),
    created_at  DATETIME    DEFAULT CURRENT_TIMESTAMP,
    KEY idx_weight_user (user_id, record_date)
);

-- 训练记录分享链接（只读、随机 token、默认 7 天过期）
CREATE TABLE IF NOT EXISTS share_links (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    token      VARCHAR(64) NOT NULL UNIQUE,
    session_id BIGINT NOT NULL,
    user_id    BIGINT NOT NULL,
    expires_at DATETIME NULL,
    revoked    TINYINT DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    KEY idx_share_session (session_id, user_id)
);
