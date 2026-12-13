<?php
header('Content-Type: application/json');

include 'include/conn.php'; // Database connection file

// Enable error logging (disable error display)
ini_set('log_errors', 1);
ini_set('error_log', sys_get_temp_dir() . '/twu_api.log');
ini_set('display_errors', 0);

// Ensure database connection is valid
if (!$conn) {
    echo json_encode(["Message" => "Database connection error", "Success" => 0]);
    exit;
}

// Read JSON input
$inputJSON = file_get_contents('php://input');
$requestData = json_decode($inputJSON, true);

// Check if JSON decoding was successful
if (!$requestData) {
    echo json_encode(["Message" => "Invalid JSON input", "Success" => 0]);
    exit;
}

// Required fields validation
$required_fields = [
    'customer_name', 'mobile', 'address', 'from_city', 'to_city',
    'from_date', 'bus_type', 'session', 'kilometer',
    'total_amount', 'notes'
];

foreach ($required_fields as $field) {
    if (!isset($requestData[$field]) || empty(trim($requestData[$field]))) {
        echo json_encode(["Message" => "Missing or empty field: $field", "Success" => 0]);
        exit;
    }
}

// Sanitize input data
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
$advance_amount = floatval($requestData['advance_amount']);
$notes = trim($requestData['notes']);
$running_type = "3";
$payment_method = trim($requestData['selected_payment_method'] ?? 'Cash');
$booked_by = (string)auth_user()['userid'];
$owner_id = auth_write_owner_id($requestData['filter_owner_id'] ?? null);
auth_enforce_limit($conn, $owner_id, 'bookings');
$bus_id = agency_resolve_bus_id($conn, $owner_id, $requestData['bus_id'] ?? 0, $bus_type);
$driver_id = (int)($requestData['driver_id'] ?? 0);
if (agency_bus_conflict($conn, $owner_id, $bus_id, $from_date, $session, 0)) {
    echo json_encode(["Message" => "This bus is already booked at that time", "Success" => 0]);
    exit;
}

$checkQuery = "SELECT id FROM customertable WHERE mobile_number = ? AND owner_id = ?";
$checkStmt = mysqli_prepare($conn, $checkQuery);
mysqli_stmt_bind_param($checkStmt, "si", $mobile, $owner_id);
mysqli_stmt_execute($checkStmt);
mysqli_stmt_bind_result($checkStmt, $customer_id);
mysqli_stmt_fetch($checkStmt);
mysqli_stmt_close($checkStmt);

// If customer doesn't exist, insert into customertable
if (!$customer_id) {
    $insertCustomerQuery = "INSERT INTO customertable (name, mobile_number, address, owner_id) VALUES (?, ?, ?, ?)";
    $customerStmt = mysqli_prepare($conn, $insertCustomerQuery);
    mysqli_stmt_bind_param($customerStmt, "sssi", $customer_name, $mobile, $address, $owner_id);
    
    if (mysqli_stmt_execute($customerStmt)) {
        $customer_id = mysqli_insert_id($conn);
    } else {
        error_log('customer insert failed');
        echo json_encode(["Message" => "Failed to add customer", "Success" => 0]);
        exit;
    }
    mysqli_stmt_close($customerStmt);
}

// Step 2: Generate Unique Booking ID
function generateBookingID($conn) {
    do {
        $booking_id = "ST" . date("ymdHis") . rand(10, 99); // "y" gives last two digits of the year
        $checkIDQuery = "SELECT COUNT(*) FROM bookingtable WHERE booking_id = ?";
        $checkIDStmt = mysqli_prepare($conn, $checkIDQuery);
        mysqli_stmt_bind_param($checkIDStmt, "s", $booking_id);
        mysqli_stmt_execute($checkIDStmt);
        mysqli_stmt_bind_result($checkIDStmt, $count);
        mysqli_stmt_fetch($checkIDStmt);
        mysqli_stmt_close($checkIDStmt);
    } while ($count > 0);

    return $booking_id;
}


$booking_id = generateBookingID($conn);

// Step 3: Insert booking details
if (auth_has_column($conn, 'bookingtable', 'bus_id')) {
    $insertBookingQuery = "INSERT INTO bookingtable 
    (booking_id, customer_id, from_address, to_address, from_date, bus_type, session_time, total_running_distance, running_type, asking_amount, other_remark, booked_by, owner_id, bus_id, driver_id) 
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    $bookingStmt = mysqli_prepare($conn, $insertBookingQuery);
    mysqli_stmt_bind_param($bookingStmt, "ssssssssssssiii", $booking_id, $customer_id, $from_city, $to_city, $from_date, $bus_type, $session, $kilometer, $running_type, $total_amount, $notes, $booked_by, $owner_id, $bus_id, $driver_id);
} else {
    $insertBookingQuery = "INSERT INTO bookingtable 
    (booking_id, customer_id, from_address, to_address, from_date, bus_type, session_time, total_running_distance, running_type, asking_amount, other_remark, booked_by, owner_id) 
    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    $bookingStmt = mysqli_prepare($conn, $insertBookingQuery);
    mysqli_stmt_bind_param($bookingStmt, "ssssssssssssi", $booking_id, $customer_id, $from_city, $to_city, $from_date, $bus_type, $session, $kilometer, $running_type, $total_amount, $notes, $booked_by, $owner_id);
}

if (!mysqli_stmt_execute($bookingStmt)) {
    error_log('booking insert failed');
    echo json_encode(["Message" => "Failed to add booking", "Success" => 0]);
    exit;
}

// Get the last inserted booking ID
$last_booking_id = mysqli_insert_id($conn);

mysqli_stmt_close($bookingStmt);

// Step 4: Insert payment details using the last inserted booking ID
$insertPaymentQuery = "INSERT INTO paymentdetailtable (booking_id, payment_received, payment_method, payment_date) VALUES (?, ?, ?, NOW())";

$paymentStmt = mysqli_prepare($conn, $insertPaymentQuery);
mysqli_stmt_bind_param($paymentStmt, "sss", $last_booking_id, $advance_amount, $payment_method);

if (mysqli_stmt_execute($paymentStmt)) {
    agency_log($conn, $owner_id, (int)$booked_by, 'create', 'booking', $booking_id, 'Trip ' . $booking_id);
    echo json_encode([
        "Message" => "Booking and Payment Added Successfully",
        "Success" => 1,
        "CustomerID" => $customer_id,
        "BookingID" => $booking_id,
        "PaymentID" => mysqli_insert_id($conn)
    ]);
} else {
    error_log('payment insert failed');
    echo json_encode(["Message" => "Failed to add payment details", "Success" => 0]);
}

mysqli_stmt_close($paymentStmt);
mysqli_close($conn);
?>
