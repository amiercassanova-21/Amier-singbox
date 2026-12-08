package io.nekohasekai.sagernet.amier.usage

import java.time.LocalDate

/** Deret pemakaian `days` hari sampai `end` (inklusif); hari tanpa catatan bernilai 0. */
fun usageSeries(rows: List<DailyUsage>, end: LocalDate, days: Int): List<Pair<LocalDate, Long>> {
    val byDay = rows.associate { it.day to it.rx + it.tx }
    return (days - 1 downTo 0).map { back ->
        val d = end.minusDays(back.toLong())
        d to (byDay[d.toString()] ?: 0L)
    }
}

/** Jumlah hari untuk rata-rata: sejak hari pertama yang tercatat (tidak nol) sampai hari terakhir, minimal 1. */
fun activeDays(series: List<Pair<LocalDate, Long>>): Int {
    val first = series.indexOfFirst { it.second > 0L }
    return if (first < 0) 1 else series.size - first
}
