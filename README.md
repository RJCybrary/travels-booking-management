# travels-booking-management

Sahu Shatabdi Travels — complete booking management workspace.

## Projects

- `Satabdi/` — Android staff operations app
- `Api/` — PHP/MySQL APIs used by mobile + web
- `Dashboard/` — Angular admin portal (deploy to `/satabdi/admin`)

## Admin portal

Production URL: `http://techwithus.in/satabdi/admin/`

```bash
cd Dashboard
npm run deploy:admin
```

Upload contents of `Api/admin/` to Hostinger `public_html/satabdi/admin/`.

## Local Angular dashboard

```bash
cd Dashboard
npm start
```
