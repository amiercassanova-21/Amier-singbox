# Aturan kerja repo — Amier Singbox

Panduan untuk sesi Claude Code mana pun yang bekerja di repo ini. Lihat PRD di `docs/PRD-Amier-Singbox.md` (khususnya §13 Peta fase dan §14 Metode kerja) dan `docs/Pengaturan.md`.

## Yang dibangun
Aplikasi VPN Android berbasis sing-box, fork MeowBox dengan **UI baru** (Compose) dan **core dipakai ulang**. Paket `com.amier.singbox`. Lisensi **GPL-3.0** (kredit NekoBox/SagerNet & MeowBox). Target Android 7.0+, **arm64-v8a** dan **armeabi-v7a**. Bahasa id + en.

## Prinsip wajib saat menulis/mengedit kode (karpathy-guidelines)
- Ubah **hanya yang diminta**; jangan sentuh fungsi lain yang sudah jalan. Setelah mengedit, cek ulang agar fungsi lain tidak rusak.
- Kode seminimal mungkin; tanpa fitur/abstraksi/konfigurasi yang tidak diminta.
- Nyatakan asumsi; bila ada beberapa tafsiran, sampaikan dulu — jangan memilih diam-diam.
- Tetapkan kriteria sukses yang terukur; **uji dulu (cek error) sebelum menyatakan selesai** — tunjukkan bukti.

## Alur kerja (superpowers)
- Pekerjaan kreatif/fitur baru → **brainstorming** dulu.
- Tugas multi-langkah → **writing-plans** sebelum kode.
- Fitur/perbaikan → **test-driven-development**.
- Bug/kegagalan → **systematic-debugging** (tanggapi cepat, jangan muter-muter; ingat kesalahan terdahulu).
- Sebelum mengaku selesai → **verification-before-completion**.
- Sebelum menggabungkan pekerjaan besar → **requesting-code-review**.

## Preferensi pemilik proyek
- Perintah VPS diberikan **lengkap** (full command, bukan contoh sebagian).
- Langkah terperinci dari awal sampai akhir; minim pertanyaan susulan.
- Dahulukan yang diminta, baru saran penyempurnaan; jawaban berbasis riset & perbandingan.
- Sebelum perubahan baru: beri saran/pilihan (hasil riset) dulu, baru dikerjakan.

## Build & rilis
- Build lewat **GitHub Actions** (libcore lalu APK); keystore di GitHub Secrets. Pemilik memicu build dari HP.
- Rilis via **GitHub Releases**; aplikasi punya cek pembaruan dalam aplikasi.
- Jangan commit berkas rahasia (keystore, `.env`, kredensial).
