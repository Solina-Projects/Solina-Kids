package app.solina.kids.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.solina.kids.data.ActivityLogStore
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AppStrings
import app.solina.kids.data.CustomiseSettings
import app.solina.kids.data.LogKind
import app.solina.kids.data.ProgressStore
import app.solina.kids.data.Subject
import app.solina.kids.data.gradeName
import app.solina.kids.data.isTextGrade
import app.solina.kids.data.isWordGrade
import app.solina.kids.data.writingVocabFor
import app.solina.kids.data.letterEmoji
import app.solina.kids.data.lettersFor
import app.solina.kids.data.writingLessonLetters
import app.solina.kids.data.writingWordsFor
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
 * Writing lesson — Montessori / Duolingo ABC pattern:
 *   1. TRACE the letter (full guide + start dot + direction)
 *   2. COPY it (faint guide)
 *   3. WRITE FROM MEMORY (no guide)
 * High tolerance: any real drawing passes — praise effort, never fail a
 * wobbly trace. Lessons 0-3: one letter group. Lessons 4-5: trace words.
 */
@Composable
fun WritingScreen(
    s: AppStrings,
    language: AppLanguage,
    grade: Int,
    lesson: Int,
    store: ProgressStore,
    logStore: ActivityLogStore,
    customise: CustomiseSettings,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val speak = rememberSpeech(language, customise.soundEnabled, customise.speechRate)
    // Grades 1-2, lessons 0-3: trace the words of a picture theme.
    val wordGrade = isWordGrade(grade) && lesson <= 3
    // Grades 3-6: trace the key words of the reading text of the same lesson.
    val vocabGrade = isTextGrade(grade)
    val letters = remember(language, grade, lesson) {
        if (vocabGrade) {
            writingVocabFor(language, grade, lesson)
        } else if (wordGrade) {
            writingWordsFor(language, grade, lesson)
        } else {
            writingLessonLetters(lettersFor(language), lesson)
        }
    }
    val traceWords = lesson >= 4 || wordGrade || vocabGrade
    var selected by remember(letters) { mutableStateOf(letters.first()) }
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var message by remember { mutableStateOf<String?>(null) }
    var phase by remember { mutableIntStateOf(0) } // 0 trace, 1 copy, 2 memory
    var bestPhase by remember { mutableIntStateOf(0) }
    val startTime = remember { System.currentTimeMillis() }

    val guideText = if (traceWords) selected.word else selected.letter
    val guideAlpha = when (phase) {
        0 -> 0xFF
        1 -> 0x59
        else -> 0x00
    }
    val phaseLabel = when (phase) {
        0 -> s.tracePhase
        1 -> s.copyPhase
        else -> s.memoryPhase
    }
    val totalPoints = strokes.sumOf { it.size } + currentStroke.size

    fun clearCanvas() {
        strokes.clear()
        currentStroke = emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        KidTopBar(
            "${s.writing} — ${gradeName(language, grade)}",
            onBack,
            worldEmoji = "🌊",
        )
        Text(
            "$phaseLabel: $guideText ${selected.emoji ?: letterEmoji(language, selected.letter)}",
            style = MaterialTheme.typography.titleLarge,
        )
        Text(s.startHere, style = MaterialTheme.typography.bodyLarge, color = SolinaPurple)
        Spacer(Modifier.height(8.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(letters) { item ->
                Card(
                    onClick = {
                        selected = item
                        phase = 0
                        clearCanvas()
                        message = null
                        speak(item.speakText)
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (item == selected) SolinaPurple else Color.White,
                    ),
                ) {
                    Text(
                        text = if (wordGrade || vocabGrade) item.word else item.letter,
                        fontSize = if (wordGrade || vocabGrade) 22.sp else 28.sp,
                        color = if (item == selected) Color.White else SolinaPurple,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White)
                .pointerInput(selected, phase) {
                    detectDragGestures(
                        onDragStart = { offset -> currentStroke = listOf(offset) },
                        onDragEnd = {
                            if (currentStroke.isNotEmpty()) strokes.add(currentStroke)
                            currentStroke = emptyList()
                        },
                        onDragCancel = {
                            if (currentStroke.isNotEmpty()) strokes.add(currentStroke)
                            currentStroke = emptyList()
                        },
                        onDrag = { change, _ ->
                            currentStroke = currentStroke + change.position
                        },
                    )
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (guideAlpha > 0) {
                    drawContext.canvas.nativeCanvas.apply {
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.argb(
                                guideAlpha, 0xED, 0xE7, 0xF6,
                            )
                            textSize = if (traceWords) {
                                // Long words shrink so they always fit the board.
                                minOf(size.minDimension * 0.45f, size.width * 0.9f / (guideText.length.coerceAtLeast(1) * 0.62f))
                            } else {
                                size.minDimension * 0.9f
                            }
                            textAlign = android.graphics.Paint.Align.CENTER
                            typeface = android.graphics.Typeface.DEFAULT_BOLD
                        }
                        drawText(
                            guideText,
                            size.width / 2f,
                            size.height / 2f + paint.textSize * 0.35f,
                            paint,
                        )
                    }
                }
                // Start dot: top-right for RTL scripts, top-left for English.
                val startX = if (language == AppLanguage.EN) size.width * 0.2f else size.width * 0.8f
                drawCircle(
                    color = SolinaGreen,
                    radius = 18f,
                    center = Offset(startX, size.height * 0.15f),
                )
                fun drawStroke(points: List<Offset>) {
                    if (points.size < 2) return
                    val path = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        points.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path,
                        color = SolinaPurple,
                        style = Stroke(width = 14f, cap = StrokeCap.Round),
                    )
                }
                strokes.forEach(::drawStroke)
                drawStroke(currentStroke)
            }
            if (strokes.isEmpty() && currentStroke.isEmpty()) {
                Text(
                    text = s.drawHere,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
                )
            }
        }

        message?.let {
            Spacer(Modifier.height(8.dp))
            MascotBubble(MascotMood.HAPPY, it, customise.animationsEnabled)
            StarRow(bestPhase, modifier = Modifier.padding(top = 4.dp))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KidButton(
                text = s.clear,
                onClick = {
                    clearCanvas()
                    message = null
                },
                modifier = Modifier.weight(1f),
                containerColor = Color(0xFF9E9E9E),
            )
            KidButton(
                text = s.check,
                onClick = {
                    if (totalPoints > 20) {
                        val reached = phase + 1
                        if (reached > bestPhase) {
                            bestPhase = reached
                            val seconds = (System.currentTimeMillis() - startTime) / 1000
                            scope.launch {
                                store.saveStars(Subject.WRITING, grade, lesson, reached)
                                logStore.log(
                                    LogKind.LESSON, "writing",
                                    "${s.writing} — ${gradeName(language, grade)} — ${s.lesson} ${lesson + 1} — $phaseLabel — ${seconds}s",
                                    stars = reached,
                                )
                            }
                        }
                        message = s.greatJob
                        if (phase < 2) {
                            phase++
                            clearCanvas()
                        }
                    } else {
                        message = s.tryAgain
                    }
                },
                modifier = Modifier.weight(1f),
                containerColor = SolinaGreen,
            )
        }
    }
}
