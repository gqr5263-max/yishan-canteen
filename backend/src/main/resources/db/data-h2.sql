-- H2 演示数据：账号密码为明文 123456，应用启动后由 DataInitializer 自动加密

INSERT INTO sys_user (id, username, password, real_name, phone, role, status) VALUES
(1, 'admin',     '123456', '系统管理员',   '13800000001', 'ADMIN',   1),
(2, 'staff01',   '123456', '饭堂主管李梅', '13800000002', 'STAFF',   1),
(3, 'courier01', '123456', '配送员王强',   '13800000003', 'COURIER', 1),
(4, 'elder01',   '123456', '陈桂芳',       '13800000004', 'ELDER',   1),
(5, 'family01',  '123456', '陈晓明',       '13800000005', 'FAMILY',  1);

INSERT INTO elder_profile
(id, user_id, name, gender, id_card, birth_date, phone, community, address,
 health_tag, subsidy_type, subsidy_balance, emergency_contact, emergency_phone, status) VALUES
(1, 4, '陈桂芳', 2, '110105194203157721', '1942-03-15', '13800000004', '幸福里社区',
 '幸福里社区 3 号楼 2 单元 101', '低盐', 'A类', 120.00, '陈晓明', '13800000005', 1),
(2, 5, '陈国强', 1, '110105193809224413', '1938-09-22', '13800000006', '幸福里社区',
 '幸福里社区 5 号楼 1 单元 302', '软食', 'B类', 60.00, '陈晓明', '13800000005', 1),
(3, 5, '刘玉珍', 2, '110105194511086649', '1945-11-08', '13800000007', '朝阳里社区',
 '朝阳里社区 8 号楼 4 单元 501', '控糖', 'NONE', 0.00, '陈晓明', '13800000005', 1);

INSERT INTO meal_package
(id, name, meal_type, price, image_url, description, calories, suit_tag, stock, status) VALUES
(1, '软烂三鲜营养餐', 'LUNCH',     18.00, '/img/meal-1.jpg', '清蒸鲈鱼、番茄炖豆腐、时蔬、软米饭', 620, '软食', 80, 1),
(2, '低盐控压套餐',   'LUNCH',     20.00, '/img/meal-2.jpg', '少盐香菇滑鸡、凉拌菜心、小米粥',     560, '低盐', 60, 1),
(3, '无糖控糖套餐',   'LUNCH',     20.00, '/img/meal-3.jpg', '荞麦饭、清炒虾仁、蒜蓉西兰花',       530, '控糖', 60, 1),
(4, '经典家常午餐',   'LUNCH',     16.00, '/img/meal-4.jpg', '红烧狮子头、土豆丝、紫菜蛋花汤',     700, '普通', 100, 1),
(5, '养生杂粮早餐',   'BREAKFAST',  8.00, '/img/meal-5.jpg', '杂粮粥、水煮蛋、小笼包、豆浆',       420, '普通', 120, 1),
(6, '清淡蔬菜粥品',   'DINNER',    12.00, '/img/meal-6.jpg', '南瓜小米粥、清炒时蔬、蒸蛋',         380, '软食', 80, 1);

INSERT INTO notice (id, title, content, publisher_id, status) VALUES
(1, '助餐补贴政策调整通知',
 '自本月起，80 周岁以上长者 A 类补贴由每餐 4 元提高至 6 元，补贴自动在结算时抵扣，无需另行申请。', 1, 1),
(2, '本周菜单已更新',
 '本周新增「低盐控压套餐」，欢迎各位长者预订品尝。', 2, 1);

INSERT INTO meal_order
(id, order_no, elder_id, package_id, meal_date, meal_type, quantity, unit_price,
 subsidy_amount, total_amount, delivery_type, address, pickup_code, status, remark) VALUES
(1, 'YS202611130001', 1, 2, '2026-11-13', 'LUNCH', 1, 20.00, 6.00, 14.00, 'DELIVERY',
 '幸福里社区 3 号楼 2 单元 101', '4821', 'ACCEPTED', '少放盐'),
(2, 'YS202611130002', 2, 1, '2026-11-13', 'LUNCH', 2, 18.00, 4.00, 32.00, 'DINE_IN',
 NULL, '7395', 'PENDING', '米饭软一点');

INSERT INTO delivery_task (id, order_id, courier_id, status) VALUES
(1, 1, 3, 'ACCEPTED');

INSERT INTO subsidy_record (id, elder_id, order_id, type, amount, balance_after, remark) VALUES
(1, 1, 1, 'CONSUME', 6.00, 114.00, 'A类助餐补贴抵扣');
