package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.proxy.StablePing
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StablePingTest {
    @Test fun skorStabil() = assertEquals(50.0, StablePing.score(listOf(50, 50, 50))!!, 0.01)
    // rata-rata 60 + jitter (|40-80| + |80-60|)/2 = 30
    @Test fun skorMelonjak() = assertEquals(90.0, StablePing.score(listOf(40, 80, 60))!!, 0.01)
    // sukses 50,50 (rata 50, jitter 0) + 500 * 1/3
    @Test fun skorAdaGagal() = assertEquals(216.67, StablePing.score(listOf(50, -1, 50))!!, 0.01)
    @Test fun belumCukupSampel() = assertNull(StablePing.score(listOf(50, 50)))
    @Test fun semuaGagal() = assertNull(StablePing.score(listOf(-1, -1, -1)))

    private val samples = mapOf(
        1L to listOf(60, 62, 61),      // stabil ±61
        2L to listOf(30, 120, 35),     // cepat tapi melonjak
        3L to listOf(58, 59, 58),      // stabil ±58
    )

    @Test fun pilihYangStabil() = assertEquals(3L, StablePing.choose(samples, current = 0L))
    @Test fun tidakPindahBilaSelisihKecil() = assertNull(StablePing.choose(samples, current = 1L))
    @Test fun pindahBilaJauhLebihBaik() = assertEquals(
        3L,
        StablePing.choose(samples + (1L to listOf(90, 95, 92)), current = 1L),
    )
    @Test fun pindahBilaSekarangGagal() = assertEquals(
        3L,
        StablePing.choose(samples + (1L to listOf(-1, -1, -1)), current = 1L),
    )
    @Test fun jendelaLimaSampel() = assertEquals(listOf(2, 3, 4, 5, 6), StablePing.push(listOf(1, 2, 3, 4, 5), 6))
}
