package app.solina.kids.data

import kotlin.random.Random

/** One multiple-choice math question. */
data class MathQuestion(
    val text: String,
    val options: List<Int>,
    val answer: Int,
)

/** Build 4 distinct options around the correct answer, shuffled. */
private fun makeOptions(answer: Int, random: Random): List<Int> {
    val set = linkedSetOf(answer)
    val deltas = listOf(1, -1, 2, -2, 10, -10, 5, -5, 3, -3)
    var i = 0
    while (set.size < 4 && i < deltas.size) {
        val candidate = answer + deltas[i]
        if (candidate >= 0) set.add(candidate)
        i++
    }
    var extra = answer + 7
    while (set.size < 4) {
        set.add(extra)
        extra += 4
    }
    return set.shuffled(random)
}

private fun q(text: String, answer: Int, random: Random) =
    MathQuestion(text, makeOptions(answer, random), answer)

/**
 * Generate 10 questions for a grade.
 * 0 = preschool: counting 1-10 + "what comes after"
 * 1 = + / - within 10
 * 2 = + / - within 100
 * 3 = multiplication tables 2-5
 * 4 = multiplication up to 9x9 + simple division
 * 5 = bigger x / ÷ + fractions (half / quarter)
 * 6 = fractions + simple word problems
 * grades 2-5 also mix in ~30% word problems (WordProblems.kt)
 *
 * [hard] = true for paid lessons 4-6 of a grade: same skills, bigger numbers.
 */
fun generateMathQuestions(
    grade: Int,
    language: AppLanguage,
    random: Random = Random.Default,
    hard: Boolean = false,
): List<MathQuestion> {
    val s = stringsFor(language)
    val list = mutableListOf<MathQuestion>()
    repeat(10) {
        // Grades 2-5: about 3 in 10 questions are story problems (grade 6 has its own below).
        val kinds = wordProblemKinds(grade)
        val story = if (kinds > 0 && random.nextInt(10) < 3) {
            wordProblemQuestion(grade, random.nextInt(kinds), language, hard, random)
        } else {
            null
        }
        if (story != null) {
            list.add(story)
            return@repeat
        }
        when (grade) {
            0 -> {
                if (random.nextBoolean()) {
                    val n = if (hard) random.nextInt(11, 21) else random.nextInt(1, 11)
                    val stars = "⭐".repeat(n)
                    list.add(q("${s.howMany}\n$stars", n, random))
                } else {
                    val n = if (hard) random.nextInt(10, 20) else random.nextInt(1, 10)
                    list.add(q("${s.afterNumber}\n$n", n + 1, random))
                }
            }
            1 -> {
                val max = if (hard) 20 else 10
                // Concrete -> pictorial -> symbolic: half the questions use
                // real objects (apples) instead of bare numerals (Math Kids pattern).
                if (!hard && random.nextBoolean()) {
                    val a = random.nextInt(0, 6)
                    val b = random.nextInt(0, 6 - a)
                    val applesA = "🍎".repeat(a)
                    val applesB = "🍎".repeat(b)
                    if (random.nextBoolean()) {
                        list.add(q("$applesA + $applesB = ?", a + b, random))
                    } else {
                        val big = a + b
                        val applesBig = "🍎".repeat(big)
                        list.add(q("$applesBig - $applesA = ?", b, random))
                    }
                } else {
                    val a = random.nextInt(0, max + 1)
                    val b = random.nextInt(0, max + 1 - a)
                    if (random.nextBoolean()) {
                        list.add(q("$a + $b = ?", a + b, random))
                    } else {
                        val big = a + b
                        list.add(q("$big - $a = ?", b, random))
                    }
                }
            }
            2 -> {
                if (hard) {
                    val a = random.nextInt(10, 100)
                    val b = random.nextInt(10, 100)
                    if (random.nextBoolean()) {
                        list.add(q("$a + $b = ?", a + b, random))
                    } else {
                        val big = a + b
                        list.add(q("$big - $a = ?", b, random))
                    }
                } else {
                    val a = random.nextInt(10, 100)
                    val b = random.nextInt(1, 10)
                    if (random.nextBoolean()) {
                        list.add(q("$a + $b = ?", a + b, random))
                    } else {
                        list.add(q("$a - $b = ?", a - b, random))
                    }
                }
            }
            3 -> {
                val a = if (hard) random.nextInt(6, 10) else random.nextInt(2, 6)
                val b = random.nextInt(2, 11)
                list.add(q("$a × $b = ?", a * b, random))
            }
            4 -> {
                if (random.nextBoolean()) {
                    val top = if (hard) 13 else 10
                    val a = random.nextInt(2, top)
                    val b = random.nextInt(2, top)
                    list.add(q("$a × $b = ?", a * b, random))
                } else {
                    val b = random.nextInt(2, 10)
                    val ans = if (hard) random.nextInt(10, 13) else random.nextInt(2, 10)
                    list.add(q("${b * ans} ÷ $b = ?", ans, random))
                }
            }
            5 -> {
                when (random.nextInt(4)) {
                    0 -> {
                        val a = if (hard) random.nextInt(100, 1000) else random.nextInt(11, 100)
                        val b = random.nextInt(2, 10)
                        list.add(q("$a × $b = ?", a * b, random))
                    }
                    1 -> {
                        val b = random.nextInt(2, 13)
                        val ans = if (hard) random.nextInt(100, 200) else random.nextInt(11, 100)
                        list.add(q("${b * ans} ÷ $b = ?", ans, random))
                    }
                    2 -> {
                        val n = if (hard) listOf(20, 24, 40, 100).random(random)
                        else listOf(4, 6, 8, 10, 12, 20).random(random)
                        if (random.nextBoolean()) {
                            list.add(q(s.halfOf(n), n / 2, random))
                        } else {
                            list.add(q(s.quarterOf(n), n / 4, random))
                        }
                    }
                    else -> { // percent (grades 5-6: fractions / decimals / percent)
                        val pct = listOf(10, 25, 50, 75).random(random)
                        val n = if (pct == 25 || pct == 75) listOf(20, 40, 60, 100).random(random)
                        else listOf(10, 20, 30, 40, 50, 100).random(random)
                        list.add(q(s.percentOf(pct, n), n * pct / 100, random))
                    }
                }
            }
            else -> { // grade 6: fractions + percent + word problems
                when (random.nextInt(4)) {
                    0 -> {
                        val n = if (hard) listOf(24, 40, 60, 100).random(random)
                        else listOf(6, 8, 12, 16, 20, 24, 40).random(random)
                        if (random.nextBoolean()) {
                            list.add(q(s.halfOf(n), n / 2, random))
                        } else {
                            list.add(q(s.quarterOf(n), n / 4, random))
                        }
                    }
                    1 -> { // percent
                        val pct = listOf(10, 20, 25, 50, 75).random(random)
                        val n = if (pct == 25 || pct == 75) listOf(20, 40, 60, 100, 200).random(random)
                        else listOf(10, 20, 30, 40, 50, 100, 200).random(random)
                        list.add(q(s.percentOf(pct, n), n * pct / 100, random))
                    }
                    2 -> { // word problem: apples in baskets
                        val baskets = if (hard) random.nextInt(5, 10) else random.nextInt(2, 7)
                        val each = if (hard) random.nextInt(6, 13) else random.nextInt(2, 10)
                        val text = when (language) {
                            AppLanguage.FA -> "${s.wordProblemIntro}\n$baskets سبد داریم، در هر سبد $each سیب است. همه سیب‌ها چند تا هستند؟"
                            AppLanguage.AR -> "${s.wordProblemIntro}\nلدينا $baskets سلال، في كل سلة $each تفاحة. كم عدد التفاح كله؟"
                            AppLanguage.EN -> "${s.wordProblemIntro}\nWe have $baskets baskets, with $each apples in each. How many apples in all?"
                        }
                        list.add(q(text, baskets * each, random))
                    }
                    else -> { // word problem: share equally
                        val friends = if (hard) random.nextInt(5, 10) else random.nextInt(2, 7)
                        val each = if (hard) random.nextInt(10, 21) else random.nextInt(2, 13)
                        val text = when (language) {
                            AppLanguage.FA -> "${s.wordProblemIntro}\n${each * friends} شیرینی داریم و بین $friends دوست به‌طور مساوی تقسیم می‌کنیم. به هر دوست چند شیرینی می‌رسد؟"
                            AppLanguage.AR -> "${s.wordProblemIntro}\nلدينا ${each * friends} حلوى نقسمها بالتساوي على $friends أصدقاء. كم حلوى لكل صديق؟"
                            AppLanguage.EN -> "${s.wordProblemIntro}\nWe share ${each * friends} sweets equally between $friends friends. How many sweets does each friend get?"
                        }
                        list.add(q(text, each, random))
                    }
                }
            }
        }
    }
    return list
}

/** Stars for a round (research: mastery = 80% to pass, no penalty for wrong answers). */
fun starsForScore(score: Int, total: Int): Int = when {
    total == 0 -> 0
    score == total -> 3
    score * 100 / total >= 80 -> 2
    score * 100 / total >= 50 -> 1
    else -> 0
}

/** Passed a lesson = at least 80% correct. */
fun passed(score: Int, total: Int): Boolean =
    total > 0 && score * 100 / total >= 80
