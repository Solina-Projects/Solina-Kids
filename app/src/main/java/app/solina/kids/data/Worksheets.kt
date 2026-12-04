package app.solina.kids.data

import kotlin.random.Random

/** Number of pairs on one matching worksheet. */
const val MATCH_PAIRS = 5

/** One pair to connect: [left] belongs with [right]. All rights on a sheet are different. */
data class MatchPair(val left: String, val right: String)

enum class WorksheetKind { WORD_MATCH, MATH_MATCH }

/** All concepts (picture + word) usable for [grade]: school words for 0-2, text key words for 3-6. */
private fun conceptsForGrade(grade: Int): List<Concept> = when {
    grade <= 2 -> wordThemes.flatMap { it.concepts }
    else -> (0 until LESSONS_PER_GRADE).flatMap { vocabForLesson(grade, it) }
}

/** Picture <-> word. Needs at least [MATCH_PAIRS] concepts with different words. */
fun wordMatchSheet(language: AppLanguage, grade: Int, random: Random = Random.Default): List<MatchPair> {
    val pool = conceptsForGrade(grade).distinctBy { it.word(language) }.distinctBy { it.emoji }
    return pool.shuffled(random).take(MATCH_PAIRS).map { MatchPair(it.emoji, it.word(language)) }
}

/**
 * Short problem <-> answer for [grade]. Only short problems (not story problems,
 * which are longer than 40 characters) are used, and every answer on the sheet is different.
 */
fun mathMatchSheet(language: AppLanguage, grade: Int, random: Random = Random.Default): List<MatchPair> {
    val pairs = linkedMapOf<String, MatchPair>() // keyed by answer so answers stay unique
    var attempts = 0
    while (pairs.size < MATCH_PAIRS && attempts < 20) {
        attempts++
        generateMathQuestions(grade, language, random).forEach { q ->
            val answer = q.answer.toString()
            // Preschool questions put the prompt and the picture on two lines: join them.
            val text = q.text.replace('\n', ' ')
            if (pairs.size < MATCH_PAIRS && text.length <= 40 && answer !in pairs) {
                pairs[answer] = MatchPair(text, answer)
            }
        }
    }
    return pairs.values.toList()
}

fun worksheetPairs(kind: WorksheetKind, language: AppLanguage, grade: Int, random: Random = Random.Default): List<MatchPair> =
    when (kind) {
        WorksheetKind.WORD_MATCH -> wordMatchSheet(language, grade, random)
        WorksheetKind.MATH_MATCH -> mathMatchSheet(language, grade, random)
    }
