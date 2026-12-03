package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ColorCyberDanger
import com.example.ui.theme.ColorNeonCyan
import com.example.ui.theme.ColorPurpleBright
import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Data representation of an individual randomized horizontal glitch line.
 */
private data class GlitchLine(
    val yFraction: Float,
    val startXFraction: Float,
    val lengthFraction: Float,
    val heightPx: Float,
    val color: Color,
    val alpha: Float
)

/**
 * ============================================================================
 * GLITCH OVERLAY COMPOSABLE
 *
 * Draws semi-transparent, randomized horizontal lines over the screen when
 * the player health is low, reinforcing the cyberpunk aesthetic:
 * - Dynamic randomized horizontal scanlines and tear artifacts.
 * - Cyan / Magenta RGB chromatic aberration split strips.
 * - Flickering alpha intensity tied to low-health severity.
 * - Non-intrusive: does not block pointer events or UI interaction.
 * ============================================================================
 */
@Composable
fun GlitchOverlay(
    isLowHealth: Boolean,
    modifier: Modifier = Modifier,
    healthPercentage: Float = 0.25f
) {
    if (!isLowHealth) return

    // Calculate glitch intensity based on severity (lower health = more violent glitches)
    val severity = (1f - (healthPercentage.coerceIn(0f, 0.35f) / 0.35f)).coerceIn(0.2f, 1f)

    // Animated frame tick to regenerate randomized horizontal glitch lines every ~65ms
    var frameTick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(isLowHealth) {
        while (true) {
            delay(65L)
            frameTick++
        }
    }

    // Continuous breathing pulse for global scanline flicker
    val infiniteTransition = rememberInfiniteTransition(label = "glitch_flicker")
    val pulseJitter by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(
            animation = tween(180, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_jitter"
    )

    // Generate random horizontal glitch lines for the current frame
    val glitchLines = remember(frameTick, severity) {
        val random = Random(frameTick)
        val lineCount = (6 + (severity * 14).toInt())
        List(lineCount) {
            val y = random.nextFloat()
            val startX = if (random.nextBoolean()) 0f else random.nextFloat() * 0.4f
            val length = if (random.nextFloat() < 0.35f) 1.0f else 0.2f + random.nextFloat() * 0.8f
            val height = (1.5f + random.nextFloat() * (3.5f * severity))

            // Cyberpunk color palette: Cyan, Danger Red, Magenta, Dim Cyan
            val color = when (random.nextInt(4)) {
                0 -> ColorNeonCyan
                1 -> ColorCyberDanger
                2 -> ColorPurpleBright
                else -> ColorNeonCyan.copy(alpha = 0.5f)
            }

            val alpha = (0.15f + random.nextFloat() * 0.45f * severity)

            GlitchLine(
                yFraction = y,
                startXFraction = startX,
                lengthFraction = length,
                heightPx = height,
                color = color,
                alpha = alpha
            )
        }
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("glitch_overlay")
    ) {
        val width = size.width
        val height = size.height

        // 1. Draw randomized horizontal glitch lines
        for (line in glitchLines) {
            val yPos = line.yFraction * height
            val xStart = line.startXFraction * width
            val lineWidth = line.lengthFraction * width
            val adjustedAlpha = (line.alpha * pulseJitter).coerceIn(0.05f, 0.85f)

            // Draw primary glitch line
            drawRect(
                color = line.color.copy(alpha = adjustedAlpha),
                topLeft = Offset(xStart, yPos),
                size = Size(lineWidth, line.heightPx)
            )

            // Chromatic split ghost line for heightened cyberpunk glitch feel
            if (line.heightPx > 2.5f) {
                val chromaticColor = if (line.color == ColorNeonCyan) ColorCyberDanger else ColorNeonCyan
                drawRect(
                    color = chromaticColor.copy(alpha = adjustedAlpha * 0.6f),
                    topLeft = Offset(xStart + 3f, yPos + 1.5f),
                    size = Size(lineWidth, line.heightPx * 0.7f),
                    blendMode = BlendMode.Screen
                )
            }
        }

        // 2. Subtle horizontal static scanlines across the entire screen
        val scanlineSpacing = 6f
        var currentY = 0f
        val scanlineAlpha = (0.04f * severity * pulseJitter).coerceIn(0.01f, 0.12f)
        while (currentY < height) {
            drawLine(
                color = Color.Black.copy(alpha = scanlineAlpha),
                start = Offset(0f, currentY),
                end = Offset(width, currentY),
                strokeWidth = 1f
            )
            currentY += scanlineSpacing
        }

        // 3. Low-health danger vignette border pulse
        if (severity > 0.5f) {
            val vignetteAlpha = ((severity - 0.5f) * 0.25f * pulseJitter).coerceIn(0f, 0.35f)
            // Top and bottom danger warnings
            drawRect(
                color = ColorCyberDanger.copy(alpha = vignetteAlpha),
                topLeft = Offset(0f, 0f),
                size = Size(width, 4.dp.toPx())
            )
            drawRect(
                color = ColorCyberDanger.copy(alpha = vignetteAlpha),
                topLeft = Offset(0f, height - 4.dp.toPx()),
                size = Size(width, 4.dp.toPx())
            )
        }
    }
}
