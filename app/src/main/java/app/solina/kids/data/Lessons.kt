package app.solina.kids.data

/**
 * Lesson structure: every subject + grade has [LESSONS_PER_GRADE] lessons.
 * Lessons 0..2 are free, lessons 3..5 are paid (see Products.kt).
 *
 * Reading / Writing: lessons 0-3 = one alphabet group each,
 *   lesson 4 = letter quiz / tracing words, lesson 5 = word quiz / free tracing.
 * Math: lessons 0-5 = 10-question rounds, lessons 3-5 are harder.
 */

/** Split the alphabet into 4 roughly equal groups. */
fun letterChunks(letters: List<LetterItem>): List<List<LetterItem>> {
    val size = (letters.size + 3) / 4
    return letters.chunked(size)
}

/** Letters used by one reading lesson (0-3: a group, 4-5: the whole alphabet). */
fun readingLessonLetters(letters: List<LetterItem>, lesson: Int): List<LetterItem> {
    if (lesson >= 4) return letters
    return letterChunks(letters).getOrElse(lesson) { letters }
}

/** Letters used by one writing lesson (0-3: a group, 4-5: the whole alphabet). */
fun writingLessonLetters(letters: List<LetterItem>, lesson: Int): List<LetterItem> {
    if (lesson >= 4) return letters
    return letterChunks(letters).getOrElse(lesson) { letters }
}

/** Short localized subtitle for a lesson card. */
fun lessonSubtitle(language: AppLanguage, subject: Subject, lesson: Int, letters: List<LetterItem>): String {
    val s = stringsFor(language)
    return when (subject) {
        Subject.READING -> when (lesson) {
            4 -> s.quizLetters
            5 -> s.quizWords
            else -> {
                val chunk = readingLessonLetters(letters, lesson)
                s.lettersRange(chunk.first().letter, chunk.last().letter)
            }
        }
        Subject.WRITING -> when (lesson) {
            4, 5 -> s.traceWords
            else -> {
                val chunk = writingLessonLetters(letters, lesson)
                s.lettersRange(chunk.first().letter, chunk.last().letter)
            }
        }
        Subject.MATH -> s.questionsLabel(10) + if (lesson >= FREE_LESSONS) " • ${s.hard}" else ""
    }
}
