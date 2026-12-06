package io.nekohasekai.sagernet.amier.proxy

import kotlin.math.abs

/**
 * Penilaian mode Ping Stabil (fungsi murni): skor = rata-rata ping sukses + jitter +
 * penalti gagal; pindah akun hanya bila kandidat jelas lebih baik (> 15%).
 */
object StablePing {
    const val WINDOW = 5
    const val MIN_SAMPLES = 3
    const val LOSS_PENALTY_MS = 500.0

    /** Sampel: ping ms, atau -1 bila gagal. null = belum layak (sampel kurang / semua gagal). */
    fun score(samples: List<Int>): Double? {
        if (samples.size < MIN_SAMPLES) return null
        val ok = samples.filter { it > 0 }
        if (ok.isEmpty()) return null
        val mean = ok.average()
        val jitter = if (ok.size < 2) 0.0 else ok.zipWithNext { a, b -> abs(a - b) }.average()
        val loss = (samples.size - ok.size).toDouble() / samples.size
        return mean + jitter + LOSS_PENALTY_MS * loss
    }

    const val DEFAULT_INTERVAL_MIN = 3
    const val DEFAULT_SWITCH_PERCENT = 15
    const val DEFAULT_MAX_MEMBERS = 10

    fun clampIntervalMinutes(v: Int): Int = v.coerceIn(1, 30)
    fun clampSwitchPercent(v: Int): Int = v.coerceIn(5, 50)
    fun clampMaxMembers(v: Int): Int = v.coerceIn(3, 30)

    /** Putaran berikut jatuh tempo bila jeda (setelan saat ini) sudah lewat. */
    fun roundDue(elapsedMs: Long, intervalMinutes: Int): Boolean = elapsedMs >= clampIntervalMinutes(intervalMinutes) * 60_000L

    /** Akun yang perlu dipilih sekarang, atau null bila tetap di [current]. */
    fun choose(samples: Map<Long, List<Int>>, current: Long, switchPercent: Int = 15): Long? {
        val scored = samples.mapNotNull { (id, s) -> score(s)?.let { id to it } }
        val best = scored.minByOrNull { it.second } ?: return null
        if (best.first == current) return null
        val currentScore = scored.firstOrNull { it.first == current }?.second ?: return best.first
        return if (best.second < currentScore * (1 - clampSwitchPercent(switchPercent) / 100.0)) best.first else null
    }

    /** true = akun terpilih diganti dari luar monitor (pengguna) sejak pilihan terakhir monitor. */
    fun manualOverride(lastApplied: Long?, selected: Long): Boolean = lastApplied != null && lastApplied != selected

    /** Akun yang diuji: akun terpilih (bila anggota) dulu, lalu anggota lain, maks. [max]. */
    fun pickMembers(ids: List<Long>, selected: Long, max: Int): List<Long> =
        ((if (selected in ids) listOf(selected) else emptyList()) + ids).distinct().take(max)

    /** Tambah sampel ke jendela [WINDOW] terakhir. */
    fun push(window: List<Int>, sample: Int): List<Int> = (window + sample).takeLast(WINDOW)
}
