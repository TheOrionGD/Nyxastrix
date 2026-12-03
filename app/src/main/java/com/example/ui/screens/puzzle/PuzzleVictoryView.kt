package com.example.ui.screens.puzzle

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.HapticManager
import com.example.engine.ScoringEngine
import com.example.engine.TacticalNotificationManager
import com.example.engine.TacticalSoundManager
import com.example.ui.components.NyxButton
import com.example.ui.components.NyxButtonVariant
import com.example.ui.theme.*
import kotlinx.coroutines.delay

/**
 * ============================================================================
 * PUZZLE VICTORY VIEW
 *
 * Triggers upon puzzle/level completion, using a cyberpunk animation sequence
 * with neon-flicker effects and a 'Mission Accomplished' summary modal.
 * ============================================================================
 */
@Composable
fun PuzzleVictoryView(
    result: ScoringEngine.ScoreBreakdown,
    xpEarned: Int,
    creditsEarned: Int,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    onReplay: (() -> Unit)? = null
) {
    val context = LocalContext.current
    // Stage animation state:
    // 0: Initial Neon Ignition & Glitch Flicker
    // 1: Modal Reveal
    // 2: Score Metrics Roll
    // 3: Stars & Rewards Pop
    // 4: Full Interactivity
    var animationStage by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        val soundManager = TacticalSoundManager.getInstance()
        val hapticManager = HapticManager.getInstance(context)
        val notificationManager = TacticalNotificationManager.getInstance(context)

        hapticManager.success()
        notificationManager.postMissionSuccess("CYBER TACTICAL PROTOCOL", xpEarned, creditsEarned)

        soundManager.playTacticalBeep()
        delay(350L)
        animationStage = 1
        hapticManager.actionExecuted()
        delay(400L)
        animationStage = 2
        delay(600L)
        animationStage = 3
        hapticManager.success()
        soundManager.playTurnSwitchSound(isEnvironmental = false)
        delay(500L)
        animationStage = 4
    }

    // Neon Flicker Sequence: Rapid fluctuation simulating cold neon gas ignition
    val infiniteTransition = rememberInfiniteTransition(label = "neon_flicker")
    val neonFlickerAlpha by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 800
                0.20f at 60
                1.00f at 120
                0.45f at 180
                0.95f at 240
                0.15f at 300
                1.00f at 380
                0.80f at 550
                1.00f at 800
            },
            repeatMode = RepeatMode.Reverse
        ),
        label = "neon_alpha"
    )

    // Animated Score Counter
    val animatedScore by animateIntAsState(
        targetValue = if (animationStage >= 2) result.finalScore else 0,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "animated_score"
    )

    // Star pop-in scales
    val starOneScale by animateFloatAsState(
        targetValue = if (animationStage >= 3 && result.stars >= 1) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "star_1"
    )
    val starTwoScale by animateFloatAsState(
        targetValue = if (animationStage >= 3 && result.stars >= 2) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "star_2"
    )
    val starThreeScale by animateFloatAsState(
        targetValue = if (animationStage >= 3 && result.stars >= 3) 1f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "star_3"
    )

    // Scrim background with semi-transparent deep void
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xE605020E))
            .testTag("puzzle_victory_view"),
        contentAlignment = Alignment.Center
    ) {
        // SUMMARY MODAL CONTAINER
        AnimatedVisibility(
            visible = animationStage >= 1,
            enter = fadeIn(tween(300)) + scaleIn(tween(400, easing = OvershootInterpolatorEasing)),
            exit = fadeOut(tween(200))
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 520.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(
                        2.dp,
                        Brush.verticalGradient(
                            listOf(
                                ColorNeonCyanBright.copy(alpha = neonFlickerAlpha),
                                ColorPurpleBright.copy(alpha = neonFlickerAlpha * 0.8f),
                                ColorDeepPurpleBorder
                            )
                        ),
                        RoundedCornerShape(16.dp)
                    )
                    .testTag("mission_accomplished_modal"),
                color = ColorDeepPurpleVoid.copy(alpha = 0.98f),
                shadowElevation = 24.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // --- TERMINAL STATUS BADGE ---
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ColorNeonAcidGreen)
                        )
                        Text(
                            text = "SECURITY PROTOCOL BYPASSED // ACCESS GRANTED",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = ShareTechMonoFontFamily,
                                color = ColorNeonAcidGreen,
                                letterSpacing = 1.sp,
                                fontSize = 10.sp
                            )
                        )
                    }

                    // --- NEON-FLICKERING "MISSION ACCOMPLISHED" BANNER ---
                    Box(
                        modifier = Modifier.padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Cyan/Magenta Chromatic Aberration Shadow
                        Text(
                            text = "MISSION ACCOMPLISHED",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFF0055).copy(alpha = neonFlickerAlpha * 0.4f),
                                letterSpacing = 1.5.sp,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.offset(x = (-1.5).dp, y = 1.5.dp)
                        )
                        // Neon Cyan Foreground Text with live flicker
                        Text(
                            text = "MISSION ACCOMPLISHED",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = OrbitronFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = ColorNeonCyanBright.copy(alpha = neonFlickerAlpha),
                                letterSpacing = 1.5.sp,
                                textAlign = TextAlign.Center
                            )
                        )
                    }

                    Text(
                        text = if (result.isPerfect) "PERFECT INTRUSION // ZERO ADVERSARY TRACE" else "HOST SYSTEM COMPROMISED // INTEL EXTRACTED",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            color = if (result.isPerfect) ColorNeonAcidGreen else ColorTextSecondary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(bottom = 14.dp)
                    )

                    // --- STARS RATING ---
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 16.dp)
                    ) {
                        // Star 1
                        Text(
                            text = if (result.stars >= 1) "★" else "☆",
                            fontSize = 32.sp,
                            color = if (result.stars >= 1) ColorWarningOrange else ColorTextMuted,
                            modifier = Modifier.scale(starOneScale.coerceAtLeast(0.01f))
                        )
                        // Star 2
                        Text(
                            text = if (result.stars >= 2) "★" else "☆",
                            fontSize = 42.sp,
                            color = if (result.stars >= 2) ColorWarningOrange else ColorTextMuted,
                            modifier = Modifier.scale(starTwoScale.coerceAtLeast(0.01f))
                        )
                        // Star 3
                        Text(
                            text = if (result.stars >= 3) "★" else "☆",
                            fontSize = 32.sp,
                            color = if (result.stars >= 3) ColorWarningOrange else ColorTextMuted,
                            modifier = Modifier.scale(starThreeScale.coerceAtLeast(0.01f))
                        )
                    }

                    // --- TOTAL SCORE DISPLAY ---
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp),
                        color = ColorDeepPurpleElevated,
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ColorNeonCyan.copy(alpha = 0.35f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "TOTAL SCORE",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = ShareTechMonoFontFamily,
                                    color = ColorTextSecondary,
                                    letterSpacing = 1.sp
                                )
                            )
                            Text(
                                text = String.format("%,d", animatedScore),
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = OrbitronFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorNeonCyanBright
                                )
                            )
                        }
                    }

                    // --- SCORE BREAKDOWN ROWS ---
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        color = Color(0xFF0F0A20),
                        shape = RoundedCornerShape(8.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, ColorDeepPurpleBorder)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ScoreMetricRow("Base Clearance Score", "+${result.baseScore}")
                            ScoreMetricRow("Accuracy Rating Bonus", "+${result.accuracyBonus}")
                            ScoreMetricRow("Time Surplus Bonus", "+${result.timeBonus}")
                            ScoreMetricRow("Evidence Unlocked Bonus", "+${result.evidenceBonus}")

                            if (result.optionalBonus > 0) {
                                ScoreMetricRow("Tactical Objectives Bonus", "+${result.optionalBonus}")
                            }
                            if (result.mistakePenalty > 0) {
                                ScoreMetricRow("Decryption Fault Penalty", "-${result.mistakePenalty}", isNegative = true)
                            }
                            if (result.hintPenalty > 0) {
                                ScoreMetricRow("Hints Surcharged Penalty", "-${result.hintPenalty}", isNegative = true)
                            }
                        }
                    }

                    // --- REWARDS PILLS (XP + CREDITS) ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // XP Chip
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = ColorDeepPurpleElevated,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ColorNeonAcidGreen.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "EXPERIENCE",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = ShareTechMonoFontFamily,
                                        color = ColorTextSecondary,
                                        fontSize = 9.sp
                                    )
                                )
                                Text(
                                    text = "+$xpEarned XP",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = OrbitronFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = ColorNeonAcidGreen
                                    )
                                )
                            }
                        }

                        // Credits Chip
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = ColorDeepPurpleElevated,
                            shape = RoundedCornerShape(8.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, ColorWarningOrange.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "CREDITS",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = ShareTechMonoFontFamily,
                                        color = ColorTextSecondary,
                                        fontSize = 9.sp
                                    )
                                )
                                Text(
                                    text = "+$creditsEarned ₵",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = OrbitronFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = ColorWarningOrange
                                    )
                                )
                            }
                        }
                    }

                    // --- ACTION BUTTONS ---
                    NyxButton(
                        text = "PROCEED TO DEBRIEF",
                        onClick = onContinue,
                        variant = NyxButtonVariant.PRIMARY,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("victory_continue_button")
                    )

                    if (onReplay != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        NyxButton(
                            text = "RETRY SIMULATION",
                            onClick = onReplay,
                            variant = NyxButtonVariant.GHOST,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreMetricRow(
    label: String,
    value: String,
    isNegative: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = ShareTechMonoFontFamily,
                color = ColorTextSecondary,
                fontSize = 11.sp
            )
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = ShareTechMonoFontFamily,
                fontWeight = FontWeight.Bold,
                color = if (isNegative) ColorCyberDanger else ColorNeonCyanBright,
                fontSize = 11.sp
            )
        )
    }
}

private val OvershootInterpolatorEasing = Easing { fraction ->
    val tension = 1.6f
    val t = fraction - 1.0f
    t * t * ((tension + 1) * t + tension) + 1.0f
}
