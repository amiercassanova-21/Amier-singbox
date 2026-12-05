package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.proxy.AutoSetSpec
import io.nekohasekai.sagernet.amier.proxy.SelectMode
import io.nekohasekai.sagernet.amier.proxy.autoSetSpec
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

    @Test fun pingStabilBelumAda() = assertNull(autoSetSpec(SelectMode.STABLE_PING, -1L, listOf(1L)))
}
