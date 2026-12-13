<?php
header('Content-Type: application/json');

include 'include/conn.php';

ini_set('log_errors', 1);
ini_set('error_log', sys_get_temp_dir() . '/twu_api.log');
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

$required_fields = [
    'bookingNumber', 'customer_name', 'mobile', 'address', 'from_city', 'to_city',
    'from_date', 'bus_type', 'session', 'kilometer',
    'total_amount', 'notes'
];

foreach ($required_fields as $field) {
    if (!isset($requestData[$field]) || empty(trim($requestData[$field]))) {
        echo json_encode(["Message" => "Missing or empty field: $field", "Success" => 0]);
        exit;
    }
}

// Sanitize input
$booking_id = trim($requestData['bookingNumber']);
$customer_name = trim($requestData['customer_name']);
$mobile = trim($requestData['mobile']);
$address = trim($requestData['address']);
$from_city = trim($requestData['from_city']);
$to_city = trim($requestData['to_city']);
$from_date = date('Y-m-d', strtotime(trim($requestData['from_date'])));
$bus_type = trim($requestData['bus_type']);
$session = trim($requestData['session']);
$kilometer = trim($requestData['kilometer']);
$total_amount = floatval($requestData['total_amount']);
$advance_amount = isset($requestData['advance_amount']) && $requestData['advance_amount'] !== "" 
    ? floatval($requestData['advance_amount']) 
    : 0.0;
$notes = trim($requestData['notes']);
$payment_method = isset($requestData['selected_payment_method']) ? trim($requestData['selected_payment_method']) : '';
$booked_by = (string)auth_user()['userid'];
$running_type = "3";
$owner_id = auth_write_owner_id($requestData['filter_owner_id'] ?? null);
$bus_id = agency_resolve_bus_id($conn, $owner_id, $requestData['bus_id'] ?? 0, $bus_type);
$driver_id = (int)($requestData['driver_id'] ?? 0);

$bookingRow = auth_fetch_booking($conn, $booking_id, false);
if ((int)$bookingRow['owner_id'] !== $owner_id && auth_user()['role'] !== 'superadmin') {
    auth_fail('Not found', 404);
}
if (auth_user()['role'] === 'superadmin') {
    $owner_id = (int)$bookingRow['owner_id'];
}

$updateCustomerQuery = "UPDATE customertable 
    SET name = ?, address = ? 
    WHERE mobile_number = ? AND owner_id = ?";
$customerStmt = mysqli_prepare($conn, $updateCustomerQuery);
mysqli_stmt_bind_param($customerStmt, "sssi", $customer_name, $address, $mobile, $owner_id);

if (!mysqli_stmt_execute($customerStmt)) {
    error_log('customer update failed');
    echo json_encode(["Message" => "Failed to update customer", "Success" => 0]);
    exit;
}
mysqli_stmt_close($customerStmt);

// Step 2: Get Customer ID
$customer_id = null;
$checkQuery = "SELECT id FROM customertable WHERE mobile_number = ? AND owner_id = ?";
$checkStmt = mysqli_prepare($conn, $checkQuery);
mysqli_stmt_bind_param($checkStmt, "si", $mobile, $owner_id);
mysqli_stmt_execute($checkStmt);
mysqli_stmt_bind_result($checkStmt, $customer_id);
mysqli_stmt_fetch($checkStmt);
mysqli_stmt_close($checkStmt);

if (!$customer_id) {
    echo json_encode(["Message" => "Customer not found", "Success" => 0]);
    exit;
}

// Step 3: Update Booking Info
$updateBookingQuery = "UPDATE bookingtable SET 
    customer_id = ?, 
    from_address = ?, 
    to_address = ?, 
    from_date = ?, 
    bus_type = ?, 
    session_time = ?, 
    total_running_distance = ?, 
    running_type = ?, 
    asking_amount = ?, 
    other_remark = ?, 
    booked_by = ?,
    owner_id = ?
    WHERE id = ? AND owner_id = ?";

$bookingStmt = mysqli_prepare($conn, $updateBookingQuery);
    owner_id = ?" . (auth_has_column($conn, 'bookingtable', 'bus_id') ? ", bus_id = ?, driver_id = ?" : "") . "
    WHERE id = ? AND owner_id = ?";

$bookingStmt = mysqli_prepare($conn, $updateBookingQuery);
if (auth_has_column($conn, 'bookingtable', 'bus_id')) {
    mysqli_stmt_bind_param($bookingStmt, "sssssssssssiiiii", $customer_id, $from_city, $to_city, $from_date, $bus_type, $session, $kilometer, $running_type, $total_amount, $notes, $booked_by, $owner_id, $bus_id, $driver_id, $booking_id, $owner_id);
} else {
    mysqli_stmt_bind_param($bookingStmt, "sssssssssssiii", $customer_id, $from_city, $to_city, $from_date, $bus_type, $session, $kilometer, $running_type, $total_amount, $notes, $booked_by, $owner_id, $booking_id, $owner_id);
}

if (!mysqli_stmt_execute($bookingStmt)) {
    error_log('booking update failed');
    echo json_encode(["Message" => "Failed to update booking", "Success" => 0]);
    exit;
}
mysqli_stmt_close($bookingStmt);

// Step 4: Update Payment Info
$updatePaymentQuery = "UPDATE paymentdetailtable 
    SET payment_received = ?, payment_method = ?, payment_date = NOW()
    WHERE booking_id = ?";

$paymentStmt = mysqli_prepare($conn, $updatePaymentQuery);
mysqli_stmt_bind_param($paymentStmt, "dsi", $advance_amount, $payment_method, $booking_id);

if (!mysqli_stmt_execute($paymentStmt)) {
    error_log('payment update failed');
    echo json_encode(["Message" => "Failed to update payment details", "Success" => 0]);
    exit;
}
mysqli_stmt_close($paymentStmt);

// Final success response
agency_log($conn, $owner_id, (int)auth_user()['userid'], 'update', 'booking', $booking_id, 'Trip updated');
]);

mysqli_close($conn);
?>
