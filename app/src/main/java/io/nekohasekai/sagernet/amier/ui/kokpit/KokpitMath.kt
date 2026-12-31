package io.nekohasekai.sagernet.amier.ui.kokpit

private val SCALES = listOf(20, 50, 100, 200, 500, 1000)

/** Byte per detik → Mbps. */
fun mbps(bytesPerSecond: Long): Float = bytesPerSecond * 8 / 1_000_000f

/** Skala speedo (Mbps) yang memuat puncak [peak]. */
fun speedScale(peak: Float): Int = SCALES.firstOrNull { it >= peak } ?: SCALES.last()

/** Nama pendek di bawah menara: angka di akhir nama ("Admin 03" → "03"), atau huruf depannya. */
fun shortName(name: String): String =
    Regex("""\d+""").findAll(name).lastOrNull()?.value?.takeLast(3) ?: name.filter { it.isLetterOrDigit() }.take(3).ifEmpty { "•" }

enum class ScoreGrade { GOOD, FAIR, BAD }

/** Warna menara menurut skor kestabilan 0–100. */
fun scoreGrade(score: Int): ScoreGrade = when {
    score >= 60 -> ScoreGrade.GOOD
    score >= 35 -> ScoreGrade.FAIR
    else -> ScoreGrade.BAD
}

/** Nilai 0..1 untuk garis kecil di kartu; rentang sempit tetap tampak hampir datar. */
fun sparkline(values: List<Float>): List<Float> {
    if (values.size < 2) return emptyList()
    val low = values.min()
    val high = values.max()
    val range = maxOf(high - low, high * 0.25f, 0.001f)
    return values.map { (it - low) / range }
}
