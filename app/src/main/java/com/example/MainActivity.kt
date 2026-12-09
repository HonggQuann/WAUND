package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.ClockScreen
import com.example.ui.ClockViewModel
import com.example.ui.SettingsScreen
import com.example.ui.theme.LunarClockTheme

private const val ROUTE_CLOCK = "clock"
private const val ROUTE_SETTINGS = "settings"

class MainActivity : ComponentActivity() {

    private val viewModel: ClockViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        WindowCompat.setDecorFitsSystemWindows(window, false)

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            val clockState by viewModel.clockState.collectAsStateWithLifecycle()
            val navController = rememberNavController()
            val currentBackStackEntry by navController.currentBackStackEntryAsState()
            val isOnClockScreen = currentBackStackEntry?.destination?.route != ROUTE_SETTINGS
            val lifecycleOwner = LocalLifecycleOwner.current

            // Pause the clock ticker when Activity moves to background to minimize CPU & battery usage
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> viewModel.setTickerActive(true)
                        Lifecycle.Event.ON_STOP -> viewModel.setTickerActive(false)
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            // Apply FLAG_KEEP_SCREEN_ON whenever enabled and active in foreground
            LaunchedEffect(settings.keepScreenOn) {
                if (settings.keepScreenOn) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            // Apply custom app-window brightness or restore system brightness
            LaunchedEffect(settings.useSystemBrightness, settings.screenBrightness) {
                val layoutParams = window.attributes
                layoutParams.screenBrightness = if (settings.useSystemBrightness) {
                    WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
                } else {
                    settings.screenBrightness.coerceIn(0.02f, 1.0f)
                }
                window.attributes = layoutParams
            }

            // Apply landscape lock vs auto-rotate preference
            LaunchedEffect(settings.lockLandscape) {
                val targetOrientation = if (settings.lockLandscape) {
                    ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                } else {
                    ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
                }
                if (requestedOrientation != targetOrientation) {
                    requestedOrientation = targetOrientation
                }
            }

            // Immersive full-screen mode on ClockScreen; show system bars cleanly on SettingsScreen
            LaunchedEffect(isOnClockScreen) {
                val controller = WindowInsetsControllerCompat(window, window.decorView)
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (isOnClockScreen) {
                    controller.hide(WindowInsetsCompat.Type.systemBars())
                } else {
                    controller.show(WindowInsetsCompat.Type.systemBars())
                }
            }

            LunarClockTheme(palette = settings.resolvedPalette()) {
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_CLOCK,
                ) {
                    composable(ROUTE_CLOCK) {
                        ClockScreen(
                            clockState = clockState,
                            settings = settings,
                            onCycleTheme = { viewModel.cycleTheme() },
                            onOpenSettings = {
                                navController.navigate(ROUTE_SETTINGS) {
                                    launchSingleTop = true
                                }
                            },
                        )
                    }
                    composable(ROUTE_SETTINGS) {
                        SettingsScreen(
                            clockState = clockState,
                            settings = settings,
                            onBack = { navController.popBackStack() },
                            onSelectTheme = { viewModel.setThemePreset(it) },
                            onShowGregorianChange = { viewModel.setShowGregorianDate(it) },
                            onShowLunarChange = { viewModel.setShowLunarDate(it) },
                            onLanguageChange = { viewModel.setCalendarLanguage(it) },
                            onFontScaleChange = { viewModel.setClockFontScale(it) },
                            onKeepScreenOnChange = { viewModel.setKeepScreenOn(it) },
                            onUseSystemBrightnessChange = { viewModel.setUseSystemBrightness(it) },
                            onBrightnessChange = { viewModel.setScreenBrightness(it) },
                            onOledShiftChange = { viewModel.setOledBurnInShift(it) },
                            onLockLandscapeChange = { viewModel.setLockLandscape(it) },
                            onLaunchOnBootChange = { viewModel.setLaunchOnBoot(it) },
                            onCustomClockColorChange = { viewModel.setCustomClockColor(it) },
                            onCustomGregorianColorChange = { viewModel.setCustomGregorianColor(it) },
                            onCustomLunarColorChange = { viewModel.setCustomLunarColor(it) },
                            onResetCustomColors = { viewModel.resetCustomColors() },
                        )
                    }
                }
            }
        }
    }
}
