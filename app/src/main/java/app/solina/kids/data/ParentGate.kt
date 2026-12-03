package app.solina.kids.data

import kotlin.random.Random

/** One gate question: a × b + c. Needs a multiplication step, so a young
 *  child who can only add small numbers cannot simply solve it. */
data class GateQuestion(val a: Int, val b: Int, val c: Int) {
    val answer: Int get() = a * b + c
}

fun newGateQuestion(random: Random = Random): GateQuestion =
    GateQuestion(random.nextInt(6, 10), random.nextInt(6, 10), random.nextInt(11, 30))

/** The right answer plus 3 distinct wrong ones close to it, shuffled. */
fun gateOptions(answer: Int, random: Random = Random): List<Int> {
    val offsets = listOf(-10, -2, -1, 1, 2, 10)
    val wrong = mutableSetOf<Int>()
    while (wrong.size < 3) {
        val w = answer + offsets.random(random)
        if (w > 0 && w != answer) wrong += w
    }
    return (wrong + answer).shuffled(random)
}

/** Lock-out after wrong gate answers: none for 2 misses, then 30 s, 60 s … max 10 min. */
fun gateLockoutMillis(failures: Int): Long {
    if (failures < 3) return 0L
    val step = (failures - 3).coerceAtMost(4)
    return (30_000L shl step).coerceAtMost(10 * 60_000L)
}
