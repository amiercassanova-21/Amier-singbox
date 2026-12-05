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

## Status

Tahap perencanaan & desain. Dokumen:

- **[docs/PRD-Amier-Singbox.md](docs/PRD-Amier-Singbox.md)** — Product Requirements Document lengkap.
- **[docs/Pengaturan.md](docs/Pengaturan.md)** — spesifikasi layar Pengaturan.

## Sorotan fitur (rencana)

- Mesin sing-box: VLESS, VMess, Trojan, Hysteria2, dan protokol lain (setelan jarang dipakai disembunyikan di Mode Lanjutan).
- Mode pemilihan akun: Manual, Best Ping, **Ping Stabil**; Load Balance menyusul.
- **Kuota tersimpan** harian & bulanan (tidak reset tiap sambung), batas opsional, reset bisa diatur.
- **Hotspot** mudah — HP tamu tersambung otomatis lewat aplikasi pendamping.
- **Host to IP**, **Dashboard MetaCubeXD** tertanam, impor via link/QR/langganan/file.
- Tema gelap & terang; Bahasa Indonesia & Inggris.

## Lisensi & kredit

GPL-3.0. Berbasis MeowBox (HatsuneMikuUwU/MeowBox), turunan NekoBox/SagerNet. Aplikasi pendamping hotspot: [apk-cassanova-tunnel](https://github.com/amiercassanova-21/apk-cassanova-tunnel).
