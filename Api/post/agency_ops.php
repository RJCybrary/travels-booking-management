<?php

function agency_body() {
    $body = json_decode(file_get_contents('php://input'), true);
    return is_array($body) ? $body : $_POST;
}

function agency_rows($conn, $sql, $types, $params) {
    $stmt = $conn->prepare($sql);
    if ($types !== '') {
        $stmt->bind_param($types, ...$params);
    }
    $stmt->execute();
    $result = $stmt->get_result();
    $rows = [];
    while ($row = $result->fetch_assoc()) {
        $rows[] = $row;
    }
    $stmt->close();
    return $rows;
}

$menuName = $menu ?? '';
$body = agency_body();
$ownerId = auth_read_owner_id();
$userId = (int)auth_user()['userid'];

if ($menuName === 'hostingrenew') {
    $subscriptionId = (int)($body['subscription_id'] ?? 0);
    $newEnd = auth_renew_hosting($conn, $subscriptionId, $userId);
    if (!$newEnd) {
        echo json_encode(["Message" => "Could not renew hosting", "Success" => 0]);
        return;
    }
    echo json_encode(["Message" => "Hosting renewed until " . $newEnd, "Success" => 1, "hosting_ends_at" => $newEnd]);
    return;
}

if ($menuName === 'appsettings') {
    agency_require_table($conn, 'app_settings');
    if ($_SERVER['REQUEST_METHOD'] === 'GET') {
        $grace = (string)auth_setting($conn, 'hosting_grace_days', '15');
        $phone = (string)auth_setting($conn, 'whatsapp_phone_id', '');
        $tokenSet = (string)auth_setting($conn, 'whatsapp_token', '') !== '';
        echo json_encode(["Response" => ["Message" => "Settings", "Success" => 1, "hosting_grace_days" => $grace, "whatsapp_phone_id" => $phone, "whatsapp_connected" => $tokenSet]]);
        return;
    }
    $grace = (int)($body['hosting_grace_days'] ?? 15);
    if ($grace < 0) {
        $grace = 0;
    }
    if ($grace > 90) {
        $grace = 90;
    }
    $phone = trim($body['whatsapp_phone_id'] ?? '');
    $token = trim($body['whatsapp_token'] ?? '');
    $save = $conn->prepare("INSERT INTO app_settings (setting_key, setting_value) VALUES (?, ?) ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value)");
    $graceKey = 'hosting_grace_days';
    $graceValue = (string)$grace;
    $save->bind_param("ss", $graceKey, $graceValue);
    $save->execute();
    $phoneKey = 'whatsapp_phone_id';
    $save->bind_param("ss", $phoneKey, $phone);
    $save->execute();
    if ($token !== '') {
        $tokenKey = 'whatsapp_token';
        $save->bind_param("ss", $tokenKey, $token);
        $save->execute();
    }
    $save->close();
    echo json_encode(["Message" => "Settings saved", "Success" => 1]);
    return;
}

if ($menuName === 'drivers') {
    agency_require_table($conn, 'drivers');
    if ($_SERVER['REQUEST_METHOD'] === 'POST') {
        auth_require_subscription_write($conn);
        $writeOwner = auth_write_owner_id($body['filter_owner_id'] ?? null);
        $action = $body['action'] ?? 'save';
        if ($action === 'delete') {
            $id = (int)($body['id'] ?? 0);
            $stmt = $conn->prepare("UPDATE drivers SET deletestatus = 'Y' WHERE id = ? AND owner_id = ?");
            $stmt->bind_param("ii", $id, $writeOwner);
            $stmt->execute();
            $stmt->close();
            agency_log($conn, $writeOwner, $userId, 'delete', 'driver', $id, 'Driver removed');
            echo json_encode(["Message" => "Driver removed", "Success" => 1]);
            return;
        }
        $name = trim($body['name'] ?? '');
        $mobile = trim($body['mobile'] ?? '');
        $license = trim($body['license_no'] ?? '');
        if ($name === '' || $mobile === '') {
            echo json_encode(["Message" => "Name and mobile are required", "Success" => 0]);
            return;
        }
        $stmt = $conn->prepare("INSERT INTO drivers (owner_id, name, mobile, license_no) VALUES (?, ?, ?, ?)");
        $stmt->bind_param("isss", $writeOwner, $name, $mobile, $license);
        $stmt->execute();
        $id = (int)$conn->insert_id;
        $stmt->close();
        agency_log($conn, $writeOwner, $userId, 'create', 'driver', $id, 'Driver ' . $name);
        echo json_encode(["Message" => "Driver saved", "Success" => 1, "DriverID" => $id]);
        return;
    }
    $types = '';
    $params = [];
    $sql = "SELECT id, owner_id, name, mobile, license_no FROM drivers WHERE deletestatus = 'N'" . agency_owner_clause($ownerId, $types, $params) . " ORDER BY name ASC";
    echo json_encode(["Response" => ["Message" => "Drivers", "Success" => 1, "Drivers" => agency_rows($conn, $sql, $types, $params)]]);
    return;
}

if ($menuName === 'assigndriver') {
    auth_require_subscription_write($conn);
    $bookingId = (int)($body['booking_id'] ?? 0);
    $driverId = (int)($body['driver_id'] ?? 0);
    $booking = auth_fetch_booking($conn, $bookingId, false);
    if ($driverId > 0) {
        $check = $conn->prepare("SELECT id FROM drivers WHERE id = ? AND owner_id = ? AND deletestatus = 'N' LIMIT 1");
        $driverOwner = (int)$booking['owner_id'];
        $check->bind_param("ii", $driverId, $driverOwner);
        $check->execute();
        $found = $check->get_result()->fetch_assoc();
        $check->close();
        if (!$found) {
            echo json_encode(["Message" => "Driver not found", "Success" => 0]);
            return;
        }
    }
    if (!auth_has_column($conn, 'bookingtable', 'driver_id')) {
        auth_fail('Run the lifetime plans update on the database first', 503);
    }
    $stmt = $conn->prepare("UPDATE bookingtable SET driver_id = ? WHERE id = ? AND owner_id = ?");
    $rowOwner = (int)$booking['owner_id'];
    $storeDriver = $driverId > 0 ? $driverId : null;
    $stmt->bind_param("iii", $driverId, $bookingId, $rowOwner);
    $stmt->execute();
    $stmt->close();
    agency_log($conn, $rowOwner, $userId, 'update', 'booking', $bookingId, 'Driver assigned');
    echo json_encode(["Message" => "Driver assigned", "Success" => 1]);
    return;
}

if ($menuName === 'customerhistory') {
    $customerId = (int)($_GET['customer_id'] ?? $body['customer_id'] ?? 0);
    $types = 'i';
    $params = [$customerId];
    $sql = "SELECT b.id, b.booking_id, b.from_date, b.from_address, b.to_address, b.session_time, b.status, b.asking_amount,
            IFNULL(SUM(p.payment_received), 0) AS paid
        FROM bookingtable b
        LEFT JOIN paymentdetailtable p ON p.booking_id = b.id
        WHERE b.customer_id = ? AND b.deletestatus = 'N'";
    $sql .= agency_owner_clause($ownerId, $types, $params, 'b.owner_id');
    $sql .= " GROUP BY b.id ORDER BY b.from_date DESC";
    echo json_encode(["Response" => ["Message" => "History", "Success" => 1, "Trips" => agency_rows($conn, $sql, $types, $params)]]);
    return;
}

if ($menuName === 'calendar') {
    $month = agency_month($_GET['month'] ?? '');
    $like = $month . '%';
    $types = 's';
    $params = [$like];
    $busSql = "SELECT id, bus_name, bus_number FROM busdetailstable WHERE deleteStatus = 'N'";
    $busTypes = '';
    $busParams = [];
    $busSql .= agency_owner_clause($ownerId, $busTypes, $busParams) . " ORDER BY bus_number ASC";
    $tripSql = "SELECT id, booking_id, bus_id, bus_type, from_date, session_time, from_address, to_address, status FROM bookingtable WHERE deletestatus = 'N' AND from_date LIKE ?";
    $tripSql .= agency_owner_clause($ownerId, $types, $params) . " ORDER BY from_date ASC, session_time ASC";
    echo json_encode(["Response" => [
        "Message" => "Calendar",
        "Success" => 1,
        "month" => $month,
        "Buses" => agency_rows($conn, $busSql, $busTypes, $busParams),
        "Trips" => agency_rows($conn, $tripSql, $types, $params)
    ]]);
    return;
}

if ($menuName === 'collections' || $menuName === 'reports') {
    $month = agency_month($_GET['month'] ?? '');
    $like = $month . '%';
    $types = 's';
    $params = [$like];
    $ownerSql = agency_owner_clause($ownerId, $types, $params, 'b.owner_id');
    $daily = agency_rows($conn, "SELECT p.payment_date, SUM(p.payment_received) AS total
        FROM paymentdetailtable p
        JOIN bookingtable b ON b.id = p.booking_id
        WHERE p.payment_date LIKE ? AND b.deletestatus = 'N' $ownerSql
        GROUP BY p.payment_date ORDER BY p.payment_date ASC", $types, $params);
    $types2 = 's';
    $params2 = [$like];
    $ownerSql2 = agency_owner_clause($ownerId, $types2, $params2, 'b.owner_id');
    $byBus = agency_rows($conn, "SELECT b.bus_type, SUM(p.payment_received) AS total
        FROM paymentdetailtable p
        JOIN bookingtable b ON b.id = p.booking_id
        WHERE p.payment_date LIKE ? AND b.deletestatus = 'N' $ownerSql2
        GROUP BY b.bus_type ORDER BY total DESC", $types2, $params2);
    $payload = ["Message" => "Collections", "Success" => 1, "month" => $month, "Daily" => $daily, "ByBus" => $byBus];
    if ($menuName === 'reports') {
        $types3 = 's';
        $params3 = [$like];
        $ownerSql3 = agency_owner_clause($ownerId, $types3, $params3, 'b.owner_id');
        $methods = agency_rows($conn, "SELECT p.payment_method, SUM(p.payment_received) AS total
            FROM paymentdetailtable p
            JOIN bookingtable b ON b.id = p.booking_id
            WHERE p.payment_date LIKE ? AND b.deletestatus = 'N' $ownerSql3
            GROUP BY p.payment_method", $types3, $params3);
        $types4 = 's';
        $params4 = [$like];
        $ownerSql4 = agency_owner_clause($ownerId, $types4, $params4, 'b.owner_id');
        $pendingRows = agency_rows($conn, "SELECT b.booking_id, b.asking_amount, IFNULL(SUM(p.payment_received), 0) AS paid
            FROM bookingtable b
            LEFT JOIN paymentdetailtable p ON p.booking_id = b.id
            WHERE b.deletestatus = 'N' AND b.from_date LIKE ? $ownerSql4
            GROUP BY b.id", $types4, $params4);
        $pending = 0;
        foreach ($pendingRows as $row) {
            $gap = (float)$row['asking_amount'] - (float)$row['paid'];
            if ($gap > 0) {
                $pending += $gap;
            }
        }
        $payload['ByMethod'] = $methods;
        $payload['pending'] = $pending;
    }
    echo json_encode(["Response" => $payload]);
    return;
}

if ($menuName === 'search') {
    $from = trim($_GET['from'] ?? '');
    $to = trim($_GET['to'] ?? '');
    $status = trim($_GET['status'] ?? '');
    $busId = (int)($_GET['bus_id'] ?? 0);
    $driverId = (int)($_GET['driver_id'] ?? 0);
    $customer = trim($_GET['customer'] ?? '');
    $sql = "SELECT b.id, b.booking_id, b.from_date, b.session_time, b.from_address, b.to_address, b.status, b.bus_type, c.name AS customer_name, c.mobile_number
        FROM bookingtable b
        JOIN customertable c ON c.id = b.customer_id
        WHERE b.deletestatus = 'N'";
    $types = '';
    $params = [];
    $sql .= agency_owner_clause($ownerId, $types, $params, 'b.owner_id');
    if ($from !== '') {
        $sql .= " AND b.from_date >= ?";
        $types .= 's';
        $params[] = $from;
    }
    if ($to !== '') {
        $sql .= " AND b.from_date <= ?";
        $types .= 's';
        $params[] = $to;
    }
    if (in_array($status, ['Pending', 'Confirmed', 'Completed', 'Cancelled', 'Rejected'], true)) {
        $sql .= " AND b.status = ?";
        $types .= 's';
        $params[] = $status;
    }
    if ($busId > 0 && auth_has_column($conn, 'bookingtable', 'bus_id')) {
        $sql .= " AND b.bus_id = ?";
        $types .= 'i';
        $params[] = $busId;
    }
    if ($driverId > 0 && auth_has_column($conn, 'bookingtable', 'driver_id')) {
        $sql .= " AND b.driver_id = ?";
        $types .= 'i';
        $params[] = $driverId;
    }
    if ($customer !== '') {
        $sql .= " AND (c.name LIKE ? OR c.mobile_number LIKE ?)";
        $types .= 'ss';
        $like = '%' . $customer . '%';
        $params[] = $like;
        $params[] = $like;
    }
    $sql .= " ORDER BY b.from_date DESC LIMIT 200";
    echo json_encode(["Response" => ["Message" => "Search", "Success" => 1, "Trips" => agency_rows($conn, $sql, $types, $params)]]);
    return;
}

if ($menuName === 'exportdata') {
    $month = agency_month($_GET['month'] ?? '');
    $like = $month . '%';
    $types = 's';
    $params = [$like];
    $sql = "SELECT b.booking_id, b.from_date, b.session_time, b.from_address, b.to_address, b.status, b.bus_type, b.asking_amount, c.name, c.mobile_number, IFNULL(SUM(p.payment_received), 0) AS paid
        FROM bookingtable b
        JOIN customertable c ON c.id = b.customer_id
        LEFT JOIN paymentdetailtable p ON p.booking_id = b.id
        WHERE b.deletestatus = 'N' AND b.from_date LIKE ?";
    $sql .= agency_owner_clause($ownerId, $types, $params, 'b.owner_id');
    $sql .= " GROUP BY b.id ORDER BY b.from_date ASC";
    $rows = agency_rows($conn, $sql, $types, $params);
    header('Content-Type: text/csv; charset=utf-8');
    header('Content-Disposition: attachment; filename="trips-' . $month . '.csv"');
    $out = fopen('php://output', 'w');
    fputcsv($out, ['Trip', 'Date', 'Time', 'From', 'To', 'Status', 'Bus', 'Customer', 'Mobile', 'Fare', 'Paid']);
    foreach ($rows as $row) {
        fputcsv($out, [$row['booking_id'], $row['from_date'], $row['session_time'], $row['from_address'], $row['to_address'], $row['status'], $row['bus_type'], $row['name'], $row['mobile_number'], $row['asking_amount'], $row['paid']]);
    }
    fclose($out);
    return;
}

if ($menuName === 'reportprint') {
    $month = agency_month($_GET['month'] ?? '');
    $like = $month . '%';
    $types = 's';
    $params = [$like];
    $sql = "SELECT b.booking_id, b.from_date, b.from_address, b.to_address, b.status, b.asking_amount, c.name
        FROM bookingtable b
        JOIN customertable c ON c.id = b.customer_id
        WHERE b.deletestatus = 'N' AND b.from_date LIKE ?";
    $sql .= agency_owner_clause($ownerId, $types, $params, 'b.owner_id');
    $sql .= " ORDER BY b.from_date ASC";
    $rows = agency_rows($conn, $sql, $types, $params);
    header('Content-Type: text/html; charset=utf-8');
    echo '<!DOCTYPE html><html><head><meta charset="utf-8"><title>TWU TravelDesk ' . htmlspecialchars($month) . '</title>';
    echo '<style>body{font-family:sans-serif;padding:24px}table{border-collapse:collapse;width:100%}td,th{border:1px solid #ccc;padding:6px;text-align:left}button{margin-bottom:12px}</style></head><body>';
    echo '<button onclick="print()">Print or save PDF</button><h1>TWU TravelDesk</h1><p>Trips for ' . htmlspecialchars($month) . '</p><table><tr><th>Trip</th><th>Date</th><th>Customer</th><th>Route</th><th>Status</th><th>Fare</th></tr>';
    foreach ($rows as $row) {
        echo '<tr><td>' . htmlspecialchars($row['booking_id']) . '</td><td>' . htmlspecialchars($row['from_date']) . '</td><td>' . htmlspecialchars($row['name']) . '</td><td>' . htmlspecialchars($row['from_address'] . ' to ' . $row['to_address']) . '</td><td>' . htmlspecialchars($row['status']) . '</td><td>' . htmlspecialchars($row['asking_amount']) . '</td></tr>';
    }
    echo '</table></body></html>';
    return;
}

if ($menuName === 'activity') {
    agency_require_table($conn, 'activity_log');
    $types = '';
    $params = [];
    $sql = "SELECT action, entity, entity_id, summary, created_at FROM activity_log WHERE 1=1" . agency_owner_clause($ownerId, $types, $params) . " ORDER BY id DESC LIMIT 200";
    echo json_encode(["Response" => ["Message" => "Activity", "Success" => 1, "Activity" => agency_rows($conn, $sql, $types, $params)]]);
    return;
}

if ($menuName === 'analytics' || $menuName === 'profit') {
    $month = agency_month($_GET['month'] ?? '');
    $like = $month . '%';
    $types = 's';
    $params = [$like];
    $ownerSql = agency_owner_clause($ownerId, $types, $params, 'b.owner_id');
    $tripRows = agency_rows($conn, "SELECT COUNT(*) AS trips, IFNULL(SUM(b.asking_amount), 0) AS fare
        FROM bookingtable b WHERE b.deletestatus = 'N' AND b.from_date LIKE ? $ownerSql", $types, $params);
    $typesP = 's';
    $paramsP = [$like];
    $ownerP = agency_owner_clause($ownerId, $typesP, $paramsP, 'b.owner_id');
    $payRows = agency_rows($conn, "SELECT IFNULL(SUM(p.payment_received), 0) AS collected
        FROM paymentdetailtable p JOIN bookingtable b ON b.id = p.booking_id
        WHERE b.deletestatus = 'N' AND p.payment_date LIKE ? $ownerP", $typesP, $paramsP);
    $expenseTotal = 0;
    if (auth_table_exists($conn, 'expenses')) {
        $typesE = 's';
        $paramsE = [$like];
        $ownerE = agency_owner_clause($ownerId, $typesE, $paramsE);
        $expRows = agency_rows($conn, "SELECT IFNULL(SUM(amount), 0) AS total FROM expenses WHERE deletestatus = 'N' AND expense_date LIKE ? $ownerE", $typesE, $paramsE);
        $expenseTotal = (float)($expRows[0]['total'] ?? 0);
    }
    $trips = (int)($tripRows[0]['trips'] ?? 0);
    $fare = (float)($tripRows[0]['fare'] ?? 0);
    $collected = (float)($payRows[0]['collected'] ?? 0);
    $outstanding = max(0, $fare - $collected);
    echo json_encode(["Response" => [
        "Message" => "Analytics",
        "Success" => 1,
        "month" => $month,
        "trips" => $trips,
        "collected" => $collected,
        "outstanding" => $outstanding,
        "expenses" => $expenseTotal,
        "profit" => $collected - $expenseTotal
    ]]);
    return;
}

if ($menuName === 'maintenance') {
    agency_require_table($conn, 'vehicle_records');
    if ($_SERVER['REQUEST_METHOD'] === 'POST') {
        auth_require_subscription_write($conn);
        $writeOwner = auth_write_owner_id($body['filter_owner_id'] ?? null);
        $busId = (int)($body['bus_id'] ?? 0);
        $type = $body['record_type'] ?? 'service';
        if (!in_array($type, ['service', 'insurance', 'document'], true)) {
            $type = 'service';
        }
        $title = trim($body['title'] ?? '');
        $due = trim($body['due_date'] ?? '');
        $amount = (float)($body['amount'] ?? 0);
        $note = trim($body['note'] ?? '');
        if ($busId <= 0 || $title === '') {
            echo json_encode(["Message" => "Bus and title are required", "Success" => 0]);
            return;
        }
        $bus = $conn->prepare("SELECT id FROM busdetailstable WHERE id = ? AND owner_id = ? AND deleteStatus = 'N' LIMIT 1");
        $bus->bind_param("ii", $busId, $writeOwner);
        $bus->execute();
        if (!$bus->get_result()->fetch_assoc()) {
            $bus->close();
            echo json_encode(["Message" => "Bus not found", "Success" => 0]);
            return;
        }
        $bus->close();
        if ($due === '') {
            $due = date('Y-m-d');
        }
        $stmt = $conn->prepare("INSERT INTO vehicle_records (owner_id, bus_id, record_type, title, due_date, amount, note) VALUES (?, ?, ?, ?, ?, ?, ?)");
        $stmt->bind_param("iisssds", $writeOwner, $busId, $type, $title, $due, $amount, $note);
        $stmt->execute();
        $id = (int)$conn->insert_id;
        $stmt->close();
        agency_log($conn, $writeOwner, $userId, 'create', 'maintenance', $id, $title);
        echo json_encode(["Message" => "Record saved", "Success" => 1]);
        return;
    }
    $types = '';
    $params = [];
    $sql = "SELECT v.id, v.bus_id, v.record_type, v.title, v.due_date, v.amount, v.note, b.bus_number
        FROM vehicle_records v
        JOIN busdetailstable b ON b.id = v.bus_id
        WHERE v.deletestatus = 'N'" . agency_owner_clause($ownerId, $types, $params, 'v.owner_id') . " ORDER BY v.due_date ASC";
    echo json_encode(["Response" => ["Message" => "Maintenance", "Success" => 1, "Records" => agency_rows($conn, $sql, $types, $params)]]);
    return;
}

if ($menuName === 'expenses') {
    agency_require_table($conn, 'expenses');
    if ($_SERVER['REQUEST_METHOD'] === 'POST') {
        auth_require_subscription_write($conn);
        $writeOwner = auth_write_owner_id($body['filter_owner_id'] ?? null);
        $busId = (int)($body['bus_id'] ?? 0);
        $category = $body['category'] ?? 'fuel';
        if (!in_array($category, ['fuel', 'toll', 'other'], true)) {
            $category = 'other';
        }
        $amount = (float)($body['amount'] ?? 0);
        $date = trim($body['expense_date'] ?? '');
        $note = trim($body['note'] ?? '');
        if ($amount <= 0 || $date === '') {
            echo json_encode(["Message" => "Amount and date are required", "Success" => 0]);
            return;
        }
        $stmt = $conn->prepare("INSERT INTO expenses (owner_id, bus_id, category, amount, expense_date, note, added_by) VALUES (?, ?, ?, ?, ?, ?, ?)");
        $stmt->bind_param("iisdssi", $writeOwner, $busId, $category, $amount, $date, $note, $userId);
        $stmt->execute();
        $id = (int)$conn->insert_id;
        $stmt->close();
        agency_log($conn, $writeOwner, $userId, 'create', 'expense', $id, $category . ' ' . $amount);
        echo json_encode(["Message" => "Expense saved", "Success" => 1]);
        return;
    }
    $month = trim($_GET['month'] ?? '');
    $types = '';
    $params = [];
    $sql = "SELECT id, bus_id, category, amount, expense_date, note FROM expenses WHERE deletestatus = 'N'";
    $sql .= agency_owner_clause($ownerId, $types, $params);
    if (preg_match('/^\d{4}-\d{2}$/', $month)) {
        $sql .= " AND expense_date LIKE ?";
        $types .= 's';
        $params[] = $month . '%';
    }
    $sql .= " ORDER BY expense_date DESC LIMIT 200";
    echo json_encode(["Response" => ["Message" => "Expenses", "Success" => 1, "Expenses" => agency_rows($conn, $sql, $types, $params)]]);
    return;
}

if ($menuName === 'whatsapp') {
    agency_require_table($conn, 'whatsapp_outbox');
    $subscription = auth_user()['subscription'] ?? null;
    $allowance = (int)($subscription['whatsapp_messages_month'] ?? 0);
    $connected = (string)auth_setting($conn, 'whatsapp_token', '') !== '' && (string)auth_setting($conn, 'whatsapp_phone_id', '') !== '';
    if ($_SERVER['REQUEST_METHOD'] === 'POST') {
        auth_require_subscription_write($conn);
        if (!$connected) {
            echo json_encode(["Message" => "WhatsApp is not connected", "Success" => 0]);
            return;
        }
        if ($allowance <= 0) {
            echo json_encode(["Message" => "WhatsApp is not included on this plan", "Success" => 0]);
            return;
        }
        $writeOwner = auth_write_owner_id($body['filter_owner_id'] ?? null);
        $monthLike = date('Y-m') . '%';
        $countStmt = $conn->prepare("SELECT COUNT(*) AS total FROM whatsapp_outbox WHERE owner_id = ? AND created_at LIKE ? AND status IN ('queued', 'sent')");
        $countStmt->bind_param("is", $writeOwner, $monthLike);
        $countStmt->execute();
        $used = (int)$countStmt->get_result()->fetch_assoc()['total'];
        $countStmt->close();
        if ($used >= $allowance) {
            echo json_encode(["Message" => "WhatsApp message allowance is used", "Success" => 0]);
            return;
        }
        $mobile = trim($body['mobile'] ?? '');
        $message = trim($body['message'] ?? '');
        $bookingCode = trim($body['booking_id'] ?? '');
        if ($mobile === '' || $message === '') {
            echo json_encode(["Message" => "Mobile and message are required", "Success" => 0]);
            return;
        }
        $stmt = $conn->prepare("INSERT INTO whatsapp_outbox (owner_id, booking_id, mobile, message, status) VALUES (?, ?, ?, ?, 'queued')");
        $stmt->bind_param("isss", $writeOwner, $bookingCode, $mobile, $message);
        $stmt->execute();
        $stmt->close();
        echo json_encode(["Message" => "Message queued", "Success" => 1]);
        return;
    }
    $types = '';
    $params = [];
    $sql = "SELECT booking_id, mobile, message, status, created_at FROM whatsapp_outbox WHERE 1=1" . agency_owner_clause($ownerId, $types, $params) . " ORDER BY id DESC LIMIT 50";
    echo json_encode(["Response" => [
        "Message" => $connected ? "WhatsApp" : "WhatsApp is not connected",
        "Success" => 1,
        "connected" => $connected,
        "allowance" => $allowance,
        "Outbox" => auth_table_exists($conn, 'whatsapp_outbox') ? agency_rows($conn, $sql, $types, $params) : []
    ]]);
    return;
}

if ($menuName === 'backup') {
    $writeOwner = auth_write_owner_id($_GET['filter_owner_id'] ?? null);
    $bookings = agency_rows($conn, "SELECT booking_id, from_date, from_address, to_address, status, asking_amount, bus_type FROM bookingtable WHERE deletestatus = 'N' AND owner_id = ?", 'i', [$writeOwner]);
    $payments = agency_rows($conn, "SELECT p.payment_received, p.payment_method, p.payment_date, b.booking_id FROM paymentdetailtable p JOIN bookingtable b ON b.id = p.booking_id WHERE b.owner_id = ?", 'i', [$writeOwner]);
    $customers = agency_rows($conn, "SELECT name, mobile_number, address FROM customertable WHERE owner_id = ?", 'i', [$writeOwner]);
    $buses = agency_rows($conn, "SELECT bus_name, bus_number, bustype, buscapacity FROM busdetailstable WHERE deleteStatus = 'N' AND owner_id = ?", 'i', [$writeOwner]);
    $expenses = auth_table_exists($conn, 'expenses')
        ? agency_rows($conn, "SELECT category, amount, expense_date, note FROM expenses WHERE deletestatus = 'N' AND owner_id = ?", 'i', [$writeOwner])
        : [];
    header('Content-Type: application/json');
    header('Content-Disposition: attachment; filename="agency-' . $writeOwner . '-export.json"');
    echo json_encode([
        "agency_id" => $writeOwner,
        "exported_at" => date('c'),
        "note" => "This is this agency's data. Server backup stays with the hosting renewal.",
        "bookings" => $bookings,
        "payments" => $payments,
        "customers" => $customers,
        "buses" => $buses,
        "expenses" => $expenses
    ]);
    return;
}

echo json_encode(["Message" => "Invalid request!", "Success" => 0]);
