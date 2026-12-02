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
    private var currentLanguage: AppLanguage = AppLanguage.FA
    private var mediaPlayer: MediaPlayer? = null

    /** Speaking speed: 0.75 slow, 1.0 normal, 1.25 fast. */
    var rate: Float = 1.0f

    /** False = sound switched off in Customise (mute everything). */
    var enabled: Boolean = true

    private fun ensureTts(language: AppLanguage, onReady: () -> Unit) {
        if (tts == null || currentLanguage != language) {
            tts?.shutdown()
            currentLanguage = language
            tts = TextToSpeech(context) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    tts?.language = localeFor(language)
                    tts?.setSpeechRate(rate)
                    onReady()
                }
            }
        } else {
            tts?.setSpeechRate(rate)
            onReady()
        }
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
        mediaPlayer?.stop()
    }

    fun shutdown() {
        tts?.shutdown()
        tts = null
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
