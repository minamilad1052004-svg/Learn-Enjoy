package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

interface AudioFeedback {
    fun playCorrectSound()
    fun playWrongSound()
    fun playTapSound()
    fun playCelebrationSound()
    fun speakArabic(text: String)
    fun setMuted(muted: Boolean)
    fun release()
}

/**
 * Generates warm, child-friendly synthesized musical sound effects offline using AudioTrack
 * and provides Arabic speech narration via Android TextToSpeech.
 */
class GameAudioManager(context: Context) : AudioFeedback {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    @Volatile
    private var isMuted: Boolean = false
    @Volatile
    private var ttsReady: Boolean = false
    private var tts: TextToSpeech? = null

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val result = tts?.setLanguage(Locale.forLanguageTag("ar"))
                    ttsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                        result != TextToSpeech.LANG_NOT_SUPPORTED
                    tts?.setSpeechRate(0.92f)
                    tts?.setPitch(1.06f)
                }
            }
        } catch (_: Throwable) {
            ttsReady = false
        }
    }

    override fun setMuted(muted: Boolean) {
        isMuted = muted
        if (muted) {
            try {
                tts?.stop()
            } catch (_: Throwable) {
                // Ignore in non-audio environments
            }
        }
    }

    override fun speakArabic(text: String) {
        if (isMuted || !ttsReady || text.isBlank()) return
        try {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "shape_voice_${System.currentTimeMillis()}")
        } catch (_: Throwable) {
            // Safe fallback if TTS engine is unavailable
        }
    }

    override fun playCorrectSound() {
        if (isMuted) return
        // Ascending cheerful marimba chord: C5 -> E5 -> G5 -> C6
        playMelody(
            listOf(
                523.25 to 95,
                659.25 to 95,
                783.99 to 105,
                1046.50 to 210,
            ),
            volume = 0.36f,
        )
    }

    override fun playWrongSound() {
        if (isMuted) return
        // Gentle, soft non-scary descending boing: E4 -> C4
        playMelody(
            listOf(
                329.63 to 130,
                261.63 to 190,
            ),
            volume = 0.28f,
        )
    }

    override fun playTapSound() {
        if (isMuted) return
        playMelody(
            listOf(620.0 to 55),
            volume = 0.22f,
        )
    }

    override fun playCelebrationSound() {
        if (isMuted) return
        // Festive fanfare melody
        playMelody(
            listOf(
                523.25 to 110,
                659.25 to 110,
                783.99 to 110,
                1046.50 to 160,
                880.00 to 110,
                1046.50 to 320,
            ),
            volume = 0.38f,
        )
    }

    private fun playMelody(notes: List<Pair<Double, Int>>, volume: Float) {
        scope.launch {
            try {
                val sampleRate = 22050
                val totalSamples = notes.sumOf { (sampleRate * it.second) / 1000 }
                if (totalSamples <= 0) return@launch

                val pcm = ShortArray(totalSamples)
                var offset = 0
                for ((freq, durationMs) in notes) {
                    val count = (sampleRate * durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        // Soft xylophone-like attack + exponential decay envelope
                        val attack = (i.toDouble() / (sampleRate * 0.008)).coerceAtMost(1.0)
                        val decay = exp(-4.8 * t / (durationMs / 1000.0))
                        val fundamental = sin(2.0 * PI * freq * t)
                        val harmonic = 0.25 * sin(2.0 * PI * freq * 2.0 * t)
                        val sample = (fundamental + harmonic) * attack * decay * volume
                        val clamped = (sample * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        if (offset + i < pcm.size) {
                            pcm[offset + i] = clamped.toShort()
                        }
                    }
                    offset += count
                }

                val minBuffer = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                ).coerceAtLeast(pcm.size * 2)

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
                    .setBufferSizeInBytes(minBuffer)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val totalMs = notes.sumOf { it.second } + 80L
                kotlinx.coroutines.delay(totalMs)
                track.stop()
                track.release()
            } catch (_: Throwable) {
                // Gracefully ignore audio errors in headless/test environments
            }
        }
    }

    override fun release() {
        try {
            tts?.stop()
            tts?.shutdown()
            tts = null
        } catch (_: Throwable) {
            // Ignore
        }
        scope.cancel()
    }
}
