package app.solina.kids.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PlacementTest {

    private fun run(vararg answers: Boolean): PlacementState =
        answers.fold(PlacementState()) { state, ok -> placementNext(state, ok) }

    @Test
    fun correctAnswersGoUpOneGradeEach() {
        val state = run(true, true, true)
        assertEquals(3, state.grade)
        assertFalse(state.finished)
    }

    @Test
    fun oneMissGivesASecondChanceAtTheSameGrade() {
        val state = run(true, false)
        assertEquals(1, state.grade)
        assertFalse(state.finished)
        assertEquals(2, run(true, false, true).grade)
    }

    @Test
    fun twoMissesInARowStopTheTestAtThatGrade() {
        val state = run(true, true, false, false)
        assertTrue(state.finished)
        assertEquals(2, state.grade)
        // Answers after the end change nothing.
        assertEquals(state, placementNext(state, true))
    }

    @Test
    fun failingGradeZeroTwiceSuggestsGradeZero() {
        val state = run(false, false)
        assertTrue(state.finished)
        assertEquals(0, state.grade)
    }

    @Test
    fun answeringEverythingFinishesAtTheLastGrade() {
        val state = run(*BooleanArray(PLACEMENT_LAST_GRADE + 1) { true })
        assertTrue(state.finished)
        assertEquals(PLACEMENT_LAST_GRADE, state.grade)
    }

    @Test
    fun aMissIsForgottenAfterACorrectAnswer() {
        // miss, hit, miss: not two in a row, so the test goes on.
        assertFalse(run(false, true, false).finished)
    }
}
