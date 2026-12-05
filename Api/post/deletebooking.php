<?php
header("Content-Type: application/json");
require_once "include/conn.php"; // Include DB connection

$response = array();

if ($_SERVER["REQUEST_METHOD"] == "POST") {
    if (isset($_POST['id']) && isset($_POST['deleteStatus'])) {
        $id = intval($_POST['id']);
        $deleteStatus = strtoupper(trim($_POST['deleteStatus']));

        // Validate deleteStatus
        if (!in_array($deleteStatus, ['Y', 'N'])) {
            $response["success"] = false;
            $response["message"] = "Invalid deleteStatus value. Allowed values: 'Y' or 'N'";
        } else {
            // Check if booking exists
            $checkStmt = $conn->prepare("SELECT id FROM bookingtable WHERE id = ?");
            $checkStmt->bind_param("i", $id);
            $checkStmt->execute();
            $checkStmt->store_result();

            if ($checkStmt->num_rows > 0) {
                $checkStmt->close();

                // Update deleteStatus in bookingtable
                $stmt = $conn->prepare("UPDATE bookingtable SET deleteStatus = ? WHERE id = ?");
                $stmt->bind_param("si", $deleteStatus, $id);

                if ($stmt->execute()) {
                    $response["success"] = true;
                    $response["message"] = "Booking deleteStatus updated successfully";
                    $response["bookingid"] = $booking_id;
                } else {
                    $response["success"] = false;
                    $response["message"] = "Failed to update booking deleteStatus";
                }

                $stmt->close();
            } else {
                $response["success"] = false;
                $response["message"] = "No booking found with ID: $id";
            }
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
