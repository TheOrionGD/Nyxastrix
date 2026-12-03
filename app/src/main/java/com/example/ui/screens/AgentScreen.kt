package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.InventoryItem
import com.example.domain.model.PlayerProfile
import com.example.domain.model.PlayerStatistics
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun AgentScreen(
    profile: PlayerProfile,
    inventory: List<InventoryItem>,
    statistics: PlayerStatistics,
    onBack: () -> Unit
) {
    val scrollState = rememberScrollState()
    val equippedItems = inventory.filter { it.isEquipped }
    val glass = LocalGlassColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        NyxTopBar(
            title = "AGENT PROFILE",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            // AGENT DOSSIER CARD
            NyxElevatedCard(borderColor = glass.borderHighlight.copy(alpha = 0.5f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(glass.elevatedSurface)
                            .border(2.dp, glass.primaryAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "N-${profile.avatarIndex + 1}",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = glass.primaryAccent
                            )
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = profile.callsign,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Black,
                                color = glass.textPrimary
                            )
                        )
                        Text(
                            text = profile.agentName,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = glass.secondaryAccent)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            NyxBadge(text = "LEVEL ${profile.level}", color = glass.primaryAccent)
                            NyxBadge(text = "CR ${profile.credits}", color = glass.secondaryAccent, textColor = glass.secondaryAccent)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // CORE ATTRIBUTES & STATS
            NyxHeaderTag(tag = "NEURAL ATTRIBUTES")
            Spacer(modifier = Modifier.height(10.dp))

            NyxCard {
                NyxStatBar(label = "INTELLIGENCE (Score Mult)", value = profile.intelligence, color = glass.primaryAccent)
                Spacer(modifier = Modifier.height(12.dp))
                NyxStatBar(label = "ANALYSIS (Evidence Rating)", value = profile.analysis, color = glass.secondaryAccent)
                Spacer(modifier = Modifier.height(12.dp))
                NyxStatBar(label = "SPEED (Time Bonus)", value = profile.speed, color = glass.mutedAccent)
                Spacer(modifier = Modifier.height(12.dp))
                NyxStatBar(label = "DEFENSE (Penalty Dampening)", value = profile.defense, color = glass.borderHighlight)
            }

            Spacer(modifier = Modifier.height(20.dp))

            // EQUIPPED LOADOUT
            NyxHeaderTag(tag = "ACTIVE LOADOUT (${equippedItems.size} ITEMS)")
            Spacer(modifier = Modifier.height(10.dp))

            if (equippedItems.isEmpty()) {
                NyxCard {
                    Text(
                        text = "No hardware currently equipped. Visit the Inventory to equip cyberdecks or neural chips.",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textSecondary)
                    )
                }
            } else {
                equippedItems.forEach { item ->
                    NyxElevatedCard(
                        borderColor = glass.border,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = item.name,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = OrbitronFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = glass.textPrimary
                                    )
                                )
                                Text(
                                    text = item.effectDescription,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = glass.secondaryAccent)
                                )
                            }
                            RarityBadge(rarity = item.rarity)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // CAREER TELEMETRY
            NyxHeaderTag(tag = "FIELD CAREER TELEMETRY")
            Spacer(modifier = Modifier.height(10.dp))

            NyxCard {
                CareerStatRow("Missions Completed", "${statistics.missionsCompleted}")
                CareerStatRow("Operation Streak", "${profile.streak} Days")
                CareerStatRow("Longest Streak", "${profile.longestStreak} Days")
                CareerStatRow("Total High Score", "${statistics.highestScore}")
                CareerStatRow("Total Credits Earned", "${statistics.totalCreditsEarned} CR")
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun CareerStatRow(label: String, value: String) {
    val glass = LocalGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textSecondary))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Bold,
                color = glass.primaryAccent
            )
        )
    }
}
