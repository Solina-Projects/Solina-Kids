package app.solina.kids.data

import kotlin.random.Random

/** Number of different word-problem kinds for [grade] (0 = none). */
fun wordProblemKinds(grade: Int): Int = when (grade) {
    2 -> 2
    3 -> 3
    4 -> 3
    5 -> 4
    else -> 0
}

private fun pick(language: AppLanguage, fa: String, ar: String, en: String): String = when (language) {
    AppLanguage.FA -> fa
    AppLanguage.AR -> ar
    AppLanguage.EN -> en
}

/**
 * One word problem (story sum) for grades 2-5, in the chosen language.
 * [kind] must be in 0 until [wordProblemKinds]. Answers are whole numbers >= 0.
 * Returns null for a grade / kind without word problems.
 */
fun wordProblemQuestion(
    grade: Int,
    kind: Int,
    language: AppLanguage,
    hard: Boolean,
    random: Random = Random.Default,
): MathQuestion? {
    if (kind < 0 || kind >= wordProblemKinds(grade)) return null
    val intro = stringsFor(language).wordProblemIntro
    fun make(text: String, answer: Int) = MathQuestion(
        "$intro\n$text",
        wordProblemOptions(answer, random),
        answer,
    )
    return when (grade) {
        2 -> when (kind) {
            0 -> {
                val a = if (hard) random.nextInt(20, 60) else random.nextInt(10, 40)
                val b = if (hard) random.nextInt(20, 40) else random.nextInt(5, 30)
                make(
                    pick(language,
                        "سارا $a برچسب داشت و دوستش $b برچسب به او داد. حالا سارا چند برچسب دارد؟",
                        "كان لدى سارة $a ملصقاً وأعطتها صديقتها $b ملصقاً. كم ملصقاً لدى سارة الآن؟",
                        "Sara had $a stickers and her friend gave her $b more. How many stickers does Sara have now?"),
                    a + b,
                )
            }
            else -> {
                val b = if (hard) random.nextInt(11, 40) else random.nextInt(5, 30)
                val a = b + if (hard) random.nextInt(20, 50) else random.nextInt(10, 40)
                make(
                    pick(language,
                        "روی درخت $a پرنده بود. $b پرنده پرواز کردند و رفتند. چند پرنده روی درخت ماند؟",
                        "كان على الشجرة $a عصفوراً. طار $b عصافير. كم عصفوراً بقي على الشجرة؟",
                        "There were $a birds on the tree. $b birds flew away. How many birds are left on the tree?"),
                    a - b,
                )
            }
        }
        3 -> when (kind) {
            0 -> {
                val boxes = if (hard) random.nextInt(6, 10) else random.nextInt(2, 6)
                val each = random.nextInt(3, 10)
                make(
                    pick(language,
                        "$boxes جعبه داریم و در هر جعبه $each مداد است. همه مدادها چند تا هستند؟",
                        "لدينا $boxes صناديق وفي كل صندوق $each أقلام. كم عدد الأقلام كلها؟",
                        "We have $boxes boxes with $each pencils in each box. How many pencils are there in all?"),
                    boxes * each,
                )
            }
            1 -> {
                val kids = if (hard) random.nextInt(6, 10) else random.nextInt(2, 6)
                val each = random.nextInt(3, 10)
                make(
                    pick(language,
                        "${kids * each} آب‌نبات را بین $kids کودک به‌طور مساوی تقسیم می‌کنیم. به هر کودک چند تا می‌رسد؟",
                        "نوزّع ${kids * each} حلوى بالتساوي على $kids أطفال. كم حلوى لكل طفل؟",
                        "We share ${kids * each} candies equally between $kids children. How many does each child get?"),
                    each,
                )
            }
            else -> {
                val minutes = listOf(10, 20, 30, 40).random(random)
                val lessons = if (hard) random.nextInt(4, 8) else random.nextInt(2, 5)
                make(
                    pick(language,
                        "هر درس $minutes دقیقه طول می‌کشد. $lessons درس پشت سر هم چند دقیقه می‌شود؟",
                        "يستغرق كل درس $minutes دقيقة. كم دقيقة تستغرق $lessons دروس متتالية؟",
                        "Each lesson takes $minutes minutes. How many minutes do $lessons lessons in a row take?"),
                    minutes * lessons,
                )
            }
        }
        4 -> when (kind) {
            0 -> {
                val w = if (hard) random.nextInt(6, 15) else random.nextInt(3, 10)
                val l = w + random.nextInt(1, 8)
                make(
                    pick(language,
                        "طول یک مستطیل $l و عرض آن $w سانتی‌متر است. مساحت آن چند سانتی‌متر مربع است؟",
                        "طول مستطيل $l سم وعرضه $w سم. كم مساحته بالسنتيمتر المربع؟",
                        "A rectangle is $l cm long and $w cm wide. What is its area in square centimetres?"),
                    l * w,
                )
            }
            1 -> {
                val w = if (hard) random.nextInt(6, 20) else random.nextInt(3, 12)
                val l = w + random.nextInt(1, 10)
                make(
                    pick(language,
                        "طول یک زمین $l متر و عرض آن $w متر است. دور تا دور آن چند متر است؟",
                        "طول أرض $l متراً وعرضها $w متراً. كم متراً محيطها؟",
                        "A field is $l m long and $w m wide. What is the distance around it in metres?"),
                    2 * (l + w),
                )
            }
            else -> {
                val packs = if (hard) random.nextInt(6, 13) else random.nextInt(3, 9)
                val each = if (hard) random.nextInt(12, 25) else random.nextInt(6, 13)
                val used = random.nextInt(1, packs * each / 2)
                make(
                    pick(language,
                        "$packs بسته داریم و در هر بسته $each کاغذ است. اگر $used کاغذ مصرف شود، چند کاغذ می‌ماند؟",
                        "لدينا $packs علب وفي كل علبة $each ورقة. إذا استُعملت $used ورقة، كم ورقة تبقى؟",
                        "We have $packs packs with $each sheets of paper in each. If $used sheets are used, how many are left?"),
                    packs * each - used,
                )
            }
        }
        else -> when (kind) { // grade 5
            0 -> {
                val price = listOf(40, 60, 80, 100, 200).random(random)
                val pct = listOf(10, 25, 50).random(random)
                make(
                    pick(language,
                        "قیمت یک کتاب $price سکه است و $pct٪ تخفیف دارد. مقدار تخفیف چند سکه است؟",
                        "سعر كتاب $price عملة وعليه خصم $pct٪. كم عملة قيمة الخصم؟",
                        "A book costs $price coins and has a $pct% discount. How many coins is the discount?"),
                    price * pct / 100,
                )
            }
            1 -> {
                val avg = if (hard) random.nextInt(15, 40) else random.nextInt(8, 20)
                val d1 = random.nextInt(1, 5)
                make(
                    pick(language,
                        "نمره‌های سه آزمون ${avg - d1}، $avg و ${avg + d1} است. میانگین آن‌ها چند است؟",
                        "درجات ثلاثة اختبارات هي ${avg - d1} و$avg و${avg + d1}. كم المتوسط؟",
                        "Three test scores are ${avg - d1}, $avg and ${avg + d1}. What is their average?"),
                    avg,
                )
            }
            2 -> {
                val speed = listOf(30, 40, 50, 60, 80).random(random)
                val hours = if (hard) random.nextInt(3, 7) else random.nextInt(2, 5)
                make(
                    pick(language,
                        "اتوبوسی با سرعت $speed کیلومتر در ساعت می‌رود. در $hours ساعت چند کیلومتر راه می‌رود؟",
                        "تسير حافلة بسرعة $speed كيلومتراً في الساعة. كم كيلومتراً تقطع في $hours ساعات؟",
                        "A bus travels at $speed km per hour. How many kilometres does it travel in $hours hours?"),
                    speed * hours,
                )
            }
            else -> {
                val side = if (hard) random.nextInt(8, 20) else random.nextInt(3, 12)
                make(
                    pick(language,
                        "ضلع یک مربع $side سانتی‌متر است. محیط آن چند سانتی‌متر است؟",
                        "ضلع مربع $side سم. كم محيطه بالسنتيمتر؟",
                        "A square has a side of $side cm. What is its perimeter in centimetres?"),
                    4 * side,
                )
            }
        }
    }
}

/** 4 distinct, non-negative options around [answer], shuffled. */
fun wordProblemOptions(answer: Int, random: Random): List<Int> {
    val set = linkedSetOf(answer)
    var step = 1
    while (set.size < 4) {
        for (candidate in listOf(answer + step, answer - step)) {
            if (set.size < 4 && candidate >= 0) set.add(candidate)
        }
        step++
    }
    return set.shuffled(random)
}
