# Security risks for the SaaS work

These are current facts and the rules for the new public surface. This audit did not change them.

## Already in place

- Token required on every API except login.
- Owner and staff scope comes from the token.
- Login does not say whether the account exists.
- Login throttling exists.
- Direct PHP files other than `index.php` are blocked.
- Database errors are not returned to the client.
- New passwords use `password_hash`. Old MD5 still signs in once and is upgraded.
- Gateway cards and CVV must never be stored. Nothing in the app stores them today.

## Risks to fix as part of the public signup, not before approval

1. There is no public signup yet. The moment it exists, the price, plan id, and owner id in the browser cannot be trusted. The server copies price and limits from `subscription_plans` at order time.
2. A webhook URL will be public. It must reject bad signatures and repeated event ids. A browser redirect must not activate an account.
3. `app_settings.whatsapp_token` is plain text and only 255 characters. Gateway secrets need encryption and a longer column. Do not put the WhatsApp token or gateway secret in Angular or Android.
4. Staff can sign in with their mobile number as the password. That stays the staff rule. Self-registered owners choose their own password. Do not apply the mobile-as-password rule to new owners.
5. Hosting grace already blocks writes 15 days after `hosting_ends_at`, while login and viewing continue. The new brief says not to suspend only because hosting is overdue until a written policy exists. The 15-day rule is already coded. Leave it until you approve either keeping it or turning the block off. Do not change it in the landing-page phase.
6. Registration and webhook routes need their own rate limit. The login limiter does not cover them.
7. APK upload must allow only `.apk`, a size cap, and a stored path outside the public PHP tree, or a signed download URL. The super admin session is required to publish a build. The file must not be committed.
8. Pending registration data includes a password hash and personal details. If the order is abandoned, delete or expire that payload. Do not log it.
9. CORS currently reflects only `https://techwithus.in` and `https://www.techwithus.in`. A landing page on that host is covered. Do not open `Access-Control-Allow-Origin: *`.
10. Super admin Android login stays refused. Public signup must not create a `superadmin` role.

## Owner isolation

New tables (`saas_orders`, transactions, releases) need `owner_id` after the agency exists. Owner APIs filter by the token owner. Super admin list screens may see all rows. Staff get none of the SaaS management routes.
