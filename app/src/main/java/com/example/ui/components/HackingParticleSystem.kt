package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.ui.theme.NeonGlitchColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * ============================================================================
 * HIGH-PERFORMANCE CYBERNETIC PARTICLE SYSTEM FOR HACKING TERMINAL
 *
 * Implements real-time zero-allocation physics particle rendering for:
 * 1. Ambient matrix data motes floating across the cipher grid.
 * 2. High-energy spark bursts on conduit tile rotation.
 * 3. Radiant 360° shockwave particle bursts on data stream alignment.
 * 4. Ascending cyber victory celebration fountain on decryption unlock.
 * ============================================================================
 */

class HackingParticle(
    var active: Boolean = false,
    var x: Float = 0f,
    var y: Float = 0f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var color: Color = Color.Cyan,
    var baseRadius: Float = 3f,
    var currentRadius: Float = 3f,
    var alpha: Float = 1f,
    var life: Float = 1f,
    var maxLife: Float = 1f,
    var drag: Float = 0.94f,
    var isAmbient: Boolean = false
)

class HackingParticleEngine(
    private val maxParticles: Int = 160
) {
    private val pool = Array(maxParticles) { HackingParticle() }
    private val random = Random(System.currentTimeMillis())

    private var viewportWidth = 1000f
    private var viewportHeight = 1000f

    init {
        // Initialize ambient cyber data motes
        for (i in 0 until 35) {
            val p = pool[i]
            resetAmbient(p, initialSpread = true)
        }
    }

    fun setDimensions(width: Float, height: Float) {
        if (width > 0f) viewportWidth = width
        if (height > 0f) viewportHeight = height
    }

    private fun resetAmbient(p: HackingParticle, initialSpread: Boolean = false) {
        p.active = true
        p.isAmbient = true
        p.x = if (initialSpread) random.nextFloat() * viewportWidth else random.nextFloat() * viewportWidth
        p.y = if (initialSpread) random.nextFloat() * viewportHeight else viewportHeight + 10f
        p.vx = (random.nextFloat() - 0.5f) * 18f
        p.vy = -random.nextFloat() * 35f - 15f
        p.color = when (random.nextInt(3)) {
            0 -> NeonGlitchColors.ElectricCyan.copy(alpha = 0.6f)
            1 -> NeonGlitchColors.NeonAcidGreen.copy(alpha = 0.5f)
            else -> NeonGlitchColors.NeonMagenta.copy(alpha = 0.5f)
        }
        p.baseRadius = 1.5f + random.nextFloat() * 2.2f
        p.currentRadius = p.baseRadius
        p.maxLife = 5f + random.nextFloat() * 4f
        p.life = if (initialSpread) random.nextFloat() * p.maxLife else p.maxLife
        p.alpha = 0.35f + random.nextFloat() * 0.35f
        p.drag = 1.0f
    }

    /**
     * Conduit rotation tactile spark burst
     */
    fun emitConduitSparks(originX: Float, originY: Float, tintColor: Color = NeonGlitchColors.ElectricCyan) {
        val count = 14
        var spawned = 0
        for (p in pool) {
            if (!p.active || p.isAmbient) {
                p.active = true
                p.isAmbient = false
                p.x = originX
                p.y = originY
                val angle = random.nextFloat() * (2f * PI.toFloat())
                val speed = 80f + random.nextFloat() * 220f
                p.vx = cos(angle) * speed
                p.vy = sin(angle) * speed
                p.color = if (random.nextBoolean()) tintColor else Color.White
                p.baseRadius = 2.5f + random.nextFloat() * 2.5f
                p.currentRadius = p.baseRadius
                p.maxLife = 0.45f + random.nextFloat() * 0.35f
                p.life = p.maxLife
                p.alpha = 1.0f
                p.drag = 0.91f
                spawned++
                if (spawned >= count) break
            }
        }
    }

    /**
     * Radial shockwave burst upon stream alignment
     */
    fun emitStreamAlignmentShockwave(centerX: Float, centerY: Float, streamColor: Color) {
        val count = 48
        var spawned = 0
        for (i in 0 until count) {
            val p = pool.firstOrNull { !it.active } ?: pool.firstOrNull { it.isAmbient } ?: break
            p.active = true
            p.isAmbient = false
            p.x = centerX
            p.y = centerY
            val angle = (i.toFloat() / count.toFloat()) * (2f * PI.toFloat()) + (random.nextFloat() * 0.15f)
            val speed = 140f + random.nextFloat() * 320f
            p.vx = cos(angle) * speed
            p.vy = sin(angle) * speed
            p.color = when {
                i % 3 == 0 -> Color.White
                i % 2 == 0 -> streamColor
                else -> NeonGlitchColors.ElectricCyanBright
            }
            p.baseRadius = 3f + random.nextFloat() * 3f
            p.currentRadius = p.baseRadius
            p.maxLife = 0.85f + random.nextFloat() * 0.45f
            p.life = p.maxLife
            p.alpha = 1.0f
            p.drag = 0.93f
            spawned++
        }
    }

    /**
     * Continuous victory celebration fountain
     */
    fun emitVictoryFountain() {
        for (i in 0 until 6) {
            val p = pool.firstOrNull { !it.active } ?: pool.firstOrNull { it.isAmbient } ?: break
            p.active = true
            p.isAmbient = false
            p.x = random.nextFloat() * viewportWidth
            p.y = viewportHeight + 10f
            p.vx = (random.nextFloat() - 0.5f) * 60f
            p.vy = -180f - random.nextFloat() * 240f
            p.color = when (random.nextInt(3)) {
                0 -> NeonGlitchColors.NeonAcidGreen
                1 -> NeonGlitchColors.ElectricCyanBright
                else -> Color.White
            }
            p.baseRadius = 2.5f + random.nextFloat() * 3f
            p.currentRadius = p.baseRadius
            p.maxLife = 1.2f + random.nextFloat() * 0.8f
            p.life = p.maxLife
            p.alpha = 0.95f
            p.drag = 0.97f
        }
    }

    fun update(dt: Float) {
        val safeDt = dt.coerceIn(0.001f, 0.05f)
        for (p in pool) {
            if (!p.active) continue

            p.life -= safeDt
            if (p.life <= 0f) {
                if (p.isAmbient) {
                    resetAmbient(p)
                } else {
                    p.active = false
                }
                continue
            }

            p.x += p.vx * safeDt
            p.y += p.vy * safeDt
            p.vx *= p.drag
            p.vy *= p.drag

            val progress = p.life / p.maxLife
            p.alpha = if (p.isAmbient) {
                (sin(progress * PI.toFloat()) * 0.6f).coerceIn(0f, 0.8f)
            } else {
                (progress * 1.1f).coerceIn(0f, 1f)
            }
            p.currentRadius = p.baseRadius * (0.4f + progress * 0.6f)

            if (p.isAmbient && (p.y < -20f || p.x < -20f || p.x > viewportWidth + 20f)) {
                resetAmbient(p)
            }
        }
    }

    fun draw(drawScope: DrawScope) {
        for (p in pool) {
            if (!p.active || p.alpha <= 0.01f) continue
            val center = Offset(p.x, p.y)

            // Outer soft glow
            drawScope.drawCircle(
                color = p.color.copy(alpha = p.alpha * 0.35f),
                radius = p.currentRadius * 2.2f,
                center = center
            )
            // Crisp core
            drawScope.drawCircle(
                color = p.color.copy(alpha = p.alpha),
                radius = p.currentRadius,
                center = center
            )
        }
    }
}

/**
 * Compose canvas overlay rendering HackingParticleEngine at 60 FPS
 */
@Composable
fun HackingParticleOverlay(
    engine: HackingParticleEngine,
    modifier: Modifier = Modifier
) {
    var frameTime by remember { mutableLongStateOf(0L) }

    LaunchedEffect(engine) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { now ->
                if (lastNanos > 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                    engine.update(dt)
                    frameTime = now
                }
                lastNanos = now
            }
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        @Suppress("UNUSED_VARIABLE")
        val tick = frameTime
        engine.setDimensions(size.width, size.height)
        engine.draw(this)
    }
}
