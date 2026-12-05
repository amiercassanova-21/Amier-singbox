package io.nekohasekai.sagernet.ui.theme

import android.content.Context
import android.content.Intent
import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import io.nekohasekai.sagernet.Action
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ui.background.BackgroundType
import io.nekohasekai.sagernet.ui.background.presets.RandomInterval
import java.util.Locale
import kotlin.math.abs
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

enum class PaletteRole(
    @StringRes val labelRes: Int,
) {
    PRIMARY(R.string.ui_role_primary),
    SECONDARY(R.string.ui_role_secondary),
    TERTIARY(R.string.ui_role_tertiary),
    NEUTRAL(R.string.ui_role_neutral),
    NEUTRAL_VARIANT(R.string.ui_role_neutral_variant),
    ERROR(R.string.ui_role_error),
}

fun RoleOverrides.get(role: PaletteRole): Int = when (role) {
    PaletteRole.PRIMARY -> primary
    PaletteRole.SECONDARY -> secondary
    PaletteRole.TERTIARY -> tertiary
    PaletteRole.NEUTRAL -> neutral
    PaletteRole.NEUTRAL_VARIANT -> neutralVariant
    PaletteRole.ERROR -> error
}

fun RoleOverrides.withRole(
    role: PaletteRole,
    argb: Int,
): RoleOverrides = when (role) {
    PaletteRole.PRIMARY -> copy(primary = argb)
    PaletteRole.SECONDARY -> copy(secondary = argb)
    PaletteRole.TERTIARY -> copy(tertiary = argb)
    PaletteRole.NEUTRAL -> copy(neutral = argb)
    PaletteRole.NEUTRAL_VARIANT -> copy(neutralVariant = argb)
    PaletteRole.ERROR -> copy(error = argb)
}

enum class ContrastPreset(
    @StringRes val labelRes: Int,
    val value: Float,
) {
    REDUCED(R.string.ui_contrast_reduced, -1f),
    STANDARD(R.string.ui_contrast_standard, 0f),
    MEDIUM(R.string.ui_contrast_medium, 0.5f),
    HIGH(R.string.ui_contrast_high, 1f),
}

const val CONTRAST_MIN = -1f
const val CONTRAST_MAX = 1f
const val CONTRAST_STEP = 0.1f

fun Float.coerceToContrast(): Float = (Math.round(coerceIn(CONTRAST_MIN, CONTRAST_MAX) / CONTRAST_STEP) * CONTRAST_STEP).let {
    if (abs(it) < 0.01f) 0f else it
}

fun Float.contrastLabel(context: Context): String {
    ContrastPreset.entries.firstOrNull { abs(it.value - this) < 0.01f }?.let { return context.getString(it.labelRes) }
    return String.format(Locale.US, "%+.1f", this)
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
    val backgroundType: BackgroundType = BackgroundType.NONE,
    val backgroundParallax: Boolean = true,
    val randomInterval: RandomInterval = RandomInterval.ON_LAUNCH,
    val seasonalThemes: Boolean = true,
)

val AppearanceSettings.seedColor: Color
    get() = if (customSeed != 0) Color(customSeed) else accent.seed

private object AppearancePrefKeys {
    const val MODE = "ui_mode"
    const val DYNAMIC = "ui_dynamic"
    const val ACCENT = "ui_accent"
    const val AMOLED = "ui_amoled"
    const val BLUR = "ui_blur"
    const val BAR_EFFECT = "ui_bar_effect"
    const val NAV_BAR_STYLE = "ui_navigation_bar_style"
    const val FONT_FAMILY = "ui_font_family"
    const val CUSTOM_FONT_NAME = "ui_custom_font_name"
    const val ICON_STYLE = "ui_icon_style"
    const val ICON_SHAPE = "ui_icon_shape"
    const val ARROW_SHAPE = "ui_arrow_shape"
    const val ARROW_ICON_STYLE = "ui_arrow_icon_style"
    const val PROFILE_DUAL_COLUMN = "ui_profile_dual_column"
    const val PALETTE_STYLE = "ui_palette_style"
    const val COLOR_SPEC = "ui_color_spec"
    const val SCHEME_PLATFORM = "ui_scheme_platform"
    const val CONTRAST = "ui_contrast"
    const val CUSTOM_SEED = "ui_custom_seed"
    const val CMF_TERTIARY = "ui_cmf_tertiary_seed"
    const val ROLE_PRIMARY = "ui_role_primary"
    const val ROLE_SECONDARY = "ui_role_secondary"
    const val ROLE_TERTIARY = "ui_role_tertiary"
    const val ROLE_NEUTRAL = "ui_role_neutral"
    const val ROLE_NEUTRAL_VARIANT = "ui_role_neutral_variant"
    const val ROLE_ERROR = "ui_role_error"
    const val ANIMATE_COLOR = "ui_animate_color_change"
    const val COLOR_ANIM_MS = "ui_color_animation_ms"
    const val UI_SCALE = "ui_scale"
    const val FONT_SCALE = "ui_font_scale"
    const val AUTO_SCALE_UI = "ui_auto_scale_ui"
    const val HAPTICS = "ui_haptics_enabled"
    const val BACKGROUND_TYPE = "ui_background_type"
    const val BACKGROUND_PARALLAX = "ui_background_parallax"
    const val RANDOM_INTERVAL = "ui_random_interval"
    const val SEASONAL_THEMES = "ui_seasonal_themes"
    const val LAST_RANDOM = "ui_last_random_background"
}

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
        val store = DataStore.configurationStore
        val d = AppearanceSettings()
        val loaded =
            AppearanceSettings(
                mode =
                    runCatching { ThemeMode.valueOf(store.getString(AppearancePrefKeys.MODE, null).orEmpty()) }
                        .getOrDefault(d.mode),
                dynamicColor = store.getBoolean(AppearancePrefKeys.DYNAMIC, d.dynamicColor),
                accent =
                    runCatching { AccentPalette.valueOf(store.getString(AppearancePrefKeys.ACCENT, null).orEmpty()) }
                        .getOrDefault(d.accent),
                amoled = store.getBoolean(AppearancePrefKeys.AMOLED, d.amoled),
                blur = store.getBoolean(AppearancePrefKeys.BLUR, d.blur),
                barEffect =
                    runCatching { BarEffect.valueOf(store.getString(AppearancePrefKeys.BAR_EFFECT, null).orEmpty()) }
                        .getOrDefault(d.barEffect),
                navigationBarStyle =
                    runCatching {
                        NavigationBarStyle.valueOf(store.getString(AppearancePrefKeys.NAV_BAR_STYLE, null).orEmpty())
                    }.getOrDefault(d.navigationBarStyle),
                fontFamily =
                    runCatching {
                        AppFontFamily.valueOf(store.getString(AppearancePrefKeys.FONT_FAMILY, null).orEmpty())
                    }.getOrDefault(d.fontFamily),
                customFontName = store.getString(AppearancePrefKeys.CUSTOM_FONT_NAME, d.customFontName).orEmpty(),
                iconStyle =
                    runCatching {
                        IconStyle.valueOf(store.getString(AppearancePrefKeys.ICON_STYLE, null).orEmpty())
                    }.getOrDefault(d.iconStyle),
                iconShape =
                    runCatching {
                        IconBadgeShape.valueOf(store.getString(AppearancePrefKeys.ICON_SHAPE, null).orEmpty())
                    }.getOrDefault(d.iconShape),
                arrowShape =
                    runCatching {
                        IconBadgeShape.valueOf(store.getString(AppearancePrefKeys.ARROW_SHAPE, null).orEmpty())
                    }.getOrDefault(d.arrowShape),
                arrowIconStyle =
                    runCatching {
                        ArrowIconStyle.valueOf(store.getString(AppearancePrefKeys.ARROW_ICON_STYLE, null).orEmpty())
                    }.getOrDefault(d.arrowIconStyle),
                profileDualColumn = store.getBoolean(AppearancePrefKeys.PROFILE_DUAL_COLUMN, d.profileDualColumn),
                paletteStyle =
                    runCatching {
                        PaletteStyle.valueOf(store.getString(AppearancePrefKeys.PALETTE_STYLE, null).orEmpty())
                    }.getOrDefault(d.paletteStyle),
                colorSpec =
                    runCatching { ColorSpec.valueOf(store.getString(AppearancePrefKeys.COLOR_SPEC, null).orEmpty()) }
                        .getOrDefault(d.colorSpec),
                schemePlatform =
                    runCatching {
                        SchemePlatform.valueOf(store.getString(AppearancePrefKeys.SCHEME_PLATFORM, null).orEmpty())
                    }.getOrDefault(d.schemePlatform),
                contrast = store.getFloat(AppearancePrefKeys.CONTRAST, d.contrast).coerceToContrast(),
                customSeed = store.getInt(AppearancePrefKeys.CUSTOM_SEED, d.customSeed),
                cmfTertiarySeed = store.getInt(AppearancePrefKeys.CMF_TERTIARY, d.cmfTertiarySeed),
                roleOverrides =
                    RoleOverrides(
                        primary = store.getInt(AppearancePrefKeys.ROLE_PRIMARY, 0),
                        secondary = store.getInt(AppearancePrefKeys.ROLE_SECONDARY, 0),
                        tertiary = store.getInt(AppearancePrefKeys.ROLE_TERTIARY, 0),
                        neutral = store.getInt(AppearancePrefKeys.ROLE_NEUTRAL, 0),
                        neutralVariant = store.getInt(AppearancePrefKeys.ROLE_NEUTRAL_VARIANT, 0),
                        error = store.getInt(AppearancePrefKeys.ROLE_ERROR, 0),
                    ),
                animateColorChange = store.getBoolean(AppearancePrefKeys.ANIMATE_COLOR, d.animateColorChange),
                colorAnimationMs =
                    store.getInt(AppearancePrefKeys.COLOR_ANIM_MS, d.colorAnimationMs).coerceToColorAnimMs(),
                uiScale = store.getFloat(AppearancePrefKeys.UI_SCALE, d.uiScale).coerceToUiScale(),
                fontScale = store.getFloat(AppearancePrefKeys.FONT_SCALE, d.fontScale).coerceToFontScale(),
                autoScaleUi = store.getBoolean(AppearancePrefKeys.AUTO_SCALE_UI, d.autoScaleUi),
                hapticsEnabled = store.getBoolean(AppearancePrefKeys.HAPTICS, d.hapticsEnabled),
                backgroundType =
                    runCatching {
                        BackgroundType.valueOf(store.getString(AppearancePrefKeys.BACKGROUND_TYPE, null).orEmpty())
                    }.getOrDefault(d.backgroundType),
                backgroundParallax = store.getBoolean(AppearancePrefKeys.BACKGROUND_PARALLAX, d.backgroundParallax),
                randomInterval =
                    runCatching {
                        RandomInterval.valueOf(store.getString(AppearancePrefKeys.RANDOM_INTERVAL, null).orEmpty())
                    }.getOrDefault(d.randomInterval),
                seasonalThemes = store.getBoolean(AppearancePrefKeys.SEASONAL_THEMES, d.seasonalThemes),
            )
        _settings.value = loaded
        if (::appContext.isInitialized) {
            persistScope.launch {
                syncNotificationTheme(appContext, loaded, broadcast = broadcast)
            }
        }
    }

    fun setMode(mode: ThemeMode) = update { it.copy(mode = mode) }

    fun setDynamicColor(enabled: Boolean) = update { it.copy(dynamicColor = enabled) }

    fun setAccent(accent: AccentPalette) = update { it.copy(accent = accent) }

    fun setAmoled(enabled: Boolean) = update { it.copy(amoled = enabled) }

    fun setBlur(enabled: Boolean) = update { it.copy(blur = enabled) }

    fun setBarEffect(effect: BarEffect) = update { it.copy(barEffect = effect) }

    fun setNavigationBarStyle(style: NavigationBarStyle) = update { it.copy(navigationBarStyle = style) }

    fun setFontFamily(family: AppFontFamily) = update { it.copy(fontFamily = family) }

    fun setCustomFontImported(name: String) = update {
        it.copy(
            fontFamily = AppFontFamily.CUSTOM,
            customFontName = name,
            customFontRevision = it.customFontRevision + 1,
        )
    }

    fun setIconStyle(style: IconStyle) = update { it.copy(iconStyle = style) }

    fun setIconShape(shape: IconBadgeShape) = update { it.copy(iconShape = shape) }

    fun setArrowShape(shape: IconBadgeShape) = update { it.copy(arrowShape = shape) }

    fun setArrowIconStyle(style: ArrowIconStyle) = update { it.copy(arrowIconStyle = style) }

    fun setProfileDualColumn(enabled: Boolean) = update { it.copy(profileDualColumn = enabled) }

    fun setPaletteStyle(style: PaletteStyle) = update { it.copy(paletteStyle = style) }

    fun setColorSpec(spec: ColorSpec) = update { it.copy(colorSpec = spec) }

    fun setSchemePlatform(platform: SchemePlatform) = update { it.copy(schemePlatform = platform) }

    fun setContrast(level: Float) = update { it.copy(contrast = level.coerceToContrast()) }

    fun setCustomSeed(argb: Int) = update { it.copy(customSeed = argb) }

    fun setCmfTertiarySeed(argb: Int) = update { it.copy(cmfTertiarySeed = argb) }

    fun setRoleOverride(
        role: PaletteRole,
        argb: Int,
    ) = update { it.copy(roleOverrides = it.roleOverrides.withRole(role, argb)) }

    fun clearRoleOverrides() = update { it.copy(roleOverrides = RoleOverrides()) }

    fun setAnimateColorChange(enabled: Boolean) = update { it.copy(animateColorChange = enabled) }

    fun setColorAnimationMs(ms: Int) = update { it.copy(colorAnimationMs = ms.coerceToColorAnimMs()) }

    fun setUiScale(scale: Float) = update { it.copy(uiScale = scale.coerceToUiScale()) }

    fun setFontScale(scale: Float) = update { it.copy(fontScale = scale.coerceToFontScale()) }

    fun setAutoScaleUi(enabled: Boolean) = update { it.copy(autoScaleUi = enabled) }

    fun setHapticsEnabled(enabled: Boolean) = update { it.copy(hapticsEnabled = enabled) }

    fun setBackgroundType(type: BackgroundType) = update { it.copy(backgroundType = type) }

    fun setBackgroundParallax(enabled: Boolean) = update { it.copy(backgroundParallax = enabled) }

    fun setRandomInterval(interval: RandomInterval) = update { it.copy(randomInterval = interval) }

    fun setSeasonalThemes(enabled: Boolean) = update { it.copy(seasonalThemes = enabled) }

    fun lastRandomBackground(): String? = DataStore.configurationStore.getString(AppearancePrefKeys.LAST_RANDOM)

    fun setLastRandomBackground(name: String) {
        persistScope.launch {
            DataStore.configurationStore.putString(AppearancePrefKeys.LAST_RANDOM, name)
        }
    }

    private fun persistDiffToDataStore(prev: AppearanceSettings, next: AppearanceSettings) {
        val store = DataStore.configurationStore
        if (prev.mode != next.mode) store.putString(AppearancePrefKeys.MODE, next.mode.name)
        if (prev.dynamicColor != next.dynamicColor) store.putBoolean(AppearancePrefKeys.DYNAMIC, next.dynamicColor)
        if (prev.accent != next.accent) store.putString(AppearancePrefKeys.ACCENT, next.accent.name)
        if (prev.amoled != next.amoled) store.putBoolean(AppearancePrefKeys.AMOLED, next.amoled)
        if (prev.blur != next.blur) store.putBoolean(AppearancePrefKeys.BLUR, next.blur)
        if (prev.barEffect != next.barEffect) store.putString(AppearancePrefKeys.BAR_EFFECT, next.barEffect.name)
        if (prev.navigationBarStyle != next.navigationBarStyle) store.putString(AppearancePrefKeys.NAV_BAR_STYLE, next.navigationBarStyle.name)
        if (prev.fontFamily != next.fontFamily) store.putString(AppearancePrefKeys.FONT_FAMILY, next.fontFamily.name)
        if (prev.customFontName != next.customFontName) store.putString(AppearancePrefKeys.CUSTOM_FONT_NAME, next.customFontName)
        if (prev.iconStyle != next.iconStyle) store.putString(AppearancePrefKeys.ICON_STYLE, next.iconStyle.name)
        if (prev.iconShape != next.iconShape) store.putString(AppearancePrefKeys.ICON_SHAPE, next.iconShape.name)
        if (prev.arrowShape != next.arrowShape) store.putString(AppearancePrefKeys.ARROW_SHAPE, next.arrowShape.name)
        if (prev.arrowIconStyle != next.arrowIconStyle) store.putString(AppearancePrefKeys.ARROW_ICON_STYLE, next.arrowIconStyle.name)
        if (prev.profileDualColumn != next.profileDualColumn) store.putBoolean(AppearancePrefKeys.PROFILE_DUAL_COLUMN, next.profileDualColumn)
        if (prev.paletteStyle != next.paletteStyle) store.putString(AppearancePrefKeys.PALETTE_STYLE, next.paletteStyle.name)
        if (prev.colorSpec != next.colorSpec) store.putString(AppearancePrefKeys.COLOR_SPEC, next.colorSpec.name)
        if (prev.schemePlatform != next.schemePlatform) store.putString(AppearancePrefKeys.SCHEME_PLATFORM, next.schemePlatform.name)
        if (prev.contrast != next.contrast) store.putFloat(AppearancePrefKeys.CONTRAST, next.contrast)
        if (prev.customSeed != next.customSeed) store.putInt(AppearancePrefKeys.CUSTOM_SEED, next.customSeed)
        if (prev.cmfTertiarySeed != next.cmfTertiarySeed) store.putInt(AppearancePrefKeys.CMF_TERTIARY, next.cmfTertiarySeed)
        if (prev.roleOverrides.primary != next.roleOverrides.primary) store.putInt(AppearancePrefKeys.ROLE_PRIMARY, next.roleOverrides.primary)
        if (prev.roleOverrides.secondary != next.roleOverrides.secondary) store.putInt(AppearancePrefKeys.ROLE_SECONDARY, next.roleOverrides.secondary)
        if (prev.roleOverrides.tertiary != next.roleOverrides.tertiary) store.putInt(AppearancePrefKeys.ROLE_TERTIARY, next.roleOverrides.tertiary)
        if (prev.roleOverrides.neutral != next.roleOverrides.neutral) store.putInt(AppearancePrefKeys.ROLE_NEUTRAL, next.roleOverrides.neutral)
        if (prev.roleOverrides.neutralVariant != next.roleOverrides.neutralVariant) store.putInt(AppearancePrefKeys.ROLE_NEUTRAL_VARIANT, next.roleOverrides.neutralVariant)
        if (prev.roleOverrides.error != next.roleOverrides.error) store.putInt(AppearancePrefKeys.ROLE_ERROR, next.roleOverrides.error)
        if (prev.animateColorChange != next.animateColorChange) store.putBoolean(AppearancePrefKeys.ANIMATE_COLOR, next.animateColorChange)
        if (prev.colorAnimationMs != next.colorAnimationMs) store.putInt(AppearancePrefKeys.COLOR_ANIM_MS, next.colorAnimationMs)
        if (prev.uiScale != next.uiScale) store.putFloat(AppearancePrefKeys.UI_SCALE, next.uiScale)
        if (prev.fontScale != next.fontScale) store.putFloat(AppearancePrefKeys.FONT_SCALE, next.fontScale)
        if (prev.autoScaleUi != next.autoScaleUi) store.putBoolean(AppearancePrefKeys.AUTO_SCALE_UI, next.autoScaleUi)
        if (prev.hapticsEnabled != next.hapticsEnabled) store.putBoolean(AppearancePrefKeys.HAPTICS, next.hapticsEnabled)
        if (prev.backgroundType != next.backgroundType) store.putString(AppearancePrefKeys.BACKGROUND_TYPE, next.backgroundType.name)
        if (prev.backgroundParallax != next.backgroundParallax) store.putBoolean(AppearancePrefKeys.BACKGROUND_PARALLAX, next.backgroundParallax)
        if (prev.randomInterval != next.randomInterval) store.putString(AppearancePrefKeys.RANDOM_INTERVAL, next.randomInterval.name)
        if (prev.seasonalThemes != next.seasonalThemes) store.putBoolean(AppearancePrefKeys.SEASONAL_THEMES, next.seasonalThemes)
    }

    private fun hasThemeColorChanged(prev: AppearanceSettings, next: AppearanceSettings): Boolean =
        prev.mode != next.mode ||
            prev.dynamicColor != next.dynamicColor ||
            prev.accent != next.accent ||
            prev.amoled != next.amoled ||
            prev.paletteStyle != next.paletteStyle ||
            prev.colorSpec != next.colorSpec ||
            prev.schemePlatform != next.schemePlatform ||
            prev.contrast != next.contrast ||
            prev.customSeed != next.customSeed ||
            prev.cmfTertiarySeed != next.cmfTertiarySeed ||
            prev.roleOverrides != next.roleOverrides

    private fun update(block: (AppearanceSettings) -> AppearanceSettings) {
        val prev = _settings.value
        val next = block(prev)
        if (prev == next) return
        _settings.value = next
        val syncColors = hasThemeColorChanged(prev, next)
        persistScope.launch {
            persistDiffToDataStore(prev, next)
            if (syncColors && ::appContext.isInitialized) {
                syncNotificationTheme(appContext, next, broadcast = true)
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
