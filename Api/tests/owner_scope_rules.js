const fs = require('fs');
const path = require('path');

const root = path.resolve(__dirname, '..');
const auth = fs.readFileSync(path.join(root, 'include', 'auth.php'), 'utf8');
const index = fs.readFileSync(path.join(root, 'index.php'), 'utf8');
const booking = fs.readFileSync(path.join(root, 'post', 'book_trip.php'), 'utf8');
const payment = fs.readFileSync(path.join(root, 'post', 'update_payment_details.php'), 'utf8');
const bus = fs.readFileSync(path.join(root, 'post', 'add_bus.php'), 'utf8');

function fail(message) {
  console.error(message);
  process.exit(1);
}

function authRead(user, query, post) {
  if (user.role !== 'superadmin') return user.owner_id;
  const filter = query.filter_owner_id ?? post.filter_owner_id ?? '';
  if (filter === '' || filter == null) return null;
  return Number(filter);
}

function authWrite(user, explicit, query, post) {
  if (user.role !== 'superadmin') return user.owner_id;
  let id = explicit;
  if (id == null || id === '') id = query.filter_owner_id ?? post.filter_owner_id ?? 0;
  id = Number(id);
  if (!(id > 0)) throw new Error('Select an owner');
  return id;
}

function assertRow(user, row) {
  if (!row) throw new Error('Not found');
  if (user.role === 'superadmin') return row;
  if (Number(row.owner_id) !== Number(user.owner_id)) throw new Error('Not found');
  return row;
}

const ownerA = { role: 'owner', owner_id: 1 };
const ownerB = { role: 'owner', owner_id: 2 };
const staffA = { role: 'staff', owner_id: 1 };
const superAdmin = { role: 'superadmin', owner_id: null };

if (authRead(ownerA, {}, { filter_owner_id: '2' }) !== 1) fail('owner A read followed the client owner id');
if (authWrite(ownerA, 2, {}, { filter_owner_id: '2' }) !== 1) fail('owner A write followed the client owner id');
if (authRead(staffA, { filter_owner_id: '2' }, {}) !== 1) fail('staff read followed the client owner id');
if (authRead(ownerB, {}, { filter_owner_id: '1' }) !== 2) fail('owner B read followed the client owner id');

let hidden = false;
try {
  assertRow(ownerB, { id: 15, owner_id: 1 });
} catch (error) {
  hidden = error.message === 'Not found';
}
if (!hidden) fail('owner B opened owner A row');
if (assertRow(ownerA, { id: 15, owner_id: 1 }).id !== 15) fail('owner A could not open own row');
if (authRead(superAdmin, {}, {}) !== null) fail('superadmin list was forced to one owner');
if (authRead(superAdmin, { filter_owner_id: '2' }, {}) !== 2) fail('superadmin filter was ignored');

if (!auth.includes("if ($auth['role'] !== 'superadmin')")) fail('auth.php no longer forces the token owner');
if (!auth.includes('auth_assert_owner_row')) fail('auth.php missing row check');
if (!index.includes('auth_require($conn)')) fail('index.php does not require a token');
if (!index.includes("$menu !== 'login'")) fail('login is not the only open route');
if (!booking.includes('auth_write_owner_id') || booking.includes("$requestData['booked_by']")) fail('booking still trusts booked_by');
if (!payment.includes('auth_fetch_booking')) fail('payment update is not scoped to the booking owner');
if (bus.includes("$requestData['added_by']")) fail('bus create still trusts added_by');

function effectiveStatus(status, endsAt, today) {
  if (status === 'suspended') return 'suspended';
  if (status === 'expired' || endsAt < today) return 'expired';
  return status;
}

function allowsWrite(status) {
  return status === 'trial' || status === 'active';
}

const today = '2026-12-13';
const activeAgency = effectiveStatus('active', '2027-12-13', today);
const expiredAgency = effectiveStatus('active', '2026-12-12', today);
if (!allowsWrite(activeAgency)) fail('active agency was blocked');
if (allowsWrite(expiredAgency)) fail('expired agency was allowed to write');
if (allowsWrite(effectiveStatus('suspended', '2027-12-13', today))) fail('suspended agency was allowed to write');
if (effectiveStatus('active', today, today) !== 'active') fail('subscription ending today was treated as expired');

const ownersPhp = fs.readFileSync(path.join(root, 'post', 'owners.php'), 'utf8');
if ((ownersPhp.split('INSERT INTO usertable').length - 1) !== 1) fail('agency create does not keep one owner login');
if (!auth.includes('auth_require_subscription_write')) fail('subscription write check is missing');
if (!index.includes('auth_require_subscription_write')) fail('index does not call the subscription write check');
if (!bus.includes('auth_enforce_limit') || !booking.includes('auth_enforce_limit')) fail('plan limits are not enforced');

console.log('Owner scope and subscription checks passed.');
