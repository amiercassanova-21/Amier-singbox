package io.nekohasekai.sagernet.amier.usage

import java.time.LocalDate
import java.time.YearMonth

/** Tingkat pemakaian terhadap batas: tanpa batas, normal (<80%), peringatan (≥80%), penuh (≥100%). */
enum class QuotaLevel { NONE, NORMAL, WARN, FULL }

/** Titik dasar reset manual: hari (kunci ISO) dan byte hari itu saat tombol reset ditekan. */
data class ResetBase(val day: String, val bytes: Long)

private fun clampDay(month: YearMonth, day: Int): LocalDate = month.atDay(day.coerceIn(1, month.lengthOfMonth()))

/** Awal periode bulanan yang memuat [today]; tanggal 29–31 di bulan pendek → hari terakhir bulan itu. */
fun periodStart(today: LocalDate, resetDay: Int): LocalDate {
    val thisMonth = clampDay(YearMonth.from(today), resetDay)
    return if (!today.isBefore(thisMonth)) thisMonth else clampDay(YearMonth.from(today).minusMonths(1), resetDay)
}

/** Tanggal reset bulanan berikutnya setelah periode yang memuat [today]. */
fun nextReset(today: LocalDate, resetDay: Int): LocalDate =
    clampDay(YearMonth.from(periodStart(today, resetDay)).plusMonths(1), resetDay)

fun quotaLevel(used: Long, limit: Long): QuotaLevel = when {
    limit <= 0L -> QuotaLevel.NONE
    used >= limit -> QuotaLevel.FULL
    used * 100 >= limit * 80 -> QuotaLevel.WARN
    else -> QuotaLevel.NORMAL
}

fun quotaPercent(used: Long, limit: Long): Int =
    if (limit <= 0L) 0 else (used * 100 / limit).coerceIn(0L, 999L).toInt()

/** Ambang (80 atau 100) yang perlu diberitahukan sekarang, atau null; [notified] = ambang tertinggi yang sudah. */
fun thresholdToNotify(percent: Int, notified: Int): Int? = when {
    percent >= 100 && notified < 100 -> 100
    percent >= 80 && notified < 80 -> 80
    else -> null
}

/** Pemakaian hari ini setelah reset manual (dasar hanya berlaku pada hari reset itu sendiri). */
fun effectiveToday(todayKey: String, todayBytes: Long, base: ResetBase?): Long =
    if (base != null && base.day == todayKey) (todayBytes - base.bytes).coerceAtLeast(0L) else todayBytes

/** Awal hitungan periode: hari reset manual bila lebih baru dari awal periode. */
fun effectivePeriodStart(periodStartKey: String, base: ResetBase?): String =
    if (base != null && base.day > periodStartKey) base.day else periodStartKey

/** Pemakaian periode ([periodSum] = jumlah hari ≥ [effectiveStart]) setelah dikurangi dasar reset. */
fun effectivePeriod(periodSum: Long, effectiveStart: String, base: ResetBase?): Long =
    if (base != null && base.day == effectiveStart) (periodSum - base.bytes).coerceAtLeast(0L) else periodSum

/** true = periode sama dengan bulan kalender (label "Bulan ini"). */
fun isCalendarMonth(resetDay: Int, periodStartKey: String, effectiveStartKey: String): Boolean =
    resetDay == 1 && periodStartKey == effectiveStartKey

/** Teks isian batas dalam GB ("3", "0.5"); kosong = tanpa batas. */
fun gbInputText(bytes: Long): String =
    if (bytes <= 0L) "" else "%.2f".format(java.util.Locale.US, bytes / 1073741824.0).trimEnd('0').trimEnd('.')

/** Batas yang sudah habis terpakai. */
data class QuotaOver(val monthly: Boolean, val used: Long, val limit: Long)

/** Batas yang habis, harian lebih dulu; `null` bila masih ada sisa atau tanpa batas. */
fun quotaOver(today: Long, dailyLimit: Long, period: Long, monthlyLimit: Long): QuotaOver? = when {
    quotaLevel(today, dailyLimit) == QuotaLevel.FULL -> QuotaOver(false, today, dailyLimit)
    quotaLevel(period, monthlyLimit) == QuotaLevel.FULL -> QuotaOver(true, period, monthlyLimit)
    else -> null
}

/** Izin "Tetap sambung" berlaku untuk satu hari/periode, satu batas, dan sampai kuota direset manual. */
fun quotaAllowKey(periodKey: String, limit: Long, base: ResetBase?): String = "$periodKey:$limit:${base?.day}:${base?.bytes}"
