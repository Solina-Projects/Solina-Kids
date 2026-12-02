package app.solina.kids.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import app.solina.kids.R
import app.solina.kids.data.AccentColor
import app.solina.kids.data.AppBackground
import app.solina.kids.data.AppFont
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AppTheme
import app.solina.kids.data.CustomiseSettings

val SolinaPurple = Color(0xFF7C4DFF)
val SolinaPurpleDark = Color(0xFF5E35B1)
val SolinaPink = Color(0xFFFF6EC7)
val SolinaYellow = Color(0xFFFFC93C)
val SolinaGreen = Color(0xFF2ECC71)
val SolinaBlue = Color(0xFF40C4FF)
val SolinaOrange = Color(0xFFFF8A3C)
val SolinaBackground = Color(0xFFF6F1FF)

val Vazirmatn = FontFamily(Font(R.font.vazirmatn, FontWeight.Normal))
val BalooRound = FontFamily(Font(R.font.baloo2, FontWeight.Normal))

/**
 * Font per language (Solina Persian-first rule):
 *  - FA / AR → Vazirmatn (correct Arabic-script joining, kid-friendly)
 *  - EN → Baloo 2, the round kid font
 * The user's explicit choice wins, except the default (Vazirmatn) follows
 * the language: Vazirmatn for FA/AR, Baloo 2 for EN.
 */
private fun fontFamilyFor(font: AppFont, language: AppLanguage): FontFamily = when (font) {
    AppFont.VAZIRMATN -> if (language == AppLanguage.EN) BalooRound else Vazirmatn
    AppFont.ROUND -> BalooRound
    AppFont.SYSTEM -> FontFamily.Default
}

private fun solinaTypography(family: FontFamily, scale: Float, bold: Boolean): Typography {
    val bodyWeight = if (bold) FontWeight.Bold else FontWeight.Normal
    fun s(base: Float) = (base * scale).sp
    return Typography(
        displayLarge = TextStyle(fontFamily = family, fontSize = s(48), fontWeight = FontWeight.Bold),
        displayMedium = TextStyle(fontFamily = family, fontSize = s(40), fontWeight = FontWeight.Bold),
        headlineLarge = TextStyle(fontFamily = family, fontSize = s(32), fontWeight = FontWeight.Bold),
        headlineMedium = TextStyle(fontFamily = family, fontSize = s(26), fontWeight = FontWeight.Bold),
        titleLarge = TextStyle(fontFamily = family, fontSize = s(22), fontWeight = FontWeight.Bold),
        titleMedium = TextStyle(fontFamily = family, fontSize = s(18), fontWeight = FontWeight.Bold),
        bodyLarge = TextStyle(fontFamily = family, fontSize = s(18), fontWeight = bodyWeight),
        bodyMedium = TextStyle(fontFamily = family, fontSize = s(16), fontWeight = bodyWeight),
        labelLarge = TextStyle(fontFamily = family, fontSize = s(16), fontWeight = FontWeight.Bold),
    )
}

/** Theme preset colours (primary + background). */
private fun presetColors(theme: AppTheme): Pair<Color, Color> = when (theme) {
    AppTheme.PURPLE -> SolinaPurple to SolinaBackground
    AppTheme.BLUE -> Color(0xFF1E88E5) to Color(0xFFEAF3FF)
    AppTheme.GREEN -> Color(0xFF2E9E5B) to Color(0xFFEAF7EE)
    AppTheme.PINK -> Color(0xFFE91E63) to Color(0xFFFDEFF3)
    AppTheme.ORANGE -> Color(0xFFEF6C00) to Color(0xFFFFF1E6)
    AppTheme.DARK -> SolinaPurple to Color(0xFF121212)
}

/**
 * Dynamic Solina theme — driven by Customise settings, applied instantly
 * across the whole app. Default = expressive purple + Vazirmatn.
 */
@Composable
fun SolinaKidsTheme(
    settings: CustomiseSettings = CustomiseSettings(),
    language: AppLanguage = AppLanguage.FA,
    content: @Composable () -> Unit,
) {
    val (presetPrimary, presetBackground) = presetColors(settings.theme)
    val primary = if (settings.accent == AccentColor.DEFAULT) presetPrimary else settings.accent.color
    val background = if (settings.background == AppBackground.DEFAULT) presetBackground else settings.background.color
    val dark = settings.theme == AppTheme.DARK || settings.background == AppBackground.DARK

    val colors = if (dark) {
        darkColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = primary.copy(alpha = 0.3f),
            onPrimaryContainer = Color.White,
            secondary = SolinaPink,
            onSecondary = Color.White,
            tertiary = SolinaYellow,
            background = background,
            onBackground = Color.White,
            surface = Color(0xFF1E1E1E),
            onSurface = Color.White,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE3D4FF),
            onPrimaryContainer = SolinaPurpleDark,
            secondary = SolinaPink,
            onSecondary = Color.White,
            tertiary = SolinaYellow,
            background = background,
            onBackground = Color(0xFF241A33),
            surface = Color.White,
            onSurface = Color(0xFF241A33),
        )
    }
    MaterialTheme(
        colorScheme = colors,
        typography = solinaTypography(
            fontFamilyFor(settings.font, language),
            settings.fontSize.scale,
            settings.bold,
        ),
        content = content,
    )
}
