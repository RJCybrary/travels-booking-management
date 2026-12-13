<?php
header('Content-Type: application/json');
$origin = $_SERVER['HTTP_ORIGIN'] ?? '';
if (in_array($origin, ['https://techwithus.in', 'https://www.techwithus.in'], true)) {
    header('Access-Control-Allow-Origin: ' . $origin);
    header('Vary: Origin');
}
header('Access-Control-Allow-Methods: GET, POST, OPTIONS');
header('Access-Control-Allow-Headers: Content-Type, Authorization, X-Auth-Token');
header('X-Content-Type-Options: nosniff');
header('X-Frame-Options: DENY');
header('Referrer-Policy: no-referrer');
header('Cache-Control: no-store');

if ($_SERVER['REQUEST_METHOD'] === 'OPTIONS') {
    http_response_code(204);
    exit;
}

include 'include/conn.php';
include 'include/auth.php';
include 'include/agency.php';

$menu = isset($_GET['api']) ? trim($_GET['api']) : '';
$booking_id = isset($_GET['booking_id']) ? trim($_GET['booking_id']) : '';
$status = isset($_GET['status']) ? trim($_GET['status']) : '';
$bus_number = isset($_GET['bus_number']) ? trim($_GET['bus_number']) : '';
$id = isset($_GET['id']) ? trim($_GET['id']) : '';
$deletestatus = isset($_GET['deletestatus']) ? trim($_GET['deletestatus']) : '';
$month_year = isset($_GET['month_year']) ? trim($_GET['month_year']) : '';

$writeApis = [
    'newbooking', 'updatebooking', 'updateStatus', 'updatepayment', 'deletebooking',
    'addbus', 'deletebus', 'register', 'deleteuser'
];

$featureByApi = [
    'customerlist' => 'customers',
    'getrunningtype' => 'bookings',
    'newbooking' => 'bookings',
    'updatebooking' => 'bookings',
    'addbus' => 'buses',
    'getbuslist' => 'buses',
    'updateStatus' => 'bookings',
    'latestbooking' => 'bookings',
    'latestbookingnew' => 'bookings',
    'deletebooking' => 'bookings',
    'getdetailsbyid' => 'bookings',
    'updatepayment' => 'payments',
    'deletebus' => 'buses',
    'register' => 'users',
    'getuserlist' => 'users',
    'deleteuser' => 'users',
    'sharemonthdata' => 'schedule',
    'drivers' => 'drivers',
    'assigndriver' => 'drivers',
    'customerhistory' => 'customer_history',
    'calendar' => 'calendar',
    'collections' => 'collections',
    'reports' => 'reports',
    'search' => 'search',
    'exportdata' => 'excel',
    'reportprint' => 'pdf',
    'activity' => 'audit',
    'analytics' => 'analytics',
    'profit' => 'profit',
    'maintenance' => 'maintenance',
    'expenses' => 'expenses',
    'whatsapp' => 'whatsapp',
    'backup' => 'backup'
];

if ($menu !== 'login') {
    $AUTH = auth_require($conn);
    $superApis = ['owners', 'ownerstatus', 'ownersummary', 'plans', 'planstatus', 'subscriptions', 'subscriptionpayment', 'hostingrenew', 'appsettings'];
    if (in_array($menu, $superApis, true)) {
        auth_require_superadmin();
    } elseif (isset($featureByApi[$menu])) {
        if (in_array($menu, $writeApis, true)) {
            auth_require_subscription_write($conn);
        }
        auth_require_feature($featureByApi[$menu]);
    } elseif ($menu !== 'logout' && $menu !== 'myfeatures' && $menu !== 'mysubscription') {
        auth_fail('Invalid request!', 400);
    }
}

switch ($menu) {
    case 'login':
        include 'login.php';
        break;

    case 'logout':
        auth_logout($conn);
        echo json_encode(["Message" => "Logged out", "Success" => 1]);
        break;

    case 'myfeatures':
        $auth = auth_user();
        echo json_encode([
            "Message" => "OK",
            "Success" => 1,
            "role" => $auth['role'],
            "owner_id" => $auth['owner_id'],
            "features" => $auth['features'],
            "subscription" => $auth['subscription'] ?? null
        ]);
        break;

    case 'mysubscription':
        $auth = auth_user();
        echo json_encode([
            "Message" => "OK",
            "Success" => 1,
            "subscription" => $auth['subscription'] ?? null
        ]);
        break;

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
        include 'get/getlistofbooking.php';
        break;

    case 'owners':
        include 'post/owners.php';
        break;

    case 'ownerstatus':
        include 'post/owner_status.php';
        break;

    case 'ownersummary':
        include 'get/owner_summary.php';
        break;

    case 'plans':
        include 'post/plans.php';
        break;

    case 'planstatus':
        include 'post/plan_status.php';
        break;

    case 'subscriptions':
        include 'post/subscriptions.php';
        break;

    case 'subscriptionpayment':
        include 'post/subscription_payment.php';
        break;

    case 'hostingrenew':
    case 'appsettings':
    case 'drivers':
    case 'assigndriver':
    case 'customerhistory':
    case 'calendar':
    case 'collections':
    case 'reports':
    case 'search':
    case 'exportdata':
    case 'reportprint':
    case 'activity':
    case 'analytics':
    case 'profit':
    case 'maintenance':
    case 'expenses':
    case 'whatsapp':
    case 'backup':
        include 'post/agency_ops.php';
        break;

    default:
        auth_fail('Invalid request!', 400);
}
?>
