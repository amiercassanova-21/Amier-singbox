package io.nekohasekai.sagernet.amier.proxy

enum class PingGrade { GOOD, FAIR, BAD, FAILED }

/** Warna ping (PRD §7.2): < 60 ms bagus, 60–99 sedang, ≥ 100 buruk, ≤ 0 gagal. */
fun pingGrade(ms: Int): PingGrade = when {
    ms <= 0 -> PingGrade.FAILED
    ms < 60 -> PingGrade.GOOD
    ms < 100 -> PingGrade.FAIR
    else -> PingGrade.BAD
}
