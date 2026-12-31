package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.proxy.transportLabel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class TransportLabelTest {
    @Test fun transportDanTls() {
        assertEquals("WS TLS", transportLabel("ws", tls = true, reality = false, short = false))
        assertEquals("WS", transportLabel("ws", tls = false, reality = false, short = false))
        assertEquals("gRPC TLS", transportLabel("grpc", tls = true, reality = false, short = false))
        assertEquals("XHTTP TLS", transportLabel("splithttp", tls = true, reality = false, short = false))
        assertEquals("TCP Reality", transportLabel(null, tls = true, reality = true, short = false))
    }

    @Test fun httpUpgradeDisingkatDiKartuSempit() {
        assertEquals("HTTPUpgrade TLS", transportLabel("httpupgrade", tls = true, reality = false, short = false))
        assertEquals("HUp TLS", transportLabel("httpupgrade", tls = true, reality = false, short = true))
    }

    /** Tanda tangan harus dicek di jalur yang menjalankan plugin, bukan hanya di daftar layar Plugin. */
    @Test fun semuaJalurPluginMemeriksaTandaTangan() {
        val source = File("src/main/java/moe/matsuri/nb4a/plugin/Plugins.kt").readText()
        assertTrue(source.substringAfter("fun isExe(").substringBefore("\n    }\n").contains("isTrusted("))
        assertTrue(source.substringAfter("fun getExtPluginOld(").substringBefore("\n    }\n").contains("isTrusted("))
        assertTrue(source.substringAfter("MEOWBOX(").substringBefore("HUSI(").contains("8515bd56b897039c98329ef2d5747bb18b5167a2e66f206639b8b7479b842f67"))
    }
}
