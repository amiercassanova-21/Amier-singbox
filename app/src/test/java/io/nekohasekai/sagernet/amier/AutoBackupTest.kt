package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.backup.AutoBackup
import io.nekohasekai.sagernet.database.BackupManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AutoBackupTest {
    private fun auto(day: Int, device: String) = "amier_backup_2026-12-%02d_10-00-00_auto_$device.json".format(day)

    @Test fun namaBerkasDikenaliSebagaiCadangan() {
        val name = AutoBackup.fileName("2026-12-24_10-00-00", "Redmi Note 9/Pro")
        assertEquals("amier_backup_2026-12-24_10-00-00_auto_Redmi-Note-9-Pro.json", name)
        assertTrue(BackupManager.isBackupFileName(name))
    }

    @Test fun namaHpKosongTetapSah() {
        assertEquals("amier_backup_2026-12-24_10-00-00_auto_hp.json", AutoBackup.fileName("2026-12-24_10-00-00", "小米"))
    }

    @Test fun hanyaLimaTerbaruDisimpan() {
        val names = (1..7).map { auto(it, "A") }.shuffled()
        assertEquals(setOf(auto(1, "A"), auto(2, "A")), AutoBackup.toPrune(names, "A").toSet())
    }

    @Test fun cadanganManualDanHpLainTidakDihapus() {
        val names = (1..5).map { auto(it, "A") } + (1..9).map { auto(it, "B") } + (1..9).map { auto(it, "A-2") } +
            listOf("amier_backup_2025-01-01_00-00-00.json", "meowbox_backup_2025-01-01_00-00-00.json")
        assertEquals(emptyList<String>(), AutoBackup.toPrune(names, "A"))
    }

    @Test fun hasilTerakhirTerbaca() {
        assertNull(AutoBackup.parseLast(""))
        assertEquals(AutoBackup.Last(123L, null), AutoBackup.parseLast(AutoBackup.encodeLast(123L, null)))
        assertEquals(AutoBackup.Last(123L, "HTTP 401 | x"), AutoBackup.parseLast(AutoBackup.encodeLast(123L, "HTTP 401 | x")))
    }

    @Test fun jadwalTakDikenalDianggapMati() {
        assertEquals(listOf(0, 1, 7), AutoBackup.INTERVALS)
        assertEquals(0, AutoBackup.validInterval(3))
        assertEquals(7, AutoBackup.validInterval(7))
    }
}
