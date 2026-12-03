package com.example.engine

import android.media.AudioManager
import android.media.ToneGenerator

class AudioFeedbackManager {

    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 65)
        } catch (_: Exception) {
            // Audio hardware fallback
        }
    }

    fun playClick(sfxVolume: Float) {
        if (sfxVolume <= 0.05f) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 25)
        } catch (_: Exception) {}
    }

    fun playSuccess(sfxVolume: Float) {
        if (sfxVolume <= 0.05f) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 90)
        } catch (_: Exception) {}
    }

    fun playError(sfxVolume: Float) {
        if (sfxVolume <= 0.05f) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 120)
        } catch (_: Exception) {}
    }

    fun playLevelUp(sfxVolume: Float) {
        if (sfxVolume <= 0.05f) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_PBX_L, 160)
        } catch (_: Exception) {}
    }

    fun playTerminalKey(sfxVolume: Float) {
        if (sfxVolume <= 0.05f) return
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_PROMPT, 20)
        } catch (_: Exception) {}
    }

    fun release() {
        try {
            toneGenerator?.release()
            toneGenerator = null
        } catch (_: Exception) {}
    }
}
