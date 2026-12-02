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
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import app.solina.kids.data.LESSONS_PER_GRADE
import app.solina.kids.data.ProgressStore
import app.solina.kids.data.Subject
import app.solina.kids.data.gradeName
import app.solina.kids.ui.components.KidTopBar
import app.solina.kids.ui.components.StarRow
import app.solina.kids.ui.theme.SolinaPurple

/** Grade picker: preschool (grade 0) + grades 1-6, locked until previous grade earns a star. */
@Composable
fun GradeScreen(
    s: AppStrings,
    language: AppLanguage,
    subject: Subject,
    store: ProgressStore,
    onBack: () -> Unit,
    onGrade: (Int) -> Unit,
    onStore: () -> Unit = {},
) {
    val grades = (0..6).toList()
    var starsMap by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    var unlockedMap by remember { mutableStateOf<Map<Int, Boolean>>(emptyMap()) }

    LaunchedEffect(subject) {
        val stars = mutableMapOf<Int, Int>()
        val unlocked = mutableMapOf<Int, Boolean>()
        for (g in grades) {
            stars[g] = (0 until LESSONS_PER_GRADE).sumOf { lesson ->
                store.starsFor(subject, g, lesson)
            }
            unlocked[g] = store.isGradeUnlocked(subject, g)
        }
        starsMap = stars
        unlockedMap = unlocked
    }

    val subjectTitle = when (subject) {
        Subject.READING -> s.reading
        Subject.WRITING -> s.writing
        Subject.MATH -> s.math
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        KidTopBar("$subjectTitle — ${s.chooseGrade}", onBack)
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onStore, modifier = Modifier.align(Alignment.End)) {
            Text("🛒 ${s.store}", style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.height(4.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(grades) { grade ->
                val unlocked = unlockedMap[grade] ?: (grade == 0)
                val stars = starsMap[grade] ?: 0
                Card(
                    onClick = { if (unlocked) onGrade(grade) },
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
                        Icon(
                            imageVector = Icons.Filled.School,
                            contentDescription = null,
                            tint = if (unlocked) SolinaPurple else Color.Gray,
                            modifier = Modifier.size(40.dp),
                        )
                        Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
                            Text(
                                text = gradeName(language, grade),
                                style = MaterialTheme.typography.titleLarge,
                            )
                            StarRow(stars)
                        }
                        if (!unlocked) {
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
