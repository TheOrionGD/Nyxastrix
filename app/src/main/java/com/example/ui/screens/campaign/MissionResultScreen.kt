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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.DecisionOption
import com.example.domain.model.Mission
import com.example.engine.ScoringEngine
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun MissionResultScreen(
    mission: Mission,
    scoreResult: ScoringEngine.ScoreBreakdown,
    xpEarned: Int,
    creditsEarned: Int,
    decisionOption: DecisionOption?,
    onContinue: () -> Unit
) {
    val scrollState = rememberScrollState()
    val glass = LocalGlassColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        NyxTopBar(title = "OPERATION OUTCOME")

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = if (scoreResult.isPerfect) "PERFECT OPERATION" else "MISSION ACCOMPLISHED",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = OrbitronFontFamily,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp,
                        color = if (scoreResult.isPerfect) glass.primaryAccent else glass.secondaryAccent
                    ),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "${mission.title.uppercase()} // COMPLETED",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = ShareTechMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = glass.secondaryAccent
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // STAR RATING
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(3) { index ->
                        val isStarEarned = index < scoreResult.stars
                        Text(
                            text = "★",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 42.sp,
                                color = if (isStarEarned) glass.primaryAccent else glass.border
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // HERO FINAL SCORE CARD
                NyxElevatedCard(
                    borderColor = glass.borderHighlight.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "FINAL SCORE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                color = glass.textMuted
                            )
                        )
                        Text(
                            text = String.format("%,d", scoreResult.finalScore),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.Black,
                                color = glass.primaryAccent
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = glass.border)
                    Spacer(modifier = Modifier.height(14.dp))

                    // SCORE BREAKDOWN
                    ScoreRow(label = "Base Score", value = "+${scoreResult.baseScore}", color = glass.textPrimary)
                    ScoreRow(label = "Accuracy Bonus", value = "+${scoreResult.accuracyBonus}", color = glass.secondaryAccent)
                    ScoreRow(label = "Time Bonus", value = "+${scoreResult.timeBonus}", color = glass.primaryAccent)
                    ScoreRow(label = "Evidence Bonus", value = "+${scoreResult.evidenceBonus}", color = glass.secondaryAccent)
                    ScoreRow(label = "Optional Bonus", value = "+${scoreResult.optionalBonus}", color = glass.primaryAccent)
                    if (scoreResult.mistakePenalty > 0) {
                        ScoreRow(label = "Mistake Deduction", value = "-${scoreResult.mistakePenalty}", color = glass.mutedAccent)
                    }
                    if (scoreResult.hintPenalty > 0) {
                        ScoreRow(label = "Hint Deduction", value = "-${scoreResult.hintPenalty}", color = glass.mutedAccent)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // REWARDS AWARDED
                NyxCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "XP AWARDED", style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textMuted))
                            Text(text = "+$xpEarned XP", style = MaterialTheme.typography.titleMedium.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = glass.primaryAccent))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "CREDITS EARNED", style = MaterialTheme.typography.labelSmall.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textMuted))
                            Text(text = "+$creditsEarned CR", style = MaterialTheme.typography.titleMedium.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = glass.secondaryAccent))
                        }
                    }
                }

                if (decisionOption != null) {
                    Spacer(modifier = Modifier.height(14.dp))
                    NyxCard(borderColor = glass.borderHighlight.copy(alpha = 0.3f), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "DECISION RECORDED: ${decisionOption.title.uppercase()}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = glass.secondaryAccent)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = decisionOption.consequenceSummary,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textSecondary)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            NyxButton(
                text = "CONTINUE TO COMMAND HUB",
                onClick = onContinue,
                variant = NyxButtonVariant.SUCCESS,
                modifier = Modifier.fillMaxWidth(),
                testTag = "mission_result_continue_button"
            )
        }
    }
}

@Composable
fun ScoreRow(label: String, value: String, color: androidx.compose.ui.graphics.Color) {
    val glass = LocalGlassColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = ShareTechMonoFontFamily, color = glass.textSecondary))
        Text(text = value, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = OrbitronFontFamily, fontWeight = FontWeight.Bold, color = color))
    }
}
