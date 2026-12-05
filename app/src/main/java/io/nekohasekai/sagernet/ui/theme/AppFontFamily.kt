package io.nekohasekai.sagernet.ui.theme

import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.annotation.StringRes
import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import io.nekohasekai.sagernet.R
import java.io.File
import java.io.FileOutputStream

enum class AppFontFamily(
    @StringRes val labelRes: Int,
) {
    AMIER(R.string.amier_font_family),
    SYSTEM(R.string.ui_font_family_system),
    SANS_SERIF(R.string.ui_font_family_sans),
    SERIF(R.string.ui_font_family_serif),
    MONOSPACE(R.string.ui_font_family_mono),
    CURSIVE(R.string.ui_font_family_cursive),
    CUSTOM(R.string.ui_font_family_custom),
}

object CustomFontStorage {
    private const val DIR_NAME = "fonts"
    private const val FILE_NAME = "custom_font.ttf"

    fun fontFile(context: Context): File =
        File(File(context.filesDir, DIR_NAME).apply { mkdirs() }, FILE_NAME)

    fun importFromUri(context: Context, uri: Uri): Result<String> = runCatching {
        val displayName = queryDisplayName(context, uri) ?: FILE_NAME
        val target = fontFile(context)
        val tmp = File(target.parentFile, "$FILE_NAME.tmp")
        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: error("Unable to open selected font file")
            input.use { src ->
                FileOutputStream(tmp).use { dst ->
                    src.copyTo(dst)
                }
            }
            if (tmp.length() <= 0L) error("Empty font file")
            // Validate font can be decoded by Android before activating
            val typeface = Typeface.createFromFile(tmp)
                ?: error("Invalid font file")
            if (typeface == Typeface.DEFAULT) {
                // Still allow if file is valid TTF/OTF header; reject obvious non-fonts
                val header = tmp.inputStream().use { it.readNBytes(4) }
                val isFontHeader =
                    header.size == 4 && (
                        (header[0] == 0x00.toByte() && header[1] == 0x01.toByte() && header[2] == 0x00.toByte() && header[3] == 0x00.toByte()) ||
                            (header[0] == 'O'.code.toByte() && header[1] == 'T'.code.toByte() && header[2] == 'T'.code.toByte() && header[3] == 'O'.code.toByte()) ||
                            (header[0] == 't'.code.toByte() && header[1] == 'r'.code.toByte() && header[2] == 'u'.code.toByte() && header[3] == 'e'.code.toByte()) ||
                            (header[0] == 't'.code.toByte() && header[1] == 't'.code.toByte() && header[2] == 'c'.code.toByte() && header[3] == 'f'.code.toByte())
                    )
                if (!isFontHeader) error("Unsupported font format")
            }
            if (target.exists()) target.delete()
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
            displayName
        } catch (e: Exception) {
            tmp.delete()
            throw e
        }
    }

    fun loadCustomFontFamily(context: Context): FontFamily? {
        val file = fontFile(context)
        if (!file.exists() || file.length() <= 0L) return null
        return runCatching { FontFamily(Typeface.createFromFile(file)) }.getOrNull()
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? = runCatching {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
    }.getOrNull()?.takeIf { it.isNotBlank() }
}

fun resolveComposeFontFamily(
    context: Context,
    family: AppFontFamily,
): FontFamily = when (family) {
    AppFontFamily.AMIER -> io.nekohasekai.sagernet.amier.ui.theme.AmierInter
    AppFontFamily.SYSTEM -> FontFamily.Default
    AppFontFamily.SANS_SERIF -> FontFamily.SansSerif
    AppFontFamily.SERIF -> FontFamily.Serif
    AppFontFamily.MONOSPACE -> FontFamily.Monospace
    AppFontFamily.CURSIVE -> FontFamily.Cursive
    AppFontFamily.CUSTOM -> CustomFontStorage.loadCustomFontFamily(context) ?: FontFamily.Default
}

fun Typography.withFontFamily(fontFamily: FontFamily): Typography {
    if (fontFamily == FontFamily.Default) return this
    return copy(
        displayLarge = displayLarge.copy(fontFamily = fontFamily),
        displayMedium = displayMedium.copy(fontFamily = fontFamily),
        displaySmall = displaySmall.copy(fontFamily = fontFamily),
        headlineLarge = headlineLarge.copy(fontFamily = fontFamily),
        headlineMedium = headlineMedium.copy(fontFamily = fontFamily),
        headlineSmall = headlineSmall.copy(fontFamily = fontFamily),
        titleLarge = titleLarge.copy(fontFamily = fontFamily),
        titleMedium = titleMedium.copy(fontFamily = fontFamily),
        titleSmall = titleSmall.copy(fontFamily = fontFamily),
        bodyLarge = bodyLarge.copy(fontFamily = fontFamily),
        bodyMedium = bodyMedium.copy(fontFamily = fontFamily),
        bodySmall = bodySmall.copy(fontFamily = fontFamily),
        labelLarge = labelLarge.copy(fontFamily = fontFamily),
        labelMedium = labelMedium.copy(fontFamily = fontFamily),
        labelSmall = labelSmall.copy(fontFamily = fontFamily),
    )
}
