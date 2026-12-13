<?php
header('Content-Type: application/json');

include 'include/conn.php';

// Error logging
ini_set('log_errors', 1);
ini_set('error_log', sys_get_temp_dir() . '/twu_api.log');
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

$booking = auth_fetch_booking($conn, $booking_id, true);
$booking_row_id = (int)$booking['id'];

// Always insert a new payment record
$query = "INSERT INTO paymentdetailtable (booking_id, payment_received, payment_method, payment_date) VALUES (?, ?, ?, NOW())";
$stmt = mysqli_prepare($conn, $query);
mysqli_stmt_bind_param($stmt, "ids", $booking_row_id, $advance_amount, $payment_method);

if (mysqli_stmt_execute($stmt)) {
    agency_log($conn, (int)$booking['owner_id'], (int)auth_user()['userid'], 'create', 'payment', $booking_id, 'Payment ' . $advance_amount);
    echo json_encode([
        "Message" => "Payment recorded successfully",
        "Success" => 1,
        "BookingID" => $booking_id
    ]);
} else {
    error_log('payment insert failed');
    echo json_encode(["Message" => "Failed to insert payment", "Success" => 0]);
}

mysqli_stmt_close($stmt);
mysqli_close($conn);
?>
