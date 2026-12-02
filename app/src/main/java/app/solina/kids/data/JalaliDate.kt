package app.solina.kids.data

import java.util.Calendar
import java.util.Locale

/**
 * Jalali (Persian) calendar — Solina Persian-first rule.
 * Used in the Parent area and the Log so a Persian-speaking parent sees
 * the date they actually use. No dependency; the well-known 33-year-cycle
 * algorithm (same math as the jalaali-js library).
 */

private val JALALI_MONTHS_FA = listOf(
    "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
    "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند",
)
private val JALALI_MONTHS_EN = listOf(
    "Farvardin", "Ordibehesht", "Khordad", "Tir", "Mordad", "Shahrivar",
    "Mehr", "Aban", "Azar", "Dey", "Bahman", "Esfand",
)

fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
    val gDaysInMonth = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
    val gy2 = if (gm > 2) gy + 1 else gy
    var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400)
    var i = 0
    while (i < gm - 1) {
        days += gDaysInMonth[i]
        i++
    }
    days += gd
    var jy = -1595 + (33 * (days / 12053))
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
        jy += (days - 1) / 365
        days = (days - 1) % 365
    }
    val jm: Int
    val jd: Int
    if (days < 186) {
        jm = 1 + (days / 31)
        jd = 1 + (days % 31)
    } else {
        jm = 7 + ((days - 186) / 30)
        jd = 1 + ((days - 186) % 30)
    }
    return Triple(jy, jm, jd)
}

private fun localizeDigits(text: String, language: AppLanguage): String {
    val digits = when (language) {
        AppLanguage.FA -> "۰۱۲۳۴۵۶۷۸۹"
        AppLanguage.AR -> "٠١٢٣٤٥٦٧٨٩"
        AppLanguage.EN -> "0123456789"
    }
    return text.map { ch ->
        if (ch in '0'..'9') digits[ch - '0'] else ch
    }.joinToString("")
}

/** "12 Azar 1405" / "۱۲ آذر ۱۴۰۵" — day + month name + year. */
fun formatJalaliDate(timeMillis: Long, language: AppLanguage): String {
    val cal = Calendar.getInstance(Locale.getDefault()).apply { timeInMillis = timeMillis }
    val (jy, jm, jd) = gregorianToJalali(
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH) + 1,
        cal.get(Calendar.DAY_OF_MONTH),
    )
    val monthName = if (language == AppLanguage.EN) JALALI_MONTHS_EN[jm - 1] else JALALI_MONTHS_FA[jm - 1]
    return localizeDigits("$jd $monthName $jy", language)
}

/** Jalali date + time, e.g. "۱۲ آذر ۱۴۰۵، ۱۴:۳۰". */
fun formatJalaliDateTime(timeMillis: Long, language: AppLanguage): String {
    val cal = Calendar.getInstance(Locale.getDefault()).apply { timeInMillis = timeMillis }
    val hh = cal.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
    val mm = cal.get(Calendar.MINUTE).toString().padStart(2, '0')
    val separator = if (language == AppLanguage.EN) ", " else "، "
    return formatJalaliDate(timeMillis, language) + separator + localizeDigits("$hh:$mm", language)
}
