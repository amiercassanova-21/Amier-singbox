package io.nekohasekai.sagernet.amier.proxy

import io.nekohasekai.sagernet.GroupType
import io.nekohasekai.sagernet.SagerNet
import io.nekohasekai.sagernet.amier.settings.WifiPause
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.GroupManager
import io.nekohasekai.sagernet.database.ProfileManager
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.database.ProxyGroup
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.fmt.internal.ProxySetBean
import io.nekohasekai.sagernet.group.GroupUpdater
import io.nekohasekai.sagernet.ktx.runOnDefaultDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * ProxySet internal "Amier Otomatis" untuk mode Best Ping / Ping Stabil / Load Balance. Disimpan di
 * grup sendiri (bukan grup akun) supaya tidak ikut menjadi anggotanya sendiri.
 */
object AmierAutoGroup {
    const val NAME = "Amier Otomatis"

    // Satu apply pada satu waktu: mencegah grup "Amier Otomatis" ganda.
    private val lock = Mutex()
    private val migration = Mutex()

    /** Entitas ProxySet internal bila sudah ada. Panggil dari luar thread utama. */
    fun entity(): ProxyEntity? = SagerDatabase.proxyDao.getById(DataStore.amierAutoProxy)
        ?.takeIf { it.type == ProxyEntity.TYPE_PROXY_SET }

    /** Id grup tempat ProxySet internal disimpan (disembunyikan di layar Proxy). */
    fun groupId(): Long? = entity()?.groupId

    /** Tentukan grup tujuan akun baru (lihat [importTarget]) dan jadikan tujuan pemindai QR & isian manual. */
    suspend fun useImportGroup(): ProxyGroup {
        // Dibaca lebih dulu: membuat grup bawaan bila belum ada satu pun.
        val last = DataStore.selectedGroup
        val basic = SagerDatabase.groupDao.allGroups().filter { it.type == GroupType.BASIC }
        val id = importTarget(DataStore.amierProfileFilter, last, basic.map { it.id }, groupId())
        val group = basic.firstOrNull { it.id == id } ?: GroupManager.createGroup(ProxyGroup(ungrouped = true))
        DataStore.selectedGroup = group.id
        return group
    }

    /**
     * Terapkan mode: mode otomatis → ProxySet internal dibuat/diperbarui lalu dipilih;
     * Manual → bila ProxySet internal sedang dipilih, pindah ke akun pertama.
     * VPN dimuat ulang bila sedang berjalan dan akun terpilih berubah/diperbarui.
     */
    suspend fun apply(mode: SelectMode, filterGroupId: Long, memberIds: List<Long>) = lock.withLock {
        applyLocked(mode, filterGroupId, memberIds)
    }

    /** Sekali setelah pembaruan: dulu Ping Stabil langsung mengganti akun terpilih, sekarang memakai grup ini. */
    suspend fun migrateStablePing() = migration.withLock {
        if (DataStore.amierPickMigrated) return@withLock
        if (DataStore.amierSelectMode == SelectMode.STABLE_PING.ordinal) {
            val autoGroup = groupId()
            val groups = SagerDatabase.groupDao.allGroups().map { it.id }.filter { it != autoGroup }
            val filter = DataStore.amierProfileFilter.takeIf { it in groups } ?: -1L
            val ids = (if (filter == -1L) groups else listOf(filter)).flatMap { g -> SagerDatabase.proxyDao.getByGroup(g).map { it.id } }
            apply(SelectMode.STABLE_PING, filter, ids)
        }
        DataStore.amierPickMigrated = true
    }

    /** Semua akun di HP ini: anggota mode otomatis untuk pilihan "Semua profil". */
    fun allAccounts(): List<ProxyEntity> = SagerDatabase.proxyDao.getAll().filter { it.id != DataStore.amierAutoProxy }

    /**
     * Setelah langganan diperbarui (juga di latar belakang, tanpa layar Proxy): segarkan daftar "Semua profil" dan
     * muat ulang VPN hanya bila akun yang dipakainya berubah.
     */
    suspend fun onSubscriptionUpdated(groupId: Long, changedIds: Set<Long>, membersChanged: Boolean) = lock.withLock {
        val auto = entity()
        val bean = auto?.proxySetBean
        val isList = bean?.type == ProxySetBean.TYPE_LIST
        if (auto != null && bean != null && isList && membersChanged) {
            bean.proxies = ArrayList(allAccounts().map { it.id }.sorted())
            auto.putBean(bean)
            ProfileManager.updateProfile(auto)
        }
        val affects = subscriptionAffectsVpn(
            DataStore.selectedProxy, auto?.id, if (isList) null else bean?.groupId, groupId, changedIds, membersChanged,
        )
        if (affects) reloadAfterUpdates()
    }

    private var reloadJob: Job? = null

    /**
     * Sekali saja untuk beberapa langganan: ditunggu sampai semuanya selesai diambil, karena memuat ulang di tengah
     * memutus pengambilan berikutnya. Penuh, supaya akun di grup selector ikut memakai data barunya.
     */
    private fun reloadAfterUpdates() {
        reloadJob?.cancel()
        reloadJob = runOnDefaultDispatcher {
            do delay(2_000) while (GroupUpdater.updating.isNotEmpty())
            // Dijeda di WiFi: tidak ada akun yang dimuat; config disusun ulang saat kembali ke data seluler.
            val paused = DataStore.amierWifiPause && WifiPause.wifiState(SagerNet.underlyingNetwork) == true
            if (!paused && DataStore.serviceState.canStop) SagerNet.reloadService(full = true)
        }
    }

    private suspend fun applyLocked(mode: SelectMode, filterGroupId: Long, memberIds: List<Long>) {
        val before = DataStore.selectedProxy
        val spec = autoSetSpec(mode, filterGroupId, memberIds)
        val existing = entity()
        if (spec == null) {
            // Grup otomatis kosong/tidak dipakai tidak boleh tetap terpilih (bisa jatuh ke DIRECT).
            if (existing != null && before == existing.id) {
                DataStore.selectedProxy = autoFallback(memberIds)
            }
        } else {
            val current = existing?.proxySetBean
            val unchanged = existing != null && current != null && before == existing.id &&
                current.management == spec.management && current.type == spec.type &&
                current.groupId == (spec.groupId ?: 0L) && current.proxies.sorted() == spec.proxies
            if (unchanged) return
            val bean = (existing?.proxySetBean ?: ProxySetBean().apply { initializeDefaultValues() }).apply {
                name = NAME
                management = spec.management
                type = spec.type
                groupId = spec.groupId ?: 0L
                proxies = ArrayList(spec.proxies)
            }
            val id = if (existing == null) {
                val group = GroupManager.createGroup(ProxyGroup(name = NAME))
                ProfileManager.createProfile(group.id, bean).id.also { DataStore.amierAutoProxy = it }
            } else {
                existing.putBean(bean)
                ProfileManager.updateProfile(existing)
                existing.id
            }
            // Mulai dari akun yang dipakai sebelumnya sampai hasil ping menunjuk yang lain.
            if (before != id && before != 0L) DataStore.amierAutoActive = before.toString()
            DataStore.selectedProxy = id
        }
        val after = DataStore.selectedProxy
        if (DataStore.serviceState.canStop && (after != before || (spec != null && existing != null))) {
            SagerNet.reloadService()
        }
    }
}
