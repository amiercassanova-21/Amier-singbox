package io.nekohasekai.sagernet.amier.proxy

import java.util.concurrent.ConcurrentHashMap
import android.content.Context
import android.os.SystemClock
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.bg.proto.TestInstance
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.readableMessage
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.net.Inet6Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.Socket

/** Jenis tes koneksi, sama dengan layar profil MeowBox. */
enum class ProfileTestMode { ICMP, TCP, URL }

/** Config terkunci tidak bisa diuji URL di proses layar (isinya tersegel): pakai tes TCP. */
fun effectiveTestMode(mode: ProfileTestMode, locked: Boolean): ProfileTestMode =
    if (locked && mode == ProfileTestMode.URL) ProfileTestMode.TCP else mode

/**
 * Tes semua akun dengan cara yang sama seperti MeowBox (konkurensi, batas waktu dan
 * URL dari setelan), simpan hasilnya ke database, laporkan tiap akun lewat [onEach].
 * Mengembalikan hasil yang masuk riwayat ping (id akun → ms, -1 = gagal).
 */
suspend fun testProfiles(
    context: Context,
    entities: List<ProxyEntity>,
    mode: ProfileTestMode,
    onEach: suspend (ProxyEntity) -> Unit,
    lockedIds: Set<Long> = emptySet(),
): Map<Long, Int> {
    val sem = Semaphore(DataStore.connectionTestConcurrent.coerceIn(1, 64))
    val timeoutMs = DataStore.connectionTestTimeout.coerceIn(500, 30000)
    val testUrl = DataStore.connectionTestURL.trim().ifBlank { "http://www.gstatic.com/generate_204" }
    val pings = ConcurrentHashMap<Long, Int>()
    coroutineScope {
        entities.map { entity ->
            async {
                sem.withPermit {
                    val effective = effectiveTestMode(mode, entity.id in lockedIds)
                    val updated = testOne(context, entity, effective, timeoutMs, testUrl)
                    // Hanya tes URL yang masuk riwayat; ping TCP/ICMP tidak sebanding dengannya.
                    if (effective == ProfileTestMode.URL) pings[updated.id] = if (updated.status == 1) updated.ping else -1
                    SagerDatabase.proxyDao.updateTestResult(updated.id, updated.status, updated.ping, updated.error)
                    onEach(updated)
                }
            }
        }.awaitAll()
    }
    // Hasil yang dicatat, supaya proses VPN bisa ikut mencatatnya (riwayat di sana menimpa yang di sini).
    return if (PingHistory.record(pings)) pings else emptyMap()
}

private suspend fun testOne(context: Context, entity: ProxyEntity, mode: ProfileTestMode, timeoutMs: Int, testUrl: String): ProxyEntity {
    val bean = entity.requireBean()
    val noServer = bean.serverAddress.isBlank() ||
        entity.type == ProxyEntity.TYPE_CHAIN ||
        entity.type == ProxyEntity.TYPE_PROXY_SET ||
        entity.type == ProxyEntity.TYPE_CONFIG
    var errMsg: String? = null
    val rtt = when (mode) {
        ProfileTestMode.ICMP -> if (noServer) {
            errMsg = context.getString(R.string.connection_test_icmp_ping_unavailable)
            -1
        } else {
            runCatching {
                val addr = InetAddress.getByName(bean.serverAddress)
                val pingBin = if (addr is Inet6Address) "ping6" else "ping"
                val timeoutSec = ((timeoutMs + 999) / 1000).coerceAtLeast(1)
                val proc = ProcessBuilder(pingBin, "-c", "1", "-W", timeoutSec.toString(), addr.hostAddress ?: bean.serverAddress)
                    .redirectErrorStream(true)
                    .start()
                val out = proc.inputStream.bufferedReader().use { it.readText() }
                if (proc.waitFor() == 0) {
                    Regex("time=([0-9.]+)").find(out)?.groupValues?.getOrNull(1)?.toDoubleOrNull()?.toInt()?.coerceAtLeast(1) ?: 1
                } else {
                    errMsg = context.getString(R.string.connection_test_icmp_ping_unavailable)
                    -1
                }
            }.getOrElse {
                errMsg = it.readableMessage
                -1
            }
        }

        ProfileTestMode.TCP -> if (noServer || bean.serverPort <= 0) {
            errMsg = context.getString(R.string.connection_test_tcp_ping_unavailable)
            -1
        } else {
            runCatching {
                val start = SystemClock.elapsedRealtime()
                Socket().use { it.connect(InetSocketAddress(bean.serverAddress, bean.serverPort), timeoutMs) }
                (SystemClock.elapsedRealtime() - start).toInt().coerceAtLeast(1)
            }.getOrElse {
                errMsg = it.readableMessage
                -1
            }
        }

        ProfileTestMode.URL -> runCatching {
            TestInstance(entity, testUrl, timeoutMs).doTest().coerceAtLeast(1)
        }.getOrElse {
            errMsg = it.readableMessage
            -1
        }
    }
    return if (rtt >= 0) {
        entity.copy(status = 1, ping = rtt, error = null)
    } else {
        entity.copy(status = 2, ping = 0, error = errMsg ?: "timeout")
    }
}

/** Layar konfigurasi lama (0=ICMP, 1=TCP, 2=URL): config terkunci tidak bisa diuji URL di proses UI → TCP. */
fun legacyTestMode(mode: Int, locked: Boolean): Int = if (locked && mode == 2) 1 else mode
