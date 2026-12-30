package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.proxy.AutoSetSpec
import io.nekohasekai.sagernet.amier.proxy.SelectMode
import io.nekohasekai.sagernet.amier.proxy.autoFallback
import io.nekohasekai.sagernet.amier.proxy.autoSetSpec
import io.nekohasekai.sagernet.amier.proxy.reconcileMode
import io.nekohasekai.sagernet.fmt.internal.ProxySetBean
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
}
