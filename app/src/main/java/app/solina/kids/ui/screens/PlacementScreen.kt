package app.solina.kids.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AppStrings
import app.solina.kids.data.PlacementState
import app.solina.kids.data.ProgressStore
import app.solina.kids.data.generateMathQuestions
import app.solina.kids.data.gradeName
import app.solina.kids.data.placementNext
import app.solina.kids.ui.components.KidButton
import app.solina.kids.ui.components.KidTopBar
import kotlinx.coroutines.launch

/**
 * "Find my level": a short adaptive maths check (data/Placement.kt). It only
 * SUGGESTS where to start — it never unlocks a grade, so purchases and the
 * normal progress rules stay untouched.
 */
@Composable
fun PlacementScreen(
    s: AppStrings,
    language: AppLanguage,
    store: ProgressStore,
    onGrades: () -> Unit,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var started by remember { mutableStateOf(false) }
    var state by remember { mutableStateOf(PlacementState()) }
    // A fresh question every time the grade or the number of misses changes.
    val question = remember(state.grade, state.misses, started) {
        generateMathQuestions(state.grade, language).random()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        KidTopBar(s.findMyLevel, onBack)
        when {
            !started -> {
                Text(s.placementHint, style = MaterialTheme.typography.titleMedium)
                KidButton("▶ ${s.start}", onClick = { started = true })
            }
            state.finished -> {
                Text("${s.yourLevelIs} ${gradeName(language, state.grade)}", style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(8.dp))
                KidButton(s.goToGrades, onClick = onGrades)
            }
            else -> {
                Text(question.text, style = MaterialTheme.typography.headlineSmall)
                question.options.forEach { option ->
                    KidButton(
                        text = option.toString(),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val next = placementNext(state, option == question.answer)
                            state = next
                            if (next.finished) scope.launch { store.savePlacement(next.grade) }
                        },
                    )
                }
            }
        }
    }
}
