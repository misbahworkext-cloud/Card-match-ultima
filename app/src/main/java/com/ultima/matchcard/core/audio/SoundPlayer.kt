package com.ultima.matchcard.core.audio

import android.content.Context
import android.media.AudioManager
import android.media.ToneGenerator
import com.ultima.matchcard.core.data.settings.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Sound effects built with Android's built-in ToneGenerator, so the game
 * ships with working audio and zero bundled audio files. The effects
 * volume from Settings scales the loudness; sliding it to 0 mutes SFX.
 */
enum class SoundEvent(val tone: Int, val durationMs: Int) {
    FLIP(ToneGenerator.TONE_PROP_BEEP, 80),
    MATCH(ToneGenerator.TONE_PROP_ACK, 150),
    MISMATCH(ToneGenerator.TONE_PROP_NACK, 180),
    COIN(ToneGenerator.TONE_CDMA_CONFIRM, 150),
    POWERUP(ToneGenerator.TONE_CDMA_ALERT_NETWORK_LITE, 200),
    ACHIEVEMENT(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 300),
    VICTORY(ToneGenerator.TONE_SUP_CONFIRM, 300),
    BUTTON(ToneGenerator.TONE_PROP_BEEP2, 60)
}

class SoundPlayer(context: Context, settings: SettingsRepository) {

    private var generator: ToneGenerator? = null
    private var generatedAtVolume = -1

    @Volatile
    private var volumePercent = 100

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    init {
        scope.launch {
            settings.settings.collect { volumePercent = (it.soundEffectsVolume * 100).toInt() }
        }
    }

    fun play(event: SoundEvent) {
        runCatching {
            if (volumePercent <= 0) return
            if (generator == null || generatedAtVolume != volumePercent) {
                generator?.release()
                generator = ToneGenerator(AudioManager.STREAM_MUSIC, volumePercent)
                generatedAtVolume = volumePercent
            }
            generator?.startTone(event.tone, event.durationMs)
        }
    }

    fun release() {
        runCatching { generator?.release() }
        generator = null
    }
}
