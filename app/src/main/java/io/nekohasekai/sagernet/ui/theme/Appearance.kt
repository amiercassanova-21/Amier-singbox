package io.nekohasekai.sagernet.ui.theme

import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import io.nekohasekai.sagernet.Action
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

enum class SchemePlatform(
    @StringRes val labelRes: Int,
) {
    PHONE(R.string.ui_scheme_platform_phone),
    WATCH(R.string.ui_scheme_platform_watch),
}

enum class ThemeMode(
    @StringRes val labelRes: Int,
) {
    SYSTEM(R.string.ui_theme_system),
    LIGHT(R.string.ui_theme_light),
    DARK(R.string.ui_theme_dark),
}

enum class AccentPalette(
    @StringRes val labelRes: Int,
    val seed: Color,
) {
    AMIER(R.string.amier_accent, Color(0xFF7CC8FF)),
    DEFAULT(R.string.ui_accent_default, Color(0xFF415F91)),
    OLIVE(R.string.ui_accent_olive, Color(0xFF4A672D)),
    PINK(R.string.ui_accent_pink, Color(0xFFB94073)),
    RED(R.string.ui_accent_red, Color(0xFFBA1A1A)),
    ORANGE(R.string.ui_accent_orange, Color(0xFF944A00)),
    AMBER(R.string.ui_accent_amber, Color(0xFF8C5300)),
    YELLOW(R.string.ui_accent_yellow, Color(0xFF795900)),
    LIME(R.string.ui_accent_lime, Color(0xFF5E6400)),
    GREEN(R.string.ui_accent_green, Color(0xFF006D39)),
    CYAN(R.string.ui_accent_cyan, Color(0xFF006A64)),
    TEAL(R.string.ui_accent_teal, Color(0xFF006874)),
    LIGHT_BLUE(R.string.ui_accent_light_blue, Color(0xFF00639B)),
    BLUE(R.string.ui_accent_blue, Color(0xFF335BBC)),
    INDIGO(R.string.ui_accent_indigo, Color(0xFF5355A9)),
    PURPLE(R.string.ui_accent_purple, Color(0xFF6750A4)),
    DEEP_PURPLE(R.string.ui_accent_deep_purple, Color(0xFF7E42A4)),
    BLUE_GREY(R.string.ui_accent_blue_grey, Color(0xFF575D7E)),
    BROWN(R.string.ui_accent_brown, Color(0xFF7D524A)),
    GREY(R.string.ui_accent_grey, Color(0xFF5F6162)),
}

enum class PaletteStyle(
    @StringRes val labelRes: Int,
) {
    TonalSpot(R.string.ui_palette_tonal_spot),
    Neutral(R.string.ui_palette_neutral),
    Vibrant(R.string.ui_palette_vibrant),
    Expressive(R.string.ui_palette_expressive),
    Rainbow(R.string.ui_palette_rainbow),
    FruitSalad(R.string.ui_palette_fruit_salad),
    Monochrome(R.string.ui_palette_monochrome),
    Fidelity(R.string.ui_palette_fidelity),
    Content(R.string.ui_palette_content),
    Cmf(R.string.ui_palette_cmf),
    ;

    val supportsSpec2025: Boolean
        get() = this == TonalSpot || this == Neutral || this == Vibrant || this == Expressive

    val forcesSpec2026: Boolean
        get() = this == Cmf

    val offeredSpecs: List<ColorSpec>
        get() =
            when {
                forcesSpec2026 -> listOf(ColorSpec.SPEC_2026)
                supportsSpec2025 -> listOf(ColorSpec.SPEC_2021, ColorSpec.SPEC_2025, ColorSpec.SPEC_2026)
                else -> listOf(ColorSpec.SPEC_2021, ColorSpec.SPEC_2026)
            }
}

enum class BarEffect(
    @StringRes val labelRes: Int,
) {
    BLUR(R.string.ui_bar_effect_blur),
    LIQUID_GLASS(R.string.ui_bar_effect_liquid_glass),
}

enum class NavigationBarStyle(
    @StringRes val labelRes: Int,
) {
    FLOATING(R.string.ui_nav_bar_floating),
    MATERIAL(R.string.ui_nav_bar_material),
}

enum class ColorSpec(
    @StringRes val labelRes: Int,
) {
    SPEC_2021(R.string.ui_color_spec_2021),
    SPEC_2025(R.string.ui_color_spec_2025),
    SPEC_2026(R.string.ui_color_spec_2026),
}

data class RoleOverrides(
    val primary: Int = 0,
    val secondary: Int = 0,
    val tertiary: Int = 0,
    val neutral: Int = 0,
    val neutralVariant: Int = 0,
    val error: Int = 0,
) {
    val isEmpty: Boolean
        get() = primary == 0 && secondary == 0 && tertiary == 0 && neutral == 0 && neutralVariant == 0 && error == 0

    val count: Int
        get() = listOf(primary, secondary, tertiary, neutral, neutralVariant, error).count { it != 0 }
}

data class AppearanceSettings(
    val mode: ThemeMode = ThemeMode.DARK,
    val dynamicColor: Boolean = false,
    val accent: AccentPalette = AccentPalette.AMIER,
    val amoled: Boolean = false,
    val blur: Boolean = true,
    val barEffect: BarEffect = BarEffect.BLUR,
    val navigationBarStyle: NavigationBarStyle = NavigationBarStyle.FLOATING,
    val fontFamily: AppFontFamily = AppFontFamily.AMIER,
    val customFontName: String = "",
    val customFontRevision: Int = 0,
    val iconStyle: IconStyle = IconStyle.FILLED,
    val iconShape: IconBadgeShape = IconBadgeShape.CLOVER_4_LEAF,
    val arrowShape: IconBadgeShape = IconBadgeShape.COOKIE_9_SIDED,
    val arrowIconStyle: ArrowIconStyle = ArrowIconStyle.CHEVRON,
    val profileDualColumn: Boolean = false,
    val paletteStyle: PaletteStyle = PaletteStyle.TonalSpot,
    val colorSpec: ColorSpec = ColorSpec.SPEC_2025,
    val schemePlatform: SchemePlatform = SchemePlatform.PHONE,
    val contrast: Float = 0f,
    val customSeed: Int = 0,
    val cmfTertiarySeed: Int = 0,
    val roleOverrides: RoleOverrides = RoleOverrides(),
    val animateColorChange: Boolean = false,
    val colorAnimationMs: Int = COLOR_ANIM_DEFAULT_MS,
    val uiScale: Float = UI_SCALE_DEFAULT,
    val fontScale: Float = FONT_SCALE_DEFAULT,
    val autoScaleUi: Boolean = false,
    val hapticsEnabled: Boolean = true,
)

val AppearanceSettings.seedColor: Color
    get() = if (customSeed != 0) Color(customSeed) else accent.seed

private const val KEY_HAPTICS = "ui_haptics_enabled"

object Appearance {
    private lateinit var appContext: Context

    @OptIn(ExperimentalCoroutinesApi::class)
    private val persistScope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))

    private val _settings = MutableStateFlow(AppearanceSettings())
    val settings: StateFlow<AppearanceSettings> = _settings.asStateFlow()

    fun init(context: Context) {
        if (::appContext.isInitialized) return
        appContext = context.applicationContext
        reload(broadcast = false)
    }

    fun reload(broadcast: Boolean = true) {
        // Amier: tampilan tetap; setelan tema lama tidak dibaca lagi.
        val loaded = AmierLook.SETTINGS.copy(
            hapticsEnabled = DataStore.configurationStore.getBoolean(KEY_HAPTICS, true),
        )
        _settings.value = loaded
        if (::appContext.isInitialized) {
            persistScope.launch {
                syncNotificationTheme(appContext, loaded, broadcast = broadcast)
            }
        }
    }

    private fun syncNotificationTheme(
        context: Context,
        settings: AppearanceSettings,
        broadcast: Boolean,
    ) {
        runCatching {
            val (bgColor, accentColor) = resolveNotificationColors(context, settings)
            DataStore.notificationBgColor = bgColor
            DataStore.notificationAccentColor = accentColor
            if (broadcast) {
                context.sendBroadcast(
                    Intent(Action.THEME_CHANGED)
                        .setPackage(context.packageName)
                        .putExtra(Action.EXTRA_NOTIFICATION_COLOR, bgColor),
                )
            }
        }
    }
}
