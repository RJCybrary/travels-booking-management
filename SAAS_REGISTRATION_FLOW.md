# Registration and activation flow

Today a super admin creates an agency in the Owners screen. That calls `owners`, inserts `owners` and an owner row in `usertable`, and can assign a plan. The public cannot do this. `register` is only for staff of an agency that already exists.

## Target flow

```mermaid
flowchart TD
  landing[Landing page] --> planPick[Choose plan from database]
  planPick --> details[Agency and owner form]
  details --> pending[Pending order]
  pending --> gateway[Provider checkout]
  gateway --> webhook[Signed webhook or server verify]
  webhook --> txn[Create agency login and subscription]
  txn --> success[Success page and existing login]
```

1. `saas_get_public_plans` returns active plans where `visible_public` is on. Prices and limits come from `subscription_plans` and `plan_features`.
2. `saas_get_demo_config` returns the one plan marked as the demo product: fee, duration, limits, features, one-demo-per-mobile flag, and whether upgrade is allowed. None of these numbers are constants in Angular.
3. The wizard collects business name, owner name, mobile, email, city, state, address, optional GST, and business type. Login id is the mobile, matching current login. Password and confirm password stay in the browser until submit.
4. `saas_check_registration` rejects a mobile or email that already belongs to an active `usertable` row. The same message is used either way so the form does not reveal which field exists.
5. `saas_register_pending` checks the plan is active and public, copies the database price into `saas_orders`, and stores the registration payload with the order. It does not insert `owners` yet. Password is hashed with `auth_hash_password` before it is stored on the pending order, or the pending payload is encrypted. It is never stored or returned in plain text.
6. `saas_create_order` calls the gateway adapter. Amount is the order amount already saved.
7. After verified `SUCCESS`, one transaction:
   - insert `owners` with the new address columns
   - insert `usertable` role `owner`, `stafftype_id` 63, `owner_id` of the new row
   - `auth_assign_subscription` for that plan
   - insert `subscription_payments` kind `license` for a lifetime plan, or the demo fee for a demo plan
   - mark the order activated
8. The success page shows agency, owner, plan, amount, provider reference, start, and end. Demo end is start plus the plan’s `duration_days`. Lifetime shows “Lifetime license” and “Hosting until” the included hosting end.
9. The owner signs in with the existing `login` route. The same mobile and password work on the phone. No second user table.

OTP is not built. Do not block launch on OTP. Add it only after an SMS provider is configured, and keep it off until then.

Demo expiry uses the existing term-plan rule: when `ends_at` has passed, login still works and writes stop. The portal should say “Your demo is active until {date}” while it is active, and show upgrade plans after it ends. Records stay.

One demo per mobile is a setting on the demo plan. When it is on, a second pending order for that mobile is rejected even if the first demo has expired.

GST is not added unless a tax rate is saved by the super admin. The order summary shows the database price only until that exists.

The free live demo conversation (call or WhatsApp) stays a contact button. The ₹200 product is a separate paid plan and must be labeled that way on the page.
