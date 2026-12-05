package io.nekohasekai.sagernet.amier.format

import java.util.Locale

private val ID = Locale.forLanguageTag("id-ID")
private val UNITS = listOf("B", "KB", "MB", "GB", "TB")

/** Angka + satuan (basis 1024), koma desimal Indonesia: 1,8 GB · 512 MB · 0 B. */
fun formatAmount(bytes: Long): Pair<String, String> {
    if (bytes < 1024) return bytes.coerceAtLeast(0).toString() to "B"
    var value = bytes.toDouble()
    var unit = 0
    while (value >= 1024 && unit < UNITS.lastIndex) {
        value /= 1024
        unit++
    }
    // String.format membulatkan HALF_UP: 1,7999… menjadi "1,8".
    val number = if (value >= 100) String.format(ID, "%.0f", value) else String.format(ID, "%.1f", value)
    return number to UNITS[unit]
}

fun formatRate(bytesPerSecond: Long): String {
    val (number, unit) = formatAmount(bytesPerSecond)
    return "$number $unit/s"
}
