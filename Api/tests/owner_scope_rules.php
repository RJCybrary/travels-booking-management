<?php
// Exercises owner scope without a database. Identity comes from the token user, not the request.
include __DIR__ . '/../include/auth.php';

function expect($label, $actual, $expected) {
    if ($actual !== $expected) {
        fwrite(STDERR, $label . " expected " . var_export($expected, true) . " got " . var_export($actual, true) . PHP_EOL);
        exit(1);
    }
    echo $label . " ok\n";
}

$open = auth_access_from_row(['status' => 'active', 'license_type' => 'lifetime', 'ends_at' => '2020-01-01', 'hosting_ends_at' => '2027-01-01'], '2026-12-13', 15);
expect('lifetime license stays open after the old end date', $open['writes_allowed'], true);
expect('lifetime license is not expired', $open['effective_status'], 'active');
$grace = auth_access_from_row(['status' => 'active', 'license_type' => 'lifetime', 'ends_at' => '2026-12-01', 'hosting_ends_at' => '2026-12-01'], '2026-12-10', 15);
expect('hosting grace still allows writes', $grace['writes_allowed'], true);
expect('hosting grace is marked', $grace['hosting_status'], 'grace');
$due = auth_access_from_row(['status' => 'active', 'license_type' => 'lifetime', 'ends_at' => '2026-01-01', 'hosting_ends_at' => '2026-01-01'], '2026-02-01', 15);
expect('hosting due blocks writes', $due['writes_allowed'], false);
expect('hosting due still keeps the license active', $due['effective_status'], 'active');
$term = auth_access_from_row(['status' => 'active', 'license_type' => 'term', 'ends_at' => '2020-01-01'], '2026-12-13', 15);
expect('term plan still expires on its end date', $term['effective_status'], 'expired');

$legacy = md5('Twu-test');
expect('legacy password matches', auth_password_matches('Twu-test', $legacy), true);
expect('legacy password rejects a wrong value', auth_password_matches('nope', $legacy), false);
$modern = password_hash('Twu-test', PASSWORD_DEFAULT);
expect('stored password matches', auth_password_matches('Twu-test', $modern), true);
expect('stored password rejects a wrong value', auth_password_matches('nope', $modern), false);

$_GET = [];
$_POST = ['filter_owner_id' => '2'];
$GLOBALS['AUTH'] = [
    'role' => 'owner',
    'owner_id' => 1,
    'userid' => 10
];
expect('owner read ignores client owner id', auth_read_owner_id(), 1);
expect('owner write ignores client owner id', auth_write_owner_id(2), 1);

$_POST = [];
$GLOBALS['AUTH']['role'] = 'staff';
expect('staff read stays on token owner', auth_read_owner_id(), 1);

$GLOBALS['AUTH']['role'] = 'superadmin';
$GLOBALS['AUTH']['owner_id'] = null;
expect('superadmin read is all owners when no filter', auth_read_owner_id(), null);
$_GET['filter_owner_id'] = '2';
expect('superadmin read can filter one owner', auth_read_owner_id(), 2);
expect('superadmin write uses selected owner', auth_write_owner_id(null), 2);

$row = auth_assert_owner_row(['id' => 9, 'owner_id' => 2]);
expect('superadmin can open any owner row', (int)$row['id'], 9);

$GLOBALS['AUTH']['role'] = 'owner';
$GLOBALS['AUTH']['owner_id'] = 1;
auth_assert_owner_row(['id' => 9, 'owner_id' => 2]);
fwrite(STDERR, "owner was allowed to open another owner's row\n");
exit(1);
