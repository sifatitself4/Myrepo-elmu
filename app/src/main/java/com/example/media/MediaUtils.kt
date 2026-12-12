package com.example.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.speech.tts.TextToSpeech
import android.util.Base64
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale

object MediaCompression {
    private const val MAX_IMAGE_DIM = 600
    private const val MAX_IMAGE_BASE64_CHARS = 180_000
    private const val MAX_AUDIO_BASE64_CHARS = 240_000

    suspend fun compressUriToBase64(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext Result.failure(IllegalArgumentException("Could not read selected image."))

            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOptions)

            val maxDim = maxOf(boundsOptions.outWidth, boundsOptions.outHeight).coerceAtLeast(1)
            var sampleSize = 1
            while (maxDim / sampleSize > MAX_IMAGE_DIM * 2) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOptions)
                ?: return@withContext Result.failure(IllegalArgumentException("Unsupported image format."))

            val scale = minOf(
                1f,
                MAX_IMAGE_DIM.toFloat() / maxOf(decoded.width, decoded.height).coerceAtLeast(1)
            )
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).toInt().coerceAtLeast(1),
                    (decoded.height * scale).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                decoded
            }

            var quality = 78
            var encoded: String
            do {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                encoded = "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                quality -= 12
            } while (encoded.length > MAX_IMAGE_BASE64_CHARS && quality >= 25)

            if (scaled != decoded) decoded.recycle()
            scaled.recycle()

            if (encoded.length > MAX_IMAGE_BASE64_CHARS) {
                Result.failure(IllegalArgumentException("Image is too large even after compression."))
            } else {
                Result.success(encoded)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun encodeAudioUriToBase64(context: Context, uri: Uri): Result<Pair<String, Long>> = withContext(Dispatchers.IO) {
        try {
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: return@withContext Result.failure(IllegalArgumentException("Unable to open selected audio file."))
            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            if (encoded.length > MAX_AUDIO_BASE64_CHARS) {
                return@withContext Result.failure(
                    IllegalArgumentException("Audio clip exceeds the 180 KB private sync limit. Please record or choose a shorter clip (under ~45 seconds).")
                )
            }
            var durationSec = 0L
            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                val ms = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                durationSec = (ms / 1000L).coerceIn(1L, 300L)
            } catch (_: Exception) {
                durationSec = 10L
            } finally {
                retriever.release()
            }
            Result.success(encoded to durationSec)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun decodeBase64ImageBytes(imageData: String?): ByteArray? {
        if (imageData.isNullOrBlank()) return null
        return try {
            val raw = imageData.substringAfter("base64,", imageData)
            Base64.decode(raw, Base64.DEFAULT)
        } catch (_: Exception) {
            null
        }
    }
}

class PrivateVoiceRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var activeFile: File? = null
    private var startedAtMs: Long = 0L

    fun startRecording(): Result<Unit> {
        return try {
            stopAndDiscard()
            val dir = File(context.filesDir, "private_voice").apply { mkdirs() }
            val file = File(dir, "voice_${System.currentTimeMillis()}.m4a")
            activeFile = file

            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            rec.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(16000)
                setAudioEncodingBitRate(24000)
                setMaxDuration(45_000)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = rec
            startedAtMs = System.currentTimeMillis()
            Result.success(Unit)
        } catch (e: Exception) {
            stopAndDiscard()
            Result.failure(e)
        }
    }

    fun stopAndEncode(): Result<Pair<String, Long>> {
        val file = activeFile ?: return Result.failure(IllegalStateException("No active recording"))
        return try {
            recorder?.stop()
            recorder?.release()
            recorder = null

            val durationSec = ((System.currentTimeMillis() - startedAtMs) / 1000L).coerceIn(1L, 300L)
            val bytes = file.readBytes()
            file.delete()
            activeFile = null

            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            if (encoded.length > 240_000) {
                Result.failure(IllegalArgumentException("Recording too long. Please keep under 45 seconds."))
            } else {
                Result.success(encoded to durationSec)
            }
        } catch (e: Exception) {
            stopAndDiscard()
            Result.failure(e)
        }
    }

    fun stopAndDiscard() {
        try {
            recorder?.stop()
        } catch (_: Exception) {
        }
        try {
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
        activeFile?.delete()
        activeFile = null
    }
}

class PrivateVoicePlayer(private val context: Context) {
    private var mediaPlayer: MediaPlayer? = null
    private var tempFile: File? = null

    private val _playingId = MutableStateFlow<String?>(null)
    val playingId: StateFlow<String?> = _playingId.asStateFlow()

    fun togglePlay(itemId: String, base64Audio: String?, onError: (String) -> Unit) {
        if (_playingId.value == itemId) {
            stop()
            return
        }
        if (base64Audio.isNullOrBlank()) {
            onError("No audio file attached to this message.")
            return
        }
        stop()
        try {
            val bytes = Base64.decode(base64Audio, Base64.DEFAULT)
            val dir = File(context.cacheDir, "private_playback").apply { mkdirs() }
            val file = File(dir, "play_${System.currentTimeMillis()}.m4a")
            file.writeBytes(bytes)
            tempFile = file

            val player = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    stop()
                }
                prepare()
                start()
            }
            mediaPlayer = player
            _playingId.value = itemId
        } catch (e: Exception) {
            Log.e("PrivateVoicePlayer", "Playback failed", e)
            stop()
            onError("Unable to play recording: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    fun stop() {
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        tempFile?.delete()
        tempFile = null
        _playingId.value = null
    }
}

class AiVoiceSpeaker(context: Context) {
    private var tts: TextToSpeech? = null
    private var ready = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale.US
                ready = true
            }
        }
    }

    fun speak(text: String) {
        if (!ready) return
        val clean = text.replace(Regex("[❤️🥺😂🌙💋💍✨🌟🎶💌]"), "").trim()
        if (clean.isNotEmpty()) {
            tts?.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "sifat_ai_${System.currentTimeMillis()}")
        }
    }

    fun stop() {
        tts?.stop()
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
