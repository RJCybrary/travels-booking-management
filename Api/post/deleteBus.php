<?php
header("Content-Type: application/json");
require_once "include/conn.php"; // Include DB connection

$response = array();

if ($_SERVER["REQUEST_METHOD"] == "POST") {
    if (isset($_POST['id']) && isset($_POST['deleteStatus'])) {
        $bus_id = intval($_POST['id']);
        $deleteStatus = strtoupper(trim($_POST['deleteStatus']));

        // Check for valid deleteStatus
        if (!in_array($deleteStatus, ['Y', 'N'])) {
            $response["success"] = false;
            $response["message"] = "Invalid deleteStatus value. Allowed: 'Y' or 'N'";
        } else {
            // Check if bus exists
            $checkStmt = $conn->prepare("SELECT id, owner_id FROM busdetailstable WHERE id = ?");
            $checkStmt->bind_param("i", $bus_id);
            $checkStmt->execute();
            $busRow = $checkStmt->get_result()->fetch_assoc();
            $checkStmt->close();

            if ($busRow) {
                auth_assert_owner_row($busRow);
                $ownerId = (int)$busRow['owner_id'];
                $stmt = $conn->prepare("UPDATE busdetailstable SET deleteStatus = ? WHERE id = ? AND owner_id = ?");
                $stmt->bind_param("sii", $deleteStatus, $bus_id, $ownerId);

                if ($stmt->execute()) {
                    $response["success"] = true;
                    $response["message"] = "deleteStatus updated successfully";
                    $response["id"] = $bus_id;
                    $response["new_status"] = $deleteStatus;
                } else {
                    $response["success"] = false;
                    $response["message"] = "Failed to update deleteStatus";
                }

                $stmt->close();
            } else {
                $response["success"] = false;
                $response["message"] = "Bus not found with ID: $bus_id";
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
$conn->close();
?>
