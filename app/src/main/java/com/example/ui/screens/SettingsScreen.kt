package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.GameSettings
import com.example.domain.model.ThreatLevel
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    settings: GameSettings,
    onSaveSettings: (GameSettings) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()
    var showResetDialog by remember { mutableStateOf(false) }

    var currentSettings by remember { mutableStateOf(settings) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        NyxTopBar(
            title = "SYSTEM SETTINGS",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            // GAMEPLAY
            NyxHeaderTag(tag = "GAMEPLAY CONFIGURATION")
            Spacer(modifier = Modifier.height(10.dp))

            NyxCard {
                Text(
                    text = "DIFFICULTY PREFERENCE",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = ColorNeonCyanBright)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ThreatLevel.values().forEach { level ->
                        val isSelected = currentSettings.difficultyPreference == level
                        NyxButton(
                            text = level.label,
                            onClick = {
                                currentSettings = currentSettings.copy(difficultyPreference = level)
                                onSaveSettings(currentSettings)
                            },
                            variant = if (isSelected) NyxButtonVariant.PRIMARY else NyxButtonVariant.GHOST,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // AUDIO & HAPTICS
            NyxHeaderTag(tag = "AUDIO & HAPTICS")
            Spacer(modifier = Modifier.height(10.dp))

            NyxCard {
                Text(
                    text = "SFX & SYNTHESIZER VOLUME: ${(currentSettings.sfxVolume * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, fontWeight = FontWeight.Bold, color = ColorNeonAcidGreen)
                )
                Slider(
                    value = currentSettings.sfxVolume,
                    onValueChange = {
                        currentSettings = currentSettings.copy(sfxVolume = it)
                        onSaveSettings(currentSettings)
                    },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = ColorNeonCyanBright, activeTrackColor = ColorNeonCyan, inactiveTrackColor = ColorDeepPurpleContainer)
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "HAPTIC FEEDBACK", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = ColorTextPrimary))
                        Text(text = "Tactile vibration pulses on action", style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = ColorTextMuted))
                    }
                    Switch(
                        checked = currentSettings.hapticsEnabled,
                        onCheckedChange = {
                            currentSettings = currentSettings.copy(hapticsEnabled = it)
                            onSaveSettings(currentSettings)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NyxSuccess,
                            checkedTrackColor = NyxElevatedSurface,
                            uncheckedThumbColor = NyxTextMuted,
                            uncheckedTrackColor = NyxSurface
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // ACCESSIBILITY & DISPLAY
            NyxHeaderTag(tag = "ACCESSIBILITY & DISPLAY")
            Spacer(modifier = Modifier.height(10.dp))

            NyxCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "CRT MONITOR SCANLINES", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = ColorTextPrimary))
                        Text(text = "Cyberpunk phosphor raster lines and curvature", style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = ColorNeonCyanDim))
                    }
                    Switch(
                        checked = currentSettings.crtEffectEnabled,
                        onCheckedChange = {
                            currentSettings = currentSettings.copy(crtEffectEnabled = it)
                            onSaveSettings(currentSettings)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ColorNeonCyanBright,
                            checkedTrackColor = ColorDeepPurpleContainer,
                            uncheckedThumbColor = ColorTextMuted,
                            uncheckedTrackColor = ColorDeepPurpleDarkest
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "REDUCED MOTION", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = ColorTextPrimary))
                        Text(text = "Minimize screen transitions and pulses", style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = ColorTextMuted))
                    }
                    Switch(
                        checked = currentSettings.reducedMotion,
                        onCheckedChange = {
                            currentSettings = currentSettings.copy(reducedMotion = it)
                            onSaveSettings(currentSettings)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ColorNeonAcidGreen,
                            checkedTrackColor = ColorDeepPurpleContainer
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "HIGH CONTRAST BORDERS", style = MaterialTheme.typography.titleSmall.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = ColorTextPrimary))
                        Text(text = "Enhance card boundaries and labels", style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = ColorTextMuted))
                    }
                    Switch(
                        checked = currentSettings.highContrast,
                        onCheckedChange = {
                            currentSettings = currentSettings.copy(highContrast = it)
                            onSaveSettings(currentSettings)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ColorNeonAcidGreen,
                            checkedTrackColor = ColorDeepPurpleContainer
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // DATA & RESET
            NyxHeaderTag(tag = "DATA MANAGEMENT")
            Spacer(modifier = Modifier.height(10.dp))

            NyxElevatedCard(borderColor = ColorCyberDanger.copy(alpha = 0.4f)) {
                Text(
                    text = "RESET PROGRESS",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = ColorCyberDanger
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Permanently wipe local progression, missions, skills, inventory, and achievements back to initial agent state.",
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = ShareTechMonoFontFamily, color = ColorTextSecondary)
                )
                Spacer(modifier = Modifier.height(12.dp))
                NyxButton(
                    text = "PURGE LOCAL PROFILE",
                    onClick = { showResetDialog = true },
                    variant = NyxButtonVariant.DANGER,
                    testTag = "reset_progress_button"
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ABOUT
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "NYXAPSE // v1.0.1",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = ColorNeonCyanBright
                    )
                )
                Text(
                    text = "THINK. ADAPT. SURVIVE.",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = ColorNeonAcidGreen
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Application ID: com.aistudio.nyxapse.tactical",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = ColorTextMuted, fontSize = 9.sp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // CONFIRM RESET DIALOG
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                containerColor = ColorDeepPurpleVoid,
                titleContentColor = ColorCyberDanger,
                textContentColor = ColorTextPrimary,
                title = { Text("CONFIRM PROFILE PURGE", fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold) },
                text = { Text("Are you certain you wish to reset all NYXAPSE data? This action is irreversible.", fontFamily = ShareTechMonoFontFamily, color = ColorTextSecondary) },
                confirmButton = {
                    NyxButton(
                        text = "CONFIRM PURGE",
                        onClick = {
                            showResetDialog = false
                            onResetProgress()
                        },
                        variant = NyxButtonVariant.DANGER
                    )
                },
                dismissButton = {
                    NyxButton(
                        text = "CANCEL",
                        onClick = { showResetDialog = false },
                        variant = NyxButtonVariant.GHOST
                    )
                }
            )
        }
    }
}
