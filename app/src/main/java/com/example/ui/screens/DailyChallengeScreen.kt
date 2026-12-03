package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DailyChallengeEntity
import com.example.domain.model.DailyChallenge
import com.example.engine.HapticManager
import com.example.engine.TacticalNotificationManager
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun DailyChallengeScreen(
    challenge: DailyChallenge,
    dailyRecord: DailyChallengeEntity?,
    streakDays: Int,
    onLaunchChallenge: () -> Unit,
    onBack: () -> Unit
) {
    val isCompleted = dailyRecord?.isCompleted == true
    val bestScore = dailyRecord?.bestScore ?: 0
    val scrollState = rememberScrollState()
    val glass = LocalGlassColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        NyxTopBar(
            title = "DAILY OPERATION",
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
                    NyxHeaderTag(tag = challenge.dateString)
                    NyxBadge(
                        text = "STREAK: $streakDays DAYS",
                        color = glass.secondaryAccent,
                        textColor = glass.secondaryAccent
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = challenge.title.uppercase(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Black,
                        color = glass.textPrimary
                    )
                )

                Text(
                    text = "SECTOR ANOMALY TRACE // 24-HOUR ROTATION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        color = glass.secondaryAccent
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

                NyxElevatedCard {
                    Text(
                        text = "OPERATIONAL BRIEFING",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = glass.primaryAccent
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = challenge.briefing,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textSecondary)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                NyxCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "CHALLENGE TYPE", style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textMuted))
                            Text(text = challenge.puzzleType.displayName.uppercase(), style = MaterialTheme.typography.titleSmall.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = glass.secondaryAccent))
                        }
                        ThreatBadge(threatLevel = challenge.difficulty)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f, fill = false).padding(end = 6.dp)) {
                            Text(text = "TIME LIMIT", style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textMuted))
                            Text(text = "${challenge.timeLimitSeconds}s", style = MaterialTheme.typography.titleMedium.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = glass.primaryAccent), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Column(horizontalAlignment = Alignment.End, modifier = Modifier.weight(1.5f, fill = false)) {
                            Text(text = "REWARDS", style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textMuted))
                            Text(text = "+${challenge.xpReward} XP / +${challenge.creditsReward} CR", style = MaterialTheme.typography.titleMedium.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = glass.secondaryAccent), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                if (isCompleted) {
                    Spacer(modifier = Modifier.height(14.dp))
                    NyxCard(borderColor = glass.primaryAccent.copy(alpha = 0.6f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "DAILY OPERATION COMPLETED",
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = ShareTechMonoFontFamily, fontWeight = FontWeight.Bold, color = glass.primaryAccent)
                            )
                            Text(
                                text = "BEST: $bestScore",
                                style = MaterialTheme.typography.titleMedium.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = glass.primaryAccent)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val context = LocalContext.current
            NyxButton(
                text = if (isCompleted) "REPLAY DAILY OPERATION" else "INITIATE DAILY OPERATION",
                onClick = {
                    HapticManager.getInstance(context).actionExecuted()
                    TacticalNotificationManager.getInstance(context).postDailyProtocolAlert(challenge.title)
                    onLaunchChallenge()
                },
                variant = if (isCompleted) NyxButtonVariant.PRIMARY else NyxButtonVariant.SUCCESS,
                modifier = Modifier.fillMaxWidth(),
                testTag = "launch_daily_challenge_button"
            )
        }
    }
}
