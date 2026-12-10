package com.smarttrainer.app.platform

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.appcompat.app.AppCompatDelegate
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

enum class VoiceStatus { INITIALIZING, READY, LANGUAGE_MISSING, UNAVAILABLE }

/** Offline instructions through the device's Text-to-Speech engine (no paid services). */
@Singleton
class VoiceCoach @Inject constructor(@ApplicationContext private val context: Context) {
    private var tts: TextToSpeech? = null
    private val _status = MutableStateFlow(VoiceStatus.INITIALIZING)
    val status: StateFlow<VoiceStatus> = _status
    var enabled = true
    var rate = 1f
    var volume = 1f

    fun ensureInit() {
        if (tts != null) return
        tts = TextToSpeech(context) { code ->
            if (code == TextToSpeech.SUCCESS) applyLocale() else _status.value = VoiceStatus.UNAVAILABLE
        }
    }

    fun currentLocale(): Locale =
        AppCompatDelegate.getApplicationLocales().get(0) ?: Locale.getDefault()

    fun applyLocale() {
        val t = tts ?: return
        val r = t.setLanguage(currentLocale())
        _status.value = if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) VoiceStatus.LANGUAGE_MISSING else VoiceStatus.READY
    }

    fun speak(text: String, flush: Boolean = true) {
        if (!enabled || text.isBlank()) return
        ensureInit()
        val t = tts ?: return
        if (_status.value != VoiceStatus.READY) return
        t.setSpeechRate(rate)
        val params = Bundle().apply { putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, volume) }
        t.speak(text, if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD, params, text.hashCode().toString())
    }

    fun shutdown() { tts?.shutdown(); tts = null; _status.value = VoiceStatus.INITIALIZING }
}
