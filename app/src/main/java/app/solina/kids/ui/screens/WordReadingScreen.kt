package app.solina.kids.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.solina.kids.data.ActivityLogStore
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AppStrings
import app.solina.kids.data.BuildQuestion
import app.solina.kids.data.ChoiceQuestion
import app.solina.kids.data.CustomiseSettings
import app.solina.kids.data.LogKind
import app.solina.kids.data.Passage
import app.solina.kids.data.ProgressStore
import app.solina.kids.data.Subject
import app.solina.kids.data.WordQuestion
import app.solina.kids.data.WordTask
import app.solina.kids.data.WordTheme
import app.solina.kids.data.gradeName
import app.solina.kids.data.isTextGrade
import app.solina.kids.data.passageForLesson
import app.solina.kids.data.passageLessonQuestions
import app.solina.kids.data.passageText
import app.solina.kids.data.passageTitle
import app.solina.kids.data.sentencesForTheme
import app.solina.kids.data.speakableText
import app.solina.kids.data.starsForScore
import app.solina.kids.data.themeForLesson
import app.solina.kids.data.wordLessonQuestions
import app.solina.kids.ui.Celebration
import app.solina.kids.ui.MascotBubble
import app.solina.kids.ui.MascotMood
import app.solina.kids.ui.components.KidButton
import app.solina.kids.ui.components.KidTopBar
import app.solina.kids.ui.components.StarRow
import app.solina.kids.ui.rememberSpeech
import app.solina.kids.ui.theme.SolinaGreen
import app.solina.kids.ui.theme.SolinaPurple
import kotlinx.coroutines.launch

private val WrongOrange = Color(0xFFFFE0B2)

/**
 * Reading for grades 1-2 (see data/WordContent.kt):
 *  grade 1 = words (picture → word, build a word, listen → picture),
 *  grade 2 = sentences (fill the gap, build a sentence, pick the sentence).
 * Lessons 0-3 first show a picture theme to learn, then a 5-question quiz.
 * Lessons 4-5 go straight to a mixed game. A wrong answer is never punished:
 * Lino smiles and says "try again".
 */
@Composable
fun WordReadingScreen(
    s: AppStrings,
    language: AppLanguage,
    grade: Int,
    lesson: Int,
    store: ProgressStore,
    logStore: ActivityLogStore,
    customise: CustomiseSettings,
    onBack: () -> Unit,
    onHome: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val speak = rememberSpeech(language, customise.soundEnabled, customise.speechRate)
    val say: (String) -> Unit = { text -> speak(speakableText(language, text)) }
    val theme = themeForLesson(lesson)
    val passage = remember(grade, lesson) { if (isTextGrade(grade)) passageForLesson(grade, lesson) else null }
    val hasLearnPhase = theme != null || passage != null
    var inQuiz by remember { mutableStateOf(!hasLearnPhase) }
    var round by remember { mutableIntStateOf(0) }
    val startTime = remember { System.currentTimeMillis() }
    val questions = remember(language, grade, lesson, round, inQuiz) {
        when {
            !inQuiz -> emptyList()
            passage != null -> passageLessonQuestions(language, grade, lesson)
            else -> wordLessonQuestions(language, grade, lesson)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        KidTopBar(
            "${s.reading} — ${gradeName(language, grade)}",
            onBack,
            worldEmoji = "🌳",
        )
        if (!inQuiz && passage != null) {
            PassageLearn(s, language, passage, say) { inQuiz = true }
        } else if (!inQuiz && theme != null) {
            if (grade == 1) {
                WordLearn(s, language, theme, say) { inQuiz = true }
            } else {
                SentenceLearn(s, language, theme, lesson, say) { inQuiz = true }
            }
        } else if (questions.isNotEmpty()) {
            WordQuiz(
                s = s,
                language = language,
                questions = questions,
                animationsEnabled = customise.animationsEnabled,
                say = say,
                onFinish = { score, total ->
                    val stars = starsForScore(score, total)
                    val seconds = (System.currentTimeMillis() - startTime) / 1000
                    scope.launch {
                        store.saveStars(Subject.READING, grade, lesson, stars)
                        logStore.log(
                            LogKind.QUIZ, "reading",
                            "${s.reading} — ${gradeName(language, grade)} — ${s.lesson} ${lesson + 1} — $score/$total — ${seconds}s",
                            stars = stars,
                        )
                    }
                },
                onExit = {
                    if (hasLearnPhase) {
                        inQuiz = false
                    } else {
                        round++
                    }
                },
                onHome = onHome,
            )
        }
    }
}

// ---------------------------------------------------------------------
// Learning phase
// ---------------------------------------------------------------------

@Composable
private fun ColumnScope.WordLearn(
    s: AppStrings,
    language: AppLanguage,
    theme: WordTheme,
    say: (String) -> Unit,
    onStartQuiz: () -> Unit,
) {
    var selected by remember(theme) { mutableStateOf(theme.concepts.first()) }
    Text(
        "${theme.emoji} ${theme.title(language)} — ${s.tapCard}",
        style = MaterialTheme.typography.titleMedium,
    )
    Spacer(Modifier.height(8.dp))
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(selected.emoji, fontSize = 72.sp)
            Text(
                selected.word(language),
                fontSize = 44.sp,
                color = SolinaPurple,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { say(selected.word(language)) },
                colors = ButtonDefaults.buttonColors(containerColor = SolinaGreen),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Filled.VolumeUp, contentDescription = null)
                Text("  ${s.listen}", style = MaterialTheme.typography.titleMedium)
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(theme.concepts) { concept ->
            Card(
                onClick = {
                    selected = concept
                    say(concept.word(language))
                },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (concept == selected) SolinaPurple else Color.White,
                ),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp, horizontal = 2.dp),
                ) {
                    Text(concept.emoji, fontSize = 30.sp)
                    Text(
                        concept.word(language),
                        fontSize = 15.sp,
                        color = if (concept == selected) Color.White else SolinaPurple,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    KidButton("🚪 ${s.quiz}", onClick = onStartQuiz)
}

/** Grades 3-6: read (or listen to) the text, then answer questions about it. */
@Composable
private fun ColumnScope.PassageLearn(
    s: AppStrings,
    language: AppLanguage,
    passage: Passage,
    say: (String) -> Unit,
    onStartQuiz: () -> Unit,
) {
    val text = passageText(passage, language)
    Text(
        "${passage.emoji} ${passageTitle(passage, language)}",
        style = MaterialTheme.typography.titleLarge,
        color = SolinaPurple,
    )
    Spacer(Modifier.height(8.dp))
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        ) {
            Text(text, fontSize = 22.sp, lineHeight = 36.sp)
        }
    }
    Spacer(Modifier.height(8.dp))
    Button(
        onClick = { say(text) },
        colors = ButtonDefaults.buttonColors(containerColor = SolinaGreen),
        shape = RoundedCornerShape(16.dp),
    ) {
        Icon(Icons.Filled.VolumeUp, contentDescription = null)
        Text("  ${s.listen}", style = MaterialTheme.typography.titleMedium)
    }
    Spacer(Modifier.height(8.dp))
    KidButton("🚪 ${s.quiz}", onClick = onStartQuiz)
}

@Composable
private fun ColumnScope.SentenceLearn(
    s: AppStrings,
    language: AppLanguage,
    theme: WordTheme,
    lesson: Int,
    say: (String) -> Unit,
    onStartQuiz: () -> Unit,
) {
    val sentences = remember(lesson) { sentencesForTheme(lesson) }
    Text(
        "${theme.emoji} ${theme.title(language)} — ${s.tapCard}",
        style = MaterialTheme.typography.titleMedium,
    )
    Spacer(Modifier.height(8.dp))
    LazyColumn(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(sentences) { item ->
            val text = item.lang(language).full
            Card(
                onClick = { say(text) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(item.emoji, fontSize = 40.sp)
                    Text(
                        text,
                        fontSize = 20.sp,
                        color = SolinaPurple,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(Icons.Filled.VolumeUp, contentDescription = s.listen, tint = SolinaGreen)
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    KidButton("🚪 ${s.quiz}", onClick = onStartQuiz)
}

// ---------------------------------------------------------------------
// Quiz
// ---------------------------------------------------------------------

@Composable
private fun WordQuiz(
    s: AppStrings,
    language: AppLanguage,
    questions: List<WordQuestion>,
    animationsEnabled: Boolean,
    say: (String) -> Unit,
    onFinish: (Int, Int) -> Unit,
    onExit: () -> Unit,
    onHome: () -> Unit,
) {
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    if (finished) {
        val stars = starsForScore(score, questions.size)
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Celebration(animationsEnabled)
            Text("🎉", fontSize = 64.sp)
            Text(s.greatJob, style = MaterialTheme.typography.displayMedium, color = SolinaPurple)
            Spacer(Modifier.height(8.dp))
            Text("${s.score}: $score / ${questions.size}", style = MaterialTheme.typography.headlineMedium)
            StarRow(stars, modifier = Modifier.padding(12.dp))
            MascotBubble(MascotMood.HAPPY, s.greatJob, animationsEnabled)
            Spacer(Modifier.height(16.dp))
            KidButton(s.playAgain, onClick = onExit)
            Spacer(Modifier.height(12.dp))
            KidButton(s.home, onClick = onHome, containerColor = SolinaGreen)
        }
        return
    }

    val isLast = index == questions.lastIndex
    val goNext: () -> Unit = {
        if (isLast) {
            onFinish(score, questions.size)
            finished = true
        } else {
            index++
        }
    }
    key(index) {
        when (val q = questions[index]) {
            is ChoiceQuestion -> ChoiceView(
                q = q,
                s = s,
                say = say,
                animationsEnabled = animationsEnabled,
                isLast = isLast,
                number = index + 1,
                total = questions.size,
                onAnswered = { correct -> if (correct) score++ },
                onNext = goNext,
            )
            is BuildQuestion -> BuildView(
                q = q,
                s = s,
                say = say,
                animationsEnabled = animationsEnabled,
                isLast = isLast,
                number = index + 1,
                total = questions.size,
                onAnswered = { correct -> if (correct) score++ },
                onNext = goNext,
            )
        }
    }
}

@Composable
private fun ChoiceView(
    q: ChoiceQuestion,
    s: AppStrings,
    say: (String) -> Unit,
    animationsEnabled: Boolean,
    isLast: Boolean,
    number: Int,
    total: Int,
    onAnswered: (Boolean) -> Unit,
    onNext: () -> Unit,
) {
    var picked by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        if (q.task == WordTask.LISTEN_PICK_PICTURE) say(q.speak)
    }
    val instruction = when (q.task) {
        WordTask.PICTURE_TO_WORD -> s.pickWordForPicture
        WordTask.LISTEN_PICK_PICTURE -> s.listenPickPicture
        WordTask.FILL_BLANK -> s.fillBlank
        WordTask.PICK_SENTENCE -> s.pickSentenceForPicture
        else -> ""
    }

    fun pick(option: String) {
        if (picked != null) return
        picked = option
        onAnswered(option == q.answer)
        say(q.speak)
    }

    fun background(option: String): Color = when {
        picked == null -> Color.White
        option == q.answer -> SolinaGreen
        option == picked -> WrongOrange
        else -> Color.White
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(s.questionOf(number, total), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        if (q.emoji.isNotEmpty()) Text(q.emoji, fontSize = 72.sp)
        if (q.prompt.isNotEmpty()) {
            Text(
                q.prompt,
                fontSize = 30.sp,
                color = SolinaPurple,
                textAlign = TextAlign.Center,
            )
        }
        if (q.task == WordTask.LISTEN_PICK_PICTURE) {
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { say(q.speak) },
                colors = ButtonDefaults.buttonColors(containerColor = SolinaGreen),
                shape = RoundedCornerShape(16.dp),
            ) {
                Icon(Icons.Filled.VolumeUp, contentDescription = null)
                Text("  ${s.listen}", style = MaterialTheme.typography.titleMedium)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(instruction, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        if (q.optionsAreEmoji) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                q.options.forEach { option ->
                    OptionCard(
                        text = option,
                        background = background(option),
                        textColor = SolinaPurple,
                        fontSize = 48.sp,
                        modifier = Modifier.size(96.dp),
                        onClick = { pick(option) },
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                q.options.forEach { option ->
                    OptionCard(
                        text = option,
                        background = background(option),
                        textColor = if (picked != null && option == q.answer) Color.White else SolinaPurple,
                        fontSize = 24.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp),
                        onClick = { pick(option) },
                    )
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        val chosen = picked
        if (chosen != null) {
            if (chosen == q.answer) {
                Text("⭐ ${s.correct}", style = MaterialTheme.typography.titleLarge, color = SolinaGreen)
            } else {
                MascotBubble(MascotMood.ENCOURAGE, s.tryAgain, animationsEnabled)
            }
            Spacer(Modifier.height(16.dp))
            KidButton(text = if (isLast) s.done else s.next, onClick = onNext)
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun OptionCard(
    text: String,
    background: Color,
    textColor: Color,
    fontSize: TextUnit,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = background),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text, fontSize = fontSize, color = textColor, textAlign = TextAlign.Center)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BuildView(
    q: BuildQuestion,
    s: AppStrings,
    say: (String) -> Unit,
    animationsEnabled: Boolean,
    isLast: Boolean,
    number: Int,
    total: Int,
    onAnswered: (Boolean) -> Unit,
    onNext: () -> Unit,
) {
    val built = remember { mutableStateListOf<Int>() }
    var missed by remember { mutableStateOf(false) }
    var wrongNow by remember { mutableStateOf(false) }
    var solved by remember { mutableStateOf(false) }
    val isWord = q.task == WordTask.BUILD_WORD
    val tileFont = if (isWord) 36.sp else 22.sp
    val instruction = if (isWord) s.buildWordTask else s.buildSentenceTask

    fun tapTile(tileIndex: Int) {
        if (solved || wrongNow) return
        built.add(tileIndex)
        if (built.size == q.tiles.size) {
            val attempt = built.map { q.tiles[it] }
            if (attempt == q.target) {
                solved = true
                onAnswered(!missed)
                say(q.speak)
            } else {
                missed = true
                wrongNow = true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(s.questionOf(number, total), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        Text(q.emoji, fontSize = 72.sp)
        Text(instruction, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Spacer(Modifier.height(16.dp))
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 80.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    solved -> SolinaGreen
                    wrongNow -> WrongOrange
                    else -> Color.White
                },
            ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (built.isEmpty()) "…" else built.joinToString(q.joiner) { q.tiles[it] },
                    fontSize = if (isWord) 40.sp else 26.sp,
                    color = if (solved) Color.White else SolinaPurple,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            q.tiles.indices.forEach { tileIndex ->
                if (tileIndex !in built) {
                    Card(
                        onClick = { tapTile(tileIndex) },
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    ) {
                        Text(
                            q.tiles[tileIndex],
                            fontSize = tileFont,
                            color = SolinaPurple,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (wrongNow) {
            MascotBubble(MascotMood.ENCOURAGE, s.tryAgain, animationsEnabled)
            Spacer(Modifier.height(12.dp))
        }
        if (solved) {
            Text("⭐ ${s.correct}", style = MaterialTheme.typography.titleLarge, color = SolinaGreen)
            Spacer(Modifier.height(16.dp))
            KidButton(text = if (isLast) s.done else s.next, onClick = onNext)
        } else if (built.isNotEmpty()) {
            KidButton(
                text = s.startOver,
                onClick = {
                    built.clear()
                    wrongNow = false
                },
                containerColor = SolinaGreen,
            )
        }
        Spacer(Modifier.height(16.dp))
    }
}
