<div align="center">
  <h1>Amier Singbox</h1>
  <p><strong>Aplikasi VPN Android berbasis sing-box — minimalis, modern, dengan kuota tersimpan dan hotspot mudah.</strong></p>
  <p>
    <img src="https://img.shields.io/badge/Android-7.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 7.0+" />
    <img src="https://img.shields.io/badge/License-GPL--3.0-orange?style=for-the-badge" alt="GPL-3.0" />
  </p>
</div>

---

Amier Singbox memakai **mesin sing-box lengkap** dengan **identitas dan UI baru**, memadukan fitur khas Amier VPN: kuota harian/bulanan yang tetap tersimpan, hotspot yang menyambung otomatis lewat aplikasi pendamping, dan Host to IP. Dibangun sebagai fork MeowBox (UI diganti total, core dipakai ulang).

## Unduh

APK resmi ada di [GitHub Releases](https://github.com/amiercassanova-21/Amier-singbox/releases/latest). Pilih `arm64-v8a` untuk HP 64-bit (kebanyakan HP sekarang) atau `armeabi-v7a` untuk HP 32-bit. Pembaruan juga bisa dicek dari dalam aplikasi.

## Fitur

- Mesin sing-box: VLESS, VMess, Trojan, Hysteria2, WireGuard/AmneziaWG, dan protokol lain. Setelan teknis tersembunyi sampai **Mode ahli** dinyalakan.
- Cara pilih akun: Manual, **Best Ping**, **Ping Stabil**, dan **Load Balance**.
- **Kuota tersimpan** harian & bulanan, batas opsional, dan grafik pemakaian.
- **Hotspot**: HP tamu tersambung lewat aplikasi pendamping.
- **Host to IP**, dasbor **MetaCubeXD**, impor lewat link, QR, langganan, atau file.
- **Config terkunci** (`cslock://`), kompatibel dengan Amier VPN.
- Preset DNS, widget, jeda di WiFi, cadangan ke file atau WebDAV.
- Bahasa Indonesia & Inggris.

## Dokumen

- [docs/RILIS.md](docs/RILIS.md): cara merilis.
- [docs/PRD-Amier-Singbox.md](docs/PRD-Amier-Singbox.md) dan [docs/Pengaturan.md](docs/Pengaturan.md): rancangan awal, dengan catatan perubahan.

## Lisensi & kredit

GPL-3.0 ([LICENSE](LICENSE), [NOTICE](NOTICE)). Berbasis MeowBox (HatsuneMikuUwU/MeowBox), turunan NekoBox/SagerNet. Aplikasi pendamping hotspot: [apk-cassanova-tunnel](https://github.com/amiercassanova-21/apk-cassanova-tunnel).
