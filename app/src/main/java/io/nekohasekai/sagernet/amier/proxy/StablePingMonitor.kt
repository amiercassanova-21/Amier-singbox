package io.nekohasekai.sagernet.amier.proxy

import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.Logs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Mode Ping Stabil di proses VPN: selama tersambung, tiap [INTERVAL_MS] menguji akun di filter
 * profil, lalu berpindah ke akun dengan skor [StablePing] terbaik bila jelas lebih baik.
 * Sampel disimpan lintas sambung-ulang agar perpindahan tidak bolak-balik.
 */
object StablePingMonitor {
    private const val INTERVAL_MS = 60_000L
    private const val MAX_MEMBERS = 30

    private var job: Job? = null
    private val samples = HashMap<Long, List<Int>>()

    @Synchronized
    fun start(scope: CoroutineScope) {
        job?.cancel()
        job = scope.launch(Dispatchers.IO) {
            while (isActive) {
                try {
                    if (DataStore.amierSelectMode == SelectMode.STABLE_PING.ordinal) round() else clear()
                } catch (e: Exception) {
                    Logs.w(e)
                }
                delay(INTERVAL_MS)
            }
        }
    }

    @Synchronized
    fun stop() {
        job?.cancel()
        job = null
    }

    @Synchronized
    private fun clear() = samples.clear()

    private fun members(): List<ProxyEntity> {
        val autoGroup = AmierAutoGroup.groupId()
        val filter = DataStore.amierProfileFilter
        val groups = SagerDatabase.groupDao.allGroups().filter { it.id != autoGroup }
        val ids = if (filter != -1L && groups.any { it.id == filter }) listOf(filter) else groups.map { it.id }
        return ids.flatMap { SagerDatabase.proxyDao.getByGroup(it) }
            .filter { it.type != ProxyEntity.TYPE_PROXY_SET }
            .take(MAX_MEMBERS)
    }

    private suspend fun round() {
        val list = members()
        synchronized(this) { samples.keys.retainAll(list.map { it.id }.toSet()) }
        if (list.isEmpty()) return
        testProfiles(SagerNet.application, list, ProfileTestMode.URL) { e ->
            synchronized(this) {
                samples[e.id] = StablePing.push(samples[e.id].orEmpty(), if (e.status == 1) e.ping else -1)
            }
        }
        val choice = synchronized(this) { StablePing.choose(HashMap(samples), DataStore.selectedProxy) } ?: return
        if (DataStore.amierSelectMode != SelectMode.STABLE_PING.ordinal || !DataStore.serviceState.canStop) return
        Logs.d("Ping Stabil: pindah ke $choice")
        DataStore.selectedProxy = choice
        SagerNet.reloadService()
    }
}
