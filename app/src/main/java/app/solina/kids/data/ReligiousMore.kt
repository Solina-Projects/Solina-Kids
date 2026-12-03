package app.solina.kids.data

/*
 * More religious content. Everything here is a SHORT story retold in our own
 * words or a values question — no Quran / hadith / dua Arabic text is written
 * here (that must be copied from a verified source, see README).
 */

val extraProphetStories: List<ProphetStory> = listOf(
    ProphetStory(
        id = "nuh-ship",
        emoji = "🚢",
        titleFa = "نوح (ع) و کشتی",
        titleAr = "نوح (ع) والسفينة",
        titleEn = "Nuh and the Ship",
        textFa = "حضرت نوح (ع) سال‌ها مردم را به خوبی و مهربانی دعوت کرد، اما بیشتر مردم حرفش را گوش ندادند. خدا به او گفت کشتی بزرگی بسازد. مردم به او می‌خندیدند، ولی نوح با صبر کار کرد. وقتی باران و سیلاب آمد، کسانی که ایمان آورده بودند و حیوانات سوار کشتی شدند و نجات پیدا کردند. نوح به ما یاد می‌دهد که صبر و ایمان ارزش دارد، حتی وقتی دیگران مسخره می‌کنند.",
        textAr = "دعا النبي نوح (ع) الناس سنوات طويلة إلى الخير واللطف، لكن أكثرهم لم يسمع كلامه. أمره الله أن يبني سفينة كبيرة. كان الناس يضحكون عليه، لكن نوحاً عمل بصبر. وعندما جاء المطر والطوفان، ركب المؤمنون والحيوانات السفينة ونجوا. يعلّمنا نوح أن الصبر والإيمان لهما قيمة، حتى عندما يسخر الآخرون.",
        textEn = "Prophet Nuh (peace be upon him) called people to goodness and kindness for many years, but most people did not listen. God told him to build a big ship. People laughed at him, but Nuh worked with patience. When the rain and the flood came, the believers and the animals went on the ship and were saved. Nuh teaches us that patience and faith are valuable, even when others make fun of us.",
    ),
    ProphetStory(
        id = "yusuf-forgive",
        emoji = "🌟",
        titleFa = "یوسف (ع) و بخشش",
        titleAr = "يوسف (ع) والعفو",
        titleEn = "Yusuf and Forgiveness",
        textFa = "برادران حضرت یوسف (ع) به او بدی کردند و او را از خانه دور کردند. یوسف سال‌ها سختی کشید، اما راستگو و صبور ماند و بعد در مصر مسئول مهمی شد. سال‌ها بعد برادرانش نزد او آمدند و او را شناختند. آن‌ها از ترس شرمنده بودند، اما یوسف آن‌ها را بخشید و مهربان بود. بخشیدن دل را سبک می‌کند.",
        textAr = "أساء إخوة النبي يوسف (ع) إليه وأبعدوه عن البيت. عانى يوسف سنوات، لكنه بقي صادقاً وصبوراً ثم صار مسؤولاً مهماً في مصر. بعد سنوات جاء إخوته إليه وعرفوه. كانوا خجلين وخائفين، لكن يوسف سامحهم وكان لطيفاً معهم. العفو يجعل القلب خفيفاً.",
        textEn = "The brothers of Prophet Yusuf (peace be upon him) treated him badly and sent him away from home. Yusuf went through hard years, but he stayed truthful and patient, and later became an important official in Egypt. Years later his brothers came to him and he recognised them. They were ashamed and afraid, but Yusuf forgave them and was kind. Forgiving makes the heart light.",
    ),
)

val extraEthicsQuestions: List<EthicsQuestion> = listOf(
    EthicsQuestion(
        qFa = "وقتی مادر با تو حرف می‌زند، چه کار می‌کنی؟", qAr = "عندما تتحدث أمك إليك، ماذا تفعل؟", qEn = "When your mother talks to you, what do you do?",
        optionsFa = listOf("با احترام گوش می‌دهم", "جواب نمی‌دهم", "صدایم را بلند می‌کنم"), optionsAr = listOf("أستمع باحترام", "لا أجيب", "أرفع صوتي"), optionsEn = listOf("Listen with respect", "Do not answer", "Raise my voice"),
        answer = 0,
    ),
    EthicsQuestion(
        qFa = "یک همکلاسی جدید تنها ایستاده است. چه کار می‌کنی؟", qAr = "زميل جديد يقف وحيداً. ماذا تفعل؟", qEn = "A new classmate is standing alone. What do you do?",
        optionsFa = listOf("با او دوست می‌شوم", "نادیده‌اش می‌گیرم", "مسخره‌اش می‌کنم"), optionsAr = listOf("أصادقه", "أتجاهله", "أسخر منه"), optionsEn = listOf("Make friends with him", "Ignore him", "Make fun of him"),
        answer = 0,
    ),
    EthicsQuestion(
        qFa = "قبل از غذا چه کار خوبی انجام می‌دهیم؟", qAr = "ما العمل الجيد قبل الطعام؟", qEn = "What is a good thing to do before eating?",
        optionsFa = listOf("دست‌ها را می‌شوییم", "بازی می‌کنیم", "می‌دویم"), optionsAr = listOf("نغسل أيدينا", "نلعب", "نركض"), optionsEn = listOf("Wash our hands", "Play", "Run"),
        answer = 0,
    ),
    EthicsQuestion(
        qFa = "وقتی کسی به تو کمک کرد، چه می‌گویی؟", qAr = "عندما يساعدك أحد، ماذا تقول؟", qEn = "When someone helps you, what do you say?",
        optionsFa = listOf("ممنون", "هیچ چیز", "برو"), optionsAr = listOf("شكراً", "لا شيء", "اذهب"), optionsEn = listOf("Thank you", "Nothing", "Go away"),
        answer = 0,
    ),
    EthicsQuestion(
        qFa = "کدام کار به محیط زیست کمک می‌کند؟", qAr = "أي عمل يساعد البيئة؟", qEn = "Which action helps the environment?",
        optionsFa = listOf("زباله را در سطل می‌اندازم", "زباله را در خیابان می‌اندازم", "آب را باز می‌گذارم"), optionsAr = listOf("أرمي القمامة في السلة", "أرمي القمامة في الشارع", "أترك الماء مفتوحاً"), optionsEn = listOf("Put trash in the bin", "Throw trash in the street", "Leave the water running"),
        answer = 0,
    ),
    EthicsQuestion(
        qFa = "همسایه‌ات مریض است. چه کار می‌کنی؟", qAr = "جارك مريض. ماذا تفعل؟", qEn = "Your neighbour is sick. What do you do?",
        optionsFa = listOf("حالش را می‌پرسم و دعایش می‌کنم", "سر و صدا می‌کنم", "کاری ندارم"), optionsAr = listOf("أسأل عنه وأدعو له", "أصدر ضجيجاً", "لا أهتم"), optionsEn = listOf("Ask how he is and wish him well", "Make noise", "Do not care"),
        answer = 0,
    ),
    EthicsQuestion(
        qFa = "اگر اشتباه کردی، چه کار درستی است؟", qAr = "إذا أخطأت، ما التصرف الصحيح؟", qEn = "If you make a mistake, what is the right thing to do?",
        optionsFa = listOf("عذرخواهی می‌کنم", "انکار می‌کنم", "فرار می‌کنم"), optionsAr = listOf("أعتذر", "أنكر", "أهرب"), optionsEn = listOf("Say sorry", "Deny it", "Run away"),
        answer = 0,
    ),
    EthicsQuestion(
        qFa = "هنگام صحبت دیگران چه کار می‌کنیم؟", qAr = "ماذا نفعل عندما يتحدث الآخرون؟", qEn = "What do we do when others are speaking?",
        optionsFa = listOf("گوش می‌دهیم", "وسط حرفشان می‌پریم", "فریاد می‌زنیم"), optionsAr = listOf("نستمع", "نقاطعهم", "نصرخ"), optionsEn = listOf("Listen", "Interrupt them", "Shout"),
        answer = 0,
    ),
    EthicsQuestion(
        qFa = "صبر یعنی چه؟", qAr = "ماذا يعني الصبر؟", qEn = "What does patience mean?",
        optionsFa = listOf("آرام ماندن و منتظر شدن", "زود عصبانی شدن", "رها کردن کار"), optionsAr = listOf("البقاء هادئاً والانتظار", "الغضب بسرعة", "ترك العمل"), optionsEn = listOf("Staying calm and waiting", "Getting angry quickly", "Giving up"),
        answer = 0,
    ),
    EthicsQuestion(
        qFa = "کدام یک نشانه راستگویی است؟", qAr = "أي مما يلي علامة على الصدق؟", qEn = "Which one is a sign of honesty?",
        optionsFa = listOf("حرف درست را می‌گویم", "دروغ کوچک می‌گویم", "حرف را عوض می‌کنم"), optionsAr = listOf("أقول الكلام الصحيح", "أكذب كذبة صغيرة", "أغيّر الكلام"), optionsEn = listOf("I say what is true", "I tell a small lie", "I change the story"),
        answer = 0,
    ),
)
