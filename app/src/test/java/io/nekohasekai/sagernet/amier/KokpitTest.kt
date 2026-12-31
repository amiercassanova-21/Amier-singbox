package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.ui.kokpit.mbps
import io.nekohasekai.sagernet.amier.ui.kokpit.shortName
import io.nekohasekai.sagernet.amier.ui.kokpit.sparkline
import io.nekohasekai.sagernet.amier.ui.kokpit.speedScale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KokpitTest {
    @Test fun skalaMengikutiPuncak() {
        assertEquals(20, speedScale(0f))
        assertEquals(20, speedScale(20f))
        assertEquals(50, speedScale(20.1f))
        assertEquals(200, speedScale(150f))
        assertEquals(1000, speedScale(5000f))
        assertEquals(8f, mbps(1_000_000), 0.001f)
    }

    @Test fun namaPendek() {
        assertEquals("03", shortName("Admin 03"))
        assertEquals("12", shortName("SG-1 Admin 12"))
        assertEquals("Ami", shortName("Amier"))
        assertEquals("•", shortName("🇸🇬"))
    }

    @Test fun garisKecil() {
        assertTrue(sparkline(listOf(1f)).isEmpty())
        assertEquals(listOf(0f, 1f), sparkline(listOf(0f, 10f)))
        assertTrue(sparkline(listOf(100f, 101f)).max() < 0.05f)
        assertEquals(listOf(0f, 0f), sparkline(listOf(0f, 0f)))
    }
}
