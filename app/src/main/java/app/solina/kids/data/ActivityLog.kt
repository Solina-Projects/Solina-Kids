package app.solina.kids.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

/**
 * Activity + technical log — Parent area only (behind the parent gate).
 *
 * What is logged (on-device only, NEVER sent automatically — child privacy):
 *  - Activity: finished lessons (section/grade/stage), stars earned,
 *    quiz results, stories read, brain games played, play duration,
 *    purchases made, settings changed.
 *  - Technical: app errors and important events (failed purchase, audio
 *    error) for debugging — parent / developer only, simple and readable.
 *
 * Storage: DataStore file "solina_kids_log" on the device (JSON list,
 * max 500 events, oldest trimmed). Clear + export (share as text) buttons
 * are in the log screen. Export uses an in-app Share button, never a
 * screenshot. Child profiles: Phase 1 has one profile ("child1");
 * the [child] field is already stored so filtering by child works when
 * more profiles are added.
 */

private val Context.logDataStore: DataStore<Preferences> by preferencesDataStore(name = "solina_kids_log")

private const val MAX_EVENTS = 500

enum class LogKind(val key: String) {
    LESSON("lesson"),
    QUIZ("quiz"),
    STARS("stars"),
    STORY("story"),
    BRAIN("brain"),
    PURCHASE("purchase"),
    SETTINGS("settings"),
    PLAY_TIME("play_time"),
    ERROR("error"),
    TECH("tech"),
}

data class LogEvent(
    val timeMillis: Long,
    val kind: LogKind,
    val section: String, // reading/writing/math/brain/stories/religious/store/settings/app
    val detail: String,
    val stars: Int = 0,
    val child: String = "child1",
)

class ActivityLogStore(private val context: Context) {

    private val eventsKey = stringPreferencesKey("events_json")

    val eventsFlow: Flow<List<LogEvent>> = context.logDataStore.data.map { prefs ->
        parse(prefs[eventsKey] ?: "[]")
    }

    suspend fun log(
        kind: LogKind,
        section: String,
        detail: String,
        stars: Int = 0,
        child: String = "child1",
    ) {
        context.logDataStore.edit { prefs ->
            val current = parse(prefs[eventsKey] ?: "[]").toMutableList()
            current.add(0, LogEvent(System.currentTimeMillis(), kind, section, detail, stars, child))
            val trimmed = current.take(MAX_EVENTS)
            prefs[eventsKey] = serialize(trimmed)
        }
    }

    /** Technical events (errors, important app events). */
    suspend fun logTech(section: String, detail: String) {
        log(LogKind.TECH, section, detail)
    }

    suspend fun logError(section: String, detail: String) {
        log(LogKind.ERROR, section, detail)
    }

    suspend fun clear() {
        context.logDataStore.edit { it[eventsKey] = "[]" }
    }

    /** Plain-text export for the Share button. */
    fun exportText(events: List<LogEvent>): String {
        val sb = StringBuilder()
        sb.append("Solina Kids — Log\n")
        val format = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
        for (e in events) {
            sb.append(format.format(java.util.Date(e.timeMillis)))
            sb.append("  [").append(e.kind.key).append("]")
            sb.append("  (").append(e.section).append(")")
            if (e.stars > 0) sb.append("  ★").append(e.stars)
            sb.append("  ").append(e.detail).append("\n")
        }
        return sb.toString()
    }

    private fun parse(json: String): List<LogEvent> {
        return try {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val o = arr.getJSONObject(i)
                LogEvent(
                    timeMillis = o.optLong("t"),
                    kind = LogKind.entries.firstOrNull { it.key == o.optString("k") } ?: LogKind.TECH,
                    section = o.optString("s"),
                    detail = o.optString("d"),
                    stars = o.optInt("st"),
                    child = o.optString("c", "child1"),
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun serialize(events: List<LogEvent>): String {
        val arr = JSONArray()
        for (e in events) {
            arr.put(
                JSONObject().apply {
                    put("t", e.timeMillis)
                    put("k", e.kind.key)
                    put("s", e.section)
                    put("d", e.detail)
                    put("st", e.stars)
                    put("c", e.child)
                },
            )
        }
        return arr.toString()
    }
}
