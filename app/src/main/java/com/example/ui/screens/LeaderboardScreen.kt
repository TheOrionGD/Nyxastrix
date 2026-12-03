package com.example.ui.screens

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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.PlayerProfile
import com.example.domain.model.PlayerStatistics
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun LeaderboardScreen(
    profile: PlayerProfile,
    statistics: PlayerStatistics,
    onBack: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Personal, 1: Weekly, 2: Global
    val tabs = listOf("PERSONAL DOSSIER", "WEEKLY SECTOR", "GLOBAL OPS")
    val scrollState = rememberScrollState()
    val glass = LocalGlassColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        NyxTopBar(
            title = "OPERATIONAL RANKS",
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            // TAB ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { index, title ->
                    val isSelected = selectedTab == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) glass.primaryAccent else glass.surface)
                            .border(1.dp, if (isSelected) glass.borderHighlight else glass.border, RoundedCornerShape(8.dp))
                            .clickable { selectedTab = index }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) glass.buttonText else glass.textSecondary,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            when (selectedTab) {
                0 -> {
                    // PERSONAL TELEMETRY
                    NyxHeaderTag(tag = "LOCAL AGENT PERFORMANCE RECORDS")
                    Spacer(modifier = Modifier.height(10.dp))

                    NyxElevatedCard(borderColor = glass.primaryAccent.copy(alpha = 0.6f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = profile.callsign,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = FontWeight.Black,
                                    color = glass.primaryAccent
                                )
                            )
                            NyxBadge(text = "AGENT LEVEL ${profile.level}", color = glass.secondaryAccent)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        LeaderboardRow("Missions Accomplished", "${statistics.missionsCompleted}")
                        LeaderboardRow("Operational Streak", "${profile.streak} Days")
                        LeaderboardRow("Record Single Score", String.format("%,d", statistics.highestScore))
                        LeaderboardRow("Total Field XP", String.format("%,d XP", profile.xp))
                        LeaderboardRow("Credit Reserves", "${profile.credits} CR")
                    }
                }
                1 -> {
                    // WEEKLY SECTOR
                    NyxHeaderTag(tag = "ACTIVE ROTATION STANDINGS")
                    Spacer(modifier = Modifier.height(10.dp))

                    NyxCard {
                        Text(
                            text = "CURRENT WEEKLY WINDOW: CYCLE 39",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = OrbitronFontFamily, color = glass.secondaryAccent)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Your operational score this cycle: ${statistics.highestScore}. Complete daily operations to elevate tactical ranking in the district sector.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textSecondary)
                        )
                    }
                }
                2 -> {
                    // GLOBAL OPS (Authentic without fabricated bots)
                    NyxHeaderTag(tag = "GLOBAL NETWORK SYNCHRONIZATION")
                    Spacer(modifier = Modifier.height(10.dp))

                    NyxElevatedCard {
                        Text(
                            text = "NETWORK LINK // STANDBY",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = glass.primaryAccent
                            )
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Global operative telemetry interface is synchronized. Local agent records are signed and ready for multi-region mainframe transmission once remote cluster uplink is authenticated.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textSecondary)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        NyxBadge(text = "AUTHENTIC TELEMETRY MODE", color = glass.secondaryAccent, textColor = glass.secondaryAccent)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun LeaderboardRow(label: String, value: String) {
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
                color = glass.textPrimary
            )
        )
    }
}
