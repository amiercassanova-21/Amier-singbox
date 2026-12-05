# Fase 2b — Pengaturan versi Amier + DNS preset

**Disetujui pemilik (6 Des 2026):** pendekatan A — layar Pengaturan baru gaya Amier berisi setelan yang sering dipakai, plus baris "Semua setelan lanjutan" ke layar Pengaturan MeowBox (tidak ada setelan yang hilang).

## Isi layar (ikon ⚙ di Beranda)
- **Umum:** Sambung otomatis (`persistAcrossReboot`), Tampilan & bahasa (lembar Tampilan yang sudah ada — berisi bahasa).
- **Koneksi:** DNS (preset: Google, Cloudflare, AdGuard (blokir iklan), Quad9, Kustom → isi `remoteDns`), Aplikasi lewat VPN, Kuota & reset, Dasbor MetaCubeXD (Clash API).
- **Aplikasi:** Cek pembaruan otomatis (`AppUpdateManager.KEY_AUTO_CHECK`), Tentang & pembaruan.
- **Semua setelan lanjutan** → layar Pengaturan MeowBox.
- Ubah DNS / Clash API saat VPN jalan → VPN dimuat ulang otomatis + pesan singkat.
- Kembali dari layar ini → Beranda.

## DNS preset (DoH, alamat untuk sing-box `remoteDns`)
| Preset | Alamat |
|---|---|
| Google (bawaan MeowBox) | https://dns.google/dns-query |
| Cloudflare | https://cloudflare-dns.com/dns-query |
| AdGuard (blokir iklan) | https://dns.adguard-dns.com/dns-query |
| Quad9 | https://dns.quad9.net/dns-query |
| Kustom | isian bebas (nilai lain dianggap Kustom) |

## Tes
`DnsPresetTest`: pencocokan alamat → preset (termasuk spasi/garis miring di akhir), nilai lain → Kustom.
