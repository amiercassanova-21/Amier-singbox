package io.nekohasekai.sagernet.amier.ui.shell

/**
 * Tujuan tombol kembali: tab dan layar Pengaturan Amier → Beranda; layar lain kembali ke
 * layar asal pembukanya ([origin]: Alat, Pengaturan, atau Beranda).
 */
fun <T> backTarget(current: T, home: T, settings: T, inBottomBar: Boolean, origin: T): T =
    if (inBottomBar || current == settings) home else origin
