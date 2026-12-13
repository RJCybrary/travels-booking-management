<?php
// Copy this file to conn.php and fill in your database credentials.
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
        "message" => "Database Connection Failed: " . $conn->connect_error
    ]));
}

$conn->set_charset("utf8");
?>
