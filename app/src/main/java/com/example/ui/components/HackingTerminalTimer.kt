package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyberLanguage
import com.example.ui.theme.CyberStrings
import com.example.ui.theme.NeonGlitchColors
import com.example.ui.theme.OrbitronFontFamily
import com.example.ui.theme.ShareTechMonoFontFamily
import java.util.Locale

/**
 * ============================================================================
 * HACKING TERMINAL TIMER COMPONENT
 *
 * Implements a high-tension cybernetic countdown timer for encryption puzzles.
 * Features:
 * - Dynamic color transitions: Calm Cyan -> Warning Amber -> Critical Pulsing Crimson
 * - Segmented glowing hardware-accelerated time gauge
 * - Crystal clear high-contrast digital readout
 * - Dedicated test tags and accessibility indicators
 * ============================================================================
 */
@Composable
fun HackingTerminalTimer(
    remainingSeconds: Int,
    totalSeconds: Int,
    modifier: Modifier = Modifier,
    language: CyberLanguage = CyberLanguage.EN,
    isCritical: Boolean = remainingSeconds <= 10 && remainingSeconds > 0,
    isPaused: Boolean = false,
    isExpired: Boolean = remainingSeconds <= 0
) {
    val progress = if (totalSeconds > 0) {
        (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    } else 0f

    // Animated smooth progress
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 350, easing = LinearEasing),
        label = "timer_progress"
    )

    // Critical pulse animation
    val infiniteTransition = rememberInfiniteTransition(label = "timer_critical_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (remainingSeconds <= 5) 250 else 500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    // Jitter offset for text when critical
    val jitterOffset by infiniteTransition.animateFloat(
        initialValue = -1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 80, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "jitter_offset"
    )

    // Determine state theme colors
    val themeColor by animateColorAsState(
        targetValue = when {
            isExpired -> NeonGlitchColors.CyberDanger
            isCritical -> NeonGlitchColors.CyberDanger
            progress <= 0.45f -> NeonGlitchColors.NeonAmber
            else -> NeonGlitchColors.ElectricCyan
        },
        label = "timer_color"
    )

    val containerBorderColor = when {
        isExpired -> NeonGlitchColors.CyberDanger
        isCritical -> NeonGlitchColors.CyberDanger.copy(alpha = pulseAlpha)
        progress <= 0.45f -> NeonGlitchColors.NeonAmber.copy(alpha = 0.8f)
        else -> NeonGlitchColors.ElectricCyan.copy(alpha = 0.5f)
    }

    val glass = com.example.ui.theme.LocalGlassColors.current

    val containerBg = when {
        isExpired -> glass.primaryAccent.copy(alpha = if (glass.isDark) 0.28f else 0.14f)
        isCritical -> glass.primaryAccent.copy(alpha = (if (glass.isDark) 0.20f else 0.10f) + 0.10f * pulseAlpha)
        else -> glass.surface
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("hacking_terminal_timer"),
        color = containerBg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.5.dp, containerBorderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // TOP ROW: Status label & Countdown value
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Threat telemetry label
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (isCritical) NeonGlitchColors.CyberDanger.copy(alpha = pulseAlpha)
                                else themeColor
                            )
                    )
                    Text(
                        text = when {
                            isExpired -> CyberStrings.get("trace_lockout", language)
                            isPaused -> CyberStrings.get("paused", language)
                            isCritical -> CyberStrings.get("critical_trace", language)
                            progress <= 0.45f -> CyberStrings.get("active_trace", language)
                            else -> CyberStrings.get("dormant_trace", language)
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = if (isCritical) NeonGlitchColors.CyberDanger else themeColor,
                            letterSpacing = 0.8.sp,
                            fontSize = 12.sp
                        )
                    )
                }

                // Digital Countdown timer display
                val minutes = (remainingSeconds / 60).coerceAtLeast(0)
                val seconds = (remainingSeconds % 60).coerceAtLeast(0)
                val timeString = String.format(Locale.US, "%02d:%02d", minutes, seconds)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = "⏱",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = themeColor,
                            fontSize = 14.sp
                        )
                    )
                    Text(
                        text = timeString,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = OrbitronFontFamily,
                            fontWeight = FontWeight.Black,
                            color = if (isCritical) NeonGlitchColors.CyberDanger else glass.textPrimary,
                            letterSpacing = 1.2.sp,
                            fontSize = 18.sp
                        ),
                        modifier = Modifier.testTag("timer_countdown_text")
                    )
                    Text(
                        text = "[$totalSeconds" + "s]",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            color = glass.textSecondary,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // BOTTOM: Custom High-Tech Segmented Gauge
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(NeonGlitchColors.VoidContainer)
                    .testTag("timer_progress_bar")
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val fillWidth = w * animatedProgress

                    // Background grid ticks
                    val segmentCount = 20
                    val segmentWidth = w / segmentCount

                    // Draw filled progress bar with neon gradient
                    if (fillWidth > 0f) {
                        val gradientBrush = Brush.horizontalGradient(
                            colors = when {
                                isCritical -> listOf(
                                    NeonGlitchColors.CyberDanger.copy(alpha = 0.7f),
                                    NeonGlitchColors.CyberDanger
                                )
                                progress <= 0.45f -> listOf(
                                    NeonGlitchColors.NeonAmber.copy(alpha = 0.7f),
                                    NeonGlitchColors.NeonAmber
                                )
                                else -> listOf(
                                    NeonGlitchColors.ElectricCyan.copy(alpha = 0.7f),
                                    NeonGlitchColors.ElectricCyanBright
                                )
                            },
                            startX = 0f,
                            endX = fillWidth
                        )

                        drawRoundRect(
                            brush = gradientBrush,
                            size = Size(fillWidth, h),
                            cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                        )
                    }

                    // Draw segment divider lines for LED matrix aesthetic
                    for (i in 1 until segmentCount) {
                        val x = i * segmentWidth
                        drawLine(
                            color = NeonGlitchColors.VoidDarkest,
                            start = Offset(x, 0f),
                            end = Offset(x, h),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                }
            }
        }
    }
}
