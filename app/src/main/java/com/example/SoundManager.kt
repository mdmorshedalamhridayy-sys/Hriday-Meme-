package com.example

import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.sin

data class RemixTrack(
    val id: String,
    val name: String,
    val description: String,
    val emoji: String,
    val durationText: String
)

object SoundManager {
    private const val TAG = "SoundManager"
    private const val SAMPLE_RATE = 44100
    private var activeTrack: AudioTrack? = null
    private var isPlaying = false

    val tracks = listOf(
        RemixTrack("khela_hobe", "খেলা হবে সিন্থ বিট (Khela Hobe Beats)", "Energetic, fast-tempo techno rhythm", "🔥", "0:05"),
        RemixTrack("turu_love", "টুরু লাভ হারমোনি (Turu Love Synth)", "Sweet, romantic retro arpeggios", "💖", "0:04"),
        RemixTrack("bhai_bhai", "অরে ভাই ভাই ভাই! (Bhai Bhai Slide)", "Cartoon cartoon sliding whacky whistle", "🤝", "0:03"),
        RemixTrack("hobe_na_kaka", "হবে না কাকা ট্রোম্বোন (Hobe Na Sad)", "Depressing, descending low bass trombone", "👴", "0:04"),
        RemixTrack("oda_baji", "ওদা বাজি আড্ডা (Chatgaiya Vibe)", "Upbeat, rhythmic regional brass chime", "🗣️", "0:05")
    )

    fun playTrack(trackId: String) {
        stopPlayback()
        isPlaying = true
        CoroutineScope(Dispatchers.Default).launch {
            try {
                val pcmData = generateMelody(trackId)
                val bufferSize = pcmData.size
                
                activeTrack = AudioTrack(
                    AudioManager.STREAM_MUSIC,
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    bufferSize,
                    AudioTrack.MODE_STATIC
                ).apply {
                    write(pcmData, 0, bufferSize)
                    setNotificationMarkerPosition(bufferSize / 2)
                    setPlaybackPositionUpdateListener(object : AudioTrack.OnPlaybackPositionUpdateListener {
                        override fun onMarkerReached(track: AudioTrack?) {
                            stopPlayback()
                        }
                        override fun onPeriodicNotification(track: AudioTrack?) {}
                    })
                    play()
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error playing synth sound: ${e.message}", e)
                isPlaying = false
            }
        }
    }

    fun stopPlayback() {
        isPlaying = false
        try {
            activeTrack?.let {
                if (it.playState == AudioTrack.PLAYSTATE_PLAYING) {
                    it.stop()
                }
                it.release()
            }
            activeTrack = null
        } catch (e: Exception) {
            Log.e(TAG, "Error stopping sound: ${e.message}")
        }
    }

    private fun generateMelody(trackId: String): ShortArray {
        return when (trackId) {
            "khela_hobe" -> {
                // Energetic, techno fast beat: 4 quick high-pitched note pulses
                val totalSamples = SAMPLE_RATE * 5 // 5 seconds
                val buffer = ShortArray(totalSamples)
                val tempos = listOf(587.33, 587.33, 659.25, 783.99, 880.00) // D5, D5, E5, G5, A5
                val pulseSamples = totalSamples / tempos.size
                
                for (i in 0 until totalSamples) {
                    val noteIndex = i / pulseSamples
                    val f = tempos[noteIndex % tempos.size]
                    val envelope = 1.0 - (i % pulseSamples).toDouble() / pulseSamples // fade out envelope for beats
                    val t = i.toDouble() / SAMPLE_RATE
                    // Make a rhythmic square-sine blend
                    val wave = sin(2.0 * Math.PI * f * t) + 0.5 * sin(4.0 * Math.PI * f * t)
                    buffer[i] = (wave * 8000 * envelope).toInt().toShort()
                }
                buffer
            }
            "turu_love" -> {
                // Sweet romantic arpeggio rising
                val totalSamples = SAMPLE_RATE * 4
                val buffer = ShortArray(totalSamples)
                val frequencies = listOf(261.63, 329.63, 392.00, 523.25, 659.25, 783.99) // C4, E4, G4, C5, E5, G5
                val noteSamples = totalSamples / frequencies.size

                for (i in 0 until totalSamples) {
                    val noteIndex = i / noteSamples
                    val f = frequencies[noteIndex % frequencies.size]
                    val subEnv = 1.0 - (i % noteSamples).toDouble() / noteSamples
                    val t = i.toDouble() / SAMPLE_RATE
                    // Pure warm sine wave
                    val wave = sin(2.0 * Math.PI * f * t)
                    buffer[i] = (wave * 9000 * subEnv).toInt().toShort()
                }
                buffer
            }
            "bhai_bhai" -> {
                // Cartoonish sliding whistle up and down
                val totalSamples = SAMPLE_RATE * 3
                val buffer = ShortArray(totalSamples)

                for (i in 0 until totalSamples) {
                    val progress = i.toDouble() / totalSamples
                    // Slide frequency from 300Hz to 1200Hz then back to 400Hz
                    val f = if (progress < 0.6) {
                        300.0 + 900.0 * (progress / 0.6)
                    } else {
                        1200.0 - 800.0 * ((progress - 0.6) / 0.4)
                    }
                    val t = i.toDouble() / SAMPLE_RATE
                    val wave = sin(2.0 * Math.PI * f * t)
                    buffer[i] = (wave * 7000).toInt().toShort()
                }
                buffer
            }
            "hobe_na_kaka" -> {
                // Descending sad trombone notes (high to deep crying bass)
                val totalSamples = SAMPLE_RATE * 4
                val buffer = ShortArray(totalSamples)
                val frequencies = listOf(349.23, 329.63, 311.13, 233.08) // F4, E4, Eb4, Bb3 (wah-wah effect)
                val noteSamples = totalSamples / frequencies.size

                for (i in 0 until totalSamples) {
                    val noteIndex = i / noteSamples
                    val f = frequencies[noteIndex % frequencies.size]
                    val t = i.toDouble() / SAMPLE_RATE
                    // Add a heavy vibrato (wah-wah effect)
                    val vibrato = 1.0 + 0.1 * sin(2.0 * Math.PI * 8.0 * t) // 8 Hz vibrato
                    val wave = sin(2.0 * Math.PI * (f * vibrato) * t)
                    val envelope = 1.0 - (i % noteSamples).toDouble() / noteSamples
                    buffer[i] = (wave * 10000 * envelope).toInt().toShort()
                }
                buffer
            }
            "oda_baji" -> {
                // Upbeat lively brass chime - Chittagong party tone
                val totalSamples = SAMPLE_RATE * 5
                val buffer = ShortArray(totalSamples)
                val notes = listOf(440.00, 493.88, 554.37, 659.25, 554.37, 493.88) // A4, B4, C#5, E5, C#5, B4
                val stepSamples = totalSamples / notes.size

                for (i in 0 until totalSamples) {
                    val noteIndex = i / stepSamples
                    val f = notes[noteIndex % notes.size]
                    val t = i.toDouble() / SAMPLE_RATE
                    val envelope = 1.0 - (i % stepSamples).toDouble() / stepSamples
                    // Subtly layered square & triangle harmonics for brassy tone
                    val wave = sin(2.0 * Math.PI * f * t) + 0.3 * sin(6.0 * Math.PI * f * t)
                    buffer[i] = (wave * 8000 * envelope).toInt().toShort()
                }
                buffer
            }
            else -> {
                // Simple 1-second chime beep fallback
                val totalSamples = SAMPLE_RATE * 1
                val buffer = ShortArray(totalSamples)
                for (i in 0 until totalSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    buffer[i] = (sin(2.0 * Math.PI * 440.0 * t) * 6000).toInt().toShort()
                }
                buffer
            }
        }
    }
}
