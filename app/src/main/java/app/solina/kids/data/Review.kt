package app.solina.kids.data

/** A lesson the child played but has not mastered yet (1 or 2 stars). */
data class WeakLesson(val subject: Subject, val grade: Int, val lesson: Int, val stars: Int)

/**
 * Reads a DataStore key such as "stars_math_3_2" with its star count.
 * Returns null for every other key (brain games, stories, drawing, ...).
 */
fun parseStarsKey(name: String, stars: Int): WeakLesson? {
    val parts = name.split("_")
    if (parts.size != 4 || parts[0] != "stars") return null
    val subject = Subject.entries.firstOrNull { it.key == parts[1] } ?: return null
    val grade = parts[2].toIntOrNull() ?: return null
    val lesson = parts[3].toIntOrNull() ?: return null
    return WeakLesson(subject, grade, lesson, stars)
}

/**
 * Lessons worth repeating: reading and math lessons with 1-2 stars (writing is
 * completion-based, so a single star there is already a pass). Fewest stars
 * first, then the lowest grade and lesson. A lesson with 3 stars or no stars
 * at all (never played) is not listed.
 */
fun pickReviewLessons(entries: List<WeakLesson>, limit: Int = 3): List<WeakLesson> =
    entries
        .filter {
            it.subject != Subject.WRITING &&
                it.stars in 1..2 &&
                it.grade in 0..6 &&
                it.lesson in 0 until LESSONS_PER_GRADE
        }
        .sortedWith(compareBy({ it.stars }, { it.grade }, { it.lesson }))
        .take(limit)
