package app.solina.kids.data

/**
 * Phonics-first reading (Danak / Starfall / Montessori pattern).
 *
 * Letters are taught in FREQUENCY order (most used sounds first), grouped by
 * SHAPE FAMILY (letters that share one body, dots differ — ب پ ت ث is one
 * body), NOT in A–Z / الفبا order. That cuts 32 Persian shapes to ~18 bodies.
 *
 * Persian/Arabic: every letter is shown in all 4 forms from day one
 * (isolated / initial / medial / final), and vowel marks (harakat) are shown
 * in full for grades 0-2 (ages 4-7) and fade out by grades 3-4.
 */

// --- Teaching order (most frequent sounds first) ---

private val phonicsOrderFa = listOf(
    "ا", "م", "ب", "س", "ت", "ن", "د", "ر", "و", "ی", "ل", "ک",
    "ز", "ف", "گ", "ح", "خ", "ج", "چ", "ش", "ق", "ع", "ه", "پ",
    "ص", "ط", "ظ", "ض", "غ", "ث", "ذ", "ژ",
)

private val phonicsOrderAr = listOf(
    "ا", "ب", "م", "ن", "ت", "س", "ل", "ر", "د", "و", "ي", "ك",
    "ح", "ج", "ف", "ق", "ش", "خ", "ع", "غ", "ص", "ز", "ط", "ظ",
    "ض", "ث", "ذ", "ه",
)

private val phonicsOrderEn = listOf(
    "S", "A", "T", "P", "I", "N", "M", "D", "G", "O", "C", "K",
    "E", "U", "R", "H", "B", "F", "L", "J", "V", "W", "X", "Y", "Z", "Q",
)

/** Alphabet letters reordered into phonics teaching order. */
fun phonicsLettersFor(language: AppLanguage): List<LetterItem> {
    val letters = lettersFor(language)
    val order = when (language) {
        AppLanguage.FA -> phonicsOrderFa
        AppLanguage.AR -> phonicsOrderAr
        AppLanguage.EN -> phonicsOrderEn
    }
    val byLetter = letters.associateBy { it.letter }
    return order.mapNotNull { byLetter[it] } + letters.filter { it.letter !in order }
}

// --- Shape families (one body, dots differ) ---

private val familiesFa: List<List<String>> = listOf(
    listOf("ب", "پ", "ت", "ث"),
    listOf("ج", "چ", "ح", "خ"),
    listOf("د", "ذ"),
    listOf("ر", "ز", "ژ"),
    listOf("س", "ش"),
    listOf("ص", "ض"),
    listOf("ط", "ظ"),
    listOf("ع", "غ"),
    listOf("ف", "ق"),
    listOf("ک", "گ"),
)

private val familiesAr: List<List<String>> = listOf(
    listOf("ب", "ت", "ث", "ن", "ي"),
    listOf("ج", "ح", "خ"),
    listOf("د", "ذ"),
    listOf("ر", "ز"),
    listOf("س", "ش"),
    listOf("ص", "ض"),
    listOf("ط", "ظ"),
    listOf("ع", "غ"),
    listOf("ف", "ق"),
)

/** Letters that share the same body as [letter] (its shape family). */
fun shapeFamily(letter: String, language: AppLanguage): List<String> {
    val families = when (language) {
        AppLanguage.FA -> familiesFa
        AppLanguage.AR -> familiesAr
        AppLanguage.EN -> return listOf(letter)
    }
    return families.firstOrNull { letter in it } ?: listOf(letter)
}

// --- Four letter forms (FA/AR) ---

/** Letters that never join to the next letter (ا د ذ ر ز ژ و). */
private val nonJoiners = setOf("ا", "د", "ذ", "ر", "ز", "ژ", "و")

/**
 * The 4 forms of a letter: isolated, initial, medial, final.
 * Built from the tatweel (ـ): initial = letter + ـ, medial = ـ + letter + ـ,
 * final = ـ + letter. Non-joiners keep their isolated form at the start.
 * English returns upper + lower case instead.
 */
fun letterForms(letter: String, language: AppLanguage): List<String> {
    if (language == AppLanguage.EN) return listOf(letter, letter.lowercase())
    val tatweel = "ـ"
    return if (letter in nonJoiners) {
        listOf(letter, letter, "$tatweel$letter", "$tatweel$letter")
    } else {
        listOf(letter, "$letter$tatweel", "$tatweel$letter$tatweel", "$tatweel$letter")
    }
}

// --- Vowel marks: full for grades 0-2, faded by grades 3-4 ---

private val vocalizedFa = mapOf(
    "ا" to "اَسب", "ب" to "بابا", "پ" to "پَرَنده", "ت" to "توپ",
    "ث" to "ثَمَر", "ج" to "جوجِه", "چ" to "چَتر", "ح" to "حَلوا",
    "خ" to "خَرگوش", "د" to "دَست", "ذ" to "ذُرَّت", "ر" to "روباه",
    "ز" to "زَنبور", "ژ" to "ژاکِت", "س" to "سیب", "ش" to "شیر",
    "ص" to "صُبح", "ض" to "ضَرب", "ط" to "طاووس", "ظ" to "ظَرف",
    "ع" to "عَسَل", "غ" to "غُروب", "ف" to "فیل", "ق" to "قورباغِه",
    "ک" to "کِتاب", "گ" to "گُربه", "ل" to "لاک‌پُشت", "م" to "مادَر",
    "ن" to "نان", "و" to "وَزغ", "ه" to "هِندِوانه", "ی" to "یَخ",
)

private val vocalizedAr = mapOf(
    "ا" to "أَسَد", "ب" to "بَطَّة", "ت" to "تُفَّاح", "ث" to "ثَعْلَب",
    "ج" to "جَمَل", "ح" to "حِصان", "خ" to "خُبْز", "د" to "دُبّ",
    "ذ" to "ذِئْب", "ر" to "رُمّان", "ز" to "زَهْرَة", "س" to "سَمَكَة",
    "ش" to "شَمْس", "ص" to "صَقْر", "ض" to "ضِفْدَع", "ط" to "طائِر",
    "ظ" to "ظَبْي", "ع" to "عُصْفور", "غ" to "غَزال", "ف" to "فِيل",
    "ق" to "قَمَر", "ك" to "كِتاب", "ل" to "لَبَن", "م" to "مَوْز",
    "ن" to "نَحْلَة", "ه" to "هَدِيَّة", "و" to "وَرْدَة", "ي" to "يَد",
)

/**
 * The example word as shown to the child: fully vocalized (with harakat)
 * for grades 0-2, plain from grade 3 on (marks fade by grades 3-4).
 */
fun displayWord(item: LetterItem, grade: Int, language: AppLanguage): String {
    if (grade > 2) return item.word
    return when (language) {
        AppLanguage.FA -> vocalizedFa[item.letter] ?: item.word
        AppLanguage.AR -> vocalizedAr[item.letter] ?: item.word
        AppLanguage.EN -> item.word
    }
}
