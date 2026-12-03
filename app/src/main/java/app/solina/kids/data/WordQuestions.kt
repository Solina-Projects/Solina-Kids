package app.solina.kids.data

import kotlin.random.Random

/** The mini-games of the word grades (1 = words, 2 = sentences). */
enum class WordTask {
    /** Grade 1: a picture is shown, pick its word. */
    PICTURE_TO_WORD,

    /** Grade 1: the word is spoken, pick its picture. */
    LISTEN_PICK_PICTURE,

    /** Grade 1: put scrambled letters in order. */
    BUILD_WORD,

    /** Grade 2: a sentence with a gap, pick the missing word. */
    FILL_BLANK,

    /** Grade 2: put scrambled words in order. */
    BUILD_SENTENCE,

    /** Grade 2: a picture is shown, pick the sentence that matches it. */
    PICK_SENTENCE,

    /** Grades 3-6: a question about the text that was just read. */
    READ_ANSWER,
}

/** Questions per round (research: 5-8 items, then switch activity). */
const val WORD_QUESTIONS_PER_ROUND = 5

sealed interface WordQuestion {
    val task: WordTask
    val emoji: String

    /** Text to read aloud for this question ("" = nothing). */
    val speak: String
}

/** Pick one of [options]; [answer] is always one of them. */
data class ChoiceQuestion(
    override val task: WordTask,
    override val emoji: String,
    /** Big text under the picture ("" = none). */
    val prompt: String,
    override val speak: String,
    val options: List<String>,
    val answer: String,
    /** True when each option is a single emoji (shown as big squares). */
    val optionsAreEmoji: Boolean,
) : WordQuestion

/** Put [tiles] in the order of [target] (tiles are used by position). */
data class BuildQuestion(
    override val task: WordTask,
    override val emoji: String,
    val target: List<String>,
    val tiles: List<String>,
    override val speak: String,
    /** "" for letters (they join into one word), " " for sentence words. */
    val joiner: String,
) : WordQuestion

/** Words that can be built from letter tiles: 3..6 letters, no space / ZWNJ. */
fun isBuildableWord(plain: String): Boolean =
    plain.length in 3..6 && plain.none { it == ' ' || it == '‌' }

/** What the text-to-speech engine should say (Persian marks are not read well). */
fun speakableText(language: AppLanguage, text: String): String =
    if (language == AppLanguage.FA) stripMarks(text) else text

private fun <T> scrambled(items: List<T>, random: Random): List<T> {
    if (items.size < 2 || items.all { it == items.first() }) return items
    repeat(20) {
        val candidate = items.shuffled(random)
        if (candidate != items) return candidate
    }
    return items.reversed()
}

private fun allConcepts(): List<Concept> = wordThemes.flatMap { it.concepts }

private fun pictureToWord(language: AppLanguage, theme: WordTheme, random: Random): List<WordQuestion> =
    theme.concepts.shuffled(random).take(WORD_QUESTIONS_PER_ROUND).map { concept ->
        val wrong = theme.concepts.filter { it != concept }.shuffled(random).take(2)
        ChoiceQuestion(
            task = WordTask.PICTURE_TO_WORD,
            emoji = concept.emoji,
            prompt = "",
            speak = concept.word(language),
            options = (listOf(concept) + wrong).shuffled(random).map { it.word(language) },
            answer = concept.word(language),
            optionsAreEmoji = false,
        )
    }

private fun listenPickPicture(language: AppLanguage, random: Random): List<WordQuestion> {
    val pool = allConcepts()
    return pool.shuffled(random).take(WORD_QUESTIONS_PER_ROUND).map { concept ->
        val wrong = pool.filter { it.emoji != concept.emoji }.shuffled(random).take(2)
        ChoiceQuestion(
            task = WordTask.LISTEN_PICK_PICTURE,
            emoji = "",
            prompt = "",
            speak = concept.word(language),
            options = (listOf(concept) + wrong).shuffled(random).map { it.emoji },
            answer = concept.emoji,
            optionsAreEmoji = true,
        )
    }
}

private fun buildWord(language: AppLanguage, random: Random): List<WordQuestion> {
    val pool = allConcepts().filter { isBuildableWord(stripMarks(it.word(language))) }
    return pool.shuffled(random).take(WORD_QUESTIONS_PER_ROUND).map { concept ->
        val plain = stripMarks(concept.word(language))
        val letters = plain.map { it.toString() }
        BuildQuestion(
            task = WordTask.BUILD_WORD,
            emoji = concept.emoji,
            target = letters,
            tiles = scrambled(letters, random),
            speak = concept.word(language),
            joiner = "",
        )
    }
}

private fun fillBlank(language: AppLanguage, theme: Int, random: Random): List<WordQuestion> =
    sentencesForTheme(theme).shuffled(random).take(WORD_QUESTIONS_PER_ROUND).map { item ->
        val sentence = item.lang(language)
        ChoiceQuestion(
            task = WordTask.FILL_BLANK,
            emoji = item.emoji,
            prompt = sentence.withGap,
            speak = sentence.full,
            options = listOf(sentence.answer, sentence.wrong1, sentence.wrong2).shuffled(random),
            answer = sentence.answer,
            optionsAreEmoji = false,
        )
    }

private fun buildSentence(language: AppLanguage, random: Random): List<WordQuestion> =
    sentenceItems.shuffled(random).take(WORD_QUESTIONS_PER_ROUND).map { item ->
        val full = item.lang(language).full
        val words = full.split(" ").filter { it.isNotEmpty() }
        BuildQuestion(
            task = WordTask.BUILD_SENTENCE,
            emoji = item.emoji,
            target = words,
            tiles = scrambled(words, random),
            speak = full,
            joiner = " ",
        )
    }

private fun pickSentence(language: AppLanguage, random: Random): List<WordQuestion> =
    sentenceItems.shuffled(random).take(WORD_QUESTIONS_PER_ROUND).map { item ->
        // Wrong sentences come from the same theme only, so they can't also fit the picture.
        val wrong = sentencesForTheme(item.theme).filter { it != item }.shuffled(random).take(2)
        val answer = item.lang(language).full
        ChoiceQuestion(
            task = WordTask.PICK_SENTENCE,
            emoji = item.emoji,
            prompt = "",
            speak = answer,
            options = (listOf(item) + wrong).shuffled(random).map { it.lang(language).full },
            answer = answer,
            optionsAreEmoji = false,
        )
    }

/**
 * The questions of one lesson of a word grade (1 or 2).
 *  Grade 1: lessons 0-3 picture→word per theme, 4 build a word, 5 listen + pick the picture.
 *  Grade 2: lessons 0-3 fill the gap per theme, 4 build a sentence, 5 pick the sentence.
 * Returns an empty list for a grade / lesson that is not a word lesson.
 */
fun wordLessonQuestions(
    language: AppLanguage,
    grade: Int,
    lesson: Int,
    random: Random = Random.Default,
): List<WordQuestion> {
    if (!isWordGrade(grade)) return emptyList()
    val theme = themeForLesson(lesson)
    return when {
        grade == 1 && theme != null -> pictureToWord(language, theme, random)
        grade == 1 && lesson == 4 -> buildWord(language, random)
        grade == 1 && lesson == 5 -> listenPickPicture(language, random)
        grade == 2 && theme != null -> fillBlank(language, lesson, random)
        grade == 2 && lesson == 4 -> buildSentence(language, random)
        grade == 2 && lesson == 5 -> pickSentence(language, random)
        else -> emptyList()
    }
}

/**
 * Writing, grades 1-2, lessons 0-3: trace the words of a theme.
 * Grade 1 traces the short words (up to 4 letters), grade 2 the longer ones
 * (4 letters and more). Falls back to the whole theme if a filter is empty.
 */
fun writingWordsFor(language: AppLanguage, grade: Int, lesson: Int): List<LetterItem> {
    val theme = themeForLesson(lesson) ?: return emptyList()
    val all = theme.concepts.map { concept ->
        val plain = stripMarks(concept.word(language))
        LetterItem(
            letter = plain.take(1),
            word = plain,
            speakText = plain,
            emoji = concept.emoji,
        )
    }
    val filtered = when (grade) {
        1 -> all.filter { it.word.length <= 4 }
        else -> all.filter { it.word.length >= 4 }
    }
    return filtered.ifEmpty { all }
}
