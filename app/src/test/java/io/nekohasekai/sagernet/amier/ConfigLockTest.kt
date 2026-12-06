package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.lock.ConfigLock
import io.nekohasekai.sagernet.amier.lock.LockedLink
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ConfigLockTest {
    private val key = ByteArray(32) { it.toByte() }

    @Test fun segelLaluBuka() {
        val plain = "vless://uuid@host:443#nama".toByteArray()
        assertArrayEquals(plain, ConfigLock.open(key, ConfigLock.seal(key, plain)))
    }

    @Test fun kunciSalahGagal() {
        val sealed = ConfigLock.seal(key, "x".toByteArray())
        assertNull(ConfigLock.open(ByteArray(32) { 9 }, sealed))
    }

    @Test fun dataDiubahGagal() {
        val sealed = ConfigLock.seal(key, "rahasia".toByteArray())
        sealed[sealed.size - 1] = (sealed[sealed.size - 1].toInt() xor 1).toByte()
        assertNull(ConfigLock.open(key, sealed))
    }

    // Sama dengan Amier VPN: masker (0xA5 + i*7) & 0xff
    @Test fun maskerSamaAmierVpn() = assertEquals(0xA5, ConfigLock.maskByte(0))
    @Test fun buangMasker() {
        val masked = key.mapIndexed { i, b -> "%02x".format((b.toInt() and 0xff) xor ConfigLock.maskByte(i)) }.joinToString("")
        assertArrayEquals(key, ConfigLock.unmaskKey(masked))
    }
    @Test fun tanpaKunci() = assertNull(ConfigLock.unmaskKey(""))

    @Test fun deteksiLink() = assertEquals(true, LockedLink.isLocked("  cslock://abc"))
    @Test fun bukanLinkTerkunci() = assertEquals(false, LockedLink.isLocked("vless://abc"))
    @Test fun isiLink() = assertEquals("abc", LockedLink.body("cslock://abc \n"))
    @Test fun sidikJari() = assertEquals("4:host.com:443", LockedLink.fingerprint(4, "host.com", 443))
}
