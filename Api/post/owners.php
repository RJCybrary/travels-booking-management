<?php
if (!isset($conn)) {
    include 'include/conn.php';
}

auth_require_superadmin();

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    $result = $conn->query("SELECT id, name, city, mobile, activestatus, deletestatus, created_at FROM owners WHERE deletestatus = 'N' ORDER BY id ASC");
    $owners = [];
    while ($row = $result->fetch_assoc()) {
        $owners[] = $row;
    }
    echo json_encode(["Response" => ["Message" => "Owners", "Success" => 1, "Owners" => $owners]]);
    return;
}

$body = json_decode(file_get_contents('php://input'), true);
if (!is_array($body)) {
    $body = $_POST;
}

$name = trim($body['name'] ?? '');
$city = trim($body['city'] ?? '');
$mobile = trim($body['mobile'] ?? '');
$ownerName = trim($body['owner_name'] ?? $name);
$ownerMobile = trim($body['owner_mobile'] ?? $mobile);
$password = trim($body['password'] ?? '');

if ($name === '' || $ownerMobile === '' || $password === '') {
    echo json_encode(["Message" => "Name, owner mobile, and password are required", "Success" => 0]);
    return;
}

$check = $conn->prepare("SELECT userid FROM usertable WHERE mobile = ? AND deletestatus = 'N' LIMIT 1");
$check->bind_param("s", $ownerMobile);
$check->execute();
if ($check->get_result()->fetch_assoc()) {
    $check->close();
    echo json_encode(["Message" => "This mobile is already used", "Success" => 0]);
    return;
}
$check->close();

$conn->begin_transaction();
$insertOwner = $conn->prepare("INSERT INTO owners (name, city, mobile, activestatus, deletestatus) VALUES (?, ?, ?, 'Y', 'N')");
$insertOwner->bind_param("sss", $name, $city, $mobile);
if (!$insertOwner->execute()) {
    $conn->rollback();
    echo json_encode(["Message" => "Could not create owner", "Success" => 0]);
    return;
}
$ownerId = (int)$conn->insert_id;
$insertOwner->close();

$hash = auth_hash_password($password);
$role = 'owner';
$staffType = 63;
$active = 'Y';
$deleted = 'N';
$loginStatus = 0;
$createdBy = (int)auth_user()['userid'];
$gender = 'M';
$email = trim($body['email'] ?? '');
$insertUser = $conn->prepare("INSERT INTO usertable (name, mobile, email, gender, stafftype_id, password, activestatus, deletestatus, login_status, cretatedby, owner_id, role) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
$insertUser->bind_param("ssssisssiiis", $ownerName, $ownerMobile, $email, $gender, $staffType, $hash, $active, $deleted, $loginStatus, $createdBy, $ownerId, $role);
if (!$insertUser->execute()) {
    $conn->rollback();
    echo json_encode(["Message" => "Could not create owner login", "Success" => 0]);
    return;
}
$userId = (int)$conn->insert_id;
$insertUser->close();
$planId = (int)($body['plan_id'] ?? 0);
if ($planId > 0) {
    $subscriptionId = auth_assign_subscription(
        $conn,
        $ownerId,
        $planId,
        trim($body['starts_at'] ?? ''),
        trim($body['ends_at'] ?? ''),
        trim($body['status'] ?? 'active'),
        $body['amount'] ?? '',
        trim($body['note'] ?? ''),
        $createdBy
    );
    if (!$subscriptionId) {
        $conn->rollback();
        echo json_encode(["Message" => "Could not assign the plan", "Success" => 0]);
        return;
    }
}
$conn->commit();

echo json_encode([
    "Message" => "Owner created",
    "Success" => 1,
    "OwnerID" => $ownerId,
    "UserID" => $userId
]);
?>
