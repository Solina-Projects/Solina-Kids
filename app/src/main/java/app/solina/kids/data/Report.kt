package app.solina.kids.data

import java.util.TimeZone

/** Parent summary of the last few days, built from the on-device activity log. */
data class WeeklyReport(
    val days: Int,
    val activeDays: Int,
    val activities: Int,
    /** Average stars of the activities that earned stars; null if none did. */
    val averageStars: Double?,
    /** Activities per section (reading, math, ...), most active first. */
    val perSection: List<Pair<String, Int>>,
)

private const val DAY_MILLIS = 24L * 60 * 60 * 1000

private val countedKinds = setOf(LogKind.QUIZ, LogKind.LESSON, LogKind.BRAIN, LogKind.STORY)

fun buildReport(
    events: List<LogEvent>,
    nowMillis: Long,
    days: Int = 7,
    zone: TimeZone = TimeZone.getDefault(),
): WeeklyReport {
    val from = nowMillis - days * DAY_MILLIS
    val mine = events.filter { it.kind in countedKinds && it.timeMillis in from..nowMillis }
    val activeDays = mine.map { (it.timeMillis + zone.getOffset(it.timeMillis)) / DAY_MILLIS }.toSet().size
    val starred = mine.filter { it.stars > 0 }
    return WeeklyReport(
        days = days,
        activeDays = activeDays,
        activities = mine.size,
        averageStars = if (starred.isEmpty()) null else starred.sumOf { it.stars }.toDouble() / starred.size,
        perSection = mine.groupingBy { it.section }.eachCount().toList().sortedByDescending { it.second },
    )
}
