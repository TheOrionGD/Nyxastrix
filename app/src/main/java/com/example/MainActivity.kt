package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import com.example.data.datastore.AppearancePreferencesDataStore
import com.example.data.datastore.DataStoreManager
import com.example.ui.components.RandomizedDigitalGlitchOverlay
import com.example.ui.navigation.NyxastrixApp
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        enableEdgeToEdge()

        setContent {
            val appearanceStore = remember { AppearancePreferencesDataStore.getInstance(applicationContext) }
            val appearanceSettings by appearanceStore.settingsFlow.collectAsState(initial = appearanceStore.settingsState.value)

            LiquidGlassThemeProvider(appearanceSettings = appearanceSettings) {
                val dataStoreManager = remember { DataStoreManager.getInstance(applicationContext) }

                // Trigger persistent state hydration on launch
                LaunchedEffect(Unit) {
                    dataStoreManager.loadInitialState()
                }

                val glass = LocalGlassColors.current

                // Dynamically configure status and navigation bars according to the active theme
                val view = androidx.compose.ui.platform.LocalView.current
                if (!view.isInEditMode) {
                    SideEffect {
                        val window = this@MainActivity.window
                        val insetsController = WindowCompat.getInsetsController(window, view)
                        insetsController.isAppearanceLightStatusBars = !glass.isDark
                        insetsController.isAppearanceLightNavigationBars = !glass.isDark
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = glass.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        NyxastrixApp()

                        // Subtle Randomized Digital Glitch Overlay
                        RandomizedDigitalGlitchOverlay(
                            enabled = appearanceSettings.glitchOverlayEnabled,
                            reducedMotion = !appearanceSettings.interfaceAnimationsEnabled || appearanceSettings.animationIntensity == AnimationIntensity.REDUCED
                        )
                    }
                }
            }
        }
    }
}
