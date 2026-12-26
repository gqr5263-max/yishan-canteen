-- =====================================================================
--  「颐膳」社区长者饭堂助餐预约系统  ——  MySQL 8.0 数据库脚本
--  适用环境：MySQL 8.0+ / utf8mb4
--  说明：共 8 张业务表，表间通过外键建立引用完整性
--  演示账号：admin / staff01 / courier01 / elder01 / family01  密码统一 123456
--           （首次启动后端会自动把明文密码加密为 BCrypt 哈希）
-- =====================================================================

DROP DATABASE IF EXISTS yishan_canteen;
CREATE DATABASE yishan_canteen DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE yishan_canteen;

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ---------------------------------------------------------------------
-- 1. 用户表：统一存放系统所有角色的登录账号
--    角色：ADMIN 管理员 / STAFF 饭堂员工 / COURIER 配送员
--          ELDER 长者本人 / FAMILY 长者家属
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户主键',
    username    VARCHAR(50)  NOT NULL                COMMENT '登录账号',
    password    VARCHAR(100) NOT NULL                COMMENT '密码（BCrypt 哈希）',
    real_name   VARCHAR(50)  NOT NULL                COMMENT '真实姓名',
    phone       VARCHAR(20)  NOT NULL                COMMENT '手机号',
    role        VARCHAR(20)  NOT NULL                COMMENT '角色编码',
    avatar      VARCHAR(255) DEFAULT NULL            COMMENT '头像地址',
    status      TINYINT      NOT NULL DEFAULT 1      COMMENT '1 正常 0 停用',
    deleted     TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除标记',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_phone (phone),
    KEY idx_role (role)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统用户表';

-- ---------------------------------------------------------------------
-- 2. 长者档案表：一个账号下可管理多位长者（家属代订场景）
--    外键 user_id  -> sys_user.id
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS elder_profile;
CREATE TABLE elder_profile (
    id                BIGINT       NOT NULL AUTO_INCREMENT COMMENT '档案主键',
    user_id           BIGINT       NOT NULL                COMMENT '归属账号ID（长者本人或家属）',
    name              VARCHAR(50)  NOT NULL                COMMENT '长者姓名',
    gender            TINYINT      NOT NULL DEFAULT 1      COMMENT '1 男 2 女',
    id_card           VARCHAR(18)  NOT NULL                COMMENT '身份证号（脱敏展示）',
    birth_date        DATE         NOT NULL                COMMENT '出生日期',
    phone             VARCHAR(20)  DEFAULT NULL            COMMENT '联系电话',
    community         VARCHAR(100) NOT NULL                COMMENT '所属社区',
    address           VARCHAR(255) NOT NULL                COMMENT '送餐详细地址',
    health_tag        VARCHAR(50)  NOT NULL DEFAULT '普通'  COMMENT '饮食标签：普通/低盐/软食/控糖',
    subsidy_type      VARCHAR(20)  NOT NULL DEFAULT 'NONE' COMMENT '补贴类型：NONE/A类/B类',
    subsidy_balance   DECIMAL(10,2) NOT NULL DEFAULT 0.00  COMMENT '助餐补贴账户余额（元）',
    emergency_contact VARCHAR(50)  DEFAULT NULL            COMMENT '紧急联系人',
    emergency_phone   VARCHAR(20)  DEFAULT NULL            COMMENT '紧急联系电话',
    status            TINYINT      NOT NULL DEFAULT 1      COMMENT '1 在册 0 已迁出',
    created_at        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建档时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_id_card (id_card),
    KEY idx_user_id (user_id),
    KEY idx_community (community),
    CONSTRAINT fk_elder_user FOREIGN KEY (user_id) REFERENCES sys_user (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '长者档案表';

-- ---------------------------------------------------------------------
-- 3. 助餐套餐表
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS meal_package;
CREATE TABLE meal_package (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '套餐主键',
    name        VARCHAR(80)  NOT NULL                COMMENT '套餐名称',
    meal_type   VARCHAR(20)  NOT NULL                COMMENT '餐次：BREAKFAST/LUNCH/DINNER',
    price       DECIMAL(10,2) NOT NULL               COMMENT '标准售价（元）',
    image_url   VARCHAR(255) DEFAULT NULL            COMMENT '套餐图片',
    description VARCHAR(255) DEFAULT NULL            COMMENT '套餐说明',
    calories    INT          DEFAULT NULL            COMMENT '热量（千卡）',
    suit_tag    VARCHAR(50)  NOT NULL DEFAULT '普通'  COMMENT '适宜人群标签',
    stock       INT          NOT NULL DEFAULT 100    COMMENT '每日可供应份数',
    status      TINYINT      NOT NULL DEFAULT 1      COMMENT '1 上架 0 下架',
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_meal_type (meal_type),
    KEY idx_status (status)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '助餐套餐表';

-- ---------------------------------------------------------------------
-- 4. 预约订单表：系统核心业务表
--    外键 elder_id   -> elder_profile.id
--    外键 package_id -> meal_package.id
--    状态机：PENDING 待接单 -> ACCEPTED 已接单 -> DELIVERING 配送中 -> COMPLETED 已完成
--            任意未完成状态可转 CANCELLED 已取消
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS meal_order;
CREATE TABLE meal_order (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '订单主键',
    order_no        VARCHAR(32)  NOT NULL                COMMENT '订单编号',
    elder_id        BIGINT       NOT NULL                COMMENT '长者档案ID',
    package_id      BIGINT       NOT NULL                COMMENT '套餐ID',
    meal_date       DATE         NOT NULL                COMMENT '用餐日期',
    meal_type       VARCHAR(20)  NOT NULL                COMMENT '餐次快照',
    quantity        INT          NOT NULL DEFAULT 1      COMMENT '份数',
    unit_price      DECIMAL(10,2) NOT NULL               COMMENT '下单时单价快照',
    subsidy_amount  DECIMAL(10,2) NOT NULL DEFAULT 0.00  COMMENT '本次补贴抵扣金额',
    total_amount    DECIMAL(10,2) NOT NULL               COMMENT '实付金额',
    delivery_type   VARCHAR(20)  NOT NULL DEFAULT 'DINE_IN' COMMENT 'DINE_IN 堂食自取 / DELIVERY 送餐上门',
    address         VARCHAR(255) DEFAULT NULL            COMMENT '送餐地址快照',
    pickup_code     VARCHAR(10)  DEFAULT NULL            COMMENT '取餐码',
    status          VARCHAR(20)  NOT NULL DEFAULT 'PENDING' COMMENT '订单状态',
    remark          VARCHAR(255) DEFAULT NULL            COMMENT '备注（忌口等）',
    deleted         TINYINT      NOT NULL DEFAULT 0      COMMENT '逻辑删除标记',
    created_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    updated_at      DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_elder_date (elder_id, meal_date),
    KEY idx_package_id (package_id),
    KEY idx_status (status),
    CONSTRAINT fk_order_elder FOREIGN KEY (elder_id) REFERENCES elder_profile (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_order_package FOREIGN KEY (package_id) REFERENCES meal_package (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '助餐预约订单表';

-- ---------------------------------------------------------------------
-- 5. 配送任务表：一笔送餐订单对应一条配送任务
--    外键 order_id   -> meal_order.id（一对一）
--    外键 courier_id -> sys_user.id
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS delivery_task;
CREATE TABLE delivery_task (
    id           BIGINT      NOT NULL AUTO_INCREMENT COMMENT '任务主键',
    order_id     BIGINT      NOT NULL                COMMENT '关联订单ID',
    courier_id   BIGINT      DEFAULT NULL            COMMENT '接单配送员ID',
    status       VARCHAR(20) NOT NULL DEFAULT 'WAITING' COMMENT 'WAITING 待接单 / ACCEPTED 配送中 / FINISHED 已送达',
    accept_time  DATETIME    DEFAULT NULL            COMMENT '接单时间',
    finish_time  DATETIME    DEFAULT NULL            COMMENT '送达时间',
    remark       VARCHAR(255) DEFAULT NULL           COMMENT '送达备注',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_id (order_id),
    KEY idx_courier (courier_id),
    KEY idx_status (status),
    CONSTRAINT fk_task_order FOREIGN KEY (order_id) REFERENCES meal_order (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_task_courier FOREIGN KEY (courier_id) REFERENCES sys_user (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '配送任务表';

-- ---------------------------------------------------------------------
-- 6. 补贴流水表：记录每次补贴发放与抵扣，便于对账与审计
--    外键 elder_id -> elder_profile.id
--    外键 order_id -> meal_order.id（充值类流水可为空）
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS subsidy_record;
CREATE TABLE subsidy_record (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '流水主键',
    elder_id      BIGINT       NOT NULL                COMMENT '长者档案ID',
    order_id      BIGINT       DEFAULT NULL            COMMENT '关联订单ID（充值流水为空）',
    type          VARCHAR(20)  NOT NULL                COMMENT 'CONSUME 抵扣 / RECHARGE 充值',
    amount        DECIMAL(10,2) NOT NULL               COMMENT '变动金额',
    balance_after DECIMAL(10,2) NOT NULL               COMMENT '变动后余额',
    remark        VARCHAR(255) DEFAULT NULL            COMMENT '备注',
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发生时间',
    PRIMARY KEY (id),
    KEY idx_elder (elder_id),
    KEY idx_order (order_id),
    CONSTRAINT fk_subsidy_elder FOREIGN KEY (elder_id) REFERENCES elder_profile (id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_subsidy_order FOREIGN KEY (order_id) REFERENCES meal_order (id)
        ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '助餐补贴流水表';

-- ---------------------------------------------------------------------
-- 7. 评价表：一单一评
--    外键 order_id -> meal_order.id（一对一）
--    外键 elder_id -> elder_profile.id
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS review;
CREATE TABLE review (
    id         BIGINT       NOT NULL AUTO_INCREMENT COMMENT '评价主键',
    order_id   BIGINT       NOT NULL                COMMENT '关联订单ID',
    elder_id   BIGINT       NOT NULL                COMMENT '评价人（长者档案）ID',
    score      TINYINT      NOT NULL                COMMENT '评分 1-5',
    content    VARCHAR(500) DEFAULT NULL            COMMENT '评价内容',
    reply      VARCHAR(500) DEFAULT NULL            COMMENT '饭堂回复',
    status     TINYINT      NOT NULL DEFAULT 1      COMMENT '1 展示 0 隐藏',
    created_at DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评价时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_review_order (order_id),
    KEY idx_elder (elder_id),
    CONSTRAINT fk_review_order FOREIGN KEY (order_id) REFERENCES meal_order (id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_review_elder FOREIGN KEY (elder_id) REFERENCES elder_profile (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '助餐服务评价表';

-- ---------------------------------------------------------------------
-- 8. 公告表
--    外键 publisher_id -> sys_user.id
-- ---------------------------------------------------------------------
DROP TABLE IF EXISTS notice;
CREATE TABLE notice (
    id           BIGINT       NOT NULL AUTO_INCREMENT COMMENT '公告主键',
    title        VARCHAR(120) NOT NULL                COMMENT '公告标题',
    content      VARCHAR(1000) NOT NULL               COMMENT '公告内容',
    publisher_id BIGINT       NOT NULL                COMMENT '发布人ID',
    status       TINYINT      NOT NULL DEFAULT 1      COMMENT '1 发布 0 下线',
    created_at   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
    PRIMARY KEY (id),
    KEY idx_publisher (publisher_id),
    CONSTRAINT fk_notice_publisher FOREIGN KEY (publisher_id) REFERENCES sys_user (id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '饭堂公告表';

SET FOREIGN_KEY_CHECKS = 1;

-- =====================================================================
--  初始数据
--  注意：password 先写明文 123456，后端启动时 DataInitializer 会自动
--        识别并加密为 BCrypt 哈希，保证不开源的明文不会残留。
-- =====================================================================

INSERT INTO sys_user (username, password, real_name, phone, role, status) VALUES
('admin',    '123456', '系统管理员', '13800000001', 'ADMIN',   1),
('staff01',  '123456', '饭堂主管李梅', '13800000002', 'STAFF',  1),
('courier01','123456', '配送员王强',   '13800000003', 'COURIER',1),
('elder01',  '123456', '陈桂芳',       '13800000004', 'ELDER',  1),
('family01', '123456', '陈晓明',       '13800000005', 'FAMILY', 1);

INSERT INTO elder_profile
(user_id, name, gender, id_card, birth_date, phone, community, address,
 health_tag, subsidy_type, subsidy_balance, emergency_contact, emergency_phone, status) VALUES
(4, '陈桂芳', 2, '110105194203157721', '1942-03-15', '13800000004', '幸福里社区',
 '幸福里社区 3 号楼 2 单元 101', '低盐', 'A类', 120.00, '陈晓明', '13800000005', 1),
(5, '陈国强', 1, '110105193809224413', '1938-09-22', '13800000006', '幸福里社区',
 '幸福里社区 5 号楼 1 单元 302', '软食', 'B类', 60.00, '陈晓明', '13800000005', 1),
(5, '刘玉珍', 2, '110105194511086649', '1945-11-08', '13800000007', '朝阳里社区',
 '朝阳里社区 8 号楼 4 单元 501', '控糖', 'NONE', 0.00, '陈晓明', '13800000005', 1);

INSERT INTO meal_package
(name, meal_type, price, image_url, description, calories, suit_tag, stock, status) VALUES
('软烂三鲜营养餐', 'LUNCH', 18.00, '/img/meal-1.jpg', '清蒸鲈鱼、番茄炖豆腐、时蔬、软米饭', 620, '软食', 80, 1),
('低盐控压套餐',   'LUNCH', 20.00, '/img/meal-2.jpg', '少盐香菇滑鸡、凉拌菜心、小米粥', 560, '低盐', 60, 1),
('无糖控糖套餐',   'LUNCH', 20.00, '/img/meal-3.jpg', '荞麦饭、清炒虾仁、蒜蓉西兰花', 530, '控糖', 60, 1),
('经典家常午餐',   'LUNCH', 16.00, '/img/meal-4.jpg', '红烧狮子头、土豆丝、紫菜蛋花汤', 700, '普通', 100, 1),
('养生杂粮早餐',   'BREAKFAST', 8.00, '/img/meal-5.jpg', '杂粮粥、水煮蛋、小笼包、豆浆', 420, '普通', 120, 1),
('清淡蔬菜粥品',   'DINNER', 12.00, '/img/meal-6.jpg', '南瓜小米粥、清炒时蔬、蒸蛋', 380, '软食', 80, 1);

INSERT INTO notice (title, content, publisher_id, status) VALUES
('助餐补贴政策调整通知', '自本月起，80 周岁以上长者 A 类补贴由每餐 4 元提高至 6 元，补贴自动在结算时抵扣，无需另行申请。', 1, 1),
('本周菜单已更新', '本周新增「低盐控压套餐」，欢迎各位长者预订品尝。', 2, 1);

-- 示例订单与配送任务
INSERT INTO meal_order
(order_no, elder_id, package_id, meal_date, meal_type, quantity, unit_price,
 subsidy_amount, total_amount, delivery_type, address, pickup_code, status, remark) VALUES
('YS202611130001', 1, 2, '2026-11-13', 'LUNCH', 1, 20.00, 6.00, 14.00, 'DELIVERY',
 '幸福里社区 3 号楼 2 单元 101', '4821', 'ACCEPTED', '少放盐'),
('YS202611130002', 2, 1, '2026-11-13', 'LUNCH', 2, 18.00, 4.00, 32.00, 'DINE_IN',
 NULL, '7395', 'PENDING', '米饭软一点');

INSERT INTO delivery_task (order_id, courier_id, status) VALUES
(1, 3, 'ACCEPTED');

INSERT INTO subsidy_record (elder_id, order_id, type, amount, balance_after, remark) VALUES
(1, 1, 'CONSUME', 6.00, 114.00, 'A类助餐补贴抵扣');
