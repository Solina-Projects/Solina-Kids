package app.solina.kids.data

/**
 * Religious section — education + access to texts. Fully offline.
 *
 * Books registry: adding a 4th book later = one entry in [religiousBooks]
 * + its data file. (Nasser's list trailed off with "و ..." — room is left.)
 *
 * TEXT RULES:
 *  - Quran: Arabic text verified from api.alquran.cloud (Tanzil Uthmani)
 *    — see QuranData.kt. Never typed from memory, never edited.
 *  - Dua al-Faraj: text verified 2026-12-02 against three matching sources
 *    (ar.wikipedia.org/wiki/دعاء_الفرج, al-islam.org, almaaref.ch).
 *  - Nahj al-Balagha wisdoms: famous short hikam; hikmah numbers are the
 *    commonly cited ones — re-check against a printed Nahj before release.
 *  - Persian translations / explanations are our own simple wording for kids.
 */
enum class ReligiousBook(val key: String) {
    QURAN("quran"),
    NAHJ("nahj"),
    MAFATIH("mafatih"),
}

/** Registry — add a 4th book here later. */
val religiousBooks: List<ReligiousBook> = listOf(
    ReligiousBook.QURAN,
    ReligiousBook.NAHJ,
    ReligiousBook.MAFATIH,
)

// ---------- Nahj al-Balagha: short wisdoms for kids ----------

data class Wisdom(
    val arabic: String,
    val translationFa: String,
    val explanationFa: String,
    /** Simple English translation + explanation (for EN mode). */
    val translationEn: String,
    val explanationEn: String,
    /** Simple Arabic explanation (for AR mode — the Arabic text IS the original). */
    val explanationAr: String,
    val source: String,
)

fun wisdomTranslation(wisdom: Wisdom, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> wisdom.translationFa
    AppLanguage.AR -> wisdom.arabic
    AppLanguage.EN -> wisdom.translationEn
}

fun wisdomExplanation(wisdom: Wisdom, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> wisdom.explanationFa
    AppLanguage.AR -> wisdom.explanationAr
    AppLanguage.EN -> wisdom.explanationEn
}

val nahjWisdoms: List<Wisdom> = listOf(
    Wisdom(
        arabic = "قِيمَةُ كُلِّ امْرِئٍ مَا يُحْسِنُهُ",
        translationFa = "ارزش هر انسان به اندازه چیزی است که خوب بلد است.",
        explanationFa = "هر چه بیشتر یاد بگیری و بهتر انجام بدهی، ارزشمندتر می‌شوی.",
        translationEn = "The worth of every person is what they do well.",
        explanationEn = "The more you learn and the better you do things, the more valuable you become.",
        explanationAr = "كلما تعلمت أكثر وأتقنت عملك أكثر، أصبحت قيمتك أكبر.",
        source = "نهج‌البلاغه، حکمت ۸۱",
    ),
    Wisdom(
        arabic = "الْحِلْمُ غِطَاءٌ سَاتِرٌ، وَالْعَقْلُ حُسَامٌ قَاطِعٌ",
        translationFa = "بردباری پرده‌ای است که عیب را می‌پوشاند، و عقل شمشیری برنده است.",
        explanationFa = "وقتی صبور باشی، اشتباه‌ها کمتر دیده می‌شوند؛ و با فکر کردن، مشکل‌ها حل می‌شوند.",
        translationEn = "Patience is a covering veil, and reason is a sharp sword.",
        explanationEn = "When you are patient, mistakes are hidden; and with thinking, problems are solved.",
        explanationAr = "عندما تصبر، تُخفى الأخطاء؛ وبالتفكير تُحل المشكلات.",
        source = "نهج‌البلاغه، حکمت ۴",
    ),
    Wisdom(
        arabic = "عَجِبْتُ لِمَنْ يَقْنَطُ وَمَعَهُ الِاسْتِغْفَارُ",
        translationFa = "تعجب می‌کنم از کسی که ناامید می‌شود، در حالی که استغفار با اوست.",
        explanationFa = "هر وقت اشتباه کردی، ناامید نشو؛ از خدا کمک بخواه و دوباره تلاش کن.",
        translationEn = "I wonder at one who loses hope while forgiveness is with him.",
        explanationEn = "When you make a mistake, do not lose hope; ask God for help and try again.",
        explanationAr = "عندما تخطئ، لا تيأس؛ اطلب العون من الله وحاول مرة أخرى.",
        source = "نهج‌البلاغه، حکمت ۸۷",
    ),
    Wisdom(
        arabic = "لَا تَكُنْ عَبْدَ غَيْرِكَ وَقَدْ جَعَلَكَ اللَّهُ حُرًّا",
        translationFa = "بنده دیگری مباش، در حالی که خدا تو را آزاد آفریده است.",
        explanationFa = "تو آزاد هستی؛ برای خودت فکر کن و تصمیم خوب بگیر.",
        translationEn = "Do not be a slave to another when God has made you free.",
        explanationEn = "You are free; think for yourself and make good choices.",
        explanationAr = "أنت حر؛ فكر بنفسك واتخذ قرارات جيدة.",
        source = "نهج‌البلاغه، نامه ۳۱",
    ),
)

// ---------- Mafatih al-Jinan: short daily duas for kids ----------

data class Dua(
    val id: String,
    val nameFa: String,
    val nameAr: String,
    val nameEn: String,
    val arabic: String,
    val translationFa: String,
    /** Simple English meaning (for EN mode). AR needs no translation — the Arabic text IS the original. */
    val translationEn: String,
    val whenFa: String,
    val whenAr: String,
    val whenEn: String,
)

fun duaName(dua: Dua, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> dua.nameFa
    AppLanguage.AR -> dua.nameAr
    AppLanguage.EN -> dua.nameEn
}

fun duaTranslation(dua: Dua, language: AppLanguage): String? = when (language) {
    AppLanguage.FA -> dua.translationFa
    AppLanguage.AR -> null
    AppLanguage.EN -> dua.translationEn
}

fun duaWhen(dua: Dua, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> dua.whenFa
    AppLanguage.AR -> dua.whenAr
    AppLanguage.EN -> dua.whenEn
}

val mafatihDuas: List<Dua> = listOf(
    Dua(
        id = "faraj",
        nameFa = "دعای فرج",
        nameAr = "دُعاء الفَرَج",
        nameEn = "Dua al-Faraj",
        arabic = "اِلـهي عَظُمَ الْبَلاءُ، وَبَرِحَ الْخَفاءُ، وَانْكَشَفَ الْغِطاءُ، وَانْقَطَعَ الرَّجاءُ، وَضاقَتِ الاَْرْضُ، وَمُنِعَتِ السَّماءُ، واَنْتَ الْمُسْتَعانُ، وَاِلَيْكَ الْمُشْتَكى، وَعَلَيْكَ الْمُعَوَّلُ فِي الشِّدَّةِ والرَّخاءِ، اَللّـهُمَّ صَلِّ عَلى مُحَمَّد وَآلِ مُحَمَّد، اُولِي الاَْمْرِ الَّذينَ فَرَضْتَ عَلَيْنا طاعَتَهُمْ، وَعَرَّفْتَنا بِذلِكَ مَنْزِلَتَهُمْ، فَفَرِّجْ عَنا بِحَقِّهِمْ فَرَجاً عاجِلاً قَريباً كَلَمْحِ الْبَصَرِ اَوْ هُوَ اَقْرَبُ، يا مُحَمَّدُ يا عَلِيُّ يا عَلِيُّ يا مُحَمَّدُ اِكْفِياني فَاِنَّكُما كافِيانِ، وَانْصُراني فَاِنَّكُما ناصِرانِ، يا مَوْلانا يا صاحِبَ الزَّمانِ، الْغَوْثَ الْغَوْثَ الْغَوْثَ، اَدْرِكْني اَدْرِكْني اَدْرِكْني، السّاعَةَ السّاعَةَ السّاعَةَ، الْعَجَلَ الْعَجَلَ الْعَجَل، يا اَرْحَمَ الرّاحِمينَ، بِحَقِّ مُحَمَّد وَآلِهِ الطّاهِرينَ.",
        translationFa = "خدای من! سختی بزرگ شد و امید قطع شد و زمین تنگ شد. تو یاور ما هستی و شکایت ما به سوی توست. خدایا، بر محمد و خاندان محمد درود بفرست؛ به حق آنان گشایشی زود و نزدیک به ما بده. ای محمد و ای علی، ما را یاری کنید؛ ای مولای ما، ای صاحب زمان، به فریاد ما برس، همین حالا، زود زود! ای مهربان‌ترین مهربانان، به حق محمد و خاندان پاکش.",
        translationEn = "O God! The hardship has grown great, hope is cut off, and the earth has become narrow. You are the One we turn to for help, and our complaint is to You. O God, bless Muhammad and the family of Muhammad; by their right, grant us a quick and near relief. O Muhammad, O Ali, help us! O our Master, O Master of the Time, help us, help us, help us — now, now, now! O Most Merciful of the merciful, by the right of Muhammad and his pure family.",
        whenFa = "هر روز، برای سلامتی و فرج امام زمان",
        whenAr = "كل يوم، لسلامة إمام الزمان وفرجه",
        whenEn = "Every day, for the health and reappearance of Imam Mahdi",
    ),
    Dua(
        id = "tasbih-fatima",
        nameFa = "تسبیحات حضرت زهرا",
        nameAr = "تَسْبيحُ فاطِمَةَ",
        nameEn = "Tasbih of Fatima",
        arabic = "اَللَّهُ أَكْبَرُ (۳۴ بار) — اَلْحَمْدُ لِلَّهِ (۳۳ بار) — سُبْحَانَ اللَّهِ (۳۳ بار)",
        translationFa = "خدا بزرگ‌تر است (۳۴ بار) — ستایش مخصوص خداست (۳۳ بار) — خدا پاک و منزه است (۳۳ بار)",
        translationEn = "God is the Greatest (34 times) — All praise belongs to God (33 times) — Glory be to God (33 times)",
        whenFa = "بعد از هر نماز",
        whenAr = "بعد كل صلاة",
        whenEn = "After every prayer",
    ),
    Dua(
        id = "dhikr",
        nameFa = "ذکر کوتاه",
        nameAr = "ذِكْرٌ قَصير",
        nameEn = "Short Dhikr",
        arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
        translationFa = "خدا پاک و منزه است و ستایش مخصوص اوست؛ خدا پاک و منزه و بزرگ است.",
        translationEn = "Glory be to God, and praise be to Him; glory be to God, the Great.",
        whenFa = "هر وقت، صبح و شب",
        whenAr = "في أي وقت، صباحاً ومساءً",
        whenEn = "Any time, morning and evening",
    ),
)

// ---------- Religious education: wudu & prayer, step by step ----------

data class RitualStep(
    val emoji: String,
    val titleFa: String,
    val titleAr: String,
    val titleEn: String,
    val descFa: String,
    val descAr: String,
    val descEn: String,
)

fun ritualTitle(step: RitualStep, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> step.titleFa
    AppLanguage.AR -> step.titleAr
    AppLanguage.EN -> step.titleEn
}

fun ritualDesc(step: RitualStep, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> step.descFa
    AppLanguage.AR -> step.descAr
    AppLanguage.EN -> step.descEn
}

val wuduSteps: List<RitualStep> = listOf(
    RitualStep("🤲", "نیت", "النِّيَّة", "Intention", "در دلت بگو می‌خواهم وضو بگیرم تا با خدا حرف بزنم.", "انوِ في قلبك أنك تتوضأ للصلاة.", "Say in your heart: I want to do wudu to talk to God."),
    RitualStep("💧", "شستن صورت", "غَسْلُ الوَجْه", "Wash the face", "صورتت را از بالای پیشانی تا چانه با آب بشور.", "اغسل وجهك من أعلى الجبهة إلى الذقن بالماء.", "Wash your face from the top of your forehead to your chin."),
    RitualStep("💪", "شستن دست راست", "غَسْلُ اليَدِ اليُمْنى", "Wash the right arm", "دست راست را از آرنج تا نوک انگشت‌ها بشور.", "اغسل يدك اليمنى من المرفق إلى أطراف الأصابع.", "Wash your right arm from the elbow to the fingertips."),
    RitualStep("💪", "شستن دست چپ", "غَسْلُ اليَدِ اليُسْرى", "Wash the left arm", "دست چپ را هم مثل دست راست بشور.", "اغسل يدك اليسرى كما غسلت اليمنى.", "Wash your left arm just like the right one."),
    RitualStep("🖐️", "مسح سر", "مَسْحُ الرَّأْس", "Wipe the head", "با دست خیس، جلوی سرت را مسح کن.", "امسح مقدمة رأسك بيد مبللة.", "With your wet hand, wipe the front of your head."),
    RitualStep("🦶", "مسح پای راست", "مَسْحُ القَدَمِ اليُمْنى", "Wipe the right foot", "روی پای راست را با دست خیس مسح کن.", "امسح ظاهر قدمك اليمنى بيد مبللة.", "Wipe the top of your right foot with your wet hand."),
    RitualStep("🦶", "مسح پای چپ", "مَسْحُ القَدَمِ اليُسْرى", "Wipe the left foot", "روی پای چپ را هم مسح کن. حالا وضوی تو کامل شد!", "امسح ظاهر قدمك اليسرى أيضاً. الآن وضوؤك كامل!", "Wipe the top of your left foot too. Now your wudu is complete!"),
)

val prayerSteps: List<RitualStep> = listOf(
    RitualStep("💧", "وضو", "الوُضوء", "Wudu", "اول وضو بگیر و تمیز باش.", "توضأ أولاً وكن نظيفاً.", "First do wudu and be clean."),
    RitualStep("🧭", "رو به قبله", "التَّوَجُّهُ إلى القِبْلَة", "Face the Qibla", "بایست و رو به قبله کن.", "قف متوجهاً إلى القبلة.", "Stand facing the Qibla."),
    RitualStep("🤲", "نیت و تکبیر", "النِّيَّةُ والتَّكْبير", "Intention and Takbir", "در دلت نیت کن و بگو: الله اکبر.", "انوِ في قلبك وقل: الله أكبر.", "Make your intention in your heart and say: Allahu Akbar."),
    RitualStep("📖", "خواندن حمد", "قِراءَةُ الفاتِحَة", "Recite Al-Fatiha", "سوره حمد را بخوان.", "اقرأ سورة الفاتحة.", "Recite Surah Al-Fatiha."),
    RitualStep("🙇", "رکوع", "الرُّكوع", "Ruku (bowing)", "خم شو و سه بار بگو: سبحان ربی العظیم و بحمده.", "اركع وقل ثلاثاً: سبحان ربي العظيم وبحمده.", "Bow and say three times: Subhana Rabbiyal Adhim wa bihamdih."),
    RitualStep("🧎", "سجده", "السُّجود", "Sujud (prostrating)", "پیشانی‌ات را روی زمین بگذار و سه بار بگو: سبحان ربی الاعلی و بحمده.", "ضع جبهتك على الأرض وقل ثلاثاً: سبحان ربي الأعلى وبحمده.", "Put your forehead on the ground and say three times: Subhana Rabbiyal A'la wa bihamdih."),
    RitualStep("🤲", "تشهد", "التَّشَهُّد", "Tashahhud", "بنشین و تشهد را بخوان.", "اجلس واقرأ التشهد.", "Sit and recite the Tashahhud."),
    RitualStep("👋", "سلام", "السَّلام", "Salam", "بگو: السلام علیکم و رحمة الله و برکاته. نمازت تمام شد!", "قل: السلام عليكم ورحمة الله وبركاته. انتهت صلاتك!", "Say: Assalamu alaykum wa rahmatullahi wa barakatuh. Your prayer is complete!"),
)

// ---------- Short stories of prophets & Imams (for kids) ----------

data class ProphetStory(
    val id: String,
    val emoji: String,
    val titleFa: String,
    val titleAr: String,
    val titleEn: String,
    val textFa: String,
    val textAr: String,
    val textEn: String,
)

fun prophetStoryTitle(s: ProphetStory, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> s.titleFa
    AppLanguage.AR -> s.titleAr
    AppLanguage.EN -> s.titleEn
}

fun prophetStoryText(s: ProphetStory, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> s.textFa
    AppLanguage.AR -> s.textAr
    AppLanguage.EN -> s.textEn
}

private val coreProphetStories: List<ProphetStory> = listOf(
    ProphetStory(
        id = "muhammad-honest",
        emoji = "🌙",
        titleFa = "محمد امین؛ راستگو",
        titleAr = "محمد الأمين؛ الصادق",
        titleEn = "Muhammad the Trustworthy",
        textFa = "حضرت محمد (ص) از بچگی راستگو بود. مردم مکه به او «امین» می‌گفتند، یعنی کسی که به او اعتماد می‌کنند. مردم پول و امانت‌هایشان را نزد او می‌گذاشتند. یک بار، دو گروه بر سر سنگی در کعبه دعوا کردند. حضرت محمد سنگ را روی پارچه‌ای گذاشت و همه با هم آن را بلند کردند. همه خوشحال شدند، چون او با راستگویی و مهربانی مشکل را حل کرد.",
        textAr = "كان النبي محمد (ص) صادقاً منذ صغره. كان أهل مكة يسمونه «الأمين»، أي الشخص الذي يثق به الناس. كان الناس يضعون أموالهم وأماناتهم عنده. في مرة، اختلف فريقان على حجر في الكعبة. وضع النبي الحجر على قطعة قماش وحمله الجميع معاً. فرح الجميع، لأنه حل المشكلة بالصدق واللطف.",
        textEn = "Prophet Muhammad (peace be upon him) was truthful since he was a child. The people of Mecca called him Al-Amin, meaning the one people trust. People left their money and valuables with him. Once, two groups argued over a stone in the Kaaba. The Prophet put the stone on a cloth and everyone lifted it together. Everyone was happy, because he solved the problem with truthfulness and kindness.",
    ),
    ProphetStory(
        id = "ali-kind",
        emoji = "🍞",
        titleFa = "علی (ع) و نان شب",
        titleAr = "علي (ع) وخبز الليل",
        titleEn = "Ali and the Night Bread",
        textFa = "امام علی (ع) شب‌ها کیسه‌ای نان بر دوش می‌گرفت و به خانه‌های فقیران می‌برد. او نمی‌خواست کسی او را بشناسد. یک پیرمرد گفت: هر شب کسی نان می‌آورد، اما نمی‌دانم کیست! وقتی امام علی از دنیا رفت، مردم فهمیدند که آن مرد مهربان، خود او بود. مهربانی، بهترین هدیه است.",
        textAr = "كان الإمام علي (ع) يحمل كيس خبز على كتفه في الليل ويأخذه إلى بيوت الفقراء. لم يكن يريد أن يعرفه أحد. قال رجل عجوز: كل ليلة يأتي شخص بالخبز، لكن لا أعرف من هو! وعندما توفي الإمام علي، عرف الناس أن ذلك الرجل اللطيف كان هو. اللطف هو أفضل هدية.",
        textEn = "Imam Ali (peace be upon him) carried a bag of bread on his shoulder at night and took it to the houses of the poor. He did not want anyone to know him. An old man said: Every night someone brings bread, but I do not know who it is! When Imam Ali passed away, people learned that the kind man was him. Kindness is the best gift.",
    ),
    ProphetStory(
        id = "ibrahim-guest",
        emoji = "🏠",
        titleFa = "ابراهیم (ع) و مهمان",
        titleAr = "إبراهيم (ع) والضيف",
        titleEn = "Ibrahim and the Guest",
        textFa = "حضرت ابراهیم (ع) مهمان را خیلی دوست داشت. او همیشه به مهمان‌هایش بهترین غذا را می‌داد. یک روز، مهمانی آمد و ابراهیم بهترین غذایش را برای او آورد. مهمان خوشحال شد و گفت: تو چقدر مهمان‌نوازی! ابراهیم لبخند زد و گفت: مهمان، هدیه خداست.",
        textAr = "كان النبي إبراهيم (ع) يحب الضيوف كثيراً. كان يقدم دائماً أفضل الطعام لضيوفه. في أحد الأيام، جاء ضيف وقدم له إبراهيم أفضل طعامه. فرح الضيف وقال: ما أكرمك! ابتسم إبراهيم وقال: الضيف هدية من الله.",
        textEn = "Prophet Ibrahim (peace be upon him) loved guests very much. He always served his guests the best food. One day, a guest came and Ibrahim brought him his best food. The guest was happy and said: How generous you are! Ibrahim smiled and said: A guest is a gift from God.",
    ),
)

// ---------- Ethics quiz (honesty, kindness) ----------

data class EthicsQuestion(
    val qFa: String,
    val qAr: String,
    val qEn: String,
    val optionsFa: List<String>,
    val optionsAr: List<String>,
    val optionsEn: List<String>,
    val answer: Int,
)

fun ethicsQuestionText(q: EthicsQuestion, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> q.qFa
    AppLanguage.AR -> q.qAr
    AppLanguage.EN -> q.qEn
}

fun ethicsQuestionOptions(q: EthicsQuestion, language: AppLanguage): List<String> = when (language) {
    AppLanguage.FA -> q.optionsFa
    AppLanguage.AR -> q.optionsAr
    AppLanguage.EN -> q.optionsEn
}

private val coreEthicsQuestions: List<EthicsQuestion> = listOf(
    EthicsQuestion(
        qFa = "اگر لیوانی را شکستی، بهترین کار چیست؟", qAr = "إذا كسرت كوباً، ما أفضل شيء تفعله؟", qEn = "If you break a glass, what is the best thing to do?",
        optionsFa = listOf("راستش را بگویم", "پنهانش کنم", "بگویم دیگری شکسته"), optionsAr = listOf("أقول الحقيقة", "أخفيه", "أقول إن شخصاً آخر كسره"), optionsEn = listOf("Tell the truth", "Hide it", "Say someone else broke it"),
        answer = 0,
    ),
    EthicsQuestion(
        qFa = "دوستت مداد ندارد، چه کار می‌کنی؟", qAr = "صديقك ليس لديه قلم، ماذا تفعل؟", qEn = "Your friend has no pencil, what do you do?",
        optionsFa = listOf("به او قرض می‌دهم", "به او می‌خندم", "به او نگاه نمی‌کنم"), optionsAr = listOf("أعيره قلماً", "أضحك عليه", "لا أنظر إليه"), optionsEn = listOf("Lend him one", "Laugh at him", "Ignore him"),
        answer = 0,
    ),
    EthicsQuestion(
        qFa = "اگر دوستت زمین خورد، چه کار می‌کنی؟", qAr = "إذا سقط صديقك، ماذا تفعل؟", qEn = "If your friend falls down, what do you do?",
        optionsFa = listOf("به او کمک می‌کنم بلند شود", "می‌روم", "می‌خندم"), optionsAr = listOf("أساعده على النهوض", "أذهب", "أضحك"), optionsEn = listOf("Help him up", "Walk away", "Laugh"),
        answer = 0,
    ),
    EthicsQuestion(
        qFa = "پول گمشده‌ای پیدا کردی، چه کار می‌کنی؟", qAr = "وجدت مالاً ضائعاً، ماذا تفعل؟", qEn = "You find lost money, what do you do?",
        optionsFa = listOf("به بزرگ‌تر می‌دهم تا صاحبش را پیدا کند", "برای خودم نگه می‌دارم", "پنهانش می‌کنم"), optionsAr = listOf("أعطيه لشخص كبير ليجد صاحبه", "أحتفظ به لنفسي", "أخفيه"), optionsEn = listOf("Give it to an adult to find the owner", "Keep it for myself", "Hide it"),
        answer = 0,
    ),
    EthicsQuestion(
        qFa = "مهربانی یعنی چه؟", qAr = "ماذا يعني اللطف؟", qEn = "What does kindness mean?",
        optionsFa = listOf("به دیگران کمک کردن و خوب بودن", "فقط به خودم فکر کردن", "با دیگران دعوا کردن"), optionsAr = listOf("مساعدة الآخرين وأن أكون لطيفاً", "التفكير في نفسي فقط", "الشجار مع الآخرين"), optionsEn = listOf("Helping others and being nice", "Only thinking of myself", "Fighting with others"),
        answer = 0,
    ),
)

/** All prophet stories / ethics questions: the core set plus ReligiousMore.kt. */
val prophetStories: List<ProphetStory> = coreProphetStories + extraProphetStories
val ethicsQuestions: List<EthicsQuestion> = coreEthicsQuestions + extraEthicsQuestions
