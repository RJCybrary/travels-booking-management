<?php
if (!isset($conn)) {
    include 'include/conn.php';
}

$ownerId = auth_read_owner_id();
$query = "SELECT u.userid, u.name, u.mobile, u.email, u.gender, u.stafftype_id, u.activestatus, u.deletestatus, u.cretatedby, u.createdtime, u.owner_id, u.role, o.name AS owner_name
          FROM usertable u
          LEFT JOIN owners o ON o.id = u.owner_id
          WHERE u.activestatus = 'Y'
            AND u.deletestatus = 'N'
            AND u.role <> 'superadmin'";
$types = '';
$params = [];
if ($ownerId !== null) {
    $query .= " AND u.owner_id = ?";
    $types .= 'i';
    $params[] = $ownerId;
}
$query .= " ORDER BY u.userid ASC";

$stmt = $conn->prepare($query);
if ($types !== '') {
    $stmt->bind_param($types, ...$params);
}
$stmt->execute();
$result = $stmt->get_result();

$users = [];
while ($row = $result->fetch_assoc()) {
    $featureStmt = $conn->prepare("SELECT feature_code FROM user_features WHERE userid = ?");
    $uid = (int)$row['userid'];
    $featureStmt->bind_param("i", $uid);
    $featureStmt->execute();
    $features = [];
    $featureResult = $featureStmt->get_result();
    while ($feature = $featureResult->fetch_assoc()) {
        $features[] = $feature['feature_code'];
    }
    $featureStmt->close();
    if ($row['role'] === 'owner') {
        $features = auth_all_features();
    }
    $row['features'] = $features;
    $users[] = $row;
}

if (count($users) > 0) {
    $response = [
        "Message" => "User List Fetched Successfully",
        "Success" => 1,
        "UserList" => $users
    ];
} else {
    $response = [
        "Message" => "No users Found",
        "Success" => 0
    ];
}

header('Content-Type: application/json');
echo json_encode(["Response" => $response]);
$stmt->close();
?>
