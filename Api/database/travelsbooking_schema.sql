-- Satabdi Travels — new database script
-- Database: u606446288_travelsbooking
-- Same tables as the running app (u606446288_statabdi dump, 6 Dec 2026).
-- No new columns. No old bookings, customers, or passwords.
--
-- phpMyAdmin:
--   1. Open database u606446288_travelsbooking
--   2. Import this file
--
-- This DROPS these tables if they already exist in that database.

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;
START TRANSACTION;

DROP TABLE IF EXISTS `subscription_payments`;
DROP TABLE IF EXISTS `owner_subscriptions`;
DROP TABLE IF EXISTS `plan_features`;
DROP TABLE IF EXISTS `subscription_plans`;
DROP TABLE IF EXISTS `api_tokens`;
DROP TABLE IF EXISTS `user_features`;
DROP TABLE IF EXISTS `paymentdetailtable`;
DROP TABLE IF EXISTS `bookingtable`;
DROP TABLE IF EXISTS `product_details`;
DROP TABLE IF EXISTS `busdetailstable`;
DROP TABLE IF EXISTS `customertable`;
DROP TABLE IF EXISTS `usertable`;
DROP TABLE IF EXISTS `owners`;
DROP TABLE IF EXISTS `userlog`;
DROP TABLE IF EXISTS `runningtypetable`;
DROP TABLE IF EXISTS `common_master`;
DROP TABLE IF EXISTS `category`;
DROP TABLE IF EXISTS `product_type`;
DROP TABLE IF EXISTS `unit`;

CREATE TABLE `owners` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(150) NOT NULL,
  `city` varchar(100) DEFAULT NULL,
  `mobile` varchar(20) DEFAULT NULL,
  `activestatus` char(1) NOT NULL DEFAULT 'Y',
  `deletestatus` char(1) NOT NULL DEFAULT 'N',
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `customertable` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) DEFAULT NULL,
  `mobile_number` varchar(20) DEFAULT NULL,
  `address` text DEFAULT NULL,
  `owner_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `owner_id` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `usertable` (
  `userid` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `mobile` bigint(10) NOT NULL,
  `email` text DEFAULT NULL,
  `gender` char(1) NOT NULL,
  `stafftype_id` int(11) NOT NULL,
  `password` text NOT NULL,
  `activestatus` char(1) NOT NULL,
  `deletestatus` char(1) NOT NULL,
  `login_status` int(1) NOT NULL,
  `cretatedby` int(11) NOT NULL,
  `createdtime` datetime NOT NULL DEFAULT current_timestamp(),
  `owner_id` int(11) DEFAULT NULL,
  `role` varchar(20) NOT NULL DEFAULT 'staff',
  PRIMARY KEY (`userid`),
  KEY `owner_id` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `user_features` (
  `userid` int(11) NOT NULL,
  `feature_code` varchar(30) NOT NULL,
  PRIMARY KEY (`userid`, `feature_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `api_tokens` (
  `token` varchar(64) NOT NULL,
  `userid` int(11) NOT NULL,
  `expires_at` datetime NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`token`),
  KEY `userid` (`userid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `subscription_plans` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL,
  `duration_days` int(11) NOT NULL DEFAULT 30,
  `price` decimal(10,2) NOT NULL DEFAULT 0.00,
  `max_buses` int(11) NOT NULL DEFAULT 0,
  `max_staff` int(11) NOT NULL DEFAULT 0,
  `max_bookings_month` int(11) NOT NULL DEFAULT 0,
  `activestatus` char(1) NOT NULL DEFAULT 'Y',
  `deletestatus` char(1) NOT NULL DEFAULT 'N',
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `plan_features` (
  `plan_id` int(11) NOT NULL,
  `feature_code` varchar(30) NOT NULL,
  PRIMARY KEY (`plan_id`, `feature_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `owner_subscriptions` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `owner_id` int(11) NOT NULL,
  `plan_id` int(11) NOT NULL,
  `starts_at` date NOT NULL,
  `ends_at` date NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'active',
  `amount` decimal(10,2) NOT NULL DEFAULT 0.00,
  `note` varchar(255) DEFAULT NULL,
  `created_by` int(11) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `owner_id` (`owner_id`),
  KEY `plan_id` (`plan_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `subscription_payments` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `subscription_id` int(11) NOT NULL,
  `owner_id` int(11) NOT NULL,
  `amount` decimal(10,2) NOT NULL DEFAULT 0.00,
  `payment_method` varchar(30) NOT NULL DEFAULT 'Cash',
  `payment_date` date NOT NULL,
  `reference_no` varchar(80) DEFAULT NULL,
  `note` varchar(255) DEFAULT NULL,
  `received_by` int(11) NOT NULL DEFAULT 0,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `subscription_id` (`subscription_id`),
  KEY `owner_id` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `common_master` (
  `id` int(11) NOT NULL,
  `Type_ID` int(11) DEFAULT NULL COMMENT '1-Gender, 2- marital status, 3- staff master, 4-food type, 5- Perspiration Type, 6- Thermal Category,  7- Thermal Sub -Category, 8 - Progress Criteria, 9- Symptom Changes Type',
  `Sub_Cat_ID` int(11) NOT NULL DEFAULT 0,
  `Name` varchar(255) DEFAULT NULL,
  `created_by` int(11) DEFAULT NULL,
  `created_date` datetime NOT NULL DEFAULT current_timestamp(),
  `updated_by` int(11) DEFAULT NULL,
  `updated_date` datetime NOT NULL DEFAULT current_timestamp(),
  `del_flag` int(1) NOT NULL DEFAULT 0,
  `deleted_by` int(11) DEFAULT NULL,
  `deleted_date` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci COMMENT='Comman master table for Gender, Marital Status, Staff Type, ';

CREATE TABLE `runningtypetable` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `type` text NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `userlog` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `userid` varchar(255) NOT NULL,
  `password` varchar(255) DEFAULT NULL,
  `remark` longtext DEFAULT NULL,
  `userip` binary(16) NOT NULL,
  `login` timestamp NOT NULL DEFAULT current_timestamp(),
  `logout` varchar(255) NOT NULL,
  `status` int(11) NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=latin1 COLLATE=latin1_swedish_ci;

CREATE TABLE `bookingtable` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `booking_id` varchar(255) NOT NULL,
  `customer_id` int(11) DEFAULT NULL,
  `from_address` text DEFAULT NULL,
  `to_address` text DEFAULT NULL,
  `from_date` date DEFAULT NULL,
  `bus_type` text NOT NULL,
  `session_time` text NOT NULL,
  `total_running_distance` float DEFAULT NULL,
  `running_type` int(11) NOT NULL,
  `asking_amount` decimal(10,2) DEFAULT NULL,
  `status` enum('Pending','Confirmed','Cancelled','Completed','Rejected') DEFAULT 'Pending',
  `active_status` enum('Y','N') DEFAULT 'Y',
  `deletestatus` enum('Y','N') DEFAULT 'N',
  `other_remark` text DEFAULT NULL,
  `booked_by` int(11) NOT NULL,
  `owner_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `owner_id` (`owner_id`),
  KEY `customer_id` (`customer_id`),
  CONSTRAINT `bookingtable_ibfk_1` FOREIGN KEY (`customer_id`) REFERENCES `customertable` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `paymentdetailtable` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `booking_id` int(11) DEFAULT NULL,
  `payment_received` decimal(10,2) NOT NULL,
  `payment_method` enum('Cash','Online','Bank','Cheque') NOT NULL,
  `payment_date` date NOT NULL,
  PRIMARY KEY (`id`),
  KEY `booking_id` (`booking_id`),
  CONSTRAINT `paymentdetailtable_ibfk_1` FOREIGN KEY (`booking_id`) REFERENCES `bookingtable` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `busdetailstable` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `bus_name` varchar(255) DEFAULT NULL,
  `bus_number` varchar(50) DEFAULT NULL,
  `bus_image` varchar(255) DEFAULT NULL,
  `bustype` enum('Sleeper AC','Seater AC','Sleeper Non-AC','Seater Non-AC') NOT NULL,
  `buscapacity` int(11) NOT NULL DEFAULT 0,
  `added_by` int(11) NOT NULL,
  `activeStatus` enum('Y','N') NOT NULL DEFAULT 'Y',
  `deleteStatus` enum('Y','N') NOT NULL DEFAULT 'N',
  `owner_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `owner_id` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `category` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `active_status` enum('Y','N') DEFAULT 'Y',
  `icon_image` varchar(255) DEFAULT NULL,
  `created_date` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `product_type` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `product_type_name` varchar(255) NOT NULL,
  `active_status` enum('Y','N') DEFAULT 'Y',
  `created_datetime` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `unit` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `active_status` enum('Y','N') DEFAULT 'Y',
  `created_datetime` timestamp NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE `product_details` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `category_id` int(11) NOT NULL,
  `unit` bigint(20) NOT NULL,
  `unit_id` int(11) NOT NULL,
  `description` text DEFAULT NULL,
  `additional_description` text DEFAULT NULL,
  `product_type_id` int(11) NOT NULL,
  `active_status` enum('Y','N') DEFAULT 'Y',
  `created_datetime` timestamp NOT NULL DEFAULT current_timestamp(),
  `product_image` varchar(255) DEFAULT NULL,
  `barcode` varchar(50) DEFAULT NULL,
  `delete_status` enum('Y','N') DEFAULT 'N',
  PRIMARY KEY (`id`),
  UNIQUE KEY `barcode` (`barcode`),
  KEY `category_id` (`category_id`),
  KEY `unit_id` (`unit_id`),
  KEY `product_type_id` (`product_type_id`),
  CONSTRAINT `product_details_ibfk_1` FOREIGN KEY (`category_id`) REFERENCES `category` (`id`) ON DELETE CASCADE,
  CONSTRAINT `product_details_ibfk_2` FOREIGN KEY (`unit_id`) REFERENCES `unit` (`id`) ON DELETE CASCADE,
  CONSTRAINT `product_details_ibfk_3` FOREIGN KEY (`product_type_id`) REFERENCES `product_type` (`id`) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Staff types used by login and register (register always stores stafftype_id 63)
INSERT INTO `common_master` (`id`, `Type_ID`, `Sub_Cat_ID`, `Name`, `created_by`, `created_date`, `updated_by`, `updated_date`, `del_flag`, `deleted_by`, `deleted_date`) VALUES
(62, 3, 0, 'Super-Admin', 1, '2024-01-08 09:16:24', NULL, '2024-01-08 09:16:24', 0, NULL, '2024-01-08 09:16:24'),
(63, 3, 0, 'Admin', 1, '2024-01-08 09:16:38', NULL, '2024-01-08 09:16:38', 0, NULL, '2024-01-08 09:16:38'),
(64, 3, 0, 'Reception', 1, '2024-01-08 22:50:28', NULL, '2024-01-08 17:20:28', 0, NULL, '2024-01-08 17:20:28');

-- Booking create always stores running_type = 3
INSERT INTO `runningtypetable` (`id`, `type`) VALUES
(1, 'Up Only'),
(2, 'Down Only'),
(3, 'Up and Down Both');

-- First logins. Password for both is Satabdi@123 (MD5, same check as the current API).
INSERT INTO `owners` (`id`, `name`, `city`, `mobile`, `activestatus`, `deletestatus`) VALUES
(1, 'Sahu Shatabdi', 'Mahasamund', '9000000002', 'Y', 'N');

INSERT INTO `usertable` (`userid`, `name`, `mobile`, `email`, `gender`, `stafftype_id`, `password`, `activestatus`, `deletestatus`, `login_status`, `cretatedby`, `createdtime`, `owner_id`, `role`) VALUES
(1, 'Techwithus', 9000000001, 'admin@techwithus.local', 'M', 62, 'b27afbe95c5278d821ba0b75d838f488', 'Y', 'N', 0, 1, NOW(), NULL, 'superadmin'),
(2, 'Sahu Owner', 9000000002, 'owner@satabdi.local', 'M', 63, 'b27afbe95c5278d821ba0b75d838f488', 'Y', 'N', 0, 1, NOW(), 1, 'owner');

-- Active buses from the old fleet, owned by Sahu Shatabdi.
INSERT INTO `busdetailstable` (`id`, `bus_name`, `bus_number`, `bus_image`, `bustype`, `buscapacity`, `added_by`, `activeStatus`, `deleteStatus`, `owner_id`) VALUES
(17, 'SHATABDI', '0169', NULL, 'Seater Non-AC', 55, 2, 'Y', 'N', 1),
(18, 'SHATABDI', '0169', NULL, 'Seater AC', 55, 2, 'Y', 'N', 1),
(19, 'SHATABDI', '0201', NULL, 'Seater Non-AC', 45, 2, 'Y', 'N', 1),
(20, 'SHATABDI', '0102', NULL, 'Seater Non-AC', 45, 2, 'Y', 'N', 1),
(22, 'SAHU JI', '5400', NULL, 'Sleeper AC', 41, 2, 'Y', 'N', 1),
(23, 'SAHU JI', '5400', NULL, 'Sleeper Non-AC', 41, 2, 'Y', 'N', 1),
(25, 'SHATABDI', '8100', NULL, 'Sleeper AC', 49, 2, 'Y', 'N', 1),
(26, 'SHATABDI', '8100', NULL, 'Sleeper Non-AC', 49, 2, 'Y', 'N', 1),
(27, 'SHATABDI', '9700', NULL, 'Seater Non-AC', 48, 2, 'Y', 'N', 1),
(28, 'SAHU JI', '7400', NULL, 'Sleeper AC', 49, 2, 'Y', 'N', 1),
(29, 'SAHU JI', '7400', NULL, 'Sleeper Non-AC', 49, 2, 'Y', 'N', 1),
(30, 'SAHU JI', '9400', NULL, 'Sleeper AC', 49, 2, 'Y', 'N', 1),
(31, 'SAHU JI', '9400', NULL, 'Sleeper Non-AC', 49, 2, 'Y', 'N', 1),
(32, 'SAHU JI', '5800', NULL, 'Sleeper AC', 36, 2, 'Y', 'N', 1),
(33, 'SAHU JI', '5800', NULL, 'Sleeper Non-AC', 36, 2, 'Y', 'N', 1);

INSERT INTO `subscription_plans` (`id`, `name`, `duration_days`, `price`, `max_buses`, `max_staff`, `max_bookings_month`, `activestatus`, `deletestatus`) VALUES
(1, 'Business', 365, 0.00, 0, 0, 0, 'Y', 'N');

INSERT INTO `plan_features` (`plan_id`, `feature_code`) VALUES
(1, 'bookings'),
(1, 'payments'),
(1, 'buses'),
(1, 'customers'),
(1, 'schedule'),
(1, 'users');

INSERT INTO `owner_subscriptions` (`owner_id`, `plan_id`, `starts_at`, `ends_at`, `status`, `amount`, `note`, `created_by`) VALUES
(1, 1, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 365 DAY), 'active', 0.00, 'Opening subscription', 1);

ALTER TABLE `subscription_plans` AUTO_INCREMENT = 2;
ALTER TABLE `busdetailstable` AUTO_INCREMENT = 34;
ALTER TABLE `runningtypetable` AUTO_INCREMENT = 4;
ALTER TABLE `usertable` AUTO_INCREMENT = 3;

COMMIT;
SET FOREIGN_KEY_CHECKS = 1;
