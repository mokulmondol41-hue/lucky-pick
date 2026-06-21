package com.example.util

import android.content.Context
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.media.ToneGenerator
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

class LuckySoundManager(private val context: Context) {
    private var isSoundEnabled = true
    private val handler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(Dispatchers.IO)
    private var toneGen: ToneGenerator? = null

    init {
        try {
            toneGen = ToneGenerator(AudioManager.STREAM_MUSIC, 70)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun setSoundEnabled(enabled: Boolean) {
        isSoundEnabled = enabled
    }

    fun playClick() {
        if (!isSoundEnabled) return
        scope.launch {
            try {
                toneGen?.startTone(ToneGenerator.TONE_PROP_BEEP, 50)
            } catch (e: Exception) {
                playSynthesizedTone(800, 30)
            }
        }
    }

    fun playWheelTick() {
        if (!isSoundEnabled) return
        scope.launch {
            playSynthesizedTone(1500, 10, amplitude = 0.45)
        }
    }

    fun playCoinClink() {
        if (!isSoundEnabled) return
        scope.launch {
            // Synthesis of a metallic clink: rapid rising-falling high pitch chime
            playSynthesizedTone(1800, 40, amplitude = 0.35)
            playSynthesizedTone(2200, 60, amplitude = 0.25)
        }
    }

    fun playDiceRattle() {
        if (!isSoundEnabled) return
        scope.launch {
            // Low dull wooden/plastic clicks
            playSynthesizedTone(300, 30, amplitude = 0.4)
        }
    }

    fun playWinFanfare() {
        if (!isSoundEnabled) return
        scope.launch {
            // Triad of major notes
            playSynthesizedTone(523, 100, amplitude = 0.4) // C5
            Thread.sleep(110)
            playSynthesizedTone(659, 100, amplitude = 0.4) // E5
            Thread.sleep(110)
            playSynthesizedTone(784, 100, amplitude = 0.4) // G5
            Thread.sleep(110)
            playSynthesizedTone(1046, 250, amplitude = 0.5) // C6
        }
    }

    fun playWhoosh() {
        if (!isSoundEnabled) return
        scope.launch {
            // Frequency sweep descending
            val sampleRate = 16000
            val duration = 0.15 // seconds
            val numSamples = (duration * sampleRate).toInt()
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val fraction = i.toDouble() / numSamples
                val frequency = 800.0 - (fraction * 500.0) // 800Hz down to 300Hz
                val angle = 2.0 * Math.PI * frequency * (i.toDouble() / sampleRate)
                buffer[i] = (sin(angle) * Short.MAX_VALUE * 0.2 * (1.0 - fraction)).toInt().toShort()
            }

            writeAndPlayBuffer(buffer, sampleRate)
        }
    }

    private fun playSynthesizedTone(freq: Int, durationMs: Int, amplitude: Double = 0.3) {
        try {
            val sampleRate = 8000
            val numSamples = (durationMs * sampleRate / 1000)
            val buffer = ShortArray(numSamples)

            for (i in 0 until numSamples) {
                val angle = 2.0 * Math.PI * freq * (i.toDouble() / sampleRate)
                buffer[i] = (sin(angle) * Short.MAX_VALUE * amplitude).toInt().toShort()
            }

            writeAndPlayBuffer(buffer, sampleRate)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun writeAndPlayBuffer(buffer: ShortArray, sampleRate: Int) {
        try {
            val audioTrack = AudioTrack(
                AudioManager.STREAM_MUSIC,
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                buffer.size * 2,
                AudioTrack.MODE_STATIC
            )
            audioTrack.write(buffer, 0, buffer.size)
            audioTrack.play()
            // Release after play completes
            handler.postDelayed({
                try {
                    audioTrack.stop()
                    audioTrack.release()
                } catch (e: Exception) {
                    // Ignore track changes
                }
            }, (buffer.size * 1000 / sampleRate + 200).toLong())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
