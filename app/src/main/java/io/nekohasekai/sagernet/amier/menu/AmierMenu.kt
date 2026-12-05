package io.nekohasekai.sagernet.amier.menu

enum class MenuSection { HOTSPOT, FEATURED, NETWORK, BACKUP, ADVANCED }

data class MenuEntry(val id: String, val section: MenuSection, val comingSoon: Boolean = false)

object AmierMenu {
    val entries: List<MenuEntry> = emptyList()
}
