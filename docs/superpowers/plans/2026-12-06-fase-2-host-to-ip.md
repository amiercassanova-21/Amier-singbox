# Fase 2c — Host to IP

**Arahan pemilik (6 Des 2026):** lanjutkan sisa Fase 2 dan langsung rilis tiap bagian sampai selesai, tanpa tahap uji APK debug.

Meniru alat Host to IP Amier VPN (`HostToIpActivity`/`HostLookup`): isian banyak host (baris/koma/spasi, maks. 20), sumber DNS: **DNS operator** (jaringan HP), **Cloudflare DoH**, **Google DoH**; hasil per host (IPv4 dulu lalu IPv6, waktu ms, "tidak ditemukan"/"gagal jaringan"), ketuk IP untuk salin, salin semua, riwayat 10 pencarian.

Perbedaan dengan Amier VPN: di sing-box aplikasi ini ikut lewat VPN dan FakeDNS aktif, jadi pencarian "DNS operator" saat VPN tersambung ikut lewat VPN (Android tidak mengizinkan aplikasi di dalam VPN memakai DNS jaringan fisik) — layar menampilkan catatan dan menyarankan Cloudflare/Google; IP FakeDNS (198.18.0.0/15, fc00::/18) ditandai. Pencarian maks. 4 host sekaligus. Layar baru `HOST_TO_IP` dari tab Alat (label "Segera" dihapus).

Tes: `HostLookupTest` (normalisasi host, pemisahan & batas 20, URL DoH, jawaban DoH, riwayat, deteksi IP FakeDNS).
