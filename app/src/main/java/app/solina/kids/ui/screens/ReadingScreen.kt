package app.solina.kids.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.solina.kids.data.ActivityLogStore
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AppStrings
import app.solina.kids.data.CustomiseSettings
import app.solina.kids.data.LetterItem
import app.solina.kids.data.LogKind
import app.solina.kids.data.ProgressStore
import app.solina.kids.data.Subject
import app.solina.kids.data.displayWord
import app.solina.kids.data.gradeName
import app.solina.kids.data.letterEmoji
import app.solina.kids.data.letterForms
import app.solina.kids.data.phonicsLettersFor
import app.solina.kids.data.readingLessonLetters
import app.solina.kids.data.shapeFamily
import app.solina.kids.data.starsForScore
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

/**
 * Reading lesson — phonics-first (Danak / Starfall pattern).
 * Letters in frequency order, grouped by shape family; all 4 FA/AR forms
 * shown from day one; vowel marks full for grades 0-2, faded after.
 * Lessons 0-3: one letter group. Lesson 4: letter quiz. Lesson 5: word quiz.
 * Every quiz is a mini-game: open the magic door with the right word.
 * Wrong answers are never punished — Lino smiles and says "try again".
 */
@Composable
fun ReadingScreen(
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
    val allLetters = remember(language) { phonicsLettersFor(language) }
    val lessonLetters = remember(language, lesson) { readingLessonLetters(allLetters, lesson) }
    var selected by remember(lessonLetters) { mutableStateOf(lessonLetters.first()) }
    var inQuiz by remember { mutableStateOf(false) }
    val startTime = remember { System.currentTimeMillis() }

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
        if (!inQuiz) {
            Text(s.tapLetter, style = MaterialTheme.typography.titleMedium)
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
                    // Picture of the example word (bundled, offline)
                    Text(letterEmoji(language, selected.letter), fontSize = 64.sp)
                    Text(selected.letter, fontSize = 96.sp, color = SolinaPurple)
                    Text(
                        text = "${s.word}: ${displayWord(selected, grade, language)}",
                        style = MaterialTheme.typography.headlineMedium,
                    )
                    // Shape family + 4 forms (FA/AR)
                    if (language != AppLanguage.EN) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${s.shapeFamily}: ${shapeFamily(selected.letter, language).joinToString("  ")}",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = "${s.letterForms}: ${letterForms(selected.letter, language).joinToString("   ")}",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                    } else {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "${s.letterForms}: ${letterForms(selected.letter, language).joinToString("   ")}",
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = TextAlign.Center,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { speak(selected.speakText) },
                            colors = ButtonDefaults.buttonColors(containerColor = SolinaGreen),
                            shape = RoundedCornerShape(16.dp),
                        ) {
                            Icon(Icons.Filled.VolumeUp, contentDescription = null)
                            Text("  ${s.listen}", style = MaterialTheme.typography.titleMedium)
                        }
                        IconButton(onClick = { speak(selected.speakText) }) {
                            Icon(Icons.Filled.Replay, contentDescription = s.listen, tint = SolinaPurple)
                        }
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
                items(lessonLetters) { item ->
                    Card(
                        onClick = {
                            selected = item
                            speak(item.speakText)
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (item == selected) SolinaPurple else Color.White,
                        ),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                        ) {
                            Text(letterEmoji(language, item.letter), fontSize = 24.sp)
                            Text(
                                text = item.letter,
                                fontSize = 32.sp,
                                color = if (item == selected) Color.White else SolinaPurple,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            KidButton("🚪 ${s.quiz}", onClick = { inQuiz = true })
        } else {
            val wordQuiz = lesson == 5
            ReadingQuiz(
                s = s,
                language = language,
                letters = if (lesson >= 4) allLetters else lessonLetters,
                wordQuiz = wordQuiz,
                animationsEnabled = customise.animationsEnabled,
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
                onExitQuiz = { inQuiz = false },
                onHome = onHome,
            )
        }
    }
}

@Composable
private fun ReadingQuiz(
    s: AppStrings,
    language: AppLanguage,
    letters: List<LetterItem>,
    wordQuiz: Boolean,
    animationsEnabled: Boolean,
    onFinish: (Int, Int) -> Unit,
    onExitQuiz: () -> Unit,
    onHome: () -> Unit,
) {
    // 5 questions (research: 5-8 items per round, then switch activity).
    val questions = remember { letters.shuffled().take(5) }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<String?>(null) }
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
            KidButton(s.playAgain, onClick = onExitQuiz)
            Spacer(Modifier.height(12.dp))
            KidButton(s.home, onClick = onHome, containerColor = SolinaGreen)
        }
        return
    }

    val current = questions[index]
    val options: List<String>
    val prompt: String
    if (wordQuiz) {
        // Show a letter, pick its word.
        prompt = current.letter
        options = remember(index) {
            (listOf(current.word) + letters.filter { it != current }.shuffled().take(2).map { it.word })
                .shuffled()
        }
    } else {
        // Show a word, pick its first letter (magic door game).
        prompt = current.word
        options = remember(index) {
            (listOf(current.letter) + letters.filter { it != current }.shuffled().take(2).map { it.letter })
                .shuffled()
        }
    }
    val correctAnswer = if (wordQuiz) current.word else current.letter

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(s.questionOf(index + 1, questions.size), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(16.dp))
        Text(prompt, fontSize = 72.sp, color = SolinaPurple)
        Spacer(Modifier.height(8.dp))
        Text(
            if (wordQuiz) s.chooseCorrectWord else s.chooseCorrectLetter,
            style = MaterialTheme.typography.titleLarge,
        )
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            options.forEach { option ->
                val isPicked = picked == option
                val bg = when {
                    !isPicked -> Color.White
                    option == correctAnswer -> SolinaGreen
                    else -> Color(0xFFFFE0B2)
                }
                Card(
                    onClick = {
                        if (picked == null) {
                            picked = option
                            if (option == correctAnswer) score++
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = bg),
                    modifier = Modifier.size(96.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            option,
                            fontSize = if (wordQuiz) 24.sp else 48.sp,
                            color = if (isPicked && option == correctAnswer) Color.White else SolinaPurple,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        if (picked != null) {
            if (picked == correctAnswer) {
                Text("⭐ ${s.correct}", style = MaterialTheme.typography.titleLarge, color = SolinaGreen)
            } else {
                MascotBubble(MascotMood.ENCOURAGE, s.tryAgain, animationsEnabled)
            }
            Spacer(Modifier.height(16.dp))
            KidButton(
                text = if (index == questions.lastIndex) s.done else s.next,
                onClick = {
                    if (index == questions.lastIndex) {
                        onFinish(score, questions.size)
                        finished = true
                    } else {
                        index++
                        picked = null
                    }
                },
            )
        }
    }
}
