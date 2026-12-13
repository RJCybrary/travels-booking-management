<?php
if (!isset($conn)) {
    include 'include/conn.php';
}

auth_require_superadmin();

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    $ownerId = (int)($_GET['owner_id'] ?? 0);
    $sql = "SELECT s.id, s.owner_id, s.plan_id, s.starts_at, s.ends_at, s.status, s.amount, s.note, s.created_at,
            o.name AS owner_name, p.name AS plan_name
        FROM owner_subscriptions s
        JOIN owners o ON o.id = s.owner_id
        JOIN subscription_plans p ON p.id = s.plan_id";
    if ($ownerId > 0) {
        $sql .= " WHERE s.owner_id = " . $ownerId;
    }
    $sql .= " ORDER BY s.id DESC";
    $result = $conn->query($sql);
    $rows = [];
    while ($row = $result->fetch_assoc()) {
        $rows[] = $row;
    }
    echo json_encode(["Response" => ["Message" => "Subscriptions", "Success" => 1, "Subscriptions" => $rows]]);
    return;
}

$body = json_decode(file_get_contents('php://input'), true);
if (!is_array($body)) {
    $body = $_POST;
}

$ownerId = (int)($body['owner_id'] ?? 0);
$planId = (int)($body['plan_id'] ?? 0);
if ($ownerId <= 0 || $planId <= 0) {
    echo json_encode(["Message" => "Owner and plan are required", "Success" => 0]);
    return;
}

$owner = auth_owner_is_active($conn, $ownerId);
if (!$owner) {
    echo json_encode(["Message" => "Owner is not active", "Success" => 0]);
    return;
}

$subscriptionId = auth_assign_subscription(
    $conn,
    $ownerId,
    $planId,
    trim($body['starts_at'] ?? ''),
    trim($body['ends_at'] ?? ''),
    trim($body['status'] ?? 'active'),
    $body['amount'] ?? '',
    trim($body['note'] ?? ''),
    (int)auth_user()['userid']
);
if (!$subscriptionId) {
    echo json_encode(["Message" => "Could not assign the plan", "Success" => 0]);
    return;
}

echo json_encode(["Message" => "Subscription saved", "Success" => 1, "SubscriptionID" => $subscriptionId]);
?>
