package com.example.ui.screens.campaign

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.Mission
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun MissionBriefingScreen(
    mission: Mission,
    tacticalIntel: String,
    onStartInvestigation: () -> Unit,
    onDirectBreach: () -> Unit,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()
    val glass = LocalGlassColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        NyxTopBar(
            title = "OPERATION BRIEFING",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NyxHeaderTag(tag = "MISSION // ${mission.id.uppercase()}")
                    ThreatBadge(threatLevel = mission.threatLevel)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = mission.title.uppercase(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Black,
                        color = glass.textPrimary
                    )
                )

                Text(
                    text = mission.subtitle,
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = ShareTechMonoFontFamily, color = glass.secondaryAccent)
                )

                Spacer(modifier = Modifier.height(18.dp))

                // MISSION NARRATIVE
                NyxElevatedCard {
                    Text(
                        text = "TACTICAL SITUATION",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = glass.primaryAccent
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = mission.narrativeBriefing,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textPrimary, lineHeight = 20.sp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // AI TACTICAL INTEL
                if (tacticalIntel.isNotBlank()) {
                    NyxCard(borderColor = glass.borderHighlight.copy(alpha = 0.4f)) {
                        Text(
                            text = "AI GAME MASTER INTEL",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = glass.secondaryAccent
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = tacticalIntel,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textSecondary, lineHeight = 18.sp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                }

                // PRIMARY OBJECTIVES
                NyxElevatedCard {
                    Text(
                        text = "PRIMARY OBJECTIVE",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = glass.secondaryAccent
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "[!] ${mission.primaryObjective}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = glass.textPrimary
                        )
                    )

                    if (mission.optionalObjectives.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "OPTIONAL OBJECTIVES",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                color = glass.textMuted
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        mission.optionalObjectives.forEach { opt ->
                            Text(
                                text = "• $opt",
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textSecondary)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // PARAMETERS & REWARDS
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NyxCard(modifier = Modifier.weight(1f)) {
                        Text(text = "TIME LIMIT", style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textMuted))
                        Text(text = "${mission.timeLimitSeconds} SEC", style = MaterialTheme.typography.titleMedium.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = glass.primaryAccent))
                    }
                    NyxCard(modifier = Modifier.weight(1f)) {
                        Text(text = "REWARD", style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textMuted))
                        Text(text = "+${mission.xpReward} XP", style = MaterialTheme.typography.titleMedium.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = glass.secondaryAccent))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ACTION BUTTONS
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                NyxButton(
                    text = "INSPECT EVIDENCE BOARD",
                    onClick = onStartInvestigation,
                    variant = NyxButtonVariant.GHOST,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "briefing_evidence_button"
                )
                NyxButton(
                    text = "INITIATE INTRUSION",
                    onClick = onDirectBreach,
                    variant = NyxButtonVariant.SUCCESS,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "briefing_start_button"
                )
            }
        }
    }
}
