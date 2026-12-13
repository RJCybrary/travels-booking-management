# Satabdi Travels — Project Analysis

Analysis date: 6 Dec 2026. Source: repository `RJCybrary/travels-booking-management` at commit `483fa05` (`main`).

This document describes the code that is actually in the repository. It does not describe the target system. The live Hostinger server, Nginx/Apache vhost, and MySQL schema were not inspected from this workspace. Database shape below is inferred from the PHP queries. `Api/include/conn.php` is gitignored; only `conn.example.php` is present.

## 1. What this repository is

Sahu Shatabdi Travels is a staff operations app for bus trip bookings. Three projects share one MySQL database through one PHP front controller.

| Path | Role | Stack |
| --- | --- | --- |
| `TWU TravelDesk/` | Android staff app | Java activities/fragments, XML layouts, Volley. One unused Kotlin/Compose activity. |
| `Api/` | HTTP API | PHP, mysqli, Apache `.htaccess`. No Node.js, no ORM. |
| `Dashboard/` | Admin portal | Angular 19 standalone components. Built files are also copied to `Api/admin/`. |

Production paths recorded in the repo:

- API base used by the Android app: `https://techwithus.in/satabdi/`
- Admin portal: `http://techwithus.in/satabdi/admin/`
- Angular `base-href` and `.htaccess` rewrite base: `/satabdi/` and `/satabdi/admin/`

The requested future path `https://techwithus.in/travels-booking/` and `/travels-booking/api/` is not configured in this repository. There is no Nginx config file.

A second, unused Retrofit base URL points at `https://rjtechx.fun/satabdi/`. Live calls do not use it.

## 2. Android application

### Build

- Gradle 8.9, Android Gradle Plugin 8.7.2, Kotlin 2.0.0
- `compileSdk` / `targetSdk` 35, `minSdk` 21, Java/Kotlin 11
- `applicationId`: `project.rjcybrary.satabdi`
- `versionName` 1.0, `versionCode` 1
- ViewBinding is not enabled. Compose is enabled, but only `MainActivity.kt` uses it, and that activity is not the launcher.
- Cleartext traffic is allowed.

### Dependencies in use

| Library | How it is used |
| --- | --- |
| AppCompat, Material 1.12, ConstraintLayout | All real screens |
| Navigation Fragment/UI 2.8.4 | Declared. `navgraph.xml` only registers `HomeFragment` and is not how the app navigates. |
| Volley 1.2.1 | Every working API call |
| Retrofit 2.9, OkHttp, Gson | `Api.java` and `RetrofitClient.java` exist. Screens do not call them. |
| Glide 4.12 | Image loading leftover |
| Play Services Location 18.0.0 and 21.3.0 | Declared twice. Used by unused GPS code. |
| SweetAlert 1.6.2 (JitPack) | Declared. JitPack is not in `settings.gradle.kts`, and `FAIL_ON_PROJECT_REPOS` is on. A clean Gradle sync is likely to fail on this dependency. |

### Process entry

Launcher is `LoginActivity` (Java). After login, `HomeActivity` hosts fragments with manual `FragmentTransaction`s. Drawer items: Home, New Booking, Add New Bus, Add New User, Logout.

`MainActivity.kt` inflates `activity_enrty.xml` and reads GPS. It is exported but has no launcher intent filter. `GPSTracker.java`, `FileUtils.java`, `ImagesFile.java`, and `Api.uploadQuery` are leftovers from an older field-visit app and are not part of booking.

### Java classes that carry the product

Activities: `LoginActivity`, `HomeActivity`.

Fragments: `HomeFragment` (booking tabs, monthly WhatsApp share), `NewAppointmentFragment` (create and edit booking), `BookingDetailsFragment`, `BusEntryFragment`, `UserregsitrationFragment`. `CalHomeFragment` exists and is commented out of the drawer.

Adapters: `LatestBookingAdapter`, `LatestBookingAdapterNew`, `BusListAdapter`, `BusListAdapterHome`, `PaymentAdapter`, `NavigationAdapter`, `UserListAdapter`, `ImageFileListAdapter`, `CalendarAdapter`.

Models: `LatestBooking`, `LatestBookingResponse`, `BusList`, `PaymentDetail`, `UserInfo`.

API helpers: `SessionManager` (plain `SharedPreferences`, key `UserSession`), `MyApplication` (Volley queue), `ApiMaster` (GET helper, lightly used), `jj_utils` (date format and share intent).

### UI state

Layouts are dense XML with a gray/orange/green palette (`colors.xml`). There is no dark theme. Loading is a custom progress dialog. Errors are mostly toasts. Empty lists are not a designed state. Login requires a location permission before it calls the API, which is unrelated to booking.

Session is a user id, name, mobile, and staff type stored in SharedPreferences. There is no token. Logout clears preferences only. The server session and `login_status` are not revoked.

## 3. PHP API

`Api/index.php` is the front controller. Clients call `?api=<name>`. It includes a PHP file and does not check a session, token, or owner.

`include/function.php` is empty. `login.php` still includes it.

Shared conventions:

- Many reads wrap JSON as `{ "Response": { "Message", "Success", ... } }`.
- Creates (`newbooking`, `register`, `addbus`, `updatebooking`, `updatepayment`) return a flat object.
- Status and delete endpoints return `{ "success": true/false, "message" }` with a different key case.
- `Success` is sometimes the string `"1"` and sometimes the number `1`.
- Several writes use prepared statements. Login does not.
- CORS is `Access-Control-Allow-Origin: *`.
- No rate limit, no CSRF check, no auth middleware.

`get/getLatestData.php` and `get/getlistofbooking.php` include `../include/conn.php`. When they are pulled in by `index.php`, that relative path is wrong. They still run only because `index.php` already opened `$conn`. `get/getcustomerlist.php` is an unrelated invoice query and is not routed. The route `customerlist` includes `get/get_customer_list.php`, which is not in the repo. `post/addcustomer.php` includes `connection.php`, which is not in the repo, and is not routed.

## 4. Admin portal

Angular 19, standalone components, signals, `HttpClient`, route guards.

Screens that exist: login, booking list (home), new/edit booking, booking details with payments, buses, staff users, monthly grouped list.

Session is `localStorage` key `UserSession`. The guard only checks that a user id is stored. The API does not receive that session. Logout is local only.

Deploy script `Dashboard/scripts/deploy-admin.js` builds with `--base-href=/satabdi/admin/` and copies the flat browser output into `Api/admin/`, plus an Apache `.htaccess` for Hostinger `public_html/satabdi/admin/`.

`environment.apiBaseUrl` is `/satabdi/` in both development and production. `npm start` uses `proxy.conf.json`.

## 5. Data model as the code uses it

Confirmed from `u606446288_statabdi.sql` (6 Dec 2026). The application database name to use is `u606446288_travelsbooking`. The schema is frozen: do not add tables or columns. Full column list is in `DATABASE_DESIGN.md`.

There is no `owners` table and no `owner_id` column. Every staff user who can log in sees every bus, booking, customer, and payment. `booked_by`, `added_by`, and `createdby` are ids sent by the client and stored for display. They are not used as an authorization boundary.

A bus on a booking is not a foreign key. The client stores a display string in `bookingtable.bus_type`. List queries recover a bus number with `SUBSTRING_INDEX(bus_type, ' ', 1)` and join `busdetailstable.bus_number`. Overlap prevention does not exist.

`running_type` is hardcoded to `"3"` on create and update.

Customers are deduplicated only by mobile number at booking time.

Payments: `updatepayment` inserts a new `paymentdetailtable` row (correct history). `updatebooking` runs `UPDATE paymentdetailtable SET ... WHERE booking_id = ?`, which rewrites every payment row for that booking.

Confirmed bookings whose `from_date` is before today are flipped to `Completed` as a side effect of listing bookings.

## 6. Security findings in the current code

These are properties of the existing source, not a penetration test of the live server.

1. Login concatenates `user_name` into SQL. Passwords are `MD5`. The MD5 hash is written into `userlog` and into `$_SESSION['password']`.
2. New staff passwords are `md5(mobile)`. The mobile number is the password.
3. No endpoint except login checks identity. Any client that can reach the API can list users (the query returns `SELECT *`, including password hashes), change any booking, add payments, and soft-delete buses and users.
4. `get_user_list.php` hides two hardcoded mobile numbers. That is not access control.
5. Android stores the user id in unencrypted SharedPreferences and sends it back as `booked_by`.
6. Two base URLs exist. The live one is hardcoded in source.
7. `usesCleartextTraffic` is true.
8. Delete handlers echo database errors on some failure paths (`book_trip.php`, `register.php`, `add_bus.php`).

## 7. UI and product gaps versus the requested system

Present and wired end to end: login, booking list with Pending / Confirmed / Other, create booking, edit booking, status change, payment history on the details screen, remaining balance on the client, bus add/list/soft-delete, staff add/list/soft-delete, monthly share text, booking share text, admin portal for those same flows.

Absent: owner accounts, owner-scoped queries, drivers, driver assignment, customer management screen, dashboard totals (collection, pending amount, upcoming trips, bus availability), reports and Excel/PDF, profile/settings, dark theme, overlap checks, JWT or any server session check on data routes, Node.js API, Nginx config for `/travels-booking/`.

`CalHomeFragment` is an unfinished calendar and is not in the menu. Navigation graph and Compose `MainActivity` are not the running app.

## 8. Broken or fragile behavior

- `updatebooking` overwrites payment history.
- `deletebooking.php` references an undefined `$booking_id` in the success payload.
- `deleteUser.php` success/error text still says "Bus".
- `get_bus_list.php` calls `bind_param` when `status` is posted, but the SQL has no placeholder.
- `get_running_type.php` assumes `$conn` and is not included with a connection of its own. The running-type spinner in the Android form is commented out; create always sends running type `3`.
- Route `customerlist` points at a missing file.
- Monthly and per-bus list scripts use a fragile include path.
- Login on Android is blocked until location permission is granted.
- Gradle may not resolve SweetAlert because JitPack is missing.
- `Api.BASE_URL` and `RetrofitClient` disagree.
- Booking identity is split: status and new payments use the public code (`ST...`); details, edit, and delete use the numeric row `id`. Clients must not mix them. The current Android and Angular code does this correctly, but the API does not enforce it.

## 9. What must be preserved

Working behavior to keep while modernizing:

- Booking code format `ST` + `ymdHis` + two random digits, unique in `bookingtable.booking_id`.
- Status values: Pending, Confirmed, Completed, Cancelled, Rejected. List filter `Other` means not Pending and not Confirmed.
- Auto-complete of past Confirmed trips when the list is loaded.
- Customer match on `mobile_number`, then insert.
- Advance payment inserted as its own row at booking time.
- Additional payments inserted, not merged, via the payment endpoint.
- Balance = `asking_amount` minus sum of `payment_received`.
- Bus types: Sleeper AC, Sleeper Non-AC, Seater AC, Seater Non-AC.
- Payment modes: Cash, Online.
- WhatsApp-compatible plain text for a booking and for a month grouped by bus number. Sharing is an Android share sheet, not the WhatsApp Business API.
- Soft delete flags (`deletestatus` / `deleteStatus` = `Y`) rather than hard deletes.
- Staff type label loaded from `common_master` where `type_id = 3`.
- Existing rows in the live database. No script in this analysis should be run until `SHOW CREATE TABLE` is taken from that database.
