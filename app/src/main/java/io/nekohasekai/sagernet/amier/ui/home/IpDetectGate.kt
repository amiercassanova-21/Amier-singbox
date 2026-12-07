package io.nekohasekai.sagernet.amier.ui.home

/**
 * Penjaga deteksi IP keluar (dipakai di thread utama): satu deteksi sekaligus, dan hasil dari
 * sesi lama (sebelum diputus) dibuang.
 */
class IpDetectGate {
    private var generation = 0
    private var running: Int? = null

    val busy: Boolean get() = running != null

    /** Token deteksi baru, atau null bila masih ada yang berjalan. */
    fun start(): Int? {
        if (running != null) return null
        running = generation
        return generation
    }

    /** true bila hasil deteksi `token` masih berlaku. */
    fun finish(token: Int): Boolean {
        if (token != generation) return false
        running = null
        return true
    }

    /** Dipanggil saat sambungan berganti: deteksi yang sedang berjalan jadi kedaluwarsa. */
    fun reset() {
        generation++
        running = null
    }
}
