-- Subscription plans for travel agencies.
-- One owner row is one agency and keeps its single owner login.
-- Does not delete bookings, customers, buses, or users.
-- Import while database u606446288_travelsbooking is selected.
-- Safe to run once. Re-running the backfill does not add a second active subscription.

SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `subscription_plans` (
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

CREATE TABLE IF NOT EXISTS `plan_features` (
  `plan_id` int(11) NOT NULL,
  `feature_code` varchar(30) NOT NULL,
  PRIMARY KEY (`plan_id`, `feature_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `owner_subscriptions` (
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

CREATE TABLE IF NOT EXISTS `subscription_payments` (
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

INSERT INTO `subscription_plans` (`name`, `duration_days`, `price`, `max_buses`, `max_staff`, `max_bookings_month`, `activestatus`, `deletestatus`)
SELECT 'Business', 365, 0.00, 0, 0, 0, 'Y', 'N'
WHERE NOT EXISTS (SELECT 1 FROM `subscription_plans` WHERE `name` = 'Business' AND `deletestatus` = 'N');

SET @plan_id = (SELECT `id` FROM `subscription_plans` WHERE `name` = 'Business' AND `deletestatus` = 'N' ORDER BY `id` LIMIT 1);

INSERT INTO `plan_features` (`plan_id`, `feature_code`)
SELECT @plan_id, code FROM (
  SELECT 'bookings' AS code
  UNION SELECT 'payments'
  UNION SELECT 'buses'
  UNION SELECT 'customers'
  UNION SELECT 'schedule'
  UNION SELECT 'users'
) features
WHERE @plan_id IS NOT NULL
AND NOT EXISTS (
  SELECT 1 FROM `plan_features` pf WHERE pf.plan_id = @plan_id AND pf.feature_code = features.code
);

INSERT INTO `owner_subscriptions` (`owner_id`, `plan_id`, `starts_at`, `ends_at`, `status`, `amount`, `note`, `created_by`)
SELECT o.id, @plan_id, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 365 DAY), 'active', 0.00, 'Opening subscription', 0
FROM `owners` o
WHERE @plan_id IS NOT NULL
AND o.deletestatus = 'N'
AND NOT EXISTS (
  SELECT 1 FROM `owner_subscriptions` s
  WHERE s.owner_id = o.id AND s.status IN ('trial', 'active')
);
