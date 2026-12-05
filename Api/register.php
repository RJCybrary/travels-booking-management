<?php
header('Content-Type: application/json');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: POST');
header('Access-Control-Allow-Headers: Content-Type');

include 'include/conn.php'; // DB connection

// Enable error logging
ini_set('log_errors', 1);
ini_set('error_log', 'error_log.txt');
ini_set('display_errors', 0);

if (!$conn) {
    echo json_encode(["Message" => "Database connection error", "Success" => 0]);
    exit;
}

$inputJSON = file_get_contents('php://input');
$requestData = json_decode($inputJSON, true);

if (!$requestData) {
    echo json_encode(["Message" => "Invalid JSON input", "Success" => 0]);
    exit;
}

// Required fields: name, mobile, gender, createdby
$required_fields = ['name', 'mobile', 'gender', 'createdby'];

foreach ($required_fields as $field) {
    if (!isset($requestData[$field]) || empty(trim($requestData[$field]))) {
        echo json_encode(["Message" => "Missing or empty field: $field", "Success" => 0]);
        exit;
    }
}

// Sanitize and prepare data
$name = trim($requestData['name']);
$mobile = trim($requestData['mobile']);
$email = isset($requestData['email']) ? trim($requestData['email']) : null;
$gender = trim($requestData['gender']);
$createdby = intval($requestData['createdby']);

$stafftype_id = 63;
$password = md5($mobile);
$activestatus = 'Y';
$deletestatus = 'N';
$login_status = 0;
$createdtime = date('Y-m-d H:i:s');

$query = "INSERT INTO usertable 
          (name, mobile, email, gender, stafftype_id, password, activestatus, deletestatus, login_status, cretatedby, createdtime) 
          VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

$stmt = mysqli_prepare($conn, $query);
mysqli_stmt_bind_param($stmt, "ssssissssis", 
    $name, 
    $mobile, 
    $email, 
    $gender, 
    $stafftype_id, 
    $password, 
    $activestatus, 
    $deletestatus, 
    $login_status, 
    $createdby, 
    $createdtime
);

if (mysqli_stmt_execute($stmt)) {
    echo json_encode([
        "Message" => "User added successfully",
        "Success" => 1,
        "UserID" => mysqli_insert_id($conn)
    ]);
} else {
    echo json_encode([
        "Message" => "Failed to add user", 
        "Success" => 0, 
        "Error" => mysqli_error($conn)
    ]);
}

mysqli_stmt_close($stmt);
mysqli_close($conn);
?>
