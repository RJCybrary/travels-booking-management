<?php
// Copy this file to conn.php and fill in your database credentials.
$entry = basename($_SERVER['SCRIPT_FILENAME'] ?? $_SERVER['SCRIPT_NAME'] ?? '');
if ($entry !== 'index.php') {
    http_response_code(403);
    header('Content-Type: application/json');
    echo json_encode(["Message" => "Forbidden", "Success" => 0]);
    exit;
}
$servername = "localhost";
$username = "u606446288_travelsbooking";
$password = "YOUR_DB_PASSWORD";
$dbname = "u606446288_travelsbooking";

date_default_timezone_set("Asia/Kolkata");

error_reporting(E_ALL & ~E_NOTICE);
ini_set("display_errors", 0);

$conn = new mysqli($servername, $username, $password, $dbname);

if ($conn->connect_error) {
    die(json_encode([
        "status" => "error",
        "message" => "Database Connection Failed"
    ]));
}

$conn->set_charset("utf8");
?>
