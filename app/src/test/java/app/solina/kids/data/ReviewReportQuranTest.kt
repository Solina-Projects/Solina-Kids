package app.solina.kids.data

import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewReportQuranTest {

    @Test
    fun parseStarsKeyOnlyAcceptsLessonKeys() {
        assertEquals(WeakLesson(Subject.MATH, 3, 2, 1), parseStarsKey("stars_math_3_2", 1))
        assertNull(parseStarsKey("stars_brain_memory_2", 1))
        assertNull(parseStarsKey("stars_story_bird", 1))
        assertNull(parseStarsKey("language", 1))
        assertNull(parseStarsKey("stars_math_x_2", 1))
    }

    @Test
    fun reviewPicksWeakestFirstAndSkipsMasteredWritingAndUnplayed() {
        val entries = listOf(
            WeakLesson(Subject.MATH, 3, 1, 2),
            WeakLesson(Subject.READING, 1, 0, 1),
            WeakLesson(Subject.READING, 2, 3, 3),
            WeakLesson(Subject.WRITING, 1, 0, 1),
            WeakLesson(Subject.MATH, 0, 0, 0),
            WeakLesson(Subject.MATH, 9, 0, 1),
            WeakLesson(Subject.MATH, 2, 9, 1),
            WeakLesson(Subject.MATH, 1, 2, 2),
            WeakLesson(Subject.READING, 4, 4, 2),
        )
        val picked = pickReviewLessons(entries)
        assertEquals(3, picked.size)
        assertEquals(WeakLesson(Subject.READING, 1, 0, 1), picked[0])
        assertTrue(picked.drop(1).all { it.stars == 2 })
        assertTrue(picked.none { it.subject == Subject.WRITING })
    }

    private fun event(day: Int, kind: LogKind, section: String, stars: Int, now: Long) =
        LogEvent(now - day * 86_400_000L - 1000, kind, section, "x", stars)

    @Test
    fun reportCountsOnlyTheLastSevenDaysOfRealActivity() {
        val now = 1_800_000_000_000L
        val utc = TimeZone.getTimeZone("UTC")
        val events = listOf(
            event(0, LogKind.QUIZ, "reading", 3, now),
            event(0, LogKind.QUIZ, "math", 1, now),
            event(2, LogKind.STORY, "stories", 0, now),
            event(3, LogKind.TECH, "app", 0, now),
            event(10, LogKind.QUIZ, "math", 3, now),
        )
        val report = buildReport(events, now, 7, utc)
        assertEquals(3, report.activities)
        assertEquals(2, report.activeDays)
        assertEquals(2.0, report.averageStars!!, 0.001)
        assertEquals(setOf("reading", "math", "stories"), report.perSection.map { it.first }.toSet())
    }

    @Test
    fun emptyReportHasNoAverage() {
        val report = buildReport(emptyList(), 1_800_000_000_000L)
        assertEquals(0, report.activities)
        assertNull(report.averageStars)
    }

    @Test
    fun generatedSurahsAreWellFormedAndDoNotClashWithTheCore() {
        val numbers = quranSurahs.map { it.number }
        assertEquals(numbers.size, numbers.toSet().size)
        assertEquals(numbers.sorted(), numbers)
        assertTrue(1 in numbers && 114 in numbers)
        for (surah in quranSurahs) {
            assertTrue(surah.verses.isNotEmpty())
            for (v in surah.verses) {
                assertTrue(v.arabic.isNotBlank() && v.translationFa.isNotBlank() && v.translationEn.isNotBlank())
            }
        }
    }
}
