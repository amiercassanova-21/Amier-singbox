package io.nekohasekai.sagernet.amier.ui.shell

/**
 * Riwayat layar untuk tombol kembali: tiap layar kembali ke layar pembukanya, bertahap sampai tab asal.
 * Pindah ke tab bawah memulai dari awal.
 */
fun <T> pushBack(stack: List<T>, current: T, target: T, targetIsTab: Boolean): List<T> = when {
    targetIsTab -> emptyList()
    target == current -> stack
    else -> stack + current
}
