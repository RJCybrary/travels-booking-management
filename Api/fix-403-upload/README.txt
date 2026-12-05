Fix 403 for http://techwithus.in/satabdi/admin/

FAST FIX (keep current nested browser/ files):
1. Upload BOTH files from this folder into Hostinger:
   public_html/satabdi/admin/
   - index.html
   - .htaccess
2. Open http://techwithus.in/satabdi/admin/

BETTER FIX (recommended):
1. Run: cd Dashboard && npm run deploy:admin
2. Delete contents of public_html/satabdi/admin/ on Hostinger
3. Upload contents of Api/admin/ (or extract Api/admin-upload.zip)
4. Open http://techwithus.in/satabdi/admin/

Do NOT upload Dashboard/dist/admin (that creates the nested browser/ folder again).
