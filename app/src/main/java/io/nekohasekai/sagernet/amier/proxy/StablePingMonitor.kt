package io.nekohasekai.sagernet.amier.proxy

import android.os.PowerManager
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.Logs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Mode Ping Stabil di proses VPN: selama tersambung dan layar menyala, tiap [INTERVAL_MS]
 * menguji akun terpilih + anggota filter profil (maks. [MAX_MEMBERS]), lalu berpindah ke akun
 * dengan skor [StablePing] terbaik bila jelas lebih baik. Pilihan pengguna dari luar → Manual.
 */
object StablePingMonitor {
    private const val STALE_MS = 10 * 60_000L

    private var job: Job? = null
    private val samples = HashMap<Long, List<Int>>()
    private var lastApplied: Long? = null
    private var lastRoundAt = 0L

    @Synchronized
    fun start(scope: CoroutineScope) {
        job?.cancel()
        job = scope.launch(Dispatchers.IO) {
            var since = System.currentTimeMillis()
            while (isActive) {
                // Cek tiap 15 detik agar perubahan jeda di Pengaturan langsung berlaku.
                delay(15_000L)
                if (!StablePing.roundDue(System.currentTimeMillis() - since, DataStore.amierStableInterval)) continue
                since = System.currentTimeMillis()
                try {
                    if (DataStore.amierSelectMode != SelectMode.STABLE_PING.ordinal) {
                        reset()
                    } else if (DataStore.serviceState.canStop && screenOn()) {
                        round()
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Logs.w(e)
                }
            }
        }
    }

    @Synchronized
    fun stop() {
        job?.cancel()
        job = null
    }

    @Synchronized
    private fun reset() {
        samples.clear()
        lastApplied = null
    }

    private fun screenOn(): Boolean =
        SagerNet.application.getSystemService(PowerManager::class.java)?.isInteractive != false

    private fun members(selected: Long): List<ProxyEntity> {
        val autoGroup = AmierAutoGroup.groupId()
        val filter = DataStore.amierProfileFilter
        val groups = SagerDatabase.groupDao.allGroups().filter { it.id != autoGroup }
        val groupIds = if (filter != -1L && groups.any { it.id == filter }) listOf(filter) else groups.map { it.id }
        val all = groupIds.flatMap { SagerDatabase.proxyDao.getByGroup(it) }.filter { it.type != ProxyEntity.TYPE_PROXY_SET }
        val byId = all.associateBy { it.id }
        return StablePing.pickMembers(all.map { it.id }, selected, StablePing.clampMaxMembers(DataStore.amierStableMax)).mapNotNull { byId[it] }
    }

    private suspend fun round() {
        val selected = DataStore.selectedProxy
        synchronized(this) {
            if (StablePing.manualOverride(lastApplied, selected)) {
                // Akun dipilih dari luar layar Proxy (pintasan, layar lama, dasbor) → hormati sebagai Manual.
                DataStore.amierSelectMode = SelectMode.MANUAL.ordinal
                reset()
                return
            }
            val staleMs = maxOf(STALE_MS, 3L * StablePing.clampIntervalMinutes(DataStore.amierStableInterval) * 60_000L)
            if (System.currentTimeMillis() - lastRoundAt > staleMs) samples.clear()
            lastApplied = selected
        }
        val list = members(selected)
        synchronized(this) { samples.keys.retainAll(list.map { it.id }.toSet()) }
        if (list.isEmpty()) return
        testProfiles(SagerNet.application, list, ProfileTestMode.URL, onEach = { e ->
            synchronized(this) {
                samples[e.id] = StablePing.push(samples[e.id].orEmpty(), if (e.status == 1) e.ping else -1)
            }
        })
        val choice = synchronized(this) {
            lastRoundAt = System.currentTimeMillis()
            StablePing.choose(HashMap(samples), selected, DataStore.amierStableSwitch)
        } ?: return
        if (DataStore.amierSelectMode != SelectMode.STABLE_PING.ordinal || !DataStore.serviceState.canStop) return
        if (DataStore.selectedProxy != selected) return
        Logs.d("Ping Stabil: pindah ke $choice")
        synchronized(this) { lastApplied = choice }
        DataStore.selectedProxy = choice
        SagerNet.reloadService()
    }
}
