package app.solina.kids.data

/**
 * Brain Games (هوش و حافظه) — extracurricular, NOT tied to any grade.
 * 4 games x 6 stages. Difficulty by age:
 *   stages 0-1: Easy (ages 4-6), 2-3: Medium (7-9), 4-5: Hard (10-12).
 * First 3 stages of each game are free; stages 3-5 need Unlock All only
 * (solina_kids_unlock_all — grade packs do NOT open brain games).
 * No timer, no penalty for wrong answers — same as the rest of the app.
 */

enum class BrainGame(val key: String) {
    MEMORY("memory"),
    PATTERN("pattern"),
    ATTENTION("attention"),
    LOGIC("logic"),
}

const val BRAIN_STAGES = 6
const val FREE_BRAIN_STAGES = 3

fun isBrainStageUnlocked(purchased: Set<String>, stage: Int): Boolean {
    if (stage < FREE_BRAIN_STAGES) return true
    return PRODUCT_UNLOCK_ALL in purchased
}

/** 0 = easy (4-6y), 1 = medium (7-9y), 2 = hard (10-12y). */
fun brainStageDifficulty(stage: Int): Int = when {
    stage < 2 -> 0
    stage < 4 -> 1
    else -> 2
}

// --- Memory Match ---

/** Number of pairs for each stage: 2,3,4,4,5,6 pairs (4..12 cards). */
fun memoryPairsForStage(stage: Int): Int = when (stage) {
    0 -> 2
    1 -> 3
    2, 3 -> 4
    4 -> 5
    else -> 6
}

val MEMORY_SYMBOLS = listOf("🍎", "🐶", "⭐", "🚗", "🌸", "🐱", "🍇", "🐘", "🎈", "🦁", "🍓", "🐢", "🐸", "🍌", "🚀", "⚽", "🦋", "🍕")

// --- Pattern completion ---

data class PatternQuestion(
    val sequence: List<String>,
    val options: List<String>,
    val answer: String,
)

/** One pattern round for a stage (shapes, colours, numbers). */
fun patternQuestionFor(stage: Int, round: Int, random: kotlin.random.Random = kotlin.random.Random.Default): PatternQuestion {
    return when {
        stage < 2 -> { // easy: ABAB shape / colour repeat
            val a = listOf("🔴", "⭐", "🍎", "🔵").random(random)
            val b = listOf("🔵", "🌙", "🍇", "🟢").random(random)
            val seq = listOf(a, b, a, b, a)
            val wrong = listOf("⭐", "🔴", "🔵", "🌙").filter { it != b }.shuffled(random).take(2)
            PatternQuestion(seq, (listOf(b) + wrong).shuffled(random), b)
        }
        stage < 4 -> { // medium: AAB / counting by 2
            if (round % 2 == 0) {
                val a = listOf("🔺", "⭐", "🍎").random(random)
                val b = listOf("🔵", "🌙", "🍇").random(random)
                val seq = listOf(a, a, b, a, a)
                val wrong = listOf(a, "🟢", "⭐").filter { it != b }.shuffled(random).take(2)
                PatternQuestion(seq, (listOf(b) + wrong).shuffled(random), b)
            } else {
                val start = random.nextInt(1, 6)
                val seq = (0..4).map { (start + it * 2).toString() }
                val answer = (start + 10).toString()
                val wrong = listOf((start + 9).toString(), (start + 11).toString())
                PatternQuestion(seq, (listOf(answer) + wrong).shuffled(random), answer)
            }
        }
        else -> { // hard: counting by 3/5, double pattern
            if (round % 2 == 0) {
                val step = listOf(3, 5).random(random)
                val start = random.nextInt(1, 6)
                val seq = (0..4).map { (start + it * step).toString() }
                val answer = (start + 5 * step).toString()
                val wrong = listOf((start + 5 * step + 1).toString(), (start + 5 * step - step).toString())
                PatternQuestion(seq, (listOf(answer) + wrong).shuffled(random), answer)
            } else {
                val a = listOf("🔴", "⭐").random(random)
                val b = listOf("🔵", "🌙").random(random)
                val seq = listOf(a, b, b, a, b)
                val wrong = listOf("🟢", a).shuffled(random).take(2)
                PatternQuestion(seq, (listOf(b) + wrong).shuffled(random), b)
            }
        }
    }
}

// --- Attention (odd one out) ---

data class AttentionRound(
    val items: List<String>,
    val oddIndex: Int,
)

/** Grid of identical emojis with one different one. Grid grows with stage. */
fun attentionRoundFor(stage: Int, random: kotlin.random.Random = kotlin.random.Random.Default): AttentionRound {
    val size = when (stage) {
        0, 1 -> 6
        2, 3 -> 9
        else -> 12
    }
    val pairs = listOf("🐶" to "🐱", "🍎" to "🍏", "⭐" to "🌙", "🔴" to "🔵", "🌸" to "🌼", "🚗" to "🚙", "🐸" to "🐢", "🍌" to "🌽", "🦋" to "🐝", "⚽" to "🏀")
    val (main, odd) = pairs.random(random)
    val oddIndex = random.nextInt(size)
    val items = List(size) { if (it == oddIndex) odd else main }
    return AttentionRound(items, oddIndex)
}

// --- Logic / IQ ---

data class LogicQuestion(
    val prompt: String,
    val options: List<String>,
    val answer: String,
)

/**
 * Logic questions: number sequences, shape sequences, categories.
 * Prompts/options are emoji + numbers, so they work in all 3 languages.
 */
fun logicQuestionFor(stage: Int, round: Int, random: kotlin.random.Random = kotlin.random.Random.Default): LogicQuestion {
    return when ((stage * 10 + round) % 3) {
        0 -> { // number sequence
            val step = if (stage < 2) 1 else if (stage < 4) 2 else 3
            val start = random.nextInt(1, 8)
            val seq = (0..3).map { start + it * step }
            val answer = (start + 4 * step).toString()
            val prompt = seq.joinToString(" ، ") + " ، ؟"
            val wrong = listOf((start + 4 * step + 1).toString(), (start + 4 * step - step).toString())
            LogicQuestion(prompt, (listOf(answer) + wrong).shuffled(random), answer)
        }
        1 -> { // category: which does not belong
            val groups = listOf(
                Triple(listOf("🍎", "🍇", "🍓", "🚗"), "🚗", "🍎"),
                Triple(listOf("🐶", "🐱", "🦁", "🌸"), "🌸", "🐶"),
                Triple(listOf("🚗", "🚙", "🚌", "🍎"), "🍎", "🚗"),
                Triple(listOf("⭐", "🌙", "☀️", "🐘"), "🐘", "⭐"),
                Triple(listOf("🐸", "🐢", "🦋", "🍕"), "🍕", "🐸"),
                Triple(listOf("⚽", "🏀", "🎈", "🍌"), "🍌", "⚽"),
                Triple(listOf("🚀", "🚗", "🚌", "🌸"), "🌸", "🚀"),
                Triple(listOf("🍕", "🍌", "🍎", "🐱"), "🐱", "🍕"),
            )
            val (items, odd, _) = groups.random(random)
            val shown = items.shuffled(random)
            LogicQuestion(shown.joinToString("  "), shown, odd)
        }
        else -> { // shape sequence
            val seq = listOf("🔴", "🔵", "🔴", "🔵", "🔴")
            val wrong = listOf("⭐", "🟢")
            LogicQuestion(seq.joinToString("  ") + "  ؟", (listOf("🔵") + wrong).shuffled(random), "🔵")
        }
    }
}
