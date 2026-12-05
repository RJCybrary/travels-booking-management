<?php
include 'include/conn.php';

$status = isset($_POST['status']) ? trim($_POST['status']) : ''; // Get status if provided

// Debugging: Log received status
error_log("Bus Status received: " . $status);

$query = "SELECT * FROM `busdetailstable` WHERE activeStatus = 'Y' and deleteStatus = 'N' ORDER BY id ASC "; // Only fetch active buses


$stmt = $conn->prepare($query);

if (!empty($status)) {
    $stmt->bind_param("s", $status);
}

$stmt->execute();
$result = $stmt->get_result();

$buses = [];

while ($row = $result->fetch_assoc()) {
    $buses[] = $row;
}

$response = [];

if (count($buses) > 0) {
    $response = [
        "Message" => "Bus List Fetched Successfully",
        "Success" => 1,
        "BusList" => $buses
    ];
} else {
    $response = [
        "Message" => "No Buses Found",
        "Success" => 0
    ];
}

// Return JSON response
header('Content-Type: application/json');
echo json_encode(["Response" => $response]);

$stmt->close();
$conn->close();
?>
