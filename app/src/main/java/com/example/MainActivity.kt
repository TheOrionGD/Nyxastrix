package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.datastore.AppearancePreferencesDataStore
import com.example.data.datastore.DataStoreManager
import com.example.ui.components.RandomizedDigitalGlitchOverlay
import com.example.ui.navigation.NyxapseApp
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        window.statusBarColor = android.graphics.Color.BLACK
        window.navigationBarColor = android.graphics.Color.BLACK
        window.decorView.setBackgroundColor(android.graphics.Color.BLACK)
        setContent {
            val appearanceStore = remember { AppearancePreferencesDataStore.getInstance(applicationContext) }
            val appearanceSettings by appearanceStore.settingsFlow.collectAsState(initial = appearanceStore.settingsState.value)

            LiquidGlassThemeProvider(appearanceSettings = appearanceSettings) {
                val dataStoreManager = remember { DataStoreManager.getInstance(applicationContext) }
                val isDataStoreReady by dataStoreManager.isInitializedFlow.collectAsState()

                // Trigger persistent state hydration on launch
                LaunchedEffect(Unit) {
                    dataStoreManager.loadInitialState()
                }

                val glass = LocalGlassColors.current

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = glass.background
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        NyxapseApp()

                        // Subtle Randomized Digital Glitch Overlay
                        RandomizedDigitalGlitchOverlay(
                            enabled = appearanceSettings.glitchOverlayEnabled,
                            reducedMotion = !appearanceSettings.interfaceAnimationsEnabled || appearanceSettings.animationIntensity == AnimationIntensity.REDUCED
                        )

                        // Tactical loading overlay that prevents UI flashes with default stats
                        AnimatedVisibility(
                            visible = !isDataStoreReady,
                            enter = fadeIn(tween(250)),
                            exit = fadeOut(tween(400)),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            DataStoreInitializationOverlay()
                        }
                    }
                }
            }
        }
    }
}

/**
 * High-tech Cyberpunk loading overlay shown while DataStore preferences are initialized.
 * Prevents UI flashes with uninitialized/default player statistics on startup.
 */
@Composable
fun DataStoreInitializationOverlay(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "datastore_loader")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ColorDeepPurpleDarkest)
            .testTag("datastore_loading_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(24.dp)
        ) {
            // Holographic radar loader
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(80.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(ColorDeepPurpleVoid)
                        .border(1.dp, ColorNeonCyan.copy(alpha = pulseAlpha), CircleShape)
                )

                CircularProgressIndicator(
                    modifier = Modifier
                        .size(60.dp)
                        .testTag("datastore_loading_spinner"),
                    color = ColorNeonCyan,
                    strokeWidth = 3.dp,
                    trackColor = ColorDeepPurpleBorder
                )

                Text(
                    text = "◈",
                    fontSize = 24.sp,
                    color = ColorNeonCyanBright.copy(alpha = pulseAlpha)
                )
            }

            // High-tech terminal status
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "SYNCHRONIZING PERSISTENT DATASTORE",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = ColorNeonCyan,
                        letterSpacing = 1.2.sp
                    ),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "ESTABLISHING SECURE CIPHER LINK // LOADING AGENT TELEMETRY...",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = ColorTextSecondary,
                        fontSize = 11.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }

            // Status chip
            Surface(
                color = ColorDeepPurpleContainer,
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, ColorDeepPurpleBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(ColorNeonCyanBright.copy(alpha = pulseAlpha))
                    )
                    Text(
                        text = "NEURAL VAULT RESTORE ACTIVE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            color = ColorNeonCyanBright,
                            fontSize = 10.sp
                        )
                    )
                }
            }
        }
    }
}

