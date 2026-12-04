package app.solina.kids.data

/** Highest grade of the app (0 = preschool). */
const val PLACEMENT_LAST_GRADE = 6

/**
 * Adaptive placement (maths): start at grade 0 and go up one grade for every
 * correct answer. A wrong answer gives one more question at the same grade;
 * two wrong answers in a row stop the test at that grade. Answering grade 6
 * correctly also ends it. [grade] is the suggested starting grade once
 * [finished] is true.
 */
data class PlacementState(val grade: Int = 0, val misses: Int = 0, val finished: Boolean = false)

fun placementNext(state: PlacementState, correct: Boolean): PlacementState {
    if (state.finished) return state
    return if (correct) {
        if (state.grade >= PLACEMENT_LAST_GRADE) state.copy(misses = 0, finished = true)
        else PlacementState(state.grade + 1, 0, false)
    } else {
        val misses = state.misses + 1
        if (misses >= 2) state.copy(misses = misses, finished = true) else state.copy(misses = misses)
    }
}
