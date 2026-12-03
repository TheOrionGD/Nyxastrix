package com.example.ui.components.space

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.provider.Settings
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import com.example.ui.theme.LocalGlassColors
import kotlinx.coroutines.isActive

/**
 * Checks system-level accessibility settings for Reduced Motion / disabled animations.
 */
fun isReducedMotionEnabled(context: Context): Boolean {
    return try {
        val durationScale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1.0f
        )
        val transitionScale = Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.TRANSITION_ANIMATION_SCALE,
            1.0f
        )
        durationScale == 0f || transitionScale == 0f
    } catch (_: Exception) {
        false
    }
}

/**
 * Interactive 3D Space Particle Background.
 * Renders an infinite 3D starfield with multiple depth layers, perspective projection,
 * device sensor / organic camera drift parallax, and touch-activated spatial ripples.
 *
 * Adheres strictly to the Charcoal Crimson & Porcelain Crimson visual system:
 * - White particles in dark mode (#FFFFFF, #F5F5F5)
 * - Subtle crimson particles in light mode (#B91D35, #D9A0A7)
 * - Multi-depth particle layers and constellation lines
 * Runs at 60 FPS using hardware-accelerated Compose Canvas and zero-allocation updates.
 */
@Composable
fun SpaceParticleBackground(
    modifier: Modifier = Modifier,
    particleCount: Int = 180,
    enableSensors: Boolean = true,
    enableTouchRipples: Boolean = true,
    reducedMotion: Boolean = run {
        val ctx = LocalContext.current
        remember(ctx) { isReducedMotionEnabled(ctx) }
    }
) {
    val context = LocalContext.current
    val density = LocalDensity.current.density
    val glass = LocalGlassColors.current

    // Pre-allocated particle engine
    val engine = remember(particleCount) {
        SpaceParticleEngine(particleCount = particleCount)
    }

    // Observe lifecycle so animations and sensors pause completely when the app is backgrounded
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var isAppResumed by remember { mutableStateOf(true) }

    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            isAppResumed = event.targetState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    // Sensor-based parallax tracking (disabled during reduced motion or when app is not resumed)
    DisposableEffect(enableSensors, reducedMotion, isAppResumed) {
        if (!enableSensors || reducedMotion || !isAppResumed) return@DisposableEffect onDispose {}

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return
                if (event.sensor.type == Sensor.TYPE_ROTATION_VECTOR && event.values.size >= 3) {
                    val tiltX = -event.values[1].coerceIn(-0.6f, 0.6f)
                    val tiltY = event.values[0].coerceIn(-0.6f, 0.6f)
                    engine.setSensorOffsets(tiltX, tiltY)
                } else if (event.sensor.type == Sensor.TYPE_ACCELEROMETER && event.values.size >= 2) {
                    val tiltX = -(event.values[0] / 9.8f).coerceIn(-0.6f, 0.6f)
                    val tiltY = (event.values[1] / 9.8f - 0.5f).coerceIn(-0.6f, 0.6f)
                    engine.setSensorOffsets(tiltX, tiltY)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (sensorManager != null && sensor != null) {
            sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    // 60 FPS animation frame tick loop (pauses when backgrounded or reducedMotion)
    var frameTick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(reducedMotion, isAppResumed) {
        if (!isAppResumed) return@LaunchedEffect
        var lastNanos = 0L
        while (isActive) {
            withFrameNanos { now ->
                if (lastNanos > 0L) {
                    val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                    engine.update(dt, reducedMotion = reducedMotion)
                    frameTick = now
                }
                lastNanos = now
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (enableTouchRipples) {
                    Modifier.pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(pass = PointerEventPass.Initial)
                                val change = event.changes.firstOrNull()
                                if (change != null) {
                                    if (change.pressed) {
                                        if (!engine.isTouching) {
                                            engine.onTouchDown(change.position.x, change.position.y)
                                        } else {
                                            engine.onTouchMove(change.position.x, change.position.y)
                                        }
                                    } else if (engine.isTouching) {
                                        engine.onTouchUp()
                                    }
                                }
                            }
                        }
                    }
                } else Modifier
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            @Suppress("UNUSED_VARIABLE")
            val tick = frameTick

            engine.updateDimensions(size.width, size.height, density)

            // Dynamic ambient background gradient
            if (glass.isDark) {
                // Dark theme: Dark Maroon (#3B0A16) into Charcoal (#242424)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glass.borderMaroon.copy(alpha = 0.45f),
                            glass.background
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.45f),
                        radius = (size.width + size.height) * 0.45f
                    )
                )
            } else {
                // Light theme: Subtle crimson glow into porcelain (#FAF8F8)
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            glass.primaryAccent.copy(alpha = 0.07f),
                            glass.background
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.40f),
                        radius = (size.width + size.height) * 0.50f
                    )
                )
            }

            // Render all 4 3D particle depth layers with theme-aware colors
            engine.draw(
                drawScope = this,
                isDark = glass.isDark,
                particleColor = glass.particleColor,
                secondaryParticleColor = glass.secondaryParticleColor,
                primaryAccent = glass.primaryAccent
            )

            // Subtle tactical corner vignette
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.Transparent,
                        glass.background.copy(alpha = if (glass.isDark) 0.45f else 0.15f)
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                    radius = (size.width + size.height) * 0.48f
                )
            )
        }
    }
}
