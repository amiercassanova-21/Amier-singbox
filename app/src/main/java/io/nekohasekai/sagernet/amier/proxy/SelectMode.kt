package io.nekohasekai.sagernet.amier.proxy

import io.nekohasekai.sagernet.fmt.internal.ProxySetBean

/** Mode pemilihan akun di layar Proxy (urutan = urutan dropdown). */
enum class SelectMode { MANUAL, BEST_PING, STABLE_PING, LOAD_BALANCE }

/** Isi ProxySet internal "Amier Otomatis" untuk mode otomatis. */
data class AutoSetSpec(val management: Int, val type: Int, val groupId: Long?, val proxies: List<Long>)

/**
 * `null` = tidak perlu grup otomatis (Manual, Ping Stabil belum ada, atau tanpa akun).
 * `filterGroupId` -1 = semua profil (daftar akun), selain itu satu grup profil.
 */
fun autoSetSpec(mode: SelectMode, filterGroupId: Long, memberIds: List<Long>): AutoSetSpec? {
    val management = when (mode) {
        SelectMode.BEST_PING -> ProxySetBean.MANAGEMENT_URLTEST
        SelectMode.LOAD_BALANCE -> ProxySetBean.MANAGEMENT_BALANCER
        SelectMode.MANUAL, SelectMode.STABLE_PING -> return null
    }
    if (memberIds.isEmpty()) return null
    return if (filterGroupId == -1L) {
        AutoSetSpec(management, ProxySetBean.TYPE_LIST, null, memberIds.sorted())
    } else {
        AutoSetSpec(management, ProxySetBean.TYPE_GROUP, filterGroupId, emptyList())
    }
}

/** Akun pengganti bila grup otomatis tidak bisa dipakai: akun pertama, atau 0 (tidak ada). */
fun autoFallback(memberIds: List<Long>): Long = memberIds.firstOrNull() ?: 0L

/** Mode yang berlaku sesuai akun yang benar-benar terpilih. */
fun reconcileMode(mode: SelectMode, selectedId: Long, autoId: Long?): SelectMode {
    val auto = mode == SelectMode.BEST_PING || mode == SelectMode.LOAD_BALANCE
    return if (auto && autoId != null && selectedId != autoId) SelectMode.MANUAL else mode
}
