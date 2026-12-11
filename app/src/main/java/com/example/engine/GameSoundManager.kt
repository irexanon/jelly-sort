package com.example.engine

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Local zero-dependency procedural audio synthesizer and haptic feedback manager.
 * Generates soft glossy candy pops, chimes, combo arpeggios, victory fanfares, and
 * optional gentle background chimes without requiring external audio files or network calls.
 */
class GameSoundManager(context: Context) {

    private val appContext = context.applicationContext
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var musicEnabled: Boolean = true
        set(value) {
            if (field != value) {
                field = value
                if (value) startAmbientMusic() else stopAmbientMusic()
            }
        }

    @Volatile
    var vibrationEnabled: Boolean = true

    private var musicJob: Job? = null

    private val vibrator: Vibrator? by lazy {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun playTap() {
        vibrate(14L)
        if (!soundEnabled) return
        playNotesAsync(listOf(520.0 to 42))
    }

    fun playSelect() {
        vibrate(18L)
        if (!soundEnabled) return
        playNotesAsync(listOf(587.33 to 45, 739.99 to 55))
    }

    fun playPour(count: Int) {
        vibrate(24L)
        if (!soundEnabled) return
        val base = 440.0
        val notes = (0 until count.coerceIn(1, 5)).map { idx ->
            (base * (1.0 + idx * 0.14)) to 55
        }
        playNotesAsync(notes)
    }

    fun playIllegal() {
        vibrate(55L)
        if (!soundEnabled) return
        playNotesAsync(listOf(210.0 to 75, 175.0 to 95), volume = 0.18)
    }

    fun playColumnSorted() {
        vibrate(40L)
        if (!soundEnabled) return
        playNotesAsync(listOf(523.25 to 70, 659.25 to 70, 783.99 to 80, 1046.5 to 140))
    }

    fun playCombo(comboLevel: Int) {
        vibrate(32L)
        if (!soundEnabled) return
        val shift = 1.0 + (comboLevel.coerceIn(2, 5) - 2) * 0.12
        playNotesAsync(listOf(659.25 * shift to 65, 880.0 * shift to 85, 1174.66 * shift to 120))
    }

    fun playBooster() {
        vibrate(30L)
        if (!soundEnabled) return
        playNotesAsync(listOf(493.88 to 55, 659.25 to 55, 987.77 to 105))
    }

    fun playVictory() {
        vibrate(65L)
        if (!soundEnabled) return
        playNotesAsync(
            listOf(
                523.25 to 90,
                659.25 to 90,
                783.99 to 90,
                1046.5 to 190
            ),
            volume = 0.24
        )
    }

    fun playFail() {
        vibrate(75L)
        if (!soundEnabled) return
        playNotesAsync(
            listOf(
                392.0 to 110,
                349.23 to 110,
                293.66 to 190
            ),
            volume = 0.20
        )
    }

    fun playCoin() {
        vibrate(15L)
        if (!soundEnabled) return
        playNotesAsync(listOf(987.77 to 50, 1318.51 to 95), volume = 0.18)
    }

    fun startAmbientMusic() {
        if (!musicEnabled || musicJob?.isActive == true) return
        val melody = listOf(
            523.25, 659.25, 783.99, 659.25,
            587.33, 698.46, 880.00, 698.46,
            523.25, 659.25, 783.99, 987.77,
            783.99, 659.25, 587.33, 523.25
        )
        musicJob = scope.launch {
            var idx = 0
            while (isActive && musicEnabled) {
                playSingleTone(melody[idx % melody.size], durationMs = 210, volume = 0.035)
                idx++
                delay(420L)
            }
        }
    }

    fun stopAmbientMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    private fun vibrate(durationMs: Long) {
        if (!vibrationEnabled) return
        val vib = vibrator ?: return
        try {
            if (!vib.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vib.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vib.vibrate(durationMs)
            }
        } catch (_: Throwable) {
            // Safe ignore on headless/emulator devices without haptic hardware
        }
    }

    private fun playNotesAsync(notes: List<Pair<Double, Int>>, volume: Double = 0.20) {
        scope.launch {
            for ((freq, durMs) in notes) {
                playSingleTone(freq, durMs, volume)
            }
        }
    }

    private fun playSingleTone(freqHz: Double, durationMs: Int, volume: Double) {
        val sampleRate = 22050
        val sampleCount = (sampleRate * durationMs / 1000).coerceAtLeast(1)
        val buffer = ShortArray(sampleCount)
        for (i in 0 until sampleCount) {
            val t = i.toDouble() / sampleRate
            // Smooth attack and decay envelope so tones sound marimba/candy-like without clicks
            val progress = i.toDouble() / sampleCount
            val envelope = when {
                progress < 0.08 -> progress / 0.08
                else -> (1.0 - progress) * (1.0 - progress)
            }
            val wave = sin(2.0 * PI * freqHz * t) + 0.22 * sin(4.0 * PI * freqHz * t)
            val sample = (wave * envelope * volume * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
            buffer[i] = sample.toShort()
        }

        var track: AudioTrack? = null
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(sampleCount * 2)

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
                .setBufferSizeInBytes(minBuf)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()
            Thread.sleep(durationMs.toLong() + 12L)
        } catch (_: Throwable) {
            // Gracefully ignore in JVM tests or audio-less environments
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Throwable) {
            }
        }
    }
}
