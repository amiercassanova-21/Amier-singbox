package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.settings.DnsPreset
import io.nekohasekai.sagernet.amier.ui.settings.dnsDescRes
import org.junit.Assert.assertEquals
import org.junit.Test

class DnsDescTest {
    @Test fun setiapPilihanPunyaKeteranganSendiri() {
        val ids = DnsPreset.entries.map { dnsDescRes(it) }
        assertEquals(DnsPreset.entries.size, ids.toSet().size)
    }
}
