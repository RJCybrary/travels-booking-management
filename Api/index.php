<?php
header('Content-Type: application/json');
header('Access-Control-Allow-Origin: *');
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type, Authorization');

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(204);
    exit;
}

include 'include/conn.php';

// Sanitize input parameters
$menu         = isset($_GET['api']) ? trim(htmlspecialchars($_GET['api'])) : '';
$booking_id   = isset($_GET['booking_id']) ? trim(htmlspecialchars($_GET['booking_id'])) : '';
$status       = isset($_GET['status']) ? trim(htmlspecialchars($_GET['status'])) : '';
$bus_number   = isset($_GET['bus_number']) ? trim(htmlspecialchars($_GET['bus_number'])) : '';
$id           = isset($_GET['id']) ? trim(htmlspecialchars($_GET['id'])) : '';
$deletestatus = isset($_GET['deletestatus']) ? trim(htmlspecialchars($_GET['deletestatus'])) : '';
$month_year = isset($_GET['month_year']) ? trim(htmlspecialchars($_GET['month_year'])) : '';

// Route the request
switch ($menu) {
    case 'customerlist':
        include 'get/get_customer_list.php';
        break;

    case 'getrunningtype':
        include 'get/get_running_type.php';
        break;

    case 'newbooking':
        include 'post/book_trip.php';
        break;

    case 'updatebooking':
        include 'post/update_booking.php';
        break;

    case 'addbus':
        include 'post/add_bus.php';
        break;

    case 'getbuslist':
        include 'get/get_bus_list.php';
        break;

    case 'updateStatus':
        $_GET['status'] = $status;
        $_GET['booking_id'] = $booking_id;
        include 'post/update_booking_status.php';
        break;

    case 'latestbooking':
        $_GET['status'] = $status;
        include 'get/get_latest_booking.php';
        break;

    case 'latestbookingnew':
        $_GET['status'] = $status;
        $_GET['bus_number'] = $bus_number;
        include 'get/getLatestData.php';
        break;
        
    case 'deletebooking':
        $_GET['id'] = $id;
        $_GET['deletestatus'] = $deletestatus;
        include 'post/deletebooking.php';
        break;
        

    case 'getdetailsbyid':
        $_GET['booking_id'] = $booking_id;
        include 'get/getBookingDetailsById.php';
        break;

    case 'updatepayment':
        include 'post/update_payment_details.php';
        break;

    case 'deletebus':
        $_GET['id'] = $id;
        $_GET['deletestatus'] = $deletestatus;
        include 'post/deleteBus.php';
        break;
        
    case 'login':
        include 'login.php';
        break;
        
    case 'register':
        include 'register.php';
        break;
        
    case 'getuserlist':
        include 'get/get_user_list.php';
        break;

    case 'deleteuser':
        $_GET['id'] = $id;
        $_GET['deletestatus'] = $deletestatus;
        include 'post/deleteUser.php';
        break;
        
case 'sharemonthdata':
    $_GET['status'] = $status;
    $_GET['month_year'] = $month_year;
    include 'get/getlistofbooking.php'; // ✅ correct folder
    break;




    default:
        http_response_code(400); // Bad request
        echo json_encode([
            "Message" => "Invalid request!",
            "Success" => 0
        ]);
        break;
}
?>
