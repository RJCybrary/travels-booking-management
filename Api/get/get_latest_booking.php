<?php
include 'include/conn.php';

$status = isset($_POST['status']) ? trim($_POST['status']) : '';
error_log("Status received: " . $status);


// $query = "SELECT DISTINCT
//         b.id, b.booking_id AS BookingID,
//         c.name AS CustomerName, 
//         c.mobile_number AS Mobile, 
//         b.from_address, 
//         b.to_address, 
//         b.from_date, 
//         b.bus_type, 
//         b.session_time, 
//         b.total_running_distance, 
//         b.running_type, 
//         b.asking_amount,
//         b.status, 
//         b.deletestatus, 
//         b.active_status, 
//         r.type AS runningtype
//     FROM bookingtable b
//     JOIN customertable c ON b.customer_id = c.id
//     JOIN runningtypetable r ON r.id = b.running_type 
//     WHERE b.active_status = 'Y' AND b.deletestatus = 0 AND b.status = ?
//     ORDER BY b.from_date ASC";



$ownerId = auth_read_owner_id();

if ($ownerId !== null) {
    $autoUpdate = $conn->prepare("UPDATE bookingtable SET status = 'Completed' WHERE status = 'Confirmed' AND owner_id = ? AND STR_TO_DATE(from_date, '%Y-%m-%d') < CURDATE()");
    $autoUpdate->bind_param("i", $ownerId);
    $autoUpdate->execute();
    $autoUpdate->close();
} else {
    $conn->query("UPDATE bookingtable SET status = 'Completed' WHERE status = 'Confirmed' AND STR_TO_DATE(from_date, '%Y-%m-%d') < CURDATE()");
}

// 🔍 Step 2: Build the SELECT query
$query = "
    SELECT DISTINCT
        b.id,
        b.booking_id AS BookingID,
        c.name AS CustomerName, 
        c.mobile_number AS Mobile, 
        b.from_address, 
        b.to_address, 
        b.from_date, 
        b.bus_type, 
        b.session_time, 
        b.total_running_distance, 
        b.running_type, 
        b.asking_amount,
        b.status, 
        b.deletestatus, 
        b.active_status, 
        r.type AS runningtype,
        bus.bus_number AS BusNumber,
        o.name AS OwnerName
    FROM bookingtable b
    JOIN customertable c ON b.customer_id = c.id
    JOIN runningtypetable r ON r.id = b.running_type 
    LEFT JOIN busdetailstable bus 
        ON bus.bus_number = SUBSTRING_INDEX(b.bus_type, ' ', 1)
       AND bus.owner_id = b.owner_id
    LEFT JOIN owners o ON o.id = b.owner_id
    WHERE b.active_status = 'Y'
      AND b.deletestatus = 'N' 
";

// Apply status filter
$params = [];
$types = '';
if ($status === 'Other') {
    $query .= " AND b.status NOT IN ('Pending', 'Confirmed') ";
} elseif (!empty($status)) {
    $query .= " AND STR_TO_DATE(b.from_date, '%Y-%m-%d') >= CURDATE() AND b.status = ? ";
    $params[] = $status;
    $types .= 's';
}

if ($ownerId !== null) {
    $query .= " AND b.owner_id = ? ";
    $params[] = $ownerId;
    $types .= 'i';
}

// Add ordering
$query .= " ORDER BY STR_TO_DATE(b.from_date, '%Y-%m-%d') ASC, b.session_time ASC";

// Prepare and bind (if applicable)
$stmt = $conn->prepare($query);
if (!empty($params)) {
    $stmt->bind_param($types, ...$params);
}

$stmt->execute();
$result = $stmt->get_result();

$bookings = [];
while ($row = $result->fetch_assoc()) {
    $bookings[] = $row;
}

$response = [];

if (count($bookings) > 0) {
    $response = [
        "Message" => "Latest Bookings Fetched Successfully",
        "Success" => 1,
        "LatestBookings" => $bookings
    ];
} else {
    $response = [
        "Message" => "No Latest Bookings Found",
        "Success" => 0
    ];
}

header('Content-Type: application/json');
echo json_encode(["Response" => $response]);

$stmt->close();
$conn->close();
?>
