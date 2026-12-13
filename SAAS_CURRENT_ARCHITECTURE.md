# TWU TravelDesk current architecture

Audit date: 13 Dec 2026. This describes the repository as it is. No code or database was changed for this audit.

## Product

TWU TravelDesk by Tech With Us. Tagline: Smart Travel. Simple Management.

Live paths already used:

- Admin portal: `https://techwithus.in/travels-booking/admin/`
- API: `https://techwithus.in/travels-booking/api/`
- Android calls `https://techwithus.in/travels-booking/api/?api=ROUTE`

There is no public page at `https://techwithus.in/travels-booking/`. The Angular app is built only for `/travels-booking/admin/` and its empty path redirects to the logged-in home.

## Folders

| Path | Role |
| --- | --- |
| `Api/` | PHP front controller, SQL scripts, deployed admin files in `Api/admin/` |
| `Dashboard/` | Angular 19 source. `npm run deploy:admin` writes `Api/admin/` and `Api/admin-upload.zip` |
| `TWU TravelDesk/` | Android app. Package `com.techwithus.traveldesk` |

The older Android folder name `Satabdi/` is not the app that is built now.

## Request path

1. Browser or phone calls `index.php?api=ROUTE`.
2. `Api/index.php` opens `include/conn.php`, `include/auth.php`, and `include/agency.php`.
3. Every route except `login` requires a bearer token or `X-Auth-Token`.
4. Super-admin routes are listed in `$superApis`. Feature routes are listed in `$featureByApi`.
5. Owner and staff never send a trusted `owner_id`. The server uses the token user. A super admin may pass `filter_owner_id` to look at one agency.

Login body is form fields `user_name` and `password`. Lookup is `(mobile = ? OR email = ?)`. A token is 64 hex characters and lasts 7 days.

Roles:

- `superadmin` uses the website only. The Android app refuses that login.
- `owner` is one login for one `owners` row.
- `staff` is limited to features ticked for that person and also present on the agency plan.

## What an agency can already do

Bookings, passenger payments, buses, customers, staff, and a monthly list are the original modules.

Added later, and shown only when the plan checkbox is on:

- Drivers and assigning a driver to a trip
- Customer trip history
- Bus calendar and a block when the same bus is already booked at the same time
- Collection totals, search, CSV export, printable HTML for PDF
- Activity log, owner dashboard numbers, cash profit
- Vehicle records, fuel and other expenses
- A WhatsApp outbox
- A JSON export of one agency

WhatsApp does not call a provider. It stores a queued row when a token and phone id are saved. Backup is a file download, not a hosted recovery service. Onboarding and priority support are commercial terms, not software screens.

## Plans already in the code

`subscription_plans` can store price, bus/staff/booking limits, feature codes, `license_type` (`lifetime` or `term`), `hosting_fee`, `hosting_months`, and `whatsapp_messages_month`.

`0` on a limit means unlimited. Staff count excludes the owner login.

`Api/database/lifetime_plans_migration.sql` seeds Basic Lifetime (10000 / 5 / 1 / 100), Growth Lifetime (25000 / 15 / 5 / 500), and Business Lifetime (35000 / 0 / 15 / 1500) only if those names are missing. It does not convert agencies that already have a plan.

Hosting end is stored separately from the software license. After `hosting_ends_at` plus `hosting_grace_days` (default 15), the agency can still sign in and view data, but new writes stop with “Hosting renewal is due”. A lifetime plan does not expire only because a year passed.

This SQL file is in the repository. This audit did not check whether it has been imported on the live database.

## How the admin is deployed

`Dashboard/package.json` script `deploy:admin` builds with base href `/travels-booking/admin/` and copies the result into `Api/admin/`. Upload the contents of that folder to `public_html/travels-booking/admin/`. Do not upload `Dashboard/dist/admin`.

A public site at `/travels-booking/` must be a separate deploy. It cannot be a route inside the admin build, because that build only runs under `/admin/`.
