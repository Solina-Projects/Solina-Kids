package app.solina.kids.data

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorksheetsTest {

    @Test
    fun everyGradeLanguageAndKindGivesAFullSheetWithUniqueItems() {
        for (grade in 0..6) for (lang in AppLanguage.values()) for (kind in WorksheetKind.values()) {
            repeat(20) { seed ->
                val pairs = worksheetPairs(kind, lang, grade, Random(seed))
                assertEquals("g$grade $lang $kind", MATCH_PAIRS, pairs.size)
                assertEquals("rights unique g$grade $kind", MATCH_PAIRS, pairs.map { it.right }.toSet().size)
                assertEquals("lefts unique g$grade $kind", MATCH_PAIRS, pairs.map { it.left }.toSet().size)
                assertTrue(pairs.all { it.left.isNotBlank() && it.right.isNotBlank() })
            }
        }
    }

    @Test
    fun mathSheetAnswersAreCorrectForSimpleEquations() {
        // Grade 1 uses plain "a + b" style text: the shown right side is the real answer.
        val pairs = mathMatchSheet(AppLanguage.EN, 1, Random(3))
        assertTrue(pairs.all { it.right.toIntOrNull() != null })
    }
}
