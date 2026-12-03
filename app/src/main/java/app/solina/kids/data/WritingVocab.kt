package app.solina.kids.data

/**
 * Writing for grades 3-6: lesson N practises (trace, copy, write from memory)
 * five key words of the reading text of lesson N (see Passages.kt).
 * Grades 3-4 use the first set of 6, grades 5-6 the second.
 */
private fun w(emoji: String, fa: String, ar: String, en: String) = Concept(emoji, fa, ar, en)

private val vocabEarly: List<List<Concept>> = listOf(
    listOf(w("🐝", "زنبور", "نحلة", "bee"), w("🍯", "عسل", "عسل", "honey"), w("🌸", "گل", "زهرة", "flower"), w("🏠", "کندو", "خلية", "hive"), w("👑", "ملکه", "ملكة", "queen")),
    listOf(w("☀️", "خورشید", "شمس", "sun"), w("☁️", "ابر", "سحابة", "cloud"), w("🌧️", "باران", "مطر", "rain"), w("🌊", "دریا", "بحر", "sea"), w("💧", "قطره", "قطرة", "drop")),
    listOf(w("🌳", "درخت", "شجرة", "tree"), w("🍎", "میوه", "فاكهة", "fruit"), w("🐦", "پرنده", "عصفور", "bird"), w("🌿", "برگ", "ورقة", "leaf"), w("🪺", "لانه", "عش", "nest")),
    listOf(w("🧼", "صابون", "صابون", "soap"), w("😴", "خواب", "نوم", "sleep"), w("🏃", "ورزش", "رياضة", "sport"), w("🦷", "دندان", "أسنان", "teeth"), w("🥛", "شیر", "حليب", "milk")),
    listOf(w("🐪", "شتر", "جمل", "camel"), w("🏜️", "بیابان", "صحراء", "desert"), w("🏖️", "شن", "رمل", "sand"), w("🐫", "کوهان", "سنام", "hump"), w("🥵", "گرما", "حر", "heat")),
    listOf(w("🚗", "ماشین", "سيارة", "car"), w("🛣️", "خیابان", "شارع", "street"), w("🖐️", "دست", "يد", "hand"), w("🚦", "چراغ", "إشارة", "light"), w("🧒", "کودک", "طفل", "child")),
)

private val vocabLater: List<List<Concept>> = listOf(
    listOf(w("🌍", "زمین", "أرض", "earth"), w("☀️", "خورشید", "شمس", "sun"), w("🌙", "شب", "ليل", "night"), w("🌅", "روز", "نهار", "day"), w("🔄", "چرخش", "دوران", "spin")),
    listOf(w("🦋", "پروانه", "فراشة", "butterfly"), w("🥚", "تخم", "بيضة", "egg"), w("🐛", "کرم", "يرقة", "caterpillar"), w("🍃", "برگ", "ورقة", "leaf"), w("🪽", "بال", "جناح", "wing")),
    listOf(w("📖", "کتاب", "كتاب", "book"), w("👨‍⚕️", "پزشک", "طبيب", "doctor"), w("🎓", "دانشمند", "عالم", "scholar"), w("🏫", "دانشگاه", "جامعة", "university"), w("💊", "دارو", "دواء", "medicine")),
    listOf(w("♻️", "بازیافت", "تدوير", "recycle"), w("📄", "کاغذ", "ورق", "paper"), w("🍶", "شیشه", "زجاج", "glass"), w("🧴", "پلاستیک", "بلاستيك", "plastic"), w("🗑️", "زباله", "قمامة", "rubbish")),
    listOf(w("🌊", "اقیانوس", "محيط", "ocean"), w("🐋", "نهنگ", "حوت", "whale"), w("🐟", "ماهی", "سمكة", "fish"), w("🏖️", "ساحل", "شاطئ", "beach"), w("🧂", "نمک", "ملح", "salt")),
    listOf(w("🛰️", "ماهواره", "قمر", "satellite"), w("🚀", "موشک", "صاروخ", "rocket"), w("🌦️", "هوا", "طقس", "weather"), w("📡", "سیگنال", "إشارة", "signal"), w("🗺️", "نقشه", "خريطة", "map")),
)

/** Key words of one writing lesson of a text grade (3-6); empty otherwise. */
fun vocabForLesson(grade: Int, lesson: Int): List<Concept> = when (grade) {
    3, 4 -> vocabEarly.getOrNull(lesson)
    5, 6 -> vocabLater.getOrNull(lesson)
    else -> null
} ?: emptyList()

/** The same words as tracing items (for WritingScreen). */
fun writingVocabFor(language: AppLanguage, grade: Int, lesson: Int): List<LetterItem> =
    vocabForLesson(grade, lesson).map { c ->
        val word = c.word(language)
        LetterItem(letter = word.take(1), word = word, speakText = word, emoji = c.emoji)
    }
