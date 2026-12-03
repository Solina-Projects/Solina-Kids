package app.solina.kids.data

/** Extra original stories (all three languages), added to [stories]. */
val extraStories: List<Story> = listOf(
    // ---------- EARLY ----------
    Story(
        id = "kitten",
        band = StoryBand.EARLY,
        emoji = "🐱",
        titleFa = "بچه گربه و توپ",
        titleAr = "القطة الصغيرة والكرة",
        titleEn = "The Kitten and the Ball",
        chapters = listOf(
            StoryChapter(
                fa = "یک بچه گربه سفید یک توپ قرمز داشت. او با توپ بازی کرد. توپ غلتید و زیر مبل رفت. بچه گربه ناراحت شد. مامان گربه آمد و توپ را بیرون آورد. بچه گربه گفت: ممنون مامان! بعد دوباره با هم بازی کردند.",
                ar = "كان لدى قطة صغيرة بيضاء كرة حمراء. لعبت بالكرة. تدحرجت الكرة ودخلت تحت الأريكة. حزنت القطة الصغيرة. جاءت أمها وأخرجت الكرة. قالت القطة الصغيرة: شكراً يا أمي! ثم لعبتا معاً مرة أخرى.",
                en = "A little white kitten had a red ball. She played with the ball. The ball rolled under the sofa. The kitten was sad. Mama cat came and took the ball out. The kitten said: Thank you, Mama! Then they played together again.",
            ),
        ),
    ),
    Story(
        id = "tooth",
        band = StoryBand.EARLY,
        emoji = "🦷",
        titleFa = "مسواک جادویی",
        titleAr = "فرشاة الأسنان السحرية",
        titleEn = "The Magic Toothbrush",
        chapters = listOf(
            StoryChapter(
                fa = "رضا شب‌ها دندان‌هایش را مسواک نمی‌زد. یک شب مسواک او حرف زد: من را بردار! رضا تعجب کرد. او دندان‌هایش را مسواک زد و دندان‌ها برق زدند. صبح، رضا با لبخند بزرگ از خواب بیدار شد. از آن شب، او هر شب مسواک می‌زد.",
                ar = "لم يكن رضا ينظف أسنانه في الليل. في ليلة ما تكلمت فرشاته: خذني! تعجب رضا. نظف أسنانه فلمعت. في الصباح استيقظ رضا بابتسامة كبيرة. ومنذ تلك الليلة، صار ينظف أسنانه كل ليلة.",
                en = "Reza did not brush his teeth at night. One night his toothbrush spoke: Pick me up! Reza was surprised. He brushed his teeth and they sparkled. In the morning, Reza woke up with a big smile. From that night, he brushed every night.",
            ),
        ),
    ),
    // ---------- MIDDLE ----------
    Story(
        id = "honest",
        band = StoryBand.MIDDLE,
        emoji = "🪙",
        titleFa = "سکه گمشده",
        titleAr = "العملة الضائعة",
        titleEn = "The Lost Coin",
        chapters = listOf(
            StoryChapter(
                fa = "مینا در راه مدرسه یک سکه طلایی روی زمین دید. اطرافش را نگاه کرد، اما کسی نبود. او فکر کرد: اگر این سکه را نگه دارم، می‌توانم شکلات بخرم. اما بعد یاد آورد که صاحب سکه حتماً ناراحت است. مینا سکه را به معلمش داد. معلم از همه بچه‌ها پرسید و پیرمردی که کنار مدرسه کار می‌کرد گفت سکه مال اوست. او با خوشحالی تشکر کرد. معلم گفت: راستگویی از هر شکلاتی شیرین‌تر است. مینا آن روز احساس خوبی داشت.",
                ar = "رأت مينا في طريقها إلى المدرسة عملة ذهبية على الأرض. نظرت حولها فلم يكن هناك أحد. فكرت: إذا احتفظت بها أستطيع شراء الشوكولاتة. لكنها تذكرت أن صاحب العملة حزين بالتأكيد. أعطت مينا العملة لمعلمها. سأل المعلم كل الأطفال، وقال رجل مسن يعمل بجوار المدرسة إنها له. شكرها بسعادة. قال المعلم: الصدق أحلى من أي شوكولاتة. شعرت مينا بشعور جميل ذلك اليوم.",
                en = "On the way to school, Mina saw a golden coin on the ground. She looked around, but nobody was there. She thought: If I keep this coin, I can buy chocolate. But then she remembered that the owner must be sad. Mina gave the coin to her teacher. The teacher asked all the children, and an old man who worked next to the school said the coin was his. He thanked her happily. The teacher said: Honesty is sweeter than any chocolate. Mina felt good that day.",
            ),
        ),
        questions = listOf(
            StoryQuestion(
                qFa = "مینا سکه را کجا دید؟", qAr = "أين رأت مينا العملة؟", qEn = "Where did Mina see the coin?",
                optionsFa = listOf("در راه مدرسه", "در خانه", "در پارک"), optionsAr = listOf("في طريق المدرسة", "في البيت", "في الحديقة"), optionsEn = listOf("On the way to school", "At home", "In the park"),
                answer = 0,
            ),
            StoryQuestion(
                qFa = "مینا سکه را به چه کسی داد؟", qAr = "لمن أعطت مينا العملة؟", qEn = "Who did Mina give the coin to?",
                optionsFa = listOf("به دوستش", "به معلمش", "به مادرش"), optionsAr = listOf("لصديقتها", "لمعلمها", "لأمها"), optionsEn = listOf("To her friend", "To her teacher", "To her mother"),
                answer = 1,
            ),
            StoryQuestion(
                qFa = "این داستان چه درسی می‌دهد؟", qAr = "ماذا تعلّمنا القصة؟", qEn = "What does the story teach?",
                optionsFa = listOf("راستگویی خوب است", "پول مهم‌ترین چیز است", "باید سریع دوید"), optionsAr = listOf("الصدق جميل", "المال أهم شيء", "يجب أن نركض بسرعة"), optionsEn = listOf("Honesty is good", "Money is the most important thing", "We must run fast"),
                answer = 0,
            ),
        ),
    ),
    Story(
        id = "seed",
        band = StoryBand.MIDDLE,
        emoji = "🌱",
        titleFa = "دانه صبور",
        titleAr = "البذرة الصبورة",
        titleEn = "The Patient Seed",
        chapters = listOf(
            StoryChapter(
                fa = "پسری به نام کیان یک دانه کوچک در گلدان کاشت. هر روز صبح به گلدان نگاه می‌کرد، اما چیزی نمی‌دید. او ناراحت شد و گفت: این دانه هیچ‌وقت بزرگ نمی‌شود! مادربزرگ لبخند زد و گفت: دانه‌ها زیر خاک آرام آرام ریشه می‌دهند. فقط باید آب بدهی و صبر کنی. کیان هر روز به گلدان آب داد. بعد از چند هفته، یک جوانه سبز از خاک بیرون آمد. کیان از خوشحالی فریاد زد. او فهمید که کارهای خوب به زمان نیاز دارند.",
                ar = "زرع صبي اسمه كيان بذرة صغيرة في أصيص. كل صباح كان ينظر إلى الأصيص لكنه لم يرَ شيئاً. حزن وقال: هذه البذرة لن تكبر أبداً! ابتسمت الجدة وقالت: البذور تُخرج جذورها ببطء تحت التراب. عليك فقط أن تسقيها وتصبر. سقى كيان الأصيص كل يوم. وبعد أسابيع خرج برعم أخضر من التراب. صاح كيان من الفرح. وفهم أن الأشياء الجميلة تحتاج إلى وقت.",
                en = "A boy named Kian planted a small seed in a pot. Every morning he looked at the pot, but he saw nothing. He was sad and said: This seed will never grow! Grandma smiled and said: Seeds grow roots slowly under the soil. You only need to give water and wait. Kian watered the pot every day. After a few weeks, a green sprout came out of the soil. Kian shouted with joy. He understood that good things need time.",
            ),
        ),
        questions = listOf(
            StoryQuestion(
                qFa = "کیان چه چیزی کاشت؟", qAr = "ماذا زرع كيان؟", qEn = "What did Kian plant?",
                optionsFa = listOf("یک دانه", "یک درخت بزرگ", "یک سیب"), optionsAr = listOf("بذرة", "شجرة كبيرة", "تفاحة"), optionsEn = listOf("A seed", "A big tree", "An apple"),
                answer = 0,
            ),
            StoryQuestion(
                qFa = "مادربزرگ به کیان چه گفت؟", qAr = "ماذا قالت الجدة لكيان؟", qEn = "What did Grandma tell Kian?",
                optionsFa = listOf("دانه را بیرون بیاور", "آب بده و صبر کن", "گلدان را عوض کن"), optionsAr = listOf("أخرج البذرة", "اسقِ واصبر", "غيّر الأصيص"), optionsEn = listOf("Take the seed out", "Give water and wait", "Change the pot"),
                answer = 1,
            ),
            StoryQuestion(
                qFa = "بعد از چند هفته چه شد؟", qAr = "ماذا حدث بعد أسابيع؟", qEn = "What happened after a few weeks?",
                optionsFa = listOf("جوانه سبز بیرون آمد", "گلدان شکست", "دانه گم شد"), optionsAr = listOf("خرج برعم أخضر", "انكسر الأصيص", "ضاعت البذرة"), optionsEn = listOf("A green sprout came out", "The pot broke", "The seed was lost"),
                answer = 0,
            ),
        ),
    ),
    // ---------- LATER ----------
    Story(
        id = "robot",
        band = StoryBand.LATER,
        emoji = "🤖",
        titleFa = "ربات کوچک و باغچه",
        titleAr = "الروبوت الصغير والحديقة",
        titleEn = "The Little Robot and the Garden",
        chapters = listOf(
            StoryChapter(
                fa = "در شهری کوچک، رباتی به نام ریگا زندگی می‌کرد. ریگا هر روز کارهای ساده انجام می‌داد، اما همیشه از بچه‌ها یک سؤال می‌پرسید: چرا گل‌ها رنگ‌های مختلف دارند؟ هیچ‌کس جواب دقیقی نداشت. یک روز ریگا یک باغچه خالی کنار مدرسه دید. او تصمیم گرفت خودش دانه‌ها را بکارد و ببیند چه می‌شود.",
                ar = "في مدينة صغيرة، عاش روبوت اسمه ريغا. كان ريغا يقوم كل يوم بأعمال بسيطة، لكنه كان يسأل الأطفال دائماً: لماذا للزهور ألوان مختلفة؟ لم يكن لدى أحد جواب دقيق. في يوم من الأيام رأى ريغا حديقة فارغة بجوار المدرسة. قرر أن يزرع البذور بنفسه ويرى ماذا سيحدث.",
                en = "In a small town lived a robot named Riga. Every day Riga did simple jobs, but he always asked the children one question: Why do flowers have different colours? Nobody had an exact answer. One day Riga saw an empty garden next to the school. He decided to plant the seeds himself and see what would happen.",
            ),
            StoryChapter(
                fa = "ریگا هر روز به دانه‌ها آب می‌داد و یادداشت می‌کرد. بچه‌ها هم آمدند و کمک کردند. بعد از یک ماه، باغچه پر از گل قرمز، زرد و بنفش شد. معلم علوم به بچه‌ها توضیح داد که هر گل رنگ خودش را از نوع دانه و مواد درون آن می‌گیرد. ریگا گفت: حالا جواب سؤالم را می‌دانم، اما سؤال تازه‌ای دارم! بچه‌ها خندیدند. آن‌ها فهمیدند که یادگیری هیچ‌وقت تمام نمی‌شود.",
                ar = "كان ريغا يسقي البذور كل يوم ويدوّن ملاحظاته. جاء الأطفال أيضاً وساعدوا. وبعد شهر امتلأت الحديقة بالزهور الحمراء والصفراء والبنفسجية. شرح معلم العلوم للأطفال أن كل زهرة تأخذ لونها من نوع بذرتها والمواد الموجودة فيها. قال ريغا: الآن أعرف جواب سؤالي، لكن لدي سؤال جديد! ضحك الأطفال. وفهموا أن التعلم لا ينتهي أبداً.",
                en = "Riga watered the seeds every day and took notes. The children came and helped too. After a month, the garden was full of red, yellow and purple flowers. The science teacher explained that each flower gets its colour from the kind of seed and the materials inside it. Riga said: Now I know the answer to my question, but I have a new question! The children laughed. They understood that learning never ends.",
            ),
        ),
        questions = listOf(
            StoryQuestion(
                qFa = "ریگا چه سؤالی می‌پرسید؟", qAr = "ما السؤال الذي كان يسأله ريغا؟", qEn = "What question did Riga ask?",
                optionsFa = listOf("چرا گل‌ها رنگ‌های مختلف دارند؟", "چرا آسمان آبی است؟", "چرا باران می‌بارد؟"), optionsAr = listOf("لماذا للزهور ألوان مختلفة؟", "لماذا السماء زرقاء؟", "لماذا ينزل المطر؟"), optionsEn = listOf("Why do flowers have different colours?", "Why is the sky blue?", "Why does it rain?"),
                answer = 0,
            ),
            StoryQuestion(
                qFa = "ریگا برای فهمیدن جواب چه کرد؟", qAr = "ماذا فعل ريغا ليعرف الجواب؟", qEn = "What did Riga do to find the answer?",
                optionsFa = listOf("دانه‌ها را کاشت و یادداشت کرد", "از شهر رفت", "باغچه را بست"), optionsAr = listOf("زرع البذور ودوّن الملاحظات", "غادر المدينة", "أغلق الحديقة"), optionsEn = listOf("Planted seeds and took notes", "Left the town", "Closed the garden"),
                answer = 0,
            ),
        ),
    ),
    Story(
        id = "mountain",
        band = StoryBand.LATER,
        emoji = "⛰️",
        titleFa = "قله‌ای که دور نبود",
        titleAr = "القمة التي لم تكن بعيدة",
        titleEn = "The Peak That Was Not Far",
        chapters = listOf(
            StoryChapter(
                fa = "نیما و خواهرش آرزو می‌خواستند با پدرشان به قله کوچک پشت روستا بروند. صبح زود راه افتادند. بعد از یک ساعت، نیما خسته شد و گفت: قله خیلی دور است، برگردیم! پدر گفت: به قله نگاه نکن، فقط قدم بعدی را ببین. نیما نفس عمیقی کشید و یک قدم برداشت، بعد قدم دیگر.",
                ar = "أراد نيما وأخته آرزو أن يصعدا مع والدهما إلى القمة الصغيرة خلف القرية. انطلقوا في الصباح الباكر. بعد ساعة تعب نيما وقال: القمة بعيدة جداً، لنرجع! قال الأب: لا تنظر إلى القمة، انظر فقط إلى الخطوة التالية. أخذ نيما نفساً عميقاً وخطا خطوة ثم خطوة أخرى.",
                en = "Nima and his sister Arezoo wanted to climb the small peak behind the village with their father. They set out early in the morning. After an hour, Nima was tired and said: The peak is too far, let us go back! Father said: Do not look at the peak, just see the next step. Nima took a deep breath and made one step, then another step.",
            ),
            StoryChapter(
                fa = "کم‌کم راه کوتاه‌تر شد. آرزو آب خودش را با نیما تقسیم کرد و نیما برای او دست تکان داد تا از سنگ‌ها بالا برود. وقتی به قله رسیدند، روستا مثل یک اسباب‌بازی کوچک زیر پایشان بود. نیما خندید و گفت: قله دور نبود، فقط من زود تسلیم شده بودم! پدر گفت: کسی که قدم‌های کوچک را ادامه دهد، به جاهای بزرگ می‌رسد.",
                ar = "شيئاً فشيئاً صار الطريق أقصر. شاركت آرزو ماءها مع نيما ولوّح لها نيما لتتسلق الصخور. وعندما وصلوا إلى القمة، بدت القرية تحتهم كلعبة صغيرة. ضحك نيما وقال: القمة لم تكن بعيدة، أنا فقط استسلمت بسرعة! قال الأب: من يواصل الخطوات الصغيرة يصل إلى أماكن كبيرة.",
                en = "Little by little the way became shorter. Arezoo shared her water with Nima, and Nima waved to her to climb over the rocks. When they reached the top, the village looked like a small toy under their feet. Nima laughed and said: The peak was not far, I had just given up too early! Father said: Whoever keeps taking small steps reaches big places.",
            ),
        ),
        questions = listOf(
            StoryQuestion(
                qFa = "پدر به نیما چه توصیه‌ای کرد؟", qAr = "ماذا نصح الأب نيما؟", qEn = "What advice did Father give Nima?",
                optionsFa = listOf("فقط قدم بعدی را ببین", "برگردیم", "سریع بدو"), optionsAr = listOf("انظر فقط إلى الخطوة التالية", "لنرجع", "اركض بسرعة"), optionsEn = listOf("Just see the next step", "Let us go back", "Run fast"),
                answer = 0,
            ),
            StoryQuestion(
                qFa = "آرزو چه کار خوبی کرد؟", qAr = "ما العمل الطيب الذي فعلته آرزو؟", qEn = "What kind thing did Arezoo do?",
                optionsFa = listOf("آبش را تقسیم کرد", "قله را ترک کرد", "نیما را ترساند"), optionsAr = listOf("شاركت ماءها", "تركت القمة", "أخافت نيما"), optionsEn = listOf("Shared her water", "Left the peak", "Frightened Nima"),
                answer = 0,
            ),
        ),
    ),
)
