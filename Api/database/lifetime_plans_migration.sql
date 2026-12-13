-- Lifetime software license and hosting renewal.
-- Adds agency features. Does not delete bookings, customers, buses, users, or current subscriptions.
-- Import while database u606446288_travelsbooking is selected.
-- Safe to run once. Re-running the plan inserts does not add a second copy.

SET NAMES utf8mb4;

SET @sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE subscription_plans ADD COLUMN license_type varchar(20) NOT NULL DEFAULT ''term''', 'SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'subscription_plans' AND COLUMN_NAME = 'license_type');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE subscription_plans ADD COLUMN hosting_fee decimal(10,2) NOT NULL DEFAULT 5000.00', 'SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'subscription_plans' AND COLUMN_NAME = 'hosting_fee');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE subscription_plans ADD COLUMN hosting_months int(11) NOT NULL DEFAULT 12', 'SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'subscription_plans' AND COLUMN_NAME = 'hosting_months');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE subscription_plans ADD COLUMN whatsapp_messages_month int(11) NOT NULL DEFAULT 0', 'SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'subscription_plans' AND COLUMN_NAME = 'whatsapp_messages_month');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE owner_subscriptions ADD COLUMN hosting_ends_at date DEFAULT NULL', 'SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'owner_subscriptions' AND COLUMN_NAME = 'hosting_ends_at');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
UPDATE owner_subscriptions SET hosting_ends_at = ends_at WHERE hosting_ends_at IS NULL;

SET @sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE subscription_payments ADD COLUMN payment_kind varchar(20) NOT NULL DEFAULT ''license''', 'SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'subscription_payments' AND COLUMN_NAME = 'payment_kind');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE bookingtable ADD COLUMN bus_id int(11) DEFAULT NULL', 'SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'bookingtable' AND COLUMN_NAME = 'bus_id');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @sql = (SELECT IF(COUNT(*) = 0, 'ALTER TABLE bookingtable ADD COLUMN driver_id int(11) DEFAULT NULL', 'SELECT 1') FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'bookingtable' AND COLUMN_NAME = 'driver_id');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `app_settings` (
  `setting_key` varchar(60) NOT NULL,
  `setting_value` varchar(255) NOT NULL,
  PRIMARY KEY (`setting_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `app_settings` (`setting_key`, `setting_value`)
SELECT 'hosting_grace_days', '15'
WHERE NOT EXISTS (SELECT 1 FROM `app_settings` WHERE `setting_key` = 'hosting_grace_days');

CREATE TABLE IF NOT EXISTS `drivers` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `owner_id` int(11) NOT NULL,
  `name` varchar(120) NOT NULL,
  `mobile` varchar(20) NOT NULL,
  `license_no` varchar(40) DEFAULT NULL,
  `activestatus` char(1) NOT NULL DEFAULT 'Y',
  `deletestatus` char(1) NOT NULL DEFAULT 'N',
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `owner_id` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `activity_log` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `owner_id` int(11) NOT NULL,
  `userid` int(11) NOT NULL DEFAULT 0,
  `action` varchar(40) NOT NULL,
  `entity` varchar(40) NOT NULL,
  `entity_id` varchar(40) DEFAULT NULL,
  `summary` varchar(255) NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `owner_id` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `vehicle_records` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `owner_id` int(11) NOT NULL,
  `bus_id` int(11) NOT NULL,
  `record_type` varchar(20) NOT NULL,
  `title` varchar(120) NOT NULL,
  `due_date` date DEFAULT NULL,
  `amount` decimal(10,2) NOT NULL DEFAULT 0.00,
  `note` varchar(255) DEFAULT NULL,
  `deletestatus` char(1) NOT NULL DEFAULT 'N',
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `owner_id` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `expenses` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `owner_id` int(11) NOT NULL,
  `bus_id` int(11) DEFAULT NULL,
  `category` varchar(20) NOT NULL,
  `amount` decimal(10,2) NOT NULL DEFAULT 0.00,
  `expense_date` date NOT NULL,
  `note` varchar(255) DEFAULT NULL,
  `added_by` int(11) NOT NULL DEFAULT 0,
  `deletestatus` char(1) NOT NULL DEFAULT 'N',
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `owner_id` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `whatsapp_outbox` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `owner_id` int(11) NOT NULL,
  `booking_id` varchar(40) DEFAULT NULL,
  `mobile` varchar(20) NOT NULL,
  `message` varchar(500) NOT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'queued',
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`),
  KEY `owner_id` (`owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

INSERT INTO `subscription_plans` (`name`, `duration_days`, `price`, `max_buses`, `max_staff`, `max_bookings_month`, `activestatus`, `deletestatus`, `license_type`, `hosting_fee`, `hosting_months`, `whatsapp_messages_month`)
SELECT 'Basic Lifetime', 365, 10000.00, 5, 1, 100, 'Y', 'N', 'lifetime', 5000.00, 12, 0
WHERE NOT EXISTS (SELECT 1 FROM `subscription_plans` WHERE `name` = 'Basic Lifetime' AND `deletestatus` = 'N');

INSERT INTO `subscription_plans` (`name`, `duration_days`, `price`, `max_buses`, `max_staff`, `max_bookings_month`, `activestatus`, `deletestatus`, `license_type`, `hosting_fee`, `hosting_months`, `whatsapp_messages_month`)
SELECT 'Growth Lifetime', 365, 25000.00, 15, 5, 500, 'Y', 'N', 'lifetime', 5000.00, 12, 0
WHERE NOT EXISTS (SELECT 1 FROM `subscription_plans` WHERE `name` = 'Growth Lifetime' AND `deletestatus` = 'N');

INSERT INTO `subscription_plans` (`name`, `duration_days`, `price`, `max_buses`, `max_staff`, `max_bookings_month`, `activestatus`, `deletestatus`, `license_type`, `hosting_fee`, `hosting_months`, `whatsapp_messages_month`)
SELECT 'Business Lifetime', 365, 35000.00, 0, 15, 1500, 'Y', 'N', 'lifetime', 5000.00, 12, 500
WHERE NOT EXISTS (SELECT 1 FROM `subscription_plans` WHERE `name` = 'Business Lifetime' AND `deletestatus` = 'N');

INSERT INTO `plan_features` (`plan_id`, `feature_code`)
SELECT p.id, f.code
FROM `subscription_plans` p
JOIN (
  SELECT 'Basic Lifetime' AS plan_name, 'bookings' AS code
  UNION SELECT 'Basic Lifetime', 'payments'
  UNION SELECT 'Basic Lifetime', 'buses'
  UNION SELECT 'Basic Lifetime', 'customers'
  UNION SELECT 'Basic Lifetime', 'schedule'
  UNION SELECT 'Basic Lifetime', 'users'
  UNION SELECT 'Growth Lifetime', 'bookings'
  UNION SELECT 'Growth Lifetime', 'payments'
  UNION SELECT 'Growth Lifetime', 'buses'
  UNION SELECT 'Growth Lifetime', 'customers'
  UNION SELECT 'Growth Lifetime', 'schedule'
  UNION SELECT 'Growth Lifetime', 'users'
  UNION SELECT 'Growth Lifetime', 'drivers'
  UNION SELECT 'Growth Lifetime', 'customer_history'
  UNION SELECT 'Growth Lifetime', 'calendar'
  UNION SELECT 'Growth Lifetime', 'share_driver'
  UNION SELECT 'Growth Lifetime', 'share_customer'
  UNION SELECT 'Growth Lifetime', 'collections'
  UNION SELECT 'Growth Lifetime', 'search'
  UNION SELECT 'Business Lifetime', 'bookings'
  UNION SELECT 'Business Lifetime', 'payments'
  UNION SELECT 'Business Lifetime', 'buses'
  UNION SELECT 'Business Lifetime', 'customers'
  UNION SELECT 'Business Lifetime', 'schedule'
  UNION SELECT 'Business Lifetime', 'users'
  UNION SELECT 'Business Lifetime', 'drivers'
  UNION SELECT 'Business Lifetime', 'customer_history'
  UNION SELECT 'Business Lifetime', 'calendar'
  UNION SELECT 'Business Lifetime', 'share_driver'
  UNION SELECT 'Business Lifetime', 'share_customer'
  UNION SELECT 'Business Lifetime', 'collections'
  UNION SELECT 'Business Lifetime', 'search'
  UNION SELECT 'Business Lifetime', 'reports'
  UNION SELECT 'Business Lifetime', 'excel'
  UNION SELECT 'Business Lifetime', 'pdf'
  UNION SELECT 'Business Lifetime', 'audit'
  UNION SELECT 'Business Lifetime', 'analytics'
  UNION SELECT 'Business Lifetime', 'profit'
  UNION SELECT 'Business Lifetime', 'maintenance'
  UNION SELECT 'Business Lifetime', 'expenses'
  UNION SELECT 'Business Lifetime', 'whatsapp'
  UNION SELECT 'Business Lifetime', 'backup'
) f ON f.plan_name = p.name
WHERE p.deletestatus = 'N'
AND NOT EXISTS (
  SELECT 1 FROM `plan_features` pf WHERE pf.plan_id = p.id AND pf.feature_code = f.code
);
