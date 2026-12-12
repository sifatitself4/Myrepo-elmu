package com.example.media

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Generates a gentle, warm romantic ambient piano/celesta arpeggio loop using AudioTrack.
 * Never auto-plays on startup; strictly controlled by user interaction.
 */
class AmbientMusicPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var playJob: Job? = null

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    fun toggle() {
        if (_isPlaying.value) {
            pause()
        } else {
            play()
        }
    }

    fun play() {
        if (_isPlaying.value) return
        _isPlaying.value = true
        playJob = scope.launch {
            val sampleRate = 22050
            val bufferSize = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(sampleRate / 2)

            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()

                // Warm romantic progression: Fmaj7 -> G6 -> Em7 -> Am9
                val notesHz = doubleArrayOf(
                    174.61, 220.00, 261.63, 329.63, 261.63, 220.00,
                    196.00, 246.94, 293.66, 329.63, 293.66, 246.94,
                    164.81, 196.00, 246.94, 293.66, 246.94, 196.00,
                    220.00, 261.63, 329.63, 392.00, 493.88, 329.63
                )
                val noteDurationSamples = (sampleRate * 0.65).toInt()
                val chunk = ShortArray(2048)
                var globalSample = 0L

                while (isActive && _isPlaying.value) {
                    for (i in chunk.indices) {
                        val noteIdx = ((globalSample / noteDurationSamples) % notesHz.size).toInt()
                        val localSample = (globalSample % noteDurationSamples).toDouble()
                        val tNote = localSample / sampleRate
                        val tTotal = globalSample.toDouble() / sampleRate
                        val freq = notesHz[noteIdx]

                        // Soft harp/piano envelope
                        val attack = (localSample / (sampleRate * 0.035)).coerceAtMost(1.0)
                        val decay = exp(-tNote * 3.1)
                        val fundamental = sin(2.0 * PI * freq * tTotal)
                        val harmonic = 0.28 * sin(2.0 * PI * (freq * 2.0) * tTotal)
                        val warmth = 0.18 * sin(2.0 * PI * (freq * 0.5) * tTotal)

                        val sampleVal = (fundamental + harmonic + warmth) * attack * decay * 0.22
                        chunk[i] = (sampleVal * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        globalSample++
                    }
                    track.write(chunk, 0, chunk.size)
                }
            } catch (e: Exception) {
                Log.w("AmbientMusic", "Ambient audio playback stopped: ${e.message}")
            } finally {
                try {
                    track?.pause()
                    track?.flush()
                    track?.release()
                } catch (_: Exception) {
                }
                _isPlaying.value = false
            }
        }
    }

    fun playSoftChime() {
        scope.launch {
            val sampleRate = 22050
            val durationSamples = (sampleRate * 0.9).toInt()
            var track: AudioTrack? = null
            try {
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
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
                    .setBufferSizeInBytes(durationSamples * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                val pcm = ShortArray(durationSamples)
                for (i in pcm.indices) {
                    val t = i.toDouble() / sampleRate
                    val env = (t / 0.04).coerceAtMost(1.0) * exp(-t * 4.2)
                    val tone = sin(2.0 * PI * 523.25 * t) * 0.5 +
                        sin(2.0 * PI * 659.25 * t) * 0.35 +
                        sin(2.0 * PI * 783.99 * t) * 0.25
                    pcm[i] = (tone * env * 0.25 * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                track.write(pcm, 0, pcm.size)
                track.play()
                kotlinx.coroutines.delay(950L)
            } catch (_: Exception) {
            } finally {
                try {
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }

    fun pause() {
        _isPlaying.value = false
        playJob?.cancel()
        playJob = null
    }

    fun release() {
        pause()
    }
}
