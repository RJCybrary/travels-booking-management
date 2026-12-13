<?php
include __DIR__ . '/../include/conn.php'; // Adjust path if needed

// Fetch and sanitize inputs from GET
$bus_number = isset($_GET['bus_number']) ? trim($_GET['bus_number']) : '';
$status = isset($_GET['status']) ? trim($_GET['status']) : '';

// Debugging (optional): Log inputs
error_log("Bus number received: " . $bus_number);
error_log("Status received: " . $status);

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
        SUBSTRING_INDEX(b.bus_type, ' ', 1) AS BusNumber
    FROM bookingtable b
    JOIN customertable c ON b.customer_id = c.id
    JOIN runningtypetable r ON r.id = b.running_type 
    WHERE b.active_status = 'Y' 
        AND b.deletestatus = 'N' 
        AND b.status = ?
        AND b.bus_type LIKE CONCAT(?, '%')
";

$types = "ss";
$params = [$status, $bus_number];
$ownerId = auth_read_owner_id();
if ($ownerId !== null) {
    $query .= " AND b.owner_id = ? ";
    $types .= "i";
    $params[] = $ownerId;
}
$query .= " ORDER BY SUBSTRING_INDEX(b.bus_type, ' ', 1) ASC, STR_TO_DATE(b.from_date, '%Y-%m-%d') ASC";

$stmt = $conn->prepare($query);
$stmt->bind_param($types, ...$params);
$stmt->execute();
$result = $stmt->get_result();

$bookings = [];

while ($row = $result->fetch_assoc()) {
    $bookings[] = $row;
}

$response = [];

if (!empty($bookings)) {
    $response = [
        "Message" => "Bookings Fetched Successfully",
        "Success" => 1,
        "Bookings" => $bookings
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
