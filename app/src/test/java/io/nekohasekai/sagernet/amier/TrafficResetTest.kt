package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.bg.proto.TrafficUpdater
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class TrafficResetTest {

    // Reset pemakaian akun saat VPN menyala: angka akun nol, total sesi (dasar hitungan kuota) tidak berubah.
    @Test fun resetAkunTidakMengubahTotalSesi() {
        val item = TrafficUpdater.TrafficLooperData(tag = "a", rx = 1000, tx = 100, rxBase = 400, txBase = 60, hasTrafficDelta = true)
        item.reset()
        assertEquals(0L, item.rx)
        assertEquals(0L, item.tx)
        assertEquals(600L, item.rx - item.rxBase)
        assertEquals(40L, item.tx - item.txBase)
        assertFalse(item.hasTrafficDelta)
    }
}
