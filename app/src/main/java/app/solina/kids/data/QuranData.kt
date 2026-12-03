package app.solina.kids.data

/**
 * Short surahs of Juz 30 — Arabic text + simple Persian translation.
 * SOURCE (verified 2026-12-02, NOT typed from memory):
 *   Arabic: api.alquran.cloud/v1/surah/{n}/quran-uthmani (Tanzil Uthmani text)
 *   Persian: api.alquran.cloud/v1/surah/{n}/fa.ansarian (Ansarian translation)
 * These 5 surahs are the hand-checked core. The rest of Juz 30 is generated
 * by tools/gen_quran.py (run by the "Generate Quran data" GitHub workflow) from
 * the same API into QuranGenerated.kt. Arabic text is never typed or edited by hand.
 */
data class QuranVerse(val arabic: String, val translationFa: String, val translationEn: String)

data class QuranSurah(
    val number: Int,
    val nameAr: String,
    val nameFa: String,
    val nameEn: String,
    val verses: List<QuranVerse>,
)

/** Surah name in the app language. */
fun quranSurahName(surah: QuranSurah, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> surah.nameFa
    AppLanguage.AR -> surah.nameAr
    AppLanguage.EN -> surah.nameEn
}

/**
 * Verse translation in the app language.
 * AR returns null — the Arabic text IS the original, no translation needed.
 * EN is a simple English meaning of these famous short verses.
 */
fun quranVerseTranslation(verse: QuranVerse, language: AppLanguage): String? = when (language) {
    AppLanguage.FA -> verse.translationFa
    AppLanguage.AR -> null
    AppLanguage.EN -> verse.translationEn
}

private val coreSurahs: List<QuranSurah> = listOf(
    QuranSurah(1, "سُورَةُ ٱلْفَاتِحَةِ", "فاتحه", "Al-Fatiha", listOf(
        QuranVerse("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "به نام خدا که رحمتش بی‌اندازه است و مهربانی‌اش همیشگی.", "In the name of Allah, the Most Gracious, the Most Merciful."),
        QuranVerse("ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ", "همه ستایش ها، ویژه خدا، مالک و مربّی جهانیان است.", "All praise belongs to Allah, Lord of all the worlds."),
        QuranVerse("ٱلرَّحْمَٰنِ ٱلرَّحِيمِ", "رحمتش بی اندازه و مهربانی اش همیشگی است.", "The Most Gracious, the Most Merciful."),
        QuranVerse("مَٰلِكِ يَوْمِ ٱلدِّينِ", "مالک و فرمانروای روز پاداش و کیفر است.", "Master of the Day of Judgment."),
        QuranVerse("إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "[پروردگارا!] تنها تو را می پرستیم وتنها از تو کمک می خواهیم.", "You alone we worship, and You alone we ask for help."),
        QuranVerse("ٱهْدِنَا ٱلصِّرَٰطَ ٱلْمُسْتَقِيمَ", "ما را به راهِ راست راهنمایی کن.", "Guide us to the straight path."),
        QuranVerse("صِرَٰطَ ٱلَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ ٱلْمَغْضُوبِ عَلَيْهِمْ وَلَا ٱلضَّآلِّينَ", "راه کسانی [چون پیامبران، صدّیقان، شهیدان و صالحان که به خاطر لیاقتشان] به آنان نعمتِ [ایمان، عمل شایسته و اخلاق حسنه] عطا کردی، هم آنان که نه مورد خشم تواند و نه گمراه اند.", "The path of those You have blessed — not of those who earned Your anger, nor of those who went astray."),
    )),
    QuranSurah(108, "سُورَةُ الكَوۡثَرِ", "کوثر", "Al-Kawthar", listOf(
        QuranVerse("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ إِنَّآ أَعْطَيْنَٰكَ ٱلْكَوْثَرَ", "بی تردید ما به تو خیر فراوان [که برکت در نسل است و از فاطمه ریشه می گیرد] عطا کردیم.", "In the name of Allah, the Most Gracious, the Most Merciful. Indeed, We have given you Al-Kawthar (a river of goodness)."),
        QuranVerse("فَصَلِّ لِرَبِّكَ وَٱنْحَرْ", "پس [به شکرانه آن] برای پروردگارت نماز بخوان و شتر قربانی کن.", "So pray to your Lord and sacrifice (to Him alone)."),
        QuranVerse("إِنَّ شَانِئَكَ هُوَ ٱلْأَبْتَرُ", "یقیناً دشمن [که به] تو [زخم زبان می زند] خود بدون تبار و نسل [و بریده از همه خیرات و برکات] است.", "Indeed, your enemy is the one cut off."),
    )),
    QuranSurah(112, "سُورَةُ الإِخۡلَاصِ", "اخلاص", "Al-Ikhlas", listOf(
        QuranVerse("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ قُلْ هُوَ ٱللَّهُ أَحَدٌ", "بگو: او خدای یکتاست؛", "In the name of Allah, the Most Gracious, the Most Merciful. Say: He is Allah, the One."),
        QuranVerse("ٱللَّهُ ٱلصَّمَدُ", "خدای بی نیاز [همه موجودات هستی که نیازمند و عین فقرند برای رفع نیازشان روی به او کنند و از حضرتش گدایی نمایند.]", "Allah, the Eternal — the One needed by all."),
        QuranVerse("لَمْ يَلِدْ وَلَمْ يُولَدْ", "نزاده، و زاییده نشده است،", "He neither gives birth nor was He born."),
        QuranVerse("وَلَمْ يَكُن لَّهُۥ كُفُوًا أَحَدٌۢ", "و هیچ کس [در ذات و صفات] همانند و همتا و شبیه او نمی باشد.", "And there is none like Him."),
    )),
    QuranSurah(113, "سُورَةُ الفَلَقِ", "فلق", "Al-Falaq", listOf(
        QuranVerse("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ قُلْ أَعُوذُ بِرَبِّ ٱلْفَلَقِ", "بگو: به پروردگار سپیده دم پناه می برم،", "In the name of Allah, the Most Gracious, the Most Merciful. Say: I seek refuge in the Lord of the daybreak."),
        QuranVerse("مِن شَرِّ مَا خَلَقَ", "از زیان مخلوقاتی که [با انحرافشان از قوانین الهی به انسان] ضرر می رسانند،", "From the evil of what He has created."),
        QuranVerse("وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ", "و از زیان شب هنگامی که با تاریکی اش درآید [که در آن تاریکی انواع حیوانات موذی و انسان های فاسق و فاجر برای ضربه زدن به انسان در کمین اند]", "And from the evil of the darkness when it comes."),
        QuranVerse("وَمِن شَرِّ ٱلنَّفَّٰثَٰتِ فِى ٱلْعُقَدِ", "و از زیان زنان دمنده [که افسون و جادو] در گره ها [می دمند و با این کار شیطانی در زندگی فرد، خانواده و جامعه خسارت به بار می آورند]", "And from the evil of those who blow on knots."),
        QuranVerse("وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ", "و از زیان حسود، زمانی که حسد می ورزد.", "And from the evil of the envious when he envies."),
    )),
    QuranSurah(114, "سُورَةُ النَّاسِ", "ناس", "An-Nas", listOf(
        QuranVerse("بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ قُلْ أَعُوذُ بِرَبِّ ٱلنَّاسِ", "بگو: پناه می برم به پروردگار مردم", "In the name of Allah, the Most Gracious, the Most Merciful. Say: I seek refuge in the Lord of people."),
        QuranVerse("مَلِكِ ٱلنَّاسِ", "[به] پادشاه مردم", "The King of people."),
        QuranVerse("إِلَٰهِ ٱلنَّاسِ", "[به] معبود مردم", "The God of people."),
        QuranVerse("مِن شَرِّ ٱلْوَسْوَاسِ ٱلْخَنَّاسِ", "از زیان وسوسه گر کمین گرفته و پنهان،", "From the evil of the whisperer who hides."),
        QuranVerse("ٱلَّذِى يُوَسْوِسُ فِى صُدُورِ ٱلنَّاسِ", "آنکه همواره در سینه های مردم وسوسه می کند", "Who whispers into the hearts of people."),
        QuranVerse("مِنَ ٱلْجِنَّةِ وَٱلنَّاسِ", "از جنّیان و آدمیان.", "From among jinn and people."),
    )),
)

/** Core surahs plus the generated ones, in Mushaf order (Al-Fatiha first). */
val quranSurahs: List<QuranSurah> = (coreSurahs + generatedSurahs).distinctBy { it.number }.sortedBy { it.number }
