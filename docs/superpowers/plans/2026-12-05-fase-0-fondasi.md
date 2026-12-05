# Fase 0 — Fondasi: Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Repo Amier-singbox berisi kode MeowBox yang sudah di-rebrand (nama, paket, ikon, update-check, ABI) dan GitHub Actions menghasilkan APK debug arm64-v8a yang bisa dipasang.

**Architecture:** Salin pohon kode MeowBox (commit hulu `6c112da84ee73931982709a30965e9756a199a61`) ke repo ini, tanpa riwayat git hulu, dan submodule `hev-socks5-tunnel` dipasang ulang di pin yang sama. Rebranding sengaja minimal: hanya `applicationId`, nama aplikasi, ikon, URL update, dan ABI. Namespace Kotlin `io.nekohasekai.sagernet` dan seluruh UI lama **tidak disentuh**. UI diganti di Fase 1.

**Tech Stack:** Gradle Kotlin DSL, Android (Compose), Go/gomobile (libcore sing-box), ndk-build (hev-socks5-tunnel), GitHub Actions.

**Spec:** `docs/PRD-Amier-Singbox.md` (§5, §6, §10, §13 Fase 0, §14).

## Global Constraints

- Paket aplikasi: `com.amier.singbox`. Nama aplikasi: `Amier Singbox`.
- Android 7.0+ (minSdk bawaan MeowBox tidak diturunkan/dinaikkan).
- ABI: **arm64-v8a saja**.
- Lisensi GPL-3.0: `LICENSE` dan `AUTHORS` hulu tetap ada; kredit NekoBox/SagerNet & MeowBox.
- Repo update dalam aplikasi: `amiercassanova-21/Amier-singbox`.
- Berkas rahasia (keystore, `local.properties`) tidak boleh di-commit.
- Perubahan bedah: hanya yang tercantum di tugas; tidak mengubah fungsi lain.

## Review Focus

1. **Update dalam aplikasi menunjuk repo lain** — bila URL masih ke MeowBox, pengguna bisa ditawari APK paket `moe.meowbox.android`. Diharapkan: semua URL rilis/API menunjuk `amiercassanova-21/Amier-singbox` (dicek di Task 3).
2. **Terpasang berdampingan dengan MeowBox** — paket berbeda, keduanya harus bisa terpasang bersamaan. Diharapkan: manifest APK memuat `com.amier.singbox` (dicek di Task 4).
3. **APK memuat ABI lain** — split/gomobile/hevtun yang masih multi-ABI memperbesar APK dan memperlambat CI. Diharapkan: hanya `lib/arm64-v8a/` di APK (dicek di Task 4).
4. **CI gagal karena secret kosong** — repo baru belum punya `LOCAL_PROPERTIES`/keystore. Diharapkan: build debug tetap jalan tanpa secret (dicek di Task 4).
5. **Upgrade debug → rilis bertanda tangan** — tanda tangan berbeda mencegah pembaruan. Diharapkan: dicatat sebagai langkah keystore untuk rilis (catatan di laporan akhir, bukan kode).

---

### Task 1: Impor kode MeowBox ke repo

**Files:**
- Create: seluruh pohon MeowBox di akar repo (kecuali `.git`, `README.md`)
- Create: `docs/UPSTREAM.md`
- Modify: `.gitmodules` (dari hulu)
- Keep: `README.md`, `CLAUDE.md`, `docs/*` milik repo ini

**Interfaces:**
- Produces: struktur repo identik dengan hulu di commit `6c112da`, submodule `hev-socks5-tunnel` di `3648d5fa5c45f4a7591f9604d15621269e443479`.

- [ ] **Step 1:** Salin pohon hulu dengan `rsync -a --exclude .git --exclude README.md <MeowBox>/ <repo>/`.
- [ ] **Step 2:** Pasang submodule: `git submodule add https://github.com/heiher/hev-socks5-tunnel hev-socks5-tunnel` lalu checkout `3648d5fa5c45f4a7591f9604d15621269e443479` dan `git add hev-socks5-tunnel`.
- [ ] **Step 3:** Tulis `docs/UPSTREAM.md`: URL hulu, commit `6c112da84ee73931982709a30965e9756a199a61`, tanggal 2026-12-05, lisensi GPL-3.0, cara menarik pembaruan hulu.
- [ ] **Step 4: Verifikasi** — `diff -rq --exclude=.git --exclude=README.md --exclude=hev-socks5-tunnel <MeowBox> <repo>` hanya melaporkan berkas milik repo ini (`CLAUDE.md`, `docs`); `git submodule status` menampilkan `3648d5f`.
- [ ] **Step 5: Commit** — `chore: impor kode MeowBox (6c112da) sebagai basis fork`.

### Task 2: Identitas & ABI

**Files:**
- Modify: `nb4a.properties` (PACKAGE_NAME, VERSION_NAME, PRE_VERSION_NAME, VERSION_CODE)
- Modify: `app/src/main/res/values/strings.xml:3` (`app_name`)
- Modify: `buildSrc/src/main/kotlin/Helpers.kt` (blok `splits.abi.include`)
- Modify: `buildScript/lib/core/get_source_env.sh:12` (`CORE_TARGET`)
- Modify: `buildScript/compile-hevtun.sh:32` (`ABIS`)

**Interfaces:**
- Produces: `PACKAGE_NAME=com.amier.singbox`, `VERSION_NAME=0.1.0`, `PRE_VERSION_NAME=pre-0.1.0`, `VERSION_CODE=1`; APK split hanya `arm64-v8a`; `CORE_TARGET="android/arm64"`; `ABIS="arm64-v8a"`.

- [ ] **Step 1:** Ubah nilai-nilai di atas persis seperti tertulis; `app_name` → `Amier Singbox`; `include("arm64-v8a")`.
- [ ] **Step 2: Verifikasi** — `grep` tiap nilai baru ada, dan `grep -rn "armeabi-v7a\|x86" buildSrc/src/main/kotlin/Helpers.kt buildScript/compile-hevtun.sh` tidak lagi mencocokkan baris `include(...)`/`ABIS=`.
- [ ] **Step 3: Commit** — `feat: identitas Amier Singbox (com.amier.singbox) dan ABI arm64-v8a saja`.

### Task 3: Ikon peluncur & update dalam aplikasi

**Files:**
- Modify: `app/src/main/res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/ic_launcher.png`, `ic_launcher_foreground.png`, `ic_launcher_background.png` (ukuran sama dengan berkas hulu)
- Modify: `app/src/main/java/io/nekohasekai/sagernet/utils/AppUpdateManager.kt` (URL API rilis, URL halaman rilis, nama berkas cadangan, User-Agent)

**Interfaces:**
- Consumes: logo burung hantu PNG transparan (versi penuh, tanpa pinggiran stiker — PRD §6).
- Produces: ikon adaptif dengan latar `#0D1120` dan burung hantu di zona aman (±66% tengah).

- [ ] **Step 1:** Buat ulang ikon dengan Python/PIL dengan ukuran setiap berkas sama persis dengan hulu: foreground = burung hantu dipusatkan di 66% kanvas (transparan); background = warna solid `#0D1120`; `ic_launcher.png` = gabungan keduanya dengan sudut membulat.
- [ ] **Step 2:** Di `AppUpdateManager.kt` ganti `HatsuneMikuUwU/MeowBox` → `amiercassanova-21/Amier-singbox` (API & halaman tag), `"MeowBox-${release.tagName}.apk"` → `"AmierSingbox-${release.tagName}.apk"`, User-Agent `MeowBox/` → `AmierSingbox/`.
- [ ] **Step 3: Verifikasi** — `grep -n "MeowBox" app/src/main/java/io/nekohasekai/sagernet/utils/AppUpdateManager.kt` kosong; ukuran tiap PNG baru sama dengan hulu (cek dengan PIL).
- [ ] **Step 4: Commit** — `feat: ikon burung hantu dan update dalam aplikasi ke repo Amier-singbox`.

### Task 4: Workflow CI & bukti APK

**Files:**
- Modify: `.github/workflows/ci.yml` (pemicu, nama artefak, cache hevtun arm64 saja)
- Modify: `.github/workflows/release.yml` (nama artefak/berkas/judul rilis, cache hevtun arm64 saja)
- Delete: `.github/workflows/preview.yml` (pre-release tiap push milik hulu; dipertimbangkan lagi di Fase 4)
- Delete: `.github/workflows/update-hevtun.yml` (PR otomatis mingguan milik hulu; di luar cakupan)

**Interfaces:**
- Produces: workflow `CI` yang jalan pada `workflow_dispatch` dan `push` ke `main` (abaikan `docs/**`, `**.md`), menghasilkan artefak `AmierSingbox-v0.1.0-debug` berisi `AmierSingbox-v0.1.0-arm64-v8a-debug.apk`.

- [ ] **Step 1:** Ubah semua `MeowBox-` → `AmierSingbox-` di kedua workflow; judul rilis `"Amier Singbox $RELEASE_TAG"`; daftar cache hevtun hanya baris `arm64-v8a`.
- [ ] **Step 2:** Hapus `preview.yml` dan `update-hevtun.yml`.
- [ ] **Step 3: Verifikasi lokal** — semua workflow diparse YAML tanpa error (`python3 -c "import yaml,sys;[yaml.safe_load(open(f)) for f in sys.argv[1:]]" .github/workflows/*.yml`) dan `grep -rn MeowBox .github` kosong.
- [ ] **Step 4: Commit & push** — `ci: build Amier Singbox arm64 di GitHub Actions`.
- [ ] **Step 5: Verifikasi di GitHub** — `gh run watch` sampai `CI` selesai **success**; unduh artefak; APK yang dihasilkan: (a) `unzip -l` hanya menunjukkan `lib/arm64-v8a/`, (b) `AndroidManifest.xml` biner memuat string UTF-16 `com.amier.singbox`.
- [ ] **Step 6:** Bila gagal → superpowers:systematic-debugging; perbaiki penyebab, ulangi Step 5.
