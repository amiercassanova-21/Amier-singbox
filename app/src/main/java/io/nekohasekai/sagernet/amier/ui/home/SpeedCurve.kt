package io.nekohasekai.sagernet.amier.ui.home

/** Jumlah titik (detik) selebar grafik kecepatan. */
const val SPEED_POINTS = 60

/** Rata-rata berbobot dengan titik sebelah (dua kali) supaya lonjakan sedetik melandai. */
fun smoothRates(rates: List<Long>): List<Float> {
    var values = rates.map { it.toFloat() }
    repeat(2) {
        val v = values
        values = v.indices.map { i -> v[maxOf(0, i - 1)] * 0.25f + v[i] * 0.5f + v[minOf(v.lastIndex, i + 1)] * 0.25f }
    }
    return values
}

/** Nilai di tepi atas grafik: 25% di atas puncak, minimal 64 KB/s agar trafik kecil tetap terlihat kecil. */
fun chartTop(peak: Float): Float = maxOf(65536f, peak * 1.25f)

/** Kemiringan kurva monoton (Fritsch–Butland) per titik; kurva tidak melewati nilai titik di kedua ujungnya. */
fun monotoneSlopes(y: List<Float>): List<Float> {
    if (y.size < 2) return y.map { 0f }
    val d = List(y.size - 1) { y[it + 1] - y[it] }
    return y.indices.map { i ->
        when {
            i == 0 -> d.first()
            i == y.lastIndex -> d.last()
            d[i - 1] * d[i] <= 0f -> 0f
            else -> 2 * d[i - 1] * d[i] / (d[i - 1] + d[i])
        }
    }
}
