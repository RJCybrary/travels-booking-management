-- Add owner isolation to an existing Satabdi database.
-- Does not delete bookings, customers, buses, or users.
-- Import while database u606446288_travelsbooking is selected.
-- Safe to run once. Re-running ADD COLUMN fails if the column already exists.

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

CREATE TABLE IF NOT EXISTS `owners` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `name` varchar(150) NOT NULL,
  `city` varchar(100) DEFAULT NULL,
  `mobile` varchar(20) DEFAULT NULL,
  `activestatus` char(1) NOT NULL DEFAULT 'Y',
  `deletestatus` char(1) NOT NULL DEFAULT 'N',
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `user_features` (
  `userid` int(11) NOT NULL,
  `feature_code` varchar(30) NOT NULL,
  PRIMARY KEY (`userid`, `feature_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `api_tokens` (
  `token` varchar(64) NOT NULL,
  `userid` int(11) NOT NULL,
  `expires_at` datetime NOT NULL,
  `created_at` datetime NOT NULL DEFAULT current_timestamp(),
  PRIMARY KEY (`token`),
  KEY `userid` (`userid`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

ALTER TABLE `usertable`
  ADD COLUMN IF NOT EXISTS `owner_id` int(11) DEFAULT NULL,
  ADD COLUMN IF NOT EXISTS `role` varchar(20) NOT NULL DEFAULT 'staff';

ALTER TABLE `customertable`
  ADD COLUMN IF NOT EXISTS `owner_id` int(11) DEFAULT NULL;

ALTER TABLE `bookingtable`
  ADD COLUMN IF NOT EXISTS `owner_id` int(11) DEFAULT NULL;

ALTER TABLE `busdetailstable`
  ADD COLUMN IF NOT EXISTS `owner_id` int(11) DEFAULT NULL;

INSERT INTO `common_master` (`id`, `Type_ID`, `Sub_Cat_ID`, `Name`, `created_by`, `created_date`, `updated_by`, `updated_date`, `del_flag`, `deleted_by`, `deleted_date`)
SELECT 62, 3, 0, 'Super-Admin', 1, NOW(), NULL, NOW(), 0, NULL, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `common_master` WHERE `id` = 62);

INSERT INTO `common_master` (`id`, `Type_ID`, `Sub_Cat_ID`, `Name`, `created_by`, `created_date`, `updated_by`, `updated_date`, `del_flag`, `deleted_by`, `deleted_date`)
SELECT 63, 3, 0, 'Admin', 1, NOW(), NULL, NOW(), 0, NULL, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `common_master` WHERE `id` = 63);

INSERT INTO `common_master` (`id`, `Type_ID`, `Sub_Cat_ID`, `Name`, `created_by`, `created_date`, `updated_by`, `updated_date`, `del_flag`, `deleted_by`, `deleted_date`)
SELECT 64, 3, 0, 'Reception', 1, NOW(), NULL, NOW(), 0, NULL, NOW()
WHERE NOT EXISTS (SELECT 1 FROM `common_master` WHERE `id` = 64);

INSERT INTO `owners` (`name`, `city`, `mobile`, `activestatus`, `deletestatus`)
SELECT 'Sahu Shatabdi', 'Mahasamund', '', 'Y', 'N'
WHERE NOT EXISTS (SELECT 1 FROM `owners`);

SET @owner_id = (SELECT `id` FROM `owners` ORDER BY `id` LIMIT 1);

UPDATE `busdetailstable` SET `owner_id` = @owner_id WHERE `owner_id` IS NULL;
UPDATE `customertable` SET `owner_id` = @owner_id WHERE `owner_id` IS NULL;
UPDATE `bookingtable` SET `owner_id` = @owner_id WHERE `owner_id` IS NULL;
UPDATE `usertable` SET `owner_id` = @owner_id WHERE `role` <> 'superadmin' AND `owner_id` IS NULL;
UPDATE `usertable` SET `role` = 'staff' WHERE `role` IS NULL OR `role` = '';

UPDATE `usertable`
SET `role` = 'owner'
WHERE `userid` = (
  SELECT id FROM (
    SELECT MIN(`userid`) AS id FROM `usertable` WHERE `role` <> 'superadmin' AND `owner_id` = @owner_id
  ) t
)
AND NOT EXISTS (
  SELECT 1 FROM (SELECT `userid` FROM `usertable` WHERE `role` = 'owner' AND `owner_id` = @owner_id) o
);

INSERT INTO `usertable` (`name`, `mobile`, `email`, `gender`, `stafftype_id`, `password`, `activestatus`, `deletestatus`, `login_status`, `cretatedby`, `createdtime`, `owner_id`, `role`)
SELECT 'Super Admin', 9000000001, 'admin@satabdi.local', 'M', 62, 'b27afbe95c5278d821ba0b75d838f488', 'Y', 'N', 0, 0, NOW(), NULL, 'superadmin'
WHERE NOT EXISTS (SELECT 1 FROM `usertable` WHERE `role` = 'superadmin' OR `mobile` = 9000000001);

UPDATE `usertable`
SET `role` = 'superadmin', `owner_id` = NULL, `stafftype_id` = 62, `deletestatus` = 'N', `activestatus` = 'Y'
WHERE `mobile` = 9000000001
  AND NOT EXISTS (SELECT 1 FROM (SELECT `userid` FROM `usertable` WHERE `role` = 'superadmin' AND `mobile` <> 9000000001) s);

INSERT INTO `user_features` (`userid`, `feature_code`)
SELECT u.`userid`, f.code
FROM `usertable` u
JOIN (
  SELECT 'bookings' AS code
  UNION SELECT 'payments'
  UNION SELECT 'buses'
  UNION SELECT 'customers'
  UNION SELECT 'schedule'
) f
WHERE u.`role` = 'staff'
AND NOT EXISTS (
  SELECT 1 FROM `user_features` uf
  WHERE uf.`userid` = u.`userid` AND uf.`feature_code` = f.code
);

SET FOREIGN_KEY_CHECKS = 1;
