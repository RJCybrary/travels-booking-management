<?php
if (!isset($conn)) {
    include 'include/conn.php';
}

auth_require_superadmin();

function plan_rows($conn) {
    $cols = "id, name, duration_days, price, max_buses, max_staff, max_bookings_month, activestatus, deletestatus, created_at";
    if (auth_has_column($conn, 'subscription_plans', 'license_type')) {
        $cols .= ", license_type, hosting_fee, hosting_months, whatsapp_messages_month";
    }
    $result = $conn->query("SELECT $cols FROM subscription_plans WHERE deletestatus = 'N' ORDER BY id ASC");
    $plans = [];
    while ($row = $result->fetch_assoc()) {
        $planId = (int)$row['id'];
        $features = [];
        $stmt = $conn->prepare("SELECT feature_code FROM plan_features WHERE plan_id = ? ORDER BY feature_code");
        $stmt->bind_param("i", $planId);
        $stmt->execute();
        $featureResult = $stmt->get_result();
        while ($feature = $featureResult->fetch_assoc()) {
            $features[] = $feature['feature_code'];
        }
        $stmt->close();
        $row['features'] = $features;
        $plans[] = $row;
    }
    return $plans;
}

if ($_SERVER['REQUEST_METHOD'] === 'GET') {
    echo json_encode(["Response" => ["Message" => "Plans", "Success" => 1, "Plans" => plan_rows($conn)]]);
    return;
}

$body = json_decode(file_get_contents('php://input'), true);
if (!is_array($body)) {
    $body = $_POST;
}

$name = trim($body['name'] ?? '');
$duration = (int)($body['duration_days'] ?? 0);
$price = (float)($body['price'] ?? 0);
$maxBuses = (int)($body['max_buses'] ?? 0);
$maxStaff = (int)($body['max_staff'] ?? 0);
$maxBookings = (int)($body['max_bookings_month'] ?? 0);
$features = $body['features'] ?? [];
if (!is_array($features)) {
    $features = [];
}
$allowed = auth_all_features();
$features = array_values(array_unique(array_filter($features, function ($feature) use ($allowed) {
    return in_array($feature, $allowed, true);
})));

if ($name === '' || $duration <= 0 || count($features) === 0) {
    echo json_encode(["Message" => "Name, duration, and at least one feature are required", "Success" => 0]);
    return;
}

$planId = (int)($body['id'] ?? 0);
$conn->begin_transaction();
if ($planId > 0) {
    $exists = $conn->prepare("SELECT id FROM subscription_plans WHERE id = ? AND deletestatus = 'N' LIMIT 1");
    $exists->bind_param("i", $planId);
    $exists->execute();
    $found = $exists->get_result()->fetch_assoc();
    $exists->close();
    if (!$found) {
        $conn->rollback();
        echo json_encode(["Message" => "Plan not found", "Success" => 0]);
        return;
    }
    $update = $conn->prepare("UPDATE subscription_plans SET name = ?, duration_days = ?, price = ?, max_buses = ?, max_staff = ?, max_bookings_month = ? WHERE id = ? AND deletestatus = 'N'");
    $update->bind_param("sidiiii", $name, $duration, $price, $maxBuses, $maxStaff, $maxBookings, $planId);
    if (!$update->execute()) {
        $update->close();
        $conn->rollback();
        echo json_encode(["Message" => "Could not update plan", "Success" => 0]);
        return;
    }
    $update->close();
    $clear = $conn->prepare("DELETE FROM plan_features WHERE plan_id = ?");
    $clear->bind_param("i", $planId);
    $clear->execute();
    $clear->close();
} else {
    $insert = $conn->prepare("INSERT INTO subscription_plans (name, duration_days, price, max_buses, max_staff, max_bookings_month, activestatus, deletestatus) VALUES (?, ?, ?, ?, ?, ?, 'Y', 'N')");
    $insert->bind_param("sidiii", $name, $duration, $price, $maxBuses, $maxStaff, $maxBookings);
    if (!$insert->execute()) {
        $insert->close();
        $conn->rollback();
        echo json_encode(["Message" => "Could not create plan", "Success" => 0]);
        return;
    }
    $planId = (int)$conn->insert_id;
    $insert->close();
}

$featureStmt = $conn->prepare("INSERT INTO plan_features (plan_id, feature_code) VALUES (?, ?)");
foreach ($features as $feature) {
    $featureStmt->bind_param("is", $planId, $feature);
    $featureStmt->execute();
}
$featureStmt->close();
$conn->commit();

echo json_encode(["Message" => "Plan saved", "Success" => 1, "PlanID" => $planId]);
?>
if (auth_has_column($conn, 'subscription_plans', 'license_type')) {
    $licenseType = ($body['license_type'] ?? '') === 'lifetime' ? 'lifetime' : 'term';
    $hostingFee = (float)($body['hosting_fee'] ?? 5000);
    $hostingMonths = (int)($body['hosting_months'] ?? 12);
    if ($hostingMonths <= 0) {
        $hostingMonths = 12;
    }
    $whatsappAllowance = max(0, (int)($body['whatsapp_messages_month'] ?? 0));
    $extra = $conn->prepare("UPDATE subscription_plans SET license_type = ?, hosting_fee = ?, hosting_months = ?, whatsapp_messages_month = ? WHERE id = ?");
    $extra->bind_param("sdiii", $licenseType, $hostingFee, $hostingMonths, $whatsappAllowance, $planId);
    $extra->execute();
    $extra->close();
}
