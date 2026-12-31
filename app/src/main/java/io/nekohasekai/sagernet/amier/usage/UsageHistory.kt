package io.nekohasekai.sagernet.amier.usage

import java.time.LocalDate

/** Pemakaian satu hari (byte). */
data class DayUsage(val date: LocalDate, val rx: Long, val tx: Long) {
    val total: Long get() = rx + tx
}

/** Deret pemakaian `days` hari sampai `end` (inklusif); hari tanpa catatan bernilai 0. */
fun usageSeries(rows: List<DailyUsage>, end: LocalDate, days: Int): List<DayUsage> {
    val byDay = rows.associateBy { it.day }
    return (days - 1 downTo 0).map { back ->
        val d = end.minusDays(back.toLong())
        val row = byDay[d.toString()]
        DayUsage(d, row?.rx ?: 0L, row?.tx ?: 0L)
    }
}

/** Jumlah hari untuk rata-rata: sejak hari pertama yang tercatat (tidak nol) sampai hari terakhir, minimal 1. */
fun activeDays(series: List<DayUsage>): Int {
    val first = series.indexOfFirst { it.total > 0L }
    return if (first < 0) 1 else series.size - first
}

/** Batang ke berapa yang disentuh pada grafik selebar [width] dengan [count] batang. */
fun barAt(x: Float, width: Float, count: Int): Int = (x / width * count).toInt().coerceIn(0, count - 1)

/** Baris cadangan yang perlu ditulis saat memulihkan: hari yang belum ada, atau yang catatannya lebih besar. */
fun mergeUsage(current: List<DailyUsage>, backup: List<DailyUsage>): List<DailyUsage> {
    val byDay = current.associateBy { it.day }
    return backup.filter { row -> byDay[row.day].let { it == null || row.rx + row.tx > it.rx + it.tx } }
}
