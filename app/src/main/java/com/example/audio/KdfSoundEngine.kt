package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.ToneGenerator
import android.media.AudioManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.sin

object KdfSoundEngine {

    private var toneGenerator: ToneGenerator? = null

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 85)
        } catch (_: Exception) {
            toneGenerator = null
        }
    }

    /**
     * Plays an audible system/chime sound based on tone type.
     */
    fun playTone(toneType: String) {
        try {
            when (toneType) {
                "KDF Royal Chime", "royal" -> {
                    toneGenerator?.startTone(ToneGenerator.TONE_CDMA_HIGH_L, 180)
                }
                "Crystal Gold", "crystal" -> {
                    toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP2, 160)
                }
                "Imperial Chime", "imperial" -> {
                    toneGenerator?.startTone(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 220)
                }
                "SMS Clásico", "classic" -> {
                    toneGenerator?.startTone(ToneGenerator.TONE_PROP_PROMPT, 140)
                }
                "send" -> {
                    toneGenerator?.startTone(ToneGenerator.TONE_PROP_ACK, 90)
                }
                "receive" -> {
                    toneGenerator?.startTone(ToneGenerator.TONE_CDMA_NETWORK_USA_RINGBACK, 150)
                }
                "warning" -> {
                    toneGenerator?.startTone(ToneGenerator.TONE_PROP_NACK, 250)
                }
                else -> {
                    toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 120)
                }
            }
        } catch (_: Exception) {
            // Audio hardware fallback
        }
    }

    /**
     * Generates and plays actual voice note sound modulation in real-time
     * so that the user actually hears realistic speech-like modulation through the device speaker.
     */
    suspend fun playSynthesizedVoiceNote(
        durationSec: Int = 10,
        speed: Float = 1.0f,
        onProgress: (Float) -> Unit,
        isStillActive: () -> Boolean
    ) = withContext(Dispatchers.Default) {
        val sampleRate = 22050
        val totalDurationMs = ((durationSec * 1000L) / speed).toLong()
        val totalSamples = (sampleRate * (totalDurationMs / 1000f)).toInt().coerceAtLeast(sampleRate)

        val bufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(sampleRate / 4)

        var audioTrack: AudioTrack? = null
        try {
            audioTrack = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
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
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()

            audioTrack.play()

            val chunkSize = 2048
            val chunk = ShortArray(chunkSize)
            var sampleIndex = 0

            // Pitch cadence simulating human voice harmonics (220Hz - 440Hz base with formant vibrato)
            val baseFrequencies = floatArrayOf(260f, 320f, 290f, 380f, 340f, 280f, 420f, 310f)

            while (sampleIndex < totalSamples && isStillActive()) {
                val phraseIdx = ((sampleIndex.toFloat() / sampleRate) * 2.5f).toInt() % baseFrequencies.size
                val baseFreq = baseFrequencies[phraseIdx] * speed

                for (i in 0 until chunkSize) {
                    val globalIdx = sampleIndex + i
                    val t = globalIdx.toFloat() / sampleRate
                    // Harmonic overtone synthesis + subtle pause cadence for human sentence flow
                    val modulation = (0.5f + 0.5f * sin(2.0 * Math.PI * 4.0 * t)).toFloat()
                    val wave = (sin(2.0 * Math.PI * baseFreq * t) * 0.6 +
                            sin(2.0 * Math.PI * (baseFreq * 1.5) * t) * 0.3 +
                            sin(2.0 * Math.PI * (baseFreq * 2.0) * t) * 0.1) * modulation

                    chunk[i] = (wave * 12000).toInt().coerceIn(-32767, 32767).toShort()
                }

                audioTrack.write(chunk, 0, chunkSize)
                sampleIndex += chunkSize

                val progress = (sampleIndex.toFloat() / totalSamples).coerceIn(0f, 1f)
                onProgress(progress)
            }
        } catch (_: Exception) {
            // Audio hardware exception handled safely
        } finally {
            try {
                audioTrack?.stop()
                audioTrack?.release()
            } catch (_: Exception) {}
        }
    }
}
