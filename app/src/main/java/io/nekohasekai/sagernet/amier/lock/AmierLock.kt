package io.nekohasekai.sagernet.amier.lock

import android.util.Base64
import androidx.room.InvalidationTracker
import io.nekohasekai.sagernet.BuildConfig
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.fmt.AbstractBean
import io.nekohasekai.sagernet.ktx.Logs
import io.nekohasekai.sagernet.ktx.parseProxies
import kotlinx.coroutines.runBlocking

/**
 * Config terkunci (meniru Amier VPN `ConfigLockManager`).
 *
 * Link: `cslock://` + base64url(segel(link akun asli)). Profil hanya menyimpan data yang
 * disamarkan (nama, server, port); isi tersegel ada di tabel `amier_locked` dan baru dibuka saat
 * sing-box menyusun konfigurasi di proses VPN — layar, ekspor, bagikan tidak pernah melihatnya.
 * Ini menaikkan batas, bukan tak terbobol: kuncinya ada di dalam APK.
 */
object AmierLock {
    private val key: ByteArray? by lazy { ConfigLock.unmaskKey(BuildConfig.LOCK_KEY) }

    /** false pada build tanpa secret (tidak ada kunci). */
    val isAvailable: Boolean get() = key != null

    private const val CACHE_MS = 5_000L

    @Volatile private var table: Map<Long, LockedProfile> = emptyMap()

    @Volatile private var tableAt = 0L

    @Volatile private var observing = false

    /** Hanya proses VPN (:bg) yang boleh membuka isi tersegel. */
    private val canUnlock: Boolean get() = SagerNet.application.isBgProcess

    private fun rows(): Map<Long, LockedProfile> {
        if (!observing) {
            observing = true
            // Tabel berubah (juga dari proses lain, multi-instance invalidation) → muat ulang.
            runCatching {
                SagerDatabase.instance.invalidationTracker.addObserver(
                    object : InvalidationTracker.Observer(arrayOf("amier_locked")) {
                        override fun onInvalidated(tables: Set<String>) {
                            tableAt = 0L
                        }
                    },
                )
            }
        }
        val now = System.currentTimeMillis()
        if (tableAt == 0L || now - tableAt > CACHE_MS) {
            table = runCatching { SagerDatabase.lockedProfileDao.all().associateBy { it.profileId } }.getOrDefault(table)
            tableAt = now
        }
        return table
    }

    /** Daftar id profil terkunci (untuk tampilan: ikon gembok, sembunyikan edit/bagikan). */
    fun lockedIds(): Set<Long> = runCatching { SagerDatabase.lockedProfileDao.all().map { it.profileId }.toSet() }.getOrDefault(emptySet())

    /**
     * Bean lengkap untuk profil terkunci (hanya di proses VPN/inti), atau null bila profil tidak
     * terkunci / dipanggil dari proses UI / tidak bisa dibuka. [raw] = bean yang disamarkan.
     */
    fun unlocked(entity: ProxyEntity, raw: AbstractBean): AbstractBean? {
        if (!canUnlock) return null
        val row = rows()[entity.id] ?: return null
        if (row.fingerprint != LockedLink.fingerprint(entity.type, raw.serverAddress, raw.serverPort)) return null
        // Bean baru per entitas (di-cache di entitas itu), tidak dibagi lintas entitas.
        val full = openBody(row.body) ?: run {
            Logs.w("Config terkunci tidak bisa dibuka: ${raw.name}")
            return null
        }
        if (full.javaClass != raw.javaClass) return null
        full.name = raw.name
        return full
    }

    // Bean hasil impor cslock:// yang menunggu disimpan (identitas objek → isi tersegel).
    private val pending = PendingBodies<AbstractBean>(capacity = 2000)

    /**
     * Untuk parseProxies: buka link `cslock://` menjadi bean yang SUDAH disamarkan dan catat isi
     * tersegelnya; null bila kunci tidak ada / link rusak. Disimpan lewat [saveRow].
     */
    fun parseLocked(link: String): AbstractBean? {
        val body = LockedLink.body(link)
        val redacted = openBody(body)?.let { LockRedact.redact(it) } ?: return null
        pending.put(redacted, body)
        return redacted
    }

    /** Dari ProfileManager.createProfile: ambil isi tersegel milik bean ini (bila ada). */
    fun takePending(bean: AbstractBean): String? = pending.take(bean)

    /** Buang catatan bean hasil parse yang tidak dipakai. */
    fun discard(beans: Collection<AbstractBean>) = pending.discard(beans)

    /** Simpan baris kunci untuk profil yang baru dibuat. */
    fun saveRow(entity: ProxyEntity, body: String, raw: AbstractBean) {
        SagerDatabase.lockedProfileDao.put(entity.id, body, LockedLink.fingerprint(entity.type, raw.serverAddress, raw.serverPort))
        tableAt = 0L
    }

    /** Segel link akun biasa menjadi `cslock://`; null bila kunci tidak tersedia / link tidak standar. */
    fun lockLink(shareLink: String): String? {
        val k = key ?: return null
        if (shareLink.isBlank() || shareLink.startsWith("sn://")) return null
        val sealed = ConfigLock.seal(k, shareLink.toByteArray(Charsets.UTF_8))
        return LockedLink.PREFIX + Base64.encodeToString(sealed, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
    }

    private fun openBody(body: String): AbstractBean? {
        val k = key ?: return null
        val sealed = try {
            Base64.decode(body, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        } catch (_: IllegalArgumentException) {
            return null
        }
        val link = ConfigLock.open(k, sealed)?.toString(Charsets.UTF_8) ?: return null
        if (LockedLink.isLocked(link)) return null
        return runCatching { runBlocking { parseProxies(link, allowLocked = false) }.firstOrNull() }.getOrNull()
    }
}
