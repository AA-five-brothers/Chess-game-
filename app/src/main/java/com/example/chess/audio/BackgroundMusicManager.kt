package com.example.chess.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.example.ui.theme.MusicTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Offline procedural PCM music synthesizer for in-game background music.
 * Generates warm polyphonic chord pads and gentle melodic arpeggios using AudioTrack MODE_STREAM.
 */
class BackgroundMusicManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var playJob: Job? = null
    private val lock = Any()

    @Volatile
    private var musicEnabled: Boolean = true

    @Volatile
    private var appForeground: Boolean = true

    @Volatile
    private var currentTrack: MusicTrack = MusicTrack.ROYAL_CLASSICAL

    @Volatile
    private var volume: Float = 0.45f

    fun updateSettings(enabled: Boolean, track: MusicTrack, volumeLevel: Float) {
        musicEnabled = enabled
        currentTrack = track
        volume = volumeLevel.coerceIn(0f, 1f)
        evaluatePlayback()
    }

    fun setAppForeground(foreground: Boolean) {
        appForeground = foreground
        evaluatePlayback()
    }

    private fun evaluatePlayback() {
        val shouldPlay = musicEnabled && appForeground && volume > 0.01f
        synchronized(lock) {
            if (shouldPlay) {
                if (playJob == null || playJob?.isActive != true) {
                    startLoopLocked()
                }
            } else {
                playJob?.cancel()
                playJob = null
            }
        }
    }

    private fun startLoopLocked() {
        playJob?.cancel()
        playJob = scope.launch {
            val sampleRate = 22050
            val chunkSamples = 2048 // ~93ms chunks for responsive mute/track/volume changes
            val minBufBytes = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(chunkSamples * 4)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBufBytes)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            val buffer = ShortArray(chunkSamples)
            var sampleCursor = 0L
            // Continuous phase accumulators avoid clicks on chord transitions
            val padPhases = DoubleArray(3)
            var melodyPhase = 0.0
            var bassPhase = 0.0

            try {
                track.play()
                while (isActive && musicEnabled && appForeground && volume > 0.01f) {
                    val selectedTrack = currentTrack
                    val masterVol = volume * 0.24 // Pleasant background level below SFX

                    val stepDurationSec = when (selectedTrack) {
                        MusicTrack.ROYAL_CLASSICAL -> 0.42
                        MusicTrack.AMBIENT_FOCUS -> 0.65
                        MusicTrack.EPIC_TOURNAMENT -> 0.34
                    }
                    val samplesPerStep = (sampleRate * stepDurationSec).toLong().coerceAtLeast(1L)
                    val stepsPerBar = 4

                    val progression = when (selectedTrack) {
                        MusicTrack.ROYAL_CLASSICAL -> CLASSICAL_CHORDS
                        MusicTrack.AMBIENT_FOCUS -> AMBIENT_CHORDS
                        MusicTrack.EPIC_TOURNAMENT -> ARENA_CHORDS
                    }

                    for (i in 0 until chunkSamples) {
                        val globalIdx = sampleCursor + i
                        val totalSteps = (globalIdx / samplesPerStep).toInt()
                        val barIdx = (totalSteps / stepsPerBar) % progression.size
                        val stepInBar = totalSteps % stepsPerBar
                        val stepTimeSec = (globalIdx % samplesPerStep).toDouble() / sampleRate
                        val barProgress = ((globalIdx % (samplesPerStep * stepsPerBar)).toDouble()) /
                            (samplesPerStep * stepsPerBar)

                        val chord = progression[barIdx]

                        // Gentle pad swell across each bar (avoids abrupt step jumps)
                        val padEnv = sin(PI * barProgress).coerceIn(0.15, 1.0)
                        var padSum = 0.0
                        for (n in 0 until 3) {
                            padPhases[n] += 2.0 * PI * chord.padHz[n] / sampleRate
                            if (padPhases[n] > 2.0 * PI) padPhases[n] -= 2.0 * PI
                            padSum += sin(padPhases[n]) * 0.32 + sin(padPhases[n] * 2.0) * 0.06
                        }

                        // Soft plucked harp / piano arpeggio note per step
                        val arpFreq = chord.arpHz[stepInBar % chord.arpHz.size]
                        melodyPhase += 2.0 * PI * arpFreq / sampleRate
                        if (melodyPhase > 2.0 * PI) melodyPhase -= 2.0 * PI
                        val attack = (stepTimeSec / 0.025).coerceIn(0.0, 1.0)
                        val decayRate = when (selectedTrack) {
                            MusicTrack.ROYAL_CLASSICAL -> 4.2
                            MusicTrack.AMBIENT_FOCUS -> 2.8
                            MusicTrack.EPIC_TOURNAMENT -> 5.0
                        }
                        val noteEnv = attack * exp(-stepTimeSec * decayRate)
                        val melodyWave = (sin(melodyPhase) * 0.75 + sin(melodyPhase * 2.0) * 0.25) * noteEnv

                        // Subtle warm bass root
                        bassPhase += 2.0 * PI * chord.bassHz / sampleRate
                        if (bassPhase > 2.0 * PI) bassPhase -= 2.0 * PI
                        val bassPulse = if (selectedTrack == MusicTrack.EPIC_TOURNAMENT) {
                            0.55 + 0.45 * exp(-stepTimeSec * 4.5)
                        } else {
                            0.5 + 0.5 * padEnv
                        }
                        val bassWave = sin(bassPhase) * 0.42 * bassPulse

                        val mixed = (padSum * padEnv * 0.42 + melodyWave * 0.50 + bassWave * 0.38) * masterVol
                        buffer[i] = (mixed * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                    sampleCursor += chunkSamples

                    val written = track.write(buffer, 0, buffer.size)
                    if (written < 0) break
                }
            } finally {
                runCatching {
                    track.pause()
                    track.flush()
                    track.stop()
                }
                runCatching { track.release() }
            }
        }
    }

    fun release() {
        synchronized(lock) {
            playJob?.cancel()
            playJob = null
        }
        scope.cancel()
    }

    private data class MusicChord(
        val bassHz: Double,
        val padHz: DoubleArray,
        val arpHz: DoubleArray
    )

    companion object {
        // Dm -> Bb -> F -> C -> Dm -> Gm -> A -> Dm (Warm Classical Chess Hall)
        private val CLASSICAL_CHORDS = listOf(
            MusicChord(146.83, doubleArrayOf(293.66, 349.23, 440.00), doubleArrayOf(587.33, 698.46, 880.00, 698.46)),
            MusicChord(116.54, doubleArrayOf(233.08, 293.66, 349.23), doubleArrayOf(466.16, 587.33, 698.46, 587.33)),
            MusicChord(174.61, doubleArrayOf(261.63, 349.23, 440.00), doubleArrayOf(523.25, 698.46, 880.00, 698.46)),
            MusicChord(130.81, doubleArrayOf(261.63, 329.63, 392.00), doubleArrayOf(523.25, 659.25, 783.99, 659.25)),
            MusicChord(146.83, doubleArrayOf(293.66, 349.23, 440.00), doubleArrayOf(587.33, 880.00, 698.46, 587.33)),
            MusicChord(98.00, doubleArrayOf(196.00, 293.66, 392.00), doubleArrayOf(392.00, 466.16, 587.33, 466.16)),
            MusicChord(110.00, doubleArrayOf(220.00, 277.18, 329.63), doubleArrayOf(440.00, 554.37, 659.25, 880.00)),
            MusicChord(146.83, doubleArrayOf(293.66, 349.23, 440.00), doubleArrayOf(587.33, 440.00, 698.46, 587.33))
        )

        // Cmaj9 -> Am9 -> Fmaj7 -> G6 (Calm Zen Focus)
        private val AMBIENT_CHORDS = listOf(
            MusicChord(130.81, doubleArrayOf(261.63, 329.63, 392.00), doubleArrayOf(523.25, 587.33, 659.25, 783.99)),
            MusicChord(110.00, doubleArrayOf(220.00, 261.63, 329.63), doubleArrayOf(440.00, 493.88, 523.25, 659.25)),
            MusicChord(174.61, doubleArrayOf(261.63, 349.23, 440.00), doubleArrayOf(523.25, 659.25, 698.46, 880.00)),
            MusicChord(98.00, doubleArrayOf(246.94, 293.66, 392.00), doubleArrayOf(493.88, 587.33, 659.25, 783.99))
        )

        // Cm -> Ab -> Eb -> Bb -> Fm -> Cm -> G -> Cm (Epic Tournament Arena)
        private val ARENA_CHORDS = listOf(
            MusicChord(130.81, doubleArrayOf(261.63, 311.13, 392.00), doubleArrayOf(523.25, 392.00, 622.25, 783.99)),
            MusicChord(103.83, doubleArrayOf(207.65, 261.63, 311.13), doubleArrayOf(415.30, 523.25, 622.25, 523.25)),
            MusicChord(155.56, doubleArrayOf(233.08, 311.13, 392.00), doubleArrayOf(466.16, 622.25, 783.99, 622.25)),
            MusicChord(116.54, doubleArrayOf(233.08, 293.66, 349.23), doubleArrayOf(466.16, 587.33, 698.46, 587.33)),
            MusicChord(87.31, doubleArrayOf(174.61, 261.63, 349.23), doubleArrayOf(349.23, 415.30, 523.25, 698.46)),
            MusicChord(130.81, doubleArrayOf(261.63, 311.13, 392.00), doubleArrayOf(523.25, 622.25, 783.99, 622.25)),
            MusicChord(98.00, doubleArrayOf(246.94, 293.66, 392.00), doubleArrayOf(392.00, 493.88, 587.33, 783.99)),
            MusicChord(130.81, doubleArrayOf(261.63, 311.13, 392.00), doubleArrayOf(523.25, 783.99, 622.25, 523.25))
        )
    }
}
