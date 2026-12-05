package io.nekohasekai.sagernet.amier.proxy

enum class SelectMode { MANUAL, BEST_PING, STABLE_PING, LOAD_BALANCE }

data class AutoSetSpec(val management: Int, val type: Int, val groupId: Long?, val proxies: List<Long>)

fun autoSetSpec(mode: SelectMode, filterGroupId: Long, memberIds: List<Long>): AutoSetSpec? = null
