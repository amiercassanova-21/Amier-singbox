package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.proxy.usableMembers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PluginNeedTest {
    @Test fun akunTanpaPluginDilewati() = assertEquals(listOf(1, 3), usableMembers(listOf(1, 2, 3)) { it != 2 })

    // Semua butuh plugin: tetap dicoba, supaya pesan "plugin tidak ada" yang muncul, bukan grup kosong.
    @Test fun semuaButuhPluginTidakMengosongkanGrup() = assertEquals(listOf(1, 2), usableMembers(listOf(1, 2)) { false })

    @Test fun grupOtomatisMemakaiSaringanIni() {
        val source = File("src/main/java/io/nekohasekai/sagernet/fmt/ConfigBuilder.kt").readText()
        assertTrue(source.substringAfter("psBean.resolveMembers(entity.id)").substringBefore("val memberTags").contains("usableMembers("))
    }
}
