<?php
if (!isset($conn)) {
    include 'include/conn.php';
}

$ownerId = auth_read_owner_id();
$query = "SELECT id, bus_name, bus_number, bus_image, bustype, buscapacity, added_by, activeStatus, deleteStatus, owner_id FROM busdetailstable WHERE activeStatus = 'Y' AND deleteStatus = 'N'";
$types = '';
$params = [];
if ($ownerId !== null) {
    $query .= " AND owner_id = ?";
    $types .= 'i';
    $params[] = $ownerId;
}
$query .= " ORDER BY id ASC";

$stmt = $conn->prepare($query);
if ($types !== '') {
    $stmt->bind_param($types, ...$params);
}
$stmt->execute();
$result = $stmt->get_result();

$buses = [];
while ($row = $result->fetch_assoc()) {
    $buses[] = $row;
}

if (count($buses) > 0) {
    $response = [
        "Message" => "Bus List Fetched Successfully",
        "Success" => 1,
        "BusList" => $buses
    ];
} else {
    $response = [
        "Message" => "No Buses Found",
        "Success" => 0
    ];
}

header('Content-Type: application/json');
echo json_encode(["Response" => $response]);
$stmt->close();
?>
