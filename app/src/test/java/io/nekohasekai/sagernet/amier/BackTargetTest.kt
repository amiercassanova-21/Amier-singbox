package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.ui.shell.backTarget
import org.junit.Assert.assertEquals
import org.junit.Test

class BackTargetTest {
    private fun back(current: String, inBar: Boolean, origin: String) =
        backTarget(current, home = "HOME", settings = "AMIER_SETTINGS", inBottomBar = inBar, origin = origin)

    @Test fun tabKeBeranda() = assertEquals("HOME", back("PROXY", true, "AMIER_TOOLS"))
    @Test fun pengaturanKeBeranda() = assertEquals("HOME", back("AMIER_SETTINGS", false, "AMIER_TOOLS"))
    // Review: layar yang dibuka dari Pengaturan kembali ke Pengaturan
    @Test fun dariPengaturanKembaliKePengaturan() = assertEquals("AMIER_SETTINGS", back("QUOTA", false, "AMIER_SETTINGS"))
    @Test fun dariAlatKembaliKeAlat() = assertEquals("AMIER_TOOLS", back("SETTINGS", false, "AMIER_TOOLS"))
}
