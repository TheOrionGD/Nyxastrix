package com.example.ui.components.space

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.ParticleAcidGreen
import com.example.ui.theme.ParticleDistantGray
import com.example.ui.theme.ParticleElectricViolet
import com.example.ui.theme.ParticleExtremelyDistant
import com.example.ui.theme.ParticleSoftViolet
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

/**
 * 3D Space Depth Layer classification based on Z-depth coordinate.
 * Layer 1 — Deep Space:   z in [750, 1000] (Extremely distant, #3A3A42 & #70707A)
 * Layer 2 — Mid Space:    z in [450, 750]  (Midground, #8B5CF6 & #70707A, rare #B8F500)
 * Layer 3 — Near Space:   z in [150, 450]  (Near, #A78BFA & #8B5CF6, rare #B8F500)
 * Layer 4 — Foreground:   z in [20, 150]   (Foreground, #A78BFA, #8B5CF6, #B8F500)
 */
enum class SpaceDepthLayer {
    DEEP_SPACE,   // Layer 1
    MID_SPACE,    // Layer 2
    NEAR_SPACE,   // Layer 3
    FOREGROUND    // Layer 4
}

/**
 * Particle visual classifications adhering strictly to the non-blue Nyxastrix specification.
 */
enum class SpaceParticleType {
    MICRO_STAR,        // Tiny, ultra-distant pinpoint particle (Layer 1)
    STANDARD_STAR,     // Crisp circular star with luminous white focal core
    CROSS_STAR,        // Defined 4-point tactical diffraction spike starburst
    QUANTUM_NODE,      // High-tech ringed telemetry node with 4-point orbital ticks
    GREEN_ANOMALY,     // Concentric dual-ring neon green tactical anomaly
    SOFT_STAR,         // Glowing celestial body with multi-tier halo
    STREAK_PARTICLE    // High-speed streak with tapering motion tail
}

/**
 * Single 3D space particle state.
 * Mutable instance pooled for zero-allocation 60 FPS rendering.
 */
class SpaceParticle(
    var x: Float = 0f,
    var y: Float = 0f,
    var z: Float = 1000f,
    var speed: Float = 100f,
    var baseRadiusDp: Float = 1f,
    var type: SpaceParticleType = SpaceParticleType.STANDARD_STAR,
    var baseColor: Color = ParticleSoftViolet,
    var twinklePhase: Float = 0f,
    var twinkleSpeed: Float = 1f
) {
    var screenX: Float = 0f
    var screenY: Float = 0f
    var prevScreenX: Float = 0f
    var prevScreenY: Float = 0f
    var hasValidPrevPos: Boolean = false

    var currentRadiusPx: Float = 1f
    var currentAlpha: Float = 0.5f
    var layer: SpaceDepthLayer = SpaceDepthLayer.MID_SPACE

    // Touch repulsion impulse
    var impulseX: Float = 0f
    var impulseY: Float = 0f
}

/**
 * Spatial touch ripple wave propagating across 3D space.
 */
class TouchRipple {
    var active: Boolean = false
    var x: Float = 0f
    var y: Float = 0f
    var radius: Float = 0f
    var maxRadius: Float = 260f
    var alpha: Float = 0f
    var color: Color = ParticleSoftViolet
}

/**
 * High-performance 3D Space Particle Engine.
 *
 * Implements:
 * - 3D world coordinates (x, y, z) with perspective projection:
 *     screenX = centerX + (x / z) * perspective + cameraShiftX * parallax
 *     screenY = centerY + (y / z) * perspective + cameraShiftY * parallax
 * - 4 distinct depth layers:
 *     Layer 1 Deep Space:   #3A3A42, #70707A (tiny 0.5-1.0 dp, 5-20% opacity)
 *     Layer 2 Mid Space:    #8B5CF6, #70707A (small 1.0-1.8 dp, 15-35% opacity)
 *     Layer 3 Near Space:   #A78BFA, #8B5CF6 (1.8-3.0 dp, 25-55% opacity)
 *     Layer 4 Foreground:   #A78BFA, #8B5CF6, #B8F500 (2.5-4.5 dp, 35-70% opacity, streaks/glow)
 * - Zero allocations in per-frame update and draw loops for rock-solid 60 FPS.
 * - Full support for Reduced Motion accessibility settings.
 */
class SpaceParticleEngine(
    val particleCount: Int = 140
) {
    // 3D frustum bounds
    val zMin: Float = 20f
    val zMax: Float = 1000f
    var perspective: Float = 360f

    // Particles pre-allocated array (Zero per-frame garbage collection)
    val particles: Array<SpaceParticle> = Array(particleCount) { SpaceParticle() }

    // Screen dimensions
    var width: Float = 1080f
    var height: Float = 1920f
    var centerX: Float = 540f
    var centerY: Float = 960f
    var density: Float = 2.5f

    // Camera drift & parallax state
    var cameraShiftX: Float = 0f
    var cameraShiftY: Float = 0f
    private var targetCameraShiftX: Float = 0f
    private var targetCameraShiftY: Float = 0f
    private var driftTime: Float = 0f

    // Sensor tilt offsets
    private var sensorTiltX: Float = 0f
    private var sensorTiltY: Float = 0f

    // Touch interaction
    var isTouching: Boolean = false
    var touchX: Float = 0f
    var touchY: Float = 0f
    val ripples: Array<TouchRipple> = Array(3) { TouchRipple() }
    private var nextRippleIndex = 0

    private val random = Random(42)

    init {
        // Distribute particles across the 4 depth layers initially
        for (i in 0 until particleCount) {
            val initialZ = random.nextFloat() * (zMax - zMin) + zMin
            respawnParticle(particles[i], initialZ)
        }
    }

    fun updateDimensions(w: Float, h: Float, screenDensity: Float) {
        if (w <= 0f || h <= 0f) return
        width = w
        height = h
        centerX = w / 2f
        centerY = h / 2f
        density = screenDensity
        perspective = (w * 0.45f).coerceIn(260f, 620f)
    }

    fun setSensorOffsets(tiltX: Float, tiltY: Float) {
        sensorTiltX = tiltX
        sensorTiltY = tiltY
    }

    fun onTouchDown(x: Float, y: Float) {
        touchX = x
        touchY = y
        isTouching = true
        spawnRipple(x, y)
    }

    fun onTouchMove(x: Float, y: Float) {
        touchX = x
        touchY = y
    }

    fun onTouchUp() {
        isTouching = false
    }

    private fun spawnRipple(x: Float, y: Float) {
        val ripple = ripples[nextRippleIndex]
        nextRippleIndex = (nextRippleIndex + 1) % ripples.size
        ripple.active = true
        ripple.x = x
        ripple.y = y
        ripple.radius = 8f
        ripple.maxRadius = (width * 0.35f).coerceIn(160f, 320f)
        ripple.alpha = 0.45f
        ripple.color = if (random.nextFloat() < 0.20f) ParticleAcidGreen else ParticleSoftViolet
    }

    private fun respawnParticle(p: SpaceParticle, initialZ: Float = zMax) {
        p.z = initialZ
        // Perspective spread in world coordinates
        val spreadFactor = (p.z / perspective) * 1.4f
        val halfW = (width * 0.5f) * spreadFactor
        val halfH = (height * 0.5f) * spreadFactor

        p.x = (random.nextFloat() * 2f - 1f) * halfW
        p.y = (random.nextFloat() * 2f - 1f) * halfH
        p.hasValidPrevPos = false
        p.impulseX = 0f
        p.impulseY = 0f
        p.twinklePhase = random.nextFloat() * 2f * PI.toFloat()
        p.twinkleSpeed = random.nextFloat() * 1.4f + 0.6f

        // Assign depth layer and colors (#A78BFA, #8B5CF6, #B8F500, #70707A, #3A3A42)
        assignLayerAndType(p)
    }

    private fun assignLayerAndType(p: SpaceParticle) {
        // Classify into one of the 4 depth layers based on Z
        p.layer = when {
            p.z > 750f -> SpaceDepthLayer.DEEP_SPACE
            p.z > 450f -> SpaceDepthLayer.MID_SPACE
            p.z > 150f -> SpaceDepthLayer.NEAR_SPACE
            else -> SpaceDepthLayer.FOREGROUND
        }

        val roll = random.nextFloat()
        when (p.layer) {
            SpaceDepthLayer.DEEP_SPACE -> {
                // Layer 1: Deep Space — tiny pinpoint stars and distant dust
                p.type = SpaceParticleType.MICRO_STAR
                p.baseColor = if (roll < 0.60f) ParticleExtremelyDistant else ParticleDistantGray
                p.baseRadiusDp = random.nextFloat() * 0.5f + 0.5f // 0.5–1.0 dp
                p.speed = random.nextFloat() * 20f + 25f          // Slow drift
            }
            SpaceDepthLayer.MID_SPACE -> {
                // Layer 2: Mid Space — standard stars, telemetry quantum nodes, rare neon anomalies
                if (roll < 0.08f) {
                    p.type = SpaceParticleType.GREEN_ANOMALY
                    p.baseColor = ParticleAcidGreen
                    p.baseRadiusDp = 2.0f
                    p.speed = random.nextFloat() * 30f + 65f
                } else if (roll < 0.28f) {
                    p.type = SpaceParticleType.QUANTUM_NODE
                    p.baseColor = ParticleSoftViolet
                    p.baseRadiusDp = random.nextFloat() * 0.6f + 1.8f
                    p.speed = random.nextFloat() * 25f + 55f
                } else if (roll < 0.48f) {
                    p.type = SpaceParticleType.CROSS_STAR
                    p.baseColor = ParticleSoftViolet
                    p.baseRadiusDp = random.nextFloat() * 0.6f + 1.6f
                    p.speed = random.nextFloat() * 30f + 50f
                } else {
                    p.type = SpaceParticleType.STANDARD_STAR
                    p.baseColor = if (roll < 0.75f) ParticleElectricViolet else ParticleDistantGray
                    p.baseRadiusDp = random.nextFloat() * 0.5f + 1.1f
                    p.speed = random.nextFloat() * 25f + 45f
                }
            }
            SpaceDepthLayer.NEAR_SPACE -> {
                // Layer 3: Near Space — cross-stars with diffraction spikes, quantum nodes, soft stars
                if (roll < 0.12f) {
                    p.type = SpaceParticleType.GREEN_ANOMALY
                    p.baseColor = ParticleAcidGreen
                    p.baseRadiusDp = 2.8f
                    p.speed = random.nextFloat() * 35f + 90f
                } else if (roll < 0.40f) {
                    p.type = SpaceParticleType.CROSS_STAR
                    p.baseColor = ParticleSoftViolet
                    p.baseRadiusDp = random.nextFloat() * 0.8f + 2.2f
                    p.speed = random.nextFloat() * 35f + 85f
                } else if (roll < 0.70f) {
                    p.type = SpaceParticleType.QUANTUM_NODE
                    p.baseColor = ParticleSoftViolet
                    p.baseRadiusDp = random.nextFloat() * 0.8f + 2.4f
                    p.speed = random.nextFloat() * 30f + 80f
                } else {
                    p.type = SpaceParticleType.SOFT_STAR
                    p.baseColor = ParticleElectricViolet
                    p.baseRadiusDp = random.nextFloat() * 0.8f + 2.0f
                    p.speed = random.nextFloat() * 35f + 75f
                }
            }
            SpaceDepthLayer.FOREGROUND -> {
                // Layer 4: Foreground — prominent cross-stars, fast streaks, high-energy anomalies
                if (roll < 0.18f) {
                    p.type = SpaceParticleType.GREEN_ANOMALY
                    p.baseColor = ParticleAcidGreen
                    p.baseRadiusDp = random.nextFloat() * 1.5f + 3.2f
                    p.speed = random.nextFloat() * 40f + 115f
                } else if (roll < 0.50f) {
                    p.type = SpaceParticleType.STREAK_PARTICLE
                    p.baseColor = ParticleSoftViolet
                    p.baseRadiusDp = random.nextFloat() * 1.5f + 2.8f
                    p.speed = random.nextFloat() * 45f + 110f
                } else if (roll < 0.80f) {
                    p.type = SpaceParticleType.CROSS_STAR
                    p.baseColor = ParticleSoftViolet
                    p.baseRadiusDp = random.nextFloat() * 1.4f + 3.0f
                    p.speed = random.nextFloat() * 40f + 105f
                } else {
                    p.type = SpaceParticleType.QUANTUM_NODE
                    p.baseColor = ParticleSoftViolet
                    p.baseRadiusDp = random.nextFloat() * 1.4f + 3.0f
                    p.speed = random.nextFloat() * 35f + 95f
                }
            }
        }
    }

    /**
     * Advance simulation by delta time (dt in seconds).
     * Zero object allocation during execution.
     * When [reducedMotion] is true, disables forward warp movement and camera parallax drift.
     */
    fun update(dt: Float, reducedMotion: Boolean = false) {
        val clampedDt = dt.coerceIn(0.001f, 0.05f)

        if (reducedMotion) {
            // Calm, non-moving environment for users who require reduced motion
            cameraShiftX = 0f
            cameraShiftY = 0f

            // Update ripples if active
            for (i in 0 until ripples.size) {
                val ripple = ripples[i]
                if (ripple.active) {
                    ripple.radius += clampedDt * 180f
                    ripple.alpha -= clampedDt * 0.9f
                    if (ripple.alpha <= 0.01f || ripple.radius >= ripple.maxRadius) {
                        ripple.active = false
                    }
                }
            }

            // In reduced motion, particles stay at fixed z depth (no camera rush), no streaks, only gentle twinkle
            for (i in 0 until particleCount) {
                val p = particles[i]
                if (p.type == SpaceParticleType.STREAK_PARTICLE) {
                    p.type = SpaceParticleType.SOFT_STAR
                }
                p.hasValidPrevPos = false
                p.twinklePhase += p.twinkleSpeed * clampedDt * 0.4f

                // Projection without camera drift
                val scale = perspective / p.z
                p.screenX = centerX + p.x * scale
                p.screenY = centerY + p.y * scale

                // Depth ratio and sizing
                val depthRatio = (1f - ((p.z - zMin) / (zMax - zMin))).coerceIn(0f, 1f)
                val sizeDp = when (p.layer) {
                    SpaceDepthLayer.DEEP_SPACE -> 0.7f
                    SpaceDepthLayer.MID_SPACE -> 1.3f
                    SpaceDepthLayer.NEAR_SPACE -> 2.2f
                    SpaceDepthLayer.FOREGROUND -> 3.2f
                }
                p.currentRadiusPx = (sizeDp * density * 0.5f).coerceAtLeast(0.6f)

                val baseAlpha = when (p.layer) {
                    SpaceDepthLayer.DEEP_SPACE -> 0.12f
                    SpaceDepthLayer.MID_SPACE -> 0.25f
                    SpaceDepthLayer.NEAR_SPACE -> 0.40f
                    SpaceDepthLayer.FOREGROUND -> 0.55f
                }
                val twinkle = (sin(p.twinklePhase) * 0.06f)
                p.currentAlpha = (baseAlpha + twinkle).coerceIn(0.04f, 0.75f)
            }
            return
        }

        // Standard 3D Space Motion (60 FPS)
        driftTime += clampedDt

        // Organic camera drift using multi-frequency sinusoids
        val driftX = (sin(driftTime * 0.32f) * 26f + cos(driftTime * 0.16f) * 12f)
        val driftY = (cos(driftTime * 0.24f) * 18f + sin(driftTime * 0.11f) * 9f)

        targetCameraShiftX = driftX + sensorTiltX * 40f
        targetCameraShiftY = driftY + sensorTiltY * 40f

        val camLerp = (clampedDt * 4.5f).coerceAtMost(0.2f)
        cameraShiftX += (targetCameraShiftX - cameraShiftX) * camLerp
        cameraShiftY += (targetCameraShiftY - cameraShiftY) * camLerp

        // Update active ripples
        for (i in 0 until ripples.size) {
            val ripple = ripples[i]
            if (ripple.active) {
                ripple.radius += clampedDt * 260f
                ripple.alpha -= clampedDt * 0.75f
                if (ripple.alpha <= 0.01f || ripple.radius >= ripple.maxRadius) {
                    ripple.active = false
                }
            }
        }

        val touchDistLimit = 140f * density
        val touchForceMultiplier = 160f

        // Update each particle in pre-allocated array
        for (i in 0 until particleCount) {
            val p = particles[i]

            // Forward movement toward camera: z decreases
            p.z -= p.speed * clampedDt

            // Twinkle update
            p.twinklePhase += p.twinkleSpeed * clampedDt

            // Decay touch repulsion impulse
            p.x += p.impulseX * clampedDt
            p.y += p.impulseY * clampedDt
            p.impulseX *= 0.92f
            p.impulseY *= 0.92f

            // Respawn if passed near plane
            if (p.z <= zMin) {
                respawnParticle(p, zMax)
                continue
            }

            // Update layer as particle approaches camera
            p.layer = when {
                p.z > 750f -> SpaceDepthLayer.DEEP_SPACE
                p.z > 450f -> SpaceDepthLayer.MID_SPACE
                p.z > 150f -> SpaceDepthLayer.NEAR_SPACE
                else -> SpaceDepthLayer.FOREGROUND
            }

            if (p.layer == SpaceDepthLayer.FOREGROUND && p.type == SpaceParticleType.STANDARD_STAR) {
                p.type = SpaceParticleType.STREAK_PARTICLE
            }

            // Parallax factor: Foreground shifts noticeably, distant space barely moves
            val parallaxFactor = (1f - (p.z / zMax)).coerceIn(0.04f, 1f)
            val scale = perspective / p.z

            if (p.hasValidPrevPos) {
                p.prevScreenX = p.screenX
                p.prevScreenY = p.screenY
            }

            // 3D Perspective Projection
            p.screenX = centerX + p.x * scale + (cameraShiftX * parallaxFactor)
            p.screenY = centerY + p.y * scale + (cameraShiftY * parallaxFactor)

            if (!p.hasValidPrevPos) {
                p.prevScreenX = p.screenX
                p.prevScreenY = p.screenY
                p.hasValidPrevPos = true
            }

            // Screen boundary check
            val margin = 80f
            if (p.screenX < -margin || p.screenX > width + margin ||
                p.screenY < -margin || p.screenY > height + margin) {
                respawnParticle(p, zMax)
                continue
            }

            // Touch interaction repulsion
            if (isTouching) {
                val dx = p.screenX - touchX
                val dy = p.screenY - touchY
                val dist = sqrt(dx * dx + dy * dy)
                if (dist in 1f..touchDistLimit) {
                    val repelRatio = (1f - (dist / touchDistLimit))
                    val force = repelRatio * touchForceMultiplier
                    p.impulseX += (dx / dist) * force
                    p.impulseY += (dy / dist) * force
                }
            }

            // Depth calculation without object allocation
            val depthRatio = (1f - ((p.z - zMin) / (zMax - zMin))).coerceIn(0f, 1f)

            var layerMinSizeDp = 0.5f
            var layerMaxSizeDp = 1.0f
            var layerMinAlpha = 0.05f
            var layerMaxAlpha = 0.20f

            when (p.layer) {
                SpaceDepthLayer.DEEP_SPACE -> {
                    layerMinSizeDp = 0.5f; layerMaxSizeDp = 1.0f
                    layerMinAlpha = 0.05f; layerMaxAlpha = 0.20f
                }
                SpaceDepthLayer.MID_SPACE -> {
                    layerMinSizeDp = 1.0f; layerMaxSizeDp = 1.8f
                    layerMinAlpha = 0.15f; layerMaxAlpha = 0.35f
                }
                SpaceDepthLayer.NEAR_SPACE -> {
                    layerMinSizeDp = 1.8f; layerMaxSizeDp = 3.0f
                    layerMinAlpha = 0.25f; layerMaxAlpha = 0.55f
                }
                SpaceDepthLayer.FOREGROUND -> {
                    layerMinSizeDp = 2.5f; layerMaxSizeDp = 4.5f
                    layerMinAlpha = 0.35f; layerMaxAlpha = 0.70f
                }
            }

            val sizeDp = layerMinSizeDp + (layerMaxSizeDp - layerMinSizeDp) * depthRatio
            p.currentRadiusPx = (sizeDp * density * 0.5f).coerceAtLeast(0.6f)

            val twinkle = (sin(p.twinklePhase) * 0.12f)
            val baseAlpha = layerMinAlpha + (layerMaxAlpha - layerMinAlpha) * depthRatio
            p.currentAlpha = (baseAlpha + twinkle).coerceIn(0.04f, 0.85f)
        }
    }

    /**
     * Draw all 4 space depth layers and spatial ripples onto Compose DrawScope.
     * Uses active theme particle tokens:
     * - Dark mode: White particles (#FFFFFF, #F5F5F5) and fine white constellation lines
     * - Light mode: Crimson particles (#B91D35, #D9A0A7) and soft crimson constellation lines
     */
    fun draw(
        drawScope: DrawScope,
        isDark: Boolean = true,
        particleColor: Color = Color.White,
        secondaryParticleColor: Color = Color(0xFFF5F5F5),
        primaryAccent: Color = Color(0xFFFF3B45)
    ) {
        val accentColor = if (isDark) Color.White else primaryAccent
        val coreColor = if (isDark) Color.White else particleColor

        // 1. Spatial Touch Shockwave Ripples (Tactical Dual-Pulse Sonar Rings)
        for (i in 0 until ripples.size) {
            val ripple = ripples[i]
            if (ripple.active && ripple.alpha > 0.01f) {
                val rColor = if (isDark) primaryAccent else particleColor
                // Primary outer shockwave ring
                drawScope.drawCircle(
                    color = rColor.copy(alpha = ripple.alpha),
                    radius = ripple.radius,
                    center = Offset(ripple.x, ripple.y),
                    style = Stroke(width = 1.8f * density)
                )
                // Secondary inner harmonic echo ring
                if (ripple.radius > 16f) {
                    drawScope.drawCircle(
                        color = rColor.copy(alpha = ripple.alpha * 0.6f),
                        radius = ripple.radius * 0.72f,
                        center = Offset(ripple.x, ripple.y),
                        style = Stroke(width = 1.0f * density)
                    )
                }
                // 4 Cardinal Tactical Crosshair Ticks on the shockwave
                val tickLen = 6f * density
                val r = ripple.radius
                val cx = ripple.x
                val cy = ripple.y
                val tickColor = rColor.copy(alpha = ripple.alpha * 0.75f)
                val tickStroke = 1.4f * density

                // East & West
                drawScope.drawLine(tickColor, Offset(cx + r - tickLen * 0.5f, cy), Offset(cx + r + tickLen * 0.5f, cy), tickStroke)
                drawScope.drawLine(tickColor, Offset(cx - r - tickLen * 0.5f, cy), Offset(cx - r + tickLen * 0.5f, cy), tickStroke)
                // North & South
                drawScope.drawLine(tickColor, Offset(cx, cy - r - tickLen * 0.5f), Offset(cx, cy - r + tickLen * 0.5f), tickStroke)
                drawScope.drawLine(tickColor, Offset(cx, cy + r - tickLen * 0.5f), Offset(cx, cy + r + tickLen * 0.5f), tickStroke)
            }
        }

        // 2. Cybernetic Constellation Linking Lines & Defined Node Vertices
        val maxDistSq = (85f * density) * (85f * density)
        val maxConnections = 70
        var connectionsDrawn = 0
        for (i in 0 until particleCount) {
            val p1 = particles[i]
            if (p1.layer == SpaceDepthLayer.DEEP_SPACE || p1.currentAlpha < 0.22f) continue
            for (j in i + 1 until particleCount) {
                val p2 = particles[j]
                if (p2.layer == SpaceDepthLayer.DEEP_SPACE || p2.currentAlpha < 0.22f) continue
                val dx = p1.screenX - p2.screenX
                val dy = p1.screenY - p2.screenY
                val distSq = dx * dx + dy * dy
                if (distSq < maxDistSq) {
                    val distFraction = 1f - (distSq / maxDistSq)
                    val lineAlpha = (distFraction * (if (isDark) 0.32f else 0.22f) * p1.currentAlpha).coerceIn(0.02f, 0.40f)
                    
                    // High-tech vector constellation line
                    drawScope.drawLine(
                        color = (if (isDark) particleColor else secondaryParticleColor).copy(alpha = lineAlpha),
                        start = Offset(p1.screenX, p1.screenY),
                        end = Offset(p2.screenX, p2.screenY),
                        strokeWidth = (1.4f * density * distFraction).coerceAtLeast(0.7f)
                    )

                    // Draw defined micro-diamond pip at connection anchor
                    val pipSize = 1.8f * density * distFraction
                    if (pipSize > 1.2f) {
                        drawScope.drawCircle(
                            color = coreColor.copy(alpha = lineAlpha * 1.5f),
                            radius = pipSize,
                            center = Offset(p1.screenX, p1.screenY)
                        )
                    }

                    connectionsDrawn++
                    if (connectionsDrawn >= maxConnections) break
                }
            }
            if (connectionsDrawn >= maxConnections) break
        }

        // 3. Render High-Definition Defined Particles
        for (i in 0 until particleCount) {
            val p = particles[i]
            val center = Offset(p.screenX, p.screenY)
            val alpha = p.currentAlpha

            // Active theme particle body color
            val pColor = if (isDark) {
                p.baseColor
            } else {
                if (p.layer == SpaceDepthLayer.FOREGROUND || p.layer == SpaceDepthLayer.NEAR_SPACE) {
                    particleColor
                } else {
                    secondaryParticleColor
                }
            }

            when (p.type) {
                SpaceParticleType.MICRO_STAR -> {
                    // Crisp pinpoint dust star
                    drawScope.drawCircle(
                        color = pColor.copy(alpha = alpha),
                        radius = p.currentRadiusPx,
                        center = center
                    )
                }

                SpaceParticleType.STANDARD_STAR -> {
                    // Defined star with crisp colored body and luminous core
                    drawScope.drawCircle(
                        color = pColor.copy(alpha = alpha),
                        radius = p.currentRadiusPx,
                        center = center
                    )
                    drawScope.drawCircle(
                        color = coreColor.copy(alpha = alpha * 0.90f),
                        radius = p.currentRadiusPx * 0.45f,
                        center = center
                    )
                }

                SpaceParticleType.CROSS_STAR -> {
                    // Defined 4-Point Tactical Diffraction Starburst
                    val spikeLen = p.currentRadiusPx * 3.8f + (4f * density)
                    val spikeWidth = (1.1f * density).coerceAtLeast(0.8f)
                    val spikeColor = pColor.copy(alpha = alpha * 0.70f)
                    val spikeCoreColor = coreColor.copy(alpha = alpha * 0.90f)

                    // Horizontal & Vertical Diffraction Spikes
                    drawScope.drawLine(
                        color = spikeColor,
                        start = Offset(center.x - spikeLen, center.y),
                        end = Offset(center.x + spikeLen, center.y),
                        strokeWidth = spikeWidth
                    )
                    drawScope.drawLine(
                        color = spikeColor,
                        start = Offset(center.x, center.y - spikeLen),
                        end = Offset(center.x, center.y + spikeLen),
                        strokeWidth = spikeWidth
                    )
                    // Faint 45° diagonal micro-spikes for high-tech optical flare
                    val diagLen = spikeLen * 0.45f
                    drawScope.drawLine(
                        color = spikeColor.copy(alpha = alpha * 0.40f),
                        start = Offset(center.x - diagLen, center.y - diagLen),
                        end = Offset(center.x + diagLen, center.y + diagLen),
                        strokeWidth = spikeWidth * 0.7f
                    )
                    drawScope.drawLine(
                        color = spikeColor.copy(alpha = alpha * 0.40f),
                        start = Offset(center.x - diagLen, center.y + diagLen),
                        end = Offset(center.x + diagLen, center.y - diagLen),
                        strokeWidth = spikeWidth * 0.7f
                    )

                    // Outer Star Halo
                    drawScope.drawCircle(
                        color = pColor.copy(alpha = alpha * 0.28f),
                        radius = p.currentRadiusPx * 2.2f,
                        center = center
                    )
                    // Core Luminous Body
                    drawScope.drawCircle(
                        color = pColor.copy(alpha = alpha),
                        radius = p.currentRadiusPx,
                        center = center
                    )
                    // Core Hot Spot
                    drawScope.drawCircle(
                        color = spikeCoreColor,
                        radius = p.currentRadiusPx * 0.50f,
                        center = center
                    )
                }

                SpaceParticleType.QUANTUM_NODE -> {
                    // Tactical Sensor Ring with 4 Cardinal Orbital Ticks
                    val ringRadius = p.currentRadiusPx * 1.8f
                    val ringStroke = (1.2f * density).coerceAtLeast(0.9f)
                    val tickLen = 2.4f * density

                    // Outer concentric telemetry ring
                    drawScope.drawCircle(
                        color = pColor.copy(alpha = alpha * 0.75f),
                        radius = ringRadius,
                        center = center,
                        style = Stroke(width = ringStroke)
                    )

                    // 4 Cardinal Alignment Ticks on the telemetry ring
                    val tickColor = pColor.copy(alpha = alpha * 0.90f)
                    drawScope.drawLine(tickColor, Offset(center.x + ringRadius - tickLen * 0.5f, center.y), Offset(center.x + ringRadius + tickLen * 0.5f, center.y), ringStroke)
                    drawScope.drawLine(tickColor, Offset(center.x - ringRadius - tickLen * 0.5f, center.y), Offset(center.x - ringRadius + tickLen * 0.5f, center.y), ringStroke)
                    drawScope.drawLine(tickColor, Offset(center.x, center.y - ringRadius - tickLen * 0.5f), Offset(center.x, center.y - ringRadius + tickLen * 0.5f), ringStroke)
                    drawScope.drawLine(tickColor, Offset(center.x, center.y + ringRadius - tickLen * 0.5f), Offset(center.x, center.y + ringRadius + tickLen * 0.5f), ringStroke)

                    // Central high-contrast core pip
                    drawScope.drawCircle(
                        color = pColor.copy(alpha = alpha),
                        radius = p.currentRadiusPx * 0.85f,
                        center = center
                    )
                    drawScope.drawCircle(
                        color = coreColor.copy(alpha = alpha * 0.95f),
                        radius = p.currentRadiusPx * 0.40f,
                        center = center
                    )
                }

                SpaceParticleType.GREEN_ANOMALY -> {
                    // Concentric Dual-Ring Tactical Anomaly (Crimson in light mode, Red/Crimson in dark mode)
                    val anomalyColor = primaryAccent
                    drawScope.drawCircle(
                        color = anomalyColor.copy(alpha = alpha * 0.22f),
                        radius = p.currentRadiusPx * 3.0f,
                        center = center
                    )
                    drawScope.drawCircle(
                        color = anomalyColor.copy(alpha = alpha * 0.80f),
                        radius = p.currentRadiusPx * 1.6f,
                        center = center,
                        style = Stroke(width = 1.3f * density)
                    )
                    drawScope.drawCircle(
                        color = anomalyColor.copy(alpha = alpha),
                        radius = p.currentRadiusPx,
                        center = center
                    )
                    drawScope.drawCircle(
                        color = coreColor.copy(alpha = alpha * 0.95f),
                        radius = p.currentRadiusPx * 0.45f,
                        center = center
                    )
                }

                SpaceParticleType.SOFT_STAR -> {
                    // Multi-Tier Radiant Luminous Star
                    drawScope.drawCircle(
                        color = pColor.copy(alpha = alpha * 0.22f),
                        radius = p.currentRadiusPx * 2.5f,
                        center = center
                    )
                    drawScope.drawCircle(
                        color = pColor.copy(alpha = alpha),
                        radius = p.currentRadiusPx,
                        center = center
                    )
                    drawScope.drawCircle(
                        color = coreColor.copy(alpha = alpha * 0.90f),
                        radius = p.currentRadiusPx * 0.48f,
                        center = center
                    )
                }

                SpaceParticleType.STREAK_PARTICLE -> {
                    // High-Velocity Defined Laser Warp Streak
                    if (p.hasValidPrevPos) {
                        val dx = p.screenX - p.prevScreenX
                        val dy = p.screenY - p.prevScreenY
                        val streakLen = kotlin.math.sqrt(dx * dx + dy * dy)
                        if (streakLen > 1f) {
                            val tailX = p.screenX - (dx * 1.8f).coerceIn(-50f, 50f)
                            val tailY = p.screenY - (dy * 1.8f).coerceIn(-50f, 50f)
                            
                            drawScope.drawLine(
                                color = pColor.copy(alpha = alpha * 0.55f),
                                start = Offset(tailX, tailY),
                                end = center,
                                strokeWidth = p.currentRadiusPx * 1.0f
                            )
                        }
                    }
                    drawScope.drawCircle(
                        color = pColor.copy(alpha = alpha),
                        radius = p.currentRadiusPx,
                        center = center
                    )
                    drawScope.drawCircle(
                        color = coreColor.copy(alpha = alpha * 0.95f),
                        radius = p.currentRadiusPx * 0.45f,
                        center = center
                    )
                }
            }
        }
    }
}
