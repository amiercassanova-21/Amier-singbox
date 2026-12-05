package io.nekohasekai.sagernet.amier.usage

import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

/** Selisih penghitung total sesi. Bila total turun, penghitung baru mulai dari nol (sesi baru). */
fun usageDelta(prevTotal: Long, nowTotal: Long): Long =
    if (nowTotal >= prevTotal) nowTotal - prevTotal else nowTotal.coerceAtLeast(0L)

/** Kunci hari `yyyy-MM-dd` menurut zona waktu perangkat. */
fun dayKey(epochMs: Long, zone: ZoneId): String =
    Instant.ofEpochMilli(epochMs).atZone(zone).toLocalDate().toString()

/** Awalan bulan `yyyy-MM` untuk menjumlah semua hari di bulan itu. */
fun monthPrefix(epochMs: Long, zone: ZoneId): String =
    YearMonth.from(Instant.ofEpochMilli(epochMs).atZone(zone)).toString()

/** Jeda pencatatan kuota: ikut interval kecepatan, tapi tetap 1 detik bila interval dimatikan (0). */
fun recordIntervalMs(speedIntervalMs: Long): Long = if (speedIntervalMs <= 0L) 1000L else speedIntervalMs
