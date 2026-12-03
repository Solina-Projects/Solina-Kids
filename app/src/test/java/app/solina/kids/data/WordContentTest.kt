package app.solina.kids.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class WordContentTest {

    private val languages = AppLanguage.values().toList()

    @Test
    fun stripMarks_removesShortVowelsOnly() {
        assertEquals("گربه", stripMarks("گُربه"))
        assertEquals("تفاحة", stripMarks("تُفّاحَة"))
        assertEquals("cat", stripMarks("cat"))
    }

    @Test
    fun themes_haveFourThemesOfEightFilledWords() {
        assertEquals(4, wordThemes.size)
        for (theme in wordThemes) {
            assertEquals(theme.id, 8, theme.concepts.size)
            assertTrue(theme.titleFa.isNotBlank() && theme.titleAr.isNotBlank() && theme.titleEn.isNotBlank())
            for (concept in theme.concepts) {
                assertTrue(concept.emoji.isNotBlank())
                for (language in languages) {
                    assertTrue("${theme.id}/${concept.emoji}/$language", concept.word(language).isNotBlank())
                }
            }
        }
    }

    @Test
    fun conceptPictures_areUnique() {
        val all = wordThemes.flatMap { it.concepts }.map { it.emoji }
        assertEquals(all.size, all.toSet().size)
    }

    @Test
    fun sentences_fiveInEachTheme_wellFormed() {
        assertEquals(20, sentenceItems.size)
        for (theme in wordThemes.indices) assertEquals(5, sentencesForTheme(theme).size)
        for (item in sentenceItems) {
            for (language in languages) {
                val s = item.lang(language)
                val label = "${item.emoji}/$language"
                assertEquals(label, 1, Regex("\\{\\}").findAll(s.template).count())
                assertEquals(label, 3, setOf(s.answer, s.wrong1, s.wrong2).size)
                assertTrue(label, s.answer.isNotBlank() && s.wrong1.isNotBlank() && s.wrong2.isNotBlank())
                assertFalse(label, s.full.contains("{}"))
                assertTrue(label, s.withGap.contains("____"))
                assertTrue(label, s.full.split(" ").size >= 3)
            }
        }
    }

    @Test
    fun wordGrades_areOneAndTwoOnly() {
        assertFalse(isWordGrade(0))
        assertTrue(isWordGrade(1))
        assertTrue(isWordGrade(2))
        for (grade in 3..6) assertFalse(isWordGrade(grade))
        for (grade in listOf(0, 3, 4, 5, 6)) {
            assertTrue(wordLessonQuestions(AppLanguage.EN, grade, 0).isEmpty())
        }
    }

    @Test
    fun everyWordLesson_givesFiveValidQuestions() {
        val random = Random(2026)
        for (language in languages) {
            for (grade in 1..2) {
                for (lesson in 0 until LESSONS_PER_GRADE) {
                    repeat(40) {
                        val questions = wordLessonQuestions(language, grade, lesson, random)
                        val label = "$language g$grade l$lesson"
                        assertEquals(label, WORD_QUESTIONS_PER_ROUND, questions.size)
                        for (q in questions) {
                            when (q) {
                                is ChoiceQuestion -> {
                                    assertEquals(label, 3, q.options.size)
                                    assertEquals(label, 3, q.options.toSet().size)
                                    assertTrue(label, q.answer in q.options)
                                    assertTrue(label, q.speak.isNotBlank())
                                }
                                is BuildQuestion -> {
                                    assertTrue(label, q.target.isNotEmpty())
                                    assertTrue(label, q.target.none { it.isEmpty() })
                                    assertEquals(label, q.target.sorted(), q.tiles.sorted())
                                    assertTrue(label, q.speak.isNotBlank())
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun buildWord_usesOnlyBuildableWords() {
        val random = Random(7)
        for (language in languages) {
            repeat(40) {
                for (q in wordLessonQuestions(language, 1, 4, random)) {
                    q as BuildQuestion
                    assertTrue("$language ${q.target}", q.target.size in 3..6)
                }
            }
        }
    }

    @Test
    fun buildQuestions_areScrambled() {
        val random = Random(11)
        repeat(50) {
            for (q in wordLessonQuestions(AppLanguage.EN, 2, 4, random)) {
                q as BuildQuestion
                if (q.target.toSet().size > 1) assertNotEquals(q.target, q.tiles)
            }
        }
    }

    @Test
    fun writingWords_existForEveryThemeLesson() {
        for (language in languages) {
            for (grade in 1..2) {
                for (lesson in 0..3) {
                    val words = writingWordsFor(language, grade, lesson)
                    assertTrue("$language g$grade l$lesson", words.isNotEmpty())
                    assertTrue(words.all { it.word.isNotBlank() && it.emoji != null })
                }
            }
        }
    }

    @Test
    fun lessonSubtitles_areFilledForWordGrades() {
        for (language in languages) {
            val letters = lettersFor(language)
            for (grade in 1..2) {
                for (lesson in 0 until LESSONS_PER_GRADE) {
                    for (subject in listOf(Subject.READING, Subject.WRITING)) {
                        assertTrue(lessonSubtitle(language, subject, lesson, letters, grade).isNotBlank())
                    }
                }
            }
        }
    }

    @Test
    fun speakableText_dropsPersianMarksOnly() {
        assertEquals("گربه", speakableText(AppLanguage.FA, "گُربه"))
        assertEquals("قِطَّة", speakableText(AppLanguage.AR, "قِطَّة"))
    }
}
