package app.solina.kids.data

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PassagesTest {

    @Test
    fun textGradesAreThreeToSix() {
        assertTrue((3..6).all { isTextGrade(it) })
        assertTrue(listOf(0, 1, 2, 7).none { isTextGrade(it) })
    }

    @Test
    fun everyTextGradeHasSixLessonsOfText() {
        for (grade in 3..6) {
            assertEquals(LESSONS_PER_GRADE, passagesForGrade(grade).size)
            assertEquals(null, passageForLesson(grade, LESSONS_PER_GRADE))
        }
        assertTrue(passagesForGrade(2).isEmpty())
    }

    @Test
    fun passagesAreCompleteAndWellFormed() {
        val all = passagesForGrade(3) + passagesForGrade(5)
        assertEquals(all.size, all.map { it.id }.toSet().size)
        for (p in all) {
            assertEquals("${p.id} questions", 4, p.questions.size)
            AppLanguage.values().forEach {
                assertTrue(passageTitle(p, it).isNotBlank())
                assertTrue(passageText(p, it).length > 80)
            }
            for (q in p.questions) {
                val sizes = AppLanguage.values().map { storyQuestionOptions(q, it).size }.toSet()
                assertEquals("${p.id} option counts", 1, sizes.size)
                assertTrue(q.answer in 0 until sizes.first())
                AppLanguage.values().forEach {
                    assertTrue(storyQuestionText(q, it).isNotBlank())
                    assertEquals(sizes.first(), storyQuestionOptions(q, it).toSet().size)
                }
            }
        }
    }

    @Test
    fun lessonQuestionsAreThreeForOddGradesAndFourForEven() {
        for (grade in 3..6) for (lesson in 0 until LESSONS_PER_GRADE) for (lang in AppLanguage.values()) {
            val qs = passageLessonQuestions(lang, grade, lesson, Random(1))
            assertEquals(if (grade % 2 == 1) 3 else 4, qs.size)
            for (q in qs) {
                q as ChoiceQuestion
                assertTrue(q.answer in q.options)
                assertTrue(q.prompt.isNotBlank())
            }
        }
        assertTrue(passageLessonQuestions(AppLanguage.EN, 2, 0).isEmpty())
    }
}
