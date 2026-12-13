<?php
header("Content-Type: application/json");
require_once "include/conn.php"; // Database connection file include karein

$response = array();

if ($_SERVER["REQUEST_METHOD"] == "POST") {
    if (isset($_POST['booking_id']) && isset($_POST['status'])) {
        $booking_id = $_POST['booking_id'];
        $status = $_POST['status'];
        if (!in_array($status, ['Pending', 'Confirmed', 'Completed', 'Cancelled', 'Rejected'], true)) {
            $response["success"] = false;
            $response["message"] = "Invalid status";
            echo json_encode($response);
            exit;
        }
        $booking = auth_fetch_booking($conn, $booking_id, true);

        $stmt = $conn->prepare("UPDATE bookingtable SET status = ? WHERE id = ? AND owner_id = ?");
        $rowId = (int)$booking['id'];
        $ownerId = (int)$booking['owner_id'];
        $stmt->bind_param("sii", $status, $rowId, $ownerId);

        if ($stmt->execute()) {
            agency_log($conn, $ownerId, (int)auth_user()['userid'], 'update', 'booking', $booking_id, 'Status ' . $status);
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
