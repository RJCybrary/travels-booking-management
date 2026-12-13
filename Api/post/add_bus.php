<?php
header('Content-Type: application/json');
header('Access-Control-Allow-Origin: *'); // Allow API access from different origins
header('Access-Control-Allow-Methods: POST');
header('Access-Control-Allow-Headers: Content-Type');

include 'include/conn.php'; // Database connection file

// Enable error logging
ini_set('log_errors', 1);
ini_set('error_log', 'error_log.txt');
ini_set('display_errors', 0);

// Ensure database connection is valid
if (!$conn) {
    echo json_encode(["Message" => "Database connection error", "Success" => 0]);
    exit;
}

// Read JSON input
$inputJSON = file_get_contents('php://input');
$requestData = json_decode($inputJSON, true);

// Validate JSON input
if (!$requestData) {
    echo json_encode(["Message" => "Invalid JSON input", "Success" => 0]);
    exit;
}

// Required fields validation
$required_fields = ['bus_name', 'bus_number', 'bus_type', 'bus_capacity'];

foreach ($required_fields as $field) {
    if (!isset($requestData[$field]) || empty(trim($requestData[$field]))) {
        echo json_encode(["Message" => "Missing or empty field: $field", "Success" => 0]);
        exit;
    }
}

// Sanitize input data
$bus_name = trim($requestData['bus_name']);
$bus_number = trim($requestData['bus_number']);
$bus_type = trim($requestData['bus_type']);
$bus_capacity = intval($requestData['bus_capacity']);
$added_by = (int)auth_user()['userid'];
$owner_id = auth_write_owner_id($requestData['filter_owner_id'] ?? null);
auth_enforce_limit($conn, $owner_id, 'buses');

$insertQuery = "INSERT INTO busdetailstable (bus_name, bus_number, bustype, buscapacity, added_by, owner_id) 
                VALUES (?, ?, ?, ?, ?, ?)";

$stmt = mysqli_prepare($conn, $insertQuery);
mysqli_stmt_bind_param($stmt, "sssiii", $bus_name, $bus_number, $bus_type, $bus_capacity, $added_by, $owner_id);

if (mysqli_stmt_execute($stmt)) {
    echo json_encode([
        "Message" => "Bus added successfully",
        "Success" => 1,
        "BusID" => mysqli_insert_id($conn)
    ]);
} else {
    echo json_encode(["Message" => "Failed to add bus", "Success" => 0, "Error" => mysqli_error($conn)]);
}

mysqli_stmt_close($stmt);
mysqli_close($conn);
?>
