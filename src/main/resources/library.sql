-- ================================================
-- 图书馆管理系统 - 完整数据库脚本 v4.1
-- 包含图书封面素材关联
-- ================================================

-- 1. 删除旧库并创建新库
DROP DATABASE IF EXISTS library;
CREATE DATABASE library CHARACTER SET utf8 COLLATE utf8_general_ci;
USE library;

-- ================================================
-- 2. 管理员表
-- ================================================
CREATE TABLE IF NOT EXISTS `admin` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `username` VARCHAR(50) NOT NULL UNIQUE,
    `password` VARCHAR(100) NOT NULL,
    `real_name` VARCHAR(50) NOT NULL,
    `role` VARCHAR(20) DEFAULT 'admin' COMMENT '角色：admin超级管理员 libadmin图书管理员',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='管理员表';

-- ================================================
-- 3. 图书表
-- ================================================
CREATE TABLE IF NOT EXISTS `book` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `isbn` VARCHAR(20) NOT NULL UNIQUE COMMENT 'ISBN编号',
    `title` VARCHAR(100) NOT NULL COMMENT '书名',
    `author` VARCHAR(50) NOT NULL COMMENT '作者',
    `category` VARCHAR(50) DEFAULT '文学' COMMENT '分类：文学、历史、哲学、社会科学、自然科学、计算机、经济管理、艺术、生活、童书',
    `publisher` VARCHAR(100) COMMENT '出版社',
    `publish_date` DATE COMMENT '出版日期',
    `price` DECIMAL(10,2) COMMENT '价格',
    `stock` INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    `status` ENUM('available', 'unavailable') DEFAULT 'available' COMMENT '状态：available可借阅 unavailable不可借',
    `cover_url` VARCHAR(500) COMMENT '封面图片URL',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_category` (`category`),
    INDEX `idx_status` (`status`),
    INDEX `idx_title` (`title`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='图书表';

-- ================================================
-- 4. 读者表
-- ================================================
CREATE TABLE IF NOT EXISTS `reader` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `reader_no` VARCHAR(20) NOT NULL UNIQUE COMMENT '读者编号',
    `password` VARCHAR(100) NOT NULL DEFAULT '123456' COMMENT '密码',
    `name` VARCHAR(50) NOT NULL COMMENT '姓名',
    `gender` ENUM('male', 'female', 'other') DEFAULT 'other' COMMENT '性别',
    `phone` VARCHAR(20) COMMENT '联系电话',
    `email` VARCHAR(100) COMMENT '邮箱',
    `id_card` VARCHAR(20) COMMENT '身份证号',
    `status` ENUM('active', 'inactive') DEFAULT 'active' COMMENT '状态：active正常 inactive禁用',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX `idx_reader_no` (`reader_no`),
    INDEX `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='读者表';

-- ================================================
-- 5. 借阅记录表
-- ================================================
CREATE TABLE IF NOT EXISTS `borrow_record` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `reader_id` INT NOT NULL COMMENT '读者ID',
    `book_id` INT NOT NULL COMMENT '图书ID',
    `admin_id` INT NOT NULL COMMENT '处理借阅的管理员ID',
    `borrow_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '借阅时间',
    `due_time` TIMESTAMP COMMENT '应还时间（借阅后14天）',
    `return_time` TIMESTAMP NULL DEFAULT NULL COMMENT '实际归还时间',
    `status` ENUM('borrowed', 'returned', 'overdue') DEFAULT 'borrowed' COMMENT '状态：borrowed借阅中 returned已归还 overdue已逾期',
    `renew_count` INT DEFAULT 0 COMMENT '续借次数（最多1次）',
    INDEX `idx_reader_id` (`reader_id`),
    INDEX `idx_book_id` (`book_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_borrow_time` (`borrow_time`),
    FOREIGN KEY (`reader_id`) REFERENCES `reader`(`id`),
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`),
    FOREIGN KEY (`admin_id`) REFERENCES `admin`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='借阅记录表';

-- ================================================
-- 6. 预约表
-- ================================================
CREATE TABLE IF NOT EXISTS `reservation` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `reader_id` INT NOT NULL COMMENT '读者ID',
    `book_id` INT NOT NULL COMMENT '图书ID',
    `request_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '预约时间',
    `expire_time` TIMESTAMP COMMENT '过期时间（预约后7天）',
    `status` ENUM('pending', 'confirmed', 'cancelled', 'expired') DEFAULT 'pending' COMMENT '状态：pending待确认 confirmed已确认 cancelled已取消 expired已过期',
    INDEX `idx_reader_id` (`reader_id`),
    INDEX `idx_book_id` (`book_id`),
    INDEX `idx_status` (`status`),
    INDEX `idx_request_time` (`request_time`),
    FOREIGN KEY (`reader_id`) REFERENCES `reader`(`id`),
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='预约表';

-- ================================================
-- 7. 收藏表
-- ================================================
CREATE TABLE IF NOT EXISTS `favorite` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `reader_id` INT NOT NULL COMMENT '读者ID',
    `book_id` INT NOT NULL COMMENT '图书ID',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    UNIQUE KEY `uk_reader_book` (`reader_id`, `book_id`),
    INDEX `idx_reader_id` (`reader_id`),
    INDEX `idx_book_id` (`book_id`),
    FOREIGN KEY (`reader_id`) REFERENCES `reader`(`id`),
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='收藏表';

-- ================================================
-- 8. 评论表
-- ================================================
CREATE TABLE IF NOT EXISTS `review` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `reader_id` INT NOT NULL COMMENT '读者ID',
    `book_id` INT NOT NULL COMMENT '图书ID',
    `rating` INT NOT NULL COMMENT '评分(1-5星)',
    `content` TEXT COMMENT '评论内容',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    INDEX `idx_reader_id` (`reader_id`),
    INDEX `idx_book_id` (`book_id`),
    INDEX `idx_rating` (`rating`),
    UNIQUE KEY `uk_reader_book` (`reader_id`, `book_id`),
    FOREIGN KEY (`reader_id`) REFERENCES `reader`(`id`),
    FOREIGN KEY (`book_id`) REFERENCES `book`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='评论表';

-- ================================================
-- 9. 通知表
-- ================================================
CREATE TABLE IF NOT EXISTS `notification` (
    `id` INT AUTO_INCREMENT PRIMARY KEY,
    `reader_id` INT NOT NULL COMMENT '读者ID',
    `title` VARCHAR(100) NOT NULL COMMENT '通知标题',
    `content` TEXT COMMENT '通知内容',
    `type` VARCHAR(20) DEFAULT 'system' COMMENT '类型：system系统 reservation预约 borrow借阅 overdue逾期',
    `is_read` TINYINT DEFAULT 0 COMMENT '是否已读：0未读 1已读',
    `create_time` TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX `idx_reader_id` (`reader_id`),
    INDEX `idx_type` (`type`),
    INDEX `idx_is_read` (`is_read`),
    FOREIGN KEY (`reader_id`) REFERENCES `reader`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='通知表';

-- ================================================
-- 10. 插入管理员数据
-- ================================================
INSERT INTO `admin` (`username`, `password`, `real_name`, `role`) VALUES
('admin', 'admin123', '系统管理员', 'admin'),
('libadmin', '123456', '图书管理员', 'libadmin');

-- ================================================
-- 11. 插入读者数据
-- ================================================
INSERT INTO `reader` (`reader_no`, `password`, `name`, `gender`, `phone`, `email`, `status`) VALUES
('R001', '123456', '张三', 'male', '13800138001', 'zhangsan@example.com', 'active'),
('R002', '123456', '李四', 'female', '13800138002', 'lisi@example.com', 'active'),
('R003', '123456', '王五', 'male', '13800138003', 'wangwu@example.com', 'active'),
('R004', '123456', '赵六', 'female', '13800138004', 'zhaoliu@example.com', 'active');

-- ================================================
-- 12. 插入图书数据（含封面素材）
-- 所有封面图片存放于：webapp/images/ 目录下
-- cover_url 使用相对路径：images/xxx.jpg
-- ================================================
INSERT INTO `book` (`isbn`, `title`, `author`, `category`, `publisher`, `publish_date`, `price`, `stock`, `status`, `cover_url`) VALUES
-- ============ 计算机类 ============
('9787111213826', 'Java编程思想', 'Bruce Eckel', '计算机', '机械工业出版社', '2007-06-01', 108.00, 5, 'available', 'images/java.jpg'),
('9787111253828', '深入理解Java虚拟机', '周志明', '计算机', '机械工业出版社', '2013-09-01', 89.00, 5, 'available', 'images/jvm.jpg'),
('9787111258339', 'Effective Java', 'Joshua Bloch', '计算机', '机械工业出版社', '2009-01-01', 109.00, 4, 'available', 'images/effectivejava.jpg'),
('9787111258920', '算法导论', 'Thomas H.Cormen', '计算机', '机械工业出版社', '2013-01-01', 128.00, 3, 'available', 'images/algorithms.jpg'),
('9787111075756', '设计模式', 'Erich Gamma', '计算机', '机械工业出版社', '2000-09-01', 55.00, 8, 'available', 'images/designpattern.jpg'),
('9787115217686', '代码整洁之道', 'Robert C.Martin', '计算机', '人民邮电出版社', '2010-01-01', 59.00, 6, 'available', 'images/cleancode.jpg'),
('9787115225887', '重构', 'Martin Fowler', '计算机', '人民邮电出版社', '2010-01-01', 89.00, 4, 'available', 'images/refactoring.jpg'),
('9787302111111', '代码大全', 'Steve McConnell', '计算机', '清华大学出版社', '2006-03-01', 128.00, 4, 'available', 'images/codecomplete.jpg'),
('9787121026380', '人月神话', 'Frederick P.Brooks', '计算机', '清华大学出版社', '2002-11-01', 48.00, 5, 'available', 'images/mythical.jpg'),
('9787111111120', 'Head First Java', 'Kathy Sierra', '计算机', '中国电力出版社', '2007-02-01', 79.00, 6, 'available', 'images/headfirst.jpg'),
('9787121226887', 'Java并发编程实战', 'Brian Goetz', '计算机', '电子工业出版社', '2012-02-01', 99.00, 4, 'available', 'images/concurrent.jpg'),
('9787111111121', '程序员修炼之道', 'Andrew Hunt', '计算机', '机械工业出版社', '2004-01-01', 55.00, 4, 'available', 'images/pragmatic.jpg'),
('9787111111122', '如何阅读一本书', 'Mortimer J.Adler', '计算机', '商务印书馆', '2004-01-01', 42.00, 5, 'available', 'images/howtoread.jpg'),

-- ============ 文学类 ============
('9787229000001', '三体', '刘慈欣', '文学', '重庆出版社', '2008-01-01', 68.00, 8, 'available', 'images/santi.jpg'),
('9787506300001', '活着', '余华', '文学', '作家出版社', '2012-08-01', 28.00, 10, 'available', 'images/huozhe.jpg'),
('9787020024759', '围城', '钱钟书', '文学', '人民文学出版社', '1991-02-01', 32.00, 6, 'available', 'images/weicheng.jpg'),
('9787020002207', '红楼梦', '曹雪芹', '文学', '人民文学出版社', '1982-03-01', 98.00, 5, 'available', 'images/honglou.jpg'),
('9787544253994', '百年孤独', '加西亚·马尔克斯', '文学', '南海出版公司', '2011-06-01', 55.00, 5, 'available', 'images/onehundred.jpg'),
('9787544270816', '解忧杂货店', '东野圭吾', '文学', '南海出版公司', '2014-05-01', 39.50, 7, 'available', 'images/namiya.jpg'),
('9787208061644', '追风筝的人', '卡勒德·胡赛尼', '文学', '上海人民出版社', '2006-05-01', 36.00, 6, 'available', 'images/kite.jpg'),

-- ============ 历史类 ============
('9787508625388', '人类简史', '尤瓦尔·赫拉利', '历史', '上海三联书店', '2017-02-01', 68.00, 6, 'available', 'images/human.jpg'),
('9787213044671', '明朝那些事儿', '当年明月', '历史', '浙江人民出版社', '2006-09-01', 188.00, 4, 'available', 'images/mingchao.jpg'),
('9787101053588', '万历十五年', '黄仁宇', '历史', '中华书局', '2006-04-01', 38.00, 3, 'available', 'images/wanli.jpg'),

-- ============ 自然科学类 ============
('9787535732309', '时间简史', '史蒂芬·霍金', '自然科学', '湖南科学技术出版社', '2010-04-01', 55.00, 5, 'available', 'images/time.jpg'),
('9787542834400', '宇宙', '卡尔·萨根', '自然科学', '上海科技教育出版社', '2008-01-01', 68.00, 4, 'available', 'images/cosmos.jpg'),

-- ============ 经济管理类 ============
('9787301235586', '经济学原理', '曼昆', '经济管理', '北京大学出版社', '2009-06-01', 69.00, 5, 'available', 'images/economics.jpg'),
('9787508680002', '原则', '瑞·达利欧', '经济管理', '中信出版社', '2018-01-01', 98.00, 4, 'available', 'images/principles.jpg'),
('9787544268987', '穷爸爸富爸爸', '罗伯特·清崎', '经济管理', '南海出版公司', '2011-04-01', 38.00, 6, 'available', 'images/richdad.jpg'),

-- ============ 哲学社会科学类 ============
('9787508625389', '思考，快与慢', '丹尼尔·卡尼曼', '哲学', '中信出版社', '2012-07-01', 69.00, 5, 'available', 'images/thinking.jpg'),
('9787115100375', '心理学与生活', '理查德·格里格', '社会科学', '人民邮电出版社', '2003-10-01', 88.00, 4, 'available', 'images/psychology.jpg');

-- ================================================
-- 13. 插入借阅记录示例数据
-- ================================================
INSERT INTO `borrow_record` (`reader_id`, `book_id`, `admin_id`, `borrow_time`, `due_time`, `status`) VALUES
(1, 1, 1, NOW(), DATE_ADD(NOW(), INTERVAL 14 DAY), 'borrowed'),
(1, 2, 1, NOW(), DATE_ADD(NOW(), INTERVAL 14 DAY), 'borrowed'),
(2, 14, 2, DATE_SUB(NOW(), INTERVAL 7 DAY), DATE_SUB(NOW(), INTERVAL 7 DAY), 'returned'),
(3, 5, 2, NOW(), DATE_ADD(NOW(), INTERVAL 14 DAY), 'borrowed');

-- 为已归还的记录更新归还时间
UPDATE `borrow_record` SET `return_time` = DATE_SUB(NOW(), INTERVAL 1 DAY) WHERE `status` = 'returned';

-- ================================================
-- 14. 插入预约示例数据
-- ================================================
INSERT INTO `reservation` (`reader_id`, `book_id`, `status`, `expire_time`) VALUES
(2, 12, 'pending', DATE_ADD(NOW(), INTERVAL 7 DAY)),
(4, 22, 'pending', DATE_ADD(NOW(), INTERVAL 7 DAY));

-- ================================================
-- 15. 插入收藏示例数据
-- ================================================
INSERT INTO `favorite` (`reader_id`, `book_id`) VALUES
(1, 4),
(1, 28),
(2, 14),
(3, 7);

-- ================================================
-- 16. 插入评论示例数据
-- ================================================
INSERT INTO `review` (`reader_id`, `book_id`, `rating`, `content`) VALUES
(1, 1, 5, '这本书真的非常好！深入浅出地讲解了Java的核心概念，是学习Java的必读之作。'),
(1, 15, 5, '余华的文字太有力量了，读完之后久久不能平静。'),
(2, 14, 5, '刘慈欣的想象力太丰富了，这本科幻小说让我对宇宙产生了浓厚的兴趣！'),
(2, 5, 4, '设计模式的经典之作，虽然有些内容比较深入，但对于提升编程能力很有帮助。'),
(3, 27, 5, '经济学入门的最佳选择，内容通俗易懂。');

-- ================================================
-- 17. 插入通知示例数据
-- ================================================
INSERT INTO `notification` (`reader_id`, `title`, `content`, `type`, `is_read`) VALUES
(1, '借阅成功', '您已成功借阅《Java编程思想》，请在14天内归还。', 'borrow', 0),
(1, '借阅成功', '您已成功借阅《深入理解Java虚拟机》，请在14天内归还。', 'borrow', 1),
(2, '归还成功', '您已成功归还《三体》，感谢您的阅读。', 'borrow', 0),
(3, '到期提醒', '您借阅的《设计模式》将在7天后到期，请及时归还。', 'overdue', 0),
(4, '预约成功', '您已成功预约《明朝那些事儿》，请等待管理员确认。', 'reservation', 0);

-- ================================================
-- 执行验证：统计各表数据
-- ================================================
SELECT '========================================' AS '======= 数据库初始化完成 =======';
SELECT '总计 30 本图书（含封面素材）' AS '';
SELECT '========================================' AS '';

SELECT 
    COUNT(*) AS '图书总数',
    SUM(stock) AS '库存总量',
    COUNT(DISTINCT category) AS '分类数'
FROM `book`;

SELECT 
    category AS '图书分类',
    COUNT(*) AS '图书数量',
    SUM(stock) AS '库存数量'
FROM `book`
GROUP BY category
ORDER BY COUNT(*) DESC;

SELECT '封面素材路径：webapp/images/*.jpg' AS '提示';
