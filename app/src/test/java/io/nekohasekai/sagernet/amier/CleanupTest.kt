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
}
