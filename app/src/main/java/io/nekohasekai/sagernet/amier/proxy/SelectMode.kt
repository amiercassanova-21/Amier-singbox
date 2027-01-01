package io.nekohasekai.sagernet.amier.proxy

import io.nekohasekai.sagernet.fmt.internal.ProxySetBean

/** Mode pemilihan akun di layar Proxy (urutan = urutan dropdown). */
enum class SelectMode { MANUAL, BEST_PING, STABLE_PING, LOAD_BALANCE }

/** Isi ProxySet internal "Amier Otomatis" untuk mode otomatis. */
data class AutoSetSpec(val management: Int, val type: Int, val groupId: Long?, val proxies: List<Long>)

/**
 * `null` = tidak perlu grup otomatis (Manual atau tanpa akun).
 * `filterGroupId` -1 = semua profil (daftar akun), selain itu satu grup profil.
 */
fun autoSetSpec(mode: SelectMode, filterGroupId: Long, memberIds: List<Long>): AutoSetSpec? {
    val management = when (mode) {
        SelectMode.BEST_PING -> ProxySetBean.MANAGEMENT_URLTEST
        SelectMode.LOAD_BALANCE -> ProxySetBean.MANAGEMENT_BALANCER
        SelectMode.STABLE_PING -> ProxySetBean.MANAGEMENT_SELECTOR
        SelectMode.MANUAL -> return null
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
    // 0 = tidak ada akun terpilih (grup dikosongkan/dihapus), bukan pilihan manual.
    return if (mode != SelectMode.MANUAL && autoId != null && selectedId != 0L && selectedId != autoId) SelectMode.MANUAL else mode
}

/**
 * VPN perlu dimuat ulang setelah langganan grup [updatedGroupId] diperbarui? [autoGroupId] = grup sumber mode otomatis,
 * `null` = semua profil. [changedIds] = akun yang isinya berubah (bukan hanya nama); [membersChanged] = ada akun baru atau dihapus.
 */
fun subscriptionAffectsVpn(
    selectedId: Long,
    autoId: Long?,
    autoGroupId: Long?,
    updatedGroupId: Long,
    changedIds: Set<Long>,
    membersChanged: Boolean,
): Boolean = if (selectedId != autoId) {
    selectedId in changedIds
} else {
    (autoGroupId == null || autoGroupId == updatedGroupId) && (membersChanged || changedIds.isNotEmpty())
}

/** Mode yang harus disimpan bila belum pernah ada: Ping Stabil untuk pemasangan baru, Manual bila sudah punya akun. */
fun firstMode(stored: Int?, hasAccounts: Boolean): SelectMode? = when {
    stored != null -> null
    hasAccounts -> SelectMode.MANUAL
    else -> SelectMode.STABLE_PING
}

/**
 * Grup tujuan akun baru: profil yang sedang dibuka di layar Proxy, lalu grup terakhir, lalu grup biasa pertama.
 * [basicIds] tanpa langganan (isinya ditimpa saat diperbarui). `null` = belum ada grup yang cocok.
 */
fun importTarget(filterGroupId: Long, lastGroupId: Long, basicIds: List<Long>, autoGroupId: Long?): Long? {
    val allowed = basicIds.filter { it != autoGroupId }
    return listOf(filterGroupId, lastGroupId).firstOrNull { it in allowed } ?: allowed.firstOrNull()
}
