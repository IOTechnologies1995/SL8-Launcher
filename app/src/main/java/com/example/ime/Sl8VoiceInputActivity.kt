package com.example.ime

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

object Sl8VoiceBus {
    private val _results = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val results: SharedFlow<String> = _results.asSharedFlow()

    private val _listening = MutableStateFlow(false)
    val listening: StateFlow<Boolean> = _listening.asStateFlow()

    fun emitResult(text: String) {
        val clean = text.trim()
        if (clean.isNotEmpty()) {
            _results.tryEmit(clean)
        }
    }

    fun setListening(active: Boolean) {
        _listening.value = active
    }
}

class Sl8SpeechController(
    private val context: Context,
    private val onListeningChanged: (Boolean) -> Unit,
    private val onFinalText: (String) -> Unit,
    private val onErrorOrUnavailable: () -> Unit,
    private val onErrorCode: ((Int) -> Unit)? = null
) {
    private var recognizer: SpeechRecognizer? = null

    fun hasRecordAudioPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun start(): Boolean {
        if (!hasRecordAudioPermission() || !SpeechRecognizer.isRecognitionAvailable(context)) {
            onListeningChanged(false)
            onErrorOrUnavailable()
            return false
        }

        stop()
        val sr = runCatching { SpeechRecognizer.createSpeechRecognizer(context) }.getOrNull()
        if (sr == null) {
            onListeningChanged(false)
            onErrorOrUnavailable()
            return false
        }

        sr.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                onListeningChanged(true)
            }

            override fun onBeginningOfSpeech() = Unit
            override fun onRmsChanged(rmsdB: Float) = Unit
            override fun onBufferReceived(buffer: ByteArray?) = Unit
            override fun onEndOfSpeech() {
                onListeningChanged(false)
            }

            override fun onError(error: Int) {
                onListeningChanged(false)
                destroy()
                onErrorCode?.invoke(error)
            }

            override fun onResults(results: Bundle?) {
                onListeningChanged(false)
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val text = matches?.firstOrNull().orEmpty().trim()
                if (text.isNotEmpty()) {
                    onFinalText(text)
                } else {
                    onErrorCode?.invoke(SpeechRecognizer.ERROR_NO_MATCH)
                }
                destroy()
            }

            override fun onPartialResults(partialResults: Bundle?) = Unit
            override fun onEvent(eventType: Int, params: Bundle?) = Unit
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        return runCatching {
            onListeningChanged(true)
            recognizer = sr
            sr.startListening(intent)
            true
        }.getOrElse {
            onListeningChanged(false)
            destroy()
            onErrorOrUnavailable()
            false
        }
    }

    fun stop() {
        runCatching { recognizer?.stopListening() }
        destroy()
        onListeningChanged(false)
    }

    fun destroy() {
        runCatching { recognizer?.destroy() }
        recognizer = null
    }
}

/**
 * Lightweight translucent Activity launched when Voice-to-Text is triggered from the system IME
 * without RECORD_AUDIO permission yet or when external system speech UI is needed.
 */
class Sl8VoiceInputActivity : ComponentActivity() {

    private var speechController: Sl8SpeechController? = null

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            beginSpeechCapture()
        } else {
            Sl8VoiceBus.setListening(false)
            finish()
        }
    }

    private val fallbackSpeechLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        Sl8VoiceBus.setListening(false)
        val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val text = matches?.firstOrNull().orEmpty()
        if (text.isNotBlank()) {
            Sl8VoiceBus.emitResult(text)
        }
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED
        ) {
            beginSpeechCapture()
        } else {
            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    private fun beginSpeechCapture() {
        val controller = Sl8SpeechController(
            context = this,
            onListeningChanged = { active ->
                Sl8VoiceBus.setListening(active)
            },
            onFinalText = { text ->
                Sl8VoiceBus.emitResult(text)
                Sl8VoiceBus.setListening(false)
                finish()
            },
            onErrorOrUnavailable = {
                launchRecognizerFallback()
            },
            onErrorCode = {
                Sl8VoiceBus.setListening(false)
                finish()
            }
        )
        speechController = controller
        if (!controller.start()) {
            launchRecognizerFallback()
        }
    }

    private fun launchRecognizerFallback() {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, getString(com.example.R.string.keyboard_voice_title))
        }
        val launched = runCatching {
            fallbackSpeechLauncher.launch(intent)
            true
        }.getOrDefault(false)
        if (!launched) {
            Sl8VoiceBus.setListening(false)
            finish()
        }
    }

    override fun onDestroy() {
        speechController?.destroy()
        speechController = null
        Sl8VoiceBus.setListening(false)
        super.onDestroy()
    }
}
