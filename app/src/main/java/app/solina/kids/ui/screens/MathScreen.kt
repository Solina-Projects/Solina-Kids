package app.solina.kids.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import app.solina.kids.data.FREE_LESSONS
import app.solina.kids.data.LogKind
import app.solina.kids.data.ProgressStore
import app.solina.kids.data.Subject
import app.solina.kids.data.engineConfig
import app.solina.kids.data.generateMathQuestions
import app.solina.kids.data.gradeName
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
 * Math lesson — a mini-game: help Lino collect apples and stars.
 * Concrete objects → pictures → symbols (Math Kids pattern).
 * One round = 5 questions (early engine) or 8 (later engine), then switch
 * activity. No timer, no score taken away, pass = 80% correct.
 * Wrong answer: Lino smiles, "try again" — never harsh red.
 */
@Composable
fun MathScreen(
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
    val config = remember(grade) { engineConfig(grade) }
    var round by remember { mutableIntStateOf(0) }
    val questions = remember(grade, language, lesson, round) {
        generateMathQuestions(grade, language, hard = lesson >= FREE_LESSONS)
            .take(config.questionsPerRound)
    }
    var index by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var finished by remember { mutableStateOf(false) }
    val startTime = remember { System.currentTimeMillis() }

    // Early engine: speak each question aloud (pre-readers can't read yet).
    LaunchedEffect(index, finished) {
        if (config.audioFirst && !finished) {
            speak(questions[index].text)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        KidTopBar(
            "${s.math} — ${gradeName(language, grade)}",
            onBack,
            worldEmoji = "🚀",
        )

        if (finished) {
            val stars = starsForScore(score, questions.size)
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Celebration(customise.animationsEnabled)
                Text("🎉🎈", fontSize = 64.sp)
                Text(
                    if (stars >= 2) s.greatJob else s.keepGoing,
                    style = MaterialTheme.typography.displayMedium,
                    color = SolinaPurple,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                Text("${s.score}: $score / ${questions.size}", style = MaterialTheme.typography.headlineMedium)
                StarRow(stars, modifier = Modifier.padding(12.dp))
                MascotBubble(
                    if (stars >= 2) MascotMood.HAPPY else MascotMood.ENCOURAGE,
                    if (stars >= 2) s.greatJob else s.keepGoing,
                    customise.animationsEnabled,
                )
                Spacer(Modifier.height(16.dp))
                KidButton(
                    s.playAgain,
                    onClick = {
                        round++
                        index = 0
                        score = 0
                        picked = null
                        finished = false
                    },
                )
                Spacer(Modifier.height(12.dp))
                KidButton(s.home, onClick = onHome, containerColor = SolinaGreen)
            }
            return
        }

        val current = questions[index]
        MascotBubble(MascotMood.WAVE, "🦊 ${s.helpMascot}", customise.animationsEnabled)
        Spacer(Modifier.height(8.dp))
        Text(s.questionOf(index + 1, questions.size), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = current.text,
                    fontSize = 36.sp,
                    color = SolinaPurple,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                )
                IconButton(onClick = { speak(current.text) }) {
                    Icon(
                        Icons.Filled.VolumeUp,
                        contentDescription = s.listen,
                        tint = SolinaPurple,
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(current.options) { option ->
                val isPicked = picked == option
                val bg = when {
                    !isPicked -> Color.White
                    option == current.answer -> SolinaGreen
                    else -> Color(0xFFFFE0B2)
                }
                Card(
                    onClick = {
                        if (picked == null) {
                            picked = option
                            if (option == current.answer) score++
                        }
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = bg),
                ) {
                    Text(
                        text = option.toString(),
                        fontSize = 40.sp,
                        color = if (isPicked && option == current.answer) Color.White else SolinaPurple,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        if (picked != null) {
            if (picked == current.answer) {
                Text("⭐ ${s.correct}", style = MaterialTheme.typography.titleLarge, color = SolinaGreen)
            } else {
                MascotBubble(MascotMood.ENCOURAGE, s.tryAgain, customise.animationsEnabled)
            }
            Spacer(Modifier.height(16.dp))
            KidButton(
                text = if (index == questions.lastIndex) s.done else s.next,
                onClick = {
                    if (index == questions.lastIndex) {
                        val stars = starsForScore(score, questions.size)
                        val seconds = (System.currentTimeMillis() - startTime) / 1000
                        scope.launch {
                            store.saveStars(Subject.MATH, grade, lesson, stars)
                            logStore.log(
                                LogKind.QUIZ, "math",
                                "${s.math} — ${gradeName(language, grade)} — ${s.lesson} ${lesson + 1} — $score/${questions.size} — ${seconds}s",
                                stars = stars,
                            )
                        }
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
