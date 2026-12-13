<?php
if (!isset($conn)) {
    include 'include/conn.php';
}

auth_require_superadmin();

$body = json_decode(file_get_contents('php://input'), true);
if (!is_array($body)) {
    $body = $_POST;
}

$subscriptionId = (int)($body['subscription_id'] ?? 0);
$amount = (float)($body['amount'] ?? 0);
$method = trim($body['payment_method'] ?? 'Cash');
$paymentDate = trim($body['payment_date'] ?? '');
$reference = trim($body['reference_no'] ?? '');
$note = trim($body['note'] ?? '');

if ($subscriptionId <= 0 || $amount <= 0) {
    echo json_encode(["Message" => "Subscription and amount are required", "Success" => 0]);
    return;
}
if ($paymentDate === '') {
    $paymentDate = date('Y-m-d');
}
if ($method === '') {
    $method = 'Cash';
}

$stmt = $conn->prepare("SELECT id, owner_id FROM owner_subscriptions WHERE id = ? LIMIT 1");
$stmt->bind_param("i", $subscriptionId);
$stmt->execute();
$subscription = $stmt->get_result()->fetch_assoc();
$stmt->close();
if (!$subscription) {
    echo json_encode(["Message" => "Subscription not found", "Success" => 0]);
    return;
}

$ownerId = (int)$subscription['owner_id'];
$receivedBy = (int)auth_user()['userid'];
$kind = ($body['payment_kind'] ?? '') === 'hosting' ? 'hosting' : 'license';
if (auth_has_column($conn, 'subscription_payments', 'payment_kind')) {
    $insert = $conn->prepare("INSERT INTO subscription_payments (subscription_id, owner_id, amount, payment_method, payment_date, reference_no, note, received_by, payment_kind) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)");
    $insert->bind_param("iidssssis", $subscriptionId, $ownerId, $amount, $method, $paymentDate, $reference, $note, $receivedBy, $kind);
} else {
    $insert = $conn->prepare("INSERT INTO subscription_payments (subscription_id, owner_id, amount, payment_method, payment_date, reference_no, note, received_by) VALUES (?, ?, ?, ?, ?, ?, ?, ?)");
    $insert->bind_param("iidssssi", $subscriptionId, $ownerId, $amount, $method, $paymentDate, $reference, $note, $receivedBy);
}
if (!$insert->execute()) {
    $insert->close();
    echo json_encode(["Message" => "Could not record payment", "Success" => 0]);
    return;
}
$paymentId = (int)$conn->insert_id;
$insert->close();

echo json_encode(["Message" => "Payment recorded", "Success" => 1, "PaymentID" => $paymentId]);
?>
