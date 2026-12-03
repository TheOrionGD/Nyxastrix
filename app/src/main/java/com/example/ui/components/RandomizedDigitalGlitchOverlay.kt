package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.random.Random

/**
 * Data representation of a discrete digital glitch artifact.
 */
private data class GlitchArtifact(
    val xFraction: Float,
    val yFraction: Float,
    val widthFraction: Float,
    val heightPx: Float,
    val color: Color,
    val alpha: Float,
    val isPixelBlock: Boolean = false
)

/**
 * ============================================================================
 * RANDOMIZED DIGITAL GLITCH OVERLAY
 *
 * Implements a lightweight, non-interactive visual overlay that periodically
 * displays subtle digital glitch artifacts:
 * - Thin horizontal scan-line fragments in red (#E53945) and deep maroon (#390D18).
 * - Small pixel blocks and short displacement bands in charcoal (#242124) and coral (#FF5964).
 * - Triggered randomly every ~5–12 seconds, lasting for ~40–140 ms.
 * - Non-intrusive: never captures touch events, never shifts layout measurements.
 * - Pauses automatically when the application is backgrounded.
 * - Respects system reduced-motion and user preference toggle.
 * ============================================================================
 */
@Composable
fun RandomizedDigitalGlitchOverlay(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    reducedMotion: Boolean = false
) {
    if (!enabled || reducedMotion) return

    val lifecycleOwner = LocalLifecycleOwner.current
    var isAppActive by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isAppActive = when (event) {
                Lifecycle.Event.ON_RESUME -> true
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> false
                else -> isAppActive
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    var isGlitching by remember { mutableStateOf(false) }
    var currentArtifacts by remember { mutableStateOf<List<GlitchArtifact>>(emptyList()) }
    val glitchTransitionAlpha = remember { Animatable(0f) }

    // Ambient randomized glitch ticker loop
    LaunchedEffect(isAppActive, enabled, reducedMotion) {
        if (!isAppActive) return@LaunchedEffect

        val random = Random(System.currentTimeMillis())

        while (isActive) {
            // Wait random interval between 5 and 12 seconds
            val delaySeconds = random.nextDouble(5.0, 12.0)
            delay((delaySeconds * 1000).toLong())

            if (!isActive || !isAppActive) break

            // Generate 3 to 6 subtle localized artifacts
            val count = random.nextInt(3, 7)
            val artifacts = List(count) {
                val isBlock = random.nextFloat() < 0.35f
                val y = random.nextFloat()
                val x = random.nextFloat() * 0.7f

                val (w, h) = if (isBlock) {
                    Pair(random.nextFloat() * 0.08f + 0.02f, random.nextFloat() * 8f + 4f)
                } else {
                    Pair(random.nextFloat() * 0.5f + 0.15f, random.nextFloat() * 2.5f + 1f)
                }

                // Palette exclusively: Primary Red, Deep Maroon, Charcoal, Secondary Red
                val color = when (random.nextInt(4)) {
                    0 -> GlassPrimaryRed
                    1 -> GlassDeepMaroon
                    2 -> GlassSecondaryRed
                    else -> GlassCharcoalSurfaceDark
                }

                val alpha = random.nextFloat() * 0.30f + 0.12f // Restrained subtle opacity (12-42%)

                GlitchArtifact(
                    xFraction = x,
                    yFraction = y,
                    widthFraction = w,
                    heightPx = h,
                    color = color,
                    alpha = alpha,
                    isPixelBlock = isBlock
                )
            }

            currentArtifacts = artifacts
            isGlitching = true

            // Smooth subtle entry transition (25ms)
            glitchTransitionAlpha.snapTo(0f)
            glitchTransitionAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 28, easing = LinearEasing)
            )

            // Hold subtle artifact for 40 to 90 ms
            val durationMs = random.nextLong(40L, 90L)
            delay(durationMs)

            // Smooth exit transition (35ms)
            glitchTransitionAlpha.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 35, easing = FastOutLinearInEasing)
            )

            isGlitching = false
            currentArtifacts = emptyList()
        }
    }

    if (!isGlitching || currentArtifacts.isEmpty()) return

    val currentAlphaMultiplier = glitchTransitionAlpha.value

    Canvas(
        modifier = modifier.fillMaxSize()
    ) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        for (art in currentArtifacts) {
            val left = art.xFraction * canvasWidth
            val top = art.yFraction * canvasHeight
            val width = art.widthFraction * canvasWidth
            val height = art.heightPx
            val effectiveAlpha = (art.alpha * currentAlphaMultiplier).coerceIn(0f, 1f)

            drawRect(
                color = art.color.copy(alpha = effectiveAlpha),
                topLeft = Offset(left, top),
                size = Size(width, height)
            )

            // Optional 1px chromatic offset line for blocks
            if (art.isPixelBlock) {
                drawRect(
                    color = GlassPrimaryRed.copy(alpha = effectiveAlpha * 0.6f),
                    topLeft = Offset(left + 2f, top + 1f),
                    size = Size(width * 0.8f, 1f)
                )
            }
        }
    }
}
