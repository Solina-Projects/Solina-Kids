package app.solina.kids.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WritingVocabTest {

    @Test
    fun everyTextGradeLessonHasFiveCompleteWords() {
        for (grade in 3..6) for (lesson in 0 until LESSONS_PER_GRADE) {
            val words = vocabForLesson(grade, lesson)
            assertEquals("g$grade l$lesson", 5, words.size)
            for (lang in AppLanguage.values()) {
                val items = writingVocabFor(lang, grade, lesson)
                assertEquals(5, items.size)
                assertEquals(5, items.map { it.word }.toSet().size)
                items.forEach {
                    assertTrue(it.word.length in 2..12)
                    assertTrue("no spaces/ZWNJ: ${it.word}", it.word.none { c -> c == ' ' || c == '‌' })
                    assertTrue(it.emoji!!.isNotEmpty())
                }
            }
        }
    }

    @Test
    fun otherGradesHaveNoVocab() {
        listOf(0, 1, 2, 7).forEach { assertTrue(vocabForLesson(it, 0).isEmpty()) }
        assertTrue(vocabForLesson(3, LESSONS_PER_GRADE).isEmpty())
    }

    @Test
    fun vocabMatchesTheReadingTextTopics() {
        // Same number of lessons as reading texts, so lesson N lines up with text N.
        for (grade in 3..6) assertEquals(passagesForGrade(grade).size, LESSONS_PER_GRADE)
    }
}
