# Implementation plan after this audit

No application code, schema, or server config was changed for Phase 1. Later phases start only after you approve this pack.

Production import of `lifetime_plans_migration.sql` is still a separate approval. The public signup depends on those columns if they are not already on the server.

## Phase 2 — Landing page and plan fields

New static site in a `Site/` folder, deployed to `public_html/travels-booking/` so it does not replace `/admin/`.

Pages: home, features, how it works, pricing, demo explanation, contact, and links to `/travels-booking/admin/` for login. Colors navy `#0D294B`, teal `#0E5962`, orange `#F28C18`.

Feature cards must match the code:

- On every lifetime plan that includes the checkbox: bookings, buses, customers, payments, schedule, Android, web portal.
- Growth and Business when ticked: drivers, customer history, calendar, driver and customer sharing, collections, search.
- Business when ticked: reports, analytics, profit, Excel, PDF, audit, maintenance, expenses.
- WhatsApp label: queue only, not live automatic sending, until a provider send exists.
- Backup label: agency file download, not a managed cloud restore.
- Onboarding and priority support: “as agreed”, not a screen.

Additive columns on `subscription_plans`: description, display order, popular flag, nullable promo price, public visibility. Demo settings are a plan row the super admin marks as the demo, plus a one-demo-per-mobile flag. Plans screen edits those fields. The landing page reads `saas_get_public_plans` and `saas_get_demo_config`.

Registration wizard UI can be built in this phase up to the summary step, with payment disabled until Phase 3.

## Phase 3 — Gateway

Tables `payment_gateway_settings`, `saas_orders`, `saas_transactions`, `saas_webhook_events`.

One real adapter after you name the provider. Super admin screen to save masked keys, test or live, default gateway, and webhook secret. Checkout uses the provider payload. No screenshot approval and no fake success.

## Phase 4 — Activation

`saas_register_pending` and the verified-payment transaction that creates `owners`, the owner user, the subscription, and the license payment. Success page links to the existing admin login. Failed and cancelled payments leave no owner row.

## Phase 5 — Super admin SaaS screens

Overview counts, agency list, payment list, gateway screen, renewal list, and reconciliation retry. These sit in the existing Angular app behind `superGuard`. Manual “mark paid” is not added.

## Phase 6 — Owner account and APK

Owner pages: subscription, license, payment history, hosting renewal, upgrade, APK download. `app_releases` plus an upload that stores the file outside git. Download requires a logged-in owner or a public flag you turn on. Old and new APKs keep using `?api=login`. Plan rights still come from the token.

## Phase 7 — Test and release notes

Cases from the brief: duplicate mobile, cancelled payment, bad signature, duplicate webhook, wrong amount, demo expiry, lifetime activation, hosting renewal without ending the license, owner A versus owner B, and the current booking flows.

Deliver a new SQL file, the API files, `deploy:admin`, and the `Site/` upload list. Do not run the SQL on the live database until you say so.

## Approval needed before Phase 2

1. Public site lives at `/travels-booking/` and admin stays at `/travels-booking/admin/`.
2. Demo is a database plan, not a hardcoded ₹200.
3. New owners use the current `password_hash` helper. MD5 is only the legacy login path.
4. Hosting write-block after the grace period stays as it is until you choose otherwise.
5. The first gateway provider name, when you are ready for Phase 3. Phase 2 does not need it.
