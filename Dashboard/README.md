# Sahu Shatabdi Travels — Angular Dashboard

Web admin dashboard that reuses the same PHP APIs as the Satabdi Android app.

## Run locally

```bash
cd Dashboard
npm start
```

Open `http://localhost:4200`

Local requests are proxied to `https://techwithus.in/satabdi/` via `proxy.conf.json`.

## Features (matched to mobile app)

- Login (`?api=login`)
- Bookings list with Enquiry / Confirmed / Other tabs (`?api=latestbooking`)
- Create / edit booking (`?api=newbooking`, `?api=updatebooking`)
- Booking details, payments, status, soft-delete, share
- Buses add / list / delete
- Users add / list / delete
- Monthly report grouped by bus (`?api=sharemonthdata`)

## Production API

Set `apiBaseUrl` in `src/environments/environment.ts` (default: `https://techwithus.in/satabdi/`).

CORS headers were also added in `Api/index.php` for browser clients.
