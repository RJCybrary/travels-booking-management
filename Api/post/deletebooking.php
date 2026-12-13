<?php
header("Content-Type: application/json");
require_once "include/conn.php"; // Include DB connection

$response = array();

if ($_SERVER["REQUEST_METHOD"] == "POST") {
    if (isset($_POST['id']) && isset($_POST['deleteStatus'])) {
        $id = intval($_POST['id']);
        $deleteStatus = strtoupper(trim($_POST['deleteStatus']));

        if (!in_array($deleteStatus, ['Y', 'N'])) {
            $response["success"] = false;
            $response["message"] = "Invalid deleteStatus value. Allowed values: 'Y' or 'N'";
        } else {
            $booking = auth_fetch_booking($conn, $id, false);
            $ownerId = (int)$booking['owner_id'];
            $stmt = $conn->prepare("UPDATE bookingtable SET deleteStatus = ? WHERE id = ? AND owner_id = ?");
            $stmt->bind_param("sii", $deleteStatus, $id, $ownerId);

            if ($stmt->execute()) {
                $response["success"] = true;
                $response["message"] = "Booking deleteStatus updated successfully";
                $response["bookingid"] = $id;
            } else {
                $response["success"] = false;
                $response["message"] = "Failed to update booking deleteStatus";
            }
            $stmt->close();
        }
    } else {
        $response["success"] = false;
        $response["message"] = "Missing required parameters (bookingid and deleteStatus)";
    }
} else {
    $response["success"] = false;
    $response["message"] = "Invalid request method";
}

echo json_encode($response);
$conn->close();
?>
