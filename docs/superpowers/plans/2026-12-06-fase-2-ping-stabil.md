# Fase 2d — Ping Stabil

Mengikuti PRD §8.2 (keputusan pemilik): memilih akun ping rendah yang **jarang melonjak**, tanpa ubah core.

## Cara kerja
- Berjalan di proses VPN selama tersambung dan mode = Ping Stabil (dibaca ulang tiap putaran, jadi berhenti sendiri bila mode diganti).
- Tiap **3 menit** (hanya saat layar menyala, untuk hemat kuota & baterai): URL test (`TestInstance`) ke akun terpilih + anggota filter profil (maks. **10**). Simpan **5 sampel terakhir** per akun; sampel > 10 menit dibuang. Hasil tes disimpan per kolom (status/ping/error) agar tidak menimpa edit profil.
- Pilihan akun dari luar layar Proxy (pintasan, layar lama, dasbor) → mode otomatis jadi Manual.
- **Skor** = rata-rata ping sukses + **jitter** (rata-rata selisih mutlak antar sampel sukses berurutan) + **penalti hilang** (500 ms × proporsi gagal). Akun layak dipilih bila punya ≥ 3 sampel dan minimal 1 sukses.
- **Pindah hanya bila jelas lebih baik:** kandidat terbaik dipilih bila akun sekarang tidak layak/tidak ada di daftar, atau skor kandidat < 85% skor akun sekarang (selisih > 15%).
- Pindah = `selectedProxy` diganti lalu `reloadService()` (grup selector MeowBox berpindah tanpa putus; selain itu tersambung ulang singkat).
- Memilih kartu sendiri saat Ping Stabil → mode jadi Manual (sama seperti Best Ping/Load Balance).
- Angka ambang tidak dibuat bisa diatur dulu (YAGNI); tercatat di sini sebagai nilai bawaan.

## Tes
`StablePingTest`: skor (rata-rata, jitter, penalti gagal), kelayakan, pemilihan dengan ambang 15%, penggantian bila akun sekarang gagal, jendela 5 sampel.
