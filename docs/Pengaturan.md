# Spesifikasi Layar Pengaturan — Amier Singbox

Dokumen pendamping [PRD-Amier-Singbox.md](./PRD-Amier-Singbox.md). Merinci isi layar **Pengaturan** (diakses dari ikon gerigi di Beranda). Gaya mengikuti sistem desain di PRD §6: tema gelap/terang, aksen biru, font Sora/Inter, setiap item ada penjelasan singkat.

> **Keadaan sekarang (v0.9.12).** Bagian Struktur di bawah adalah rancangan awal. Layar yang berjalan (`amier/ui/settings/AmierSettingsScreen.kt`) berisi:
> - **Umum:** Sambung Otomatis, Bahasa. (Pilihan tema sudah dihapus.)
> - **Koneksi:** DNS (preset dan kustom), Aplikasi VPN, Kuota & reset, Best Ping & Ping Stabil, jumlah akun dan skor Load Balance, Dasbor MetaCubeXD, Jeda di WiFi, IPv6, Lewati jaringan lokal, MTU.
> - **Cadangan**, lalu **Aplikasi:** Cek pembaruan otomatis, Tentang & pembaruan, Mode ahli (membuka Setelan lanjutan).

## Struktur

Daftar berkelompok. Tiap baris: judul + 1 baris penjelasan, lalu kontrol (sakelar, pilihan, atau chevron ke layar detail).

### 1. Tampilan
- **Tema** — Gelap / Terang / Ikuti sistem. _"Atur warna aplikasi."_
- **Bahasa** — Indonesia / English. _"Bahasa teks aplikasi."_

### 2. Kuota
- **Batas kuota** — aktif/nonaktif + nilai (mis. 50 GB). _"Kosongkan untuk tanpa batas; tanpa batas, bilah di Beranda disembunyikan."_
- **Tanggal reset bulanan** — pilih tanggal 1–28 / akhir bulan. _"Kapan hitungan bulanan dimulai ulang."_
- **Reset harian** — info (otomatis tengah malam). _"Hitungan harian mulai ulang tiap hari."_
- **Peringatan kuota** — nonaktif / 80% / 90% / 100%. _"Notifikasi saat pemakaian mendekati batas."_
- **Atur ulang hitungan sekarang** — tombol. _"Nolkan catatan kuota (perlu konfirmasi)."_

### 3. Koneksi
- **Kill switch** — sakelar. _"Blokir internet bila VPN terputus."_
- **Auto-connect** — sakelar. _"Sambung otomatis saat aplikasi/HP menyala."_
- **DNS** — pilih preset (mis. Cloudflare, Google, AdGuard) / kustom. _"DNS yang dipakai saat tersambung."_
- **Blokir QUIC** — tidak / video saja (disarankan) / semua UDP 443. _"Paksa sebagian trafik lewat TCP agar rute aturan bekerja."_

### 4. Aplikasi lewat VPN (split tunnel)
- Layar detail: daftar aplikasi dengan sakelar per aplikasi, mode **sertakan** atau **kecualikan**. _"Pilih aplikasi mana yang lewat VPN atau langsung."_

### 5. Hotspot
- **Bagikan via Hotspot** — sakelar. _"Biar HP lain tersambung otomatis lewat Amier Hotspot."_
- **Port SOCKS5 / HTTP** — bawaan 9050 / 9090 (ubah di Mode Lanjutan). _"Alamat yang dipakai aplikasi pendamping."_

### 6. Mode Lanjutan
- Protokol & setelan sing-box lengkap, TUN, sniffing, routing. _"Untuk pengguna tingkat lanjut."_

### 7. Tentang & Pembaruan
- **Versi aplikasi** + **Cek pembaruan** (dari GitHub Releases). _"Lihat versi dan pembaruan terbaru."_
- **Lisensi** — GPL-3.0, kredit NekoBox/SagerNet & MeowBox. _"Aplikasi ini sumber terbuka."_
- **Repo** — tautan ke github.com/amiercassanova-21/Amier-singbox.

## Catatan
- **Config terkunci** (`cslock://`) sudah ada sejak v0.8.0; dibuat dan dibuka dari menu akun, bukan dari Pengaturan.
- **Load Balance**, **Best Ping**, dan **Ping Stabil** dipilih di tab Proxy; interval tes, ambang pindah, jumlah akun, dan cara bagi Load Balance ada di Pengaturan > Koneksi. Mesinnya ada di `libcore/internal/amiercore` (dari repo amier-vpnx) dan `libcore/plugin/autopick`.
