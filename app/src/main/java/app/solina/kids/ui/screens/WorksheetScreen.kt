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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.solina.kids.data.AppLanguage
import app.solina.kids.data.AppStrings
import app.solina.kids.data.WorksheetKind
import app.solina.kids.data.gradeName
import app.solina.kids.data.worksheetPairs
import app.solina.kids.ui.components.KidButton
import app.solina.kids.ui.components.KidTopBar

/**
 * Worksheets (کاربرگ): original, generated matching sheets. Pick a grade and a
 * kind, then connect each item with its partner. Nothing is saved or sent.
 */
@Composable
fun WorksheetScreen(
    s: AppStrings,
    language: AppLanguage,
    onBack: () -> Unit,
) {
    var grade by remember { mutableIntStateOf(1) }
    var kind by remember { mutableStateOf(WorksheetKind.WORD_MATCH) }
    var sheetNo by remember { mutableIntStateOf(0) }
    val pairs = remember(grade, kind, sheetNo, language) { worksheetPairs(kind, language, grade) }
    // Right-hand column order, fixed for this sheet.
    val rightOrder = remember(pairs) { pairs.indices.shuffled() }
    var selected by remember(pairs) { mutableStateOf<Int?>(null) }
    var matched by remember(pairs) { mutableStateOf(setOf<Int>()) }
    val done = pairs.isNotEmpty() && matched.size == pairs.size
    val matchedColor = Color(0xFF66BB6A)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        KidTopBar(s.worksheets, onBack)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KidButton("−", enabled = grade > 0, onClick = { grade -= 1 })
            Text(gradeName(language, grade), style = MaterialTheme.typography.titleLarge)
            KidButton("+", enabled = grade < 6, onClick = { grade += 1 })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KidButton(
                s.matchWords,
                modifier = Modifier.weight(1f),
                containerColor = if (kind == WorksheetKind.WORD_MATCH) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                onClick = { kind = WorksheetKind.WORD_MATCH },
            )
            KidButton(
                s.matchMath,
                modifier = Modifier.weight(1f),
                containerColor = if (kind == WorksheetKind.MATH_MATCH) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                onClick = { kind = WorksheetKind.MATH_MATCH },
            )
        }
        Text(s.worksheetHint, style = MaterialTheme.typography.bodyMedium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                pairs.forEachIndexed { i, pair ->
                    KidButton(
                        pair.left,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = i !in matched,
                        containerColor = when {
                            i in matched -> matchedColor
                            selected == i -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.primary
                        },
                        onClick = { selected = i },
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                rightOrder.forEach { j ->
                    KidButton(
                        pairs[j].right,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = j !in matched,
                        containerColor = if (j in matched) matchedColor else MaterialTheme.colorScheme.primary,
                        onClick = {
                            val pick = selected
                            if (pick != null && pick == j) matched = matched + j
                            selected = null
                        },
                    )
                }
            }
        }
        if (done) {
            Text(s.sheetDone, style = MaterialTheme.typography.headlineSmall)
        }
        Spacer(Modifier.height(4.dp))
        KidButton(s.newSheet, onClick = { sheetNo += 1 })
    }
}
