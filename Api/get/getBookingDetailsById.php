<?php
include 'include/conn.php';

$booking_id = isset($_GET['booking_id']) ? trim($_GET['booking_id']) : '';

$response = [];

if (!empty($booking_id)) {
    // Fetch booking details
    $bookingQuery = "SELECT b.id,b.booking_id,b.from_address,b.to_address,b.from_date,b.bus_type,b.session_time,b.total_running_distance,b.running_type,r.type as runningtype,b.asking_amount,b.status,
b.active_status,b.deletestatus,b.other_remark,b.booked_by,u.name as username,b.customer_id,c.name as customername,c.mobile_number,c.address
FROM bookingtable b 
JOIN customertable c on c.id = b.customer_id
JOIN usertable u on u.userid = b.booked_by
JOIN runningtypetable r on r.id = b.running_type
WHERE b.id = ? AND (b.owner_id = ? OR ? = 0)";
    $bookingStmt = $conn->prepare($bookingQuery);
    $scopeOwner = auth_read_owner_id();
    $scope = $scopeOwner === null ? 0 : (int)$scopeOwner;
    $bookingStmt->bind_param("sii", $booking_id, $scope, $scope);
    $bookingStmt->execute();
    $bookingResult = $bookingStmt->get_result();

    $bookingDetails = $bookingResult->fetch_assoc();

    // Fetch payment details
    $paymentQuery = "SELECT * FROM paymentdetailtable WHERE booking_id = ?";
    $paymentStmt = $conn->prepare($paymentQuery);
    $paymentStmt->bind_param("s", $booking_id);
    $paymentStmt->execute();
    $paymentResult = $paymentStmt->get_result();

    $paymentDetails = [];
    while ($row = $paymentResult->fetch_assoc()) {
        $paymentDetails[] = $row;
    }

    if ($bookingDetails) {
        $response = [
            "Message" => "Booking and Payment Details Fetched",
            "Success" => 1,
            "BookingDetails" => $bookingDetails,
            "PaymentDetails" => $paymentDetails
        ];
    } else {
        $response = [
            "Message" => "No Booking Found",
            "Success" => 0
        ];
    }

    $bookingStmt->close();
    $paymentStmt->close();
} else {
    $response = [
        "Message" => "Booking ID not provided",
        "Success" => 0
    ];
}

$conn->close();
echo json_encode(["Response" => $response]);
?>
