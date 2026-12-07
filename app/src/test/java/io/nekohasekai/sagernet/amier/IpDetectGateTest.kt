package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.ui.home.IpDetectGate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IpDetectGateTest {
    @Test fun ketukBerulangSaatMasihMendeteksiDiabaikan() {
        val g = IpDetectGate()
        assertNotNull(g.start())
        assertNull(g.start())
        assertTrue(g.busy)
    }

    @Test fun hasilLamaSetelahPutusDibuang() {
        val g = IpDetectGate()
        val t = g.start()!!
        g.reset() // VPN diputus
        assertFalse(g.finish(t))
        assertFalse(g.busy)
    }

    @Test fun hasilTerbaruDipakaiLaluBisaMulaiLagi() {
        val g = IpDetectGate()
        val t = g.start()!!
        assertTrue(g.finish(t))
        assertFalse(g.busy)
        assertNotNull(g.start())
    }
}
