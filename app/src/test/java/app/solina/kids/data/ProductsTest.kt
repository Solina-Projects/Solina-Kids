package app.solina.kids.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProductsTest {

    @Test
    fun productIds_areEightDistinctAndIncludeUnlockAll() {
        assertEquals(8, ALL_PRODUCT_IDS.size)
        assertEquals(8, ALL_PRODUCT_IDS.toSet().size)
        assertTrue(PRODUCT_UNLOCK_ALL in ALL_PRODUCT_IDS)
        assertEquals("solina_kids_grade_0", ALL_PRODUCT_IDS.first())
    }

    @Test
    fun freeLessons_areOpenWithoutPurchase() {
        for (grade in 0..6) {
            for (lesson in 0 until FREE_LESSONS) {
                assertTrue(isLessonUnlocked(emptySet(), grade, lesson))
            }
            for (lesson in FREE_LESSONS until LESSONS_PER_GRADE) {
                assertFalse(isLessonUnlocked(emptySet(), grade, lesson))
            }
        }
    }

    @Test
    fun gradePack_opensOnlyItsOwnGrade() {
        val owned = setOf(gradePackProductId(2))
        assertTrue(isLessonUnlocked(owned, 2, 5))
        assertFalse(isLessonUnlocked(owned, 1, 5))
        assertFalse(isLessonUnlocked(owned, 3, 5))
        assertTrue(isGradeOpen(owned, 2))
        assertFalse(isGradeOpen(owned, 3))
    }

    @Test
    fun unlockAll_opensEverything() {
        val owned = setOf(PRODUCT_UNLOCK_ALL)
        for (grade in 0..6) {
            assertTrue(isGradeOpen(owned, grade))
            for (lesson in 0 until LESSONS_PER_GRADE) {
                assertTrue(isLessonUnlocked(owned, grade, lesson))
            }
        }
    }

    @Test
    fun brainStages_firstThreeFree_restNeedUnlockAllOnly() {
        for (stage in 0 until FREE_BRAIN_STAGES) {
            assertTrue(isBrainStageUnlocked(emptySet(), stage))
        }
        assertFalse(isBrainStageUnlocked(emptySet(), FREE_BRAIN_STAGES))
        // Grade packs must NOT open the brain games (README rule).
        val allGradePacks = (0..6).map { gradePackProductId(it) }.toSet()
        assertFalse(isBrainStageUnlocked(allGradePacks, FREE_BRAIN_STAGES))
        assertTrue(isBrainStageUnlocked(setOf(PRODUCT_UNLOCK_ALL), 5))
    }

    @Test
    fun brainDifficulty_followsAgeBands() {
        assertEquals(0, brainStageDifficulty(0))
        assertEquals(0, brainStageDifficulty(1))
        assertEquals(1, brainStageDifficulty(2))
        assertEquals(1, brainStageDifficulty(3))
        assertEquals(2, brainStageDifficulty(4))
        assertEquals(2, brainStageDifficulty(5))
    }
}
