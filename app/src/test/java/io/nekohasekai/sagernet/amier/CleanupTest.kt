package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.utils.AppLocale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class CleanupTest {
    @Test fun bahasaDidukungDipakai() {
        assertEquals("id", AppLocale.supportedTag("id"))
        assertEquals("en", AppLocale.supportedTag("en"))
        assertEquals("", AppLocale.supportedTag(null))
    }

    @Test fun bahasaLamaKembaliMengikutiHp() {
        assertEquals("", AppLocale.supportedTag("ru"))
        assertEquals("", AppLocale.supportedTag("zh-CN"))
    }

    @Test fun hanyaIndonesiaDanInggris() {
        val dirs = File("src/main/res").list().orEmpty().filter { it.startsWith("values-") || it.startsWith("raw-") }.filterNot { it.matches(Regex(".*-v\\d+")) }
        assertEquals(setOf("values-in", "values-night"), dirs.toSet())
    }

    @Test fun pintasanLamaTidakBisaDipanggilAplikasiLain() {
        val manifest = File("src/main/AndroidManifest.xml").readText()
        assertFalse(manifest.contains("QuickEnableShortcut"))
        assertFalse(manifest.contains("QuickDisableShortcut"))
        assertTrue(manifest.contains("QuickToggleShortcut"))
    }

    @Test fun sambutanTidakMenawarkanTemaLama() {
        listOf("values", "values-in").forEach { dir ->
            val s = File("src/main/res/$dir/strings.xml").readText()
            assertFalse(dir, s.contains("onboarding_customize"))
            assertTrue(dir, s.contains("onboarding_quota_title"))
        }
    }

    // Dasbor MetaCubeXD dan Clash API-nya sudah dihapus dari aplikasi.
    @Test fun dasborMetacubexdSudahDihapus() {
        // KotlinUtil.kt: penghapus berkas lama di HP pengguna.
        val sisa = File("src/main").walkTopDown().filter { it.isFile && it.name != "KotlinUtil.kt" }.filter { f ->
            f.name.contains("metacubexd", ignoreCase = true) ||
                (f.extension in setOf("kt", "java", "xml") && Regex("(?i)metacubexd|clash_?api|yacd|WebView").containsMatchIn(f.readText()))
        }.map { it.path }.toList()
        assertEquals(emptyList<String>(), sisa)
    }

    // Tanpa ini sing-box memakai outbound pertama, yaitu akun pertama, dan mode otomatis tidak pernah dipakai.
    @Test fun jalurBawaanSelaluAkunAtauGrupYangDipilih() {
        val source = File("src/main/java/io/nekohasekai/sagernet/fmt/ConfigBuilder.kt").readText()
        val rules = source.substringAfter("DataStore.globalMode) {")
        assertTrue(rules.substringBefore("} else {").contains("route.final_ = mainProxyTag"))
        assertTrue(rules.substringAfter("} else {").substringBefore("for (rule in extraRules)").contains("route.final_ = mainProxyTag"))
    }
}
