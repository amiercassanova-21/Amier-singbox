package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.database.BackupManager
import io.nekohasekai.sagernet.ktx.USER_AGENT
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BrandingTest {
    @Test fun namaBackupBaruAmier() = assertTrue(BackupManager.defaultBackupFileName().startsWith("amier_backup_"))

    @Test fun backupLamaTetapDikenali() {
        assertTrue(BackupManager.isBackupFileName("amier_backup_2026-12-08_10-00-00.json"))
        assertTrue(BackupManager.isBackupFileName("meowbox_backup_2026-01-01_10-00-00.json"))
        assertTrue(BackupManager.isBackupFileName("husi_backup_x.json"))
        assertFalse(BackupManager.isBackupFileName("foto.json"))
    }

    @Test fun userAgentAmier() {
        assertTrue(USER_AGENT.startsWith("AmierSingbox/Android/"))
        assertTrue(USER_AGENT.contains("ClashMeta"))
    }
}

class WebDavFolderTest {
    @org.junit.Test fun bawaanAmier() = org.junit.Assert.assertEquals("AmierSingbox", io.nekohasekai.sagernet.amier.WebDavFolder.resolve(null))

    @org.junit.Test fun isianDipakaiTanpaGarisMiring() =
        org.junit.Assert.assertEquals("cadangan/hp", io.nekohasekai.sagernet.amier.WebDavFolder.resolve(" /cadangan/hp/ "))

    @org.junit.Test fun penggunaLamaDenganServerTetapMeowBox() =
        org.junit.Assert.assertEquals("MeowBox", io.nekohasekai.sagernet.amier.WebDavFolder.legacyFolder(storedPath = null, server = "https://dav.x", migrated = false))

    @org.junit.Test fun sudahDimigrasiAtauPunyaIsianTidakDiubah() {
        org.junit.Assert.assertNull(io.nekohasekai.sagernet.amier.WebDavFolder.legacyFolder(null, "https://dav.x", migrated = true))
        org.junit.Assert.assertNull(io.nekohasekai.sagernet.amier.WebDavFolder.legacyFolder("Lain", "https://dav.x", migrated = false))
        org.junit.Assert.assertNull(io.nekohasekai.sagernet.amier.WebDavFolder.legacyFolder(null, "", migrated = false))
    }
}
