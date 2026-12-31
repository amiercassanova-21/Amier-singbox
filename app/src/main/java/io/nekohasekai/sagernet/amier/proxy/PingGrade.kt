package io.nekohasekai.sagernet.amier.proxy

enum class PingGrade { GOOD, FAIR, BAD, FAILED }

/**
 * Warna batang riwayat ping: < 400 ms bagus, 400–799 sedang, ≥ 800 lambat, ≤ 0 gagal. Yang diukur adalah
 * membuka situs lewat akun, jadi beberapa ratus milidetik itu wajar (batas sama dengan zashboard).
 */
fun pingGrade(ms: Int): PingGrade = when {
    ms <= 0 -> PingGrade.FAILED
    ms < 400 -> PingGrade.GOOD
    ms < 800 -> PingGrade.FAIR
    else -> PingGrade.BAD
}

/** [count] hasil terakhir dari riwayat yang disimpan (ms, -1 = gagal), terbaru di akhir. */
fun recentPings(history: String, count: Int): List<Int> = history.split(',').mapNotNull { it.toIntOrNull() }.takeLast(count)
