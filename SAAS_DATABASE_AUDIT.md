# TWU TravelDesk database audit

Database name used by the app: `u606446288_travelsbooking`. Credentials stay only in `Api/include/conn.php`, which is gitignored. This audit did not connect to MySQL and did not run any script.

## Tables the application uses

Owners and login:

- `owners`: `id`, `name`, `city`, `mobile`, `activestatus`, `deletestatus`, `created_at`. No email, state, address, GST, or business type.
- `usertable`: login row. `role` is `superadmin`, `owner`, or `staff`. `owner_id` is null for super admin. Password column is `TEXT`.
- `user_features`: staff feature codes. `feature_code` is `varchar(30)`.
- `api_tokens`: token, user, expiry.
- `userlog`: login notes. The password column is written as an empty string.

Bookings:

- `bookingtable`: trip. `owner_id` is the agency. Optional `bus_id` and `driver_id` are added by the lifetime migration.
- `paymentdetailtable`: money the passenger paid the agency. This is not a Tech With Us fee.
- `customertable`, `busdetailstable`, `runningtypetable`.

Plans:

- `subscription_plans`: name, days, price, three limits, active flag. Lifetime migration adds `license_type`, `hosting_fee`, `hosting_months`, `whatsapp_messages_month`.
- `plan_features`: plan id plus feature code.
- `owner_subscriptions`: one row per assignment. `ends_at` is kept. Lifetime migration adds `hosting_ends_at`.
- `subscription_payments`: fees paid to Tech With Us. Lifetime migration adds `payment_kind` (`license` or `hosting`).
- `app_settings`: key/value. Used for grace days and WhatsApp phone id and token. Values are plain text, max 255 characters.

Agency add-ons from the same migration, created only if missing:

- `drivers`
- `activity_log`
- `vehicle_records`
- `expenses`
- `whatsapp_outbox`

## What is missing for self-service signup

No table holds a public order, a gateway transaction, a webhook event, a pending registration, a demo product, plan sort order, a “most popular” flag, a description, or a promotional price.

No table stores an APK release.

`owners` cannot store the address, state, GST, or business type the registration form asks for. Those need additive columns. Do not replace the table.

## Rules that must stay

- Do not run `travelsbooking_schema.sql` on the live database. It drops tables.
- `owner_migration.sql`, `subscription_migration.sql`, and `lifetime_plans_migration.sql` are additive. Confirm on the server which of them have already been imported before running them again. The lifetime script is written so repeated column adds and plan inserts are safe.
- Passenger payments stay in `paymentdetailtable`. Tech With Us fees stay in `subscription_payments` or a new order table. Do not mix them.
- Existing agencies keep their current `owner_subscriptions` row until a person assigns a new plan. The lifetime seed does not rewrite those rows.
- `max_buses = 0` means unlimited. The PHP limit check already treats `0` that way. Staff count already ignores the owner login.

## Recommended later additions

Add columns rather than new copies of `owners` or `subscription_plans`:

- On `subscription_plans`: `description`, `display_order`, `is_popular`, `promo_price` nullable, `visible_public`.
- On `owners`: `email`, `state`, `address`, `gst_number`, `business_type`.
- New `saas_orders`, `saas_transactions`, `saas_webhook_events`, and `payment_gateway_settings` because nothing today can hold a gateway payment before an owner exists.
- New `app_releases` for APK version, notes, and file path. Do not store the APK in git.

`owner_license` and `hosting_renewals` from the brief overlap `owner_subscriptions` and `subscription_payments`. Prefer extending those two tables (`license_type` and `payment_kind` already exist in the migration) instead of a second license table. A hosting renewal is a new `subscription_payments` row with `payment_kind = hosting` plus an updated `hosting_ends_at`.

Demo can be a public plan row (`license_type = term`, short `duration_days`, price from the database) rather than a hardcoded ₹200 product.
