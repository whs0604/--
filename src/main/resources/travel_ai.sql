-- =========================================================
-- 智慧旅游平台数据库脚本
-- 适用：MySQL 5.0.67 / mysql-connector-java 5.1.10
-- 字符集：utf8（不支持 Emoji）
-- =========================================================

DROP DATABASE IF EXISTS travel_ai;
CREATE DATABASE travel_ai CHARACTER SET utf8 COLLATE utf8_general_ci;
USE travel_ai;

CREATE TABLE `user` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `username` VARCHAR(50) NOT NULL,
  `password` VARCHAR(255) NOT NULL COMMENT 'PBKDF2格式密码',
  `nickname` VARCHAR(50) NOT NULL,
  `gender` ENUM('male','female','other') NOT NULL DEFAULT 'other',
  `phone` VARCHAR(20) DEFAULT NULL,
  `email` VARCHAR(100) DEFAULT NULL,
  `avatar` VARCHAR(255) DEFAULT NULL,
  `role` ENUM('user','admin') NOT NULL DEFAULT 'user',
  `status` ENUM('active','inactive') NOT NULL DEFAULT 'active',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_username` (`username`),
  KEY `idx_user_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='用户表';

CREATE TABLE `destination` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(50) NOT NULL,
  `slug` VARCHAR(80) NOT NULL,
  `province` VARCHAR(50) DEFAULT NULL,
  `adcode` VARCHAR(20) DEFAULT NULL,
  `intro` TEXT,
  `best_season` VARCHAR(100) DEFAULT NULL,
  `suggested_days` VARCHAR(30) DEFAULT NULL,
  `budget_level` VARCHAR(30) DEFAULT NULL,
  `cover_url` VARCHAR(255) DEFAULT NULL,
  `latitude` DECIMAL(10,6) DEFAULT NULL,
  `longitude` DECIMAL(10,6) DEFAULT NULL,
  `featured` TINYINT NOT NULL DEFAULT 0,
  `status` ENUM('draft','published','offline') NOT NULL DEFAULT 'published',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_destination_name` (`name`),
  UNIQUE KEY `uk_destination_slug` (`slug`),
  KEY `idx_destination_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='旅游目的地';

CREATE TABLE `scenic` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `destination_id` INT DEFAULT NULL,
  `name` VARCHAR(100) NOT NULL,
  `city` VARCHAR(50) NOT NULL,
  `category` VARCHAR(50) NOT NULL,
  `tags` VARCHAR(200) DEFAULT NULL,
  `address` VARCHAR(200) DEFAULT NULL,
  `summary` VARCHAR(500) DEFAULT NULL,
  `content` TEXT,
  `ticket_price` DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  `open_time` VARCHAR(100) DEFAULT NULL,
  `image_url` VARCHAR(255) DEFAULT NULL,
  `latitude` DECIMAL(10,6) DEFAULT NULL,
  `longitude` DECIMAL(10,6) DEFAULT NULL,
  `amap_poi_id` VARCHAR(50) DEFAULT NULL,
  `view_count` INT NOT NULL DEFAULT 0,
  `status` ENUM('online','offline') NOT NULL DEFAULT 'online',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_scenic_name` (`name`),
  KEY `idx_scenic_city` (`city`),
  KEY `idx_scenic_category` (`category`),
  KEY `idx_scenic_status` (`status`)
  ,CONSTRAINT `fk_scenic_destination` FOREIGN KEY (`destination_id`) REFERENCES `destination` (`id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='景点表';

CREATE TABLE `food` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `destination_id` INT NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `category` VARCHAR(50) DEFAULT NULL,
  `description` TEXT,
  `taste` VARCHAR(100) DEFAULT NULL,
  `avg_price` DECIMAL(10,2) DEFAULT 0.00,
  `recommend_area` VARCHAR(150) DEFAULT NULL,
  `image_url` VARCHAR(255) DEFAULT NULL,
  `status` ENUM('draft','published','offline') NOT NULL DEFAULT 'published',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_food_destination` (`destination_id`),
  CONSTRAINT `fk_food_destination` FOREIGN KEY (`destination_id`) REFERENCES `destination` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='地方美食';

CREATE TABLE `restaurant` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `destination_id` INT NOT NULL,
  `name` VARCHAR(120) NOT NULL,
  `address` VARCHAR(255) DEFAULT NULL,
  `latitude` DECIMAL(10,6) DEFAULT NULL,
  `longitude` DECIMAL(10,6) DEFAULT NULL,
  `rating` DECIMAL(3,1) DEFAULT 0.0,
  `avg_cost` DECIMAL(10,2) DEFAULT 0.00,
  `specialties` VARCHAR(255) DEFAULT NULL,
  `image_url` VARCHAR(255) DEFAULT NULL,
  `source` VARCHAR(30) DEFAULT 'manual',
  `amap_poi_id` VARCHAR(50) DEFAULT NULL,
  `status` ENUM('draft','published','offline') NOT NULL DEFAULT 'published',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_restaurant_amap` (`amap_poi_id`),
  KEY `idx_restaurant_destination` (`destination_id`),
  CONSTRAINT `fk_restaurant_destination` FOREIGN KEY (`destination_id`) REFERENCES `destination` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='推荐餐厅';

CREATE TABLE `accommodation_area` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `destination_id` INT NOT NULL,
  `name` VARCHAR(100) NOT NULL,
  `advantages` TEXT,
  `disadvantages` TEXT,
  `suitable_for` VARCHAR(150) DEFAULT NULL,
  `transport_score` INT NOT NULL DEFAULT 3,
  `avg_price` DECIMAL(10,2) DEFAULT 0.00,
  `image_url` VARCHAR(255) DEFAULT NULL,
  `status` ENUM('draft','published','offline') NOT NULL DEFAULT 'published',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_accommodation_destination` (`destination_id`),
  CONSTRAINT `fk_accommodation_destination` FOREIGN KEY (`destination_id`) REFERENCES `destination` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='住宿区域';

CREATE TABLE `travel_tip` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `destination_id` INT NOT NULL,
  `title` VARCHAR(150) NOT NULL,
  `tip_type` ENUM('warning','transport','weather','booking','safety','saving') NOT NULL DEFAULT 'warning',
  `content` TEXT NOT NULL,
  `severity` ENUM('info','important','critical') NOT NULL DEFAULT 'info',
  `status` ENUM('draft','published','offline') NOT NULL DEFAULT 'published',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_tip_destination` (`destination_id`),
  CONSTRAINT `fk_tip_destination` FOREIGN KEY (`destination_id`) REFERENCES `destination` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='避雷与旅行提示';

CREATE TABLE `itinerary_template` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `destination_id` INT NOT NULL,
  `title` VARCHAR(150) NOT NULL,
  `days` INT NOT NULL DEFAULT 1,
  `theme` VARCHAR(100) DEFAULT NULL,
  `budget` DECIMAL(10,2) DEFAULT 0.00,
  `summary` VARCHAR(500) DEFAULT NULL,
  `cover_url` VARCHAR(255) DEFAULT NULL,
  `status` ENUM('draft','published','offline') NOT NULL DEFAULT 'published',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_itinerary_destination` (`destination_id`),
  CONSTRAINT `fk_itinerary_destination` FOREIGN KEY (`destination_id`) REFERENCES `destination` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='行程模板';

CREATE TABLE `itinerary_item` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `template_id` INT NOT NULL,
  `day_no` INT NOT NULL,
  `period` VARCHAR(30) NOT NULL,
  `title` VARCHAR(150) NOT NULL,
  `item_type` VARCHAR(30) DEFAULT 'scenic',
  `ref_id` INT DEFAULT NULL,
  `description` VARCHAR(1000) DEFAULT NULL,
  `transport` VARCHAR(200) DEFAULT NULL,
  `sort_order` INT NOT NULL DEFAULT 0,
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_item_template` (`template_id`),
  CONSTRAINT `fk_item_template` FOREIGN KEY (`template_id`) REFERENCES `itinerary_template` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='行程节点';

CREATE TABLE `media_asset` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `biz_type` VARCHAR(30) NOT NULL,
  `biz_id` INT DEFAULT NULL,
  `url` VARCHAR(255) NOT NULL,
  `alt_text` VARCHAR(150) DEFAULT NULL,
  `source` VARCHAR(100) DEFAULT NULL,
  `sort_order` INT NOT NULL DEFAULT 0,
  `status` ENUM('active','disabled') NOT NULL DEFAULT 'active',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_media_biz` (`biz_type`,`biz_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='媒体素材库';

CREATE TABLE `api_call_log` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `provider` VARCHAR(30) NOT NULL,
  `api_name` VARCHAR(50) NOT NULL,
  `request_summary` VARCHAR(500) DEFAULT NULL,
  `status_code` INT DEFAULT 0,
  `success` TINYINT NOT NULL DEFAULT 0,
  `duration_ms` INT NOT NULL DEFAULT 0,
  `error_message` VARCHAR(500) DEFAULT NULL,
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_api_provider` (`provider`),
  KEY `idx_api_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='外部API调用日志';

CREATE TABLE `admin_audit_log` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `admin_id` INT NOT NULL,
  `module` VARCHAR(50) NOT NULL,
  `action` VARCHAR(50) NOT NULL,
  `target_id` INT DEFAULT NULL,
  `detail` VARCHAR(500) DEFAULT NULL,
  `ip` VARCHAR(50) DEFAULT NULL,
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_audit_admin` (`admin_id`),
  KEY `idx_audit_time` (`create_time`),
  CONSTRAINT `fk_audit_admin` FOREIGN KEY (`admin_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='管理员审计日志';

CREATE TABLE `strategy` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `title` VARCHAR(150) NOT NULL,
  `destination` VARCHAR(100) NOT NULL,
  `tags` VARCHAR(200) DEFAULT NULL,
  `summary` VARCHAR(500) DEFAULT NULL,
  `content` TEXT NOT NULL,
  `cover_url` VARCHAR(255) DEFAULT NULL,
  `audit_status` ENUM('pending','approved','rejected') NOT NULL DEFAULT 'pending',
  `view_count` INT NOT NULL DEFAULT 0,
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_strategy_user` (`user_id`),
  KEY `idx_strategy_status` (`audit_status`),
  KEY `idx_strategy_destination` (`destination`),
  CONSTRAINT `fk_strategy_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='旅游攻略表';

CREATE TABLE `comment` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `target_type` ENUM('scenic','strategy') NOT NULL,
  `target_id` INT NOT NULL,
  `rating` INT NOT NULL DEFAULT 5,
  `content` VARCHAR(1000) NOT NULL,
  `status` ENUM('visible','hidden') NOT NULL DEFAULT 'visible',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_comment_user_target` (`user_id`,`target_type`,`target_id`),
  KEY `idx_comment_target` (`target_type`,`target_id`),
  KEY `idx_comment_status` (`status`),
  CONSTRAINT `fk_comment_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='评论评分表';

CREATE TABLE `favorite` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `target_type` ENUM('scenic','strategy') NOT NULL,
  `target_id` INT NOT NULL,
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_favorite_user_target` (`user_id`,`target_type`,`target_id`),
  KEY `idx_favorite_target` (`target_type`,`target_id`),
  CONSTRAINT `fk_favorite_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='收藏表';

CREATE TABLE `browse_history` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `scenic_id` INT NOT NULL,
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_browse_user` (`user_id`),
  KEY `idx_browse_scenic` (`scenic_id`),
  CONSTRAINT `fk_browse_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE,
  CONSTRAINT `fk_browse_scenic` FOREIGN KEY (`scenic_id`) REFERENCES `scenic` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='景点浏览记录表';

CREATE TABLE `ai_chat` (
  `id` INT NOT NULL AUTO_INCREMENT,
  `user_id` INT NOT NULL,
  `question` VARCHAR(1000) NOT NULL,
  `answer` TEXT NOT NULL,
  `chat_type` ENUM('qa','route','budget') NOT NULL DEFAULT 'qa',
  `call_status` ENUM('success','fallback','failed') NOT NULL DEFAULT 'success',
  `provider_name` VARCHAR(20) NOT NULL DEFAULT 'agnes',
  `create_time` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_ai_chat_user` (`user_id`),
  CONSTRAINT `fk_ai_chat_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 COMMENT='AI对话记录表';

-- 演示账号：admin / Admin@123，traveler / User@123
INSERT INTO `user` (`username`,`password`,`nickname`,`gender`,`phone`,`email`,`role`,`status`) VALUES
('admin','pbkdf2$65536$YWRtaW4tc2FsdC0xMjM0NQ==$pxBbG0zq4FiSOrcsk1rkyco5P1EauyaFbgHnxbAlZgc=','系统管理员','other','13800000000','admin@travel.local','admin','active'),
('traveler','pbkdf2$65536$dXNlci1zYWx0LTEyMzQ1Ng==$4/vSz08b1bkuQtP7jW9WyghKyusSNdXWUIIM9Z1VdLY=','旅行达人','female','13800138001','traveler@example.com','user','active');

INSERT INTO `destination` (`name`,`slug`,`province`,`adcode`,`intro`,`best_season`,`suggested_days`,`budget_level`,`cover_url`,`latitude`,`longitude`,`featured`) VALUES
('北京','beijing','北京','110000','古都北京汇集皇家建筑、博物馆与现代都市生活。','春季、秋季','3-5天','中高','https://images.unsplash.com/photo-1508804185872-d7badad00f7d?auto=format&fit=crop&w=1600&q=80',39.904200,116.407400,1),
('杭州','hangzhou','浙江','330100','西湖山水、江南园林和茶文化构成杭州的慢生活气质。','春季、秋季','2-4天','中等','https://images.unsplash.com/photo-1547981609-4b6bfe67ca0b?auto=format&fit=crop&w=1600&q=80',30.274100,120.155100,1),
('阿坝','aba','四川','513200','雪山、湖泊、森林与多民族文化共同构成高原秘境。','夏季、秋季','3-5天','中高','https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1600&q=80',31.899400,102.224800,0),
('西安','xian','陕西','610100','十三朝古都，以历史遗迹、博物馆和西北美食闻名。','春季、秋季','3-4天','中等','https://images.unsplash.com/photo-1524413840807-0c3cb6fa808d?auto=format&fit=crop&w=1600&q=80',34.341600,108.939800,1),
('厦门','xiamen','福建','350200','海滨风光、闽南文化与悠闲街巷相互交融。','春季、秋冬','3-4天','中等','https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1600&q=80',24.479800,118.089400,1),
('张家界','zhangjiajie','湖南','430800','奇峰峡谷和森林云海组成极具辨识度的自然景观。','春季、秋季','3-4天','中高','https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=1600&q=80',29.117100,110.479200,0),
('上海','shanghai','上海','310000','现代都市景观、海派文化与丰富商业娱乐体验并存。','全年','3-5天','较高','https://images.unsplash.com/photo-1548919973-5cef591cdbc9?auto=format&fit=crop&w=1600&q=80',31.230400,121.473700,1),
('哈尔滨','harbin','黑龙江','230100','融合冰雪体验、欧式建筑、松花江风光与东北饮食文化的北国城市。','12月至次年2月、6月至8月','3-4天','中等','https://images.unsplash.com/photo-1517299321609-52687d1bc55a?auto=format&fit=crop&w=1600&q=80',45.803800,126.534900,1);

INSERT INTO `scenic` (`destination_id`,`name`,`city`,`category`,`tags`,`address`,`summary`,`content`,`ticket_price`,`open_time`,`image_url`,`view_count`) VALUES
(1,'故宫博物院','北京','人文古迹','历史,建筑,博物馆','北京市东城区景山前街4号','走进紫禁城，感受明清宫廷建筑与珍贵文物。','建议提前实名预约，从午门进入，按中轴线游览三大殿与后三宫。节假日客流较大，请合理安排时间。',60.00,'08:30-17:00','https://images.unsplash.com/photo-1508804185872-d7badad00f7d?auto=format&fit=crop&w=1200&q=80',2680),
(1,'八达岭长城','北京','人文古迹','历史,徒步,建筑','北京市延庆区军都山关沟古道北口','万里长城的重要组成部分，气势雄伟。','可乘高铁或景区专线前往，建议穿防滑鞋并携带饮用水。北线视野开阔，适合初次游览。',40.00,'06:30-16:30','https://images.unsplash.com/photo-1508804185872-d7badad00f7d?auto=format&fit=crop&w=1200&q=80',2210),
(2,'西湖风景名胜区','杭州','自然风光','湖泊,园林,摄影','浙江省杭州市西湖区龙井路1号','湖光山色与人文古迹交相辉映。','推荐断桥、白堤、孤山、苏堤路线，可步行、骑行或乘船。春秋两季体验最佳。',0.00,'全天开放','https://images.unsplash.com/photo-1547981609-4b6bfe67ca0b?auto=format&fit=crop&w=1200&q=80',3150),
(3,'九寨沟风景名胜区','阿坝','自然风光','湖泊,森林,摄影','四川省阿坝藏族羌族自治州九寨沟县','以翠海、叠瀑、彩林和雪峰闻名。','景区海拔较高，建议乘观光车分区游览，并准备防晒、保暖用品。',190.00,'08:00-17:00','https://images.unsplash.com/photo-1500530855697-b586d89ba3ee?auto=format&fit=crop&w=1200&q=80',1980),
(4,'秦始皇帝陵博物院','西安','博物馆','历史,考古,亲子','陕西省西安市临潼区秦陵北路','世界著名考古遗址，展示秦代军阵与工艺。','建议先参观一号坑，再游览二号坑、三号坑和文物陈列厅，可预约讲解服务。',120.00,'08:30-17:00','https://images.unsplash.com/photo-1524413840807-0c3cb6fa808d?auto=format&fit=crop&w=1200&q=80',1760),
(5,'鼓浪屿','厦门','海滨海岛','海岛,建筑,音乐','福建省厦门市思明区','融合海岛风光、历史建筑和音乐文化。','需提前购买轮渡票。岛上以步行为主，推荐日光岩、菽庄花园和历史建筑路线。',0.00,'全天开放','https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1200&q=80',2430),
(6,'张家界国家森林公园','张家界','自然风光','山岳,徒步,摄影','湖南省张家界市武陵源区','石英砂岩峰林地貌壮观独特。','建议安排2-3天，分天游览袁家界、杨家界、天子山和金鞭溪。',228.00,'07:00-18:00','https://images.unsplash.com/photo-1464822759023-fed622ff2c3b?auto=format&fit=crop&w=1200&q=80',1650),
(7,'上海迪士尼度假区','上海','主题乐园','亲子,娱乐,演出','上海市浦东新区川沙新镇','适合亲子与朋友出游的大型主题乐园。','提前下载官方应用查看排队时间，热门项目建议开园后优先体验。',475.00,'以当日公告为准','https://images.unsplash.com/photo-1566576912321-d58ddd7a6088?auto=format&fit=crop&w=1200&q=80',2870),
(8,'中央大街','哈尔滨','城市街区','建筑,夜景,美食','哈尔滨市道里区中央大街','百年欧式建筑街区，是认识哈尔滨城市气质的第一站。','建议从经纬街一侧进入，步行欣赏保护建筑，途中可品尝冰棍、红肠和面包。冬季路面较滑。',0.00,'全天开放','https://images.unsplash.com/photo-1517299321609-52687d1bc55a?auto=format&fit=crop&w=1200&q=80',1850),
(8,'圣索菲亚教堂','哈尔滨','人文古迹','建筑,摄影,历史','哈尔滨市道里区透笼街88号','哈尔滨代表性建筑地标，适合建筑与城市历史爱好者。','外广场适合拍摄全景，内部展览与开放时间请以官方公告为准。建议与中央大街连线游览。',20.00,'以官方公告为准','https://images.unsplash.com/photo-1519817650390-64a93db51149?auto=format&fit=crop&w=1200&q=80',1680),
(8,'哈尔滨冰雪大世界','哈尔滨','主题乐园','冰雪,夜景,亲子','哈尔滨市松北区松北大道西侧','大型冰雪景观和娱乐项目集中地，是冬季哈尔滨核心体验。','每年开放时间受天气影响，必须提前确认官方开园信息。做好面部、手脚保暖，并准备充电宝。',300.00,'冬季开放，以官方公告为准','https://images.unsplash.com/photo-1483664852095-d6cc6870702d?auto=format&fit=crop&w=1200&q=80',2100),
(8,'太阳岛风景区','哈尔滨','自然风光','公园,雪博会,亲子','哈尔滨市松北区警备路3号','松花江北岸的大型生态景区，冬季常有雪雕艺术活动。','景区范围较大，提前规划入口和接驳。冬季与冰雪项目组合游览，夏季适合休闲散步。',30.00,'以官方公告为准','https://images.unsplash.com/photo-1483347756197-71ef80e95f73?auto=format&fit=crop&w=1200&q=80',1320),
(8,'东北虎林园','哈尔滨','亲子体验','动物,科普,亲子','哈尔滨市松北区松北街88号','以东北虎保护和科普展示为主题。','乘坐观光车辆游览时遵守安全规定，不投喂、不下车。旺季建议提前到达。',110.00,'以官方公告为准','https://images.unsplash.com/photo-1561731216-c3a4d99437d5?auto=format&fit=crop&w=1200&q=80',1160),
(8,'伏尔加庄园','哈尔滨','人文建筑','建筑,摄影,度假','哈尔滨市香坊区成高子镇','以俄式建筑与园林景观为特色的文化度假景区。','距离市区较远，适合安排半天至一天。优先确认接驳方式和返程时间。',150.00,'以官方公告为准','https://images.unsplash.com/photo-1547448415-e9f5b28e570d?auto=format&fit=crop&w=1200&q=80',980),
(8,'松花江铁路桥','哈尔滨','城市景观','江景,日落,摄影','哈尔滨市道里区斯大林街附近','横跨松花江的城市景观步道，可欣赏江面和城市天际线。','冬季江面活动存在安全边界，请只在开放区域活动，切勿进入未确认安全的冰面。',0.00,'全天开放','https://images.unsplash.com/photo-1473445361085-b9a07f55608b?auto=format&fit=crop&w=1200&q=80',1250),
(8,'黑龙江省博物馆','哈尔滨','博物馆','历史,文化,室内','哈尔滨市南岗区红军街50号','了解黑龙江自然历史和地方文化的室内场馆。','适合作为寒冷天气的室内安排，开放和预约规则以官方信息为准。',0.00,'以官方公告为准','https://images.unsplash.com/photo-1564399579883-451a5d44ec08?auto=format&fit=crop&w=1200&q=80',720);

UPDATE scenic SET latitude=45.771300,longitude=126.616900 WHERE name='中央大街';
UPDATE scenic SET latitude=45.769700,longitude=126.627000 WHERE name='圣索菲亚教堂';
UPDATE scenic SET latitude=45.814600,longitude=126.568400 WHERE name='哈尔滨冰雪大世界';
UPDATE scenic SET latitude=45.800600,longitude=126.590700 WHERE name='太阳岛风景区';
UPDATE scenic SET latitude=45.821600,longitude=126.610200 WHERE name='东北虎林园';
UPDATE scenic SET latitude=45.721500,longitude=126.867000 WHERE name='伏尔加庄园';
UPDATE scenic SET latitude=45.783700,longitude=126.603900 WHERE name='松花江铁路桥';
UPDATE scenic SET latitude=45.759900,longitude=126.633200 WHERE name='黑龙江省博物馆';

INSERT INTO `food` (`destination_id`,`name`,`category`,`description`,`taste`,`avg_price`,`recommend_area`,`image_url`) VALUES
(8,'锅包肉','东北菜','哈尔滨代表性菜品，外壳酥脆、酸甜开胃。优先选择现点现炸的餐厅。','酸甜、酥脆',58.00,'道里区、南岗区老字号餐厅','https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=900&q=80'),
(8,'哈尔滨红肠','地方特产','带有烟熏和蒜香风味，可即食也可作为伴手礼。购买时注意冷藏和保质期。','烟熏、咸香',35.00,'中央大街周边正规门店','https://images.unsplash.com/photo-1529692236671-f1f6cf9683ba?auto=format&fit=crop&w=900&q=80'),
(8,'大列巴','烘焙面包','俄式风格大面包，口感扎实，适合搭配果酱或红菜汤。','麦香、微酸',28.00,'中央大街、秋林商圈','https://images.unsplash.com/photo-1509440159596-0249088772ff?auto=format&fit=crop&w=900&q=80'),
(8,'马迭尔冰棍','甜品','中央大街经典冷饮，即使冬季也有游客体验。低温环境下量力而行。','奶香、清甜',8.00,'中央大街','https://images.unsplash.com/photo-1497034825429-c343d7c6a68f?auto=format&fit=crop&w=900&q=80'),
(8,'铁锅炖','东北菜','将鱼、排骨或大鹅与土豆、粉条等食材慢炖，适合多人分享。','浓郁、咸香',90.00,'道外区、居民区餐馆','https://images.unsplash.com/photo-1547592166-23ac45744acd?auto=format&fit=crop&w=900&q=80'),
(8,'杀猪菜','东北菜','酸菜、白肉和血肠等组合的传统东北菜，分量通常较大。','酸香、醇厚',65.00,'道外区东北菜馆','https://images.unsplash.com/photo-1547592180-85f173990554?auto=format&fit=crop&w=900&q=80'),
(8,'俄式西餐','异国料理','受城市历史影响形成的俄式餐饮体验，常见红菜汤、罐焖牛肉等。','浓郁、奶香',120.00,'中央大街周边','https://images.unsplash.com/photo-1414235077428-338989a2e8c0?auto=format&fit=crop&w=900&q=80'),
(8,'东北烧烤','烧烤','品类丰富、烟火气浓，适合晚间聚餐。点餐时先确认分量和价格。','咸香、炭烤',70.00,'道外区、师大夜市周边','https://images.unsplash.com/photo-1529193591184-b1d58069ecdd?auto=format&fit=crop&w=900&q=80');

INSERT INTO `restaurant` (`destination_id`,`name`,`address`,`rating`,`avg_cost`,`specialties`,`image_url`,`source`) VALUES
(8,'中央大街俄式餐饮示范店','中央大街商圈',4.5,130.00,'红菜汤,罐焖牛肉,大列巴','https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?auto=format&fit=crop&w=900&q=80','editorial'),
(8,'道外传统东北菜示范店','道外老街商圈',4.6,75.00,'锅包肉,杀猪菜,地三鲜','https://images.unsplash.com/photo-1552566626-52f8b828add9?auto=format&fit=crop&w=900&q=80','editorial'),
(8,'松北铁锅炖示范店','松北区冰雪大世界周边',4.4,95.00,'铁锅炖大鹅,贴饼子','https://images.unsplash.com/photo-1515003197210-e0cd71810b5f?auto=format&fit=crop&w=900&q=80','editorial');

INSERT INTO `accommodation_area` (`destination_id`,`name`,`advantages`,`disadvantages`,`suitable_for`,`transport_score`,`avg_price`,`image_url`) VALUES
(8,'中央大街与索菲亚教堂周边','步行可达多个城市地标，餐饮和夜景丰富。','旺季房价较高，部分老建筑酒店隔音一般。','首次到访、城市漫游、摄影游客',5,420.00,'https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=900&q=80'),
(8,'哈尔滨站与博物馆周边','铁路到达便利，地铁与公交换乘方便。','街区旅行氛围不如中央大街集中。','短途停留、公共交通出行',5,300.00,'https://images.unsplash.com/photo-1564501049412-61c2a3083791?auto=format&fit=crop&w=900&q=80'),
(8,'松北区','靠近冰雪大世界、太阳岛和虎林园，适合冰雪主题行程。','前往老城区距离较远，晚间交通需提前安排。','亲子游客、冰雪主题游客',3,380.00,'https://images.unsplash.com/photo-1551882547-ff40c63fe5fa?auto=format&fit=crop&w=900&q=80');

INSERT INTO `travel_tip` (`destination_id`,`title`,`tip_type`,`content`,`severity`) VALUES
(8,'冬季保暖不能只看气温','weather','室外停留时间长时需准备防风外套、保暖内层、帽子、围巾、防水手套和防滑鞋；手机低温耗电快，充电宝应贴身保温。','critical'),
(8,'冰雪项目开放时间每年变化','booking','冰雪大世界、雪博会等项目受气温和建设进度影响，出行前必须查看官方开闭园公告，不要仅依赖往年攻略。','critical'),
(8,'不要进入未开放冰面','safety','松花江冰面活动必须在官方开放区域内进行，不跨越警戒线，不参与无资质经营者组织的冰上项目。','critical'),
(8,'景区周边消费先确认价格','warning','购买特产、乘坐车辆或体验项目之前先确认单价、计价方式和退改规则，保留付款凭证。','important'),
(8,'旺季住宿交通提前锁定','booking','元旦、春节和寒假是冬季高峰，建议预订可取消住宿并提前确认机场、车站到酒店的交通方案。','important'),
(8,'室内外温差大','weather','频繁进入商场和餐厅时注意分层穿衣，避免大量出汗后立即返回严寒室外。','info'),
(8,'餐厅分量通常较大','saving','东北菜和铁锅炖分量较大，先少量点餐，不够再加，既节约预算也避免浪费。','info'),
(8,'跨区域行程不要排太满','transport','老城区、松北区和远郊景点距离较大，同一天尽量安排同一区域，减少冬季堵车和等车时间。','important');

INSERT INTO `itinerary_template` (`destination_id`,`title`,`days`,`theme`,`budget`,`summary`,`cover_url`) VALUES
(8,'哈尔滨经典冰雪三日游',3,'冰雪,建筑,美食',3000.00,'覆盖中央大街、索菲亚教堂、冰雪大世界、太阳岛与东北美食。','https://images.unsplash.com/photo-1517299321609-52687d1bc55a?auto=format&fit=crop&w=1200&q=80'),
(8,'哈尔滨城市建筑与美食两日游',2,'建筑,摄影,美食',1800.00,'以老城区建筑漫步和本地餐饮体验为主，适合非冰雪季。','https://images.unsplash.com/photo-1519817650390-64a93db51149?auto=format&fit=crop&w=1200&q=80');

INSERT INTO `itinerary_item` (`template_id`,`day_no`,`period`,`title`,`item_type`,`ref_id`,`description`,`transport`,`sort_order`) VALUES
(1,1,'上午','圣索菲亚教堂','scenic',10,'参观建筑外观和城市历史展览。','步行或地铁',1),
(1,1,'下午','中央大街','scenic',9,'建筑漫步，途中体验红肠、大列巴与冰棍。','步行',2),
(1,1,'晚上','松花江铁路桥','scenic',15,'欣赏江景与城市夜色，只在开放区域活动。','步行',3),
(1,2,'上午','太阳岛风景区','scenic',12,'冬季结合雪雕活动，夏季进行生态休闲。','地铁与接驳',1),
(1,2,'下午至晚上','哈尔滨冰雪大世界','scenic',11,'预留充足时间体验冰雪景观和夜景。','地铁',2),
(1,3,'上午','东北虎林园','scenic',13,'乘坐观光车辆进行动物保护科普体验。','公交或网约车',1),
(1,3,'下午','黑龙江省博物馆','scenic',16,'以室内文化参观结束行程。','地铁',2),
(2,1,'上午','圣索菲亚教堂','scenic',10,'拍摄城市代表性建筑。','步行',1),
(2,1,'下午','中央大街','scenic',9,'建筑观察与俄式餐饮体验。','步行',2),
(2,2,'上午','黑龙江省博物馆','scenic',16,'了解地方历史文化。','地铁',1),
(2,2,'下午','道外老街与东北菜','food',1,'体验传统街区与锅包肉等地方菜。','公交或网约车',2);

INSERT INTO `strategy` (`user_id`,`title`,`destination`,`tags`,`summary`,`content`,`cover_url`,`audit_status`,`view_count`) VALUES
(2,'杭州西湖一日慢游路线','杭州','西湖,骑行,美食','从断桥出发，用一天时间感受西湖经典景观。','上午从断桥步行至孤山，中午在湖滨用餐，下午骑行苏堤并乘船看三潭印月，傍晚在湖滨欣赏日落。','https://images.unsplash.com/photo-1547981609-4b6bfe67ca0b?auto=format&fit=crop&w=1200&q=80','approved',356),
(2,'第一次去西安的三日安排','西安','历史,美食,博物馆','覆盖兵马俑、城墙和陕西历史博物馆。','第一天参观城墙和钟鼓楼；第二天前往兵马俑与华清宫；第三天参观陕西历史博物馆和大雁塔。','https://images.unsplash.com/photo-1524413840807-0c3cb6fa808d?auto=format&fit=crop&w=1200&q=80','approved',284);

INSERT INTO `comment` (`user_id`,`target_type`,`target_id`,`rating`,`content`) VALUES
(2,'scenic',1,5,'建筑和文物都非常震撼，建议一定提前预约。'),
(2,'scenic',3,5,'适合慢慢散步，傍晚的湖边景色很美。');

INSERT INTO `favorite` (`user_id`,`target_type`,`target_id`) VALUES
(2,'scenic',3),(2,'strategy',2);

INSERT INTO `browse_history` (`user_id`,`scenic_id`) VALUES
(2,1),(2,3),(2,3),(2,5);

SELECT 'travel_ai 数据库初始化完成' AS result;
SELECT COUNT(*) AS scenic_count FROM scenic;
SELECT COUNT(*) AS strategy_count FROM strategy;
