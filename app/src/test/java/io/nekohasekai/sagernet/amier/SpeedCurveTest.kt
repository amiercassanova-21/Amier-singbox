package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.ui.home.chartTop
import io.nekohasekai.sagernet.amier.ui.home.monotoneSlopes
import io.nekohasekai.sagernet.amier.ui.home.smoothRates
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeedCurveTest {
    // Trafik kecil di latar tidak boleh setinggi kartu.
    @Test fun skalaMinimum() = assertEquals(65536f, chartTop(20_000f), 0f)

    @Test fun adaRuangDiAtasPuncak() = assertEquals(2_500_000f, chartTop(2_000_000f), 1f)

    @Test fun lonjakanDilandaikan() {
        val s = smoothRates(listOf(0L, 0L, 0L, 1600L, 0L, 0L, 0L))
        assertEquals(listOf(0f, 100f, 400f, 600f, 400f, 100f, 0f), s)
    }

    @Test fun nilaiTetapTidakBerubah() = assertEquals(List(5) { 700f }, smoothRates(List(5) { 700L }))

    @Test fun kurvaTidakMelewatiTitikAsli() {
        val y = listOf(0f, 0f, 10f, 200f, 190f, 0f, 0f, 50f)
        val m = monotoneSlopes(y)
        for (i in 0 until y.size - 1) {
            val c1 = y[i] + m[i] / 3f
            val c2 = y[i + 1] - m[i + 1] / 3f
            for (k in 0..50) {
                val t = k / 50f
                val u = 1 - t
                val v = u * u * u * y[i] + 3 * u * u * t * c1 + 3 * u * t * t * c2 + t * t * t * y[i + 1]
                assertTrue("$i $v", v >= minOf(y[i], y[i + 1]) - 0.01f && v <= maxOf(y[i], y[i + 1]) + 0.01f)
            }
        }
    }

    @Test fun dataSedikitTidakGagal() {
        assertEquals(listOf(5f), smoothRates(listOf(5L)))
        assertEquals(listOf(3f, 3f), monotoneSlopes(listOf(1f, 4f)))
    }
}
