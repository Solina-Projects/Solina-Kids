package app.solina.kids.data

/**
 * Reading content for grades 1-2 (grade 0 stays letters-only):
 *  - grade 1 = WORDS, in 4 picture themes (8 words each)
 *  - grade 2 = SENTENCES, 5 per theme, built from the grade-1 vocabulary
 *
 * Persian / Arabic text is stored fully vocalized (harakat), as the README
 * rule says for ages 4-7. [stripMarks] gives the plain spelling. All text
 * was written for this app (no copyrighted material). A native speaker
 * should review the Arabic before release.
 */

/** Harakat + shadda + dagger alif. */
private val MARKS = Regex("[ً-ْٰ]")

/** Plain spelling: the same text without short-vowel marks. */
fun stripMarks(text: String): String = text.replace(MARKS, "")

/** One word in all three languages, with its picture. */
data class Concept(val emoji: String, val fa: String, val ar: String, val en: String) {
    fun word(language: AppLanguage): String = when (language) {
        AppLanguage.FA -> fa
        AppLanguage.AR -> ar
        AppLanguage.EN -> en
    }
}

data class WordTheme(
    val id: String,
    val emoji: String,
    val titleFa: String,
    val titleAr: String,
    val titleEn: String,
    val concepts: List<Concept>,
) {
    fun title(language: AppLanguage): String = when (language) {
        AppLanguage.FA -> titleFa
        AppLanguage.AR -> titleAr
        AppLanguage.EN -> titleEn
    }
}

/** The 4 themes = the 4 free/paid theme lessons (lessons 1-4) of grade 1 and 2. */
val wordThemes: List<WordTheme> = listOf(
    WordTheme(
        id = "animals", emoji = "🐾",
        titleFa = "حیوانات", titleAr = "الحيوانات", titleEn = "Animals",
        concepts = listOf(
            Concept("🐱", "گُربه", "قِطَّة", "cat"),
            Concept("🐶", "سَگ", "كَلْب", "dog"),
            Concept("🐟", "ماهی", "سَمَكَة", "fish"),
            Concept("🐴", "اَسب", "حِصان", "horse"),
            Concept("🐮", "گاو", "بَقَرَة", "cow"),
            Concept("🐑", "گوسفَند", "خَرُوف", "sheep"),
            Concept("🐰", "خَرگوش", "أَرْنَب", "rabbit"),
            Concept("🐦", "پَرَنده", "عُصْفور", "bird"),
        ),
    ),
    WordTheme(
        id = "food", emoji = "🍎",
        titleFa = "خوراکی‌ها", titleAr = "الطعام", titleEn = "Food",
        concepts = listOf(
            Concept("🍎", "سیب", "تُفّاحَة", "apple"),
            Concept("🍞", "نان", "خُبْز", "bread"),
            Concept("🥛", "شیر", "حَلِيب", "milk"),
            Concept("💧", "آب", "ماء", "water"),
            Concept("🍌", "مَوز", "مَوْز", "banana"),
            Concept("🍇", "اَنگور", "عِنَب", "grapes"),
            Concept("🍉", "هِندِوانه", "بِطِّيخ", "watermelon"),
            Concept("🍚", "بِرِنج", "أُرْز", "rice"),
        ),
    ),
    WordTheme(
        id = "family", emoji = "👨‍👩‍👧",
        titleFa = "خانواده و بدن", titleAr = "الأسرة والجسم", titleEn = "Family and body",
        concepts = listOf(
            Concept("👩", "مادَر", "أُمّ", "mother"),
            Concept("👨", "پِدَر", "أَب", "father"),
            Concept("👦", "پِسَر", "وَلَد", "boy"),
            Concept("👧", "دُختَر", "بِنْت", "girl"),
            Concept("✋", "دَست", "يَد", "hand"),
            Concept("👁️", "چَشم", "عَيْن", "eye"),
            Concept("👂", "گوش", "أُذُن", "ear"),
            Concept("👃", "بینی", "أَنْف", "nose"),
        ),
    ),
    WordTheme(
        id = "around", emoji = "🏠",
        titleFa = "دور و بر من", titleAr = "من حَوْلي", titleEn = "Around me",
        concepts = listOf(
            Concept("📖", "کِتاب", "كِتاب", "book"),
            Concept("✏️", "مِداد", "قَلَم", "pencil"),
            Concept("⚽", "توپ", "كُرَة", "ball"),
            Concept("🚗", "ماشین", "سَيّارَة", "car"),
            Concept("🏠", "خانه", "بَيْت", "house"),
            Concept("🌳", "دِرَخت", "شَجَرَة", "tree"),
            Concept("☀️", "خورشید", "شَمْس", "sun"),
            Concept("🌙", "ماه", "قَمَر", "moon"),
        ),
    ),
)

/** Reading grades that use words / sentences instead of the alphabet. */
fun isWordGrade(grade: Int): Boolean = grade in 1..2

/** Lessons 0-3 of a word grade are one theme each. */
fun themeForLesson(lesson: Int): WordTheme? = wordThemes.getOrNull(lesson)

// ---------------------------------------------------------------------
// Sentences (grade 2)
// ---------------------------------------------------------------------

/**
 * One sentence in one language. [template] has exactly one "{}" for the gap;
 * [answer] fills it, [wrong1] / [wrong2] are clearly wrong words for it.
 */
data class SentenceLang(
    val template: String,
    val answer: String,
    val wrong1: String,
    val wrong2: String,
) {
    val full: String get() = template.replace("{}", answer)
    val withGap: String get() = template.replace("{}", "____")
}

data class SentenceItem(
    val emoji: String,
    /** Index into [wordThemes]. */
    val theme: Int,
    val fa: SentenceLang,
    val ar: SentenceLang,
    val en: SentenceLang,
) {
    fun lang(language: AppLanguage): SentenceLang = when (language) {
        AppLanguage.FA -> fa
        AppLanguage.AR -> ar
        AppLanguage.EN -> en
    }
}

private fun sl(template: String, answer: String, wrong1: String, wrong2: String) =
    SentenceLang(template, answer, wrong1, wrong2)

val sentenceItems: List<SentenceItem> = listOf(
    // ---- Animals ----
    SentenceItem(
        "🐱", 0,
        sl("{} شیر می‌خورَد.", "گُربه", "کِتاب", "دِرَخت"),
        sl("{} تَشْرَبُ الحَلِيب.", "القِطَّة", "الكِتاب", "الشَّجَرَة"),
        sl("The {} drinks milk.", "cat", "book", "tree"),
    ),
    SentenceItem(
        "🐟", 0,
        sl("{} در آب شنا می‌کنَد.", "ماهی", "سیب", "ماشین"),
        sl("{} تَسْبَحُ في الماء.", "السَّمَكَة", "التُّفّاحَة", "السَّيّارَة"),
        sl("The {} swims in the water.", "fish", "apple", "car"),
    ),
    SentenceItem(
        "🐦", 0,
        sl("{} در آسمان می‌پَرَد.", "پَرَنده", "نان", "خانه"),
        sl("{} يَطِيرُ في السَّماء.", "العُصْفور", "البَيْت", "الكِتاب"),
        sl("The {} flies in the sky.", "bird", "house", "ball"),
    ),
    SentenceItem(
        "🐴", 0,
        sl("{} سریع می‌دَوَد.", "اَسب", "کِتاب", "ماه"),
        sl("{} يَجْرِي بِسُرْعَة.", "الحِصان", "الكِتاب", "القَمَر"),
        sl("The {} runs fast.", "horse", "pencil", "moon"),
    ),
    SentenceItem(
        "🐰", 0,
        sl("{} هَویج می‌خورَد.", "خَرگوش", "ماشین", "مِداد"),
        sl("{} يَأْكُلُ الجَزَر.", "الأَرْنَب", "القَلَم", "البَيْت"),
        sl("The {} eats a carrot.", "rabbit", "car", "pencil"),
    ),
    // ---- Food ----
    SentenceItem(
        "🍎", 1,
        sl("من {} می‌خورَم.", "سیب", "ماشین", "دِرَخت"),
        sl("أَنا آكُلُ {}.", "تُفّاحَة", "سَيّارَة", "شَجَرَة"),
        sl("I eat a red {}.", "apple", "car", "book"),
    ),
    SentenceItem(
        "🥛", 1,
        sl("من {} می‌نوشَم.", "شیر", "نان", "سیب"),
        sl("أَنا أَشْرَبُ {}.", "حَلِيب", "خُبْز", "تُفّاحَة"),
        sl("I drink {}.", "milk", "bread", "apples"),
    ),
    SentenceItem(
        "🍞", 1,
        sl("پِدَر {} می‌خَرَد.", "نان", "ماه", "دِرَخت"),
        sl("الأَبُ يَشْتَري {}.", "الخُبْز", "القَمَر", "الشَّجَرَة"),
        sl("Father buys {}.", "bread", "moon", "trees"),
    ),
    SentenceItem(
        "🐒", 1,
        sl("میمون {} دوست دارَد.", "مَوز", "کِتاب", "خانه"),
        sl("القِرْدُ يُحِبُّ {}.", "المَوْز", "الكِتاب", "البَيْت"),
        sl("The monkey likes {}.", "bananas", "books", "houses"),
    ),
    SentenceItem(
        "🍉", 1,
        sl("ما {} می‌خوریم.", "هِندِوانه", "ماشین", "مِداد"),
        sl("نَحْنُ نَأْكُلُ {}.", "بِطِّيخ", "قَلَم", "سَيّارَة"),
        sl("We eat {}.", "watermelon", "pencils", "cars"),
    ),
    // ---- Family and body ----
    SentenceItem(
        "👩", 2,
        sl("{} برایم شام می‌پَزَد.", "مادَر", "توپ", "ماه"),
        sl("{} تَطْبُخُ العَشاء.", "الأُمّ", "الكُرَة", "القَمَر"),
        sl("My {} cooks dinner.", "mother", "ball", "moon"),
    ),
    SentenceItem(
        "👨", 2,
        sl("{} به سَرِ کار می‌رَوَد.", "پِدَر", "سیب", "دِرَخت"),
        sl("{} يَذْهَبُ إِلى العَمَل.", "الأَب", "الكِتاب", "القَلَم"),
        sl("My {} goes to work.", "father", "apple", "book"),
    ),
    SentenceItem(
        "👁️", 2,
        sl("من با {} می‌بینَم.", "چَشم", "گوش", "دَست"),
        sl("أَنا أَرى بِ{}.", "العَيْن", "الأُذُن", "اليَد"),
        sl("I see with my {}.", "eyes", "ears", "hands"),
    ),
    SentenceItem(
        "👂", 2,
        sl("من با {} می‌شنوَم.", "گوش", "چَشم", "بینی"),
        sl("أَنا أَسْمَعُ بِ{}.", "الأُذُن", "العَيْن", "اليَد"),
        sl("I hear with my {}.", "ears", "eyes", "nose"),
    ),
    SentenceItem(
        "👃", 2,
        sl("من با {} بو می‌کنَم.", "بینی", "چَشم", "دَست"),
        sl("أَنا أَشُمُّ بِ{}.", "الأَنْف", "العَيْن", "اليَد"),
        sl("I smell with my {}.", "nose", "eyes", "hands"),
    ),
    // ---- Around me ----
    SentenceItem(
        "📖", 3,
        sl("من {} می‌خوانَم.", "کِتاب", "ماشین", "توپ"),
        sl("أَنا أَقْرَأُ {}.", "الكِتاب", "الكُرَة", "السَّيّارَة"),
        sl("I read a {}.", "book", "ball", "car"),
    ),
    SentenceItem(
        "⚽", 3,
        sl("پِسَر با {} بازی می‌کنَد.", "توپ", "خانه", "دِرَخت"),
        sl("الوَلَدُ يَلْعَبُ بِ{}.", "الكُرَة", "البَيْت", "الشَّجَرَة"),
        sl("The boy plays with a {}.", "ball", "house", "tree"),
    ),
    SentenceItem(
        "🚗", 3,
        sl("{} در خیابان می‌رَوَد.", "ماشین", "دِرَخت", "خانه"),
        sl("{} تَسِيرُ في الشّارِع.", "السَّيّارَة", "الشَّجَرَة", "الكُرَة"),
        sl("The {} drives on the road.", "car", "tree", "house"),
    ),
    SentenceItem(
        "☀️", 3,
        sl("{} در روز می‌تابَد.", "خورشید", "کِتاب", "دِرَخت"),
        sl("{} تُشْرِقُ في النَّهار.", "الشَّمْس", "الشَّجَرَة", "الكُرَة"),
        sl("The {} shines in the day.", "sun", "book", "car"),
    ),
    SentenceItem(
        "🌙", 3,
        sl("{} شب‌ها در آسمان است.", "ماه", "ماشین", "کِتاب"),
        sl("{} في السَّماء لَيْلاً.", "القَمَر", "الكِتاب", "البَيْت"),
        sl("The {} is in the sky at night.", "moon", "book", "house"),
    ),
)

/** The 5 sentences of one theme (a grade-2 theme lesson). */
fun sentencesForTheme(theme: Int): List<SentenceItem> = sentenceItems.filter { it.theme == theme }
