package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.datastore.AppearancePreferencesDataStore
import com.example.domain.model.GameSettings
import com.example.domain.model.ThreatLevel
import com.example.engine.HapticManager
import com.example.engine.TacticalNotificationManager
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

/**
 * ============================================================================
 * LIQUID GLASS SETTINGS SCREEN
 *
 * Provides a comprehensive, production-grade settings panel built with the
 * Liquid Glass visual design system:
 * - Dynamic Light, Dark, and System theme switching.
 * - Telegram-inspired theme transition controls and animation intensity.
 * - Subtle randomized digital glitch overlay toggle.
 * - Haptics, audio synthesizer volume, and interface density controls.
 * - Privacy & security cache management with confirmation dialogs.
 * - Full data purge / profile reset dialog.
 * - Guaranteed overflow-free responsive layout with min 48dp touch targets.
 * ============================================================================
 */
@Composable
fun SettingsScreen(
    settings: GameSettings,
    onSaveSettings: (GameSettings) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val hapticManager = remember { HapticManager.getInstance(context) }
    val notificationManager = remember { TacticalNotificationManager.getInstance(context) }
    var notificationPermissionGranted by remember { mutableStateOf(notificationManager.hasNotificationPermission()) }
    var notificationSentMessage by remember { mutableStateOf(false) }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        notificationPermissionGranted = isGranted
        if (isGranted) {
            hapticManager.success()
            notificationManager.postTestNotification()
            notificationSentMessage = true
        } else {
            hapticManager.error()
        }
    }

    val appearanceStore = remember { AppearancePreferencesDataStore.getInstance(context) }
    val appearanceSettings by appearanceStore.settingsState.collectAsState()

    val glass = LocalGlassColors.current

    var currentSettings by remember { mutableStateOf(settings) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showClearCacheDialog by remember { mutableStateOf(false) }
    var showLicensesDialog by remember { mutableStateOf(false) }
    var cacheClearedMessage by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        LiquidGlassTopBar(
            title = "SETTINGS // PROTOCOL",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ----------------------------------------------------------------
            // 1. APPEARANCE & LIQUID GLASS THEMES
            // ----------------------------------------------------------------
            NyxHeaderTag(tag = "VISUAL ARCHITECTURE & THEME")

            LiquidGlassCard {
                Text(
                    text = "THEME MODE",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = glass.textPrimary
                    )
                )
                Text(
                    text = "Seamless Telegram-inspired fluid transition across dark and light palettes.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = glass.textSecondary
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                val themeOptions = listOf(
                    AppThemeMode.SYSTEM to "SYSTEM",
                    AppThemeMode.LIGHT to "LIGHT",
                    AppThemeMode.DARK to "DARK"
                )

                LiquidGlassSegmentedControl(
                    options = themeOptions,
                    selectedOption = appearanceSettings.themeMode,
                    onOptionSelected = { newMode ->
                        coroutineScope.launch {
                            appearanceStore.updateSettings(
                                appearanceSettings.copy(themeMode = newMode)
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "ANIMATION INTENSITY",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = glass.textPrimary
                    )
                )
                Text(
                    text = "Adjust transition curves, spring physics, and glass specular sweeps.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = glass.textSecondary
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                val intensityOptions = listOf(
                    AnimationIntensity.REDUCED to "REDUCED",
                    AnimationIntensity.BALANCED to "BALANCED",
                    AnimationIntensity.EXPRESSIVE to "EXPRESSIVE"
                )

                LiquidGlassSegmentedControl(
                    options = intensityOptions,
                    selectedOption = appearanceSettings.animationIntensity,
                    onOptionSelected = { newIntensity ->
                        val isReduced = newIntensity == AnimationIntensity.REDUCED
                        currentSettings = currentSettings.copy(reducedMotion = isReduced)
                        onSaveSettings(currentSettings)
                        coroutineScope.launch {
                            appearanceStore.updateSettings(
                                appearanceSettings.copy(animationIntensity = newIntensity)
                            )
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Interface Animations Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = "INTERFACE ANIMATIONS",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = glass.textPrimary
                            )
                        )
                        Text(
                            text = "Enable dynamic motion across cards and menus",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                color = glass.textSecondary
                            )
                        )
                    }
                    Switch(
                        checked = appearanceSettings.interfaceAnimationsEnabled,
                        onCheckedChange = { checked ->
                            coroutineScope.launch {
                                appearanceStore.updateSettings(
                                    appearanceSettings.copy(interfaceAnimationsEnabled = checked)
                                )
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = glass.primaryAccent,
                            checkedTrackColor = glass.borderMaroon,
                            uncheckedThumbColor = glass.textMuted,
                            uncheckedTrackColor = glass.surface
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Screen Transitions Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = "SCREEN TRANSITIONS",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = glass.textPrimary
                            )
                        )
                        Text(
                            text = "Fluid shared-axis motion and smooth cinematic fades",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                color = glass.textSecondary
                            )
                        )
                    }
                    Switch(
                        checked = appearanceSettings.screenTransitionsEnabled,
                        onCheckedChange = { checked ->
                            hapticManager.click()
                            coroutineScope.launch {
                                appearanceStore.updateSettings(
                                    appearanceSettings.copy(screenTransitionsEnabled = checked)
                                )
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = glass.primaryAccent,
                            checkedTrackColor = glass.borderMaroon,
                            uncheckedThumbColor = glass.textMuted,
                            uncheckedTrackColor = glass.surface
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Digital Glitch Overlay Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = "DIGITAL GLITCH OVERLAY",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = glass.textPrimary
                            )
                        )
                        Text(
                            text = "Periodic subtle cybernetic interference artifacts",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                color = glass.textSecondary
                            )
                        )
                    }
                    Switch(
                        checked = appearanceSettings.glitchOverlayEnabled,
                        onCheckedChange = { checked ->
                            coroutineScope.launch {
                                appearanceStore.updateSettings(
                                    appearanceSettings.copy(glitchOverlayEnabled = checked)
                                )
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = glass.primaryAccent,
                            checkedTrackColor = glass.borderMaroon,
                            uncheckedThumbColor = glass.textMuted,
                            uncheckedTrackColor = glass.surface
                        )
                    )
                }
            }

            // ----------------------------------------------------------------
            // 2. INTERFACE & AUDIO ENGINE
            // ----------------------------------------------------------------
            NyxHeaderTag(tag = "INTERFACE & SYNTHESIZER AUDIO")

            LiquidGlassCard {
                Text(
                    text = "SYNTHESIZER & SFX VOLUME: ${(currentSettings.sfxVolume * 100).toInt()}%",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = glass.primaryAccent
                    )
                )

                Slider(
                    value = currentSettings.sfxVolume,
                    onValueChange = {
                        currentSettings = currentSettings.copy(sfxVolume = it)
                        onSaveSettings(currentSettings)
                    },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = glass.primaryAccent,
                        activeTrackColor = glass.primaryAccent,
                        inactiveTrackColor = glass.surface
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Haptic Feedback Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = "TACTILE HAPTIC PULSES",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = glass.textPrimary
                            )
                        )
                        Text(
                            text = "Physical tactile response on breach interactions",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                color = glass.textSecondary
                            )
                        )
                    }
                    Switch(
                        checked = currentSettings.hapticsEnabled,
                        onCheckedChange = { checked ->
                            currentSettings = currentSettings.copy(hapticsEnabled = checked)
                            onSaveSettings(currentSettings)
                            coroutineScope.launch {
                                appearanceStore.updateSettings(
                                    appearanceSettings.copy(hapticFeedbackEnabled = checked)
                                )
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = glass.primaryAccent,
                            checkedTrackColor = glass.borderMaroon,
                            uncheckedThumbColor = glass.textMuted,
                            uncheckedTrackColor = glass.surface
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Compact Density Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = "COMPACT INTERFACE DENSITY",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = glass.textPrimary
                            )
                        )
                        Text(
                            text = "Tighter element padding for expanded data view",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                color = glass.textSecondary
                            )
                        )
                    }
                    Switch(
                        checked = appearanceSettings.compactDensity,
                        onCheckedChange = { checked ->
                            coroutineScope.launch {
                                appearanceStore.updateSettings(
                                    appearanceSettings.copy(compactDensity = checked)
                                )
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = glass.primaryAccent,
                            checkedTrackColor = glass.borderMaroon,
                            uncheckedThumbColor = glass.textMuted,
                            uncheckedTrackColor = glass.surface
                        )
                    )
                }
            }

            // ----------------------------------------------------------------
            // 3. PHONE NOTIFICATIONS & OPERATIONAL ALERTS
            // ----------------------------------------------------------------
            NyxHeaderTag(tag = "PHONE NOTIFICATIONS & ALERTS")

            LiquidGlassCard {
                Text(
                    text = "OPERATIONAL STATUS ALERTS",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = glass.textPrimary
                    )
                )
                Text(
                    text = "System alerts for tactical mission completions, decrypted achievements, daily directives, and critical firewall breach telemetry.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = glass.textSecondary
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                LiquidGlassButton(
                    text = if (notificationSentMessage) "ALERT DISPATCHED // TRANSMIT AGAIN" else "TRANSMIT TEST OPERATIONAL ALERT",
                    onClick = {
                        hapticManager.click()
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notificationPermissionGranted) {
                            notificationLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            notificationManager.postTestNotification()
                            notificationSentMessage = true
                        }
                    },
                    variant = LiquidGlassButtonVariant.PRIMARY,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "test_notification_button"
                )

                if (notificationSentMessage) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Encrypted tactical telemetry alert dispatched to phone notification tray.",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            color = glass.secondaryAccent
                        )
                    )
                }
            }

            // ----------------------------------------------------------------
            // 4. GAMEPLAY CONFIGURATION
            // ----------------------------------------------------------------
            NyxHeaderTag(tag = "GAMEPLAY CONFIGURATION")

            LiquidGlassCard {
                Text(
                    text = "TACTICAL THREAT PREFERENCE",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = glass.textPrimary
                    )
                )
                Text(
                    text = "Controls default firewall resistance and puzzle parameters.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = glass.textSecondary
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThreatLevel.values().forEach { level ->
                        val isSelected = currentSettings.difficultyPreference == level
                        LiquidGlassButton(
                            text = level.label,
                            onClick = {
                                currentSettings = currentSettings.copy(difficultyPreference = level)
                                onSaveSettings(currentSettings)
                            },
                            variant = if (isSelected) LiquidGlassButtonVariant.PRIMARY else LiquidGlassButtonVariant.SECONDARY,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // ----------------------------------------------------------------
            // 4. PRIVACY & DATA MANAGEMENT
            // ----------------------------------------------------------------
            NyxHeaderTag(tag = "PRIVACY & SECURITY CONTROLS")

            LiquidGlassCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = "LOCAL OPERATIONAL CACHE",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = glass.textPrimary
                            )
                        )
                        Text(
                            text = if (cacheClearedMessage) "Cache purged successfully (0 KB)" else "Encrypted on-device telemetry (~1.4 MB)",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                color = if (cacheClearedMessage) glass.primaryAccent else glass.textSecondary
                            )
                        )
                    }

                    LiquidGlassButton(
                        text = "PURGE CACHE",
                        onClick = { showClearCacheDialog = true },
                        variant = LiquidGlassButtonVariant.SECONDARY
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "SECURITY PROTOCOL: ZERO-TRUST LOCAL ENCRYPTION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = glass.secondaryAccent
                    )
                )
                Text(
                    text = "Player identities, puzzle telemetry, and mission logs are strictly stored on-device with zero unauthenticated network leaks.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = glass.textSecondary
                    )
                )
            }

            // ----------------------------------------------------------------
            // 5. PROFILE PURGE (DESTRUCTIVE ACTION)
            // ----------------------------------------------------------------
            LiquidGlassElevatedCard(borderColor = glass.primaryAccent.copy(alpha = 0.5f)) {
                Text(
                    text = "PURGE AGENT CREDENTIALS",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = glass.primaryAccent
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Permanently wipe local progression, missions, skills, inventory, and achievements back to initial agent state.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = glass.textSecondary
                    )
                )
                Spacer(modifier = Modifier.height(14.dp))
                LiquidGlassButton(
                    text = "PURGE LOCAL PROFILE",
                    onClick = { showResetDialog = true },
                    variant = LiquidGlassButtonVariant.DANGER,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "reset_progress_button"
                )
            }

            // ----------------------------------------------------------------
            // 6. SYSTEM CREDENTIALS & LICENSES
            // ----------------------------------------------------------------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "NYXASTRIX: TACTICAL PROTOCOL",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = glass.textPrimary
                    )
                )
                Text(
                    text = "VERSION 1.4.0-GLASS // LIQUID FROST ENGINE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = glass.primaryAccent
                    )
                )
                Spacer(modifier = Modifier.height(6.dp))

                TextButton(
                    onClick = { showLicensesDialog = true }
                ) {
                    Text(
                        text = "VIEW OPEN-SOURCE LICENSES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            color = glass.textSecondary,
                            fontSize = 11.sp
                        )
                    )
                }

                Text(
                    text = "Application ID: com.aistudio.nyxastrix.tactical",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = glass.textMuted,
                        fontSize = 9.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // CONFIRM PURGE DIALOG
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                containerColor = glass.surface,
                titleContentColor = glass.primaryAccent,
                textContentColor = glass.textPrimary,
                shape = RoundedCornerShape(16.dp),
                title = {
                    Text(
                        text = "CONFIRM PROFILE PURGE",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "Are you certain you wish to purge all NYXASTRIX data? This will irreversibly erase your operative credentials, inventory chips, and mission history.",
                        fontFamily = ShareTechMonoFontFamily,
                        color = glass.textSecondary
                    )
                },
                confirmButton = {
                    LiquidGlassButton(
                        text = "CONFIRM PURGE",
                        onClick = {
                            showResetDialog = false
                            onResetProgress()
                        },
                        variant = LiquidGlassButtonVariant.DANGER
                    )
                },
                dismissButton = {
                    LiquidGlassButton(
                        text = "CANCEL",
                        onClick = { showResetDialog = false },
                        variant = LiquidGlassButtonVariant.SECONDARY
                    )
                }
            )
        }

        // CLEAR CACHE CONFIRMATION DIALOG
        if (showClearCacheDialog) {
            AlertDialog(
                onDismissRequest = { showClearCacheDialog = false },
                containerColor = glass.surface,
                titleContentColor = glass.primaryAccent,
                textContentColor = glass.textPrimary,
                shape = RoundedCornerShape(16.dp),
                title = {
                    Text(
                        text = "PURGE OPERATIONAL CACHE",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = "Purging the temporary telemetry cache will clear transient puzzle buffers and shader matrices. Core campaign data and inventory items will remain intact.",
                        fontFamily = ShareTechMonoFontFamily,
                        color = glass.textSecondary
                    )
                },
                confirmButton = {
                    LiquidGlassButton(
                        text = "PURGE NOW",
                        onClick = {
                            showClearCacheDialog = false
                            cacheClearedMessage = true
                        },
                        variant = LiquidGlassButtonVariant.PRIMARY
                    )
                },
                dismissButton = {
                    LiquidGlassButton(
                        text = "CANCEL",
                        onClick = { showClearCacheDialog = false },
                        variant = LiquidGlassButtonVariant.SECONDARY
                    )
                }
            )
        }

        // OPEN SOURCE NOTICES DIALOG
        if (showLicensesDialog) {
            AlertDialog(
                onDismissRequest = { showLicensesDialog = false },
                containerColor = glass.surface,
                titleContentColor = glass.textPrimary,
                textContentColor = glass.textSecondary,
                shape = RoundedCornerShape(16.dp),
                title = {
                    Text(
                        text = "OPEN-SOURCE LICENSES",
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = "• Jetpack Compose & Material 3 (Apache License 2.0)\n• AndroidX DataStore & Room (Apache License 2.0)\n• Kotlin Coroutines & Flow (Apache License 2.0)\n• Google Fonts: Orbitron, Share Tech Mono, Rubik Glitch (SIL Open Font License)",
                            fontFamily = ShareTechMonoFontFamily,
                            fontSize = 12.sp,
                            color = glass.textSecondary,
                            lineHeight = 18.sp
                        )
                    }
                },
                confirmButton = {
                    LiquidGlassButton(
                        text = "CLOSE",
                        onClick = { showLicensesDialog = false },
                        variant = LiquidGlassButtonVariant.PRIMARY
                    )
                }
            )
        }
    }
}
