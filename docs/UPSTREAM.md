# Asal kode (upstream)

Amier Singbox adalah fork dari **MeowBox**, yang merupakan turunan NekoBox/SagerNet.

| | |
|---|---|
| Repo hulu | https://github.com/HatsuneMikuUwU/MeowBox |
| Commit dasar | `6c112da84ee73931982709a30965e9756a199a61` |
| Tanggal impor | 2026-12-05 |
| Lisensi | GPL-3.0 (lihat `LICENSE` dan `AUTHORS`) |
| Submodule | `hev-socks5-tunnel` di `3648d5fa5c45f4a7591f9604d15621269e443479` |

Kode diimpor sebagai salinan pohon berkas (tanpa riwayat git hulu). `README.md` hulu diganti dengan README milik repo ini.

## Menarik pembaruan hulu

1. Clone MeowBox dan lihat perubahan sejak commit dasar:
   `git clone https://github.com/HatsuneMikuUwU/MeowBox /tmp/meowbox && git -C /tmp/meowbox log --oneline 6c112da84ee73931982709a30965e9756a199a61..HEAD`
2. Buat patch dari rentang itu dan terapkan ke cabang baru di repo ini:
   `git -C /tmp/meowbox format-patch 6c112da84ee73931982709a30965e9756a199a61..HEAD --stdout > /tmp/hulu.patch` lalu `git am -3 /tmp/hulu.patch`.
3. Selesaikan konflik pada berkas yang sudah di-rebrand (nama paket, ikon, URL update, workflow), lalu perbarui tabel commit dasar di atas.
