# travels-booking-management

Sahu Shatabdi Travels — complete booking management workspace.

## Projects

- `TWU TravelDesk/` — Android staff operations app
- `Api/` — PHP/MySQL APIs used by mobile + web
- `Dashboard/` — Angular admin portal (deploy to `/travels-booking/admin`)

## Admin portal

Production URL: `https://techwithus.in/travels-booking/admin/`

API URL: `https://techwithus.in/travels-booking/api/`

```bash
cd Dashboard
npm run deploy:admin
```

Upload contents of `Api/admin/` to Hostinger `public_html/travels-booking/admin/`.

Upload the PHP API (`index.php`, `login.php`, `register.php`, `.htaccess`, `include/`, `get/`, `post/`) to `public_html/travels-booking/api/`.

## Local Angular dashboard

```bash
cd Dashboard
npm start
```
