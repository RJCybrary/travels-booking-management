<?php
include __DIR__ . '/../include/conn.php';

// Get and sanitize inputs
$month_year = isset($_GET['month_year']) ? trim($_GET['month_year']) : ''; // Format: YYYY-MM
$status = isset($_GET['status']) ? trim($_GET['status']) : '';
if (!preg_match('/^\d{4}-(0[1-9]|1[0-2])$/', $month_year)) {
    echo json_encode(["Response" => ["Message" => "Choose a month", "Success" => 0]]);
    exit;
}
if ($status !== '' && !in_array($status, ['Pending', 'Confirmed', 'Completed', 'Cancelled', 'Rejected', 'Other'], true)) {
    echo json_encode(["Response" => ["Message" => "Invalid status", "Success" => 0]]);
    exit;
}

error_log("Month-Year: $month_year");
error_log("Status: $status");

$date_filter = $month_year . '%';

// Base query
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
        bus.bus_number AS BusNumber
    FROM bookingtable b
    JOIN customertable c ON b.customer_id = c.id
    JOIN runningtypetable r ON r.id = b.running_type 
    LEFT JOIN busdetailstable bus 
        ON bus.bus_number = SUBSTRING_INDEX(b.bus_type, ' ', 1)
    WHERE b.active_status = 'Y' 
      AND b.deletestatus = 'N'
      AND b.from_date LIKE ?
";

// Parameters array and types
$params = [];
$types = 's';
$params[] = $date_filter;

// Handle status filtering
if ($status === 'Other') {
    $query .= " AND b.status NOT IN ('Pending', 'Confirmed') ";
} elseif (!empty($status)) {
    $query .= " AND STR_TO_DATE(b.from_date, '%Y-%m-%d') >= CURDATE() AND b.status = ? ";
    $params[] = $status;
    $types .= 's';
}

$ownerId = auth_read_owner_id();
if ($ownerId !== null) {
    $query .= " AND b.owner_id = ? ";
    $params[] = $ownerId;
    $types .= 'i';
}

// Final ordering
$query .= " ORDER BY BusNumber ASC, STR_TO_DATE(b.from_date, '%Y-%m-%d') ASC";

// Prepare, bind, and execute
$stmt = $conn->prepare($query);

if (!empty($params)) {
    $stmt->bind_param($types, ...$params);
}

$stmt->execute();
$result = $stmt->get_result();

// Group bookings by bus number
$groupedBookings = [];

while ($row = $result->fetch_assoc()) {
    $busNumber = $row['BusNumber'] ?? 'Unknown';
    if (!isset($groupedBookings[$busNumber])) {
        $groupedBookings[$busNumber] = [];
    }
    $groupedBookings[$busNumber][] = $row;
}

$response = [];

if (!empty($groupedBookings)) {
    $response = [
        "Message" => "Bookings Grouped By Bus Number",
        "Success" => 1,
        "Bookings" => $groupedBookings
    ];
} else {
    $response = [
        "Message" => "No Bookings Found",
        "Success" => 0
    ];
}

header('Content-Type: application/json');
echo json_encode(["Response" => $response]);

$stmt->close();
$conn->close();
?>
