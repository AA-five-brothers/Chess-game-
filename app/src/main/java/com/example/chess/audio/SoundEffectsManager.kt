package com.example.chess.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import com.example.chess.localization.AppLanguage
import com.example.ui.theme.SoundPack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundEffectsManager(private val context: Context) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var hapticsEnabled: Boolean = true

    @Volatile
    var soundPack: SoundPack = SoundPack.CLASSIC_WOOD

    @Volatile
    var sfxVolume: Float = 0.85f

    fun playMove() {
        if (soundEnabled) {
            when (soundPack) {
                SoundPack.CLASSIC_WOOD -> playWoodMoveSyncAsync(freqHz = 295.0, durationMs = 58, decay = 26.0, volume = 0.52)
                SoundPack.CRYSTAL_GLASS -> playTone(freqHz = 820.0, overtone = 0.35, durationMs = 70, decay = 18.0, volume = 0.38)
                SoundPack.ROYAL_FANFARE -> playTone(freqHz = 440.0, overtone = 0.25, durationMs = 62, decay = 18.0, volume = 0.45)
                SoundPack.MINIMAL_SOFT -> playTone(freqHz = 280.0, overtone = 0.1, durationMs = 42, decay = 30.0, volume = 0.30)
            }
        }
        vibrate(12L)
    }

    fun playCapture() {
        if (soundEnabled) {
            when (soundPack) {
                SoundPack.CLASSIC_WOOD -> playWoodMoveSyncAsync(freqHz = 185.0, durationMs = 90, decay = 19.0, volume = 0.72)
                SoundPack.CRYSTAL_GLASS -> playTone(freqHz = 980.0, overtone = 0.45, durationMs = 95, decay = 14.0, volume = 0.52)
                SoundPack.ROYAL_FANFARE -> playTone(freqHz = 250.0, overtone = 0.35, durationMs = 98, decay = 15.0, volume = 0.68)
                SoundPack.MINIMAL_SOFT -> playTone(freqHz = 200.0, overtone = 0.12, durationMs = 62, decay = 24.0, volume = 0.38)
            }
        }
        vibrate(25L)
    }

    fun playCastle() {
        if (soundEnabled) {
            scope.launch {
                when (soundPack) {
                    SoundPack.CRYSTAL_GLASS -> {
                        playToneSync(698.46, overtone = 0.35, durationMs = 65, decay = 18.0, volume = 0.40)
                        playToneSync(880.00, overtone = 0.35, durationMs = 85, decay = 14.0, volume = 0.44)
                    }
                    else -> {
                        playToneSync(320.0, overtone = 0.22, durationMs = 60, decay = 22.0, volume = 0.48)
                        playToneSync(420.0, overtone = 0.25, durationMs = 75, decay = 18.0, volume = 0.50)
                    }
                }
            }
        }
        vibrate(18L)
    }

    fun playPromotion() {
        if (soundEnabled) {
            scope.launch {
                playToneSync(523.25, overtone = 0.25, durationMs = 75, decay = 12.0, volume = 0.42)
                playToneSync(659.25, overtone = 0.25, durationMs = 80, decay = 11.0, volume = 0.44)
                playToneSync(783.99, overtone = 0.30, durationMs = 130, decay = 8.0, volume = 0.50)
            }
        }
        vibrate(28L)
    }

    fun playGameStart() {
        if (soundEnabled) {
            scope.launch {
                playToneSync(440.0, overtone = 0.22, durationMs = 85, decay = 12.0, volume = 0.38)
                playToneSync(659.25, overtone = 0.25, durationMs = 140, decay = 9.0, volume = 0.42)
            }
        }
        vibrate(15L)
    }

    fun playCheck() {
        if (soundEnabled) {
            scope.launch {
                val base = if (soundPack == SoundPack.CRYSTAL_GLASS) 880.0 else 660.0
                playToneSync(freqHz = base, overtone = 0.28, durationMs = 95, decay = 10.0, volume = 0.52)
                playToneSync(freqHz = base * 1.33, overtone = 0.28, durationMs = 120, decay = 9.0, volume = 0.52)
            }
        }
        vibrate(40L)
    }

    fun playVictory() {
        if (soundEnabled) {
            scope.launch {
                when (soundPack) {
                    SoundPack.ROYAL_FANFARE -> {
                        playToneSync(523.25, 0.30, 100, 8.0, 0.48)
                        playToneSync(659.25, 0.30, 100, 8.0, 0.48)
                        playToneSync(783.99, 0.32, 110, 7.0, 0.52)
                        playToneSync(1046.50, 0.35, 220, 5.0, 0.58)
                    }
                    SoundPack.CRYSTAL_GLASS -> {
                        playToneSync(783.99, 0.38, 100, 9.0, 0.40)
                        playToneSync(1046.50, 0.38, 120, 8.0, 0.42)
                        playToneSync(1318.51, 0.40, 200, 6.0, 0.48)
                    }
                    else -> {
                        playToneSync(523.25, 0.25, 110, 8.0, 0.45)
                        playToneSync(659.25, 0.25, 110, 8.0, 0.45)
                        playToneSync(783.99, 0.28, 200, 6.0, 0.55)
                    }
                }
            }
        }
        vibrate(55L)
    }

    fun playDraw() {
        if (soundEnabled) {
            scope.launch {
                playToneSync(440.0, 0.20, 110, 9.0, 0.38)
                playToneSync(440.0, 0.20, 140, 8.0, 0.34)
            }
        }
        vibrate(25L)
    }

    fun playDefeat() {
        if (soundEnabled) {
            scope.launch {
                playToneSync(392.0, 0.22, 120, 8.0, 0.42)
                playToneSync(311.13, 0.22, 180, 7.0, 0.42)
            }
        }
        vibrate(45L)
    }

    fun playClick() {
        if (soundEnabled) {
            val freq = if (soundPack == SoundPack.CRYSTAL_GLASS) 720.0 else 520.0
            playTone(freqHz = freq, overtone = 0.12, durationMs = 28, decay = 35.0, volume = 0.26)
        }
        vibrate(8L)
    }

    private fun playWoodMoveSyncAsync(freqHz: Double, durationMs: Int, decay: Double, volume: Double) {
        scope.launch {
            playToneSync(freqHz = freqHz, overtone = 0.22, durationMs = durationMs, decay = decay, volume = volume, thumpBoost = true)
        }
    }

    private fun playTone(
        freqHz: Double,
        overtone: Double = 0.2,
        durationMs: Int,
        decay: Double,
        volume: Double
    ) {
        scope.launch {
            playToneSync(freqHz, overtone, durationMs, decay, volume)
        }
    }

    private fun playToneSync(
        freqHz: Double,
        overtone: Double = 0.2,
        durationMs: Int,
        decay: Double,
        volume: Double,
        thumpBoost: Boolean = false
    ) {
        val scaledVolume = volume * sfxVolume.coerceIn(0f, 1f)
        if (scaledVolume <= 0.005) return
        runCatching {
            val sampleRate = 22050
            val count = (sampleRate * durationMs) / 1000
            val samples = ShortArray(count)
            for (i in 0 until count) {
                val t = i.toDouble() / sampleRate
                val attack = (t / 0.004).coerceIn(0.0, 1.0)
                val env = attack * exp(-t * decay)
                val body = sin(2.0 * PI * freqHz * t) + overtone * sin(2.0 * PI * freqHz * 2.02 * t)
                val thump = if (thumpBoost) 0.45 * sin(2.0 * PI * 115.0 * t) * exp(-t * 48.0) else 0.0
                val wave = (body * env + thump) * scaledVolume
                samples[i] = (wave * Short.MAX_VALUE).toInt()
                    .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                    .toShort()
            }
            val track = AudioTrack.Builder()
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
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 15L)
            track.stop()
            track.release()
        }
    }

    @Suppress("DEPRECATION")
    private fun vibrate(ms: Long) {
        if (!hapticsEnabled) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val mgr = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                mgr?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                vibrator.vibrate(ms)
            }
        }
    }
}

class VoiceCoachSpeaker(context: Context) {
    private var tts: TextToSpeech? = null
    @Volatile
    private var ready: Boolean = false

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext) { status ->
                ready = (status == TextToSpeech.SUCCESS)
            }
        }
    }

    fun speak(text: String, language: AppLanguage) {
        if (!ready || text.isBlank()) return
        runCatching {
            val locale = if (language == AppLanguage.HINDI) Locale("hi", "IN") else Locale.US
            tts?.language = locale
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chess_coach_utt")
        }
    }

    fun stop() {
        runCatching { tts?.stop() }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
            tts = null
            ready = false
        }
    }
}
