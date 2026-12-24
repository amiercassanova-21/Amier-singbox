package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.utils.AppUpdateManager.pickApkIndex
import org.junit.Assert.assertEquals
import org.junit.Test

class ApkPickTest {
    private val v8 = "AmierSingbox-v0.9.8-arm64-v8a.apk"
    private val v7 = "AmierSingbox-v0.9.8-armeabi-v7a.apk"
    private val hp64 = listOf("arm64-v8a", "armeabi-v7a", "armeabi")
    private val hp32 = listOf("armeabi-v7a", "armeabi")

    @Test fun setiapHpMendapatApkYangCocok() {
        assertEquals(0, pickApkIndex(listOf(v8, v7), hp64))
        assertEquals(1, pickApkIndex(listOf(v8, v7), hp32))
        assertEquals(1, pickApkIndex(listOf(v7, v8), hp64))
    }

    @Test fun hp32TidakDitawariApk64() {
        assertEquals(-1, pickApkIndex(listOf(v8), hp32))
    }

    @Test fun apkTanpaKeteranganAbiTetapDipakai() {
        assertEquals(1, pickApkIndex(listOf(v8, "AmierSingbox-universal.apk"), hp32))
        assertEquals(1, pickApkIndex(listOf(v8, "AmierSingbox.apk"), hp32))
    }
}
