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
