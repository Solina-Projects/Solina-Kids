package app.solina.kids.data

/**
 * Two content engines — the gap no global app covers in one place:
 * no leader (Khan, Duolingo ABC, ABCmouse) goes past grade 2, while
 * Prodigy starts at grade 1 (math only) and Danabin covers grades 1-6
 * (Persian only). Solina Kids runs preschool → grade 6 in one app, so
 * content is split into two engines with different rules:
 *
 * EARLY (preschool–grade 2, ages 4-8): audio-first (the child cannot read
 * yet — every instruction is spoken), full vowel marks, concrete objects
 * in math, big UI, short 5-item rounds, no fail.
 *
 * LATER (grades 3-6, ages 8-12): the child reads; vowel marks faded,
 * symbolic math (multi-digit ×/÷, fractions, percent), longer words,
 * comprehension and word problems.
 *
 * Patterns are borrowed from ALL 18 apps in the research report, whatever
 * grades they cover — what matters is the mechanic and teaching method
 * (Khan's adaptive path, Duolingo ABC's tracing, Prodigy's adaptive math,
 * Starfall's phonics order, Danak's Persian phonics), not their grade range.
 */
enum class Engine {
    EARLY,
    LATER,
}

fun engineForGrade(grade: Int): Engine = if (grade <= 2) Engine.EARLY else Engine.LATER

data class EngineConfig(
    /** Every instruction is spoken (required for pre-readers). */
    val audioFirst: Boolean,
    /** Show vowel marks / harakat on example words. */
    val showVowels: Boolean,
    /** Math uses real objects / pictures before bare symbols. */
    val concreteMath: Boolean,
    /** Questions per round (research: 5-8 items, then switch activity). */
    val questionsPerRound: Int,
)

fun engineConfig(grade: Int): EngineConfig = when (engineForGrade(grade)) {
    Engine.EARLY -> EngineConfig(
        audioFirst = true,
        showVowels = true,
        concreteMath = true,
        questionsPerRound = 5,
    )
    Engine.LATER -> EngineConfig(
        audioFirst = false,
        showVowels = false,
        concreteMath = false,
        questionsPerRound = 8,
    )
}
