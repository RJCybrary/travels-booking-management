# Existing Features

What the current Android app, PHP API, and Angular admin portal actually do. A feature is listed as working only when both a client screen and a PHP endpoint implement it.

## Android navigation

Launcher: `LoginActivity` → `HomeActivity`.

| Drawer item | Screen | Status |
| --- | --- | --- |
| Home | `HomeFragment` | Working |
| New Booking | `NewAppointmentFragment` | Working |
| Add New Bus | `BusEntryFragment` | Working |
| Add New User | `UserregsitrationFragment` | Working |
| Logout | Clears local session, returns to login | Local only |
| Calendar | `CalHomeFragment` | Built, not linked in the menu |

Tapping a booking opens `BookingDetailsFragment`. Edit from details opens `NewAppointmentFragment` with the numeric booking row id.

## Feature matrix

| Feature | Android | Admin portal | API |
| --- | --- | --- | --- |
| Staff login (mobile or email + password) | Yes | Yes | `?api=login` |
| Logout | Local SharedPreferences | Local localStorage | No server logout |
| Booking list by status | Pending, Confirmed, Other | Same tabs plus search | `?api=latestbooking` |
| Create booking | Yes | Yes | `?api=newbooking` |
| Edit booking | Yes | Yes | `?api=updatebooking` |
| Booking details | Yes | Yes | `?api=getdetailsbyid` |
| Change status | Yes | Yes | `?api=updateStatus` |
| Soft-delete booking | Yes | Yes | `?api=deletebooking` |
| Add payment (new row) | Yes | Yes | `?api=updatepayment` |
| Payment history and balance | Yes | Yes | Returned with details |
| Bus list / add / soft-delete | Yes | Yes | `getbuslist`, `addbus`, `deletebus` |
| Staff list / add / soft-delete | Yes | Yes | `getuserlist`, `register`, `deleteuser` |
| Monthly bookings grouped by bus | Share sheet from Home | On-screen list | `?api=sharemonthdata` |
| Share booking text | Share sheet on details | No | Client-side text only |
| Per-bus booking list | Adapter exists (`latestbookingnew`) | No | `?api=latestbookingnew` |
| Owner-separated data | No | No | No `owner_id` |
| Drivers | No | No | No table usage |
| Customer directory | Created only inside booking | Same | `customertable` via booking |
| Dashboard totals and charts | No | Counts of the current tab only | No summary endpoint |
| Reports, Excel, PDF | No | Monthly list only | No |
| Profile / settings | Drawer shows name and staff type | Sidebar shows name and type | No profile API |
| Dark theme | No | No | — |
| Double-booking prevention | No | No | No |
| Server-side auth on data APIs | No | Guard is local only | Login session is never read again |

## Booking fields the form actually sends

| Form field | JSON key | Stored as |
| --- | --- | --- |
| Customer name | `customer_name` | `customertable.name` |
| Mobile | `mobile` | `customertable.mobile_number` (match key) |
| Address | `address` | `customertable.address` |
| Journey date | `from_date` | `bookingtable.from_date` |
| Time | `session` | `bookingtable.session_time` |
| From city | `from_city` | `bookingtable.from_address` |
| To city | `to_city` | `bookingtable.to_address` |
| Bus (number plus type text) | `bus_type` | `bookingtable.bus_type` (not a bus id) |
| Kilometers | `kilometer` | `bookingtable.total_running_distance` |
| Total amount | `total_amount` | `bookingtable.asking_amount` |
| Advance | `advance_amount` | `paymentdetailtable.payment_received` |
| Payment mode | `selected_payment_method` | `paymentdetailtable.payment_method` (`Cash` or `Online`) |
| Remarks | `notes` | `bookingtable.other_remark` |
| Logged-in user id | `booked_by` | `bookingtable.booked_by` |
| Edit only, numeric row id | `bookingNumber` | `WHERE bookingtable.id = ?` |

Running type is not chosen in the UI. The API writes `running_type = 3`.

Booking status values used by both clients: Pending, Confirmed, Completed, Cancelled, Rejected.

Bus types used by both clients: Sleeper AC, Sleeper Non-AC, Seater AC, Seater Non-AC.

## Booking list behavior

`get_latest_booking.php`:

- Sets past `Confirmed` rows to `Completed` before selecting.
- Hides rows with `active_status != 'Y'` or `deletestatus != 'N'`.
- `Pending` or `Confirmed`: only rows with `from_date >= today` and that status.
- `Other`: status not in Pending or Confirmed, including past dates.
- Ordered by date, then session time.
- Bus number is the first word of `bus_type`, left-joined to `busdetailstable`.

The Android home screen does not show collection totals, pending money, or free buses. It shows three status tabs and a list.

## Payments

On create, one payment row is inserted for the advance, using the new booking's numeric id.

On the details screen, balance is computed on the device and in the Angular page:

`balance = asking_amount - sum(payment_received)`

"Add payment" calls `updatepayment`, which inserts another row. That path keeps history.

Saving an edit calls `updatebooking`, which updates every payment row for that booking to the advance amount typed in the form and sets `payment_date` to now. That path does not keep history.

There is no payment date picker, transaction reference, or remarks field. The table stores amount, method, and `NOW()`.

## Buses

Add requires name, registration number, type, capacity, and `added_by` (the logged-in user id). List returns every active, not-deleted bus to every user. Delete sets `deleteStatus = Y`. There is no separate activate/deactivate control beyond that flag, and no edit-bus endpoint.

## Staff users

Register requires name, mobile, gender, and `createdby`. Email is optional. The server sets `stafftype_id = 63`, `password = md5(mobile)`, `activestatus = Y`.

The user list returns every active user except mobiles `8839810283` and `8719952417`, including password hashes, because the query is `SELECT *`.

## WhatsApp sharing

This is a share sheet (`ACTION_SEND`, `text/plain`), not a WhatsApp API send.

Booking text (details screen), one field per line, with WhatsApp bold markers:

- date
- bus type
- route
- kilometers
- `total - paid = balance`
- customer name
- contact (label is misspelled "Conatct")
- remark
- time
- booked by

Monthly text (home screen): grouped by bus number, each trip as `dd.MM.yy *from* - *to*` plus `(AC)` when the bus type text contains `ac` and not `non-ac`.

There is no driver-trip share and no payment-only share.

## Admin portal routes

| Route | Page |
| --- | --- |
| `/login` | Login |
| `/app/home` | Booking list |
| `/app/bookings/new` | Create booking |
| `/app/bookings/:id` | Details, status, payments, delete |
| `/app/bookings/:id/edit` | Edit (`:id` is the numeric row id) |
| `/app/buses` | Bus list and add |
| `/app/users` | Staff list and add |
| `/app/monthly` | Month and status filter, grouped by bus |

## Explicitly not implemented

- Multi-owner login and data isolation
- Driver records and trip assignment
- Customer list, search, and history screens
- Transaction reference and payment remarks
- Overlap detection for the same bus
- Reports (daily, bus-wise collection, cash vs online, pending) and file export
- Charts
- Profile editing and password change
- Secure token storage
- Node.js service
