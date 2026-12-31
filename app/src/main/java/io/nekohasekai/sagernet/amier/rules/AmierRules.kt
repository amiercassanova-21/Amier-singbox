package io.nekohasekai.sagernet.amier.rules

import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.database.ProfileManager
import io.nekohasekai.sagernet.database.RuleEntity
import io.nekohasekai.sagernet.database.SagerDatabase
import io.nekohasekai.sagernet.ktx.app

/** Aturan yang diatur lewat layar Aturan (blokir iklan, blokir QUIC, situs tanpa VPN). Panggil di luar thread utama. */
object AmierRules {
    private const val DIRECT = -1L
    private const val BLOCK = -2L

    data class State(val blockAds: Boolean, val blockQuic: Boolean, val sites: List<String>)

    private fun RuleEntity.isAds() = outbound == BLOCK && domains.trim() == SiteRules.ADS && ip.isBlank() && port.isBlank()

    private fun RuleEntity.isQuic() = outbound == BLOCK && port.trim() == "443" && network == "udp" && domains.isBlank() && ip.isBlank() && packages.isEmpty()

    /** Aturan "situs tanpa VPN": dikenali dari nomornya, dan masih berupa daftar situs yang langsung. */
    private fun sitesRule(): RuleEntity? = SagerDatabase.rulesDao.getById(DataStore.amierSitesRule)
        ?.takeIf { it.outbound == DIRECT && it.domains.isNotBlank() && it.ip.isBlank() && it.port.isBlank() && it.packages.isEmpty() }

    suspend fun load(): State {
        val rules = ProfileManager.getRules()
        val sites = sitesRule()
        return State(
            blockAds = rules.any { it.enabled && it.isAds() },
            blockQuic = rules.any { it.enabled && it.isQuic() },
            sites = if (sites?.enabled == true) SiteRules.parse(sites.domains) else emptyList(),
        )
    }

    suspend fun setBlockAds(on: Boolean) = setBlock(on, { it.isAds() }) {
        RuleEntity(name = app.getString(R.string.route_opt_block_ads), domains = SiteRules.ADS, outbound = BLOCK)
    }

    suspend fun setBlockQuic(on: Boolean) = setBlock(on, { it.isQuic() }) {
        RuleEntity(name = app.getString(R.string.route_opt_block_quic), port = "443", network = "udp", outbound = BLOCK)
    }

    private suspend fun setBlock(on: Boolean, match: (RuleEntity) -> Boolean, create: () -> RuleEntity) {
        val found = ProfileManager.getRules().filter(match)
        when {
            !on -> found.filter { it.enabled }.forEach { ProfileManager.updateRule(it.apply { enabled = false }) }
            found.none { it.enabled } -> found.firstOrNull()?.let { ProfileManager.updateRule(it.apply { enabled = true }) }
                ?: ProfileManager.createRule(create().apply { enabled = true })
        }
    }

    /** false bila situs itu sudah tercakup. */
    suspend fun addSite(site: String): Boolean {
        val sites = load().sites
        if (SiteRules.covers(sites, site)) return false
        // Situs di bawah yang baru tidak perlu disebut sendiri lagi.
        saveSites(sites.filterNot { it.endsWith(".$site") } + site)
        return true
    }

    suspend fun removeSite(site: String) = saveSites(load().sites - site)

    private suspend fun saveSites(sites: List<String>) {
        val rule = sitesRule()
        when {
            rule == null -> if (sites.isNotEmpty()) {
                val name = app.getString(R.string.amier_sites_rule)
                DataStore.amierSitesRule = ProfileManager.createRule(RuleEntity(name = name, domains = SiteRules.join(sites), outbound = DIRECT, enabled = true)).id
            }
            sites.isEmpty() -> ProfileManager.deleteRule(rule.id)
            else -> ProfileManager.updateRule(rule.apply { domains = SiteRules.join(sites); enabled = true })
        }
    }
}
