# Payment gateway design

No payment gateway is integrated. A search of the PHP, Angular, and Android source found no Razorpay, Cashfree, PhonePe, PayU, or Stripe client, and no webhook route.

Passenger collections in the booking screens are recorded by staff as cash or online. They are not card charges. Do not connect those rows to a gateway.

## What the first gateway build should do

One server-side adapter interface, selected from `payment_gateway_settings`:

- `createOrder(orderNumber, amount, currency, customer)` returns the provider order id and the checkout or QR payload the provider generated.
- `verify(providerOrderId, providerPaymentId)` checks amount and currency on the provider.
- `parseWebhook(headers, body)` checks the provider signature and returns a normalized event.

Ship one real adapter only after the super admin names the provider and supplies live or test keys. Do not mark a payment successful in code. Do not draw a QR from a typed UPI id.

Supported methods on screen are whatever that adapter reports. If the provider has no dynamic QR, show its checkout instead.

## Order lifecycle

1. The browser sends the chosen `plan_id` and registration fields. It does not send the price.
2. PHP loads the plan row and sets the amount from `price`, or `promo_price` when that column exists and is set.
3. Insert `saas_orders` with status `CREATED`, then call the adapter. Store `gateway_order_id`. Status becomes `PENDING`.
4. The browser shows the provider QR or checkout. A return URL only refreshes status. It does not activate the agency.
5. The webhook, or a server verify call, must match provider, order id, amount, and currency. Insert `saas_transactions`. Mark the order `SUCCESS`, `FAILED`, or `CANCELLED`.
6. Activation runs once inside a database transaction. A second webhook with the same provider event id is ignored. `saas_webhook_events.event_id` is unique per provider.

States to store: `CREATED`, `PENDING`, `SUCCESS`, `FAILED`, `CANCELLED`, `REFUNDED`. Add `PARTIALLY_REFUNDED` only if the chosen provider supports it.

If activation fails after a verified payment, leave the order `SUCCESS` and the agency uncreated, and record the error on the order so super admin can retry activation. Do not take the money record away.

## Secrets

`app_settings` today stores a WhatsApp token as plain text. Do not copy that pattern.

Gateway key and webhook secret go in `payment_gateway_settings.encrypted_credentials`. Encrypt with a key that lives only on the server, outside git, next to `conn.php`. The plans screen may show the last four characters and a “replace secret” box. GET never returns the secret. Angular environment files and the Android app never receive it.

Super admin only. Changing a secret writes an `activity_log` row with the admin id and the field name, not the secret.

## Renewal and upgrade

Same adapter. `saas_orders.order_type` is `DEMO`, `LIFETIME_LICENSE`, or `HOSTING_RENEWAL`.

Hosting renewal extends `hosting_ends_at` from the later of today and the current hosting end, by the plan’s `hosting_months`. It does not change the lifetime license. It also inserts `subscription_payments` with `payment_kind = hosting`.

An upgrade inserts a new `owner_subscriptions` row and expires the previous active row, which is what `auth_assign_subscription` already does. The old payment rows stay. No upgrade credit unless a later written policy says so.

No saved-card charge.
