-- =====================================================================
--  H2 内存库建表脚本（MODE=MySQL，仅用于本地演示 / 答辩运行）
--  正式环境请使用 db/yishan_canteen.sql 建 MySQL 表
--  差异说明：H2 不支持内联 COMMENT、ENGINE、KEY 内联索引，故此处省略注释与索引
-- =====================================================================

DROP TABLE IF EXISTS review;
DROP TABLE IF EXISTS subsidy_record;
DROP TABLE IF EXISTS delivery_task;
DROP TABLE IF EXISTS meal_order;
DROP TABLE IF EXISTS elder_profile;
DROP TABLE IF EXISTS meal_package;
DROP TABLE IF EXISTS notice;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    username   VARCHAR(50)  NOT NULL,
    password   VARCHAR(100) NOT NULL,
    real_name  VARCHAR(50)  NOT NULL,
    phone      VARCHAR(20)  NOT NULL,
    role       VARCHAR(20)  NOT NULL,
    avatar     VARCHAR(255) DEFAULT NULL,
    status     TINYINT      NOT NULL DEFAULT 1,
    deleted    TINYINT      NOT NULL DEFAULT 0,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_username UNIQUE (username),
    CONSTRAINT uk_phone UNIQUE (phone)
);

CREATE TABLE elder_profile (
    id                BIGINT        NOT NULL AUTO_INCREMENT,
    user_id           BIGINT        NOT NULL,
    name              VARCHAR(50)   NOT NULL,
    gender            TINYINT       NOT NULL DEFAULT 1,
    id_card           VARCHAR(18)   NOT NULL,
    birth_date        DATE          NOT NULL,
    phone             VARCHAR(20)   DEFAULT NULL,
    community         VARCHAR(100)  NOT NULL,
    address           VARCHAR(255)  NOT NULL,
    health_tag        VARCHAR(50)   NOT NULL DEFAULT '普通',
    subsidy_type      VARCHAR(20)   NOT NULL DEFAULT 'NONE',
    subsidy_balance   DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    emergency_contact VARCHAR(50)   DEFAULT NULL,
    emergency_phone   VARCHAR(20)   DEFAULT NULL,
    status            TINYINT       NOT NULL DEFAULT 1,
    created_at        DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_id_card UNIQUE (id_card),
    CONSTRAINT fk_elder_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
);

CREATE TABLE meal_package (
    id          BIGINT        NOT NULL AUTO_INCREMENT,
    name        VARCHAR(80)   NOT NULL,
    meal_type   VARCHAR(20)   NOT NULL,
    price       DECIMAL(10,2) NOT NULL,
    image_url   VARCHAR(255)  DEFAULT NULL,
    description VARCHAR(255)  DEFAULT NULL,
    calories    INT           DEFAULT NULL,
    suit_tag    VARCHAR(50)   NOT NULL DEFAULT '普通',
    stock       INT           NOT NULL DEFAULT 100,
    status      TINYINT       NOT NULL DEFAULT 1,
    created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

CREATE TABLE meal_order (
    id             BIGINT        NOT NULL AUTO_INCREMENT,
    order_no       VARCHAR(32)   NOT NULL,
    elder_id       BIGINT        NOT NULL,
    package_id     BIGINT        NOT NULL,
    meal_date      DATE          NOT NULL,
    meal_type      VARCHAR(20)   NOT NULL,
    quantity       INT           NOT NULL DEFAULT 1,
    unit_price     DECIMAL(10,2) NOT NULL,
    subsidy_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    total_amount   DECIMAL(10,2) NOT NULL,
    delivery_type  VARCHAR(20)   NOT NULL DEFAULT 'DINE_IN',
    address        VARCHAR(255)  DEFAULT NULL,
    pickup_code    VARCHAR(10)   DEFAULT NULL,
    status         VARCHAR(20)   NOT NULL DEFAULT 'PENDING',
    remark         VARCHAR(255)  DEFAULT NULL,
    deleted        TINYINT       NOT NULL DEFAULT 0,
    created_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_order_no UNIQUE (order_no),
    CONSTRAINT fk_order_elder FOREIGN KEY (elder_id) REFERENCES elder_profile (id),
    CONSTRAINT fk_order_package FOREIGN KEY (package_id) REFERENCES meal_package (id)
);

CREATE TABLE delivery_task (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    order_id    BIGINT       NOT NULL,
    courier_id  BIGINT       DEFAULT NULL,
    status      VARCHAR(20)  NOT NULL DEFAULT 'WAITING',
    accept_time DATETIME     DEFAULT NULL,
    finish_time DATETIME     DEFAULT NULL,
    remark      VARCHAR(255) DEFAULT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_order_id UNIQUE (order_id),
    CONSTRAINT fk_task_order FOREIGN KEY (order_id) REFERENCES meal_order (id),
    CONSTRAINT fk_task_courier FOREIGN KEY (courier_id) REFERENCES sys_user (id)
);

CREATE TABLE subsidy_record (
    id            BIGINT        NOT NULL AUTO_INCREMENT,
    elder_id      BIGINT        NOT NULL,
    order_id      BIGINT        DEFAULT NULL,
    type          VARCHAR(20)   NOT NULL,
    amount        DECIMAL(10,2) NOT NULL,
    balance_after DECIMAL(10,2) NOT NULL,
    remark        VARCHAR(255)  DEFAULT NULL,
    created_at    DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_subsidy_elder FOREIGN KEY (elder_id) REFERENCES elder_profile (id),
    CONSTRAINT fk_subsidy_order FOREIGN KEY (order_id) REFERENCES meal_order (id)
);

CREATE TABLE review (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    order_id   BIGINT       NOT NULL,
    elder_id   BIGINT       NOT NULL,
    score      TINYINT      NOT NULL,
    content    VARCHAR(500) DEFAULT NULL,
    reply      VARCHAR(500) DEFAULT NULL,
    status     TINYINT      NOT NULL DEFAULT 1,
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uk_review_order UNIQUE (order_id),
    CONSTRAINT fk_review_order FOREIGN KEY (order_id) REFERENCES meal_order (id),
    CONSTRAINT fk_review_elder FOREIGN KEY (elder_id) REFERENCES elder_profile (id)
);

CREATE TABLE notice (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    title        VARCHAR(120)  NOT NULL,
    content      VARCHAR(1000) NOT NULL,
    publisher_id BIGINT        NOT NULL,
    status       TINYINT       NOT NULL DEFAULT 1,
    created_at   DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_notice_publisher FOREIGN KEY (publisher_id) REFERENCES sys_user (id)
);
