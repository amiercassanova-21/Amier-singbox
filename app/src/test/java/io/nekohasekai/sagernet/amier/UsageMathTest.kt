package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.usage.dayKey
import io.nekohasekai.sagernet.amier.usage.recordIntervalMs
import io.nekohasekai.sagernet.amier.usage.monthPrefix
import io.nekohasekai.sagernet.amier.usage.usageDelta
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId

class UsageMathTest {
    @Test fun deltaNormal() = assertEquals(500L, usageDelta(1_000L, 1_500L))

    @Test fun sesiBaru_penghitungKembaliNol() = assertEquals(200L, usageDelta(5_000L, 200L))

    @Test fun tanpaPerubahan() = assertEquals(0L, usageDelta(700L, 700L))

    @Test fun pergantianHariJakarta() {
        val z = ZoneId.of("Asia/Jakarta")
        assertEquals("2026-12-05", dayKey(1_796_489_999_000L, z))
        assertEquals("2026-12-06", dayKey(1_796_490_000_000L, z))
    }

    @Test fun awalBulan() = assertEquals("2027-01", monthPrefix(1_798_736_400_000L, ZoneId.of("Asia/Jakarta")))

    // Review akhir: kuota tetap tercatat walau interval notifikasi kecepatan dimatikan (0)
    @Test fun intervalNolTetapMencatat() = assertEquals(1000L, recordIntervalMs(0L))

    @Test fun intervalNormalDipakai() = assertEquals(2000L, recordIntervalMs(2000L))
}
