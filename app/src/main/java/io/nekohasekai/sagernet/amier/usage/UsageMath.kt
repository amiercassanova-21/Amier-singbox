package io.nekohasekai.sagernet.amier.usage

import java.time.ZoneId

fun usageDelta(prevTotal: Long, nowTotal: Long): Long = -1L

fun dayKey(epochMs: Long, zone: ZoneId): String = ""

fun monthPrefix(epochMs: Long, zone: ZoneId): String = ""
