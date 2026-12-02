package app.solina.kids.data

/**
 * Freemium store: product IDs and unlock rules.
 *
 * Products (same IDs in Google Play, and later in Cafe Bazaar):
 *   solina_kids_grade_0 ... solina_kids_grade_6  — one pack per grade
 *   solina_kids_unlock_all                        — every grade, forever
 *
 * Rule: the first [FREE_LESSONS] lessons of every subject + grade are free
 * (for trying the app). The rest need the grade pack or Unlock All.
 */
const val FREE_LESSONS = 3
const val LESSONS_PER_GRADE = 6

const val PRODUCT_UNLOCK_ALL = "solina_kids_unlock_all"

fun gradePackProductId(grade: Int): String = "solina_kids_grade_$grade"

val ALL_PRODUCT_IDS: List<String> =
    (0..6).map { gradePackProductId(it) } + PRODUCT_UNLOCK_ALL

/** True if this lesson can be played with the given purchased products. */
fun isLessonUnlocked(purchased: Set<String>, grade: Int, lesson: Int): Boolean {
    if (lesson < FREE_LESSONS) return true
    if (PRODUCT_UNLOCK_ALL in purchased) return true
    return gradePackProductId(grade) in purchased
}

/** True if a whole grade is open (grade packs also open the grade itself). */
fun isGradeOpen(purchased: Set<String>, grade: Int): Boolean {
    if (PRODUCT_UNLOCK_ALL in purchased) return true
    return gradePackProductId(grade) in purchased
}

/** Localized title of a product, for the store screen. */
fun productTitle(language: AppLanguage, productId: String): String {
    val s = stringsFor(language)
    if (productId == PRODUCT_UNLOCK_ALL) return s.unlockAll
    val grade = productId.removePrefix("solina_kids_grade_").toIntOrNull() ?: return productId
    return s.gradePack(grade)
}

/** Localized description of a product, for the store screen. */
fun productDescription(language: AppLanguage, productId: String): String {
    val s = stringsFor(language)
    if (productId == PRODUCT_UNLOCK_ALL) return s.unlockAllDesc
    return s.gradePackDesc
}
