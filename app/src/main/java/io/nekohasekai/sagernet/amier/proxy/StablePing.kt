package io.nekohasekai.sagernet.amier.proxy

/** Batas setelan Ping Stabil & Best Ping. Penilaian dan perpindahannya ada di inti (libcore/internal/amiercore). */
object StablePing {
    fun clampIntervalMinutes(v: Int): Int = v.coerceIn(1, 30)
    fun clampSwitchPercent(v: Int): Int = v.coerceIn(5, 50)
    fun clampMaxMembers(v: Int): Int = v.coerceIn(3, 30)
}
