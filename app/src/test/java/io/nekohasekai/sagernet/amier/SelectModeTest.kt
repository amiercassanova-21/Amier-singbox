package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.proxy.AutoSetSpec
import io.nekohasekai.sagernet.amier.proxy.SelectMode
import io.nekohasekai.sagernet.amier.proxy.autoFallback
import io.nekohasekai.sagernet.amier.proxy.autoSetSpec
import io.nekohasekai.sagernet.amier.proxy.firstMode
import io.nekohasekai.sagernet.amier.proxy.importTarget
import io.nekohasekai.sagernet.amier.proxy.reconcileMode
import io.nekohasekai.sagernet.amier.proxy.subscriptionAffectsVpn
import io.nekohasekai.sagernet.fmt.internal.ProxySetBean
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SelectModeTest {
    @Test fun manualTanpaGrupOtomatis() = assertNull(autoSetSpec(SelectMode.MANUAL, 3L, listOf(1L, 2L)))

    @Test fun bestPingSatuGrup() = assertEquals(
        AutoSetSpec(ProxySetBean.MANAGEMENT_URLTEST, ProxySetBean.TYPE_GROUP, 3L, emptyList()),
        autoSetSpec(SelectMode.BEST_PING, 3L, listOf(1L, 2L)),
    )

    @Test fun loadBalanceSemuaProfil() = assertEquals(
        AutoSetSpec(ProxySetBean.MANAGEMENT_BALANCER, ProxySetBean.TYPE_LIST, null, listOf(1L, 2L)),
        autoSetSpec(SelectMode.LOAD_BALANCE, -1L, listOf(1L, 2L)),
    )

    @Test fun tanpaAkun() = assertNull(autoSetSpec(SelectMode.BEST_PING, -1L, emptyList()))

    @Test fun pingStabilMemakaiGrupOtomatis() = assertEquals(
        AutoSetSpec(ProxySetBean.MANAGEMENT_SELECTOR, ProxySetBean.TYPE_LIST, null, listOf(1L)),
        autoSetSpec(SelectMode.STABLE_PING, -1L, listOf(1L)),
    )

    @Test fun pingStabilAkunLuarMenjadiManual() =
        assertEquals(SelectMode.MANUAL, reconcileMode(SelectMode.STABLE_PING, selectedId = 5L, autoId = 9L))

    // Review akhir: anggota dibandingkan sebagai himpunan (urutan tes ping tidak memicu muat ulang VPN)
    @Test fun anggotaDiurutkan() = assertEquals(
        listOf(1L, 2L, 3L),
        autoSetSpec(SelectMode.LOAD_BALANCE, -1L, listOf(3L, 1L, 2L))!!.proxies,
    )

    // Review akhir: grup otomatis kosong tidak boleh tetap terpilih (jatuh ke DIRECT)
    @Test fun fallbackTanpaAkunTidakMemilihApaPun() = assertEquals(0L, autoFallback(emptyList()))

    @Test fun fallbackKeAkunPertama() = assertEquals(7L, autoFallback(listOf(7L, 8L)))

    // Review akhir: akun dipilih manual di layar lama → mode menjadi Manual, bukan ditimpa
    @Test fun pilihanManualDiLuarMembuatModeManual() =
        assertEquals(SelectMode.MANUAL, reconcileMode(SelectMode.BEST_PING, selectedId = 5L, autoId = 9L))

    @Test fun grupOtomatisTerpilihModeTetap() =
        assertEquals(SelectMode.BEST_PING, reconcileMode(SelectMode.BEST_PING, selectedId = 9L, autoId = 9L))

    @Test fun grupOtomatisBelumAdaModeTetap() =
        assertEquals(SelectMode.LOAD_BALANCE, reconcileMode(SelectMode.LOAD_BALANCE, selectedId = 5L, autoId = null))

    // Menghapus/mengosongkan grup membuat akun terpilih 0: pilihan mode terakhir tetap dipakai.
    @Test fun akunTerpilihKosongModeTetap() =
        assertEquals(SelectMode.LOAD_BALANCE, reconcileMode(SelectMode.LOAD_BALANCE, selectedId = 0L, autoId = 9L))

    @Test fun penggunaLamaTanpaPilihanModeTetapManual() = assertEquals(SelectMode.MANUAL, firstMode(null, hasAccounts = true))

    @Test fun pasangBaruMenyimpanPingStabil() = assertEquals(SelectMode.STABLE_PING, firstMode(null, hasAccounts = false))

    @Test fun modeYangSudahDipilihTidakDiubah() = assertNull(firstMode(SelectMode.LOAD_BALANCE.ordinal, hasAccounts = true))

    @Test fun imporMasukKeProfilYangSedangDibuka() = assertEquals(3L, importTarget(3L, 1L, listOf(1L, 3L), 7L))

    @Test fun imporSemuaProfilMemakaiGrupTerakhir() = assertEquals(1L, importTarget(-1L, 1L, listOf(2L, 1L), 7L))

    // Langganan ditimpa saat diperbarui, jadi akun tempelan tidak boleh masuk ke sana.
    @Test fun imporSaatProfilLangganan() = assertEquals(1L, importTarget(4L, 1L, listOf(1L, 2L), 7L))

    @Test fun imporTidakPernahMasukGrupOtomatis() {
        assertEquals(2L, importTarget(-1L, 7L, listOf(7L, 2L), 7L))
        assertNull(importTarget(7L, 7L, listOf(7L), 7L))
    }

    // Audit 0.9.18: langganan diperbarui saat VPN berjalan
    @Test fun modeOtomatisSemuaProfilIkutLanggananManaPun() {
        assertTrue(subscriptionAffectsVpn(9L, 9L, autoGroupId = null, updatedGroupId = 3L, changedIds = emptySet(), membersChanged = true))
        assertTrue(subscriptionAffectsVpn(9L, 9L, autoGroupId = null, updatedGroupId = 3L, changedIds = setOf(1L), membersChanged = false))
    }

    @Test fun modeOtomatisSatuGrupTidakTergangguGrupLain() {
        assertTrue(subscriptionAffectsVpn(9L, 9L, autoGroupId = 3L, updatedGroupId = 3L, changedIds = setOf(1L), membersChanged = false))
        assertFalse(subscriptionAffectsVpn(9L, 9L, autoGroupId = 4L, updatedGroupId = 3L, changedIds = setOf(1L), membersChanged = true))
    }

    @Test fun langgananTanpaPerubahanTidakMemutusVpn() =
        assertFalse(subscriptionAffectsVpn(9L, 9L, autoGroupId = null, updatedGroupId = 3L, changedIds = emptySet(), membersChanged = false))

    @Test fun manualHanyaBilaAkunItuBerubah() {
        assertTrue(subscriptionAffectsVpn(5L, 9L, autoGroupId = null, updatedGroupId = 3L, changedIds = setOf(5L), membersChanged = true))
        assertFalse(subscriptionAffectsVpn(5L, 9L, autoGroupId = null, updatedGroupId = 3L, changedIds = setOf(1L), membersChanged = true))
    }
}
