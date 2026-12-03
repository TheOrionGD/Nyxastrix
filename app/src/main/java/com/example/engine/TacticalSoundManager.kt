package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * ============================================================================
 * TACTICAL SOUND MANAGER
 *
 * Provides synth-heavy cyberpunk audio synthesis for tactical events:
 * 1. Glitch sound: Rapid frequency-modulated digital noise & bitcrushed burst.
 * 2. Alarm sound: Dual-tone oscillating synth klaxon for critical health.
 * 3. Tactical beep: Crisp cybernetic telemetry chirps for unit & grid maneuvers.
 * 4. Turn switch: Heavy cyber sub-bass resonant sweep.
 * 5. Damage shock: Low-frequency distortion pulse on health reduction.
 *
 * Generated in real-time via PCM AudioTrack synthesis with graceful fallback.
 * ============================================================================
 */
class TacticalSoundManager(
    private var volume: Float = 0.8f
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var fallbackToneGenerator: ToneGenerator? = null

    init {
        try {
            fallbackToneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, (volume * 100).toInt().coerceIn(1, 100))
        } catch (_: Throwable) {
            // Hardware fallback
        }
    }

    /**
     * Synthesizes and plays a synth glitch burst.
     * Ideal for health damage, data corruption, and neural feedback shocks.
     */
    fun playGlitchSound() {
        if (volume <= 0.05f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 90
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                var phase = 0.0
                val random = Random(System.nanoTime())

                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    // Glitchy modulating frequency jumping across registers
                    val freq = if (i % 200 < 100) 800.0 + random.nextInt(1200) else 220.0 + (progress * 600.0)
                    phase += 2 * PI * freq / sampleRate

                    // Square wave + white noise digital crackle
                    val square = if (sin(phase) >= 0) 1.0 else -1.0
                    val noise = (random.nextDouble() * 2.0 - 1.0) * 0.4
                    val envelope = 1.0 - progress // Linear fade-out

                    val sampleValue = ((square * 0.6 + noise) * envelope * Short.MAX_VALUE * volume * 0.7)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()

                    buffer[i] = sampleValue
                }

                playPcmBuffer(buffer, sampleRate)
            } catch (_: Throwable) {
                // Fallback to tone generator
                try {
                    fallbackToneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 80)
                } catch (_: Throwable) {}
            }
        }
    }

    /**
     * Synthesizes an oscillating synth alarm siren.
     * Triggered when player health is critically low or turn timeout is imminent.
     */
    fun playAlarmSound() {
        if (volume <= 0.05f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 240
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                var phase = 0.0
                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    // Alternating dual-frequency synth alarm (950Hz <-> 650Hz)
                    val freq = if ((progress * 6).toInt() % 2 == 0) 960.0 else 640.0
                    phase += 2 * PI * freq / sampleRate

                    // Sawtooth/square hybrid with cyber harmonics
                    val synthWave = (sin(phase) + 0.3 * sin(2 * phase) + 0.2 * sin(3 * phase)).coerceIn(-1.0, 1.0)
                    val sampleValue = (synthWave * Short.MAX_VALUE * volume * 0.75)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()

                    buffer[i] = sampleValue
                }

                playPcmBuffer(buffer, sampleRate)
            } catch (_: Throwable) {
                try {
                    fallbackToneGenerator?.startTone(ToneGenerator.TONE_CDMA_EMERGENCY_RINGBACK, 180)
                } catch (_: Throwable) {}
            }
        }
    }

    /**
     * Synthesizes a high-tech tactical synth chirp/beep.
     * Triggered on grid cell selection, unit move, and puzzle node pinging.
     */
    fun playTacticalBeep() {
        if (volume <= 0.05f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 45
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                var phase = 0.0
                val freq = 1760.0 // High cyber chime

                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    phase += 2 * PI * freq / sampleRate
                    val envelope = (1.0 - progress) * (1.0 - progress) // Exponential decay
                    val wave = sin(phase)

                    val sampleValue = (wave * envelope * Short.MAX_VALUE * volume * 0.6)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()

                    buffer[i] = sampleValue
                }

                playPcmBuffer(buffer, sampleRate)
            } catch (_: Throwable) {
                try {
                    fallbackToneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 30)
                } catch (_: Throwable) {}
            }
        }
    }

    /**
     * Synthesizes a heavy resonant cyber sub-bass sweep.
     * Triggered when turns switch between the player and environmental challenges.
     */
    fun playTurnSwitchSound(isEnvironmental: Boolean) {
        if (volume <= 0.05f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 180
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                var phase = 0.0
                // Environmental sweeps downward into ominous void (320Hz -> 80Hz)
                // Player turn sweeps upward into active neural feed (110Hz -> 280Hz)
                val startFreq = if (isEnvironmental) 320.0 else 110.0
                val endFreq = if (isEnvironmental) 80.0 else 280.0

                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    val currentFreq = startFreq + (endFreq - startFreq) * progress
                    phase += 2 * PI * currentFreq / sampleRate

                    val envelope = sin(progress * PI) // Arc fade-in and fade-out
                    val wave = sin(phase) + 0.35 * sin(2 * phase) // Warm cyber harmonics

                    val sampleValue = (wave * envelope * Short.MAX_VALUE * volume * 0.8)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()

                    buffer[i] = sampleValue
                }

                playPcmBuffer(buffer, sampleRate)
            } catch (_: Throwable) {
                try {
                    val tone = if (isEnvironmental) ToneGenerator.TONE_PROP_PROMPT else ToneGenerator.TONE_PROP_ACK
                    fallbackToneGenerator?.startTone(tone, 100)
                } catch (_: Throwable) {}
            }
        }
    }

    /**
     * Synthesizes a crunch impact distortion pulse.
     * Triggered when health or shield is reduced.
     */
    fun playHealthReductionSound(damage: Int) {
        if (volume <= 0.05f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = (70 + minOf(damage * 3, 100))
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                var phase = 0.0
                val random = Random(System.nanoTime())
                val baseFreq = 140.0 // Heavy low punch

                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    phase += 2 * PI * (baseFreq - (progress * 60.0)) / sampleRate

                    val envelope = 1.0 - progress
                    // Distorted square with crunch noise
                    val rawWave = if (sin(phase) >= 0) 0.8 else -0.8
                    val crunch = (random.nextDouble() * 2.0 - 1.0) * 0.3
                    val wave = (rawWave + crunch).coerceIn(-1.0, 1.0)

                    val sampleValue = (wave * envelope * Short.MAX_VALUE * volume * 0.85)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()

                    buffer[i] = sampleValue
                }

                playPcmBuffer(buffer, sampleRate)
            } catch (_: Throwable) {
                playGlitchSound()
            }
        }
    }

    /**
     * Synthesizes a crisp cybernetic conduit ratchet click.
     * Triggered on grid conduit rotation in the Hacking Terminal.
     */
    fun playConduitRotateSound() {
        if (volume <= 0.05f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 30
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                var phase = 0.0
                val freq = 2200.0

                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    phase += 2 * PI * (freq - (progress * 800.0)) / sampleRate
                    val envelope = (1.0 - progress) * (1.0 - progress)
                    val wave = sin(phase) + 0.25 * sin(3 * phase)

                    val sampleValue = (wave * envelope * Short.MAX_VALUE * volume * 0.7)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()

                    buffer[i] = sampleValue
                }

                playPcmBuffer(buffer, sampleRate)
            } catch (_: Throwable) {
                try {
                    fallbackToneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 20)
                } catch (_: Throwable) {}
            }
        }
    }

    /**
     * Synthesizes an ascending tri-tone cybernetic victory chime.
     * Triggered when stream alignment encryption is solved.
     */
    fun playVictorySound() {
        if (volume <= 0.05f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 320
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                var phase = 0.0
                val chordFreqs = doubleArrayOf(587.33, 739.99, 880.0, 1174.66) // D major cyber chord

                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    val stepIdx = ((progress * chordFreqs.size).toInt()).coerceIn(0, chordFreqs.size - 1)
                    val currentFreq = chordFreqs[stepIdx]

                    phase += 2 * PI * currentFreq / sampleRate
                    val envelope = (1.0 - progress * 0.6) * sin(progress * PI)
                    val wave = sin(phase) + 0.4 * sin(2 * phase)

                    val sampleValue = (wave * envelope * Short.MAX_VALUE * volume * 0.8)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()

                    buffer[i] = sampleValue
                }

                playPcmBuffer(buffer, sampleRate)
            } catch (_: Throwable) {
                try {
                    fallbackToneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 250)
                } catch (_: Throwable) {}
            }
        }
    }

    /**
     * Synthesizes an energetic rising dual-frequency neon harmonic chime.
     * Triggered when a single data stream in the Hacking Terminal is successfully aligned.
     */
    fun playStreamAlignedSound(frequencyKhz: Float = 660f) {
        if (volume <= 0.05f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 260
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                var phase = 0.0
                val baseFreq = frequencyKhz.toDouble().coerceIn(330.0, 1400.0)
                val targetFreq = baseFreq * 1.5

                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    val currentFreq = baseFreq + (targetFreq - baseFreq) * (progress * progress)
                    phase += 2 * PI * currentFreq / sampleRate

                    val envelope = sin(progress * PI)
                    val harmonic = sin(phase) + 0.3 * sin(2 * phase) + 0.15 * sin(3 * phase)

                    val sampleValue = (harmonic * envelope * Short.MAX_VALUE * volume * 0.75)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()

                    buffer[i] = sampleValue
                }

                playPcmBuffer(buffer, sampleRate)
            } catch (_: Throwable) {
                try {
                    fallbackToneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 120)
                } catch (_: Throwable) {}
            }
        }
    }

    /**
     * Low-level helper to write and stream PCM audio data to an AudioTrack.
     */
    private fun playPcmBuffer(buffer: ShortArray, sampleRate: Int) {
        var track: AudioTrack? = null
        try {
            val bufferSize = buffer.size * 2
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()

            // Release track after playback completes
            val durationMs = (buffer.size * 1000L) / sampleRate
            Thread.sleep(durationMs + 20)
        } catch (_: Throwable) {
            // AudioTrack failure, silently ignore
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {}
        }
    }

    fun setVolume(newVolume: Float) {
        volume = newVolume.coerceIn(0f, 1f)
    }

    fun release() {
        try {
            fallbackToneGenerator?.release()
            fallbackToneGenerator = null
        } catch (_: Throwable) {}
    }

    companion object {
        @Volatile
        private var instance: TacticalSoundManager? = null

        fun getInstance(): TacticalSoundManager {
            return instance ?: synchronized(this) {
                instance ?: TacticalSoundManager().also { instance = it }
            }
        }
    }
}
