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
import com.example.ui.theme.NyxBackground
import com.example.ui.theme.NyxSurface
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
 * Strictly adheres to the Nyxapse dark non-blue visual system.
 * Respects system and parameter-based Reduced Motion settings.
 * Runs efficiently at 60 FPS using hardware-accelerated Compose Canvas and zero-allocation updates.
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

    // Pre-allocated particle engine
    val engine = remember(particleCount) {
        SpaceParticleEngine(particleCount = particleCount)
    }

    // Sensor-based parallax tracking (disabled during reduced motion)
    DisposableEffect(enableSensors, reducedMotion) {
        if (!enableSensors || reducedMotion) return@DisposableEffect onDispose {}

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

    // 60 FPS animation frame tick loop
    var frameTick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(reducedMotion) {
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
                                // Intercept pointer in Initial pass without consuming events,
                                // allowing foreground UI buttons, lists, and sliders to respond unhindered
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
        val glass = LocalGlassColors.current
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subscribe to state to trigger recomposition on 60 FPS frame tick
            @Suppress("UNUSED_VARIABLE")
            val tick = frameTick

            // Update viewport metrics if changed
            engine.updateDimensions(size.width, size.height, density)

            // Tactical ambient background gradient adapted to theme (Dark Maroon #3B0A16 into Charcoal #242424)
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        glass.borderMaroon.copy(alpha = if (glass.isDark) 0.40f else 0.25f),
                        glass.background
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.45f),
                    radius = (size.width + size.height) * 0.45f
                )
            )

            // Render all 4 3D particle depth layers via Canvas
            engine.draw(this)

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
