package app.solina.kids.ui

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AudioEngine
import app.solina.kids.data.stringsFor

/**
 * Shared spoken-audio helper, backed by [AudioEngine].
 * Every instruction in the app is spoken (essential for pre-readers —
 * Danak is fully voiced). Phase-1 voice is TTS; recorded native-speaker
 * files replace it later through AudioEngine without touching the UI.
 *
 * [enabled] = the sound switch in Customise (false = mute everything).
 * [rate] = speaking speed (0.75 slow / 1.0 normal / 1.25 fast).
 */
@Composable
fun rememberSpeech(
    language: AppLanguage,
    enabled: Boolean = true,
    rate: Float = 1.0f,
): (String) -> Unit {
    val context = LocalContext.current
    val engine = remember {
        AudioEngine(context).also { audio ->
            audio.onVoiceMissing = { lang ->
                Toast.makeText(context, stringsFor(lang).ttsMissing, Toast.LENGTH_LONG).show()
            }
        }
    }
    DisposableEffect(engine) { onDispose { engine.shutdown() } }
    return { text ->
        engine.enabled = enabled
        engine.rate = rate
        engine.speak(text, language)
    }
}
