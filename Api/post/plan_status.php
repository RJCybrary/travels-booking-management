<?php
if (!isset($conn)) {
    include 'include/conn.php';
}

auth_require_superadmin();

$id = (int)($_POST['id'] ?? 0);
$status = $_POST['activestatus'] ?? '';
if ($id <= 0 || ($status !== 'Y' && $status !== 'N')) {
    echo json_encode(["Message" => "Plan and status are required", "Success" => 0]);
    return;
}

$stmt = $conn->prepare("UPDATE subscription_plans SET activestatus = ? WHERE id = ? AND deletestatus = 'N'");
$stmt->bind_param("si", $status, $id);
$stmt->execute();
$changed = $stmt->affected_rows;
$stmt->close();

echo json_encode([
    "Message" => $changed >= 0 ? "Plan updated" : "Plan not found",
    "Success" => 1
]);
?>
