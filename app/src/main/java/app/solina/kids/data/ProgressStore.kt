package app.solina.kids.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "solina_kids")

/** Subjects with a short key used in DataStore. */
enum class Subject(val key: String) {
    READING("reading"),
    WRITING("writing"),
    MATH("math"),
}

/**
 * Persists language choice, stars per subject/grade/lesson, and owned products.
 * Offline, no backend.
 *
 * SECURITY: owned purchases live in [SecureStore] (EncryptedSharedPreferences
 * backed by Android Keystore), NOT in this plain DataStore — a purchase must
 * never be forgeable by editing a plain file. Stars / progress are not
 * sensitive and stay here.
 */
class ProgressStore(private val context: Context) {

    /** Encrypted store for purchases + PIN + app-lock flag. */
    val secureStore = SecureStore(context)

    private val languageKey = stringPreferencesKey("language")
    private val screenshotsKey = booleanPreferencesKey("screenshots_allowed")
    private fun starsKey(subject: Subject, grade: Int, lesson: Int) =
        intPreferencesKey("stars_${subject.key}_${grade}_$lesson")
    private fun brainStarsKey(game: BrainGame, stage: Int) =
        intPreferencesKey("stars_brain_${game.key}_$stage")
    private fun storyChapterKey(storyId: String) =
        intPreferencesKey("story_chapter_$storyId")
    private fun storyStarsKey(storyId: String) =
        intPreferencesKey("stars_story_$storyId")
    private fun religiousStarsKey(kind: String, id: String) =
        intPreferencesKey("stars_religious_${kind}_$id")

    /** Null until the user picks a language for the first time. */
    val languageFlow: Flow<AppLanguage?> = context.dataStore.data.map { prefs ->
        prefs[languageKey]?.let { AppLanguage.fromCode(it) }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[languageKey] = language.code }
    }

    /**
     * Screenshots: OFF by default (forbidden = FLAG_SECURE on).
     * The parent can turn it ON in Parent Settings (behind the parent gate);
     * MainActivity applies the flag live, no app restart needed.
     */
    val screenshotsAllowedFlow: Flow<Boolean> =
        context.dataStore.data.map { prefs -> prefs[screenshotsKey] ?: false }

    suspend fun setScreenshotsAllowed(allowed: Boolean) {
        context.dataStore.edit { it[screenshotsKey] = allowed }
    }

    /**
     * Owned product IDs (grade packs + Unlock All).
     * Stored ENCRYPTED in SecureStore (Keystore). Purchases are only written
     * here from a real store callback (Play / Bazaar) — never from a local
     * flag alone.
     */
    val purchasedFlow: Flow<Set<String>> = secureStore.purchasedFlow

    suspend fun purchasedNow(): Set<String> = secureStore.purchasedNow()

    suspend fun addPurchase(productId: String) {
        secureStore.addPurchase(productId)
    }

    fun starsFlow(subject: Subject, grade: Int, lesson: Int): Flow<Int> =
        context.dataStore.data.map { prefs -> prefs[starsKey(subject, grade, lesson)] ?: 0 }

    /** Save the best stars only (never lower a previous result). */
    suspend fun saveStars(subject: Subject, grade: Int, lesson: Int, stars: Int) {
        context.dataStore.edit { prefs ->
            val key = starsKey(subject, grade, lesson)
            val old = prefs[key] ?: 0
            if (stars > old) prefs[key] = stars
        }
    }

    suspend fun starsFor(subject: Subject, grade: Int, lesson: Int): Int =
        context.dataStore.data.first()[starsKey(subject, grade, lesson)] ?: 0

    /**
     * Grade 0 is always open. A later grade opens when the previous grade's
     * first lesson is PASSED (>= 80% = 2 stars for reading/math, 1 star for
     * writing which is completion-based) — OR when its grade pack / Unlock All
     * is owned.
     */
    suspend fun isGradeUnlocked(subject: Subject, grade: Int): Boolean {
        if (grade == 0) return true
        val purchased = purchasedNow()
        if (isGradeOpen(purchased, grade)) return true
        val prefs = context.dataStore.data.first()
        val stars = prefs[starsKey(subject, grade - 1, 0)] ?: 0
        return passedStars(subject, stars)
    }

    /** A lesson is playable when it is free or its grade is bought. */
    suspend fun isLessonUnlocked(grade: Int, lesson: Int): Boolean {
        if (lesson < FREE_LESSONS) return true
        val purchased = purchasedNow()
        return isLessonUnlocked(purchased, grade, lesson)
    }

    // ---------- Brain games ----------

    suspend fun saveBrainStars(game: BrainGame, stage: Int, stars: Int) {
        context.dataStore.edit { prefs ->
            val key = brainStarsKey(game, stage)
            val old = prefs[key] ?: 0
            if (stars > old) prefs[key] = stars
        }
    }

    suspend fun brainStarsFor(game: BrainGame, stage: Int): Int =
        context.dataStore.data.first()[brainStarsKey(game, stage)] ?: 0

    fun brainStarsFlow(game: BrainGame, stage: Int): Flow<Int> =
        context.dataStore.data.map { prefs -> prefs[brainStarsKey(game, stage)] ?: 0 }

    // ---------- Stories ----------

    /** Last chapter read (bookmark / resume). */
    suspend fun saveStoryChapter(storyId: String, chapter: Int) {
        context.dataStore.edit { it[storyChapterKey(storyId)] = chapter }
    }

    fun storyChapterFlow(storyId: String): Flow<Int> =
        context.dataStore.data.map { prefs -> prefs[storyChapterKey(storyId)] ?: 0 }

    suspend fun saveStoryStars(storyId: String, stars: Int) {
        context.dataStore.edit { prefs ->
            val key = storyStarsKey(storyId)
            val old = prefs[key] ?: 0
            if (stars > old) prefs[key] = stars
        }
    }

    fun storyStarsFlow(storyId: String): Flow<Int> =
        context.dataStore.data.map { prefs -> prefs[storyStarsKey(storyId)] ?: 0 }

    // ---------- Religious ----------

    suspend fun saveReligiousStars(kind: String, id: String, stars: Int) {
        context.dataStore.edit { prefs ->
            val key = religiousStarsKey(kind, id)
            val old = prefs[key] ?: 0
            if (stars > old) prefs[key] = stars
        }
    }

    fun religiousStarsFlow(kind: String, id: String): Flow<Int> =
        context.dataStore.data.map { prefs -> prefs[religiousStarsKey(kind, id)] ?: 0 }

    /** Total stars across everything — feeds the garden collection on Home. */
    val totalStarsFlow: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs.asMap().entries
            .filter { (key, _) -> key.name.startsWith("stars_") }
            .sumOf { (_, value) -> (value as? Int) ?: 0 }
    }

    private val placementKey = intPreferencesKey("placement_math_grade")

    /** Suggested starting grade from the placement test; null = never taken. */
    val placementFlow: Flow<Int?> = context.dataStore.data.map { it[placementKey] }

    suspend fun savePlacement(grade: Int) {
        context.dataStore.edit { it[placementKey] = grade }
    }

    /** Lessons worth repeating (1-2 stars), for the Home "review" card. */
    val weakLessonsFlow: Flow<List<WeakLesson>> = context.dataStore.data.map { prefs ->
        pickReviewLessons(
            prefs.asMap().entries.mapNotNull { (key, value) ->
                (value as? Int)?.let { parseStarsKey(key.name, it) }
            },
        )
    }

    // ---------- Drawing (free, no payment lock) ----------

    private val drawingStarsKey = intPreferencesKey("stars_drawing_total")

    /** A saved drawing earns a star (feeds the garden too). */
    suspend fun addDrawingStar() {
        context.dataStore.edit { prefs ->
            prefs[drawingStarsKey] = (prefs[drawingStarsKey] ?: 0) + 1
        }
    }

    fun drawingStarsFlow(): Flow<Int> =
        context.dataStore.data.map { prefs -> prefs[drawingStarsKey] ?: 0 }
}

/** Lesson counts as passed for unlocking the next grade. */
fun passedStars(subject: Subject, stars: Int): Boolean = when (subject) {
    Subject.WRITING -> stars >= 1 // completion-based
    Subject.READING, Subject.MATH -> stars >= 2 // >= 80% correct
}
