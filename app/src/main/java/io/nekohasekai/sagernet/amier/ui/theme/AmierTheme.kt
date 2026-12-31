package io.nekohasekai.sagernet.amier.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import io.nekohasekai.sagernet.R

/** Warna khusus layar Amier (PRD §6). Layar lama memakai [amierColorScheme]. */
@Immutable
data class AmierPalette(
    val background: Color,
    val card: Color,
    val dock: Color,
    val dockBorder: Color,
    val border: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val onAccent: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val chartDown: Color,
    val chartUp: Color,
    /** Batang riwayat ping (kartu akun): cepat, sedang, lambat/gagal. */
    val pingGood: Color,
    val pingFair: Color,
    val pingBad: Color,
    val isDark: Boolean,
)

object AmierColors {
    val dark = AmierPalette(
        background = Color(0xFF0D1120),
        card = Color(0xFF151A2E),
        dock = Color(0xFF1C2340),
        dockBorder = Color(0xFF2A3358),
        border = Color(0xFF222A44),
        text = Color(0xFFE8ECF6),
        muted = Color(0xFF8E97B0),
        accent = Color(0xFF7CC8FF),
        onAccent = Color(0xFF0A1830),
        success = Color(0xFF6EE7A8),
        warning = Color(0xFFF5B84A),
        danger = Color(0xFFF6786A),
        chartDown = Color(0xFF6E93C7),
        chartUp = Color(0xFF6E9A86),
        pingGood = Color(0xFF5CC8C0),
        pingFair = Color(0xFFE8C468),
        pingBad = Color(0xFFEE8A7A),
        isDark = true,
    )

    val light = AmierPalette(
        background = Color(0xFFF4F6F9),
        card = Color(0xFFFFFFFF),
        dock = Color(0xFFFFFFFF),
        dockBorder = Color(0xFFE3E8EE),
        border = Color(0xFFEAEEF3),
        text = Color(0xFF121A23),
        muted = Color(0xFF5B6775),
        accent = Color(0xFF1373B5),
        onAccent = Color(0xFFFFFFFF),
        success = Color(0xFF15803D),
        warning = Color(0xFFA15C00),
        danger = Color(0xFFB3261E),
        chartDown = Color(0xFF1373B5),
        chartUp = Color(0xFF15803D),
        pingGood = Color(0xFF17897F),
        pingFair = Color(0xFFB07D12),
        pingBad = Color(0xFFC4503F),
        isDark = false,
    )

    fun of(dark: Boolean): AmierPalette = if (dark) this.dark else light
}

val LocalAmierPalette = staticCompositionLocalOf { AmierColors.dark }

/** Skema Material dengan warna Amier persis, untuk semua layar (termasuk layar lama MeowBox). */
fun amierColorScheme(dark: Boolean, amoled: Boolean = false): ColorScheme = if (dark) {
    val bg = if (amoled) Color.Black else Color(0xFF0D1120)
    darkColorScheme(
        primary = Color(0xFF7CC8FF),
        onPrimary = Color(0xFF0A1830),
        primaryContainer = Color(0xFF1E3A55),
        onPrimaryContainer = Color(0xFFCFE9FF),
        inversePrimary = Color(0xFF1373B5),
        secondary = Color(0xFFB9C1D6),
        onSecondary = Color(0xFF151A2E),
        secondaryContainer = Color(0xFF2A3358),
        onSecondaryContainer = Color(0xFFE8ECF6),
        tertiary = Color(0xFF6EE7A8),
        onTertiary = Color(0xFF062B1A),
        tertiaryContainer = Color(0xFF14402C),
        onTertiaryContainer = Color(0xFFBDF5D7),
        background = bg,
        onBackground = Color(0xFFE8ECF6),
        surface = bg,
        onSurface = Color(0xFFE8ECF6),
        surfaceVariant = Color(0xFF1C2340),
        onSurfaceVariant = Color(0xFF8E97B0),
        surfaceTint = Color(0xFF7CC8FF),
        inverseSurface = Color(0xFFE8ECF6),
        inverseOnSurface = Color(0xFF151A2E),
        error = Color(0xFFF6786A),
        onError = Color(0xFF2B0703),
        errorContainer = Color(0xFF5C1F18),
        onErrorContainer = Color(0xFFFFDAD5),
        outline = Color(0xFF2A3358),
        outlineVariant = Color(0xFF222A44),
        scrim = Color.Black,
        surfaceBright = Color(0xFF232B4A),
        surfaceDim = bg,
        surfaceContainerLowest = if (amoled) Color.Black else Color(0xFF0A0E1A),
        surfaceContainerLow = if (amoled) Color(0xFF0A0D18) else Color(0xFF111629),
        surfaceContainer = Color(0xFF151A2E),
        surfaceContainerHigh = Color(0xFF1C2340),
        surfaceContainerHighest = Color(0xFF232B4A),
    )
} else {
    lightColorScheme(
        primary = Color(0xFF1373B5),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD6EAF8),
        onPrimaryContainer = Color(0xFF0A3A5C),
        inversePrimary = Color(0xFF7CC8FF),
        secondary = Color(0xFF44506A),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFE6EBF1),
        onSecondaryContainer = Color(0xFF121A23),
        tertiary = Color(0xFF15803D),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD8F2E1),
        onTertiaryContainer = Color(0xFF0A3A1C),
        background = Color(0xFFF4F6F9),
        onBackground = Color(0xFF121A23),
        surface = Color(0xFFF4F6F9),
        onSurface = Color(0xFF121A23),
        surfaceVariant = Color(0xFFEEF2F7),
        onSurfaceVariant = Color(0xFF5B6775),
        surfaceTint = Color(0xFF1373B5),
        inverseSurface = Color(0xFF121A23),
        inverseOnSurface = Color(0xFFF4F6F9),
        error = Color(0xFFB3261E),
        onError = Color.White,
        errorContainer = Color(0xFFF9DEDC),
        onErrorContainer = Color(0xFF410E0B),
        outline = Color(0xFFC9D1DA),
        outlineVariant = Color(0xFFEAEEF3),
        scrim = Color.Black,
        surfaceBright = Color.White,
        surfaceDim = Color(0xFFE6EBF1),
        surfaceContainerLowest = Color.White,
        surfaceContainerLow = Color(0xFFFAFBFC),
        surfaceContainer = Color.White,
        surfaceContainerHigh = Color(0xFFEEF2F7),
        surfaceContainerHighest = Color(0xFFE6EBF1),
    )
}

val AmierSora = FontFamily(
    Font(R.font.sora_regular, FontWeight.Normal),
    Font(R.font.sora_semibold, FontWeight.SemiBold),
    Font(R.font.sora_bold, FontWeight.Bold),
    Font(R.font.sora_extrabold, FontWeight.ExtraBold),
)

val AmierInter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
)

/** Sora untuk judul & angka (display/headline/title), Inter untuk isi (body/label). */
fun amierTypography(base: Typography): Typography = base.copy(
    displayLarge = base.displayLarge.copy(fontFamily = AmierSora),
    displayMedium = base.displayMedium.copy(fontFamily = AmierSora),
    displaySmall = base.displaySmall.copy(fontFamily = AmierSora),
    headlineLarge = base.headlineLarge.copy(fontFamily = AmierSora),
    headlineMedium = base.headlineMedium.copy(fontFamily = AmierSora),
    headlineSmall = base.headlineSmall.copy(fontFamily = AmierSora),
    titleLarge = base.titleLarge.copy(fontFamily = AmierSora),
    titleMedium = base.titleMedium.copy(fontFamily = AmierInter),
    titleSmall = base.titleSmall.copy(fontFamily = AmierInter),
    bodyLarge = base.bodyLarge.copy(fontFamily = AmierInter),
    bodyMedium = base.bodyMedium.copy(fontFamily = AmierInter),
    bodySmall = base.bodySmall.copy(fontFamily = AmierInter),
    labelLarge = base.labelLarge.copy(fontFamily = AmierInter),
    labelMedium = base.labelMedium.copy(fontFamily = AmierInter),
    labelSmall = base.labelSmall.copy(fontFamily = AmierInter),
)
