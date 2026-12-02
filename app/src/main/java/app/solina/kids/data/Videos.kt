package app.solina.kids.data

/**
 * Video lessons — offline video player (Media3 / ExoPlayer).
 *
 * Phase 1: no real .mp4 files are bundled yet, so each video plays as an
 * animated Compose/Canvas lesson (letters, tracing, counting) with the
 * same big kid controls: play / pause, repeat, mute. The structure is
 * complete — title, description, language, duration, asset file slot.
 *
 * To add a real video: put e.g. `reading_letters.mp4` in
 * `app/src/main/assets/video/` and set [VideoLesson.assetFile] to
 * "video/reading_letters.mp4". The player then uses ExoPlayer on that
 * file instead of the animation. No YouTube, no internet, ever.
 *
 * The video's language follows the app language: titles/descriptions are
 * stored in all 3 languages, same concept in each.
 */

enum class VideoSection(val key: String) {
    READING("reading"),
    WRITING("writing"),
    MATH("math"),
}

data class VideoLesson(
    val id: String,
    val section: VideoSection,
    val titleFa: String,
    val titleAr: String,
    val titleEn: String,
    val descFa: String,
    val descAr: String,
    val descEn: String,
    val durationSec: Int,
    /** Asset path like "video/reading_letters.mp4", or null = animated lesson. */
    val assetFile: String? = null,
)

fun videoTitle(video: VideoLesson, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> video.titleFa
    AppLanguage.AR -> video.titleAr
    AppLanguage.EN -> video.titleEn
}

fun videoDesc(video: VideoLesson, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> video.descFa
    AppLanguage.AR -> video.descAr
    AppLanguage.EN -> video.descEn
}

val videoLessons: List<VideoLesson> = listOf(
    VideoLesson(
        id = "reading_letters",
        section = VideoSection.READING,
        titleFa = "آشنایی با حروف",
        titleAr = "التعرف على الحروف",
        titleEn = "Meet the Letters",
        descFa = "حروف را با صدا و عکس یاد بگیر",
        descAr = "تعلّم الحروف بالصوت والصورة",
        descEn = "Learn letters with sound and pictures",
        durationSec = 90,
    ),
    VideoLesson(
        id = "writing_trace",
        section = VideoSection.WRITING,
        titleFa = "کشیدن حروف",
        titleAr = "رسم الحروف",
        titleEn = "Tracing Letters",
        descFa = "ببین حرف چطور کشیده می‌شود، بعد خودت بکش",
        descAr = "شاهد كيف يُرسم الحرف، ثم ارسمه بنفسك",
        descEn = "Watch how a letter is drawn, then draw it yourself",
        durationSec = 90,
    ),
    VideoLesson(
        id = "math_counting",
        section = VideoSection.MATH,
        titleFa = "شمردن با ستاره‌ها",
        titleAr = "العدّ مع النجوم",
        titleEn = "Counting with Stars",
        descFa = "ستاره‌ها را بشمار و جمع کردن را یاد بگیر",
        descAr = "عُدّ النجوم وتعلّم الجمع",
        descEn = "Count the stars and learn to add",
        durationSec = 120,
    ),
)
