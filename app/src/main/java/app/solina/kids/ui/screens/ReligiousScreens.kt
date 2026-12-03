package app.solina.kids.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.solina.kids.data.ActivityLogStore
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AppStrings
import app.solina.kids.data.LogKind
import app.solina.kids.data.ProgressStore
import app.solina.kids.data.QuranSurah
import app.solina.kids.data.ReligiousBook
import app.solina.kids.data.duaName
import app.solina.kids.data.duaTranslation
import app.solina.kids.data.duaWhen
import app.solina.kids.data.ethicsQuestionOptions
import app.solina.kids.data.ethicsQuestionText
import app.solina.kids.data.ethicsQuestions
import app.solina.kids.data.mafatihDuas
import app.solina.kids.data.nahjWisdoms
import app.solina.kids.data.prayerSteps
import app.solina.kids.data.prophetStories
import app.solina.kids.data.prophetStoryText
import app.solina.kids.data.prophetStoryTitle
import app.solina.kids.data.quranSurahName
import app.solina.kids.data.quranSurahs
import app.solina.kids.data.quranVerseTranslation
import app.solina.kids.data.religiousBooks
import app.solina.kids.data.ritualDesc
import app.solina.kids.data.ritualTitle
import app.solina.kids.data.wisdomExplanation
import app.solina.kids.data.wisdomTranslation
import app.solina.kids.data.wuduSteps
import app.solina.kids.ui.MascotBubble
import app.solina.kids.ui.MascotMood
import app.solina.kids.ui.components.KidButton
import app.solina.kids.ui.components.KidTopBar
import app.solina.kids.ui.components.StarRow
import app.solina.kids.ui.rememberSpeech
import app.solina.kids.ui.theme.SolinaGreen
import app.solina.kids.ui.theme.SolinaPurple
import kotlinx.coroutines.launch

/**
 * Religious section — education + access to texts, fully offline.
 * Arabic text is NEVER edited and is always shown RTL, even in EN mode.
 * Translations: FA = Ansarian (Quran) / our simple wording (Nahj, duas),
 * EN = simple English meaning. AR needs no translation of Arabic text.
 * A 4th book = one entry in [religiousBooks] + its data.
 */

@Composable
fun ReligiousHomeScreen(
    s: AppStrings,
    language: AppLanguage,
    onBook: (ReligiousBook) -> Unit,
    onWudu: () -> Unit,
    onPrayer: () -> Unit,
    onProphets: () -> Unit,
    onEthics: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        KidTopBar("🕌 ${s.religious}", onBack)
        Text(s.religiousDesc, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(12.dp))
        religiousBooks.forEach { book ->
            val (emoji, title) = when (book) {
                ReligiousBook.QURAN -> "📖" to s.quran
                ReligiousBook.NAHJ -> "📜" to s.nahj
                ReligiousBook.MAFATIH -> "🤲" to s.mafatih
            }
            Card(
                onClick = { onBook(book) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            ) {
                Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(emoji, fontSize = 36.sp)
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        listOf(
            "💧" to s.wudu to onWudu,
            "🙏" to s.prayer to onPrayer,
            "🌙" to s.prophetStories to onProphets,
            "💛" to s.ethics to onEthics,
        ).forEach { (pair, action) ->
            val (emoji, title) = pair
            Card(
                onClick = action,
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F1FF)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Row(modifier = Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(emoji, fontSize = 32.sp)
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(start = 12.dp),
                    )
                }
            }
        }
    }
}

// ---------- Quran ----------

@Composable
fun QuranListScreen(
    s: AppStrings,
    language: AppLanguage,
    onSurah: (QuranSurah) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        KidTopBar("📖 ${s.quran}", onBack)
        Text(s.source, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(12.dp))
        quranSurahs.forEach { surah ->
            Card(
                onClick = { onSurah(surah) },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(surah.nameAr, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        quranSurahName(surah, language),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

@Composable
fun QuranReaderScreen(
    s: AppStrings,
    language: AppLanguage,
    surah: QuranSurah,
    store: ProgressStore,
    logStore: ActivityLogStore,
    soundEnabled: Boolean,
    speechRate: Float,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    // Quran is always recited in Arabic, whatever the app language is.
    val speakArabic = rememberSpeech(AppLanguage.AR, soundEnabled, speechRate)
    var memorizeMode by remember { mutableStateOf(false) }
    var revealed by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var memorized by remember { mutableStateOf(false) }
    val stars by store.religiousStarsFlow("quran", surah.number.toString()).collectAsState(initial = 0)

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        KidTopBar("📖 ${quranSurahName(surah, language)}", onBack)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { memorizeMode = !memorizeMode },
                shape = RoundedCornerShape(16.dp),
            ) { Text(if (memorizeMode) s.showVerse else s.memorize) }
        }
        Spacer(Modifier.height(12.dp))
        surah.verses.forEachIndexed { idx, verse ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val hidden = memorizeMode && idx !in revealed
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = if (hidden) "• • •" else verse.arabic,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (hidden) {
                        TextButton2(s.showVerse) { revealed = revealed + idx }
                    } else {
                        quranVerseTranslation(verse, language)?.let { translation ->
                            Spacer(Modifier.height(6.dp))
                            Text(translation, style = MaterialTheme.typography.bodyLarge)
                        }
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { speakArabic(verse.arabic) },
                            shape = RoundedCornerShape(16.dp),
                        ) { Text("🔊 ${s.listen}") }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        StarRow(stars)
        Spacer(Modifier.height(8.dp))
        KidButton(
            text = "⭐ ${s.iMemorized}",
            onClick = {
                if (memorized) return@KidButton
                memorized = true
                scope.launch {
                    store.saveReligiousStars("quran", surah.number.toString(), 3)
                    logStore.log(
                        LogKind.STARS, "religious",
                        "${s.quran} — ${quranSurahName(surah, language)} — ${s.iMemorized}",
                        stars = 3,
                    )
                }
            },
        )
    }
}

@Composable
private fun TextButton2(text: String, onClick: () -> Unit) {
    androidx.compose.material3.TextButton(onClick = onClick) { Text(text) }
}

// ---------- Nahj al-Balagha ----------

@Composable
fun NahjListScreen(s: AppStrings, language: AppLanguage, onBack: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        KidTopBar("📜 ${s.nahj}", onBack)
        nahjWisdoms.forEach { wisdom ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            wisdom.arabic,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(wisdomTranslation(wisdom, language), style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(4.dp))
                    Text(wisdomExplanation(wisdom, language), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))
                    Text(wisdom.source, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

// ---------- Mafatih al-Jinan ----------

@Composable
fun MafatihListScreen(s: AppStrings, language: AppLanguage, onBack: () -> Unit) {
    val speakArabic = rememberSpeech(AppLanguage.AR, true, 1.0f)
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        KidTopBar("🤲 ${s.mafatih}", onBack)
        mafatihDuas.forEach { dua ->
            Card(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(duaName(dua, language), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(duaWhen(dua, language), style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            dua.arabic,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    duaTranslation(dua, language)?.let { translation ->
                        Spacer(Modifier.height(8.dp))
                        Text(translation, style = MaterialTheme.typography.bodyLarge)
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { speakArabic(dua.arabic) },
                        shape = RoundedCornerShape(16.dp),
                    ) { Text("🔊 ${s.listen}") }
                }
            }
        }
    }
}

// ---------- Wudu & prayer, step by step ----------

@Composable
fun RitualScreen(
    s: AppStrings,
    language: AppLanguage,
    kind: String, // "wudu" or "prayer"
    onBack: () -> Unit,
) {
    val steps = if (kind == "wudu") wuduSteps else prayerSteps
    val title = if (kind == "wudu") s.wudu else s.prayer
    var index by remember { mutableStateOf(0) }
    val step = steps[index]
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        KidTopBar(title, onBack)
        Spacer(Modifier.height(24.dp))
        Text(step.emoji, fontSize = 80.sp)
        Spacer(Modifier.height(16.dp))
        Text(
            ritualTitle(step, language),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            ritualDesc(step, language),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Text(
            "${s.nextStep}: ${index + 1} / ${steps.size}",
            style = MaterialTheme.typography.bodyLarge,
        )
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (index > 0) {
                Button(
                    onClick = { index-- },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                ) { Text(s.back) }
            }
            Button(
                onClick = { if (index < steps.lastIndex) index++ },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                enabled = index < steps.lastIndex,
            ) { Text(s.next) }
        }
    }
}

// ---------- Prophet stories ----------

@Composable
fun ProphetsScreen(s: AppStrings, language: AppLanguage, onBack: () -> Unit) {
    var openId by remember { mutableStateOf<String?>(null) }
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        KidTopBar("🌙 ${s.prophetStories}", onBack)
        prophetStories.forEach { story ->
            Card(
                onClick = { openId = if (openId == story.id) null else story.id },
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(story.emoji, fontSize = 32.sp)
                        Text(
                            prophetStoryTitle(story, language),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 10.dp),
                        )
                    }
                    if (openId == story.id) {
                        Spacer(Modifier.height(8.dp))
                        Text(prophetStoryText(story, language), style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }
}

// ---------- Ethics quiz ----------

@Composable
fun EthicsScreen(
    s: AppStrings,
    language: AppLanguage,
    store: ProgressStore,
    logStore: ActivityLogStore,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var index by remember { mutableStateOf(0) }
    var score by remember { mutableStateOf(0) }
    var picked by remember(index) { mutableStateOf<Int?>(null) }
    var done by remember { mutableStateOf(false) }
    val questions = ethicsQuestions

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        KidTopBar("💛 ${s.ethics}", onBack)
        if (done) {
            Spacer(Modifier.height(24.dp))
            MascotBubble(MascotMood.HAPPY, "🎉 ${s.finishStory}", true)
            Spacer(Modifier.height(16.dp))
            Text(
                "${s.score}: $score / ${questions.size}",
                style = MaterialTheme.typography.headlineMedium,
            )
            Spacer(Modifier.height(16.dp))
            KidButton(text = s.back, onClick = onBack)
            return@Column
        }
        val q = questions[index]
        Spacer(Modifier.height(16.dp))
        Text(ethicsQuestionText(q, language), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        ethicsQuestionOptions(q, language).forEachIndexed { idx, option ->
            Button(
                onClick = {
                    if (picked != null) return@Button
                    picked = idx
                    if (idx == q.answer) score++
                },
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
            ) { Text(option, style = MaterialTheme.typography.titleMedium) }
        }
        if (picked != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                if (picked == q.answer) "⭐ ${s.correct}" else "💛 ${s.tryAgain}",
                style = MaterialTheme.typography.titleMedium,
                color = if (picked == q.answer) SolinaGreen else MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(16.dp))
            KidButton(
                text = s.next,
                onClick = {
                    if (index + 1 < questions.size) {
                        index++
                    } else {
                        val stars = if (score == questions.size) 3 else if (score * 100 / questions.size >= 80) 2 else 1
                        scope.launch {
                            store.saveReligiousStars("ethics", "quiz", stars)
                            logStore.log(LogKind.QUIZ, "religious", "${s.ethics} — $score/${questions.size}", stars = stars)
                        }
                        done = true
                    }
                },
            )
        }
    }
}
