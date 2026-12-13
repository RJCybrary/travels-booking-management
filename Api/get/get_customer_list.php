<?php
if (!isset($conn)) {
    include 'include/conn.php';
}

$ownerId = auth_read_owner_id();
$search = '';
$raw = file_get_contents('php://input');
$body = json_decode($raw, true);
if (is_array($body) && isset($body['search'])) {
    $search = trim($body['search']);
}
if ($search === '' && isset($_POST['search'])) {
    $search = trim($_POST['search']);
}
if ($search === '' && isset($_GET['search'])) {
    $search = trim($_GET['search']);
}

$query = "SELECT id, name, mobile_number, address, owner_id FROM customertable WHERE 1=1";
$types = '';
$params = [];
if ($ownerId !== null) {
    $query .= " AND owner_id = ?";
    $types .= 'i';
    $params[] = $ownerId;
}
if ($search !== '') {
    $like = '%' . $search . '%';
    $query .= " AND (name LIKE ? OR mobile_number LIKE ?)";
    $types .= 'ss';
    $params[] = $like;
    $params[] = $like;
}
$query .= " ORDER BY name ASC";

$stmt = $conn->prepare($query);
if ($types !== '') {
    $stmt->bind_param($types, ...$params);
}
$stmt->execute();
$result = $stmt->get_result();
$customers = [];
while ($row = $result->fetch_assoc()) {
    $customers[] = $row;
}
$stmt->close();

echo json_encode(["Response" => [
    "Message" => count($customers) ? "Customers fetched" : "No customers found",
    "Success" => count($customers) ? 1 : 0,
    "Customers" => $customers
]]);
?>
