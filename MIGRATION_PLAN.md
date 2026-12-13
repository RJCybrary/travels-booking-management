# Migration Plan

Phase 1 is this document set. No application code was changed for the analysis.

The running product is a Java XML Android app, a PHP API on Hostinger at `/satabdi/`, an Angular 19 admin portal at `/satabdi/admin/`, and a MySQL database whose DDL is not in the repo. The target is Kotlin on Android, one Node.js API, owner-scoped data, and an admin portal on `https://techwithus.in/travels-booking/`. Replacing all three clients and the database in one pass would drop the booking, payment, and share behavior that already works.

## Decisions

1. **Android UI toolkit: ViewBinding on the existing XML, not a Compose rewrite.** Compose is on the classpath only because the unused `MainActivity.kt` template enabled it. Every real screen is a fragment layout. New screens can be Compose later, after the Java screens are converted and still talk to the API.
2. **Keep Volley calls working until each screen has a Kotlin repository.** The Retrofit interface in `Api.java` does not match the live PHP routes and points at a different host. Do not switch the app to that interface as-is.
3. **One API contract for Android and the admin portal.** Do not add a second database or a mobile-only business layer.
4. **Add Node.js beside PHP, then cut over.** The PHP files stay until the Node routes return the same success behavior for the flows in `EXISTING_FEATURES.md`. New owner, driver, and report routes can be Node-only.
5. **Do not change the MySQL schema.** The running database is the 6 Dec 2026 dump (`u606446288_statabdi` structure, application database name `u606446288_travelsbooking`). Keep `bookingtable`, `paymentdetailtable`, `customertable`, `busdetailstable`, `usertable`, `common_master`, `runningtypetable`, and `userlog` as they are. Do not add `owners`, `owner_id`, or driver tables until that is explicitly requested. Owner-wide isolation from the original brief cannot be enforced without those columns, so it is deferred.
6. **Authorization is server-side.** The apps may display the owner name. They must not be able to choose another owner's id. The Node API derives the owner from the verified token.
7. **Deployment paths are fixed.** Admin portal: `https://techwithus.in/travels-booking/admin/`. API: `https://techwithus.in/travels-booking/api/`. Android `BASE_URL` and the Angular `apiBaseUrl` use that API path. Hostinger folders are `public_html/travels-booking/admin/` and `public_html/travels-booking/api/`.

## Phase 2 — Kotlin migration and UI

Order, one screen at a time, each still calling the current PHP API:

1. Fix the Gradle sync blocker: add JitPack or remove the unused SweetAlert dependency. Remove the duplicate Play Services Location line. Enable ViewBinding. Leave `minSdk` 21 until location and storage permissions are cleaned up; target remains 35.
2. Replace `SessionManager` with a single session store. Stay on DataStore only after login still round-trips. Do not invent a token the PHP API does not issue. Logout stays local until the Node API exists.
3. Add one Retrofit service whose paths are the current `?api=` routes and whose base URL is `https://techwithus.in/satabdi/`. Delete the `rjtechx.fun` client when nothing references it.
4. Convert in this order: `LoginActivity`, `HomeActivity` plus drawer, `HomeFragment`, `BookingDetailsFragment`, `NewAppointmentFragment`, `BusEntryFragment`, `UserregsitrationFragment`. Each conversion keeps the same JSON keys listed in `EXISTING_FEATURES.md`.
5. After those screens work, restyle them with Material 3: one color scheme, 8dp spacing, card lists, loading / empty / error states. Light theme first. Dark theme uses the same layouts and a night `colors`/`themes` overlay, not a second set of screens.
6. Leave `MainActivity`, `GPSTracker`, `FileUtils`, `ImagesFile`, and `uploadQuery` unused until a later deletion pass proves nothing references them. `CalHomeFragment` stays unlinked until the monthly schedule screen is specified against the real booking query.
7. Do not add driver, report, or owner screens in this phase. Those need the API.

UI screens to reach, mapped onto what exists:

| Target screen | Start from |
| --- | --- |
| Login | `activity_login.xml` |
| Dashboard | `HomeFragment` tabs, then summary cards when the API has totals |
| Booking list | `HomeFragment` |
| New / edit booking | `NewAppointmentFragment` |
| Booking details | `BookingDetailsFragment` |
| Payments | Payment dialog on details. Keep insert-only behavior. |
| Buses | `BusEntryFragment` |
| Users | `UserregsitrationFragment` |
| Monthly schedule | Home share dialog plus `CalHomeFragment` |
| Drivers, customers, reports, profile | New screens after Phase 3 |

Form rules to add on the client without changing the server contract yet: required name, 10-digit mobile, date not empty, from/to not empty, bus selected, amounts numeric and advance not greater than total. Disable the submit button while a request is in flight.

## Phase 3 — API on the existing database

Do not run migrations. Point the API at database `u606446288_travelsbooking` using the existing tables documented in `DATABASE_DESIGN.md`. The password belongs only in gitignored `Api/include/conn.php` on the server.

If a Node service is added, it uses the same tables and the same columns. It does not create an `owners` table.

Build `ApiNode/` (name can match the repo layout once created) as CommonJS, Express, `mysql2` with prepared statements, no ORM.

Modules: `config`, `middleware`, `routes`, `controllers`, `services`, `validators`, `utils`. SQL lives in the services. Table access stays explicit.

Auth middleware:

- `POST /auth/login` checks `usertable` the way `login.php` does today (mobile or email, `deletestatus = N`, MD5 password) and can return a JWT that contains `user_id` and `stafftype_id`. There is no `owner_id` column to put in the token.
- Update, delete, and payment handlers keep using numeric `bookingtable.id` or public `booking_id` exactly as the current PHP routes do.
- Payment insert and booking create run in a transaction.
- Login is rate-limited.
- New screens that need columns the dump does not have (drivers, per-owner isolation, payment reference) stay unimplemented until the schema is allowed to change.

Password change for existing MD5 rows: on successful login, if the stored hash matches MD5, rehash with bcrypt and write it back. Do not bulk-reset passwords in a migration.

Preserve response fields the current clients parse (`Success`, `Message`, `LatestBookings`, `BookingDetails`, `PaymentDetails`, `BusList`, `UserList`, `booking_id` versus numeric `id`) until Phase 5 updates both clients together. New endpoints (drivers, reports, dashboard totals) can use one consistent JSON shape.

Double booking can only be approximated. `bookingtable` stores `bus_type` text such as `3297 (55-Seater Non-AC)`, not `bus_id`. A later check may compare the leading bus number and `from_date` for Pending or Confirmed rows. That is application logic, not a schema change. Do not add a `bus_id` column for it.

Do not delete the PHP tree in this phase.

## Phase 4 — Admin portal

Keep the Angular app. It already matches the API. Point `environment.apiBaseUrl` at the Node base only after Phase 3 serves the current booking, bus, user, payment, and monthly routes.

Then add pages the portal does not have: drivers, customers, reports, profile. Reuse `ApiService`. The route guard must require the server token, not only a stored user id.

`base-href` stays `/satabdi/admin/` until the Hostinger path is actually changed. A second build configuration can target `/travels-booking/` when that vhost exists. Do not change the production `base-href` in the same change as the API rewrite.

## Phase 5 — Android on the Node API

Switch the single base URL. Send the token on every call. Remove client-supplied `booked_by` as an authority (the server may still store the token's user id). Stop reading password hashes. Store the token in DataStore, not in a world-readable preference file. Clear it on logout and on 401.

Add the screens Phase 3 made real: drivers, customers, reports, dashboard cards. Share text stays an `ACTION_SEND` intent.

## Phase 6 — Tests

Manual script, against a copy of the database first:

1. Owner A login, dashboard numbers match SQL counts for A.
2. Create, edit, status change, second payment, balance math.
3. Bus and driver create, driver assigned on a booking, customer history by mobile.
4. Monthly list and both share texts.
5. Owner B token requesting A's booking id, bus id, customer id, and payment id. Each must 404 or 403 and must not change A's row.
6. Overlapping bus booking rejected.
7. Logout, then the old token rejected.
8. Android and admin both pointed at the same base URL.

Fix build errors before calling a phase done. The current unit tests are the Android template tests and do not cover bookings.

## Phase 7 — Deployment

Only after Phase 6 on a staging copy:

- Node process behind HTTPS.
- Document root for the admin build.
- API prefix either `/satabdi/` (compatible with today's clients) or `/travels-booking/api/` (requires the Android base URL and Angular `base-href` in the same release).
- `conn.php` and Node secrets stay out of git. `Api/include/conn.example.php` remains the pattern; add `.env.example` with empty values.
- No APK is produced in Phase 1. Release build waits until Phase 6.

## Out of scope for the first implementation pass

- WhatsApp Business API.
- Excel/PDF export, unless a later pass adds it after reports return correct JSON.
- Rewriting the admin portal in another framework.
- Hard-deleting production rows.

## Unresolved before Phase 2 starts

- The dump database is named `u606446288_statabdi`. The name given for the app is `u606446288_travelsbooking`. Confirm they are the same data, or that `travelsbooking` was created with this structure and already holds the live rows.
- Hostinger layout: Apache only, or Nginx in front, and whether `/travels-booking/` already exists.
- Gradle sync result after the SweetAlert/JitPack issue is fixed. Phase 1 did not run a build.

`stafftype_id` 63 is Admin (`common_master` id 63). Super-Admin is 62 and Reception is 64. No owner column exists, and none will be added unless the schema is reopened.
