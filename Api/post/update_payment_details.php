<?php
header('Content-Type: application/json');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: POST');
header('Access-Control-Allow-Headers: Content-Type');

include 'include/conn.php';

// Error logging
ini_set('log_errors', 1);
ini_set('error_log', 'error_log.txt');
ini_set('display_errors', 0);

// Check DB connection
if (!$conn) {
    echo json_encode(["Message" => "Database connection error", "Success" => 0]);
    exit;
}

// Get JSON input
$inputJSON = file_get_contents('php://input');
$data = json_decode($inputJSON, true);

// Validate input
$required_fields = ['booking_id', 'advance_amount', 'payment_method'];
foreach ($required_fields as $field) {
    if (!isset($data[$field]) || empty(trim($data[$field]))) {
        echo json_encode(["Message" => "Missing or empty field: $field", "Success" => 0]);
        exit;
    }
}

$booking_id = trim($data['booking_id']);
$advance_amount = floatval($data['advance_amount']);
$payment_method = trim($data['payment_method']);

// Get booking row ID
$bookingQuery = "SELECT id FROM bookingtable WHERE booking_id = ?";
$bookingStmt = mysqli_prepare($conn, $bookingQuery);
mysqli_stmt_bind_param($bookingStmt, "s", $booking_id);
mysqli_stmt_execute($bookingStmt);
mysqli_stmt_bind_result($bookingStmt, $booking_row_id);
mysqli_stmt_fetch($bookingStmt);
mysqli_stmt_close($bookingStmt);

// If booking not found
if (!$booking_row_id) {
    echo json_encode(["Message" => "Booking ID not found", "Success" => 0]);
    exit;
}

// Always insert a new payment record
$query = "INSERT INTO paymentdetailtable (booking_id, payment_received, payment_method, payment_date) VALUES (?, ?, ?, NOW())";
$stmt = mysqli_prepare($conn, $query);
mysqli_stmt_bind_param($stmt, "ids", $booking_row_id, $advance_amount, $payment_method);

if (mysqli_stmt_execute($stmt)) {
    echo json_encode([
        "Message" => "Payment recorded successfully",
        "Success" => 1,
        "BookingID" => $booking_id
    ]);
} else {
    echo json_encode(["Message" => "Failed to insert payment", "Success" => 0, "Error" => mysqli_error($conn)]);
}

mysqli_stmt_close($stmt);
mysqli_close($conn);
?>
