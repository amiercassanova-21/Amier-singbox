# PRD — Amier Singbox

**Dokumen:** Product Requirements Document
**Produk:** Amier Singbox (aplikasi VPN Android berbasis sing-box)
**Paket:** `com.amier.singbox`
**Repo:** https://github.com/amiercassanova-21/Amier-singbox
**Versi dokumen:** 1.0 · 2026-12-05
**Status:** Disetujui untuk mulai pengerjaan (fondasi desain final)

> Catatan: layar sekunder (Pengaturan dan layar detail di balik tiap alat) dirinci sebagai teks di PRD ini, bukan mockup. Detail Pengaturan ada juga di dokumen terpisah `docs/Pengaturan.md`.

---


> **31 Des 2026:** dasbor MetaCubeXD dan Clash API dihapus dari aplikasi atas keputusan pemilik proyek. Penggantinya layar Koneksi dan Aturan buatan sendiri. Bagian MetaCubeXD di bawah ini hanya riwayat.

## 1. Ringkasan

Amier Singbox adalah aplikasi VPN Android yang memakai **mesin sing-box lengkap** (seperti MeowBox), dipadukan dengan fitur-fitur khas **Amier VPN** (kuota tersimpan, hotspot mudah, Host to IP), dengan **identitas dan UI baru** yang minimalis-modern. Dibangun sebagai **fork MeowBox** (UI diganti total, core dipakai ulang), dirilis lewat GitHub Releases dengan build otomatis GitHub Actions.

## 2. Tujuan & alasan

- Punya aplikasi sing-box dengan identitas sendiri, bukan sekadar MeowBox yang diganti nama, dan bukan tampilan Amier VPN.
- UI minimalis, modern, mudah dipakai, tidak membosankan; setiap fitur ada penjelasan singkat kegunaannya.
- Membawa fitur Amier VPN yang paling berguna ke atas mesin sing-box yang lebih kaya protokol.

## 3. Sasaran & non-sasaran

**Sasaran (Tahap 1 / MVP)**
- Mesin sing-box dengan isian protokol lengkap.
- Mode pemilihan akun: Manual (default), Best Ping, Ping Stabil.
- Kuota harian & bulanan yang **tersimpan permanen** (tidak reset tiap sambung), dengan reset harian/bulanan dan tanggal reset yang bisa diatur; batas kuota opsional.
- Hotspot mudah dengan aplikasi pendamping (HP tamu tersambung otomatis).
- Host to IP.
- Dashboard ala MetaCubeXD (tertanam).
- Impor akun: tempel link, QR, URL langganan, file `.json`.
- Pintasan cepat di Beranda: MetaCubeXD, Menu jaringan seluler, Lanjutan.
- Tema gelap & terang; bahasa Indonesia & Inggris.

**Sasaran (Tahap 2)**
- Penyempurnaan **Load Balance** (dasar sudah ada di Fase 1 memakai balancer bawaan MeowBox; lihat §8.2).
- Fitur **Config terkunci** (selesai di v0.8.0).

**Non-sasaran**
- Converter config web (`singbox.cassanova.my.id`) **tidak** dimasukkan ke aplikasi. Impor cukup lewat link/langganan/QR/file.
- Tidak meniru tampilan Amier VPN maupun MeowBox.
- Tidak mendukung banyak arsitektur ABI pada tahap awal (lihat §10).

## 4. Pengguna & perangkat

- Pengguna utama: pengguna tunneling/VPN di Indonesia yang memakai akun VLESS/VMess/Trojan/Hysteria2 dari langganan atau manual.
- Perangkat target: **Android 7.0+**, **arm64-v8a** dan **armeabi-v7a** (sejak v0.9.8).
- Pengembang hanya memakai HP; build dilakukan oleh GitHub Actions, bukan di perangkat lokal.

## 5. Pendekatan teknis

**Pendekatan A (dipilih): Fork MeowBox, UI diganti total.**
- Bagian yang **dipakai ulang** dari MeowBox: core Go (`libcore`/sing-box beserta tambalannya), basis data (Room), parser langganan/akun, dan alur build core.
- Bagian yang **diganti total**: seluruh lapisan UI (Jetpack Compose baru sesuai desain Amier Singbox).
- Fitur Amier ditanam di atas sing-box (satu core saja), bukan menjalankan core kedua.

**Lisensi:** MeowBox GPL-3.0, maka repo Amier Singbox **wajib publik dan GPL-3.0**, dengan kredit ke NekoBox/SagerNet dan MeowBox. Nama, ikon, dan nama paket diganti total (`com.amier.singbox`).

**Pemeliharaan:** perubahan pada core disimpan sebagai patch terpisah agar mudah menarik pembaruan sing-box dari hulu.

## 6. Identitas & sistem desain

- **Nama:** Amier Singbox · **wordmark:** `amier·singbox`.
- **Logo:** burung hantu biru 3D, dipakai versi **stiker** (pinggiran putih mengikuti lekuk gambar), bukan berlatar kotak/lingkaran. Versi penuh dipakai untuk ikon peluncur (Android memotong sendiri jadi bentuk sistem).
- **Tema gelap (utama):** latar `#0D1120`, kartu `#151A2E`, dock `#1C2340` (garis `#2A3358`), teks `#E8ECF6`, teks redup `#8E97B0`.
- **Tema terang:** latar `#F4F6F9`, kartu `#FFFFFF` (garis `#EAEEF3`), teks `#121A23`, teks redup `#5B6775`.
- **Warna aksen:** biru langit `#7CC8FF` (gelap) / `#1373B5` (terang) — diambil dari warna logo. Status terhubung: hijau mint `#6EE7A8` (gelap) / `#15803D` (terang).
- **Warna grafik (diredam, tidak mencolok):** unduh `#6E93C7`, unggah `#6E9A86` (gelap); unduh `#1373B5`, unggah `#15803D` (terang).
- **Font:** Sora (judul & angka), Inter (isi).
- **Gaya:** sudut membulat, garis tipis, tanpa gradasi berlebihan/efek blur; satu warna aksen saja.

## 7. Struktur aplikasi & navigasi

Navigasi bawah **3 tab** dengan ikon + label: **Beranda · Proxy · Alat**. Tab "Profil" dihapus; fungsinya masuk ke Proxy (dropdown Profil) dan ke menu tambah-akun (titik tiga). "Dock sambung" (server + status + tombol Sambung/Putus) tampil di bawah pada Beranda dan Proxy, di atas navigasi.

### 7.1 Beranda
Fokus utama = **kuota**.
- **Header:** logo + wordmark + ikon Pengaturan.
- **Kartu kuota (hero):** angka besar **Hari ini** (kiri), angka kecil **Bulan ini** (kanan), badge status Terhubung/Tidak aktif. Bilah progres berlabel "Bulan ini · terpakai / batas" bila batas diatur; bila tidak ada batas, bilah disembunyikan dan hanya tampil angka (lihat §8.4). Keterangan: "reset tgl N · tetap tercatat walau diputus".
- **Grafik kecepatan (lebar):** dua garis — unduh & unggah — dengan keterangan warna dan angka ↓/↑ (rata kanan, berdampingan). Saat terputus grafik disembunyikan.
- **Tile status (2×2):** Mode grup, IP keluar, DNS, Profil.
- **Pintasan cepat (3):** MetaCubeXD, Menu jaringan seluler, Lanjutan. Ini jalan pintas ke fitur yang biasanya ada di Pengaturan.
- **Dock sambung** + navigasi.

### 7.2 Proxy
- **Header:** judul "Proxy" + tombol Tes ping semua akun + **menu titik tiga** (Tempel link, Pindai QR, URL langganan, Impor file `.json`, Perbarui langganan).
- **Dua dropdown berdampingan:**
  - **Mode pemilihan** (default **Manual**) → daftar menurun: Manual, Best Ping, Ping Stabil, Load Balance. Penjelasan singkat berubah sesuai mode.
  - **Profil** (default **Semua profil**) → daftar menurun: Semua profil lalu profil yang ditambahkan (manual atau langganan).
- **Grid kartu akun (2 kolom):** nama, ISP, protokol, ping (warna: hijau <60 ms, kuning 60–99 ms, merah ≥100 ms), penanda akun aktif.
- **Dock sambung** + navigasi.

### 7.3 Alat
- **Kartu Hotspot** (menonjol): sakelar, jumlah perangkat tersambung, alamat SOCKS5.
- **Daftar beikon:** Host to IP, Dashboard (MetaCubeXD), Kuota & reset, Tes kecepatan, Aplikasi lewat VPN, Mode Lanjutan.
- Navigasi.

### 7.4 Pengaturan (rincian di `docs/Pengaturan.md`)
*(Fase 2b, 6 Des 2026: dibuat ringkas — Umum (Sambung otomatis, Tampilan & bahasa), Koneksi (DNS preset Google/Cloudflare/AdGuard/Quad9/Kustom, Aplikasi lewat VPN, Kuota & reset, Dasbor MetaCubeXD), Aplikasi (Cek pembaruan otomatis, Tentang & pembaruan), plus "Semua setelan lanjutan" ke layar Pengaturan MeowBox agar tidak ada setelan yang hilang.)* Diakses dari ikon gerigi di Beranda. Berisi: Tampilan (tema gelap/terang/ikuti sistem, bahasa id/en), Kuota (batas, tanggal reset, peringatan), Koneksi (Kill switch, auto-connect, DNS preset, QUIC), Aplikasi lewat VPN (split tunnel), Hotspot, Tentang & Pembaruan.

## 8. Rincian fitur

### 8.1 Mesin sing-box
- Protokol sing-box lengkap diteruskan dari MeowBox. Protokol & setelan yang jarang dipakai **disembunyikan di "Mode Lanjutan"** agar UI utama tetap bersih.

### 8.2 Mode pemilihan akun
- **Manual (default):** pengguna memilih akun sendiri (sing-box `selector`).
- **Best Ping:** selalu memakai ping terkecil saat tes; dicek ulang berkala (sing-box `urltest`).
- **Ping Stabil (fitur khas):** memilih akun ping rendah yang **jarang melonjak**. Dapat dibuat tanpa mengubah core:
  - Tes ping tiap akun beberapa kali secara berkala.
  - Skor = rata-rata ping + penalti untuk jitter (lonjakan) + penalti untuk paket hilang.
  - Pilih skor terbaik; **pindah akun hanya bila kandidat baru jelas lebih baik** (ambang bawaan: selisih skor > 15%) agar tidak bolak-balik berganti.
  - Semua angka ambang bisa diubah di Mode Lanjutan.
  - *(Dibuat di Fase 2d, 6 Des 2026: tes tiap 3 menit saat layar menyala, maks. 10 akun, 5 sampel terakhir, skor = rata-rata + jitter + 500 ms × proporsi gagal, pindah bila > 15% lebih baik. Ambang belum bisa diatur — nilai bawaan dulu.)*
- **Load Balance (dasar di Fase 1):** membagi koneksi bergiliran ke beberapa akun. Ternyata MeowBox **sudah punya** balancer bawaan (round-robin, `libcore/plugin/balancer`), jadi Fase 1 memakainya lewat grup internal "Amier Otomatis". Penyempurnaan (bobot, strategi lain) tetap di Tahap 2 bila diperlukan. *(Keputusan K7, Fase 1.)*

### 8.3 Kuota tersimpan (fitur khas)
- Trafik dicatat ke basis data per tanggal tiap beberapa detik, sehingga **kuota harian & bulanan tetap tersimpan** meski aplikasi ditutup atau HP restart (berbeda dengan penghitung yang mulai dari nol tiap sambung).
- **Reset harian** (tiap tengah malam) dan **reset bulanan** (tanggal bisa diatur, mis. tanggal 1 atau mengikuti tanggal paket).
- **Peringatan batas kuota** (mis. notifikasi saat mencapai 80%).
- **Pembagian fase (K2):** pencatatan permanen & tampilan Hari ini / Bulan ini sudah ada di **Fase 1**; batas, reset yang bisa diatur, dan peringatan di **Fase 2**. Kuota = trafik yang lewat VPN (proxy + langsung) *(K6)*.

### 8.4 Batas kuota (opsional)
- **Diputuskan 6 Des 2026 (Fase 2a):** batas **harian dan bulanan** (keduanya opsional), **tanggal reset bulanan 1–31** (bulan pendek → hari terakhir), **notifikasi sekali di 80% dan 100%** per hari/periode, sakelar **"Putus otomatis di 100%"** (bawaan mati, sekali per periode), dan tombol **"Reset hitungan sekarang"** (riwayat per hari tetap tersimpan). Diatur di layar **Kuota & reset** (tab Alat, atau ketuk kartu kuota di Beranda).
- Batas kuota (mis. 50 GB) **ditetapkan pengguna sendiri** di Pengaturan → Kuota, bukan dari aplikasi.
- **Dengan batas:** kartu kuota menampilkan bilah persentase + "terpakai / batas".
- **Tanpa batas:** bilah disembunyikan; hanya angka pemakaian Hari ini / Bulan ini yang tampil.

### 8.5 Hotspot (fitur khas, pola Amier VPN)
- **Dibuat di Fase 2e (6 Des 2026):** sakelar Bagikan via Hotspot (bawaan mati) → proxy tanpa login SOCKS5 9050 & HTTP 9091 (khusus perangkat jaringan lokal; loopback & alamat publik ditolak) + pengumuman NSD `_amiertether._tcp.` agar Amier Hotspot (`com.amier.tether`) menemukan HP ini otomatis; layar menampilkan alamat hotspot & isian untuk aplikasi lain.
- Saat tersambung, aplikasi membuka proxy di jaringan hotspot: **SOCKS5 di port 9050** dan **HTTP di port 9090** (tanpa password), dan mengumumkan diri lewat NSD dengan tipe layanan **`_amiertether._tcp.`**.
- **Aplikasi pendamping** yang sudah ada (`amiercassanova-21/apk-cassanova-tunnel`, modul `tether` / `com.amier.tether`) menemukan HP induk otomatis (gateway hotspot + NSD), menyalakan VPN di HP tamu, dan meneruskan trafik ke HP induk — **HP tamu tersambung otomatis tanpa setel proxy manual**.
- Beranda & Alat menampilkan status Hotspot: aktif, jumlah perangkat, alamat SOCKS5.

### 8.6 Host to IP
- **Dibuat di Fase 2c (6 Des 2026):** meniru alat Amier VPN — banyak host sekaligus (maks. 20), sumber DNS operator / Cloudflare DoH / Google DoH, ketuk IP untuk salin, salin semua, riwayat 10 pencarian. Saat VPN tersambung, DNS operator ikut lewat VPN (batasan Android) sehingga ada catatan untuk memakai Cloudflare/Google; IP FakeDNS ditandai.
- Alat untuk mengubah nama host menjadi alamat IP, dengan tombol untuk mengganti alamat server akun dengan IP tersebut.

### 8.7 Dashboard
- Dashboard **MetaCubeXD tertanam offline** di dalam APK (bukan halaman web eksternal), diakses lewat Clash API lokal (127.0.0.1) untuk memantau koneksi dan grup proxy.

### 8.8 Impor akun
- Tempel link (vless/vmess/trojan/hysteria2), Pindai QR, URL langganan (perbarui otomatis), Impor file `.json`. Converter web **tidak** dimasukkan.

### 8.9 Pintasan Beranda
- **MetaCubeXD:** buka dasbor pemantau koneksi & trafik (perlu Clash API aktif; bila belum, muncul pesan untuk mengaktifkannya di Pengaturan).
- **Menu jaringan seluler:** buka diagnostik jaringan seluler Android & pilihan tipe jaringan.
- *(Diubah 6 Des 2026 atas permintaan pemilik: menggantikan pintasan Kill switch dan Aplikasi lewat VPN. Aplikasi lewat VPN tetap ada di tab Alat; Kill switch tetap bisa diatur di Setelan VPN Android.)*
- **Lanjutan:** buka Mode Lanjutan / Pengaturan.

## 9. Keamanan & privasi
- Dashboard MetaCubeXD hanya dapat diakses dari dalam HP (127.0.0.1) dan memakai secret acak untuk Clash API, agar tidak membocorkan detail server lewat hotspot.
- Fitur **Config terkunci** sudah ada sejak v0.8.0 (`cslock://`). Catatan keterbatasan: sing-box tetap membaca config asli di HP, jadi penguncian tidak bisa 100% aman; pendekatan realistis = enkripsi file config dengan kunci terikat aplikasi, sembunyikan detail server di UI, matikan ekspor/share/QR untuk config terkunci, opsi kedaluwarsa & kunci per perangkat (Device ID).

## 10. Rancangan teknis, build & rilis
- **Bahasa UI:** Kotlin + Jetpack Compose (baru). **Core:** Go (libcore sing-box dari MeowBox).
- **ABI:** arm64-v8a dan armeabi-v7a (sejak v0.9.8). **minSdk:** Android 7.0.
- **Bahasa aplikasi:** Indonesia + Inggris.
- **Build:** GitHub Actions membangun libcore lalu APK; keystore disimpan di GitHub Secrets. Pengembang memicu build dari HP (push/tag), karena tidak memakai PC.
- **Rilis:** GitHub Releases; aplikasi punya **cek pembaruan dari dalam aplikasi**.
- **Struktur repo (usulan):** `app/` (UI Compose), `libcore/` (core + patch), `buildScript/`, `.github/workflows/` (ci, release), `docs/` (PRD & spesifikasi).

## 11. Kriteria uji (acceptance)
1. **Build:** GitHub Actions menghasilkan APK arm64-v8a dan armeabi-v7a yang terpasang di Android 7+ tanpa error.
2. **Sambung dasar:** akun VLESS/VMess/Trojan/Hysteria2 bisa impor (link/QR/langganan/file) dan tersambung; IP keluar berubah.
3. **Mode:** Manual/Best Ping/Ping Stabil berfungsi; Ping Stabil tidak bolak-balik berganti akun pada jaringan stabil (uji dengan data ping bervariasi).
4. **Kuota:** angka harian/bulanan tetap setelah aplikasi ditutup & HP restart; reset harian/bulanan jalan sesuai tanggal; dengan/tanpa batas menampilkan kartu yang benar.
5. **Hotspot:** aplikasi pendamping menemukan HP induk otomatis dan trafik HP tamu lewat HP induk.
6. **Host to IP:** host berubah jadi IP dan bisa dipakai di akun.
7. **Dashboard:** MetaCubeXD terbuka dan menampilkan koneksi aktif.
8. **UI:** tema gelap & terang konsisten; bahasa id/en lengkap; tiap fitur ada penjelasan singkat.

Setiap kode/perintah diuji (cek error) sebelum dinyatakan selesai; perubahan dibuat sekecil mungkin dan tidak merusak fungsi lain.

## 12. Risiko & keputusan terbuka
- **Config terkunci** dan **Load Balance** sudah selesai (v0.8.0; mesin Load Balance diganti di v0.9.11).
- **Hotspot tanpa root** terbatas pada pola proxy + aplikasi pendamping; mode root (otomatis penuh) opsional menyusul.
- Perlu dipastikan lisensi/kredit GPL-3.0 terpasang benar sejak commit awal.

## 13. Peta fase

Pengerjaan dibagi **5 fase**:

- **Fase 0 — Fondasi.** Fork MeowBox ke repo, rebranding (nama, paket `com.amier.singbox`, logo stiker, lisensi/kredit GPL-3.0), kerangka GitHub Actions sampai APK (arm64-v8a) berhasil dibuat.
- **Fase 1 — MVP inti.** UI baru (Beranda, Proxy, Alat) sesuai preview, sambung/putus dasar, impor akun (link/QR/langganan/file), mode **Manual, Best Ping & Load Balance dasar**, dock, **kuota Hari ini / Bulan ini tersimpan (tampilan)**, pintasan Kill switch (buka setelan sistem) & Aplikasi lewat VPN, semua alat MeowBox tetap ada di tab Alat, tema gelap/terang, bahasa id/en.
- **Fase 2 — Fitur khas Amier.** Batas kuota opsional + reset yang bisa diatur + peringatan, **Ping Stabil**, **Hotspot** pendamping, **Host to IP**, DNS preset, Pengaturan lengkap.
- **Fase 3 — Lanjutan.** Penyempurnaan **Load Balance**, **Config terkunci**, mode root hotspot, penyempurnaan. *(Dikerjakan 6 Des 2026, v0.8.0: config terkunci `cslock://` kompatibel Amier VPN, Load Balance dengan failover, sakelar hotspot root di layar Hotspot.)*
- **Fase 4 — Rilis & pemeliharaan.** Cek pembaruan dalam aplikasi, rilis GitHub Releases, pengumuman channel, perbaikan bug.

Garis besar: Fase 0–1 membuat aplikasi jalan & tersambung; Fase 2 menambahkan yang membuatnya "Amier"; Fase 3 fitur berat/berisiko; Fase 4 rilis rutin.

## 14. Metode kerja & prinsip pengembangan

Setiap fase, setiap penulisan kode, dan setiap keputusan mengikuti aturan berikut (lihat juga `CLAUDE.md` di akar repo).

**Prinsip karpathy-guidelines (menulis/meninjau/merombak kode):**
- **Berpikir dulu:** nyatakan asumsi secara eksplisit; bila ada beberapa tafsiran, sampaikan — jangan memilih diam-diam; bila ada cara lebih sederhana, katakan.
- **Sederhana dulu:** kode seminimal mungkin untuk menyelesaikan masalah; tanpa fitur/abstraksi/konfigurasi yang tidak diminta.
- **Perubahan bedah:** sentuh hanya yang perlu; **jangan ubah fungsi lain yang sudah jalan**; ikuti gaya kode yang ada; setelah edit, cek ulang agar fungsi lain tidak rusak.
- **Dikendalikan tujuan:** ubah tugas jadi kriteria sukses yang bisa diverifikasi; uji sampai terbukti lolos.

**Alur superpowers:**
- **Brainstorming** sebelum pekerjaan kreatif/fitur baru (sudah dipakai untuk desain UI ini).
- **Writing-plans** sebelum menyentuh kode untuk tugas multi-langkah.
- **Test-driven-development** saat membuat fitur/perbaikan.
- **Systematic-debugging** saat ada bug/kegagalan — tanggapi cepat, jangan muter-muter.
- **Verification-before-completion** — jalankan verifikasi & tunjukkan bukti sebelum menyatakan "selesai".
- **Requesting-code-review** sebelum menggabungkan pekerjaan besar.

**Preferensi kerja pemilik proyek:**
- Perintah untuk VPS diberikan **lengkap** (full command, bukan placeholder sebagian).
- Berikan langkah terperinci dari awal sampai akhir; minim pertanyaan susulan.
- Uji dulu kode/perintah (cek error) sebelum diberikan.
- Dahulukan apa yang diminta, baru tambahkan saran penyempurnaan.
- Jawaban berbasis riset dari berbagai sumber & perbandingan.
- Sebelum perubahan baru: beri saran/pilihan (hasil riset) dulu, baru dikerjakan.

## 15. Lampiran
- **Preview UI (kanvas):** Beranda (gelap & terang), Proxy, Alat — lihat artefak desain "Amier Singbox — Preview UI".
- **Rujukan fitur/fungsi:** MeowBox (HatsuneMikuUwU/MeowBox). **Rujukan tampilan daftar proxy:** FlClash. **Aplikasi pendamping hotspot:** amiercassanova-21/apk-cassanova-tunnel.
