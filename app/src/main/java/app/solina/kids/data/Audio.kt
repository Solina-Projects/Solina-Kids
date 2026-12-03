package app.solina.kids.data

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * Audio engine — pronunciation in all 3 languages.
 *
 * Phase 1 voice = Android TextToSpeech in the right language
 * (fa / ar / en), with speed control and repeat.
 *
 * Recorded native-speaker audio replaces TTS WITHOUT changing the UI:
 * put `audio/{lang}/{id}.mp3` in assets (e.g. `audio/fa/letter_a.mp3`,
 * `audio/en/apple.mp3`); [AudioEngine.speakAsset] plays the file when it
 * exists and falls back to TTS when it does not. UI code only calls
 * [AudioEngine.speak] / [speakAsset] — it never knows which backend spoke.
 */

fun localeFor(language: AppLanguage): Locale = when (language) {
    AppLanguage.FA -> Locale("fa", "IR")
    AppLanguage.AR -> Locale("ar")
    AppLanguage.EN -> Locale.US
}

class AudioEngine(private val context: Context) {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var voiceMissing = false
    private var currentLanguage: AppLanguage = AppLanguage.FA
    private var mediaPlayer: MediaPlayer? = null

    /** The latest speak request that arrived while the engine was still starting. */
    private var pending: (() -> Unit)? = null

    /**
     * Called (main thread) once per language per app run when this phone has
     * no voice for it — e.g. Persian TTS data is not installed. Without this
     * a pre-reader would just hear silence and think the app is broken.
     */
    var onVoiceMissing: ((AppLanguage) -> Unit)? = null

    /** Speaking speed: 0.75 slow, 1.0 normal, 1.25 fast. */
    var rate: Float = 1.0f

    /** False = sound switched off in Customise (mute everything). */
    var enabled: Boolean = true

    private fun ensureTts(language: AppLanguage, onReady: () -> Unit) {
        if (tts == null || currentLanguage != language) {
            tts?.shutdown()
            ttsReady = false
            voiceMissing = false
            currentLanguage = language
            pending = onReady
            tts = TextToSpeech(context) { status -> onTtsInit(language, status) }
        } else if (ttsReady) {
            tts?.setSpeechRate(rate)
            onReady()
        } else if (!voiceMissing) {
            // Engine still starting: remember only the latest request.
            pending = onReady
        }
    }

    private fun onTtsInit(language: AppLanguage, status: Int) {
        if (language != currentLanguage) return // language switched meanwhile
        val engine = tts ?: return
        if (status != TextToSpeech.SUCCESS) {
            voiceMissing = true
            reportMissing(language)
            return
        }
        val result = engine.setLanguage(localeFor(language))
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
            voiceMissing = true
            pending = null
            reportMissing(language)
            return
        }
        engine.setSpeechRate(rate)
        ttsReady = true
        pending?.invoke()
        pending = null
    }

    private fun reportMissing(language: AppLanguage) {
        if (reportedMissing.add(language)) onVoiceMissing?.invoke(language)
    }

    /** Speak any text with TTS in the given language. */
    fun speak(text: String, language: AppLanguage, utteranceId: String = "solina") {
        if (!enabled) return
        ensureTts(language) {
            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
        }
    }

    /** Speak again (repeat button). */
    fun repeat(text: String, language: AppLanguage) = speak(text, language)

    /**
     * Play a recorded file from assets when it exists, else TTS fallback.
     * Asset path: `audio/{lang}/{id}.mp3` (id e.g. "letter_a", "story_bird").
     */
    fun speakAsset(assetId: String, fallbackText: String, language: AppLanguage) {
        if (!enabled) return
        val assetPath = "audio/${language.code}/$assetId.mp3"
        try {
            context.assets.openFd(assetPath).use { fd ->
                mediaPlayer?.release()
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(fd.fileDescriptor, fd.startOffset, fd.length)
                    prepare()
                    start()
                }
                return
            }
        } catch (_: Exception) {
            // No recorded file yet — fall back to TTS.
        }
        speak(fallbackText, language)
    }

    fun stop() {
        tts?.stop()
        try {
            mediaPlayer?.stop()
        } catch (_: IllegalStateException) {
            // Player already finished or released — nothing to stop.
        }
    }

    fun shutdown() {
        tts?.shutdown()
        tts = null
        mediaPlayer?.release()
        mediaPlayer = null
        ttsReady = false
        pending = null
    }

    private companion object {
        /** Languages already reported as missing in this app run (main thread only). */
        val reportedMissing = mutableSetOf<AppLanguage>()
    }
}
