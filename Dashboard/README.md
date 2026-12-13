# TWU TravelDesk — Angular Admin Portal

Web admin portal for TWU TravelDesk. It reuses the same PHP APIs as the Android app.

**Production URL:** `http://techwithus.in/satabdi/admin/`

## Run locally

```bash
cd Dashboard
npm start
```

Open `http://localhost:4200`

Local requests are proxied to `https://techwithus.in/satabdi/` via `proxy.conf.json`.

## Build & deploy to /satabdi/admin

```bash
cd Dashboard
npm run deploy:admin
```

This builds with base href `/satabdi/admin/` and copies the **flat browser files** into:

- `Api/admin/` (ready folder)
- `Api/admin-upload.zip` (same contents, zipped)

### Upload correctly (important)

Upload the **contents** of `Api/admin/` into Hostinger:

`public_html/satabdi/admin/`

Required result on the server:

```text
public_html/satabdi/admin/index.html
public_html/satabdi/admin/main-....js
public_html/satabdi/admin/polyfills-....js
public_html/satabdi/admin/styles-....css
public_html/satabdi/admin/favicon.ico
public_html/satabdi/admin/.htaccess
```

### Do NOT upload this (causes 403)

Do **not** upload `Dashboard/dist/admin/`.

That folder contains a nested `browser/` directory. Hostinger then has:

```text
public_html/satabdi/admin/browser/index.html   ← wrong nesting
```

and `/satabdi/admin/` returns **403 Forbidden** because there is no `index.html` at the admin root.

### If you already uploaded the wrong structure

Either:

1. Move everything from `admin/browser/` up into `admin/`, delete empty `browser/`, keep `.htaccess`, **or**
2. Upload only the `.htaccess` from `Api/admin/` into `public_html/satabdi/admin/` (it supports both flat and nested layouts), **or**
3. Delete server `admin/` contents and upload `Api/admin-upload.zip` / `Api/admin/` contents.

Then open: `http://techwithus.in/satabdi/admin/`

## Features (matched to mobile app)

- Login (`?api=login`)
- Bookings list with Enquiry / Confirmed / Other tabs (`?api=latestbooking`)
- Create / edit booking (`?api=newbooking`, `?api=updatebooking`)
- Booking details, payments, status, soft-delete, share
- Buses add / list / delete
- Users add / list / delete
- Monthly report grouped by bus (`?api=sharemonthdata`)

## API

Production `apiBaseUrl` is `/satabdi/` (same host as the admin portal).

CORS headers were also added in `Api/index.php` for browser clients.
