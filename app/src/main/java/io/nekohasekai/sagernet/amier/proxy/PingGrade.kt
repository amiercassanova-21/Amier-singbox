package io.nekohasekai.sagernet.amier.proxy

enum class PingGrade { GOOD, FAIR, BAD, FAILED }

fun pingGrade(ms: Int): PingGrade = PingGrade.FAILED
