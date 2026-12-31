package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.ui.shell.pushBack
import org.junit.Assert.assertEquals
import org.junit.Test

class BackTargetTest {
    private fun open(stack: List<String>, current: String, target: String) =
        pushBack(stack, current, target, targetIsTab = target in setOf("HOME", "PROXY", "AMIER_TOOLS"))

    // Keluhan pengguna: ikon di Setelan lanjutan harus kembali ke Setelan lanjutan, bukan ke Pengaturan.
    @Test fun ikonSetelanLanjutanKembaliBertahap() {
        val settings = open(emptyList(), "AMIER_TOOLS", "AMIER_SETTINGS")
        val advanced = open(settings, "AMIER_SETTINGS", "SETTINGS")
        assertEquals(listOf("AMIER_TOOLS", "AMIER_SETTINGS", "SETTINGS"), open(advanced, "SETTINGS", "LOGCAT"))
    }

    @Test fun grupDariProxyKembaliKeProxy() = assertEquals(listOf("PROXY"), open(emptyList(), "PROXY", "GROUP"))

    @Test fun pindahTabMengosongkanRiwayat() = assertEquals(emptyList<String>(), open(listOf("AMIER_TOOLS"), "SETTINGS", "PROXY"))

    @Test fun layarYangSamaTidakDitumpuk() = assertEquals(listOf("HOME"), open(listOf("HOME"), "QUOTA", "QUOTA"))
}
