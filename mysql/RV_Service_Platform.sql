/*
 Navicat Premium Data Transfer

 Source Server         : RV_Service_Platform
 Source Server Type    : MySQL
 Source Server Version : 80039 (8.0.39)
 Source Host           : localhost:3306
 Source Schema         : rv_service_platform

 Target Server Type    : MySQL
 Target Server Version : 80039 (8.0.39)
 File Encoding         : 65001

 Date: 27/01/2026 10:39:57
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for chat_sessions
-- ----------------------------
DROP TABLE IF EXISTS `chat_sessions`;
CREATE TABLE `chat_sessions`  (
  `session_id` int NOT NULL AUTO_INCREMENT,
  `vehicle_id` int NOT NULL,
  `tenant_id` int NOT NULL,
  `owner_id` int NOT NULL,
  `order_id` int NULL DEFAULT NULL,
  `session_type` enum('pre_order','order') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'pre_order',
  `status` enum('active','closed') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'active',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`session_id`) USING BTREE,
  UNIQUE INDEX `unique_pre_order`(`vehicle_id` ASC, `tenant_id` ASC, `session_type` ASC) USING BTREE,
  INDEX `order_id`(`order_id` ASC) USING BTREE,
  INDEX `idx_tenant`(`tenant_id` ASC) USING BTREE,
  INDEX `idx_owner`(`owner_id` ASC) USING BTREE,
  CONSTRAINT `chat_sessions_ibfk_1` FOREIGN KEY (`vehicle_id`) REFERENCES `vehicles` (`vehicle_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chat_sessions_ibfk_2` FOREIGN KEY (`tenant_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chat_sessions_ibfk_3` FOREIGN KEY (`owner_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `chat_sessions_ibfk_4` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of chat_sessions
-- ----------------------------
INSERT INTO `chat_sessions` VALUES (10, 36, 10, 11, NULL, 'pre_order', 'active', '2026-01-26 11:00:02', '2026-01-26 11:00:25');

-- ----------------------------
-- Table structure for messages
-- ----------------------------
DROP TABLE IF EXISTS `messages`;
CREATE TABLE `messages`  (
  `message_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NULL DEFAULT NULL,
  `sender_id` int NOT NULL,
  `receiver_id` int NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `message_type` enum('text','image','file') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'text',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `session_id` int NULL DEFAULT NULL,
  `is_read` tinyint(1) NULL DEFAULT 0,
  PRIMARY KEY (`message_id`) USING BTREE,
  INDEX `idx_order`(`order_id` ASC) USING BTREE,
  INDEX `idx_sender`(`sender_id` ASC) USING BTREE,
  INDEX `idx_receiver`(`receiver_id` ASC) USING BTREE,
  INDEX `idx_created`(`created_at` ASC) USING BTREE,
  INDEX `session_id`(`session_id` ASC) USING BTREE,
  CONSTRAINT `messages_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `messages_ibfk_2` FOREIGN KEY (`sender_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `messages_ibfk_3` FOREIGN KEY (`receiver_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 57 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of messages
-- ----------------------------
INSERT INTO `messages` VALUES (1, NULL, 3, 5, '1', 'text', '2025-12-02 07:55:49', NULL, 0);
INSERT INTO `messages` VALUES (2, NULL, 3, 5, 'test', 'text', '2025-12-02 07:56:08', NULL, 0);
INSERT INTO `messages` VALUES (3, NULL, 3, 5, 'test', 'text', '2025-12-02 07:56:25', NULL, 0);
INSERT INTO `messages` VALUES (4, NULL, 3, 5, '1', 'text', '2025-12-03 09:35:04', NULL, 0);
INSERT INTO `messages` VALUES (5, NULL, 5, 3, '1', 'text', '2025-12-03 09:35:30', NULL, 0);
INSERT INTO `messages` VALUES (28, NULL, 3, 5, '测试test', 'text', '2025-12-26 10:32:43', 8, 1);
INSERT INTO `messages` VALUES (29, NULL, 3, 5, '测试测试', 'text', '2026-01-05 09:24:24', 8, 1);
INSERT INTO `messages` VALUES (33, NULL, 3, 5, '111', 'text', '2026-01-05 09:41:02', 8, 1);
INSERT INTO `messages` VALUES (34, NULL, 3, 5, '222', 'text', '2026-01-05 09:41:37', 8, 1);
INSERT INTO `messages` VALUES (35, NULL, 3, 5, '111', 'text', '2026-01-05 09:49:49', 8, 1);
INSERT INTO `messages` VALUES (36, NULL, 3, 5, '22', 'text', '2026-01-05 10:02:52', 8, 1);
INSERT INTO `messages` VALUES (37, NULL, 3, 5, '33', 'text', '2026-01-05 10:03:07', 8, 1);
INSERT INTO `messages` VALUES (38, NULL, 3, 5, '111', 'text', '2026-01-05 10:09:58', 8, 1);
INSERT INTO `messages` VALUES (39, NULL, 5, 3, '111', 'text', '2026-01-05 10:10:33', 8, 1);
INSERT INTO `messages` VALUES (40, NULL, 3, 5, '111', 'text', '2026-01-05 10:10:42', 8, 1);
INSERT INTO `messages` VALUES (41, NULL, 3, 5, '111', 'text', '2026-01-05 10:18:44', 8, 1);
INSERT INTO `messages` VALUES (42, NULL, 3, 5, 'qq', 'text', '2026-01-05 10:18:53', 8, 1);
INSERT INTO `messages` VALUES (43, NULL, 3, 5, 'q', 'text', '2026-01-05 10:19:35', 8, 1);
INSERT INTO `messages` VALUES (44, NULL, 3, 5, '1', 'text', '2026-01-05 10:23:44', 8, 1);
INSERT INTO `messages` VALUES (45, NULL, 5, 3, '1', 'text', '2026-01-05 10:25:29', 8, 1);
INSERT INTO `messages` VALUES (46, NULL, 3, 5, '11', 'text', '2026-01-05 10:32:53', 8, 1);
INSERT INTO `messages` VALUES (47, NULL, 3, 5, '11', 'text', '2026-01-05 10:37:54', 8, 1);
INSERT INTO `messages` VALUES (48, NULL, 3, 5, '3', 'text', '2026-01-05 10:38:26', 8, 1);
INSERT INTO `messages` VALUES (49, NULL, 3, 5, '1', 'text', '2026-01-05 10:42:26', 8, 1);
INSERT INTO `messages` VALUES (50, NULL, 5, 3, '1', 'text', '2026-01-05 10:42:50', 8, 1);
INSERT INTO `messages` VALUES (51, NULL, 5, 3, '22', 'text', '2026-01-22 17:13:25', 8, 1);
INSERT INTO `messages` VALUES (52, NULL, 3, 5, '1', 'text', '2026-01-22 17:13:36', 8, 1);
INSERT INTO `messages` VALUES (53, NULL, 3, 5, '测试', 'text', '2026-01-22 17:24:31', 9, 1);
INSERT INTO `messages` VALUES (54, NULL, 5, 3, '测试', 'text', '2026-01-22 17:24:42', 9, 0);
INSERT INTO `messages` VALUES (55, NULL, 10, 11, '你好车主', 'text', '2026-01-26 11:00:14', 10, 1);
INSERT INTO `messages` VALUES (56, NULL, 11, 10, '你好租户', 'text', '2026-01-26 11:00:25', 10, 1);

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders`  (
  `order_id` int NOT NULL AUTO_INCREMENT,
  `order_number` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `tenant_id` int NOT NULL,
  `vehicle_id` int NOT NULL,
  `start_date` date NOT NULL,
  `end_date` date NOT NULL,
  `total_days` int NOT NULL,
  `total_amount` decimal(10, 2) NOT NULL,
  `order_status` enum('pending','confirmed','paid','active','completed','cancelled','refunded') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'pending',
  `pickup_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `dropoff_location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `special_requests` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`order_id`) USING BTREE,
  UNIQUE INDEX `order_number`(`order_number` ASC) USING BTREE,
  INDEX `idx_tenant`(`tenant_id` ASC) USING BTREE,
  INDEX `idx_vehicle`(`vehicle_id` ASC) USING BTREE,
  INDEX `idx_status`(`order_status` ASC) USING BTREE,
  INDEX `idx_dates`(`start_date` ASC, `end_date` ASC) USING BTREE,
  CONSTRAINT `orders_ibfk_1` FOREIGN KEY (`tenant_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `orders_ibfk_2` FOREIGN KEY (`vehicle_id`) REFERENCES `vehicles` (`vehicle_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 33 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of orders
-- ----------------------------
INSERT INTO `orders` VALUES (3, 'RV1763953781446829', 3, 3, '2025-11-24', '2025-11-30', 7, 1400.00, 'paid', '广东省广州市', NULL, NULL, '2025-11-24 11:09:41', '2025-11-24 11:09:41');
INSERT INTO `orders` VALUES (5, 'RV1764048175060118', 3, 5, '2025-11-25', '2025-11-30', 6, 180.00, 'completed', '1', NULL, NULL, '2025-11-25 13:22:55', '2025-11-25 13:25:09');
INSERT INTO `orders` VALUES (7, 'RV1764049959832728', 3, 3, '2026-01-01', '2026-01-02', 2, 400.00, 'cancelled', '广东省广州市', NULL, NULL, '2025-11-25 13:52:39', '2026-01-04 15:37:44');
INSERT INTO `orders` VALUES (8, 'RV1764049998435375', 3, 3, '2026-01-01', '2026-01-02', 2, 400.00, 'refunded', '广东省广州市', NULL, NULL, '2025-11-25 13:53:18', '2025-11-25 13:54:43');
INSERT INTO `orders` VALUES (9, 'RV1764050096700139', 3, 3, '2026-01-01', '2026-01-02', 2, 400.00, 'paid', '广东省广州市', NULL, NULL, '2025-11-25 13:54:56', '2025-11-25 13:55:35');
INSERT INTO `orders` VALUES (10, 'RV1764050201892333', 3, 3, '2026-01-01', '2026-01-02', 2, 400.00, 'paid', '广东省广州市', NULL, NULL, '2025-11-25 13:56:41', '2025-11-25 13:56:42');
INSERT INTO `orders` VALUES (11, 'RV1764050206445240', 3, 3, '2026-01-01', '2026-01-03', 3, 600.00, 'paid', '广东省广州市', NULL, NULL, '2025-11-25 13:56:46', '2025-11-25 13:56:59');
INSERT INTO `orders` VALUES (12, 'RV176405177586255', 4, 3, '2026-01-01', '2026-01-02', 2, 400.00, 'paid', '广东省广州市', NULL, NULL, '2025-11-25 14:22:55', '2025-11-25 14:22:56');
INSERT INTO `orders` VALUES (13, 'RV1764125410196504', 3, 5, '2026-01-01', '2026-01-02', 2, 60.00, 'cancelled', '1', NULL, NULL, '2025-11-26 10:50:10', '2026-01-04 15:18:37');
INSERT INTO `orders` VALUES (14, 'RV1764126038033520', 3, 3, '2026-01-01', '2026-01-03', 3, 600.00, 'completed', '广东省广州市', NULL, NULL, '2025-11-26 11:00:38', '2026-01-04 15:30:23');
INSERT INTO `orders` VALUES (15, 'RV1764132698979354', 3, 5, '2025-12-01', '2025-12-04', 4, 120.00, 'refunded', '1', NULL, NULL, '2025-11-26 12:51:38', '2026-01-04 15:01:53');
INSERT INTO `orders` VALUES (16, 'RV1767508068088960', 3, 3, '2026-01-08', '2026-01-09', 2, 400.00, 'completed', '广东省广州市', NULL, NULL, '2026-01-04 14:27:48', '2026-01-04 14:56:29');
INSERT INTO `orders` VALUES (18, 'RV1767508338608495', 3, 3, '2026-01-05', '2026-01-06', 2, 400.00, 'completed', '广东省广州市', NULL, NULL, '2026-01-04 14:32:18', '2026-01-04 14:38:54');
INSERT INTO `orders` VALUES (19, 'RV1767508889441544', 3, 3, '2026-01-08', '2026-01-09', 2, 400.00, 'completed', '广东省广州市', NULL, NULL, '2026-01-04 14:41:29', '2026-01-04 14:42:09');
INSERT INTO `orders` VALUES (20, 'RV1767508954016348', 3, 5, '2026-01-08', '2026-01-09', 2, 60.00, 'completed', '1', NULL, NULL, '2026-01-04 14:42:34', '2026-01-04 14:54:12');
INSERT INTO `orders` VALUES (21, 'RV1767511946425796', 3, 5, '2026-01-10', '2026-01-17', 8, 240.00, 'completed', '1', NULL, NULL, '2026-01-04 15:32:26', '2026-01-04 15:37:47');
INSERT INTO `orders` VALUES (30, 'RV1769395289564468', 10, 5, '2026-01-26', '2026-01-27', 2, 700.00, 'paid', '广东省东莞市', NULL, NULL, '2026-01-26 10:41:29', '2026-01-26 10:41:29');
INSERT INTO `orders` VALUES (31, 'RV1769395496343751', 10, 36, '2026-01-26', '2026-01-27', 2, 600.00, 'pending', '广东省广州市', NULL, NULL, '2026-01-26 10:44:56', '2026-01-26 10:44:56');
INSERT INTO `orders` VALUES (32, 'RV1769395529575949', 10, 36, '2026-01-26', '2026-01-27', 2, 600.00, 'paid', '广东省广州市', NULL, NULL, '2026-01-26 10:45:29', '2026-01-26 10:45:29');

-- ----------------------------
-- Table structure for parking_images
-- ----------------------------
DROP TABLE IF EXISTS `parking_images`;
CREATE TABLE `parking_images`  (
  `image_id` int NOT NULL AUTO_INCREMENT,
  `parking_id` int NOT NULL,
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `upload_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`image_id`) USING BTREE,
  INDEX `idx_parking`(`parking_id` ASC) USING BTREE,
  CONSTRAINT `parking_images_ibfk_1` FOREIGN KEY (`parking_id`) REFERENCES `parking_lots` (`parking_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of parking_images
-- ----------------------------
INSERT INTO `parking_images` VALUES (4, 5, 'http://localhost:10086/uploads/parkings/5/1a797a30bc5f4352b5f35c0316151d58.jpeg', '2026-01-26 11:35:01');
INSERT INTO `parking_images` VALUES (5, 6, 'http://localhost:10086/uploads/parkings/6/c052c41ea8ce4125917c63c6a0afe1bc.jpeg', '2026-01-26 11:38:10');

-- ----------------------------
-- Table structure for parking_lots
-- ----------------------------
DROP TABLE IF EXISTS `parking_lots`;
CREATE TABLE `parking_lots`  (
  `parking_id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `facilities` json NULL,
  `opening_hours` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `fee_info` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `status` enum('pending','approved','rejected') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'pending',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`parking_id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  CONSTRAINT `parking_lots_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of parking_lots
-- ----------------------------
INSERT INTO `parking_lots` VALUES (5, 10, '摩纳哥停车场', '摩纳哥蒙特卡罗街道赛道', '环境舒适，景色怡人', '[\"充电桩\", \"卫生间\", \"24小时\", \"水源\", \"监控\", \"便利店\"]', '24小时', '30元/小时', 'approved', '2026-01-26 11:35:01', '2026-01-26 11:36:26');
INSERT INTO `parking_lots` VALUES (6, 11, '阿塞拜疆巴库市街', '阿塞拜疆首都巴库的巴库市街', '环境优美 景色好', '[\"充电桩\", \"卫生间\", \"水源\", \"24小时\", \"监控\", \"便利店\"]', '24小时', '50元/小时', 'pending', '2026-01-26 11:38:10', '2026-01-26 11:38:10');

-- ----------------------------
-- Table structure for parking_reviews
-- ----------------------------
DROP TABLE IF EXISTS `parking_reviews`;
CREATE TABLE `parking_reviews`  (
  `review_id` int NOT NULL AUTO_INCREMENT,
  `parking_id` int NOT NULL,
  `user_id` int NOT NULL,
  `rating` tinyint NOT NULL,
  `comment` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `experience` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `visit_date` date NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`review_id`) USING BTREE,
  INDEX `idx_parking`(`parking_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_rating`(`rating` ASC) USING BTREE,
  CONSTRAINT `parking_reviews_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `parking_reviews_chk_1` CHECK ((`rating` >= 1) and (`rating` <= 5))
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of parking_reviews
-- ----------------------------
INSERT INTO `parking_reviews` VALUES (1, 2, 3, 4, '测试', '测试测试体验', '2025-11-29', '2025-11-29 10:51:26');
INSERT INTO `parking_reviews` VALUES (2, 2, 3, 5, '测试2', '测试2测试2', '2025-11-29', '2025-11-29 10:51:43');
INSERT INTO `parking_reviews` VALUES (3, 2, 5, 5, '测试3', '测试3测试3', '2025-11-29', '2025-11-29 11:06:27');
INSERT INTO `parking_reviews` VALUES (4, 5, 11, 5, '地点好，价格便宜', '非常好', '2026-01-26', '2026-01-26 11:39:20');

-- ----------------------------
-- Table structure for payments
-- ----------------------------
DROP TABLE IF EXISTS `payments`;
CREATE TABLE `payments`  (
  `payment_id` int NOT NULL AUTO_INCREMENT,
  `order_id` int NOT NULL,
  `payment_method` enum('credit_card','debit_card','alipay','wechat_pay','bank_transfer') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `payment_amount` decimal(10, 2) NOT NULL,
  `payment_status` enum('pending','completed','failed','refunded') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'pending',
  `transaction_id` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `payment_time` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`payment_id`) USING BTREE,
  INDEX `idx_order`(`order_id` ASC) USING BTREE,
  INDEX `idx_status`(`payment_status` ASC) USING BTREE,
  CONSTRAINT `payments_ibfk_1` FOREIGN KEY (`order_id`) REFERENCES `orders` (`order_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of payments
-- ----------------------------

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS `users`;
CREATE TABLE `users`  (
  `user_id` int NOT NULL AUTO_INCREMENT,
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `role` enum('tenant','owner','admin') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'tenant',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `id_card` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `avatar_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `status` enum('active','inactive','suspended') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'active',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE,
  UNIQUE INDEX `email`(`email` ASC) USING BTREE,
  INDEX `idx_role`(`role` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of users
-- ----------------------------
INSERT INTO `users` VALUES (3, '123', '123456', '123@123.com', NULL, 'tenant', '123', NULL, NULL, 'active', '2025-11-17 16:10:17', '2025-11-17 16:10:17');
INSERT INTO `users` VALUES (4, '456', '123456', '456@456.com', NULL, 'tenant', '456', NULL, NULL, 'active', '2025-11-17 16:27:46', '2025-11-17 16:27:46');
INSERT INTO `users` VALUES (5, '789', '123456', '789@789.com', NULL, 'owner', '789', NULL, NULL, 'active', '2025-11-17 16:30:47', '2025-11-17 16:30:47');
INSERT INTO `users` VALUES (7, 'chezhu', '123456', 'chezhu@qq.com', NULL, 'owner', 'chezhu', NULL, NULL, 'active', '2025-11-24 13:35:38', '2025-11-24 13:35:38');
INSERT INTO `users` VALUES (8, 'admin', 'admin123', 'admin@rvserviceplatform.com', NULL, 'admin', '系统管理员', NULL, NULL, 'active', '2025-11-25 13:05:01', '2025-11-25 13:05:01');
INSERT INTO `users` VALUES (9, 'test', '123456', 'test@qq.com', NULL, 'tenant', 'test', NULL, NULL, 'active', '2026-01-23 15:00:23', '2026-01-23 15:00:23');
INSERT INTO `users` VALUES (10, 'testzuhu', '123456', 'test@test.com', NULL, 'tenant', 'testzuhu', NULL, NULL, 'active', '2026-01-23 15:06:05', '2026-01-23 15:06:05');
INSERT INTO `users` VALUES (11, 'testchezhu', '123456', 'testchezhu@test.com', NULL, 'owner', 'testchezhu', NULL, NULL, 'active', '2026-01-23 15:06:24', '2026-01-23 15:06:24');

-- ----------------------------
-- Table structure for vehicle_images
-- ----------------------------
DROP TABLE IF EXISTS `vehicle_images`;
CREATE TABLE `vehicle_images`  (
  `image_id` int NOT NULL AUTO_INCREMENT,
  `vehicle_id` int NOT NULL,
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `is_primary` tinyint(1) NULL DEFAULT 0,
  `upload_time` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`image_id`) USING BTREE,
  INDEX `idx_vehicle`(`vehicle_id` ASC) USING BTREE,
  CONSTRAINT `vehicle_images_ibfk_1` FOREIGN KEY (`vehicle_id`) REFERENCES `vehicles` (`vehicle_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 22 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of vehicle_images
-- ----------------------------
INSERT INTO `vehicle_images` VALUES (7, 3, 'http://localhost:10086/uploads/vehicles/3/b323ce157da94af385d00e21d80b0efc.jpg', 0, '2025-11-20 15:46:11');
INSERT INTO `vehicle_images` VALUES (9, 3, 'http://localhost:10086/uploads/vehicles/3/15d5b0a2871849658f71391e3922fcb7.jpg', 0, '2025-11-20 20:56:04');
INSERT INTO `vehicle_images` VALUES (10, 3, 'http://localhost:10086/uploads/vehicles/3/b1d25158486440959258821cf3f7b1dd.jpg', 0, '2025-11-20 20:56:11');
INSERT INTO `vehicle_images` VALUES (12, 5, 'http://localhost:10086/uploads/vehicles/5/2878fe7262d74aff83dc355e03500e47.png', 0, '2025-11-22 09:30:29');
INSERT INTO `vehicle_images` VALUES (13, 5, 'http://localhost:10086/uploads/vehicles/5/de46523096d142cd9fa70d0d75c00655.jpg', 0, '2025-11-22 09:36:57');
INSERT INTO `vehicle_images` VALUES (16, 5, 'http://localhost:10086/uploads/vehicles/5/6d11f4c01d3344879f53ab8df54d969e.jpeg', 1, '2026-01-23 15:11:10');
INSERT INTO `vehicle_images` VALUES (17, 3, 'http://localhost:10086/uploads/vehicles/3/c5f949ea22184cbc934035b545746445.jpeg', 1, '2026-01-23 15:11:21');
INSERT INTO `vehicle_images` VALUES (18, 36, 'http://localhost:10086/uploads/vehicles/36/25bb93cf9eb4493abba9a36add6fb0ce.jpeg', 0, '2026-01-26 09:44:36');
INSERT INTO `vehicle_images` VALUES (19, 36, 'http://localhost:10086/uploads/vehicles/36/4c8310447a284547bbcbf1fdb58c4f09.jpeg', 1, '2026-01-26 09:44:58');
INSERT INTO `vehicle_images` VALUES (20, 37, 'http://localhost:10086/uploads/vehicles/37/776479113c2d46c192414e85c18a00fe.jpeg', 0, '2026-01-26 10:24:41');
INSERT INTO `vehicle_images` VALUES (21, 37, 'http://localhost:10086/uploads/vehicles/37/e7b077e71a1e4d97b0d2f5df0f1022cb.png', 1, '2026-01-26 10:24:49');

-- ----------------------------
-- Table structure for vehicles
-- ----------------------------
DROP TABLE IF EXISTS `vehicles`;
CREATE TABLE `vehicles`  (
  `vehicle_id` int NOT NULL AUTO_INCREMENT,
  `owner_id` int NOT NULL,
  `brand` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `model` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `vehicle_type` enum('motorhome','trailer','campervan') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `year` int NULL DEFAULT NULL,
  `license_plate` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `vehicle_size` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `fuel_type` enum('gasoline','diesel','electric','hybrid') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `transmission` enum('manual','automatic') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `daily_price` decimal(10, 2) NOT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `features` json NULL,
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `status` enum('pending','active','inactive','suspended') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'pending',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`vehicle_id`) USING BTREE,
  UNIQUE INDEX `license_plate`(`license_plate` ASC) USING BTREE,
  INDEX `idx_owner`(`owner_id` ASC) USING BTREE,
  INDEX `idx_type`(`vehicle_type` ASC) USING BTREE,
  INDEX `idx_price`(`daily_price` ASC) USING BTREE,
  CONSTRAINT `vehicles_ibfk_1` FOREIGN KEY (`owner_id`) REFERENCES `users` (`user_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 38 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of vehicles
-- ----------------------------
INSERT INTO `vehicles` VALUES (3, 5, '奔驰', '斯宾特', 'trailer', 2020, '京B12345', '大型', 'gasoline', 'manual', 200.00, '良好', '[\"空调\", \"厨房\", \"卫生间\"]', '广东省广州市', 'active', '2025-11-20 13:57:08', '2026-01-26 09:46:38');
INSERT INTO `vehicles` VALUES (5, 5, '奔驰', 'W11', 'motorhome', 2020, '粤B12345', '中型', 'gasoline', 'manual', 350.00, '车辆良好', '[\"卫生间\", \"电视\"]', '广东省东莞市', 'active', '2025-11-22 09:29:01', '2026-01-26 09:46:15');
INSERT INTO `vehicles` VALUES (36, 11, '上汽大通', 'B型房车', 'motorhome', 2023, '粤S12345', '中型', 'hybrid', 'automatic', 300.00, '车辆良好', '[\"空调\", \"厨房\", \"热水器\"]', '广东省广州市', 'active', '2026-01-26 09:44:04', '2026-01-26 09:44:18');
INSERT INTO `vehicles` VALUES (37, 11, '法拉利', 'SF26', 'campervan', 2026, '粤Z12345', '中型', 'hybrid', 'manual', 600.00, 'SF26良好', '[\"冰箱\", \"电视\", \"卫生间\", \"厨房\", \"空调\", \"热水器\", \"太阳能板\", \"GPS导航\"]', '广东省广州市', 'pending', '2026-01-26 10:24:21', '2026-01-26 10:24:21');

SET FOREIGN_KEY_CHECKS = 1;
