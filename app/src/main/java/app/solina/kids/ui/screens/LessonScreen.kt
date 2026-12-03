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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AppStrings
import app.solina.kids.data.FREE_LESSONS
import app.solina.kids.data.LESSONS_PER_GRADE
import app.solina.kids.data.ProgressStore
import app.solina.kids.data.Subject
import app.solina.kids.data.gradeName
import app.solina.kids.data.isLessonUnlocked
import app.solina.kids.data.lessonSubtitle
import app.solina.kids.data.lettersFor
import app.solina.kids.ui.components.KidTopBar
import app.solina.kids.ui.components.StarRow
import app.solina.kids.ui.theme.SolinaPurple

/**
 * Lesson list for one subject + grade: 6 lessons.
 * Lessons 0-2 are free; 3-5 need the grade pack or Unlock All.
 * A locked lesson shows a lock and opens the Store (paywall is BETWEEN
 * lessons, never mid-lesson, and never shown to the child as a pop-up).
 */
@Composable
fun LessonScreen(
    s: AppStrings,
    language: AppLanguage,
    subject: Subject,
    grade: Int,
    store: ProgressStore,
    onBack: () -> Unit,
    onLesson: (Int) -> Unit,
    onStore: () -> Unit,
) {
    val letters = remember(language) { lettersFor(language) }
    val purchased by store.purchasedFlow.collectAsState(initial = emptySet())
    var starsMap by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }

    LaunchedEffect(subject, grade) {
        val stars = mutableMapOf<Int, Int>()
        for (lesson in 0 until LESSONS_PER_GRADE) {
            stars[lesson] = store.starsFor(subject, grade, lesson)
        }
        starsMap = stars
    }

    val subjectTitle = when (subject) {
        Subject.READING -> s.reading
        Subject.WRITING -> s.writing
        Subject.MATH -> s.math
    }
    val worldEmoji = when (subject) {
        Subject.READING -> "🌳"
        Subject.WRITING -> "🌊"
        Subject.MATH -> "🚀"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        KidTopBar(
            "$subjectTitle — ${gradeName(language, grade)}",
            onBack,
            worldEmoji = worldEmoji,
        )
        Text(
            text = "${s.lesson} 1–$FREE_LESSONS: ${s.freeLabel}",
            style = MaterialTheme.typography.titleMedium,
            color = SolinaPurple,
        )
        Spacer(Modifier.height(8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items((0 until LESSONS_PER_GRADE).toList()) { lesson ->
                val unlocked = isLessonUnlocked(purchased, grade, lesson)
                val stars = starsMap[lesson] ?: 0
                Card(
                    onClick = { if (unlocked) onLesson(lesson) else onStore() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (unlocked) Color.White else Color(0xFFEDEDED),
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${s.lesson} ${lesson + 1}",
                                style = MaterialTheme.typography.titleLarge,
                            )
                            Text(
                                text = lessonSubtitle(language, subject, lesson, letters, grade),
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            StarRow(stars)
                        }
                        if (unlocked) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = SolinaPurple,
                                modifier = Modifier.size(36.dp),
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = s.locked,
                                    tint = Color.Gray,
                                    modifier = Modifier.size(28.dp),
                                )
                                Text(s.locked, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}
