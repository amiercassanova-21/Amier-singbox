package io.nekohasekai.sagernet.amier.proxy

import io.nekohasekai.sagernet.CONNECTION_TEST_URL
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.fmt.internal.ProxySetBean
import moe.matsuri.nb4a.SingBoxOptions

/**
 * Outbound `amier-auto` (libcore/plugin/autopick) untuk grup "Amier Otomatis": Best Ping, Ping Stabil,
 * dan Load Balance. Mesinnya dari repo amier-vpnx, folder LoadBalance-bestping-pingstabil.
 */
object AutoPick {
    const val TYPE = "amier-auto"
    val BALANCE_SIZES = listOf(3, 5, 10)

    /** [tags]: akun → tag outbound. */
    fun outbound(bean: ProxySetBean, tags: List<Pair<ProxyEntity, String>>): SingBoxOptions.Outbound {
        SagerDatabase.pingRowDao.deleteOrphans()
        val stored = SagerDatabase.pingRowDao.all().associate { it.profileId to it.history }
        val pings = tags.associate { (e, _) -> e.id to if (e.status == 1) e.ping else null }
        val histories = tags.associate { (e, _) -> e.id to startHistory(stored[e.id], pings[e.id]) }
        // Akun dengan ping terkecil diuji lebih dulu; penting bila akunnya ratusan.
        val members = tags.map { (e, tag) -> e.id to tag }.sortedBy { pings[it.first] ?: Int.MAX_VALUE }
        return SingBoxOptions.Outbound().apply {
            type = TYPE
            _hack_config_map.putAll(
                options(
                    mode = mode(bean.management ?: ProxySetBean.MANAGEMENT_SELECTOR),
                    members = members,
                    histories = histories,
                    current = DataStore.amierAutoActive.substringBefore(','),
                    url = DataStore.connectionTestURL.trim().ifBlank { CONNECTION_TEST_URL },
                    intervalMinutes = StablePing.clampIntervalMinutes(DataStore.amierStableInterval),
                    switchPercent = StablePing.clampSwitchPercent(DataStore.amierStableSwitch),
                    testCount = StablePing.clampMaxMembers(DataStore.amierStableMax),
                    balanceMax = DataStore.amierBalanceMax,
                    balanceByScore = DataStore.amierBalanceByScore,
                    saver = DataStore.amierPingSaver,
                ),
            )
        }
    }

    // ---------- fungsi murni (diuji) ----------

    /** Riwayat awal: yang tersimpan, atau hasil tes terakhir dari sebelum riwayat ada. */
    fun startHistory(stored: String?, lastPing: Int?): String = stored?.takeIf { it.isNotEmpty() } ?: lastPing?.toString().orEmpty()

    /** Nama mode di inti untuk jenis ProxySet yang disimpan [autoSetSpec]. */
    fun mode(management: Int): String = when (management) {
        ProxySetBean.MANAGEMENT_URLTEST -> "lowest"
        ProxySetBean.MANAGEMENT_BALANCER -> "balance"
        else -> "stable"
    }

    fun options(
        mode: String,
        members: List<Pair<Long, String>>,
        histories: Map<Long, String>,
        current: String,
        url: String,
        intervalMinutes: Int,
        switchPercent: Int,
        testCount: Int,
        balanceMax: Int,
        balanceByScore: Boolean,
        saver: Int,
    ): Map<String, Any> {
        // Satu outbound satu akun: dua akun yang menghasilkan tag sama hanya dihitung sekali.
        val list = members.distinctBy { it.second }
        val common = mapOf(
            "outbounds" to list.map { it.second },
            "ids" to list.map { it.first.toString() },
            "histories" to list.map { histories[it.first].orEmpty() },
            "mode" to mode,
            "url" to url,
            "saver" to saver.coerceIn(0, 2),
        )
        return common + if (mode == "balance") {
            mapOf(
                "max_members" to (balanceMax.takeIf { it in BALANCE_SIZES } ?: BALANCE_SIZES.last()),
                "strategy" to if (balanceByScore) "score" else "equal",
            )
        } else {
            mapOf(
                "current" to current,
                "backup_interval" to "${intervalMinutes}m",
                "backup_count" to testCount,
                "switch_percent" to switchPercent,
            )
        }
    }

    /** Akun yang sedang dipakai, dari [DataStore.amierAutoActive]. */
    fun activeIds(stored: String): Set<Long> = stored.split(',').mapNotNull { it.toLongOrNull() }.toSet()
}
