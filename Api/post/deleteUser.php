<?php
header("Content-Type: application/json");
if (!isset($conn)) {
    require_once "include/conn.php";
}

$response = array();

if ($_SERVER["REQUEST_METHOD"] == "POST") {
    if (isset($_POST['id']) && isset($_POST['deleteStatus'])) {
        $userId = intval($_POST['id']);
        $deleteStatus = strtoupper(trim($_POST['deleteStatus']));

        if (!in_array($deleteStatus, ['Y', 'N'], true)) {
            $response["success"] = false;
            $response["message"] = "Invalid deleteStatus value. Allowed: 'Y' or 'N'";
        } else {
            $checkStmt = $conn->prepare("SELECT userid, owner_id, role FROM usertable WHERE userid = ?");
            $checkStmt->bind_param("i", $userId);
            $checkStmt->execute();
            $userRow = $checkStmt->get_result()->fetch_assoc();
            $checkStmt->close();

            if (!$userRow || $userRow['role'] === 'superadmin') {
                $response["success"] = false;
                $response["message"] = "User not found";
            } else {
                auth_assert_owner_row($userRow);
                if (auth_user()['role'] !== 'superadmin' && (int)$userRow['userid'] === (int)auth_user()['userid']) {
                    $response["success"] = false;
                    $response["message"] = "You cannot delete your own login";
                } else {
                    $ownerId = (int)$userRow['owner_id'];
                    $stmt = $conn->prepare("UPDATE usertable SET deleteStatus = ? WHERE userid = ? AND owner_id = ?");
                    $stmt->bind_param("sii", $deleteStatus, $userId, $ownerId);
                    if ($stmt->execute()) {
                        auth_revoke_user_tokens($conn, $userId);
                        agency_log($conn, $ownerId, (int)auth_user()['userid'], 'delete', 'staff', $userId, 'Staff removed');
                        $response["success"] = true;
                        $response["message"] = "User updated";
                        $response["userid"] = $userId;
                    } else {
                        $response["success"] = false;
                        $response["message"] = "Failed to update user";
                    }
                    $stmt->close();
                }
            }
        }
    } else {
        $response["success"] = false;
        $response["message"] = "Missing required parameters";
    }
} else {
    $response["success"] = false;
    $response["message"] = "Invalid request method";
}

echo json_encode($response);
?>
