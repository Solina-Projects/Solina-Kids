package app.solina.kids.data

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoreContentTest {

    @Test
    fun storyIdsAreUniqueAndEveryBandHasStories() {
        assertEquals(stories.size, stories.map { it.id }.toSet().size)
        StoryBand.values().forEach { band -> assertTrue(stories.any { it.band == band }) }
    }

    @Test
    fun storiesAreCompleteInAllLanguages() {
        for (story in stories) {
            AppLanguage.values().forEach { lang ->
                assertTrue("${story.id} title $lang", storyTitle(story, lang).isNotBlank())
                story.chapters.forEach {
                    assertTrue("${story.id} chapter $lang", storyChapterText(it, lang).isNotBlank())
                }
            }
            if (story.band == StoryBand.LATER) assertEquals("${story.id} chapters", 2, story.chapters.size)
            if (story.band == StoryBand.MIDDLE) assertTrue("${story.id} questions", story.questions.isNotEmpty())
            for (q in story.questions) {
                val sizes = AppLanguage.values().map { storyQuestionOptions(q, it).size }.toSet()
                assertEquals("${story.id} option counts", 1, sizes.size)
                assertTrue(q.answer in 0 until sizes.first())
                AppLanguage.values().forEach { assertTrue(storyQuestionText(q, it).isNotBlank()) }
            }
        }
    }

    @Test
    fun prophetStoriesAreComplete() {
        assertEquals(prophetStories.size, prophetStories.map { it.id }.toSet().size)
        for (s in prophetStories) AppLanguage.values().forEach {
            assertTrue(prophetStoryTitle(s, it).isNotBlank())
            assertTrue(prophetStoryText(s, it).isNotBlank())
        }
    }

    @Test
    fun ethicsQuestionsAreWellFormed() {
        for (q in ethicsQuestions) {
            val sizes = AppLanguage.values().map { ethicsQuestionOptions(q, it).size }.toSet()
            assertEquals(1, sizes.size)
            assertTrue(q.answer in 0 until sizes.first())
            AppLanguage.values().forEach { assertTrue(ethicsQuestionText(q, it).isNotBlank()) }
        }
    }

    @Test
    fun wordProblemsAreValidForEveryKindAndLanguage() {
        val random = Random(7)
        for (grade in 2..5) {
            for (kind in 0 until wordProblemKinds(grade)) {
                for (lang in AppLanguage.values()) for (hard in listOf(false, true)) repeat(40) {
                    val q = wordProblemQuestion(grade, kind, lang, hard, random)!!
                    assertTrue("g$grade k$kind: ${q.text}", q.answer >= 0)
                    assertTrue(q.answer in q.options)
                    assertEquals(4, q.options.toSet().size)
                    assertTrue(q.options.all { it >= 0 })
                    assertTrue("placeholder left: ${q.text}", !q.text.contains('$') && !q.text.contains('{'))
                }
            }
        }
    }

    @Test
    fun noWordProblemsOutsideGrades2To5() {
        listOf(0, 1, 6).forEach { assertEquals(0, wordProblemKinds(it)) }
        assertEquals(null, wordProblemQuestion(1, 0, AppLanguage.EN, false))
    }

    @Test
    fun mathRoundsStillHaveTenValidQuestions() {
        for (grade in 0..6) for (hard in listOf(false, true)) for (lang in AppLanguage.values()) {
            val round = generateMathQuestions(grade, lang, Random(grade * 31 + 1), hard)
            assertEquals(10, round.size)
            round.forEach { assertTrue(it.answer in it.options) }
        }
    }
}
