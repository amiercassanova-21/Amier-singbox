package io.nekohasekai.sagernet.amier

import io.nekohasekai.sagernet.amier.menu.AmierMenu
import io.nekohasekai.sagernet.ui.theme.AccentPalette
import io.nekohasekai.sagernet.ui.theme.AmierLook
import io.nekohasekai.sagernet.ui.background.BackgroundType
import io.nekohasekai.sagernet.ui.theme.IconBadgeShape
import io.nekohasekai.sagernet.ui.theme.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FixedLookTest {
    @Test fun tampilanTetapAmier() {
        val s = AmierLook.SETTINGS
        assertEquals(ThemeMode.DARK, s.mode)
        assertFalse(s.dynamicColor)
        assertEquals(AccentPalette.AMIER, s.accent)
        assertEquals(IconBadgeShape.SQUARE, s.iconShape)
        assertEquals(IconBadgeShape.CIRCLE, s.arrowShape)
        assertEquals(BackgroundType.NONE, s.backgroundType)
    }

    @Test fun menuTampilanDihapus() = assertTrue(AmierMenu.entries.none { it.id == "ui_customization" })
}
