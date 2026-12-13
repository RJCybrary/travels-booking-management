<?php
header('Content-Type: application/json');

if (!isset($conn)) {
    include 'include/conn.php';
}

$inputJSON = file_get_contents('php://input');
$requestData = json_decode($inputJSON, true);
if (!$requestData) {
    $requestData = $_POST;
}

foreach (['name', 'mobile', 'gender'] as $field) {
    if (!isset($requestData[$field]) || trim((string)$requestData[$field]) === '') {
        echo json_encode(["Message" => "Missing or empty field: $field", "Success" => 0]);
        exit;
    }
}

$name = trim($requestData['name']);
$mobile = trim($requestData['mobile']);
$email = isset($requestData['email']) ? trim($requestData['email']) : '';
$gender = strtoupper(substr(trim($requestData['gender']), 0, 1));
if ($gender === '') {
    $gender = 'M';
}
$ownerId = auth_write_owner_id($requestData['filter_owner_id'] ?? null);
$createdBy = (int)auth_user()['userid'];

$allowed = auth_plan_feature_codes($conn, $ownerId);
$features = $requestData['features'] ?? ['bookings', 'payments', 'buses', 'customers', 'schedule'];
if (!is_array($features) || count($features) === 0) {
    $features = ['bookings'];
}
$features = array_values(array_unique(array_filter($features, function ($feature) use ($allowed) {
    return in_array($feature, $allowed, true);
})));
if (count($features) === 0) {
    echo json_encode(["Message" => "Select at least one feature included in the plan", "Success" => 0]);
    exit;
}
auth_enforce_limit($conn, $ownerId, 'staff');

$check = $conn->prepare("SELECT userid FROM usertable WHERE mobile = ? AND deletestatus = 'N' LIMIT 1");
$check->bind_param("s", $mobile);
$check->execute();
if ($check->get_result()->fetch_assoc()) {
    $check->close();
    echo json_encode(["Message" => "This mobile is already used", "Success" => 0]);
    exit;
}
$check->close();

$stafftype_id = 64;
$password = auth_hash_password($mobile);
$activestatus = 'Y';
$deletestatus = 'N';
$login_status = 0;
$role = 'staff';

$query = "INSERT INTO usertable (name, mobile, email, gender, stafftype_id, password, activestatus, deletestatus, login_status, cretatedby, owner_id, role) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
$stmt = $conn->prepare($query);
$stmt->bind_param("ssssisssiiis", $name, $mobile, $email, $gender, $stafftype_id, $password, $activestatus, $deletestatus, $login_status, $createdBy, $ownerId, $role);

if (!$stmt->execute()) {
    echo json_encode(["Message" => "Failed to add user", "Success" => 0]);
    $stmt->close();
    exit;
}
$userId = (int)$conn->insert_id;
$stmt->close();

$featureStmt = $conn->prepare("INSERT INTO user_features (userid, feature_code) VALUES (?, ?)");
foreach ($features as $feature) {
    $featureStmt->bind_param("is", $userId, $feature);
    $featureStmt->execute();
}
$featureStmt->close();

agency_log($conn, $ownerId, $createdBy, 'create', 'staff', $userId, 'Staff ' . $name);
echo json_encode([
    "Message" => "User added successfully. Password is the mobile number.",
    "Success" => 1,
    "UserID" => $userId
]);
?>
