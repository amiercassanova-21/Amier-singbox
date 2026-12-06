package io.nekohasekai.sagernet.amier.lock

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Segel AES-256-GCM untuk config terkunci (sama dengan Amier VPN):
 * [nonce 12 B][ciphertext + tag 16 B]. JVM murni agar bisa diuji.
 */
object ConfigLock {
    private const val NONCE_LEN = 12
    private const val TAG_BITS = 128
    const val KEY_LEN = 32

    fun seal(key: ByteArray, plain: ByteArray, random: SecureRandom = SecureRandom()): ByteArray {
        require(key.size == KEY_LEN)
        val nonce = ByteArray(NONCE_LEN).also { random.nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, nonce))
        return nonce + cipher.doFinal(plain)
    }

    /** null bila bukan disegel dengan [key] atau datanya diubah. */
    fun open(key: ByteArray, sealed: ByteArray): ByteArray? {
        if (key.size != KEY_LEN || sealed.size <= NONCE_LEN) return null
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, sealed, 0, NONCE_LEN))
            cipher.doFinal(sealed, NONCE_LEN, sealed.size - NONCE_LEN)
        } catch (_: Exception) {
            null
        }
    }

    /** Membalik masker byte dari app/build.gradle.kts (kunci tidak tersimpan polos di APK). */
    fun unmaskKey(maskedHex: String): ByteArray? {
        if (maskedHex.length != KEY_LEN * 2) return null
        val key = ByteArray(KEY_LEN)
        for (i in 0 until KEY_LEN) {
            val b = maskedHex.substring(i * 2, i * 2 + 2).toIntOrNull(16) ?: return null
            key[i] = (b xor maskByte(i)).toByte()
        }
        return key
    }

    /** Harus sama dengan masker di app/build.gradle.kts (dan Amier VPN). */
    fun maskByte(i: Int): Int = (0xA5 + i * 7) and 0xff
}

/** Bentuk link `cslock://` (kompatibel Amier VPN). */
object LockedLink {
    const val PREFIX = "cslock://"

    fun isLocked(text: String): Boolean = text.trim().startsWith(PREFIX)

    fun body(text: String): String = text.trim().removePrefix(PREFIX).trim()

    /** Sidik jari data yang disamarkan: memastikan baris kunci milik profil yang sama. */
    fun fingerprint(type: Int, server: String?, port: Int?): String = "$type:${server.orEmpty()}:${port ?: 0}"
}
