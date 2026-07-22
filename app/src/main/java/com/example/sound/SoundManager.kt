package com.example.sound

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.sin

object SoundManager {
    // Play a delightful, high-pitch happy C-major arpeggio melody for a correct answer
    suspend fun playSuccessSound() = withContext(Dispatchers.Default) {
        // C5 (523.25 Hz), E5 (659.25 Hz), G5 (783.99 Hz), C6 (1046.50 Hz)
        val notes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.50f)
        playMelody(notes, durationMs = 120, fadeMs = 25)
    }

    // Play a funny, descending low cartoon slide buzz for an incorrect choice
    suspend fun playFailureSound() = withContext(Dispatchers.Default) {
        val notes = floatArrayOf(180f, 130f)
        playMelody(notes, durationMs = 180, fadeMs = 40)
    }

    private fun playMelody(frequencies: FloatArray, durationMs: Int, fadeMs: Int) {
        try {
            val sampleRate = 22050
            val totalSamples = frequencies.size * (sampleRate * durationMs / 1000)
            val buffer = ShortArray(totalSamples)

            var bufferIndex = 0
            val samplesPerNote = sampleRate * durationMs / 1000
            val fadeSamples = sampleRate * fadeMs / 1000

            for (freq in frequencies) {
                for (i in 0 until samplesPerNote) {
                    val angle = 2.0 * Math.PI * freq * i / sampleRate
                    var sampleVal = (sin(angle) * Short.MAX_VALUE * 0.6).toInt() // 60% volume to keep it pleasant

                    // Linear fade-in / fade-out to prevent popping
                    if (i < fadeSamples) {
                        sampleVal = (sampleVal * (i.toFloat() / fadeSamples)).toInt()
                    } else if (i > samplesPerNote - fadeSamples) {
                        val remaining = samplesPerNote - i
                        sampleVal = (sampleVal * (remaining.toFloat() / fadeSamples)).toInt()
                    }

                    if (bufferIndex < totalSamples) {
                        buffer[bufferIndex++] = sampleVal.toShort()
                    }
                }
            }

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
            
            // Wait for duration of notes to play plus safety margin
            Thread.sleep((frequencies.size * durationMs).toLong() + 40)
            audioTrack.stop()
            audioTrack.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
