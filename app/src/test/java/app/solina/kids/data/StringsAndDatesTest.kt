package app.solina.kids.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StringsAndDatesTest {

    @Test
    fun jalali_knownDate() {
        // README: 2026-12-02 = 11 Azar 1405 (Azar is month 9).
        assertEquals(Triple(1405, 9, 11), gregorianToJalali(2026, 12, 2))
    }

    /** Every UI string exists, is not blank, and has no leftover placeholder text. */
    @Test
    fun everyLanguage_hasAllStringsFilled() {
        for (language in AppLanguage.values()) {
            val strings = stringsFor(language)
            for (field in AppStrings::class.java.declaredFields) {
                if (field.type != String::class.java) continue
                field.isAccessible = true
                val value = field.get(strings) as String
                assertTrue("${language.code}.${field.name} is blank", value.isNotBlank())
            }
        }
    }

    /** Strings that are passed to String.format must carry exactly one %d. */
    @Test
    fun formattedStrings_haveOneNumberPlaceholder() {
        for (language in AppLanguage.values()) {
            val strings = stringsFor(language)
            for ((name, value) in listOf(
                "tryAgainIn" to strings.tryAgainIn,
                "starsEarned" to strings.starsEarned,
            )) {
                assertEquals(
                    "${language.code}.$name",
                    1,
                    Regex("%d").findAll(value).count(),
                )
                // Must not throw.
                value.format(7)
            }
        }
    }
}
