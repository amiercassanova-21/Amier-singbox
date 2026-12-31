package io.nekohasekai.sagernet.amier.ui.home

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/** IP keluar beserta keterangannya; kolom kosong = tidak diketahui. */
data class IpInfo(
    val countryCode: String,
    val ip: String,
    val city: String,
    val region: String,
    val isp: String,
    val asn: String,
    val timeZone: String,
) {
    /** Bendera emoji, atau kosong. */
    val flag: String
        get() = if (countryCode.length == 2 && countryCode.all { it in 'A'..'Z' }) {
            countryCode.map { String(Character.toChars(0x1F1E6 + (it - 'A'))) }.joinToString("")
        } else {
            ""
        }

    val label: String get() = listOf(flag, ip).filter { it.isNotEmpty() }.joinToString(" ")
    val place: String get() = listOf(city, region).filter { it.isNotEmpty() }.distinct().joinToString(", ")
    val network: String get() = listOf(isp, asn).filter { it.isNotEmpty() }.joinToString(" · ")

    fun country(locale: Locale): String = if (flag.isEmpty()) "" else Locale("", countryCode).getDisplayCountry(locale)

    /** Jam sekarang di lokasi IP, mis. "11.18 · Asia/Singapore". */
    fun localTime(now: Date = Date()): String? {
        if (timeZone.isEmpty() || timeZone !in TimeZone.getAvailableIDs()) return null
        val format = SimpleDateFormat("HH.mm", Locale.ROOT)
        format.timeZone = TimeZone.getTimeZone(timeZone)
        return "${format.format(now)} · $timeZone"
    }

    companion object {
        /** Hasil `Libcore.detectIP`: satu kolom per baris. */
        fun parse(raw: String): IpInfo? {
            val f = raw.split('\n').map { it.trim() }
            if (f.size < 7 || f[1].isEmpty()) return null
            return IpInfo(f[0], f[1], f[2], f[3], f[4], f[5], f[6])
        }
    }
}
