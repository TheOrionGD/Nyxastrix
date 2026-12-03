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
import androidx.compose.ui.composed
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
 * Integrated into the Charcoal Crimson & Porcelain Crimson architecture:
 * Bridges terminal and hacking interfaces to the dynamic theme system.
 * ============================================================================
 */

object NeonGlitchColors {
    val VoidBlack: Color = GlassPrimaryBackgroundDark
    val VoidDarkest: Color = GlassSecondaryBackgroundDark
    val VoidSurface: Color = GlassCharcoalSurfaceDark
    val VoidElevated: Color = GlassCharcoalElevatedDark
    val VoidContainer: Color = GlassSecondaryBackgroundDark

    val BorderSubtle: Color = GlassBorderDark
    val BorderGlow: Color = GlassActiveGlassBorderDark

    val NeonGreen: Color = GlassPrimaryAccentDark
    val NeonGreenBright: Color = GlassSecondaryAccentDark
    val NeonGreenDim: Color = GlassMutedAccentDark
    val NeonGreenGlow: Color = GlassRedAmbientGlowDark

    val CyberTeal: Color = GlassSecondaryAccentDark
    val CyberTealBright: Color = GlassSecondaryAccentDark
    val CyberTealDim: Color = GlassBorderDark
    val CyberTealGlow: Color = GlassRedAmbientGlowDark

    val CrimsonRed: Color = GlassPrimaryAccentDark
    val CyberDanger: Color = GlassPrimaryAccentDark
    val CyberDangerGlow: Color = GlassRedAmbientGlowDark

    val ElectricCyan: Color = GlassSecondaryAccentDark
    val ElectricCyanBright: Color = GlassSecondaryAccentDark
    val ElectricCyanDim: Color = GlassBorderDark
    val ElectricCyanGlow: Color = GlassRedAmbientGlowDark

    val NeonAcidGreen: Color = GlassPrimaryAccentDark
    val NeonAcidGreenBright: Color = GlassSecondaryAccentDark
    val NeonAcidGreenGlow: Color = GlassRedAmbientGlowDark

    val NeonMagenta: Color = GlassSecondaryAccentDark
    val NeonMagentaBright: Color = GlassSecondaryAccentDark
    val NeonMagentaGlow: Color = GlassRedAmbientGlowDark

    val NeonAmber: Color = GlassSecondaryAccentDark
    val NeonAmberGlow: Color = GlassRedAmbientGlowDark

    val TextHeadings: Color = GlassPrimaryTextDark
    val TextPrimary: Color = GlassPrimaryTextDark
    val TextBody: Color = GlassSecondaryTextDark
    val TextSecondary: Color = GlassSecondaryTextDark
    val TextMuted: Color = GlassMutedTextDark
    val TextDisabled: Color = GlassDisabledTextDark

    val PhosphorGreen: Color = GlassPrimaryAccentDark
}

val NeonGlitchTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = 1.5.sp,
        color = Color.Unspecified
    ),
    displayMedium = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = 1.2.sp,
        color = Color.Unspecified
    ),
    displaySmall = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 1.sp,
        color = Color.Unspecified
    ),
    headlineLarge = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.8.sp,
        color = Color.Unspecified
    ),
    headlineMedium = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.6.sp,
        color = Color.Unspecified
    ),
    headlineSmall = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.5.sp,
        color = Color.Unspecified
    ),
    titleLarge = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.5.sp,
        color = Color.Unspecified
    ),
    titleMedium = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.4.sp,
        color = Color.Unspecified
    ),
    titleSmall = TextStyle(
        fontFamily = OrbitronFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.3.sp,
        color = Color.Unspecified
    ),
    bodyLarge = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.3.sp,
        color = Color.Unspecified
    ),
    bodyMedium = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        letterSpacing = 0.2.sp,
        color = Color.Unspecified
    ),
    bodySmall = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp,
        color = Color.Unspecified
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
        color = Color.Unspecified
    ),
    labelSmall = TextStyle(
        fontFamily = ShareTechMonoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 9.sp,
        lineHeight = 12.sp,
        letterSpacing = 0.5.sp,
        color = Color.Unspecified
    )
)

/**
 * Draws animated scanlines across any Composable.
 */
fun Modifier.neonGlitchScanlines(
    intensity: Float = 0.08f,
    lineSpacing: Float = 6f
): Modifier = this.then(
    Modifier.drawWithCache {
        val scanlineColor = Color.Black.copy(alpha = intensity.coerceIn(0.02f, 0.25f))

        onDrawWithContent {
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
    color: Color? = null,
    borderWidth: Dp = 1.5.dp,
    shape: Shape = RoundedCornerShape(6.dp)
): Modifier = composed {
    val borderColor = color ?: LocalGlassColors.current.borderHighlight
    this
        .border(borderWidth, borderColor, shape)
        .drawBehind {
            drawRoundRect(
                color = borderColor.copy(alpha = 0.25f),
                size = Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()),
                topLeft = Offset(-2.dp.toPx(), -2.dp.toPx()),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(8.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )
        }
}

/**
 * Adds chromatic glitch shift on interaction.
 */
fun Modifier.glitchChromaticShift(
    isGlitching: Boolean = false,
    offsetAmount: Float = 3f
): Modifier = composed {
    val glass = LocalGlassColors.current
    if (isGlitching) {
        Modifier.drawBehind {
            drawRect(
                color = glass.secondaryAccent.copy(alpha = 0.18f),
                topLeft = Offset(-offsetAmount, 0f),
                size = size
            )
            drawRect(
                color = glass.primaryAccent.copy(alpha = 0.18f),
                topLeft = Offset(offsetAmount, 0f),
                size = size
            )
        }
    } else {
        Modifier
    }
}

/**
 * Terminal container with dark void/porcelain background, scanline overlay, and corner brackets.
 */
@Composable
fun NeonGlitchScanlineBox(
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    showBrackets: Boolean = true,
    showScanlines: Boolean = false,
    scanlineIntensity: Float = 0.12f,
    content: @Composable BoxScope.() -> Unit
) {
    val glass = LocalGlassColors.current
    val actualBorder = borderColor ?: glass.border

    Box(
        modifier = modifier
            .background(glass.surface, RoundedCornerShape(8.dp))
            .border(1.dp, actualBorder.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
            .then(if (showScanlines && glass.isDark) Modifier.neonGlitchScanlines(intensity = scanlineIntensity) else Modifier)
            .then(
                if (showBrackets) {
                    Modifier.drawBehind {
                        val bracketLen = 14.dp.toPx()
                        val strokeW = 2.dp.toPx()
                        val color = actualBorder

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

@Composable
fun NeonGlitchButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color? = null,
    enabled: Boolean = true,
    testTag: String? = null
) {
    val glass = LocalGlassColors.current
    val actualColor = color ?: glass.primaryAccent
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(enabled = enabled, interactionSource = interactionSource, indication = null, onClick = onClick)
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        color = if (enabled) actualColor.copy(alpha = if (glass.isDark) 0.18f else 0.12f) else glass.surface.copy(alpha = 0.35f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(
            1.5.dp,
            if (enabled) actualColor else glass.border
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
                    color = if (enabled) actualColor else glass.textDisabled,
                    letterSpacing = 1.5.sp
                )
            )
        }
    }
}

@Composable
fun NeonGlitchBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
    showPulsingDot: Boolean = true
) {
    val glass = LocalGlassColors.current
    val actualColor = color ?: glass.secondaryAccent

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
        color = glass.surface,
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, actualColor.copy(alpha = 0.6f))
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
                        .background(actualColor.copy(alpha = alpha))
                )
            }
            Text(
                text = text.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = ShareTechMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = actualColor,
                    letterSpacing = 1.sp,
                    fontSize = 10.sp
                )
            )
        }
    }
}

@Composable
fun NeonGlitchWaveform(
    coherence: Float,
    modifier: Modifier = Modifier,
    waveColor: Color? = null
) {
    val glass = LocalGlassColors.current
    val actualWaveColor = waveColor ?: glass.secondaryAccent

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
            .background(glass.surface)
            .border(1.dp, actualWaveColor.copy(alpha = 0.3f), RoundedCornerShape(4.dp))
    ) {
        val midY = size.height / 2f
        val points = 60
        val stepX = size.width / points.toFloat()

        drawLine(
            color = actualWaveColor.copy(alpha = 0.15f),
            start = Offset(0f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1f
        )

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
            color = actualWaveColor,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}
