package app.solina.kids.data

/**
 * Pictures per letter/word — Phase 1.
 *
 * Every letter/word has a clear picture. In Phase 1 the bundled pictures are
 * emoji illustrations (offline, in the APK, same concept in all 3 languages —
 * the caption changes with the chosen language, e.g. horse = اسب / حصان).
 * Real photos / custom illustrations replace them later through the same
 * slot: put the drawable in res/drawable and return its resource id from
 * [letterImageRes]; when it returns non-null the app shows the image
 * instead of the emoji. Nothing else changes.
 */

/** Emoji picture for a letter's example word. */
fun letterEmoji(language: AppLanguage, letter: String): String {
    val map = when (language) {
        AppLanguage.FA -> mapOf(
            "ا" to "🐴", "ب" to "👨", "پ" to "🐦", "ت" to "⚽",
            "ث" to "🍎", "ج" to "🐤", "چ" to "☂️", "ح" to "🍮",
            "خ" to "🐰", "د" to "✋", "ذ" to "🌽", "ر" to "🦊",
            "ز" to "🐝", "ژ" to "🧥", "س" to "🍎", "ش" to "🦁",
            "ص" to "🌅", "ض" to "✖️", "ط" to "🦚", "ظ" to "🍽️",
            "ع" to "🍯", "غ" to "🌇", "ف" to "🐘", "ق" to "🐸",
            "ک" to "📖", "گ" to "🐱", "ل" to "🐢", "م" to "👩",
            "ن" to "🍞", "و" to "🐸", "ه" to "🍉", "ی" to "🧊",
        )
        AppLanguage.AR -> mapOf(
            "ا" to "🦁", "ب" to "🦆", "ت" to "🍎", "ث" to "🦊",
            "ج" to "🐪", "ح" to "🐴", "خ" to "🍞", "د" to "🐻",
            "ذ" to "🐺", "ر" to "🍎", "ز" to "🌸", "س" to "🐟",
            "ش" to "☀️", "ص" to "🦅", "ض" to "🐸", "ط" to "🐦",
            "ظ" to "🦌", "ع" to "🐦", "غ" to "🦌", "ف" to "🐘",
            "ق" to "🌙", "ك" to "📖", "ل" to "🥛", "م" to "🍌",
            "ن" to "🐝", "ه" to "🎁", "و" to "🌹", "ي" to "✋",
        )
        AppLanguage.EN -> mapOf(
            "A" to "🍎", "B" to "⚽", "C" to "🐱", "D" to "🐶",
            "E" to "🥚", "F" to "🐟", "G" to "🍇", "H" to "🏠",
            "I" to "🍦", "J" to "🧃", "K" to "🪁", "L" to "🦁",
            "M" to "🌙", "N" to "🐦", "O" to "🍊", "P" to "🖊️",
            "Q" to "👸", "R" to "🌈", "S" to "☀️", "T" to "🌳",
            "U" to "☂️", "V" to "🎻", "W" to "🐳", "X" to "🎶",
            "Y" to "🪀", "Z" to "🦓",
        )
    }
    return map[letter] ?: "⭐"
}

/**
 * Future real picture for a letter's example word.
 * Returns a drawable resource id, or null (Phase 1: always null → emoji).
 * To add a real picture: drop e.g. `pic_horse.png` in res/drawable and
 * return R.drawable.pic_horse for ("fa", "ا") here.
 */
fun letterImageRes(language: AppLanguage, letter: String): Int? = null
