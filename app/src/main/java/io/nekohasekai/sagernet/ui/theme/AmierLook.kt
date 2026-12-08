package io.nekohasekai.sagernet.ui.theme

/**
 * Tampilan tetap Amier Singbox: tema gelap biru tua, ikon kotak membulat.
 * Pengaturan tema bawaan MeowBox sudah dihapus; nilai tersimpan lama diabaikan.
 */
object AmierLook {
    val SETTINGS = AppearanceSettings(
        mode = ThemeMode.DARK,
        dynamicColor = false,
        accent = AccentPalette.AMIER,
        iconShape = IconBadgeShape.SQUARE,
        arrowShape = IconBadgeShape.CIRCLE,
    )
}
