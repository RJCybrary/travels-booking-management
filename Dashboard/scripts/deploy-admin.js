const fs = require('fs');
const path = require('path');
const { execSync } = require('child_process');

const srcDir = path.resolve(__dirname, '../dist/admin/browser');
const fallbackSrc = path.resolve(__dirname, '../dist/admin');
const destDir = path.resolve(__dirname, '../../Api/admin');
const zipPath = path.resolve(__dirname, '../../Api/admin-upload.zip');

const source = fs.existsSync(srcDir) ? srcDir : fallbackSrc;

if (!fs.existsSync(source)) {
  console.error('Build output not found. Run npm run build:admin first.');
  process.exit(1);
}

// Always publish the FLAT browser contents into Api/admin
// (never the parent dist/admin folder that contains a nested "browser" folder)
fs.rmSync(destDir, { recursive: true, force: true });
fs.mkdirSync(destDir, { recursive: true });
fs.cpSync(source, destDir, { recursive: true });

// Supports both correct flat deploy and accidental nested admin/browser/ upload
const htaccess = `# TWU TravelDesk admin SPA
DirectoryIndex index.html browser/index.html

RewriteEngine On
RewriteBase /travels-booking/admin/

# 1) Serve real files/folders at /admin/ (correct flat deploy)
RewriteCond %{REQUEST_FILENAME} -f [OR]
RewriteCond %{REQUEST_FILENAME} -d
RewriteRule ^ - [L]

# 2) If files were uploaded nested as /admin/browser/, serve them from there
RewriteCond %{DOCUMENT_ROOT}/travels-booking/admin/browser/$1 -f
RewriteRule ^(.*)$ browser/$1 [L]

# 3) Angular SPA fallback (flat layout)
RewriteCond %{DOCUMENT_ROOT}/travels-booking/admin/index.html -f
RewriteRule ^ index.html [L]

# 4) Angular SPA fallback (nested browser layout)
RewriteRule ^ browser/index.html [L]
`;

fs.writeFileSync(path.join(destDir, '.htaccess'), htaccess, 'utf8');

const uploadNote = `UPLOAD INSTRUCTIONS (Hostinger)
================================

CORRECT:
  Upload ALL files from this folder (Api/admin/) into:
  public_html/travels-booking/admin/

  Required result on server:
    public_html/travels-booking/admin/index.html
    public_html/travels-booking/admin/main-*.js
    public_html/travels-booking/admin/polyfills-*.js
    public_html/travels-booking/admin/styles-*.css
    public_html/travels-booking/admin/favicon.ico
    public_html/travels-booking/admin/favicon.svg
    public_html/travels-booking/admin/brand/
    public_html/travels-booking/admin/.htaccess

WRONG (causes 403 Forbidden):
  Uploading Dashboard/dist/admin (creates admin/browser/...)
  Leaving files nested as: public_html/travels-booking/admin/browser/index.html

If you already uploaded the wrong structure (FAST FIX):
  Upload Api/fix-403-upload/index.html and Api/fix-403-upload/.htaccess
  into public_html/travels-booking/admin/ (keep existing browser/ folder).

Or (BETTER):
  1. Delete server admin/ contents
  2. Upload this Api/admin/ folder contents (or Api/admin-upload.zip)
  3. Open https://techwithus.in/travels-booking/admin/
`;

fs.writeFileSync(path.join(destDir, 'UPLOAD_INSTRUCTIONS.txt'), uploadNote, 'utf8');

// Create zip for easy Hostinger upload (flat contents)
try {
  if (fs.existsSync(zipPath)) {
    fs.rmSync(zipPath, { force: true });
  }
  // PowerShell Compress-Archive on Windows
  const ps = `Compress-Archive -Path '${destDir}\\*' -DestinationPath '${zipPath}' -Force`;
  execSync(`C:\\Windows\\System32\\WindowsPowerShell\\v1.0\\powershell.exe -NoProfile -Command "${ps}"`, { stdio: 'inherit' });
} catch (err) {
  console.warn('Could not create zip automatically:', err.message);
}

console.log('');
console.log('Admin portal ready at:', destDir);
console.log('Zip package:', zipPath);
console.log('');
console.log('IMPORTANT: Upload CONTENTS of Api/admin/ into public_html/travels-booking/admin/');
console.log('Do NOT upload Dashboard/dist/admin (that nested browser/ folder causes 403).');
console.log('Live URL: https://techwithus.in/travels-booking/admin/');
