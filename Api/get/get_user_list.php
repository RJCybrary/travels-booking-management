<?php
include 'include/conn.php';

$status = isset($_POST['status']) ? trim($_POST['status']) : '';

// Exclude these mobile numbers
$excludedMobiles = ["8839810283", "8719952417"];

// Debugging: Log received status
error_log("User Status received: " . $status);

// SQL query with NOT IN clause for mobile exclusion
$query = "SELECT * FROM `usertable` 
          WHERE activestatus = 'Y' 
            AND deletestatus = 'N' 
            AND mobile NOT IN (?, ?) 
          ORDER BY userid ASC";

$stmt = $conn->prepare($query);

// Bind excluded mobiles
$stmt->bind_param("ss", $excludedMobiles[0], $excludedMobiles[1]);

$stmt->execute();
$result = $stmt->get_result();

$users = [];

while ($row = $result->fetch_assoc()) {
    $users[] = $row;
}

$response = [];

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
$conn->close();
?>
