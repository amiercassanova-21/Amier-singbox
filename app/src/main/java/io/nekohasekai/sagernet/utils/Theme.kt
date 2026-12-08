package io.nekohasekai.sagernet.utils

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.ktx.app

object Theme {

    fun apply(context: Context) {
        context.setTheme(R.style.Theme_MeowBox)
    }

    fun applyDialog(context: Context) {
        context.setTheme(R.style.Theme_MeowBox_Dialog)
    }

    fun applyNightTheme() {
        // Amier: selalu gelap.
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES)
    }

    fun usingNightMode(): Boolean = (app.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
}
