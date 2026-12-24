package io.nekohasekai.sagernet.utils

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import io.nekohasekai.sagernet.database.DataStore
import java.util.Locale

object AppLocale {

    private val SUPPORTED = setOf("en", "id")

    /** Bahasa yang tersedia; pilihan lama yang sudah dihapus (mis. "ru") kembali mengikuti HP. */
    fun supportedTag(tag: String?): String = tag?.takeIf { it in SUPPORTED }.orEmpty()

    /** Context berbahasa pilihan aplikasi, untuk teks di luar activity (widget) pada Android 12 ke bawah. */
    fun localized(context: Context): Context {
        val tag = supportedTag(DataStore.appLanguage)
        if (tag.isEmpty()) return context
        val config = Configuration(context.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }
        return context.createConfigurationContext(config)
    }

    // Empty tag means "follow system".
    fun localeList(tag: String?): LocaleListCompat = if (tag.isNullOrEmpty()) {
        LocaleListCompat.getEmptyLocaleList()
    } else {
        LocaleListCompat.forLanguageTags(tag)
    }

    // Applies the in-app language. AppCompat handles persistence (API 33+ via the
    // framework, below via SharedPreferences) and recreates active activities.
    fun apply(tag: String? = DataStore.appLanguage) {
        AppCompatDelegate.setApplicationLocales(localeList(supportedTag(tag)))
    }
}
