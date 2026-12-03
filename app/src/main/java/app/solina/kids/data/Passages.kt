package app.solina.kids.data

import kotlin.random.Random

/**
 * Reading for grades 3-6: short original texts (all three languages) with
 * comprehension questions. Grades 3-4 share one set of 6 texts, grades 5-6
 * another; the odd grade (3, 5) asks the first 3 questions of a text, the even
 * grade (4, 6) asks all 4 (the last one needs a little thinking).
 * Lessons 1-6 of a grade = the 6 texts. All text is written for this app.
 */
data class Passage(
    val id: String,
    val emoji: String,
    val titleFa: String,
    val titleAr: String,
    val titleEn: String,
    val textFa: String,
    val textAr: String,
    val textEn: String,
    /** 4 questions; the 4th is the "think about it" one. */
    val questions: List<StoryQuestion>,
)

fun isTextGrade(grade: Int): Boolean = grade in 3..6

fun passageTitle(p: Passage, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> p.titleFa
    AppLanguage.AR -> p.titleAr
    AppLanguage.EN -> p.titleEn
}

fun passageText(p: Passage, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> p.textFa
    AppLanguage.AR -> p.textAr
    AppLanguage.EN -> p.textEn
}

/** The 6 texts of a text grade (empty for other grades). */
fun passagesForGrade(grade: Int): List<Passage> = when (grade) {
    3, 4 -> passagesEarly
    5, 6 -> passagesLater
    else -> emptyList()
}

/** The text of one lesson (lesson 0..5), or null. */
fun passageForLesson(grade: Int, lesson: Int): Passage? = passagesForGrade(grade).getOrNull(lesson)

/** Questions of a lesson: 3 for grades 3 and 5, 4 for grades 4 and 6. Options are shuffled. */
fun passageLessonQuestions(
    language: AppLanguage,
    grade: Int,
    lesson: Int,
    random: Random = Random.Default,
): List<WordQuestion> {
    val passage = passageForLesson(grade, lesson) ?: return emptyList()
    val count = if (grade % 2 == 1) 3 else 4
    return passage.questions.take(count).map { q ->
        val options = storyQuestionOptions(q, language)
        val answer = options[q.answer]
        ChoiceQuestion(
            task = WordTask.READ_ANSWER,
            emoji = "",
            prompt = storyQuestionText(q, language),
            speak = answer,
            options = options.shuffled(random),
            answer = answer,
            optionsAreEmoji = false,
        )
    }
}

private fun q(
    qFa: String, qAr: String, qEn: String,
    oFa: List<String>, oAr: List<String>, oEn: List<String>,
    answer: Int,
) = StoryQuestion(qFa, qAr, qEn, oFa, oAr, oEn, answer)

private val passagesEarly: List<Passage> = listOf(
    Passage(
        id = "bees", emoji = "🐝",
        titleFa = "زنبورهای کارگر", titleAr = "النحل العاملة", titleEn = "Busy Bees",
        textFa = "زنبورها در کندو زندگی می‌کنند. آن‌ها از گل‌ها شهد جمع می‌کنند و با آن عسل درست می‌کنند. هنگام کار، گرده گل‌ها هم روی بدنشان می‌نشیند و به گل بعدی می‌رسد. به این ترتیب گیاهان می‌توانند میوه و دانه بسازند. در هر کندو یک ملکه است که تخم می‌گذارد.",
        textAr = "تعيش النحلات في خلية. تجمع الرحيق من الزهور وتصنع منه العسل. وأثناء العمل تلتصق حبوب اللقاح ببدنها وتصل إلى الزهرة التالية. وبهذا تستطيع النباتات أن تصنع الثمار والبذور. في كل خلية ملكة واحدة تضع البيض.",
        textEn = "Bees live in a hive. They collect nectar from flowers and make honey from it. While they work, pollen sticks to their bodies and reaches the next flower. In this way plants can make fruit and seeds. In every hive there is one queen who lays the eggs.",
        questions = listOf(
            q("زنبورها از گل‌ها چه جمع می‌کنند؟", "ماذا تجمع النحلات من الزهور؟", "What do bees collect from flowers?",
                listOf("شهد", "آب", "برگ"), listOf("الرحيق", "الماء", "الأوراق"), listOf("Nectar", "Water", "Leaves"), 0),
            q("زنبورها کجا زندگی می‌کنند؟", "أين تعيش النحلات؟", "Where do bees live?",
                listOf("در کندو", "در لانه", "در آب"), listOf("في الخلية", "في العش", "في الماء"), listOf("In a hive", "In a nest", "In water"), 0),
            q("چه کسی تخم می‌گذارد؟", "من تضع البيض؟", "Who lays the eggs?",
                listOf("ملکه", "زنبور کارگر", "گل"), listOf("الملكة", "النحلة العاملة", "الزهرة"), listOf("The queen", "A worker bee", "The flower"), 0),
            q("چرا زنبورها برای گیاهان مفیدند؟", "لماذا النحل مفيد للنباتات؟", "Why are bees useful for plants?",
                listOf("گرده را به گل بعدی می‌رسانند", "گل‌ها را می‌خورند", "ریشه‌ها را می‌برند"), listOf("تنقل حبوب اللقاح إلى الزهرة التالية", "تأكل الزهور", "تقطع الجذور"), listOf("They carry pollen to the next flower", "They eat the flowers", "They cut the roots"), 0),
        ),
    ),
    Passage(
        id = "water-cycle", emoji = "💧",
        titleFa = "سفر قطره آب", titleAr = "رحلة قطرة الماء", titleEn = "The Journey of a Water Drop",
        textFa = "خورشید آب دریاها را گرم می‌کند و بخار آب به بالا می‌رود. در بالا، هوا سردتر است و بخار آب به قطره‌های ریز تبدیل می‌شود. قطره‌ها کنار هم جمع می‌شوند و ابر می‌سازند. وقتی ابر سنگین شود، باران می‌بارد و آب دوباره به زمین برمی‌گردد.",
        textAr = "تسخّن الشمس ماء البحار فيصعد بخار الماء إلى الأعلى. في الأعلى يكون الهواء أبرد فيتحول البخار إلى قطرات صغيرة. تتجمع القطرات معاً وتصنع السحاب. وعندما يصبح السحاب ثقيلاً ينزل المطر ويعود الماء إلى الأرض.",
        textEn = "The sun warms the water of the seas and water vapour goes up. Up high the air is colder, and the vapour turns into tiny drops. The drops gather together and make a cloud. When the cloud becomes heavy, rain falls and the water returns to the earth.",
        questions = listOf(
            q("چه چیزی آب دریا را گرم می‌کند؟", "ما الذي يسخّن ماء البحر؟", "What warms the sea water?",
                listOf("خورشید", "ماه", "باد"), listOf("الشمس", "القمر", "الرياح"), listOf("The sun", "The moon", "The wind"), 0),
            q("قطره‌های ریز کنار هم چه می‌سازند؟", "ماذا تصنع القطرات الصغيرة معاً؟", "What do the tiny drops make together?",
                listOf("ابر", "برف", "رودخانه"), listOf("السحاب", "الثلج", "النهر"), listOf("A cloud", "Snow", "A river"), 0),
            q("وقتی ابر سنگین شود چه می‌شود؟", "ماذا يحدث عندما يصبح السحاب ثقيلاً؟", "What happens when the cloud gets heavy?",
                listOf("باران می‌بارد", "ابر گم می‌شود", "دریا خشک می‌شود"), listOf("ينزل المطر", "يختفي السحاب", "يجف البحر"), listOf("Rain falls", "The cloud disappears", "The sea dries up"), 0),
            q("چرا بخار آب در بالا به قطره تبدیل می‌شود؟", "لماذا يتحول البخار إلى قطرات في الأعلى؟", "Why does the vapour turn into drops up high?",
                listOf("چون هوا سردتر است", "چون هوا گرم‌تر است", "چون باد می‌وزد"), listOf("لأن الهواء أبرد", "لأن الهواء أدفأ", "لأن الريح تهب"), listOf("Because the air is colder", "Because the air is warmer", "Because the wind blows"), 0),
        ),
    ),
    Passage(
        id = "trees", emoji = "🌳",
        titleFa = "درخت، دوست ما", titleAr = "الشجرة صديقتنا", titleEn = "The Tree, Our Friend",
        textFa = "درخت‌ها برای ما اکسیژن می‌سازند و هوا را پاک می‌کنند. در گرمای تابستان زیر سایه‌شان خنک می‌شویم. بعضی درخت‌ها میوه می‌دهند و پرنده‌ها روی شاخه‌هایشان لانه می‌سازند. اگر هر سال چند درخت بکاریم، شهر ما سبزتر و زیباتر می‌شود.",
        textAr = "تصنع الأشجار لنا الأكسجين وتنقّي الهواء. في حر الصيف نبرد تحت ظلها. بعض الأشجار تعطينا الفاكهة والطيور تبني أعشاشها على أغصانها. وإذا زرعنا كل سنة بضع أشجار تصبح مدينتنا أكثر خضرة وجمالاً.",
        textEn = "Trees make oxygen for us and clean the air. In the heat of summer we cool down in their shade. Some trees give fruit, and birds build nests on their branches. If we plant a few trees every year, our town becomes greener and more beautiful.",
        questions = listOf(
            q("درخت‌ها برای ما چه می‌سازند؟", "ماذا تصنع الأشجار لنا؟", "What do trees make for us?",
                listOf("اکسیژن", "بنزین", "شیشه"), listOf("الأكسجين", "البنزين", "الزجاج"), listOf("Oxygen", "Petrol", "Glass"), 0),
            q("پرنده‌ها کجا لانه می‌سازند؟", "أين تبني الطيور أعشاشها؟", "Where do birds build nests?",
                listOf("روی شاخه‌ها", "زیر خاک", "در آب"), listOf("على الأغصان", "تحت التراب", "في الماء"), listOf("On branches", "Under the soil", "In water"), 0),
            q("با کاشتن درخت شهر چه می‌شود؟", "ماذا يحدث للمدينة بزراعة الأشجار؟", "What happens to the town when we plant trees?",
                listOf("سبزتر می‌شود", "شلوغ‌تر می‌شود", "کوچک‌تر می‌شود"), listOf("تصبح أكثر خضرة", "تصبح أكثر ازدحاماً", "تصبح أصغر"), listOf("It becomes greener", "It becomes busier", "It becomes smaller"), 0),
            q("کدام جمله با متن درست است؟", "أي جملة صحيحة حسب النص؟", "Which sentence is true according to the text?",
                listOf("زیر سایه درخت در تابستان خنک‌تر است", "درخت‌ها هوا را کثیف می‌کنند", "همه درخت‌ها میوه می‌دهند"), listOf("تحت ظل الشجرة يكون الجو أبرد في الصيف", "الأشجار تلوّث الهواء", "كل الأشجار تعطي الفاكهة"), listOf("It is cooler in the shade of a tree in summer", "Trees make the air dirty", "All trees give fruit"), 0),
        ),
    ),
    Passage(
        id = "healthy", emoji = "🧼",
        titleFa = "عادت‌های سالم", titleAr = "عادات صحية", titleEn = "Healthy Habits",
        textFa = "نیما می‌خواهد سالم و قوی باشد. او قبل از غذا دست‌هایش را با آب و صابون می‌شوید. هر روز آب کافی می‌نوشد و میوه می‌خورد. شب‌ها زود می‌خوابد تا صبح سرحال باشد. بعد از مدرسه هم کمی در حیاط بازی و ورزش می‌کند.",
        textAr = "يريد نيما أن يكون سليماً وقوياً. يغسل يديه بالماء والصابون قبل الطعام. يشرب كل يوم ماءً كافياً ويأكل الفاكهة. وينام مبكراً في الليل ليكون نشيطاً في الصباح. وبعد المدرسة يلعب ويتمرن قليلاً في الفناء.",
        textEn = "Nima wants to be healthy and strong. He washes his hands with soap and water before meals. Every day he drinks enough water and eats fruit. He goes to bed early at night so that he feels fresh in the morning. After school he also plays and exercises a little in the yard.",
        questions = listOf(
            q("نیما قبل از غذا چه می‌کند؟", "ماذا يفعل نيما قبل الطعام؟", "What does Nima do before meals?",
                listOf("دست‌هایش را می‌شوید", "می‌دود", "می‌خوابد"), listOf("يغسل يديه", "يركض", "ينام"), listOf("Washes his hands", "Runs", "Sleeps"), 0),
            q("نیما شب‌ها چه ساعتی می‌خوابد؟", "متى ينام نيما في الليل؟", "When does Nima go to bed at night?",
                listOf("زود", "دیر", "نصف شب"), listOf("مبكراً", "متأخراً", "منتصف الليل"), listOf("Early", "Late", "At midnight"), 0),
            q("نیما بعد از مدرسه چه می‌کند؟", "ماذا يفعل نيما بعد المدرسة؟", "What does Nima do after school?",
                listOf("بازی و ورزش می‌کند", "تلویزیون می‌بیند", "می‌خوابد"), listOf("يلعب ويتمرن", "يشاهد التلفاز", "ينام"), listOf("Plays and exercises", "Watches TV", "Sleeps"), 0),
            q("چرا نیما زود می‌خوابد؟", "لماذا ينام نيما مبكراً؟", "Why does Nima sleep early?",
                listOf("تا صبح سرحال باشد", "چون تاریک است", "چون خسته نیست"), listOf("ليكون نشيطاً في الصباح", "لأن الجو مظلم", "لأنه غير متعب"), listOf("To feel fresh in the morning", "Because it is dark", "Because he is not tired"), 0),
        ),
    ),
    Passage(
        id = "camel", emoji = "🐪",
        titleFa = "شتر، کشتی بیابان", titleAr = "الجمل سفينة الصحراء", titleEn = "The Camel, Ship of the Desert",
        textFa = "شتر می‌تواند در بیابان گرم زندگی کند. کوهان او پر از چربی است و به او انرژی می‌دهد. پاهای پهنش در شن‌ها فرو نمی‌رود. مژه‌های بلندش جلوی گرد و غبار را می‌گیرند. شتر می‌تواند چند روز بدون آب راه برود، برای همین به او کشتی بیابان می‌گویند.",
        textAr = "يستطيع الجمل أن يعيش في الصحراء الحارة. سنامه مليء بالدهون ويعطيه الطاقة. أقدامه العريضة لا تغوص في الرمال. وأهدابه الطويلة تحمي عينيه من الغبار. ويستطيع الجمل أن يمشي أياماً بلا ماء، ولهذا يسمونه سفينة الصحراء.",
        textEn = "A camel can live in the hot desert. His hump is full of fat and gives him energy. His wide feet do not sink into the sand. His long eyelashes keep out dust. A camel can walk for several days without water, so people call him the ship of the desert.",
        questions = listOf(
            q("کوهان شتر پر از چیست؟", "ما الذي يملأ سنام الجمل؟", "What is the camel's hump full of?",
                listOf("چربی", "آب", "شن"), listOf("الدهون", "الماء", "الرمل"), listOf("Fat", "Water", "Sand"), 0),
            q("مژه‌های بلند شتر چه کاری می‌کنند؟", "ماذا تفعل أهداب الجمل الطويلة؟", "What do the camel's long eyelashes do?",
                listOf("جلوی گرد و غبار را می‌گیرند", "او را زیبا می‌کنند", "به او آب می‌دهند"), listOf("تحمي من الغبار", "تجعله جميلاً", "تعطيه الماء"), listOf("Keep out dust", "Make him pretty", "Give him water"), 0),
            q("شتر چند روز می‌تواند بدون چه چیزی راه برود؟", "لعدة أيام يستطيع الجمل المشي بلا ماذا؟", "A camel can walk for days without what?",
                listOf("آب", "علف", "سایه"), listOf("ماء", "عشب", "ظل"), listOf("Water", "Grass", "Shade"), 0),
            q("چرا پاهای پهن برای شتر خوب است؟", "لماذا الأقدام العريضة مفيدة للجمل؟", "Why are wide feet good for a camel?",
                listOf("در شن فرو نمی‌روند", "او را کوتاه می‌کنند", "او را سنگین می‌کنند"), listOf("لا تغوص في الرمل", "تجعله قصيراً", "تجعله ثقيلاً"), listOf("They do not sink into the sand", "They make him short", "They make him heavy"), 0),
        ),
    ),
    Passage(
        id = "road", emoji = "🚦",
        titleFa = "عبور امن", titleAr = "العبور الآمن", titleEn = "Crossing Safely",
        textFa = "وقتی می‌خواهیم از خیابان رد شویم، اول کنار پیاده‌رو می‌ایستیم. سمت چپ و راست را خوب نگاه می‌کنیم. فقط از خط عابر پیاده عبور می‌کنیم و وقتی ماشین‌ها ایستادند می‌رویم. هنگام عبور دویدن و بازی کردن خطرناک است. اگر بزرگ‌تری همراه ماست، دستش را می‌گیریم.",
        textAr = "عندما نريد عبور الشارع نقف أولاً على حافة الرصيف. ننظر جيداً إلى اليمين وإلى اليسار. نعبر فقط من ممر المشاة وعندما تتوقف السيارات. الركض واللعب أثناء العبور خطيران. وإذا كان معنا شخص أكبر نمسك بيده.",
        textEn = "When we want to cross the street, we first stand at the edge of the pavement. We look carefully to the left and to the right. We cross only at the zebra crossing, and we go when the cars have stopped. Running and playing while crossing is dangerous. If a grown-up is with us, we hold his or her hand.",
        questions = listOf(
            q("برای رد شدن از خیابان اول چه می‌کنیم؟", "ماذا نفعل أولاً لعبور الشارع؟", "What do we do first to cross the street?",
                listOf("کنار پیاده‌رو می‌ایستیم", "می‌دویم", "چشم‌هایمان را می‌بندیم"), listOf("نقف على حافة الرصيف", "نركض", "نغمض أعيننا"), listOf("Stand at the edge of the pavement", "Run", "Close our eyes"), 0),
            q("از کجا عبور می‌کنیم؟", "من أين نعبر؟", "Where do we cross?",
                listOf("از خط عابر پیاده", "وسط خیابان", "از کنار ماشین‌ها"), listOf("من ممر المشاة", "من وسط الشارع", "من بين السيارات"), listOf("At the zebra crossing", "In the middle of the street", "Between the cars"), 0),
            q("هنگام عبور چه کاری خطرناک است؟", "ما العمل الخطير أثناء العبور؟", "What is dangerous while crossing?",
                listOf("دویدن و بازی کردن", "نگاه کردن", "ایستادن"), listOf("الركض واللعب", "النظر", "الوقوف"), listOf("Running and playing", "Looking", "Standing"), 0),
            q("چه زمانی می‌رویم؟", "متى نعبر؟", "When do we go?",
                listOf("وقتی ماشین‌ها ایستاده‌اند", "وقتی ماشین‌ها می‌آیند", "وقتی هوا تاریک است"), listOf("عندما تتوقف السيارات", "عندما تأتي السيارات", "عندما يكون الجو مظلماً"), listOf("When the cars have stopped", "When cars are coming", "When it is dark"), 0),
        ),
    ),
)

private val passagesLater: List<Passage> = listOf(
    Passage(
        id = "earth-spin", emoji = "🌍",
        titleFa = "شب و روز", titleAr = "الليل والنهار", titleEn = "Night and Day",
        textFa = "زمین مثل یک توپ بزرگ دور خودش می‌چرخد. یک چرخش کامل حدود بیست‌وچهار ساعت طول می‌کشد. بخشی از زمین که رو به خورشید است روز دارد و بخش پشت آن شب. زمین هم‌زمان دور خورشید هم می‌گردد و یک دور کامل آن حدود یک سال طول می‌کشد. خورشید ثابت به نظر می‌رسد، اما در واقع این ما هستیم که می‌چرخیم.",
        textAr = "تدور الأرض حول نفسها كأنها كرة كبيرة. تستغرق الدورة الكاملة نحو أربع وعشرين ساعة. الجزء المواجه للشمس يكون فيه نهار والجزء الخلفي يكون فيه ليل. وتدور الأرض في الوقت نفسه حول الشمس، وتستغرق الدورة الكاملة نحو سنة. تبدو الشمس ثابتة، لكننا نحن في الحقيقة الذين ندور.",
        textEn = "The Earth spins around itself like a big ball. One full spin takes about twenty-four hours. The part facing the sun has day, and the part behind it has night. At the same time the Earth also travels around the sun, and one full trip takes about a year. The sun seems to stand still, but really it is we who are moving.",
        questions = listOf(
            q("یک چرخش کامل زمین به دور خودش چقدر طول می‌کشد؟", "كم تستغرق دورة الأرض الكاملة حول نفسها؟", "How long does one full spin of the Earth take?",
                listOf("حدود ۲۴ ساعت", "حدود یک سال", "حدود یک ماه"), listOf("نحو ٢٤ ساعة", "نحو سنة", "نحو شهر"), listOf("About 24 hours", "About a year", "About a month"), 0),
            q("کجا شب است؟", "أين يكون الليل؟", "Where is it night?",
                listOf("بخشی که پشت به خورشید است", "بخشی که رو به خورشید است", "همه زمین"), listOf("الجزء الذي يعطي ظهره للشمس", "الجزء المواجه للشمس", "الأرض كلها"), listOf("The part turned away from the sun", "The part facing the sun", "The whole Earth"), 0),
            q("زمین یک دور کامل دور خورشید را در چه مدتی می‌گردد؟", "في كم تدور الأرض دورة كاملة حول الشمس؟", "How long does the Earth take to go once around the sun?",
                listOf("حدود یک سال", "یک روز", "یک هفته"), listOf("نحو سنة", "يوم", "أسبوع"), listOf("About a year", "One day", "One week"), 0),
            q("چرا خورشید ثابت به نظر می‌رسد؟", "لماذا تبدو الشمس ثابتة؟", "Why does the sun seem to stand still?",
                listOf("چون ما همراه زمین می‌چرخیم", "چون خورشید خوابیده است", "چون خیلی کوچک است"), listOf("لأننا ندور مع الأرض", "لأن الشمس نائمة", "لأنها صغيرة جداً"), listOf("Because we move with the Earth", "Because the sun is asleep", "Because it is very small"), 0),
        ),
    ),
    Passage(
        id = "butterfly", emoji = "🦋",
        titleFa = "از تخم تا پروانه", titleAr = "من البيضة إلى الفراشة", titleEn = "From Egg to Butterfly",
        textFa = "زندگی پروانه چهار مرحله دارد. اول پروانه مادر روی برگ تخم می‌گذارد. از تخم یک کرم کوچک بیرون می‌آید که فقط می‌خورد و بزرگ می‌شود. بعد کرم دور خودش پیله می‌سازد و داخل آن آرام می‌ماند. چند هفته بعد، پیله باز می‌شود و پروانه‌ای با بال‌های رنگی بیرون می‌پرد.",
        textAr = "لحياة الفراشة أربع مراحل. أولاً تضع الفراشة الأم البيض على ورقة. تخرج من البيضة يرقة صغيرة تأكل فقط وتكبر. ثم تصنع اليرقة شرنقة حول نفسها وتبقى فيها ساكنة. وبعد أسابيع تنفتح الشرنقة وتطير منها فراشة بأجنحة ملونة.",
        textEn = "The life of a butterfly has four stages. First the mother butterfly lays eggs on a leaf. A small caterpillar comes out of the egg, which only eats and grows. Then the caterpillar makes a cocoon around itself and stays still inside. A few weeks later the cocoon opens and a butterfly with coloured wings flies out.",
        questions = listOf(
            q("پروانه مادر تخم را کجا می‌گذارد؟", "أين تضع الفراشة الأم البيض؟", "Where does the mother butterfly lay her eggs?",
                listOf("روی برگ", "در آب", "زیر خاک"), listOf("على ورقة", "في الماء", "تحت التراب"), listOf("On a leaf", "In water", "Under the soil"), 0),
            q("کرم کوچک چه کار می‌کند؟", "ماذا تفعل اليرقة الصغيرة؟", "What does the small caterpillar do?",
                listOf("می‌خورد و بزرگ می‌شود", "پرواز می‌کند", "تخم می‌گذارد"), listOf("تأكل وتكبر", "تطير", "تضع البيض"), listOf("Eats and grows", "Flies", "Lays eggs"), 0),
            q("بعد از پیله چه پیدا می‌شود؟", "ماذا يظهر بعد الشرنقة؟", "What comes out after the cocoon?",
                listOf("پروانه", "تخم", "برگ"), listOf("الفراشة", "البيضة", "الورقة"), listOf("The butterfly", "The egg", "The leaf"), 0),
            q("ترتیب درست مرحله‌ها کدام است؟", "ما الترتيب الصحيح للمراحل؟", "What is the correct order of the stages?",
                listOf("تخم، کرم، پیله، پروانه", "پروانه، تخم، پیله، کرم", "کرم، پروانه، تخم، پیله"), listOf("بيضة، يرقة، شرنقة، فراشة", "فراشة، بيضة، شرنقة، يرقة", "يرقة، فراشة، بيضة، شرنقة"), listOf("Egg, caterpillar, cocoon, butterfly", "Butterfly, egg, cocoon, caterpillar", "Caterpillar, butterfly, egg, cocoon"), 0),
        ),
    ),
    Passage(
        id = "ibn-sina", emoji = "📜",
        titleFa = "دانشمندی که کتاب را دوست داشت", titleAr = "عالِم أحب الكتاب", titleEn = "The Scholar Who Loved Books",
        textFa = "ابن‌سینا بیش از هزار سال پیش در ایران زندگی می‌کرد. او از کودکی کتاب‌های زیادی می‌خواند و یاد می‌گرفت. وقتی بزرگ شد، پزشک و دانشمند معروفی شد. او کتابی به نام «قانون در طب» نوشت که سال‌های سال در دانشگاه‌های مختلف خوانده می‌شد. او می‌گفت پزشک خوب باید بیمار را با دقت ببیند و به او گوش دهد.",
        textAr = "عاش ابن سينا في إيران قبل أكثر من ألف سنة. كان يقرأ كتباً كثيرة منذ طفولته ويتعلم منها. ولما كبر صار طبيباً وعالماً مشهوراً. ألّف كتاباً اسمه «القانون في الطب» ظل يُدرَّس في جامعات مختلفة سنوات طويلة جداً. وكان يرى أن الطبيب الجيد يجب أن ينظر إلى المريض بدقة ويصغي إليه.",
        textEn = "Ibn Sina lived in Iran more than a thousand years ago. From childhood he read many books and learned from them. When he grew up, he became a famous doctor and scholar. He wrote a book called The Canon of Medicine, which was read in many universities for a very long time. He believed that a good doctor must look at the patient carefully and listen to him.",
        questions = listOf(
            q("ابن‌سینا چه زمانی زندگی می‌کرد؟", "متى عاش ابن سينا؟", "When did Ibn Sina live?",
                listOf("بیش از هزار سال پیش", "ده سال پیش", "صد سال پیش"), listOf("قبل أكثر من ألف سنة", "قبل عشر سنوات", "قبل مئة سنة"), listOf("More than a thousand years ago", "Ten years ago", "A hundred years ago"), 0),
            q("او از کودکی چه می‌کرد؟", "ماذا كان يفعل منذ طفولته؟", "What did he do from childhood?",
                listOf("کتاب می‌خواند", "شکار می‌کرد", "سفر می‌کرد"), listOf("يقرأ الكتب", "يصطاد", "يسافر"), listOf("Read books", "Hunted", "Travelled"), 0),
            q("نام کتاب مشهور او چیست؟", "ما اسم كتابه المشهور؟", "What is the name of his famous book?",
                listOf("قانون در طب", "کلیله و دمنه", "گلستان"), listOf("القانون في الطب", "كليلة ودمنة", "الكلستان"), listOf("The Canon of Medicine", "Kalila and Dimna", "The Rose Garden"), 0),
            q("به نظر او پزشک خوب چه باید بکند؟", "ماذا يجب على الطبيب الجيد أن يفعل برأيه؟", "According to him, what must a good doctor do?",
                listOf("با دقت ببیند و گوش دهد", "زود نسخه بنویسد", "با بیمار بحث کند"), listOf("ينظر بدقة ويصغي", "يكتب الوصفة بسرعة", "يجادل المريض"), listOf("Look carefully and listen", "Write a prescription quickly", "Argue with the patient"), 0),
        ),
    ),
    Passage(
        id = "recycle", emoji = "♻️",
        titleFa = "بازیافت", titleAr = "إعادة التدوير", titleEn = "Recycling",
        textFa = "هر روز در خانه‌ها زباله زیادی جمع می‌شود. اگر کاغذ، شیشه و پلاستیک را جدا کنیم، می‌توان آن‌ها را دوباره به چیز تازه تبدیل کرد. به این کار بازیافت می‌گویند. بازیافت کاغذ از بریده شدن درخت‌ها جلوگیری می‌کند و بازیافت شیشه انرژی کمتری مصرف می‌کند. بهتر از همه این است که اول کمتر مصرف کنیم و چیزها را دوباره به کار ببریم.",
        textAr = "يتجمع كل يوم الكثير من القمامة في البيوت. وإذا فصلنا الورق والزجاج والبلاستيك يمكن تحويلها مرة أخرى إلى أشياء جديدة. وهذا ما يسمى إعادة التدوير. إعادة تدوير الورق تمنع قطع الأشجار، وإعادة تدوير الزجاج تستهلك طاقة أقل. والأفضل من ذلك كله أن نستهلك أقل ونعيد استخدام الأشياء.",
        textEn = "Every day a lot of rubbish gathers in our homes. If we separate paper, glass and plastic, they can be turned into new things again. This is called recycling. Recycling paper stops trees from being cut down, and recycling glass uses less energy. Best of all is to use less in the first place and to use things again.",
        questions = listOf(
            q("بازیافت یعنی چه؟", "ماذا تعني إعادة التدوير؟", "What does recycling mean?",
                listOf("تبدیل زباله جداشده به چیز تازه", "سوزاندن زباله", "دفن کردن زباله"), listOf("تحويل القمامة المفصولة إلى أشياء جديدة", "حرق القمامة", "دفن القمامة"), listOf("Turning separated rubbish into new things", "Burning rubbish", "Burying rubbish"), 0),
            q("بازیافت کاغذ از چه چیزی جلوگیری می‌کند؟", "ماذا تمنع إعادة تدوير الورق؟", "What does recycling paper prevent?",
                listOf("بریده شدن درخت‌ها", "باریدن باران", "ساخته شدن شیشه"), listOf("قطع الأشجار", "نزول المطر", "صناعة الزجاج"), listOf("Cutting down trees", "Rain falling", "Making glass"), 0),
            q("بازیافت شیشه چه کم می‌کند؟", "ماذا تقلل إعادة تدوير الزجاج؟", "What does recycling glass reduce?",
                listOf("مصرف انرژی", "تعداد کتاب‌ها", "وزن زمین"), listOf("استهلاك الطاقة", "عدد الكتب", "وزن الأرض"), listOf("Energy use", "The number of books", "The weight of the Earth"), 0),
            q("طبق متن، بهترین کار کدام است؟", "ما أفضل عمل حسب النص؟", "According to the text, what is best of all?",
                listOf("کمتر مصرف کنیم و دوباره به کار ببریم", "بیشتر بخریم", "همه چیز را دور بریزیم"), listOf("أن نستهلك أقل ونعيد الاستخدام", "أن نشتري أكثر", "أن نرمي كل شيء"), listOf("Use less and use things again", "Buy more", "Throw everything away"), 0),
        ),
    ),
    Passage(
        id = "ocean", emoji = "🌊",
        titleFa = "دریاها و اقیانوس‌ها", titleAr = "البحار والمحيطات", titleEn = "Seas and Oceans",
        textFa = "حدود هفتاد درصد سطح زمین را آب پوشانده است و بیشتر این آب شور است. در دریاها هزاران نوع جانور از ماهی‌های کوچک تا نهنگ‌های بزرگ زندگی می‌کنند. دریا به ما غذا و هوای مرطوب می‌دهد و بارانی که می‌بارد از آن می‌آید. متأسفانه زباله‌های پلاستیکی به جانوران دریایی آسیب می‌زنند، پس نباید زباله را در دریا و ساحل رها کنیم.",
        textAr = "يغطي الماء نحو سبعين بالمئة من سطح الأرض، ومعظم هذا الماء مالح. تعيش في البحار آلاف الأنواع من الحيوانات، من الأسماك الصغيرة إلى الحيتان الكبيرة. يعطينا البحر الغذاء والهواء الرطب، والمطر الذي ينزل يأتي منه. للأسف تؤذي النفايات البلاستيكية الحيوانات البحرية، فلا يجوز أن نترك القمامة في البحر وعلى الشاطئ.",
        textEn = "About seventy percent of the Earth's surface is covered by water, and most of this water is salty. In the seas live thousands of kinds of animals, from small fish to huge whales. The sea gives us food and moist air, and the rain that falls comes from it. Sadly, plastic rubbish hurts sea animals, so we must not leave rubbish in the sea or on the beach.",
        questions = listOf(
            q("چه مقدار از سطح زمین را آب پوشانده است؟", "كم من سطح الأرض يغطيه الماء؟", "How much of the Earth's surface is covered by water?",
                listOf("حدود هفتاد درصد", "حدود ده درصد", "حدود صد درصد"), listOf("نحو سبعين بالمئة", "نحو عشرة بالمئة", "مئة بالمئة"), listOf("About seventy percent", "About ten percent", "All of it"), 0),
            q("آب بیشتر دریاها چگونه است؟", "كيف هو ماء معظم البحار؟", "What is the water of most seas like?",
                listOf("شور", "شیرین", "داغ"), listOf("مالح", "عذب", "ساخن"), listOf("Salty", "Fresh", "Hot"), 0),
            q("چه چیزی به جانوران دریایی آسیب می‌زند؟", "ما الذي يؤذي الحيوانات البحرية؟", "What hurts sea animals?",
                listOf("زباله‌های پلاستیکی", "موج‌های کوچک", "نور خورشید"), listOf("النفايات البلاستيكية", "الأمواج الصغيرة", "ضوء الشمس"), listOf("Plastic rubbish", "Small waves", "Sunlight"), 0),
            q("نویسنده از ما چه می‌خواهد؟", "ماذا يطلب منا الكاتب؟", "What does the writer ask of us?",
                listOf("زباله را در دریا رها نکنیم", "از دریا دور شویم", "ماهی نخوریم"), listOf("ألا نترك القمامة في البحر", "أن نبتعد عن البحر", "ألا نأكل السمك"), listOf("Not to leave rubbish in the sea", "To stay away from the sea", "Not to eat fish"), 0),
        ),
    ),
    Passage(
        id = "satellite", emoji = "🛰️",
        titleFa = "ماهواره‌ها", titleAr = "الأقمار الصناعية", titleEn = "Satellites",
        textFa = "ماه یک ماهواره طبیعی است که دور زمین می‌چرخد. انسان‌ها هم ماهواره‌هایی ساخته‌اند و با موشک آن‌ها را به فضا فرستاده‌اند. این ماهواره‌ها از بالا عکس زمین را می‌گیرند و به پیش‌بینی هوا کمک می‌کنند. بعضی از آن‌ها سیگنال تلفن و تلویزیون را می‌رسانند و برنامه‌های نقشه هم از آن‌ها کمک می‌گیرند. بدون ماهواره‌ها زندگی امروز ما سخت‌تر بود.",
        textAr = "القمر قمر طبيعي يدور حول الأرض. وقد صنع البشر أيضاً أقماراً وأرسلوها إلى الفضاء بالصواريخ. تلتقط هذه الأقمار صوراً للأرض من الأعلى وتساعد في توقع الطقس. وبعضها ينقل إشارات الهاتف والتلفاز، وتستعين بها تطبيقات الخرائط. بدون الأقمار الصناعية كانت حياتنا اليوم أصعب.",
        textEn = "The Moon is a natural satellite that goes around the Earth. People have also made satellites and sent them into space with rockets. These satellites take pictures of the Earth from above and help to forecast the weather. Some carry phone and television signals, and map apps also use them. Without satellites our life today would be harder.",
        questions = listOf(
            q("ماه چه نوع ماهواره‌ای است؟", "أي نوع من الأقمار هو القمر؟", "What kind of satellite is the Moon?",
                listOf("طبیعی", "مصنوعی", "کاغذی"), listOf("طبيعي", "صناعي", "ورقي"), listOf("Natural", "Man-made", "Paper"), 0),
            q("ماهواره‌های ساخت انسان با چه چیزی به فضا می‌روند؟", "بماذا تصل الأقمار التي صنعها البشر إلى الفضاء؟", "What takes man-made satellites into space?",
                listOf("موشک", "هواپیما", "بالن"), listOf("الصاروخ", "الطائرة", "المنطاد"), listOf("A rocket", "An aeroplane", "A balloon"), 0),
            q("ماهواره‌ها به چه کاری کمک می‌کنند؟", "في ماذا تساعد الأقمار؟", "What do satellites help with?",
                listOf("پیش‌بینی هوا", "کاشتن درخت", "پختن غذا"), listOf("توقع الطقس", "زراعة الأشجار", "طبخ الطعام"), listOf("Forecasting the weather", "Planting trees", "Cooking food"), 0),
            q("منظور نویسنده از جمله آخر چیست؟", "ماذا يقصد الكاتب بالجملة الأخيرة؟", "What does the writer mean by the last sentence?",
                listOf("ماهواره‌ها برای زندگی امروز مفیدند", "ماهواره‌ها خطرناک‌اند", "ماهواره‌ها را نباید ساخت"), listOf("الأقمار مفيدة لحياتنا اليوم", "الأقمار خطيرة", "لا يجب صنع الأقمار"), listOf("Satellites are useful for life today", "Satellites are dangerous", "We should not build satellites"), 0),
        ),
    ),
)
