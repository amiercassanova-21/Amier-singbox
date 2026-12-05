package io.nekohasekai.sagernet.ui

import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.nekohasekai.sagernet.R
import io.nekohasekai.sagernet.database.DataStore
import io.nekohasekai.sagernet.ui.background.AnimatedBackground
import io.nekohasekai.sagernet.ui.background.BackgroundType
import io.nekohasekai.sagernet.ui.background.LocalAnimatedBackgroundActive
import io.nekohasekai.sagernet.ui.background.presets.rememberActiveBackground
import io.nekohasekai.sagernet.ui.components.AppMotion
import io.nekohasekai.sagernet.ui.theme.Appearance
import io.nekohasekai.sagernet.ui.theme.MeowBoxTheme
import io.nekohasekai.sagernet.ui.theme.ThemeMode
import io.nekohasekai.sagernet.ui.theme.UiScaled
import io.nekohasekai.sagernet.utils.Theme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

val LocalSnackbarHostState = staticCompositionLocalOf { SnackbarHostState() }

/**
 * Lightweight handle returned by [ThemedActivity.snackbar] for call-site
 * compatibility with background adapters without requiring Material Views Snackbar.
 */
class ComposeSnackbarHandle(private val trigger: () -> Unit) {
    fun show() = trigger()
}

abstract class ThemedActivity : AppCompatActivity() {

    var themeResId = 0
    var uiMode = 0
    open val isDialog = false

    val composeSnackbarHostState = SnackbarHostState()
    private val snackbarScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    override fun onCreate(savedInstanceState: Bundle?) {
        if (!isDialog) {
            Theme.apply(this)
        } else {
            Theme.applyDialog(this)
        }
        Theme.applyNightTheme()

        Appearance.init(this)
        applyPrivacyMode(DataStore.privacyMode)
        super.onCreate(savedInstanceState)
        if (!isDialog) {
            val systemNight =
                (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                    Configuration.UI_MODE_NIGHT_YES
            val startDark =
                when (Appearance.settings.value.mode) {
                    ThemeMode.SYSTEM -> systemNight
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }
            enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT) { startDark },
                navigationBarStyle = SystemBarStyle.auto(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT) { startDark },
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
            if (this !is MainActivity) {
                applySharedAxisOpenTransition()
            }
        }
        uiMode = resources.configuration.uiMode
    }

    override fun finish() {
        super.finish()
        if (!isDialog && this !is MainActivity) {
            applySharedAxisCloseTransition()
        }
    }

    private fun applySharedAxisOpenTransition() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            overrideActivityTransition(
                OVERRIDE_TRANSITION_OPEN,
                R.anim.shared_axis_x_enter,
                R.anim.shared_axis_x_exit,
            )
            overrideActivityTransition(
                OVERRIDE_TRANSITION_CLOSE,
                R.anim.shared_axis_x_pop_enter,
                R.anim.shared_axis_x_pop_exit,
            )
        } else {
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.shared_axis_x_enter, R.anim.shared_axis_x_exit)
        }
    }

    private fun applySharedAxisCloseTransition() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            @Suppress("DEPRECATION")
            overridePendingTransition(R.anim.shared_axis_x_pop_enter, R.anim.shared_axis_x_pop_exit)
        }
    }

    override fun onStart() {
        applyPrivacyMode(DataStore.privacyMode)
        super.onStart()
    }

    fun applyPrivacyMode(enabled: Boolean = DataStore.privacyMode) {
        if (enabled) {
            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            setRecentsScreenshotEnabled(!enabled)
        }
    }

    protected fun setComposeContent(
        renderBackground: Boolean = !isDialog,
        content: @Composable () -> Unit,
    ) {
        setContent {
            val appearance by Appearance.settings.collectAsStateWithLifecycle()
            val backgroundActive = renderBackground && appearance.backgroundType != BackgroundType.NONE
            CompositionLocalProvider(
                LocalSnackbarHostState provides composeSnackbarHostState,
                LocalAnimatedBackgroundActive provides backgroundActive,
            ) {
                UiScaled {
                    MeowBoxTheme {
                        if (renderBackground) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.background),
                            ) {
                                AnimatedVisibility(
                                    visible = backgroundActive,
                                    enter = AppMotion.fadeEnter(),
                                    exit = AppMotion.fadeExit(),
                                ) {
                                    AnimatedBackground(
                                        type = rememberActiveBackground(),
                                        enableParallax = appearance.backgroundParallax,
                                    )
                                }
                                content()
                            }
                        } else {
                            content()
                        }
                    }
                }
            }
        }
    }

    fun showComposeSnackbar(
        message: String,
        actionLabel: String? = null,
        duration: SnackbarDuration = SnackbarDuration.Short,
        onAction: (() -> Unit)? = null,
    ) {
        snackbarScope.launch {
            composeSnackbarHostState.currentSnackbarData?.dismiss()
            val result = composeSnackbarHostState.showSnackbar(
                message = message,
                actionLabel = actionLabel,
                duration = duration,
                withDismissAction = actionLabel != null,
            )
            if (result == SnackbarResult.ActionPerformed) {
                onAction?.invoke()
            }
        }
    }

    override fun setTheme(resId: Int) {
        super.setTheme(resId)
        themeResId = resId
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (newConfig.uiMode != uiMode) {
            uiMode = newConfig.uiMode
            ActivityCompat.recreate(this)
        }
    }

    fun snackbar(@StringRes resId: Int): ComposeSnackbarHandle = snackbar(getString(resId))

    fun snackbar(text: CharSequence): ComposeSnackbarHandle = ComposeSnackbarHandle { showComposeSnackbar(text.toString()) }
}
