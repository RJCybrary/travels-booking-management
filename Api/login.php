<?php
header('Content-Type: application/json');

if (!isset($conn)) {
    include 'include/conn.php';
}
if (!function_exists('auth_issue_token')) {
    include 'include/auth.php';
}

if ($_SERVER['REQUEST_METHOD'] !== 'POST' || !isset($_POST['user_name'], $_POST['password'])) {
    echo json_encode(["Response" => ["Message" => "Invalid Request", "Success" => "0"]]);
    return;
}

$userName = trim($_POST['user_name']);
$plain = (string)$_POST['password'];
$userIp = $_SERVER['REMOTE_ADDR'] ?? '';
$loginBucket = 'user:' . strtolower($userName);
$ipBucket = 'ip:' . $userIp;

if ($userName === '' || $plain === '' || strlen($userName) > 120 || strlen($plain) > 200) {
    echo json_encode(["Response" => ["Message" => "Invalid Request", "Success" => "0"]]);
    return;
}

if (auth_throttle_too_many($ipBucket, 20) || auth_throttle_too_many($loginBucket, 8)) {
    echo json_encode(["Response" => ["Message" => "Too many attempts. Please wait 15 minutes.", "Success" => "0"]]);
    return;
}

$stmt = $conn->prepare("SELECT userid, name, mobile, email, password, stafftype_id, activestatus, deletestatus, owner_id, role FROM usertable WHERE (mobile = ? OR email = ?) AND deletestatus = 'N' LIMIT 1");
$stmt->bind_param("ss", $userName, $userName);
$stmt->execute();
$row = $stmt->get_result()->fetch_assoc();
$stmt->close();

$stored = $row['password'] ?? '';
if (!$row) {
    password_verify($plain, '$2y$10$usesomesillystringfore7hnbRJHxXVLeakoG8K30oukPsA.ztMG');
}
if (!$row || $row['activestatus'] !== 'Y' || !auth_password_matches($plain, $stored)) {
    auth_throttle_hit($ipBucket);
    auth_throttle_hit($loginBucket);
    echo json_encode(["Response" => ["Message" => "Incorrect mobile, email, or password", "Success" => "0"]]);
    return;
}

auth_throttle_clear($loginBucket);
auth_upgrade_password($conn, (int)$row['userid'], $plain, $stored);

$role = $row['role'] ?: 'staff';
$ownerId = $row['owner_id'] !== null ? (int)$row['owner_id'] : null;
$ownerName = null;

if ($role !== 'superadmin') {
    $owner = auth_owner_is_active($conn, (int)$ownerId);
    if (!$owner) {
        echo json_encode(["Response" => ["Message" => "Owner account is not active", "Success" => "0"]]);
        return;
    }
    $ownerName = $owner['name'];
}

$staffType = 'Staff';
$typeStmt = $conn->prepare("SELECT Name FROM common_master WHERE del_flag = 0 AND Type_ID = 3 AND id = ? LIMIT 1");
$typeId = (int)$row['stafftype_id'];
$typeStmt->bind_param("i", $typeId);
$typeStmt->execute();
$typeRow = $typeStmt->get_result()->fetch_assoc();
$typeStmt->close();
if ($typeRow && !empty($typeRow['Name'])) {
    $staffType = $typeRow['Name'];
}
if ($role === 'superadmin') {
    $staffType = 'Super-Admin';
} elseif ($role === 'owner') {
    $staffType = 'Owner';
}

$user = $row;
$user['role'] = $role;
$features = auth_features_for($conn, $user);
$subscription = $role === 'superadmin' ? null : auth_subscription_public(auth_latest_subscription($conn, (int)$ownerId));
$token = auth_issue_token($conn, (int)$row['userid']);

$log = $conn->prepare("INSERT INTO userlog (userid, password, remark, userip, logout, status) VALUES (?, '', 'Login successful.', ?, '', 1)");
$log->bind_param("ss", $userName, $userIp);
$log->execute();
$log->close();

$conn->query("UPDATE usertable SET login_status = 1 WHERE userid = " . (int)$row['userid']);

echo json_encode(["Response" => [
    "Message" => "Login Successful",
    "Success" => "1",
    "token" => $token,
    "role" => $role,
    "owner_id" => $ownerId,
    "owner_name" => $ownerName,
    "features" => $features,
    "subscription" => $subscription,
    "UserDetails" => [
        "user_id" => (string)$row['userid'],
        "name" => $row['name'],
        "mobile" => (string)$row['mobile'],
        "user_type" => $staffType,
        "role" => $role,
        "owner_id" => $ownerId,
        "owner_name" => $ownerName,
        "token" => $token,
        "features" => $features,
        "subscription" => $subscription
    ]
]]);
