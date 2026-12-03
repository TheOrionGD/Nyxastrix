package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.LinearGradient
import android.graphics.RadialGradient
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.testTag
import kotlin.math.sin

/**
 * ============================================================================
 * CRT MONITOR SHADER POST-PROCESSING OVERLAY
 *
 * Implements a scanline-heavy CRT monitor overlay for the entire UI using a
 * custom Canvas shader to enhance the cyberpunk aesthetic.
 *
 * Features:
 * - AGSL RuntimeShader on API 33+ (Android 13+) with barrel curvature,
 *   subpixel scanlines, phosphor hum, and rolling raster bar.
 * - Hardware-accelerated BitmapShader & RadialGradient fallback on API < 33
 *   and JVM Robolectric environments.
 * - Non-intrusive pointer pass-through allowing full interaction with
 *   underlying UI components.
 * - Configurable scanline density, intensity, and reduced-motion support.
 * ============================================================================
 */

private const val CRT_AGSL_SOURCE = """
    uniform float2 uResolution;
    uniform float uTime;
    uniform float uScanlineIntensity;
    uniform float uVignetteIntensity;
    uniform float uCurvature;
    uniform float uRollingBar;

    vec4 main(float2 fragCoord) {
        vec2 uv = fragCoord / uResolution;

        // Subtle CRT barrel curvature
        vec2 cc = uv - 0.5;
        float dist = dot(cc, cc);
        vec2 curvedUv = uv + cc * (dist * uCurvature);

        // Outside curved bounds check (subtle darkened frame edge)
        if (curvedUv.x < 0.0 || curvedUv.x > 1.0 || curvedUv.y < 0.0 || curvedUv.y > 1.0) {
            return vec4(0.03, 0.01, 0.06, 0.85);
        }

        // High-density scanline frequency
        float scanline = sin(curvedUv.y * uResolution.y * 1.6) * 0.5 + 0.5;
        scanline = pow(scanline, 1.4);

        // Vignette falloff
        vec2 vigCoords = curvedUv * (vec2(1.0) - curvedUv);
        float vignette = vigCoords.x * vigCoords.y * 15.0;
        vignette = clamp(pow(vignette, 0.30), 0.0, 1.0);

        // Subtle CRT darkness and vignette without rolling horizontal line
        float darkAlpha = (1.0 - scanline) * uScanlineIntensity + (1.0 - vignette) * uVignetteIntensity;
        darkAlpha = clamp(darkAlpha, 0.0, 0.65);

        return vec4(0.0, 0.0, 0.0, darkAlpha);
    }
"""

@Composable
fun CrtShaderOverlay(
    modifier: Modifier = Modifier,
    enabled: Boolean = false,
    intensity: Float = 0.55f,
    scanlineDensity: Float = 1.0f,
    reducedMotion: Boolean = false
) {
    if (!enabled) return

    val infiniteTransition = rememberInfiniteTransition(label = "crt_animation")

    // Subtle phosphor flicker
    val phosphorFlicker by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "crt_flicker"
    )

    // Cached native paint and shaders
    val nativePaint = remember {
        android.graphics.Paint().apply {
            isAntiAlias = false
            isDither = false
        }
    }

    // Cached AGSL shader instance for API 33+
    val agslShader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                RuntimeShader(CRT_AGSL_SOURCE)
            } catch (_: Throwable) {
                null
            }
        } else {
            null
        }
    }

    // Cached repeating scanline bitmap shader for universal fallback
    val fallbackScanlineShader = remember {
        createScanlineBitmapShader()
    }

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("crt_shader_overlay")
    ) {
        val width = size.width
        val height = size.height
        if (width <= 0f || height <= 0f) return@Canvas

        val effectiveIntensity = (intensity * phosphorFlicker).coerceIn(0.1f, 0.95f)

        if (agslShader != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                agslShader.setFloatUniform("uResolution", width, height)
                agslShader.setFloatUniform("uTime", 0f)
                agslShader.setFloatUniform("uScanlineIntensity", effectiveIntensity * 0.65f)
                agslShader.setFloatUniform("uVignetteIntensity", 0.45f)
                agslShader.setFloatUniform("uCurvature", if (reducedMotion) 0.02f else 0.05f)
                agslShader.setFloatUniform("uRollingBar", 0f)

                nativePaint.shader = agslShader
                drawIntoCanvas { canvas ->
                    canvas.nativeCanvas.drawRect(0f, 0f, width, height, nativePaint)
                }
                return@Canvas
            } catch (_: Throwable) {
                // Fallback to Universal Canvas Shader
            }
        }

        // ====================================================================
        // UNIVERSAL CANVAS SHADER IMPLEMENTATION
        // Compatible with all Android SDK levels and Robolectric JVM tests
        // ====================================================================

        // 1. Heavy Scanlines via tiled BitmapShader
        if (fallbackScanlineShader != null) {
            nativePaint.shader = fallbackScanlineShader
            nativePaint.alpha = (effectiveIntensity * 160).toInt().coerceIn(10, 240)
            drawIntoCanvas { canvas ->
                canvas.nativeCanvas.drawRect(0f, 0f, width, height, nativePaint)
            }
        }

        // 2. CRT Vignette & Rounded Edge Shadow
        val vignetteShader = RadialGradient(
            width / 2f, height / 2f,
            (width * 0.72f).coerceAtLeast(height * 0.55f),
            intArrayOf(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.argb(30, 8, 2, 16),
                android.graphics.Color.argb((effectiveIntensity * 170).toInt().coerceIn(20, 220), 4, 1, 10)
            ),
            floatArrayOf(0.45f, 0.85f, 1.0f),
            Shader.TileMode.CLAMP
        )
        nativePaint.shader = vignetteShader
        nativePaint.alpha = 255
        drawIntoCanvas { canvas ->
            canvas.nativeCanvas.drawRect(0f, 0f, width, height, nativePaint)
        }

        // 4. Subtle phosphor border gridlines
        val cornerGazeAlpha = (0.25f * effectiveIntensity).coerceIn(0.05f, 0.45f)
        drawLine(
            color = Color(0xFF00F0FF).copy(alpha = cornerGazeAlpha * 0.5f),
            start = Offset(0f, 0f),
            end = Offset(width, 0f),
            strokeWidth = 1.5f
        )
        drawLine(
            color = Color(0xFF00F0FF).copy(alpha = cornerGazeAlpha * 0.5f),
            start = Offset(0f, height),
            end = Offset(width, height),
            strokeWidth = 1.5f
        )
    }
}

/**
 * Creates a 1x4 pixel tiled bitmap shader producing high-frequency alternating
 * scanlines across the canvas.
 */
private fun createScanlineBitmapShader(): BitmapShader? {
    return try {
        val bitmap = Bitmap.createBitmap(1, 4, Bitmap.Config.ARGB_8888)
        bitmap.setPixel(0, 0, android.graphics.Color.argb(0, 0, 0, 0))
        bitmap.setPixel(0, 1, android.graphics.Color.argb(0, 0, 0, 0))
        bitmap.setPixel(0, 2, android.graphics.Color.argb(220, 4, 1, 8))
        bitmap.setPixel(0, 3, android.graphics.Color.argb(180, 2, 0, 5))
        BitmapShader(bitmap, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
    } catch (_: Throwable) {
        null
    }
}
