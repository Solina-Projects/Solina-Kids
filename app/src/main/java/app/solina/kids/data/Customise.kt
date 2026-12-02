package app.solina.kids.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Customise — Solina principle: every section is customizable.
 * All settings live in DataStore ("solina_kids_customise") and survive
 * app restarts; changes apply instantly across the whole app.
 */

private val Context.customiseDataStore: DataStore<Preferences> by preferencesDataStore(name = "solina_kids_customise")

enum class AppFont(val key: String) {
    VAZIRMATN("vazirmatn"), // Persian/Arabic default
    ROUND("round"),         // round kid font for English (Baloo 2)
    SYSTEM("system"),       // device default font
}

enum class FontSize(val key: String, val scale: Float) {
    SMALL("small", 0.85f),
    MEDIUM("medium", 1.0f),
    LARGE("large", 1.15f),
    EXTRA_LARGE("xlarge", 1.3f),
}

enum class AppTheme(val key: String) {
    PURPLE("purple"), // Solina default
    BLUE("blue"),
    GREEN("green"),
    PINK("pink"),
    ORANGE("orange"),
    DARK("dark"),
}

/** Accent colour choices (overrides the theme's primary). "default" = theme's own. */
enum class AccentColor(val key: String, val color: Color) {
    DEFAULT("default", Color(0xFF7C4DFF)),
    PURPLE("purple", Color(0xFF7C4DFF)),
    BLUE("blue", Color(0xFF1E88E5)),
    GREEN("green", Color(0xFF2E9E5B)),
    PINK("pink", Color(0xFFE91E63)),
    ORANGE("orange", Color(0xFFEF6C00)),
    YELLOW("yellow", Color(0xFFFFC93C)),
}

/** Background choices. "default" = the theme's own background. */
enum class AppBackground(val key: String, val color: Color) {
    DEFAULT("default", Color(0xFFF6F1FF)),
    WHITE("white", Color.White),
    CREAM("cream", Color(0xFFFFF8E7)),
    DARK("dark", Color(0xFF121212)),
}

/** The seven home sections that can each have their own card colour + icon. */
enum class SectionKey(val key: String) {
    READING("reading"),
    WRITING("writing"),
    MATH("math"),
    BRAIN("brain"),
    STORIES("stories"),
    RELIGIOUS("religious"),
    DRAWING("drawing"),
}

/** Card colour palette offered per section. */
val SECTION_COLORS: List<Color> = listOf(
    Color(0xFF7C4DFF), // purple
    Color(0xFF1E88E5), // blue
    Color(0xFF2E9E5B), // green
    Color(0xFFEF6C00), // orange
    Color(0xFFE91E63), // pink
    Color(0xFF00897B), // teal
)

val DEFAULT_SECTION_COLORS: Map<SectionKey, Color> = mapOf(
    SectionKey.READING to Color(0xFF7C4DFF),
    SectionKey.WRITING to Color(0xFF2E9E5B),
    SectionKey.MATH to Color(0xFFEF6C00),
    SectionKey.BRAIN to Color(0xFF1E88E5),
    SectionKey.STORIES to Color(0xFFE91E63),
    SectionKey.RELIGIOUS to Color(0xFF00897B),
    SectionKey.DRAWING to Color(0xFFFF8A3C),
)

data class CustomiseSettings(
    val font: AppFont = AppFont.VAZIRMATN,
    val fontSize: FontSize = FontSize.MEDIUM,
    val bold: Boolean = false,
    val theme: AppTheme = AppTheme.PURPLE,
    val accent: AccentColor = AccentColor.DEFAULT,
    val background: AppBackground = AppBackground.DEFAULT,
    val soundEnabled: Boolean = true,
    val musicEnabled: Boolean = false,
    val animationsEnabled: Boolean = true,
    /** Speaking speed: 0.75 slow, 1.0 normal, 1.25 fast. */
    val speechRate: Float = 1.0f,
    val sectionColors: Map<SectionKey, Color> = DEFAULT_SECTION_COLORS,
    val sectionIcons: Map<SectionKey, Int> = emptyMap(), // section -> icon choice index (0..2)
)

class CustomiseStore(private val context: Context) {

    private val fontKey = stringPreferencesKey("font")
    private val fontSizeKey = stringPreferencesKey("font_size")
    private val boldKey = booleanPreferencesKey("bold")
    private val themeKey = stringPreferencesKey("theme")
    private val accentKey = stringPreferencesKey("accent")
    private val backgroundKey = stringPreferencesKey("background")
    private val soundKey = booleanPreferencesKey("sound")
    private val musicKey = booleanPreferencesKey("music")
    private val animationsKey = booleanPreferencesKey("animations")
    private val speechRateKey = androidx.datastore.preferences.core.floatPreferencesKey("speech_rate")
    private fun sectionColorKey(section: SectionKey) =
        intPreferencesKey("section_color_${section.key}")
    private fun sectionIconKey(section: SectionKey) =
        intPreferencesKey("section_icon_${section.key}")

    val settingsFlow: Flow<CustomiseSettings> = context.customiseDataStore.data.map { prefs ->
        val colors = SectionKey.entries.associateWith { section ->
            val argb = prefs[sectionColorKey(section)]
            if (argb != null) Color(argb) else DEFAULT_SECTION_COLORS.getValue(section)
        }
        val icons = SectionKey.entries.associateWith { section ->
            prefs[sectionIconKey(section)] ?: 0
        }
        CustomiseSettings(
            font = AppFont.entries.firstOrNull { it.key == prefs[fontKey] } ?: AppFont.VAZIRMATN,
            fontSize = FontSize.entries.firstOrNull { it.key == prefs[fontSizeKey] } ?: FontSize.MEDIUM,
            bold = prefs[boldKey] ?: false,
            theme = AppTheme.entries.firstOrNull { it.key == prefs[themeKey] } ?: AppTheme.PURPLE,
            accent = AccentColor.entries.firstOrNull { it.key == prefs[accentKey] } ?: AccentColor.DEFAULT,
            background = AppBackground.entries.firstOrNull { it.key == prefs[backgroundKey] } ?: AppBackground.DEFAULT,
            soundEnabled = prefs[soundKey] ?: true,
            musicEnabled = prefs[musicKey] ?: false,
            animationsEnabled = prefs[animationsKey] ?: true,
            speechRate = prefs[speechRateKey] ?: 1.0f,
            sectionColors = colors,
            sectionIcons = icons,
        )
    }

    suspend fun setFont(font: AppFont) {
        context.customiseDataStore.edit { it[fontKey] = font.key }
    }

    suspend fun setFontSize(size: FontSize) {
        context.customiseDataStore.edit { it[fontSizeKey] = size.key }
    }

    suspend fun setBold(bold: Boolean) {
        context.customiseDataStore.edit { it[boldKey] = bold }
    }

    suspend fun setTheme(theme: AppTheme) {
        context.customiseDataStore.edit { it[themeKey] = theme.key }
    }

    suspend fun setAccent(accent: AccentColor) {
        context.customiseDataStore.edit { it[accentKey] = accent.key }
    }

    suspend fun setBackground(background: AppBackground) {
        context.customiseDataStore.edit { it[backgroundKey] = background.key }
    }

    suspend fun setSound(enabled: Boolean) {
        context.customiseDataStore.edit { it[soundKey] = enabled }
    }

    suspend fun setMusic(enabled: Boolean) {
        context.customiseDataStore.edit { it[musicKey] = enabled }
    }

    suspend fun setAnimations(enabled: Boolean) {
        context.customiseDataStore.edit { it[animationsKey] = enabled }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.customiseDataStore.edit { it[speechRateKey] = rate }
    }

    suspend fun setSectionColor(section: SectionKey, color: Color) {
        context.customiseDataStore.edit {
            it[sectionColorKey(section)] = color.toArgb()
        }
    }

    suspend fun setSectionIcon(section: SectionKey, iconIndex: Int) {
        context.customiseDataStore.edit { it[sectionIconKey(section)] = iconIndex }
    }

    /** Back to Solina defaults. */
    suspend fun resetToDefaults() {
        context.customiseDataStore.edit { prefs ->
            prefs.clear()
        }
    }
}
