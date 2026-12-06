# Fase 2e — Hotspot pendamping (Amier Hotspot)

Mengikuti pola Amier VPN (`TetherManager`) yang sudah dipakai aplikasi pendamping **Amier Hotspot** (`com.amier.tether`, repo apk-cassanova-tunnel modul `tether`):

- Sakelar **Bagikan via Hotspot** (bawaan mati). Saat aktif dan VPN tersambung, sing-box membuka proxy tanpa login di semua antarmuka: **SOCKS5 9050** dan **HTTP 9090** (inbound `mixed`, lalu lintasnya diperlakukan sama dengan inbound mixed bawaan). Port bisa diubah; dilewati bila bentrok dengan port mixed bawaan.
- **Pengumuman NSD** `_amiertether._tcp.` (nama "Amier Singbox", port SOCKS, atribut `http`) selama tersambung, supaya Amier Hotspot di HP lain menemukan alamat & port sendiri. Dihentikan saat VPN putus.
- Layar **Hotspot** (dari kartu Hotspot di tab Alat): sakelar, port, alamat hotspot terdeteksi (ap0/swlan0/wlan1/rndis…, bukan data seluler/VPN), panduan salin `SOCKS5 ip:port`, `HTTP ip:port`, `socks://ip:port`, dan langkah singkat. Ubah saat tersambung → VPN dimuat ulang.
- Tanpa login sesuai pilihan Amier VPN: siapa pun di hotspot bisa memakai.

Tes: `AmierHotspotTest` (pilih alamat hotspot, alamat privat, port, daftar inbound tanpa bentrok, teks panduan).
