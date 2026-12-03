package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.GameContent
import com.example.domain.model.Mission
import com.example.domain.model.MissionProgress
import com.example.domain.model.PlayerProfile
import com.example.engine.ProgressionEngine
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun MainHubScreen(
    profile: PlayerProfile,
    missionProgress: Map<String, MissionProgress>,
    onNavigateToCampaign: () -> Unit,
    onNavigateToMission: (missionId: String) -> Unit,
    onNavigateToQuickOps: () -> Unit,
    onNavigateToDaily: () -> Unit,
    onNavigateToAgent: () -> Unit,
    onNavigateToInventory: () -> Unit,
    onNavigateToSkills: () -> Unit,
    onNavigateToAchievements: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToHackingTerminal: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    var showAcademyTutorial by remember { mutableStateOf(false) }

    // Determine current active or continue mission
    val allMissions = GameContent.MISSIONS
    val continueMission = allMissions.find { m ->
        val prog = missionProgress[m.id]
        prog == null || prog.status == com.example.domain.model.MissionStatus.AVAILABLE || prog.status == com.example.domain.model.MissionStatus.IN_PROGRESS
    } ?: allMissions.first()

    val completedCount = missionProgress.values.count {
        it.status == com.example.domain.model.MissionStatus.COMPLETED || it.status == com.example.domain.model.MissionStatus.PERFECT
    }

    val xpRatio = ProgressionEngine.levelProgressRatio(profile.xp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .statusBarsPadding()
            .verticalScroll(scrollState)
    ) {
        val glass = LocalGlassColors.current

        // TOP HUD HEADER
        Surface(
            color = glass.background.copy(alpha = if (glass.isDark) 0.85f else 0.95f),
            modifier = Modifier.fillMaxWidth(),
            border = androidx.compose.foundation.BorderStroke(1.dp, glass.border)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clickable { onNavigateToAgent() }
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(glass.elevatedSurface)
                            .border(1.5.dp, glass.primaryAccent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "N-${profile.avatarIndex + 1}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = glass.primaryAccent
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f, fill = false)) {
                        Text(
                            text = profile.callsign,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = glass.textPrimary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "LEVEL ${profile.level} OPERATIVE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                color = glass.secondaryAccent
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(glass.elevatedSurface)
                            .border(1.dp, glass.border, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "CR ${profile.credits}",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = ColorWarningOrange
                            )
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = onNavigateToSettings,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("hub_settings_button")
                    ) {
                        Text(
                            text = "⚙",
                            style = MaterialTheme.typography.titleLarge.copy(color = glass.primaryAccent)
                        )
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(16.dp)) {

            // XP PROGRESS BAR
            NyxXpBar(
                currentXp = profile.xp,
                level = profile.level,
                progress = xpRatio,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            // PRIMARY HERO CARD: CONTINUE MISSION
            NyxElevatedCard(
                borderColor = glass.borderHighlight.copy(alpha = 0.5f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hub_continue_mission_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NyxHeaderTag(tag = "CURRENT DIRECTIVE")
                    ThreatBadge(threatLevel = continueMission.threatLevel)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = continueMission.title.uppercase(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Black,
                        color = glass.textPrimary
                    )
                )

                Text(
                    text = continueMission.subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = glass.secondaryAccent
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = continueMission.primaryObjective,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = glass.textSecondary
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .padding(end = 8.dp)
                    ) {
                        Text(
                            text = "EST. REWARD",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                color = glass.textMuted
                            )
                        )
                        Text(
                            text = "+${continueMission.xpReward} XP | +${continueMission.creditReward} CR",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = glass.primaryAccent
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    NyxButton(
                        text = "ENGAGE",
                        onClick = { onNavigateToMission(continueMission.id) },
                        variant = NyxButtonVariant.SUCCESS,
                        testTag = "hub_engage_button"
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SECONDARY MODULES
            NyxHeaderTag(tag = "OPERATIONAL MODULES")
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HubModuleCard(
                    title = "CAMPAIGN",
                    subtitle = "5 Chapters // 25 Ops",
                    badge = "$completedCount Done",
                    accentColor = NyxPrimary,
                    onClick = onNavigateToCampaign,
                    modifier = Modifier.weight(1f)
                )
                HubModuleCard(
                    title = "QUICK OPS",
                    subtitle = "5 Mini-Games",
                    badge = "Instant Play",
                    accentColor = NyxSuccess,
                    onClick = onNavigateToQuickOps,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HubModuleCard(
                    title = "DAILY OP",
                    subtitle = "Dawn Trace Protocol",
                    badge = "Streak ${profile.streak}d",
                    accentColor = NyxWarning,
                    onClick = onNavigateToDaily,
                    modifier = Modifier.weight(1f)
                )
                HubModuleCard(
                    title = "HACK TERMINAL",
                    subtitle = "Align Data Streams",
                    badge = "Grid Cipher",
                    accentColor = ColorNeonCyan,
                    onClick = onNavigateToHackingTerminal,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HubModuleCard(
                    title = "SKILLS & TREE",
                    subtitle = "4 Specializations",
                    badge = "Adapt Deck",
                    accentColor = NyxPrimaryBright,
                    onClick = onNavigateToSkills,
                    modifier = Modifier.weight(1f)
                )
                HubModuleCard(
                    title = "TACTICAL ACADEMY",
                    subtitle = "7 Animated Game Guides",
                    badge = "TUTORIALS",
                    accentColor = NyxPrimary,
                    onClick = { showAcademyTutorial = true },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // STATS SNAPSHOT & INVENTORY
            NyxHeaderTag(tag = "OPERATIVE STATUS")
            Spacer(modifier = Modifier.height(10.dp))

            NyxCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StatusMetric(label = "COMPLETED", value = "$completedCount")
                    StatusMetric(label = "STREAK", value = "${profile.streak} DAYS")
                    StatusMetric(label = "CREDITS", value = "${profile.credits}")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // TACTICAL QUICK NAV ROWS (2x2 grid prevents button label clipping on narrow screens)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NyxButton(
                    text = "AGENT",
                    onClick = onNavigateToAgent,
                    variant = NyxButtonVariant.GHOST,
                    modifier = Modifier.weight(1f)
                )
                NyxButton(
                    text = "INVENTORY",
                    onClick = onNavigateToInventory,
                    variant = NyxButtonVariant.GHOST,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                NyxButton(
                    text = "ACHIEVEMENTS",
                    onClick = onNavigateToAchievements,
                    variant = NyxButtonVariant.GHOST,
                    modifier = Modifier.weight(1f)
                )
                NyxButton(
                    text = "RANKS",
                    onClick = onNavigateToLeaderboard,
                    variant = NyxButtonVariant.GHOST,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // TACTICAL ACADEMY ANIMATED TUTORIALS DIALOG
        if (showAcademyTutorial) {
            com.example.ui.components.tutorial.AnimatedGameTutorialDialog(
                initialMode = com.example.ui.components.tutorial.TutorialGameMode.SIGNAL_DECODE,
                onDismiss = { showAcademyTutorial = false }
            )
        }
    }
}

@Composable
fun HubModuleCard(
    title: String,
    subtitle: String,
    badge: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassColors.current
    NyxElevatedCard(
        borderColor = accentColor.copy(alpha = 0.4f),
        modifier = modifier.clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = OrbitronFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = glass.textPrimary
                )
            )
            NyxBadge(text = badge, color = accentColor, textColor = accentColor)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = ShareTechMonoFontFamily,
                color = glass.textSecondary
            )
        )
    }
}

@Composable
fun StatusMetric(label: String, value: String) {
    val glass = LocalGlassColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = OrbitronFontFamily,
                fontWeight = FontWeight.Black,
                color = glass.primaryAccent
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = ShareTechMonoFontFamily,
                color = glass.textMuted
            )
        )
    }
}
