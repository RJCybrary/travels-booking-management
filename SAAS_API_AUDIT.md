# TWU TravelDesk API audit

All routes are `index.php?api=NAME`. JSON errors use `Message` and `Success`. List payloads usually sit under `Response`.

## Public today

Only `login` runs without a token. Wrong password and unknown user return the same message. Eight failures on one account, or twenty from one address, pause login for 15 minutes.

There is no public plans route, no registration route for a new agency, and no payment route.

## Authenticated routes already shipped

Bookings: `newbooking`, `updatebooking`, `updateStatus`, `deletebooking`, `latestbooking`, `latestbookingnew`, `getdetailsbyid`, `getrunningtype`, `sharemonthdata`.

Passenger money: `updatepayment`.

Buses: `addbus`, `getbuslist`, `deletebus`.

Customers: `customerlist`.

Staff: `register`, `getuserlist`, `deleteuser`. `register` adds a staff user under the logged-in agency. It does not create an agency. The staff password is the mobile number, stored with `password_hash`.

Session: `logout`, `myfeatures`, `mysubscription`.

Super admin: `owners`, `ownerstatus`, `ownersummary`, `plans`, `planstatus`, `subscriptions`, `subscriptionpayment`, `hostingrenew`, `appsettings`.

Plan-gated extras: `drivers`, `assigndriver`, `customerhistory`, `calendar`, `collections`, `reports`, `search`, `exportdata`, `reportprint`, `activity`, `analytics`, `profit`, `maintenance`, `expenses`, `whatsapp`, `backup`.

Unknown `api` values return 400. A direct hit on any PHP file other than `index.php` is forbidden by `Api/.htaccess` and by a guard in `conn.php`.

## Password behavior that already shipped

`auth_password_matches` accepts either a legacy 32-character MD5 or a `password_hash` value. A successful MD5 login is rewritten to `password_hash` when the column can store it. New owners and staff are hashed with `password_hash`. The browser and the phone still send the plain password once over HTTPS. The API never returns the password.

Do not add a second password scheme for self-registration. New agency owners should use this same helper. Do not go back to storing only MD5.

## Conflicts with the proposed route names

These names are free and match the current style: `saas_get_public_plans`, `saas_get_demo_config`, `saas_check_registration`, `saas_register_pending`, `saas_create_order`, `saas_get_payment_status`, `saas_payment_webhook`, `saas_get_my_subscription`, `saas_get_my_license`, `saas_get_my_payment_history`, `saas_get_my_hosting_renewal`, `saas_upgrade_plan`, `saas_create_hosting_renewal_order`, `saas_get_latest_apk`, `saas_dashboard`, `saas_manage_plans`, `saas_manage_demo`, `saas_manage_gateways`, `saas_manage_agencies`, `saas_manage_payments`, `saas_manage_renewals`, `saas_manage_apk`, `saas_payment_reconciliation`.

`index.php` must allow the public names and the webhook before `auth_require`. Everything else stays behind the token. Owner routes must ignore any `owner_id` in the body. Super-admin routes stay on the existing super-admin check.

Webhook delivery cannot send the app token. Signature verification replaces the login check for that one route.

## Response shape to keep

Success lists: `{ "Response": { "Message", "Success": 1, ... } }`.

Failures: `{ "Message", "Success": 0 }` with HTTP 400, 401, or 403.

Do not invent a new envelope for the public site. The landing page can read `Response`.
