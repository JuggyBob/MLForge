package com.example.core.ai

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.util.Base64
import androidx.core.content.FileProvider
import com.example.core.localization.AppLanguage
import com.example.core.localization.tr
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Locale
import java.util.UUID
import kotlin.math.max

/**
 * Processes gallery / camera images for multimodal math AI requests:
 * - Preserves readable math resolution (up to 1600px longest side)
 * - Caps encoded payload size cleanly
 * - Zero broad storage permissions needed (uses Photo Picker or cache FileProvider)
 */
object AIImageProcessor {
    private const val MAX_DIMENSION_PX = 1600
    private const val JPEG_QUALITY = 85

    fun createTempCameraUri(context: Context): Uri {
        val dir = File(context.cacheDir, "ai_images").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    fun prepareAttachment(context: Context, uri: Uri, label: String = "photo.jpg"): Result<ImageAttachment> = runCatching {
        val resolver = context.contentResolver
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, boundsOpts) }
        val origW = boundsOpts.outWidth.coerceAtLeast(1)
        val origH = boundsOpts.outHeight.coerceAtLeast(1)
        var sampleSize = 1
        while (max(origW / sampleSize, origH / sampleSize) > MAX_DIMENSION_PX * 2) sampleSize *= 2

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val rawBitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
            ?: throw IllegalStateException("Could not read image.")

        val maxSide = max(rawBitmap.width, rawBitmap.height)
        val scaled = if (maxSide > MAX_DIMENSION_PX) {
            val scale = MAX_DIMENSION_PX.toFloat() / maxSide.toFloat()
            val m = Matrix().apply { postScale(scale, scale) }
            Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, m, true).also {
                if (it != rawBitmap) rawBitmap.recycle()
            }
        } else rawBitmap

        val baos = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, baos)
        val bytes = baos.toByteArray()
        val finalW = scaled.width
        val finalH = scaled.height
        scaled.recycle()

        ImageAttachment(
            id = UUID.randomUUID().toString(),
            base64Jpeg = Base64.encodeToString(bytes, Base64.NO_WRAP),
            mimeType = "image/jpeg",
            width = finalW,
            height = finalH,
            approxBytes = bytes.size,
            label = label
        )
    }
}

/**
 * User-initiated Android SpeechRecognizer wrapper supporting EN and IT locales.
 * Never listens silently in the background or auto-sends transcripts.
 */
class VoiceInputHelper(
    private val context: Context,
    private val onPartial: (String) -> Unit,
    private val onFinal: (String) -> Unit,
    private val onError: (String) -> Unit,
    private val onListeningChanged: (Boolean) -> Unit
) {
    private var recognizer: SpeechRecognizer? = null

    fun isAvailable(): Boolean = SpeechRecognizer.isRecognitionAvailable(context)

    fun start(language: AppLanguage) {
        if (!isAvailable()) {
            onError(
                tr(
                    language,
                    "Speech recognition is unavailable on this device.",
                    "Riconoscimento vocale non disponibile su questo dispositivo."
                )
            )
            return
        }
        stop()
        val sr = SpeechRecognizer.createSpeechRecognizer(context)
        recognizer = sr
        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) { onListeningChanged(true) }
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { onListeningChanged(false) }
            override fun onError(error: Int) {
                onListeningChanged(false)
                val msg = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> tr(language, "Audio recording error", "Errore di registrazione audio")
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> tr(language, "Microphone permission required", "Permesso microfono richiesto")
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> tr(language, "Speech service needs network", "Il servizio vocale richiede la rete")
                    SpeechRecognizer.ERROR_NO_MATCH -> tr(language, "No speech detected, try again.", "Nessun audio riconosciuto, riprova.")
                    else -> "${tr(language, "Voice input error", "Errore input vocale")} ($error)"
                }
                onError(msg)
            }
            override fun onResults(results: Bundle?) {
                onListeningChanged(false)
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val best = matches?.firstOrNull()?.trim().orEmpty()
                if (best.isNotEmpty()) onFinal(best)
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val best = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull().orEmpty()
                if (best.isNotEmpty()) onPartial(best)
            }
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, language.bcp47Tag)
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
        }
        sr.startListening(intent)
    }

    fun stop() {
        runCatching { recognizer?.stopListening() }
        runCatching { recognizer?.destroy() }
        recognizer = null
        onListeningChanged(false)
    }
}

/** Optional Android TextToSpeech helper for reading tutor explanations aloud. */
class TutorSpeechHelper(context: Context) {
    private var ready = false
    private var tts: TextToSpeech? = TextToSpeech(context.applicationContext) { status ->
        ready = status == TextToSpeech.SUCCESS
    }

    fun speak(text: String, language: AppLanguage, speed: Float = 1.0f) {
        if (!ready) return
        val clean = text
            .replace(Regex("\\\\[()\\[\\]]"), " ")
            .replace(Regex("```[\\s\\S]*?```"), " code block omitted ")
            .replace(Regex("[*_`#]+"), " ")
            .trim()
        tts?.language = Locale.forLanguageTag(language.bcp47Tag)
        tts?.setSpeechRate(speed.coerceIn(0.6f, 1.8f))
        tts?.speak(clean.take(3000), TextToSpeech.QUEUE_FLUSH, null, "ml_forge_tts")
    }

    fun stop() {
        tts?.stop()
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }
}
