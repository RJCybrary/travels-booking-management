<?php

function auth_fail($message, $code = 401) {
    http_response_code($code);
    echo json_encode([
        "Message" => $message,
        "Success" => 0,
        "success" => false
    ]);
    exit;
}

function auth_all_features() {
    return [
        'bookings', 'payments', 'buses', 'customers', 'schedule', 'users',
        'drivers', 'customer_history', 'calendar', 'share_driver', 'share_customer',
        'collections', 'search', 'reports', 'excel', 'pdf', 'audit', 'analytics',
        'profit', 'maintenance', 'expenses', 'whatsapp', 'backup'
    ];
}

function auth_has_column($conn, $table, $column) {
    static $seen = [];
    $key = $table . '.' . $column;
    if (array_key_exists($key, $seen)) {
        return $seen[$key];
    }
    if (!preg_match('/^[a-z_]+$/', $table) || !preg_match('/^[a-z_]+$/', $column)) {
        $seen[$key] = false;
        return false;
    }
    $result = $conn->query("SHOW COLUMNS FROM `$table` LIKE '$column'");
    $seen[$key] = $result && $result->num_rows > 0;
    return $seen[$key];
}

function auth_table_exists($conn, $table) {
    static $seen = [];
    if (array_key_exists($table, $seen)) {
        return $seen[$table];
    }
    if (!preg_match('/^[a-z_]+$/', $table)) {
        $seen[$table] = false;
        return false;
    }
    $result = $conn->query("SHOW TABLES LIKE '$table'");
    $seen[$table] = $result && $result->num_rows > 0;
    return $seen[$table];
}

function auth_setting($conn, $key, $default) {
    if (!auth_table_exists($conn, 'app_settings')) {
        return $default;
    }
    $stmt = $conn->prepare("SELECT setting_value FROM app_settings WHERE setting_key = ? LIMIT 1");
    $stmt->bind_param("s", $key);
    $stmt->execute();
    $row = $stmt->get_result()->fetch_assoc();
    $stmt->close();
    if (!$row || $row['setting_value'] === '') {
        return $default;
    }
    return $row['setting_value'];
}

function auth_access_from_row($row, $today, $graceDays) {
    $stored = $row['status'] ?? 'active';
    $license = $row['license_type'] ?? 'term';
    $ends = $row['ends_at'] ?? $today;
    $hostingEnds = $row['hosting_ends_at'] ?? $ends;
    $result = [
        'effective_status' => $stored,
        'hosting_status' => 'current',
        'writes_allowed' => false,
        'license_type' => $license,
        'hosting_ends_at' => $hostingEnds
    ];
    if ($stored === 'suspended') {
        $result['effective_status'] = 'suspended';
        $result['hosting_status'] = 'stopped';
        return $result;
    }
    if ($license === 'lifetime') {
        if ($stored === 'expired') {
            $result['effective_status'] = 'expired';
            $result['hosting_status'] = 'due';
            return $result;
        }
        $result['effective_status'] = $stored;
        $open = in_array($stored, ['trial', 'active'], true);
        if ($hostingEnds < $today) {
            $graceEnd = date('Y-m-d', strtotime($hostingEnds . ' + ' . (int)$graceDays . ' days'));
            if ($today > $graceEnd) {
                $result['hosting_status'] = 'due';
                $result['writes_allowed'] = false;
            } else {
                $result['hosting_status'] = 'grace';
                $result['writes_allowed'] = $open;
            }
        } else {
            $result['hosting_status'] = 'current';
            $result['writes_allowed'] = $open;
        }
        return $result;
    }
    if ($stored === 'expired' || $ends < $today) {
        $result['effective_status'] = 'expired';
        $result['hosting_status'] = 'due';
        return $result;
    }
    $result['effective_status'] = $stored;
    $result['hosting_status'] = 'current';
    $result['writes_allowed'] = in_array($stored, ['trial', 'active'], true);
    return $result;
}

function auth_token_from_request() {
    $token = '';
    if (function_exists('getallheaders')) {
        $headers = getallheaders();
        if (is_array($headers)) {
            foreach ($headers as $name => $value) {
                if (strcasecmp($name, 'X-Auth-Token') === 0 && $value !== '') {
                    $token = trim($value);
                }
                if (strcasecmp($name, 'Authorization') === 0 && $value !== '') {
                    $token = trim($value);
                }
            }
        }
    }
    if ($token === '' && !empty($_SERVER['HTTP_X_AUTH_TOKEN'])) {
        $token = trim($_SERVER['HTTP_X_AUTH_TOKEN']);
    }
    if ($token === '' && !empty($_SERVER['HTTP_AUTHORIZATION'])) {
        $token = trim($_SERVER['HTTP_AUTHORIZATION']);
    }
    if ($token === '' && !empty($_SERVER['REDIRECT_HTTP_AUTHORIZATION'])) {
        $token = trim($_SERVER['REDIRECT_HTTP_AUTHORIZATION']);
    }
    if (stripos($token, 'Bearer ') === 0) {
        $token = trim(substr($token, 7));
    }
    return $token;
}

function auth_load_user($conn, $userid) {
    $stmt = $conn->prepare("SELECT userid, name, mobile, email, stafftype_id, activestatus, deletestatus, owner_id, role FROM usertable WHERE userid = ? LIMIT 1");
    $stmt->bind_param("i", $userid);
    $stmt->execute();
    $user = $stmt->get_result()->fetch_assoc();
    $stmt->close();
    if (!$user || $user['deletestatus'] !== 'N' || $user['activestatus'] !== 'Y') {
        return null;
    }
    if ($user['role'] === null || $user['role'] === '') {
        $user['role'] = 'staff';
    }
    return $user;
}

function auth_features_for($conn, $user) {
    if ($user['role'] === 'superadmin') {
        return auth_all_features();
    }
    $planFeatures = auth_plan_feature_codes($conn, (int)$user['owner_id']);
    if ($user['role'] === 'owner') {
        return $planFeatures;
    }
    $stmt = $conn->prepare("SELECT feature_code FROM user_features WHERE userid = ?");
    $uid = (int)$user['userid'];
    $stmt->bind_param("i", $uid);
    $stmt->execute();
    $result = $stmt->get_result();
    $features = [];
    while ($row = $result->fetch_assoc()) {
        if (in_array($row['feature_code'], $planFeatures, true)) {
            $features[] = $row['feature_code'];
        }
    }
    $stmt->close();
    return $features;
}

function auth_latest_subscription($conn, $ownerId) {
    $ownerId = (int)$ownerId;
    if ($ownerId <= 0) {
        return null;
    }
    $planCols = "p.name AS plan_name, p.max_buses, p.max_staff, p.max_bookings_month, p.activestatus AS plan_active, p.deletestatus AS plan_deleted";
    if (auth_has_column($conn, 'subscription_plans', 'license_type')) {
        $planCols .= ", p.license_type, p.hosting_fee, p.hosting_months, p.whatsapp_messages_month";
    }
    $subCols = "s.id, s.owner_id, s.plan_id, s.starts_at, s.ends_at, s.status, s.amount, s.note";
    if (auth_has_column($conn, 'owner_subscriptions', 'hosting_ends_at')) {
        $subCols .= ", s.hosting_ends_at";
    }
    $stmt = $conn->prepare("SELECT $subCols, $planCols
        FROM owner_subscriptions s
        JOIN subscription_plans p ON p.id = s.plan_id
        WHERE s.owner_id = ?
        ORDER BY s.id DESC
        LIMIT 1");
    $stmt->bind_param("i", $ownerId);
    $stmt->execute();
    $row = $stmt->get_result()->fetch_assoc();
    $stmt->close();
    if (!$row) {
        return null;
    }
    $codes = [];
    $featureStmt = $conn->prepare("SELECT feature_code FROM plan_features WHERE plan_id = ?");
    $planId = (int)$row['plan_id'];
    $featureStmt->bind_param("i", $planId);
    $featureStmt->execute();
    $featureResult = $featureStmt->get_result();
    while ($feature = $featureResult->fetch_assoc()) {
        $codes[] = $feature['feature_code'];
    }
    $featureStmt->close();
    $row['features'] = $codes;
    $graceDays = (int)auth_setting($conn, 'hosting_grace_days', '15');
    $access = auth_access_from_row($row, date('Y-m-d'), $graceDays);
    $row['license_type'] = $access['license_type'];
    $row['hosting_ends_at'] = $access['hosting_ends_at'];
    $row['hosting_status'] = $access['hosting_status'];
    $row['writes_allowed'] = $access['writes_allowed'];
    $row['effective_status'] = $access['effective_status'];
    return $row;
}

function auth_plan_feature_codes($conn, $ownerId) {
    $subscription = auth_latest_subscription($conn, $ownerId);
    if (!$subscription) {
        return [];
    }
    return $subscription['features'];
}

function auth_subscription_public($subscription) {
    if (!$subscription) {
        return null;
    }
    return [
        'plan_name' => $subscription['plan_name'],
        'plan_id' => (int)$subscription['plan_id'],
        'subscription_id' => (int)$subscription['id'],
        'status' => $subscription['effective_status'],
        'starts_at' => $subscription['starts_at'],
        'ends_at' => $subscription['ends_at'],
        'amount' => $subscription['amount'],
        'max_buses' => (int)$subscription['max_buses'],
        'max_staff' => (int)$subscription['max_staff'],
        'max_bookings_month' => (int)$subscription['max_bookings_month'],
        'features' => $subscription['features'],
        'license_type' => $subscription['license_type'] ?? 'term',
        'hosting_ends_at' => $subscription['hosting_ends_at'] ?? $subscription['ends_at'],
        'hosting_status' => $subscription['hosting_status'] ?? 'current',
        'whatsapp_messages_month' => (int)($subscription['whatsapp_messages_month'] ?? 0)
    ];
}

function auth_subscription_allows_write($subscription) {
    if (!$subscription) {
        return false;
    }
    if (array_key_exists('writes_allowed', $subscription)) {
        return (bool)$subscription['writes_allowed'];
    }
    return in_array($subscription['effective_status'], ['trial', 'active'], true);
}

function auth_require_subscription_write($conn) {
    $auth = auth_user();
    if ($auth['role'] === 'superadmin') {
        return;
    }
    $subscription = $auth['subscription'] ?? auth_latest_subscription($conn, (int)$auth['owner_id']);
    if (!auth_subscription_allows_write($subscription)) {
        if (($subscription['license_type'] ?? '') === 'lifetime' && ($subscription['hosting_status'] ?? '') === 'due') {
            auth_fail('Hosting renewal is due', 403);
        }
        auth_fail('Subscription is not active', 403);
    }
}

function auth_enforce_limit($conn, $ownerId, $kind) {
    $subscription = auth_latest_subscription($conn, (int)$ownerId);
    if (!$subscription) {
        auth_fail('Assign a subscription first', 403);
    }
    $limit = 0;
    $count = 0;
    $ownerId = (int)$ownerId;
    if ($kind === 'buses') {
        $limit = (int)$subscription['max_buses'];
        $stmt = $conn->prepare("SELECT COUNT(*) AS total FROM busdetailstable WHERE owner_id = ? AND deleteStatus = 'N'");
        $stmt->bind_param("i", $ownerId);
        $stmt->execute();
        $count = (int)$stmt->get_result()->fetch_assoc()['total'];
        $stmt->close();
        $label = 'bus';
    } elseif ($kind === 'staff') {
        $limit = (int)$subscription['max_staff'];
        $stmt = $conn->prepare("SELECT COUNT(*) AS total FROM usertable WHERE owner_id = ? AND role = 'staff' AND deletestatus = 'N'");
        $stmt->bind_param("i", $ownerId);
        $stmt->execute();
        $count = (int)$stmt->get_result()->fetch_assoc()['total'];
        $stmt->close();
        $label = 'staff user';
    } else {
        $limit = (int)$subscription['max_bookings_month'];
        $stmt = $conn->prepare("SELECT COUNT(*) AS total FROM bookingtable WHERE owner_id = ? AND deletestatus = 'N' AND DATE_FORMAT(STR_TO_DATE(from_date, '%Y-%m-%d'), '%Y-%m') = DATE_FORMAT(CURDATE(), '%Y-%m')");
        $stmt->bind_param("i", $ownerId);
        $stmt->execute();
        $count = (int)$stmt->get_result()->fetch_assoc()['total'];
        $stmt->close();
        $label = 'booking this month';
    }
    if ($limit > 0 && $count >= $limit) {
        auth_fail('Plan limit reached for ' . $label, 403);
    }
}

function auth_assign_subscription($conn, $ownerId, $planId, $starts, $ends, $status, $amount, $note, $createdBy) {
    $planId = (int)$planId;
    $ownerId = (int)$ownerId;
    $planSql = "SELECT id, duration_days, price, activestatus, deletestatus";
    if (auth_has_column($conn, 'subscription_plans', 'license_type')) {
        $planSql .= ", license_type, hosting_months, hosting_fee";
    }
    $stmt = $conn->prepare($planSql . " FROM subscription_plans WHERE id = ? LIMIT 1");
    $stmt->bind_param("i", $planId);
    $stmt->execute();
    $plan = $stmt->get_result()->fetch_assoc();
    $stmt->close();
    if (!$plan || $plan['deletestatus'] === 'Y' || $plan['activestatus'] !== 'Y') {
        return null;
    }
    if ($starts === '' || $starts === null) {
        $starts = date('Y-m-d');
    }
    $licenseType = $plan['license_type'] ?? 'term';
    if ($ends === '' || $ends === null) {
        if ($licenseType === 'lifetime') {
            $months = (int)($plan['hosting_months'] ?? 12);
            if ($months <= 0) {
                $months = 12;
            }
            $ends = date('Y-m-d', strtotime($starts . ' + ' . $months . ' months'));
        } else {
            $ends = date('Y-m-d', strtotime($starts . ' + ' . (int)$plan['duration_days'] . ' days'));
        }
    }
    if (!in_array($status, ['trial', 'active', 'suspended'], true)) {
        $status = 'active';
    }
    if ($amount === '' || $amount === null) {
        $amount = $plan['price'];
    }
    $amount = (float)$amount;
    $createdBy = (int)$createdBy;
    $note = (string)$note;
    $expire = $conn->prepare("UPDATE owner_subscriptions SET status = 'expired' WHERE owner_id = ? AND status IN ('trial', 'active')");
    $expire->bind_param("i", $ownerId);
    $expire->execute();
    $expire->close();
    if (auth_has_column($conn, 'owner_subscriptions', 'hosting_ends_at')) {
        $insert = $conn->prepare("INSERT INTO owner_subscriptions (owner_id, plan_id, starts_at, ends_at, hosting_ends_at, status, amount, note, created_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");
        $insert->bind_param("iissssdsi", $ownerId, $planId, $starts, $ends, $ends, $status, $amount, $note, $createdBy);
    } else {
        $insert = $conn->prepare("INSERT INTO owner_subscriptions (owner_id, plan_id, starts_at, ends_at, status, amount, note, created_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
        $insert->bind_param("iisssdsi", $ownerId, $planId, $starts, $ends, $status, $amount, $note, $createdBy);
    }
    if (!$insert->execute()) {
        $insert->close();
        return null;
    }
    $id = (int)$conn->insert_id;
    $insert->close();
    return $id;
}

function auth_renew_hosting($conn, $subscriptionId, $receivedBy) {
    $subscriptionId = (int)$subscriptionId;
    $receivedBy = (int)$receivedBy;
    if (!auth_has_column($conn, 'owner_subscriptions', 'hosting_ends_at')) {
        return null;
    }
    $stmt = $conn->prepare("SELECT s.id, s.owner_id, s.hosting_ends_at, s.ends_at, p.hosting_fee, p.hosting_months
        FROM owner_subscriptions s
        JOIN subscription_plans p ON p.id = s.plan_id
        WHERE s.id = ? LIMIT 1");
    $stmt->bind_param("i", $subscriptionId);
    $stmt->execute();
    $row = $stmt->get_result()->fetch_assoc();
    $stmt->close();
    if (!$row) {
        return null;
    }
    $months = (int)($row['hosting_months'] ?? 12);
    if ($months <= 0) {
        $months = 12;
    }
    $base = $row['hosting_ends_at'] ?: $row['ends_at'];
    $today = date('Y-m-d');
    if ($base < $today) {
        $base = $today;
    }
    $newEnd = date('Y-m-d', strtotime($base . ' + ' . $months . ' months'));
    $update = $conn->prepare("UPDATE owner_subscriptions SET hosting_ends_at = ?, ends_at = ? WHERE id = ?");
    $update->bind_param("ssi", $newEnd, $newEnd, $subscriptionId);
    if (!$update->execute()) {
        $update->close();
        return null;
    }
    $update->close();
    $amount = (float)($row['hosting_fee'] ?? 5000);
    $ownerId = (int)$row['owner_id'];
    $method = 'Cash';
    $note = 'Hosting renewal';
    $kind = 'hosting';
    if (auth_has_column($conn, 'subscription_payments', 'payment_kind')) {
        $pay = $conn->prepare("INSERT INTO subscription_payments (subscription_id, owner_id, amount, payment_method, payment_date, reference_no, note, received_by, payment_kind) VALUES (?, ?, ?, ?, ?, '', ?, ?, ?)");
        $pay->bind_param("iidsssis", $subscriptionId, $ownerId, $amount, $method, $today, $note, $receivedBy, $kind);
    } else {
        $pay = $conn->prepare("INSERT INTO subscription_payments (subscription_id, owner_id, amount, payment_method, payment_date, reference_no, note, received_by) VALUES (?, ?, ?, ?, ?, '', ?, ?)");
        $pay->bind_param("iidsssi", $subscriptionId, $ownerId, $amount, $method, $today, $note, $receivedBy);
    }
    $pay->execute();
    $pay->close();
    return $newEnd;
}

function auth_owner_is_active($conn, $ownerId) {
    $stmt = $conn->prepare("SELECT id, name, activestatus, deletestatus FROM owners WHERE id = ? LIMIT 1");
    $stmt->bind_param("i", $ownerId);
    $stmt->execute();
    $owner = $stmt->get_result()->fetch_assoc();
    $stmt->close();
    if (!$owner || $owner['deletestatus'] === 'Y' || $owner['activestatus'] !== 'Y') {
        return null;
    }
    return $owner;
}

function auth_hash_password($plain) {
    return password_hash($plain, PASSWORD_DEFAULT);
}

function auth_password_matches($plain, $stored) {
    $stored = (string)$stored;
    if ($plain === '' || $stored === '') {
        return false;
    }
    $info = password_get_info($stored);
    if (!empty($info['algo'])) {
        return password_verify($plain, $stored);
    }
    if (strlen($stored) === 32 && ctype_xdigit($stored)) {
        return hash_equals($stored, md5($plain));
    }
    return false;
}

function auth_upgrade_password($conn, $userid, $plain, $stored) {
    $info = password_get_info((string)$stored);
    if (!empty($info['algo'])) {
        return;
    }
    $hash = auth_hash_password($plain);
    $userid = (int)$userid;
    $stmt = $conn->prepare("UPDATE usertable SET password = ? WHERE userid = ?");
    $stmt->bind_param("si", $hash, $userid);
    $stmt->execute();
    $stmt->close();
    $check = $conn->prepare("SELECT password FROM usertable WHERE userid = ?");
    $check->bind_param("i", $userid);
    $check->execute();
    $row = $check->get_result()->fetch_assoc();
    $check->close();
    if (!$row || !password_verify($plain, (string)$row['password'])) {
        $legacy = md5($plain);
        $revert = $conn->prepare("UPDATE usertable SET password = ? WHERE userid = ?");
        $revert->bind_param("si", $legacy, $userid);
        $revert->execute();
        $revert->close();
    }
}

function auth_throttle_file($bucket) {
    return sys_get_temp_dir() . DIRECTORY_SEPARATOR . 'twu_' . hash('sha256', 'traveldesk|' . $bucket);
}

function auth_throttle_read($bucket) {
    $file = auth_throttle_file($bucket);
    $now = time();
    $attempts = [];
    if (is_file($file)) {
        $decoded = json_decode((string)file_get_contents($file), true);
        if (is_array($decoded)) {
            $attempts = $decoded;
        }
    }
    $fresh = [];
    foreach ($attempts as $ts) {
        if ((int)$ts > $now - 900) {
            $fresh[] = (int)$ts;
        }
    }
    return $fresh;
}

function auth_throttle_too_many($bucket, $limit) {
    return count(auth_throttle_read($bucket)) >= $limit;
}

function auth_throttle_hit($bucket) {
    $fresh = auth_throttle_read($bucket);
    $fresh[] = time();
    file_put_contents(auth_throttle_file($bucket), json_encode($fresh), LOCK_EX);
}

function auth_throttle_clear($bucket) {
    $file = auth_throttle_file($bucket);
    if (is_file($file)) {
        unlink($file);
    }
}

function auth_issue_token($conn, $userid) {
    $token = bin2hex(random_bytes(32));
    $userid = (int)$userid;
    $conn->query("DELETE FROM api_tokens WHERE expires_at <= NOW()");
    $stmt = $conn->prepare("INSERT INTO api_tokens (token, userid, expires_at) VALUES (?, ?, DATE_ADD(NOW(), INTERVAL 7 DAY))");
    $stmt->bind_param("si", $token, $userid);
    $stmt->execute();
    $stmt->close();
    return $token;
}

function auth_revoke_user_tokens($conn, $userid) {
    $userid = (int)$userid;
    $stmt = $conn->prepare("DELETE FROM api_tokens WHERE userid = ?");
    $stmt->bind_param("i", $userid);
    $stmt->execute();
    $stmt->close();
}

function auth_require($conn) {
    $token = auth_token_from_request();
    if ($token === '') {
        auth_fail('Login required', 401);
    }

    $stmt = $conn->prepare("SELECT userid FROM api_tokens WHERE token = ? AND expires_at > NOW() LIMIT 1");
    $stmt->bind_param("s", $token);
    $stmt->execute();
    $row = $stmt->get_result()->fetch_assoc();
    $stmt->close();
    if (!$row) {
        auth_fail('Session expired', 401);
    }

    $user = auth_load_user($conn, (int)$row['userid']);
    if (!$user) {
        auth_fail('User is not active', 401);
    }

    $owner = null;
    if ($user['role'] !== 'superadmin') {
        $owner = auth_owner_is_active($conn, (int)$user['owner_id']);
        if (!$owner) {
            auth_fail('Owner account is not active', 403);
        }
    }

    $auth = [
        'userid' => (int)$user['userid'],
        'name' => $user['name'],
        'mobile' => (string)$user['mobile'],
        'role' => $user['role'],
        'owner_id' => $user['role'] === 'superadmin' ? null : (int)$user['owner_id'],
        'owner_name' => $owner['name'] ?? null,
        'features' => auth_features_for($conn, $user),
        'subscription' => $user['role'] === 'superadmin' ? null : auth_subscription_public(auth_latest_subscription($conn, (int)$user['owner_id'])),
        'token' => $token
    ];
    $GLOBALS['AUTH'] = $auth;
    return $auth;
}

function auth_user() {
    if (empty($GLOBALS['AUTH'])) {
        auth_fail('Login required', 401);
    }
    return $GLOBALS['AUTH'];
}

function auth_require_feature($feature) {
    $auth = auth_user();
    if ($auth['role'] === 'superadmin') {
        return;
    }
    if (!in_array($feature, $auth['features'], true)) {
        auth_fail('You do not have access to this feature', 403);
    }
}

function auth_require_superadmin() {
    if (auth_user()['role'] !== 'superadmin') {
        auth_fail('Super admin only', 403);
    }
}

function auth_read_owner_id() {
    $auth = auth_user();
    if ($auth['role'] !== 'superadmin') {
        return (int)$auth['owner_id'];
    }
    $filter = $_GET['filter_owner_id'] ?? $_POST['filter_owner_id'] ?? '';
    if ($filter === '' || $filter === null) {
        return null;
    }
    return (int)$filter;
}

function auth_write_owner_id($explicit = null) {
    $auth = auth_user();
    if ($auth['role'] !== 'superadmin') {
        return (int)$auth['owner_id'];
    }
    $id = $explicit;
    if ($id === null || $id === '') {
        $id = $_GET['filter_owner_id'] ?? $_POST['filter_owner_id'] ?? 0;
    }
    $id = (int)$id;
    if ($id <= 0) {
        auth_fail('Select an owner', 400);
    }
    return $id;
}

function auth_assert_owner_row($row) {
    if (!$row) {
        auth_fail('Not found', 404);
    }
    $auth = auth_user();
    if ($auth['role'] === 'superadmin') {
        return $row;
    }
    if ((int)($row['owner_id'] ?? 0) !== (int)$auth['owner_id']) {
        auth_fail('Not found', 404);
    }
    return $row;
}

function auth_fetch_booking($conn, $value, $byCode = false) {
    if ($byCode) {
        $stmt = $conn->prepare("SELECT * FROM bookingtable WHERE booking_id = ? LIMIT 1");
        $stmt->bind_param("s", $value);
    } else {
        $id = (int)$value;
        $stmt = $conn->prepare("SELECT * FROM bookingtable WHERE id = ? LIMIT 1");
        $stmt->bind_param("i", $id);
    }
    $stmt->execute();
    $row = $stmt->get_result()->fetch_assoc();
    $stmt->close();
    return auth_assert_owner_row($row);
}

function auth_logout($conn) {
    $token = auth_token_from_request();
    if ($token !== '') {
        $stmt = $conn->prepare("DELETE FROM api_tokens WHERE token = ?");
        $stmt->bind_param("s", $token);
        $stmt->execute();
        $stmt->close();
    }
}
