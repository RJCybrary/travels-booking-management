<?php
if (!isset($conn)) {
    include 'include/conn.php';
}

auth_require_superadmin();

$sql = "SELECT o.id, o.name, o.city, o.mobile, o.activestatus, o.deletestatus, o.created_at,
            (SELECT COUNT(*) FROM bookingtable b WHERE b.owner_id = o.id AND b.deletestatus = 'N') AS bookings,
            (SELECT COUNT(*) FROM busdetailstable bus WHERE bus.owner_id = o.id AND bus.deleteStatus = 'N') AS buses,
            (SELECT COUNT(*) FROM customertable c WHERE c.owner_id = o.id) AS customers,
            (SELECT COUNT(*) FROM usertable u WHERE u.owner_id = o.id AND u.deletestatus = 'N' AND u.role <> 'superadmin') AS users,
            (SELECT IFNULL(SUM(p.payment_received), 0)
                FROM paymentdetailtable p
                JOIN bookingtable b2 ON b2.id = p.booking_id
                WHERE b2.owner_id = o.id AND b2.deletestatus = 'N') AS collected,
            (SELECT IFNULL(SUM(b3.asking_amount), 0)
                FROM bookingtable b3
                WHERE b3.owner_id = o.id AND b3.deletestatus = 'N') AS billed
        FROM owners o
        WHERE o.deletestatus = 'N'
        ORDER BY o.id ASC";

$result = $conn->query($sql);
$rows = [];
$active = 0;
$expiring = 0;
$expired = 0;
$today = date('Y-m-d');
$soon = date('Y-m-d', strtotime('+7 days'));
while ($row = $result->fetch_assoc()) {
    $row['pending'] = (float)$row['billed'] - (float)$row['collected'];
    $subscription = auth_subscription_public(auth_latest_subscription($conn, (int)$row['id']));
    $row['subscription'] = $subscription;
    $status = is_array($subscription) ? ($subscription['status'] ?? 'expired') : 'expired';
    if (!$subscription) {
        $expired++;
        $rows[] = $row;
        continue;
    }
    if ($status === 'trial' || $status === 'active') {
        $active++;
        if ($subscription['ends_at'] >= $today && $subscription['ends_at'] <= $soon) {
            $expiring++;
        }
    } else {
        $expired++;
    }
    $rows[] = $row;
}

$collectedMonth = 0;
$pay = $conn->query("SELECT IFNULL(SUM(amount), 0) AS total FROM subscription_payments WHERE payment_date >= DATE_FORMAT(CURDATE(), '%Y-%m-01')");
if ($pay) {
    $collectedMonth = (float)$pay->fetch_assoc()['total'];
}

echo json_encode(["Response" => [
    "Message" => "Owner summary",
    "Success" => 1,
    "Owners" => $rows,
    "Totals" => [
        "active" => $active,
        "expiring" => $expiring,
        "expired" => $expired,
        "collected_month" => $collectedMonth
    ]
]]);
?>
