# Panduan Rilis Resmi — Amier Singbox

Rilis dibuat oleh workflow **Release Build**: membangun APK bertanda tangan, memverifikasinya (paket `com.amier.singbox`, satu APK per ABI: `arm64-v8a` dan `armeabi-v7a`, tanda tangan valid), menerbitkannya di GitHub Releases, lalu mengirimnya ke channel Telegram dengan tagar **#AmierSingbox**.

Langkah A–C hanya sekali. Rilis berikutnya cukup langkah D–F.

---

## A. Buat kunci tanda tangan (keystore) di VPS — sekali saja

> Kunci ini adalah "identitas" aplikasi. **Jika hilang, aplikasi tidak bisa diperbarui lagi** (pengguna harus hapus lalu pasang ulang). Simpan cadangannya (langkah A5).

**A1. Pasang Java (berisi `keytool`):**
```bash
apt-get update && apt-get install -y openjdk-17-jre-headless
```

**A2. Buat folder dan keystore:**
```bash
mkdir -p /root/amier-singbox-kunci && cd /root/amier-singbox-kunci && keytool -genkeypair -v -storetype PKCS12 -keystore /root/amier-singbox-kunci/amier-singbox.jks -alias amiersingbox -keyalg RSA -keysize 4096 -validity 36500 -dname "CN=Amier Singbox, O=Amier, C=ID"
```
Saat diminta, ketik **kata sandi** (minimal 6 karakter) dua kali. Catat kata sandi ini — dipakai untuk `KEYSTORE_PASS` **dan** `ALIAS_PASS` (keduanya sama, karena format PKCS12).

**A3. Cek keystore berhasil dibuat** (minta kata sandi):
```bash
keytool -list -keystore /root/amier-singbox-kunci/amier-singbox.jks
```
Harus muncul baris `amiersingbox, ... PrivateKeyEntry`.

**A4. Ubah keystore menjadi teks base64:**
```bash
base64 -w0 /root/amier-singbox-kunci/amier-singbox.jks > /root/amier-singbox-kunci/amier-singbox.jks.b64 && wc -c /root/amier-singbox-kunci/amier-singbox.jks.b64
```

**A5. Cadangkan:** unduh `/root/amier-singbox-kunci/amier-singbox.jks` ke HP lewat fitur SFTP aplikasi SSH Anda, dan simpan kata sandinya di pengelola kata sandi. Jangan pernah meng-commit berkas ini ke GitHub.

---

## B. Isi secret di GitHub — sekali saja

Ada **6 secret**:

| Secret | Isi |
|---|---|
| `KEYSTORE_BASE64` | isi berkas `amier-singbox.jks.b64` |
| `KEYSTORE_PASS` | kata sandi dari langkah A2 |
| `ALIAS_NAME` | `amiersingbox` |
| `ALIAS_PASS` | kata sandi yang sama dengan `KEYSTORE_PASS` |
| `TELEGRAM_BOT_TOKEN` | token bot yang sama dengan repo APK lain |
| `TELEGRAM_CHAT_ID` | ID channel yang sama dengan repo APK lain (mis. `@namachannel`) |

### Cara 1 (disarankan): lewat `gh` di VPS — tidak perlu menyalin teks panjang

**B1. Pasang GitHub CLI:**
```bash
apt-get install -y curl && curl -fsSL https://cli.github.com/packages/githubcli-archive-keyring.gpg -o /usr/share/keyrings/githubcli-archive-keyring.gpg && chmod go+r /usr/share/keyrings/githubcli-archive-keyring.gpg && echo "deb [arch=$(dpkg --print-architecture) signed-by=/usr/share/keyrings/githubcli-archive-keyring.gpg] https://cli.github.com/packages stable main" > /etc/apt/sources.list.d/github-cli.list && apt-get update && apt-get install -y gh
```

**B2. Masuk ke akun GitHub** (pilih GitHub.com → HTTPS → Login with a web browser; buka kode yang tampil di https://github.com/login/device dari HP):
```bash
gh auth login
```

**B3. Isi secret keystore:**
```bash
gh secret set KEYSTORE_BASE64 -R amiercassanova-21/Amier-singbox < /root/amier-singbox-kunci/amier-singbox.jks.b64
```
```bash
gh secret set ALIAS_NAME -R amiercassanova-21/Amier-singbox --body amiersingbox
```
Dua perintah berikut meminta Anda menempel/mengetik nilainya (kata sandi dari A2):
```bash
gh secret set KEYSTORE_PASS -R amiercassanova-21/Amier-singbox
```
```bash
gh secret set ALIAS_PASS -R amiercassanova-21/Amier-singbox
```

**B4. Isi secret Telegram** (tempel nilai yang sama dengan repo APK lain saat diminta):
```bash
gh secret set TELEGRAM_BOT_TOKEN -R amiercassanova-21/Amier-singbox
```
```bash
gh secret set TELEGRAM_CHAT_ID -R amiercassanova-21/Amier-singbox
```

**B5. Pastikan keenamnya ada:**
```bash
gh secret list -R amiercassanova-21/Amier-singbox
```

### Cara 2: lewat web GitHub di HP
Repo → **Settings** → **Secrets and variables** → **Actions** → **New repository secret**, isi nama & nilai sesuai tabel. Untuk `KEYSTORE_BASE64`, tampilkan teksnya di VPS dengan `cat /root/amier-singbox-kunci/amier-singbox.jks.b64`, lalu salin **seluruhnya** (satu baris panjang, tanpa spasi tambahan).

---

## C. Pastikan bot Telegram adalah admin channel — sekali saja

Bot yang sama dengan repo APK lain sudah admin di channel rilis, jadi biasanya tidak perlu apa-apa. Jika memakai bot/channel baru: tambahkan bot sebagai **admin** channel dengan izin **Post messages**.

---

## D. Gabungkan perubahan ke `main` (bila ada PR yang belum digabung)

Workflow rilis dijalankan dari branch `main`. Buka PR di GitHub → **Merge pull request** → **Confirm merge**.

---

## E. Jalankan rilis

1. GitHub → repo → tab **Actions** → pilih **Release Build** → **Run workflow**.
2. **Branch:** `main`.
3. **Release Tag:** versi dengan awalan `v`, **harus sama** dengan `VERSION_NAME` di `nb4a.properties` — rilis pertama: `v0.1.0`.
4. **publish:** **biarkan kosong** (kosong = diterbitkan; isi `y` hanya bila ingin build tanpa menerbitkan).
5. Tekan **Run workflow**. Tunggu ±10–20 menit.

Untuk rilis berikutnya, naikkan dulu `VERSION_NAME` dan `VERSION_CODE` di `nb4a.properties` (mis. `0.2.0` dan `2`), gabungkan ke `main`, lalu jalankan dengan tag baru (mis. `v0.2.0`).

---

## F. Periksa hasilnya

1. **Actions:** ketiga job hijau — *Native Build (LibCore)*, *Build OSS APK* (termasuk langkah **Verify APK**), *Publish Release* (termasuk **Kirim ke Telegram**).
2. **Releases:** ada rilis `v0.1.0` berisi `AmierSingbox-v0.1.0-arm64-v8a.apk` dan `AmierSingbox-v0.1.0-armeabi-v7a.apk`.
3. **Telegram:** pesan `Amier Singbox v0.1.0 #AmierSingbox` berisi berkas APK + link GitHub + daftar perubahan.
   - Jika APK **di atas 50 MB** (batas bot Telegram), pesan berisi link unduhan rilis, bukan berkasnya.
4. **Pasang di HP:** unduh APK, izinkan "Pasang aplikasi tak dikenal" bila diminta. Aplikasi debug dari CI (`com.amier.singbox.debug`) adalah aplikasi terpisah — boleh dihapus.

---

## Bila ada masalah

| Pesan / gejala | Penyebab | Perbaikan |
|---|---|---|
| `Secret tanda tangan belum diisi: ...` | secret keystore yang disebut belum ada | isi secret tersebut (langkah B), jalankan ulang |
| Build gagal di langkah *Gradle Build* soal kata sandi/alias | `KEYSTORE_PASS`/`ALIAS_PASS`/`ALIAS_NAME` salah | ulangi B3 dengan nilai yang benar |
| *Verify APK* gagal | paket/ABI/tanda tangan tidak sesuai | jangan diterbitkan; laporkan log langkah itu |
| `Secret Telegram belum diisi: dilewati` | `TELEGRAM_BOT_TOKEN`/`TELEGRAM_CHAT_ID` kosong | isi (B4), lalu di run tersebut pilih **Re-run jobs → Publish Release** |
| `Telegram menolak: ... chat not found / not enough rights` | ID channel salah / bot bukan admin | periksa `TELEGRAM_CHAT_ID` dan langkah C |
| `Tag harus v...` | tag yang diketik berbeda dari `VERSION_NAME` | jalankan ulang dengan tag yang disebut di pesan; rilis lama tidak tersentuh |
| Rilis ganda dengan tag sama | menjalankan ulang tag yang sama | rilis lama otomatis dihapus dan dibuat ulang |
