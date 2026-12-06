package io.nekohasekai.sagernet.amier.lock

import java.security.SecureRandom

object ConfigLock {
    const val KEY_LEN = 32
    fun seal(key: ByteArray, plain: ByteArray, random: SecureRandom = SecureRandom()): ByteArray = plain
    fun open(key: ByteArray, sealed: ByteArray): ByteArray? = null
    fun unmaskKey(maskedHex: String): ByteArray? = null
    fun maskByte(i: Int): Int = 0
}

object LockedLink {
    fun isLocked(text: String): Boolean = false
    fun body(text: String): String = ""
    fun fingerprint(type: Int, server: String?, port: Int?): String = ""
}
