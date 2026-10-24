package com.example.ui.theme

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin

/**
 * ============================================================================
 * NEON-GLITCH UI THEME SYSTEM
 *
 * Color usage guide:
 * UI element           Color          Hex
 * Main background      Void black     #080B0F
 * Cards and panels     Dark slate     #111820
 * Primary actions      Neon green     #39FF14
 * Secondary highlights Cyber teal     #00D9A6
 * Critical alerts      Crimson red    #FF304F
 * Body text            Cool gray      #A7B2C0
 * Main headings        Off-white      #F3F6F8
 *
 * Design rule: Keep 75–80% of the interface dark, use neon green for interactive
 * elements, and reserve red for genuine threats and critical events.
 * ============================================================================
 */

object NeonGlitchColors {
    // Main background: Charcoal (#141417)
    val VoidBlack = ColorCharcoal
    val VoidDarkest = ColorCharcoal

    // Cards and panels: Dark charcoal (#1C1C21)
    val VoidSurface = ColorCharcoalSurface
    val VoidElevated = ColorCharcoalElevated
    val VoidContainer = ColorCharcoalContainer
    val BorderSubtle = ColorDarkMaroon
    val BorderGlow = ColorDarkMaroonHighlight

    // Primary actions: Neon Red (#FF2A4D)
    val NeonGreen = ColorNeonRed
    val NeonGreenBright = ColorNeonRedBright
    val NeonGreenDim = ColorNeonRedDim
    val NeonGreenGlow = ColorNeonRedGlow

    // Secondary highlights: Dark Maroon Highlight (#7D1525)
    val CyberTeal = ColorDarkMaroonHighlight
    val CyberTealBright = ColorNeonRedBright
    val CyberTealDim = ColorDarkMaroon
    val CyberTealGlow = ColorDarkMaroonGlow

    // Critical alerts: Crimson red (#FF1744)
    val CrimsonRed = ColorCrimsonRed
    val CyberDanger = ColorCrimsonRed
    val CyberDangerGlow = ColorCrimsonRedGlow

    // Backward-compatibility Aliases
    val ElectricCyan = CyberTeal
    val ElectricCyanBright = CyberTealBright
    val ElectricCyanDim = CyberTealDim
    val ElectricCyanGlow = CyberTealGlow

    val NeonAcidGreen = NeonGreen
    val NeonAcidGreenBright = NeonGreenBright
    val NeonAcidGreenGlow = NeonGreenGlow

    val NeonMagenta = CyberTeal
    val NeonMagentaBright = CyberTealBright
    val NeonMagentaGlow = CyberTealGlow

    val NeonAmber = Color(0xFFFF9100)
    val NeonAmberGlow = Color(0x33FF9100)

    // Typography: Red
    val TextHeadings = ColorRedTextPrimary  // Main headings: Red (#FF2A4D)
    val TextPrimary = ColorRedTextPrimary   // High contrast headings: Red
    val TextBody = ColorRedTextSecondary      // Body text: Red (#FF6B81)
    val TextSecondary = ColorRedTextSecondary // Body text: Red
    val TextMuted = ColorRedTextMuted
    val TextDisabled = ColorRedTextDisabled
    val PhosphorGreen = NeonGreen
}

/**
 * Monospaced Typography definition for the Neon-Glitch aesthetic.
 */
val NeonGlitchTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = 1.5.sp,
        color = NeonGlitchColors.TextHeadings
    ),
    displayMedium = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = 1.2.sp,
        color = NeonGlitchColors.TextHeadings
    ),
    displaySmall = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 1.sp,
        color = NeonGlitchColors.TextHeadings
    ),
    headlineLarge = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.8.sp,
        color = NeonGlitchColors.TextHeadings
    ),
    headlineMedium = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.6.sp,
        color = NeonGlitchColors.TextHeadings
    ),
    headlineSmall = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.5.sp,
        color = NeonGlitchColors.TextHeadings
    ),
    titleLarge = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.5.sp,
        color = NeonGlitchColors.TextHeadings
    ),
    titleMedium = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.4.sp,
        color = NeonGlitchColors.TextHeadings
    ),
    titleSmall = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp,
        color = NeonGlitchColors.TextBody
    ),
    bodyLarge = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.3.sp,
        color = NeonGlitchColors.TextBody
    ),
    bodyMedium = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.2.sp,
        color = NeonGlitchColors.TextBody
    ),
    bodySmall = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp,
        color = NeonGlitchColors.TextMuted
    ),
    labelLarge = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 1.sp,
        color = Color.Unspecified
    ),
    labelMedium = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.8.sp,
        color = NeonGlitchColors.TextBody
    ),
    labelSmall = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 9.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.5.sp,
        color = NeonGlitchColors.TextMuted
    )
)

/**
 * Draws animated scanlines and CRT rolling raster bars across any Composable.
 * Renders behind content so all UI text and components remain completely sharp and clear.
 */
fun Modifier.neonGlitchScanlines(
    intensity: Float = 0.08f,
    lineSpacing: Float = 6f,
    showRollingBar: Boolean = false
): Modifier = this.then(
    Modifier.drawWithCache {
        val scanlineColor = Color.Black.copy(alpha = intensity.coerceIn(0.02f, 0.25f))

        onDrawWithContent {
            // Draw background scanlines first (behind content) so text is 100% sharp and clean
            var y = 0f
            while (y < size.height) {
                drawLine(
                    color = scanlineColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += lineSpacing
            }
            drawContent()
        }
    }
)

/**
 * Applies a glowing neon border with an ambient outer blur layer.
 */
fun Modifier.neonGlowBorder(
    color: Color = NeonGlitchColors.CyberTeal,
    borderWidth: Dp = 1.5.dp,
    shape: Shape = RoundedCornerShape(6.dp)
): Modifier = this
    .border(borderWidth, color, shape)
    .drawBehind {
        // Draw secondary outer glowing halo
        drawRoundRect(
            color = color.copy(alpha = 0.25f),
            size = Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()),
            topLeft = Offset(-2.dp.toPx(), -2.dp.toPx()),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()),
            style = Stroke(width = 2.dp.toPx())
        )
    }

/**
 * Adds chromatic glitch shift on interaction or glitch pulses.
 */
fun Modifier.glitchChromaticShift(
    isGlitching: Boolean = false,
    offsetAmount: Float = 3f
): Modifier = this.then(
    if (isGlitching) {
        Modifier.drawBehind {
            drawRect(
                color = NeonGlitchColors.CyberTeal.copy(alpha = 0.18f),
                topLeft = Offset(-offsetAmount, 0f),
                size = size
            )
            drawRect(
                color = NeonGlitchColors.NeonGreen.copy(alpha = 0.18f),
                topLeft = Offset(offsetAmount, 0f),
                size = size
            )
        }
    } else {
        Modifier
    }
)

/**
 * ============================================================================
 * HIGH-TECH NEON-GLITCH COMPOSABLE CONTAINERS & CONTROLS
 * ============================================================================
 */

/**
 * A cyberpunk terminal container with dark void background, scanline overlay,
 * animated phosphor beam, and corner tactical brackets.
 */
@Composable
fun NeonGlitchScanlineBox(
    modifier: Modifier = Modifier,
    borderColor: Color = NeonGlitchColors.CyberTeal,
    showBrackets: Boolean = true,
    showScanlines: Boolean = false,
    scanlineIntensity: Float = 0.12f,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .background(NeonGlitchColors.VoidSurface, RoundedCornerShape(8.dp))
            .border(1.dp, borderColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .then(if (showScanlines) Modifier.neonGlitchScanlines(intensity = scanlineIntensity) else Modifier)
            .then(
                if (showBrackets) {
                    Modifier.drawBehind {
                        val bracketLen = 14.dp.toPx()
                        val strokeW = 2.dp.toPx()
                        val color = borderColor

                        // Top-Left ┌
                        drawLine(color, Offset(0f, 0f), Offset(bracketLen, 0f), strokeW)
                        drawLine(color, Offset(0f, 0f), Offset(0f, bracketLen), strokeW)

                        // Top-Right ┐
                        drawLine(color, Offset(size.width - bracketLen, 0f), Offset(size.width, 0f), strokeW)
                        drawLine(color, Offset(size.width, 0f), Offset(size.width, bracketLen), strokeW)

                        // Bottom-Left └
                        drawLine(color, Offset(0f, size.height), Offset(bracketLen, size.height), strokeW)
                        drawLine(color, Offset(0f, size.height - bracketLen), Offset(0f, size.height), strokeW)

                        // Bottom-Right ┘
                        drawLine(color, Offset(size.width - bracketLen, size.height), Offset(size.width, size.height), strokeW)
                        drawLine(color, Offset(size.width, size.height - bracketLen), Offset(size.width, size.height), strokeW)
                    }
                } else Modifier
            )
    ) {
        content()
    }
}

/**
 * High-tech cybernetic action button with glowing neon border and monospaced typography.
 * Defaults to Neon green (#39FF14) for primary interactive actions.
 */
@Composable
fun NeonGlitchButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = NeonGlitchColors.NeonGreen,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(enabled = enabled, interactionSource = interactionSource, indication = null, onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        color = if (enabled) color.copy(alpha = 0.18f) else NeonGlitchColors.VoidContainer,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(
            1.5.dp,
            if (enabled) color else NeonGlitchColors.BorderSubtle
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = if (enabled) color else NeonGlitchColors.TextDisabled,
                    letterSpacing = 1.5.sp
                )
            )
        }
    }
}

/**
 * Monospaced status badge with pulsing neon status indicator.
 * Defaults to Cyber teal (#00D9A6) for secondary highlights.
 */
@Composable
fun NeonGlitchBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = NeonGlitchColors.CyberTeal,
    showPulsingDot: Boolean = true
) {
    val infiniteTransition = rememberInfiniteTransition(label = "badge_pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badge_alpha"
    )

    Surface(
        modifier = modifier,
        color = NeonGlitchColors.VoidSurface,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.6f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (showPulsingDot) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(color.copy(alpha = alpha))
                )
            }
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = color,
                    letterSpacing = 1.sp,
                    fontSize = 10.sp
                )
            )
        }
    }
}

/**
 * Animated oscilloscope waveform graph showing signal harmony and stream coherence.
 */
@Composable
fun NeonGlitchWaveform(
    coherence: Float, // 0.0 to 1.0
    modifier: Modifier = Modifier,
    waveColor: Color = NeonGlitchColors.CyberTeal
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave_anim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    androidx.compose.foundation.Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp)
            .background(NeonGlitchColors.VoidSurface)
            .border(1.dp, waveColor.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
    ) {
        val midY = size.height / 2f
        val points = 60
        val stepX = size.width / points.toFloat()

        // Background grid lines
        drawLine(
            color = waveColor.copy(alpha = 0.15f),
            start = Offset(0f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1f
        )

        // Draw dynamic signal waveform
        val path = Path()
        for (i in 0..points) {
            val x = i * stepX
            val freq = 2.0f + (1f - coherence) * 6f
            val noise = if (coherence < 0.99f) {
                (sin(x.toDouble() * 0.4 + phase.toDouble() * 3.0).toFloat() * (1f - coherence) * 6f)
            } else {
                0f
            }
            val waveVal = sin((x / size.width).toDouble() * freq.toDouble() * 6.28318 + phase.toDouble()).toFloat()
            val y = midY + waveVal * (size.height * 0.35f * (0.3f + 0.7f * coherence)) + noise

            if (i == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
        }

        drawPath(
            path = path,
            color = waveColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
