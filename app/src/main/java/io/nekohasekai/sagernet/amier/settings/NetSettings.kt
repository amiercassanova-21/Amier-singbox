package io.nekohasekai.sagernet.amier.settings

import io.nekohasekai.sagernet.IPv6Mode

/** Setelan jaringan sederhana di Pengaturan Amier. */
object NetSettings {
    fun ipv6On(mode: Int): Boolean = mode != IPv6Mode.DISABLE

    fun ipv6ModeFor(on: Boolean): Int = if (on) IPv6Mode.ENABLE else IPv6Mode.DISABLE

    /** MTU antarmuka VPN: 1280 (minimum IPv6) sampai 9000. */
    fun clampMtu(v: Int): Int = v.coerceIn(1280, 9000)
}
