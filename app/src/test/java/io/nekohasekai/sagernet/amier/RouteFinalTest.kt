package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.proxy.dropMissingFinal
import org.junit.Assert.assertEquals
import org.junit.Test

class RouteFinalTest {
    private fun config(vararg tags: String, endpoint: String? = null) = mutableMapOf<String, Any?>(
        "route" to mutableMapOf<String, Any?>("final" to "Admin 08", "rules" to emptyList<Any>()),
        "outbounds" to tags.map { mapOf("tag" to it) },
        "endpoints" to listOfNotNull(endpoint?.let { mapOf("tag" to it) }),
    )
    private fun final(c: Map<String, Any?>) = (c["route"] as Map<*, *>)["final"]

    @Test fun tagYangAdaDipertahankan() {
        assertEquals("Admin 08", final(config("Admin 01", "Admin 08").also(::dropMissingFinal)))
        assertEquals("Admin 08", final(config("direct", endpoint = "Admin 08").also(::dropMissingFinal)))
    }

    // Config kustom mengganti outbound: tanpa ini sing-box menolak menyala.
    @Test fun tagYangHilangDibuang() = assertEquals(null, final(config("punya-sendiri").also(::dropMissingFinal)))

    @Test fun configTanpaRouteAman() = dropMissingFinal(mutableMapOf("outbounds" to null))
}
