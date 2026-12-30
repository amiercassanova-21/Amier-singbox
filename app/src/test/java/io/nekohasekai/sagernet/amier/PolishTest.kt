package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.proxy.ProfileTestMode
import io.nekohasekai.sagernet.amier.proxy.StablePing
import io.nekohasekai.sagernet.amier.proxy.effectiveTestMode
import org.junit.Assert.assertEquals
import org.junit.Test

class PolishTest {
    // Ambang Ping Stabil bisa diatur, dengan batas aman
    @Test fun intervalMin1() = assertEquals(1, StablePing.clampIntervalMinutes(0))
    @Test fun intervalMaks30() = assertEquals(30, StablePing.clampIntervalMinutes(99))
    @Test fun ambangMin5() = assertEquals(5, StablePing.clampSwitchPercent(1))
    @Test fun ambangMaks50() = assertEquals(50, StablePing.clampSwitchPercent(80))
    @Test fun akunMin3() = assertEquals(3, StablePing.clampMaxMembers(1))
    @Test fun akunMaks30() = assertEquals(30, StablePing.clampMaxMembers(100))

    // Config terkunci di layar: tes URL diganti tes TCP (alamat server tetap diketahui)
    @Test fun terkunciUrlJadiTcp() = assertEquals(ProfileTestMode.TCP, effectiveTestMode(ProfileTestMode.URL, locked = true))
    @Test fun biasaTetapUrl() = assertEquals(ProfileTestMode.URL, effectiveTestMode(ProfileTestMode.URL, locked = false))
    @Test fun terkunciIcmpTetap() = assertEquals(ProfileTestMode.ICMP, effectiveTestMode(ProfileTestMode.ICMP, locked = true))
}
