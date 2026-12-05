<?php
header("Content-Type: application/json");
require_once "include/conn.php"; // Database connection file include karein

$response = array();

if ($_SERVER["REQUEST_METHOD"] == "POST") {
    if (isset($_POST['booking_id']) && isset($_POST['status'])) {
        $booking_id = $_POST['booking_id'];
        $status = $_POST['status'];

        $stmt = $conn->prepare("UPDATE bookingtable SET status = ? WHERE booking_id = ?");
        $stmt->bind_param("ss", $status, $booking_id);

        if ($stmt->execute()) {
            $response["success"] = true;
            $response["message"] = "Status updated successfully";
        } else {
            $response["success"] = false;
            $response["message"] = "Failed to update status";
        }

        $stmt->close();
    } else {
        $response["success"] = false;
        $response["message"] = "Missing required parameters";
    }
} else {
    $response["success"] = false;
    $response["message"] = "Invalid request method";
}

echo json_encode($response);
$conn->close();
?>
