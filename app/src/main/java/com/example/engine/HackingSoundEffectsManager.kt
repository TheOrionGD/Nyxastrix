package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * ============================================================================
 * RETRO-FUTURISTIC SYNTHESIZED SOUND EFFECTS MANAGER
 *
 * Provides real-time synthesized 16-bit PCM audio feedback tailored specifically
 * for the HackingTerminal:
 * 1. Conduit rotation clicks: Rotary ratchet tone with micro-pitch variance.
 * 2. Data stream alignment chime: Ascending dual-frequency harmonic tone.
 * 3. All streams synchronized victory chord: 4-tone cybernetic power resolve.
 * 4. Typewriter keystroke clicks: Tactile retro mechanical terminal chirps.
 * 5. Tension warning alerts: Low-frequency analog alert pulse.
 * 6. Lockout failure buzzer: Bitcrushed descending digital distortion.
 * ============================================================================
 */
class HackingSoundEffectsManager(
    private var volume: Float = 0.85f
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var fallbackToneGenerator: ToneGenerator? = null

    init {
        try {
            fallbackToneGenerator = ToneGenerator(
                AudioManager.STREAM_MUSIC,
                (volume * 100).toInt().coerceIn(1, 100)
            )
        } catch (_: Throwable) {
            // Hardware fallback
        }
    }

    /**
     * Tactile mechanical-digital conduit rotation sound.
     */
    fun playConduitRotate(cellX: Int = 0, cellY: Int = 0) {
        if (volume <= 0.05f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 28
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                val baseFreq = 1800.0 + ((cellX * 120 + cellY * 80) % 600)
                var phase = 0.0

                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    val freq = baseFreq - (progress * 700.0)
                    phase += 2 * PI * freq / sampleRate

                    val envelope = (1.0 - progress) * (1.0 - progress)
                    val wave = sin(phase) + 0.2 * sin(3 * phase)

                    val sampleValue = (wave * envelope * Short.MAX_VALUE * volume * 0.7)
                        .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    buffer[i] = sampleValue
                }
                playPcmBuffer(buffer, sampleRate)
            } catch (_: Throwable) {
                fallbackToneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 20)
            }
        }
    }

    /**
     * Resonant retro-futuristic chime triggered when an individual data stream aligns.
     */
    fun playStreamAligned(frequencyKhz: Float = 660f) {
        if (volume <= 0.05f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 280
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                val baseFreq = frequencyKhz.toDouble().coerceIn(380.0, 1600.0)
                val targetFreq = baseFreq * 1.5
                var phase = 0.0

                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    val currentFreq = baseFreq + (targetFreq - baseFreq) * (progress * progress)
                    phase += 2 * PI * currentFreq / sampleRate

                    val envelope = sin(progress * PI)
                    val harmonic = sin(phase) + 0.35 * sin(2 * phase) + 0.15 * sin(3 * phase)

                    val sampleValue = (harmonic * envelope * Short.MAX_VALUE * volume * 0.8)
                        .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    buffer[i] = sampleValue
                }
                playPcmBuffer(buffer, sampleRate)
            } catch (_: Throwable) {
                fallbackToneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 140)
            }
        }
    }

    /**
     * Triumphant 4-note ascending cyber chord when all data streams synchronize.
     */
    fun playVictoryBreachChime() {
        if (volume <= 0.05f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 380
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                val chord = doubleArrayOf(523.25, 659.25, 783.99, 1046.50) // C-E-G-C Cyber Arpeggio
                var phase = 0.0

                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    val step = (progress * chord.size).toInt().coerceIn(0, chord.size - 1)
                    val freq = chord[step]
                    phase += 2 * PI * freq / sampleRate

                    val envelope = (1.0 - progress * 0.5) * sin(progress * PI)
                    val wave = sin(phase) + 0.4 * sin(2 * phase)

                    val sampleValue = (wave * envelope * Short.MAX_VALUE * volume * 0.85)
                        .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    buffer[i] = sampleValue
                }
                playPcmBuffer(buffer, sampleRate)
            } catch (_: Throwable) {
                fallbackToneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 260)
            }
        }
    }

    /**
     * Subtle mechanical typewriter click for narrative text character streaming.
     */
    fun playTypewriterClick() {
        if (volume <= 0.05f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 12
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                val random = Random(System.nanoTime())
                val baseFreq = 2600.0 + random.nextInt(400)
                var phase = 0.0

                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    phase += 2 * PI * baseFreq / sampleRate
                    val noise = (random.nextDouble() * 2.0 - 1.0) * 0.25
                    val wave = (sin(phase) * 0.75 + noise) * (1.0 - progress)

                    val sampleValue = (wave * Short.MAX_VALUE * volume * 0.4)
                        .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    buffer[i] = sampleValue
                }
                playPcmBuffer(buffer, sampleRate)
            } catch (_: Throwable) {
                // Ignore typewriter click failures gracefully
            }
        }
    }

    /**
     * Tense oscillating synth alert pulse when puzzle time is in critical threshold.
     */
    fun playWarningTick(remainingSeconds: Int) {
        if (volume <= 0.05f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 60
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                val freq = if (remainingSeconds <= 3) 880.0 else 587.33
                var phase = 0.0

                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    phase += 2 * PI * freq / sampleRate
                    val envelope = sin(progress * PI)

                    val sampleValue = (sin(phase) * envelope * Short.MAX_VALUE * volume * 0.6)
                        .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    buffer[i] = sampleValue
                }
                playPcmBuffer(buffer, sampleRate)
            } catch (_: Throwable) {
                fallbackToneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 40)
            }
        }
    }

    /**
     * Bitcrushed descending digital glitch burst when time expires and lockout occurs.
     */
    fun playLockoutAlert() {
        if (volume <= 0.05f) return
        scope.launch {
            try {
                val sampleRate = 22050
                val durationMs = 180
                val numSamples = (sampleRate * durationMs) / 1000
                val buffer = ShortArray(numSamples)

                val random = Random(System.nanoTime())
                var phase = 0.0

                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples
                    val freq = 420.0 - (progress * 280.0) + (random.nextInt(80) - 40)
                    phase += 2 * PI * freq / sampleRate

                    val square = if (sin(phase) >= 0) 0.8 else -0.8
                    val noise = (random.nextDouble() * 2.0 - 1.0) * 0.35
                    val envelope = 1.0 - progress

                    val sampleValue = ((square + noise) * envelope * Short.MAX_VALUE * volume * 0.75)
                        .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    buffer[i] = sampleValue
                }
                playPcmBuffer(buffer, sampleRate)
            } catch (_: Throwable) {
                fallbackToneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 120)
            }
        }
    }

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

            val durationMs = (buffer.size * 1000L) / sampleRate
            Thread.sleep(durationMs + 10)
        } catch (_: Throwable) {
            // AudioTrack failure handled gracefully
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

    companion object {
        @Volatile
        private var instance: HackingSoundEffectsManager? = null

        fun getInstance(): HackingSoundEffectsManager {
            return instance ?: synchronized(this) {
                instance ?: HackingSoundEffectsManager().also { instance = it }
            }
        }
    }
}
