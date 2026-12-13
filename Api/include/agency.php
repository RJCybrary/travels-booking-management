<?php

function agency_log($conn, $ownerId, $userId, $action, $entity, $entityId, $summary) {
    if (!auth_table_exists($conn, 'activity_log')) {
        return;
    }
    $ownerId = (int)$ownerId;
    $userId = (int)$userId;
    $action = substr((string)$action, 0, 40);
    $entity = substr((string)$entity, 0, 40);
    $entityId = substr((string)$entityId, 0, 40);
    $summary = substr((string)$summary, 0, 255);
    $stmt = $conn->prepare("INSERT INTO activity_log (owner_id, userid, action, entity, entity_id, summary) VALUES (?, ?, ?, ?, ?, ?)");
    $stmt->bind_param("iissss", $ownerId, $userId, $action, $entity, $entityId, $summary);
    $stmt->execute();
    $stmt->close();
}

function agency_owner_clause($ownerId, &$types, &$params, $column = 'owner_id') {
    if ($ownerId === null) {
        return '';
    }
    $types .= 'i';
    $params[] = (int)$ownerId;
    return " AND $column = ? ";
}

function agency_resolve_bus_id($conn, $ownerId, $busId, $busType) {
    $busId = (int)$busId;
    if ($busId > 0 || !auth_has_column($conn, 'bookingtable', 'bus_id')) {
        return $busId;
    }
    $number = strtok(trim((string)$busType), ' ');
    if ($number === false || $number === '') {
        return 0;
    }
    $stmt = $conn->prepare("SELECT id FROM busdetailstable WHERE owner_id = ? AND bus_number = ? AND deleteStatus = 'N' LIMIT 1");
    $stmt->bind_param("is", $ownerId, $number);
    $stmt->execute();
    $row = $stmt->get_result()->fetch_assoc();
    $stmt->close();
    return $row ? (int)$row['id'] : 0;
}

function agency_bus_conflict($conn, $ownerId, $busId, $date, $session, $ignoreId = 0) {
    $busId = (int)$busId;
    if ($busId <= 0 || !auth_has_column($conn, 'bookingtable', 'bus_id')) {
        return false;
    }
    $sql = "SELECT id FROM bookingtable WHERE owner_id = ? AND bus_id = ? AND from_date = ? AND session_time = ? AND status IN ('Pending', 'Confirmed') AND deletestatus = 'N'";
    if ((int)$ignoreId > 0) {
        $sql .= " AND id <> ?";
    }
    $sql .= " LIMIT 1";
    $stmt = $conn->prepare($sql);
    $ignoreId = (int)$ignoreId;
    if ($ignoreId > 0) {
        $stmt->bind_param("iissi", $ownerId, $busId, $date, $session, $ignoreId);
    } else {
        $stmt->bind_param("iiss", $ownerId, $busId, $date, $session);
    }
    $stmt->execute();
    $row = $stmt->get_result()->fetch_assoc();
    $stmt->close();
    return (bool)$row;
}

function agency_month($value) {
    $value = trim((string)$value);
    if (!preg_match('/^\d{4}-(0[1-9]|1[0-2])$/', $value)) {
        return date('Y-m');
    }
    return $value;
}

function agency_require_table($conn, $table) {
    if (!auth_table_exists($conn, $table)) {
        auth_fail('Run the lifetime plans update on the database first', 503);
    }
}
