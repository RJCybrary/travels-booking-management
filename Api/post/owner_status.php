<?php
if (!isset($conn)) {
    include 'include/conn.php';
}

auth_require_superadmin();

$id = (int)($_POST['id'] ?? 0);
$status = strtoupper(trim($_POST['activestatus'] ?? $_POST['activeStatus'] ?? ''));
if ($id <= 0 || !in_array($status, ['Y', 'N'], true)) {
    echo json_encode(["success" => false, "message" => "Owner id and activestatus Y or N are required"]);
    return;
}

$stmt = $conn->prepare("UPDATE owners SET activestatus = ? WHERE id = ? AND deletestatus = 'N'");
$stmt->bind_param("si", $status, $id);
$stmt->execute();
$ok = $stmt->affected_rows >= 0 && $stmt->errno === 0;
$stmt->close();

echo json_encode([
    "success" => $ok,
    "message" => $ok ? "Owner status updated" : "Owner not found"
]);
?>
