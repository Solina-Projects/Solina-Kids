package app.solina.kids.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.solina.kids.data.ActivityLogStore
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AppStrings
import app.solina.kids.data.LogKind
import app.solina.kids.data.ProgressStore
import app.solina.kids.data.Story
import app.solina.kids.data.StoryBand
import app.solina.kids.data.stories
import app.solina.kids.data.storyChapterText
import app.solina.kids.data.storyQuestionOptions
import app.solina.kids.data.storyQuestionText
import app.solina.kids.data.storyTitle
import app.solina.kids.ui.MascotBubble
import app.solina.kids.ui.MascotMood
import app.solina.kids.ui.components.KidButton
import app.solina.kids.ui.components.KidTopBar
import app.solina.kids.ui.components.StarRow
import app.solina.kids.ui.rememberSpeech
import app.solina.kids.ui.theme.SolinaGreen
import app.solina.kids.ui.theme.SolinaPurple
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Stories & Books — in-app library, fully offline, all 3 languages.
 * Early band: picture stories + read-aloud with word highlighting.
 * Middle: + comprehension questions. Later: 2 chapters + resume/bookmark.
 * Finishing a story earns stars and is logged.
 */

private fun bandLabel(band: StoryBand, s: AppStrings): String = when (band) {
    StoryBand.EARLY -> s.bandEarly
    StoryBand.MIDDLE -> s.bandMiddle
    StoryBand.LATER -> s.bandLater
}

@Composable
fun StoryListScreen(
    s: AppStrings,
    language: AppLanguage,
    store: ProgressStore,
    onBack: () -> Unit,
    onStory: (Story) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        KidTopBar("📚 ${s.stories}", onBack)
        Text(s.storiesDesc, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            StoryBand.entries.forEach { band ->
                item {
                    Text(
                        bandLabel(band, s),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = SolinaPurple,
                    )
                    Spacer(Modifier.height(8.dp))
                }
                items(stories.filter { it.band == band }) { story ->
                    val stars by store.storyStarsFlow(story.id).collectAsState(initial = 0)
                    val chapter by store.storyChapterFlow(story.id).collectAsState(initial = 0)
                    Card(
                        onClick = { onStory(story) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(story.emoji, fontSize = 40.sp)
                            Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                                Text(
                                    storyTitle(story, language),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (chapter > 0 && story.chapters.size > 1) {
                                    Text(
                                        "${s.resume}: ${s.chapter} ${chapter + 1}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SolinaPurple,
                                    )
                                }
                                StarRow(stars)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoryReaderScreen(
    s: AppStrings,
    language: AppLanguage,
    story: Story,
    store: ProgressStore,
    logStore: ActivityLogStore,
    soundEnabled: Boolean,
    speechRate: Float,
    onBack: () -> Unit,
    onHome: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    // In-story language switch — the same story in another language.
    var readerLang by remember { mutableStateOf(language) }
    val savedChapter by store.storyChapterFlow(story.id).collectAsState(initial = 0)
    var chapter by remember { mutableStateOf(0) }
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(savedChapter) {
        if (!started) {
            chapter = savedChapter.coerceIn(0, story.chapters.lastIndex)
            started = true
        }
    }
    val speak = rememberSpeech(readerLang, soundEnabled, speechRate)
    val text = storyChapterText(story.chapters[chapter], readerLang)
    val words = remember(text) { text.split(" ").filter { it.isNotBlank() } }
    var highlightIndex by remember { mutableStateOf(-1) }
    var reading by remember { mutableStateOf(false) }
    var quizIndex by remember { mutableStateOf(-1) } // -1 = reading, else question index
    var quizScore by remember { mutableStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    // Timed word-by-word highlight while reading aloud. Approximate pacing
    // (exact TTS word sync via onRangeStart varies by engine), so the
    // highlight follows the spoken pace instead of claiming exact sync.
    LaunchedEffect(reading, text) {
        if (!reading) return@LaunchedEffect
        val perWordMs = (480 / speechRate).toLong()
        words.indices.forEach { i ->
            highlightIndex = i
            delay(perWordMs)
        }
        highlightIndex = -1
        reading = false
    }

    fun finishStory() {
        val stars = if (story.questions.isEmpty()) 2 else if (quizScore == story.questions.size) 3 else 2
        scope.launch {
            store.saveStoryStars(story.id, stars)
            store.saveStoryChapter(story.id, 0)
            logStore.log(
                LogKind.STORY, "stories",
                "${storyTitle(story, language)} — ${s.finishStory}",
                stars = stars,
            )
        }
        finished = true
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp)
            .verticalScroll(rememberScrollState()),
    ) {
        KidTopBar("${story.emoji} ${storyTitle(story, readerLang)}", onBack)
        // Language chips for this story.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AppLanguage.entries.forEach { lang ->
                Button(
                    onClick = {
                        readerLang = lang
                        reading = false
                        highlightIndex = -1
                    },
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(
                        when (lang) {
                            AppLanguage.FA -> "فارسی"
                            AppLanguage.AR -> "العربية"
                            AppLanguage.EN -> "English"
                        },
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        if (finished) {
            MascotBubble(MascotMood.CELEBRATE, "🎉 ${s.finishStory}", true)
            Spacer(Modifier.height(16.dp))
            Text("⭐⭐⭐", fontSize = 48.sp, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(16.dp))
            KidButton(text = s.back, onClick = onHome)
            return@Column
        }

        if (quizIndex >= 0) {
            // Comprehension questions (middle / later bands).
            val q = story.questions[quizIndex]
            Text(s.comprehension, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text(storyQuestionText(q, readerLang), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(16.dp))
            var picked by remember(quizIndex) { mutableStateOf<Int?>(null) }
            storyQuestionOptions(q, readerLang).forEachIndexed { idx, option ->
                Button(
                    onClick = {
                        if (picked != null) return@Button
                        picked = idx
                        if (idx == q.answer) quizScore++
                        scope.launch {
                            delay(700)
                            if (quizIndex + 1 < story.questions.size) quizIndex++ else finishStory()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                ) {
                    Text(option, style = MaterialTheme.typography.titleMedium)
                }
            }
            if (picked != null) {
                Text(
                    if (picked == q.answer) "⭐ ${s.correct}" else "💛 ${s.tryAgain}",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (picked == q.answer) SolinaGreen else MaterialTheme.colorScheme.onSurface,
                )
            }
            return@Column
        }

        // Read-aloud + word highlight.
        KidButton(
            text = "🔊 ${s.readAloud}",
            onClick = {
                reading = true
                speak(text)
            },
        )
        Spacer(Modifier.height(16.dp))
        FlowRow {
            words.forEachIndexed { i, word ->
                Text(
                    text = word,
                    fontSize = 22.sp,
                    fontWeight = if (i == highlightIndex) FontWeight.Bold else FontWeight.Normal,
                    color = if (i == highlightIndex) SolinaPurple else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .padding(2.dp)
                        .background(
                            if (i == highlightIndex) Color(0xFFFFF3E0) else Color.Transparent,
                            RoundedCornerShape(8.dp),
                        )
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (chapter > 0) {
                Button(
                    onClick = {
                        chapter--
                        reading = false
                        highlightIndex = -1
                        scope.launch { store.saveStoryChapter(story.id, chapter) }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                ) { Text(s.back) }
            }
            Button(
                onClick = {
                    if (chapter < story.chapters.lastIndex) {
                        chapter++
                        reading = false
                        highlightIndex = -1
                        scope.launch { store.saveStoryChapter(story.id, chapter) }
                    } else if (story.questions.isNotEmpty()) {
                        quizIndex = 0
                    } else {
                        finishStory()
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    if (chapter < story.chapters.lastIndex) s.next
                    else if (story.questions.isNotEmpty()) s.comprehension
                    else s.finishStory,
                )
            }
        }
        if (story.chapters.size > 1) {
            Spacer(Modifier.height(8.dp))
            Text(
                "${s.chapter} ${chapter + 1} / ${story.chapters.size}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}
