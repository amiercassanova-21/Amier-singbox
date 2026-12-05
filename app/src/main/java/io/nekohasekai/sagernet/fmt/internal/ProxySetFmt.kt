package io.nekohasekai.sagernet.fmt.internal

import io.nekohasekai.sagernet.database.ProxyEntity
import io.nekohasekai.sagernet.database.SagerDatabase
import moe.matsuri.nb4a.SingBoxOptions

fun ProxySetBean.resolveMembers(selfId: Long): List<ProxyEntity> {
    val raw = when (type) {
        ProxySetBean.TYPE_GROUP -> {
            val gid = groupId ?: 0L
            if (gid <= 0L) {
                emptyList()
            } else {
                val all = SagerDatabase.proxyDao.getByGroup(gid)
                val regex = groupFilterNotRegex?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    runCatching { Regex(it) }.getOrNull()
                }
                if (regex != null) {
                    all.filterNot { regex.containsMatchIn(it.displayName()) }
                } else {
                    all
                }
            }
        }

        else -> {
            val ids = proxies.orEmpty()
            if (ids.isEmpty()) {
                emptyList()
            } else {
                val map = SagerDatabase.proxyDao.getEntities(ids).associateBy { it.id }
                ids.mapNotNull { map[it] }
            }
        }
    }
    return raw.filter { it.id != selfId && it.type != ProxyEntity.TYPE_PROXY_SET }
        .distinctBy { it.id }
}

fun buildSingBoxOutboundProxySetBean(
    bean: ProxySetBean,
    outbounds: List<String>,
): SingBoxOptions.Outbound {
    val members = if (outbounds.isEmpty()) listOf("direct") else outbounds
    return SingBoxOptions.Outbound().apply {
        when (bean.management) {
            ProxySetBean.MANAGEMENT_URLTEST -> {
                type = "urltest"
                _hack_config_map["outbounds"] = members
                bean.testURL?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    _hack_config_map["url"] = it
                }
                bean.interval?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    _hack_config_map["interval"] = it
                }
                if ((bean.testTolerance ?: 0) > 0) {
                    _hack_config_map["tolerance"] = bean.testTolerance
                }
                bean.testIdleTimeout?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    _hack_config_map["idle_timeout"] = it
                }
                if (bean.interruptExistConnections == true) {
                    _hack_config_map["interrupt_exist_connections"] = true
                }
            }

            ProxySetBean.MANAGEMENT_BALANCER -> {
                type = "balancer"
                _hack_config_map["outbounds"] = members
                bean.interval?.trim()?.takeIf { it.isNotEmpty() }?.let {
                    _hack_config_map["interval"] = it
                }
            }

            else -> {
                type = "selector"
                _hack_config_map["outbounds"] = members
                if (bean.interruptExistConnections == true) {
                    _hack_config_map["interrupt_exist_connections"] = true
                }
            }
        }
    }
}
