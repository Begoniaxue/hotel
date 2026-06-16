-- 创建数据库
CREATE DATABASE IF NOT EXISTS hotel_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE hotel_management;

-- 用户表
CREATE TABLE IF NOT EXISTS `users` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `username` VARCHAR(50) NOT NULL UNIQUE,
  `password` VARCHAR(100) NOT NULL,
  `name` VARCHAR(50) NOT NULL,
  `phone` VARCHAR(20),
  `role` VARCHAR(20) NOT NULL COMMENT 'ADMIN-管理员, MANAGER-店长, RECEPTION-前台, CLEANER-保洁',
  `status` TINYINT DEFAULT 1 COMMENT '1-启用, 0-禁用',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_role (`role`),
  INDEX idx_username (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 房型表
CREATE TABLE IF NOT EXISTS `room_types` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `name` VARCHAR(100) NOT NULL COMMENT '房型名称',
  `price` DECIMAL(10,2) NOT NULL COMMENT '房价',
  `bed_type` VARCHAR(50) NOT NULL COMMENT '床型：大床,双床,上下铺等',
  `capacity` INT NOT NULL COMMENT '容纳人数',
  `description` TEXT COMMENT '房型描述',
  `images` JSON COMMENT '图片URL数组',
  `status` TINYINT DEFAULT 1 COMMENT '1-上架, 0-下架',
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_status (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 房间表
CREATE TABLE IF NOT EXISTS `rooms` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `room_no` VARCHAR(20) NOT NULL UNIQUE COMMENT '房间号',
  `room_type_id` BIGINT NOT NULL,
  `floor` INT,
  `status` VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE' COMMENT 'AVAILABLE-空闲, OCCUPIED-入住, CLEANING-打扫, MAINTENANCE-维修',
  `remark` VARCHAR(255),
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`room_type_id`) REFERENCES `room_types`(`id`),
  INDEX idx_status (`status`),
  INDEX idx_room_type (`room_type_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 预订表
CREATE TABLE IF NOT EXISTS `bookings` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `booking_no` VARCHAR(32) NOT NULL UNIQUE COMMENT '预订编号',
  `room_id` BIGINT NOT NULL,
  `guest_name` VARCHAR(50) NOT NULL COMMENT '客人姓名',
  `guest_phone` VARCHAR(20) NOT NULL COMMENT '客人电话',
  `guest_id_card` VARCHAR(18) COMMENT '身份证号',
  `checkin_date` DATE NOT NULL COMMENT '入住日期',
  `checkout_date` DATE NOT NULL COMMENT '退房日期',
  `days` INT NOT NULL COMMENT '入住天数',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '总金额',
  `deposit` DECIMAL(10,2) DEFAULT 0 COMMENT '押金',
  `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING-待入住, CHECKED_IN-已入住, CHECKED_OUT-已退房, CANCELLED-已取消',
  `tags` VARCHAR(255) COMMENT '临时标签，多个标签用逗号分隔:VIP-贵宾,LONG_STAY-长租,GROUP-团队单',
  `remark` VARCHAR(255),
  `created_by` BIGINT,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`room_id`) REFERENCES `rooms`(`id`),
  FOREIGN KEY (`created_by`) REFERENCES `users`(`id`),
  INDEX idx_booking_no (`booking_no`),
  INDEX idx_room_date (`room_id`, `checkin_date`, `checkout_date`),
  INDEX idx_status (`status`),
  INDEX idx_checkin (`checkin_date`),
  INDEX idx_checkout (`checkout_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 入住登记表
CREATE TABLE IF NOT EXISTS `checkins` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `booking_id` BIGINT NOT NULL,
  `room_id` BIGINT NOT NULL,
  `guest_name` VARCHAR(50) NOT NULL,
  `guest_phone` VARCHAR(20) NOT NULL,
  `guest_id_card` VARCHAR(18) NOT NULL COMMENT '身份证号',
  `actual_checkin` DATETIME NOT NULL COMMENT '实际入住时间',
  `expected_checkout` DATE NOT NULL COMMENT '预计退房日期',
  `deposit` DECIMAL(10,2) DEFAULT 0 COMMENT '收取押金',
  `remark` VARCHAR(255),
  `created_by` BIGINT,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`booking_id`) REFERENCES `bookings`(`id`),
  FOREIGN KEY (`room_id`) REFERENCES `rooms`(`id`),
  FOREIGN KEY (`created_by`) REFERENCES `users`(`id`),
  INDEX idx_id_card (`guest_id_card`),
  INDEX idx_room_id (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 退房结算表
CREATE TABLE IF NOT EXISTS `checkouts` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `booking_id` BIGINT NOT NULL,
  `checkin_id` BIGINT NOT NULL,
  `room_id` BIGINT NOT NULL,
  `actual_checkout` DATETIME NOT NULL COMMENT '实际退房时间',
  `days` INT NOT NULL COMMENT '实际入住天数',
  `room_charge` DECIMAL(10,2) NOT NULL COMMENT '房费',
  `extra_charge` DECIMAL(10,2) DEFAULT 0 COMMENT '额外费用',
  `total_amount` DECIMAL(10,2) NOT NULL COMMENT '总金额',
  `deposit_refund` DECIMAL(10,2) DEFAULT 0 COMMENT '押金退还',
  `payment_method` VARCHAR(20) COMMENT '支付方式',
  `remark` VARCHAR(255),
  `created_by` BIGINT,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (`booking_id`) REFERENCES `bookings`(`id`),
  FOREIGN KEY (`checkin_id`) REFERENCES `checkins`(`id`),
  FOREIGN KEY (`room_id`) REFERENCES `rooms`(`id`),
  FOREIGN KEY (`created_by`) REFERENCES `users`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 保洁任务表
CREATE TABLE IF NOT EXISTS `cleaning_tasks` (
  `id` BIGINT AUTO_INCREMENT PRIMARY KEY,
  `task_no` VARCHAR(32) NOT NULL UNIQUE COMMENT '任务编号',
  `room_id` BIGINT NOT NULL,
  `booking_id` BIGINT,
  `cleaner_id` BIGINT COMMENT '保洁员ID',
  `task_type` VARCHAR(20) NOT NULL DEFAULT 'CHECKOUT' COMMENT 'CHECKOUT-退房清洁, DAILY-日常清洁, SPECIAL-特殊清洁',
  `status` VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT 'PENDING-待处理, IN_PROGRESS-进行中, COMPLETED-已完成, CANCELLED-已取消',
  `priority` VARCHAR(10) DEFAULT 'NORMAL' COMMENT 'LOW-低, NORMAL-中, HIGH-高',
  `assigned_at` DATETIME COMMENT '派发时间',
  `started_at` DATETIME COMMENT '开始时间',
  `completed_at` DATETIME COMMENT '完成时间',
  `remark` VARCHAR(255),
  `created_by` BIGINT,
  `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
  `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (`room_id`) REFERENCES `rooms`(`id`),
  FOREIGN KEY (`booking_id`) REFERENCES `bookings`(`id`),
  FOREIGN KEY (`cleaner_id`) REFERENCES `users`(`id`),
  FOREIGN KEY (`created_by`) REFERENCES `users`(`id`),
  INDEX idx_status (`status`),
  INDEX idx_cleaner (`cleaner_id`),
  INDEX idx_room (`room_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 初始化数据
-- 初始用户密码都是 123456 (BCrypt加密后)
INSERT INTO `users` (`username`, `password`, `name`, `phone`, `role`) VALUES
('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '系统管理员', '13800000001', 'ADMIN'),
('manager', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '张店长', '13800000002', 'MANAGER'),
('reception', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '李前台', '13800000003', 'RECEPTION'),
('cleaner1', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '王保洁', '13800000004', 'CLEANER'),
('cleaner2', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '赵保洁', '13800000005', 'CLEANER');

-- 初始化房型
INSERT INTO `room_types` (`name`, `price`, `bed_type`, `capacity`, `description`, `images`) VALUES
('标准大床房', 299.00, '大床(1.8m)', 2, '独立卫浴，免费WiFi，空调电视', '["https://images.unsplash.com/photo-1631049307264-da0ec9d70304?w=800","https://images.unsplash.com/photo-1590490360182-c33d57733427?w=800"]'),
('豪华双床房', 399.00, '双床(1.2m*2)', 4, '宽敞明亮，两张单人床，适合家庭入住', '["https://images.unsplash.com/photo-1566665797739-1674de7a421a?w=800"]'),
('商务套房', 599.00, '大床(2.0m)', 2, '独立客厅，办公区域，浴缸', '["https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?w=800"]'),
('家庭房', 459.00, '上下铺+大床', 6, '适合多人入住，亲子首选', '["https://images.unsplash.com/photo-1596394516093-501ba68a0ba6?w=800"]'),
('单人房', 199.00, '单床(1.2m)', 1, '经济实惠，适合单身旅客', '["https://images.unsplash.com/photo-1618773928121-c32242e63f39?w=800"]');

-- 初始化房间
INSERT INTO `rooms` (`room_no`, `room_type_id`, `floor`, `status`) VALUES
('101', 1, 1, 'AVAILABLE'),
('102', 1, 1, 'AVAILABLE'),
('103', 2, 1, 'AVAILABLE'),
('104', 5, 1, 'AVAILABLE'),
('201', 1, 2, 'AVAILABLE'),
('202', 2, 2, 'AVAILABLE'),
('203', 2, 2, 'AVAILABLE'),
('204', 4, 2, 'AVAILABLE'),
('301', 3, 3, 'AVAILABLE'),
('302', 3, 3, 'AVAILABLE'),
('303', 4, 3, 'MAINTENANCE');
