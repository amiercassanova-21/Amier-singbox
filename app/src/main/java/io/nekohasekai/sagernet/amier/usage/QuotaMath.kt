package io.nekohasekai.sagernet.amier.usage

import java.time.LocalDate

enum class QuotaLevel { NONE, NORMAL, WARN, FULL }

data class ResetBase(val day: String, val bytes: Long)

fun periodStart(today: LocalDate, resetDay: Int): LocalDate = today
fun nextReset(today: LocalDate, resetDay: Int): LocalDate = today
fun quotaLevel(used: Long, limit: Long): QuotaLevel = QuotaLevel.NONE
fun quotaPercent(used: Long, limit: Long): Int = 0
fun thresholdToNotify(percent: Int, notified: Int): Int? = -1
fun effectiveToday(todayKey: String, todayBytes: Long, base: ResetBase?): Long = -1L
fun effectivePeriodStart(periodStartKey: String, base: ResetBase?): String = ""
fun effectivePeriod(periodSum: Long, effectiveStart: String, base: ResetBase?): Long = -1L
