package app.solina.kids.data

/** A second batch of extra original stories (all three languages), added to [stories]. */
val extraStories2: List<Story> = listOf(
    // ---------- EARLY ----------
    Story(
        id = "duckling", band = StoryBand.EARLY, emoji = "🦆",
        titleFa = "جوجه اردک گم‌شده", titleAr = "البطة الصغيرة الضائعة", titleEn = "The Lost Duckling",
        chapters = listOf(
            StoryChapter(
                fa = "یک جوجه اردک کوچک کنار برکه بازی می‌کرد. او دور شد و مامانش را پیدا نکرد. جوجه اردک ترسید و بلند گفت: گاک گاک! مامان اردک صدا را شنید و به سمتش شنا کرد. جوجه اردک خوشحال شد. او دیگر از مامانش دور نشد.",
                ar = "كانت بطة صغيرة تلعب قرب البركة. ابتعدت ولم تجد أمها. خافت البطة الصغيرة وصاحت بصوت عالٍ: كاك كاك! سمعت الأم الصوت وسبحت نحوها. فرحت البطة الصغيرة ولم تبتعد عن أمها بعد ذلك.",
                en = "A little duckling was playing by the pond. She went far away and could not find her mama. The duckling was scared and called loudly: Quack quack! Mama duck heard the sound and swam to her. The duckling was happy. She never went far from her mama again.",
            ),
        ),
    ),
    Story(
        id = "rainy-day", band = StoryBand.EARLY, emoji = "☔",
        titleFa = "روز بارانی", titleAr = "يوم ممطر", titleEn = "A Rainy Day",
        chapters = listOf(
            StoryChapter(
                fa = "آن روز باران می‌آمد. سارا چتر زرد خودش را باز کرد. در راه، دوستش علی بدون چتر بود. سارا گفت: بیا زیر چتر من! آن‌ها با هم به مدرسه رفتند و خندیدند. باران بند آمد و رنگین‌کمان بزرگی در آسمان پیدا شد.",
                ar = "كان المطر ينزل ذلك اليوم. فتحت سارة مظلتها الصفراء. في الطريق كان صديقها علي بلا مظلة. قالت سارة: تعال تحت مظلتي! ذهبا معاً إلى المدرسة وضحكا. توقف المطر وظهر قوس قزح كبير في السماء.",
                en = "It was raining that day. Sara opened her yellow umbrella. On the way, her friend Ali had no umbrella. Sara said: Come under my umbrella! They went to school together and laughed. The rain stopped and a big rainbow appeared in the sky.",
            ),
        ),
    ),
    // ---------- MIDDLE ----------
    Story(
        id = "read-aloud", band = StoryBand.MIDDLE, emoji = "📚",
        titleFa = "خواندن با صدای بلند", titleAr = "القراءة بصوت عالٍ", titleEn = "Reading Aloud",
        chapters = listOf(
            StoryChapter(
                fa = "معلم گفت فردا هر کس باید یک متن را برای کلاس بخواند. هانیه ترسید، چون فکر می‌کرد اشتباه می‌خواند و بچه‌ها می‌خندند. شب، او متن را چند بار برای مادرش خواند. مادر گفت: هر بار بهتر می‌شوی. فردا هانیه نفس عمیقی کشید و آرام خواند. کلاس برایش دست زد. او فهمید که تمرین ترس را کم می‌کند.",
                ar = "قال المعلم إن على كل واحد غداً أن يقرأ نصاً أمام الصف. خافت هانية لأنها ظنت أنها ستخطئ وأن الأطفال سيضحكون. في الليل قرأت النص عدة مرات لأمها. قالت الأم: في كل مرة تصبحين أفضل. في اليوم التالي أخذت هانية نفساً عميقاً وقرأت بهدوء. صفّق لها الصف. وفهمت أن التمرين يقلل الخوف.",
                en = "The teacher said that tomorrow everyone must read a text to the class. Hanieh was afraid, because she thought she would make mistakes and the children would laugh. At night she read the text to her mother several times. Mother said: You get better every time. The next day Hanieh took a deep breath and read calmly. The class clapped for her. She learned that practice makes fear smaller.",
            ),
        ),
        questions = listOf(
            StoryQuestion(
                qFa = "هانیه از چه چیزی می‌ترسید؟", qAr = "مم كانت هانية تخاف؟", qEn = "What was Hanieh afraid of?",
                optionsFa = listOf("اشتباه خواندن جلوی کلاس", "تاریکی", "امتحان ریاضی"), optionsAr = listOf("الخطأ في القراءة أمام الصف", "الظلام", "امتحان الرياضيات"), optionsEn = listOf("Making mistakes reading to the class", "The dark", "A maths test"),
                answer = 0,
            ),
            StoryQuestion(
                qFa = "هانیه شب چه کار کرد؟", qAr = "ماذا فعلت هانية في الليل؟", qEn = "What did Hanieh do at night?",
                optionsFa = listOf("متن را تمرین کرد", "زود خوابید", "متن را گم کرد"), optionsAr = listOf("تدرّبت على النص", "نامت مبكراً", "أضاعت النص"), optionsEn = listOf("Practised the text", "Went to bed early", "Lost the text"),
                answer = 0,
            ),
            StoryQuestion(
                qFa = "هانیه چه چیزی یاد گرفت؟", qAr = "ماذا تعلمت هانية؟", qEn = "What did Hanieh learn?",
                optionsFa = listOf("تمرین ترس را کم می‌کند", "نباید خواند", "باید سریع خواند"), optionsAr = listOf("التمرين يقلل الخوف", "لا يجب أن نقرأ", "يجب أن نقرأ بسرعة"), optionsEn = listOf("Practice makes fear smaller", "We should not read", "We must read fast"),
                answer = 0,
            ),
        ),
    ),
    Story(
        id = "clean-park", band = StoryBand.MIDDLE, emoji = "🧹",
        titleFa = "پارک تمیز", titleAr = "الحديقة النظيفة", titleEn = "The Clean Park",
        chapters = listOf(
            StoryChapter(
                fa = "پارک نزدیک خانه علی پر از زباله شده بود. علی ناراحت شد و به دوستانش گفت: بیایید پارک را تمیز کنیم. بچه‌ها دستکش و کیسه آوردند. آن‌ها با هم زباله‌ها را جمع کردند. بعد از یک ساعت، پارک دوباره سبز و زیبا شد. مردم محله از بچه‌ها تشکر کردند. علی گفت: کار کوچک وقتی با هم انجام شود بزرگ می‌شود.",
                ar = "امتلأت الحديقة القريبة من بيت علي بالقمامة. حزن علي وقال لأصدقائه: هيا ننظف الحديقة. أحضر الأطفال القفازات والأكياس. جمعوا القمامة معاً. وبعد ساعة عادت الحديقة خضراء وجميلة. شكر أهل الحي الأطفال. قال علي: العمل الصغير يصبح كبيراً عندما نقوم به معاً.",
                en = "The park near Ali's house was full of rubbish. Ali was sad and told his friends: Let us clean the park. The children brought gloves and bags. Together they collected the rubbish. After an hour, the park was green and beautiful again. The people of the neighbourhood thanked the children. Ali said: A small job becomes big when we do it together.",
            ),
        ),
        questions = listOf(
            StoryQuestion(
                qFa = "پارک چه مشکلی داشت؟", qAr = "ما مشكلة الحديقة؟", qEn = "What was wrong with the park?",
                optionsFa = listOf("پر از زباله بود", "بسته بود", "درخت نداشت"), optionsAr = listOf("كانت مليئة بالقمامة", "كانت مغلقة", "لم يكن فيها أشجار"), optionsEn = listOf("It was full of rubbish", "It was closed", "It had no trees"),
                answer = 0,
            ),
            StoryQuestion(
                qFa = "بچه‌ها چه چیزی آوردند؟", qAr = "ماذا أحضر الأطفال؟", qEn = "What did the children bring?",
                optionsFa = listOf("دستکش و کیسه", "توپ و طناب", "کتاب و مداد"), optionsAr = listOf("قفازات وأكياساً", "كرة وحبلاً", "كتباً وأقلاماً"), optionsEn = listOf("Gloves and bags", "A ball and a rope", "Books and pencils"),
                answer = 0,
            ),
            StoryQuestion(
                qFa = "علی در آخر چه گفت؟", qAr = "ماذا قال علي في النهاية؟", qEn = "What did Ali say at the end?",
                optionsFa = listOf("کار کوچک با هم بزرگ می‌شود", "خسته شدم", "فردا هم می‌آییم"), optionsAr = listOf("العمل الصغير يكبر معاً", "تعبت", "سنأتي غداً أيضاً"), optionsEn = listOf("A small job becomes big together", "I am tired", "We will come tomorrow too"),
                answer = 0,
            ),
        ),
    ),
    // ---------- LATER ----------
    Story(
        id = "bridge", band = StoryBand.LATER, emoji = "🌉",
        titleFa = "پلی میان دو روستا", titleAr = "جسر بين قريتين", titleEn = "A Bridge Between Two Villages",
        chapters = listOf(
            StoryChapter(
                fa = "دو روستا کنار یک رودخانه بودند و بچه‌های آن‌ها هیچ‌وقت هم را ندیده بودند، چون رودخانه عمیق بود. زمستان که شد، بچه‌های روستای بالا برای مدرسه باید راه دور را می‌رفتند. دخترکی به نام مهسا گفت: اگر یک پل بسازیم، راه کوتاه می‌شود. بقیه خندیدند و گفتند ما بچه‌ایم، پل ساختن کار بزرگ‌هاست.",
                ar = "كانت قريتان بجوار نهر، ولم يرَ أطفالهما بعضهم من قبل لأن النهر كان عميقاً. وعندما جاء الشتاء كان على أطفال القرية العليا أن يمشوا طريقاً طويلاً إلى المدرسة. قالت بنت اسمها مهسا: إذا بنينا جسراً يقصر الطريق. ضحك الآخرون وقالوا: نحن أطفال، وبناء الجسور عمل الكبار.",
                en = "Two villages stood by a river, and their children had never met because the river was deep. When winter came, the children of the upper village had to walk a long way to school. A girl named Mahsa said: If we build a bridge, the way will be shorter. The others laughed and said: We are children, building bridges is the work of grown-ups.",
            ),
            StoryChapter(
                fa = "مهسا ناامید نشد. او نقشه‌ای کشید و از بزرگ‌ترها پرسید. آن‌ها دیدند که بچه‌ها جدی‌اند و کمک کردند. هر دو روستا تخته و طناب آوردند. بعد از چند هفته کار مشترک، پلی ساده اما محکم ساخته شد. بچه‌های دو روستا برای اولین بار روی پل همدیگر را دیدند و دوست شدند. مهسا فهمید که یک فکر خوب وقتی با همکاری همراه شود، به واقعیت می‌رسد.",
                ar = "لم تيأس مهسا. رسمت خريطة وسألت الكبار. رأوا أن الأطفال جادّون فساعدوهم. أحضرت القريتان الألواح والحبال. وبعد أسابيع من العمل المشترك بُني جسر بسيط لكنه متين. التقى أطفال القريتين على الجسر لأول مرة وصاروا أصدقاء. وفهمت مهسا أن الفكرة الجيدة تصبح حقيقة عندما يرافقها التعاون.",
                en = "Mahsa did not give up. She drew a plan and asked the grown-ups. They saw that the children were serious and helped. Both villages brought planks and ropes. After a few weeks of shared work, a simple but strong bridge was built. The children of the two villages met on the bridge for the first time and became friends. Mahsa learned that a good idea becomes real when it is joined by cooperation.",
            ),
        ),
        questions = listOf(
            StoryQuestion(
                qFa = "چرا بچه‌های دو روستا هم را ندیده بودند؟", qAr = "لماذا لم يلتقِ أطفال القريتين؟", qEn = "Why had the children of the two villages never met?",
                optionsFa = listOf("رودخانه عمیق بود", "با هم قهر بودند", "مدرسه نداشتند"), optionsAr = listOf("كان النهر عميقاً", "كانوا متخاصمين", "لم تكن لديهم مدرسة"), optionsEn = listOf("The river was deep", "They were angry with each other", "They had no school"),
                answer = 0,
            ),
            StoryQuestion(
                qFa = "مهسا بعد از خندیدن بقیه چه کرد؟", qAr = "ماذا فعلت مهسا بعد أن ضحك الآخرون؟", qEn = "What did Mahsa do after the others laughed?",
                optionsFa = listOf("نقشه کشید و از بزرگ‌ترها پرسید", "قهر کرد", "فکرش را فراموش کرد"), optionsAr = listOf("رسمت خريطة وسألت الكبار", "غضبت", "نسيت فكرتها"), optionsEn = listOf("Drew a plan and asked the grown-ups", "Got upset", "Forgot her idea"),
                answer = 0,
            ),
        ),
    ),
    Story(
        id = "telescope", band = StoryBand.LATER, emoji = "🔭",
        titleFa = "تلسکوپ پدربزرگ", titleAr = "تلسكوب الجد", titleEn = "Grandfather's Telescope",
        chapters = listOf(
            StoryChapter(
                fa = "سینا هر تعطیلات به روستای پدربزرگ می‌رفت. شب‌ها آسمان آنجا پر از ستاره بود. پدربزرگ یک تلسکوپ قدیمی داشت و می‌گفت: این را خودم ساخته‌ام. سینا با تعجب پرسید: شما چطور ساختید؟ پدربزرگ گفت: اول چیزهای زیادی خواندم و چند بار اشتباه کردم.",
                ar = "كان سينا يذهب كل عطلة إلى قرية جده. وفي الليل كانت السماء هناك مليئة بالنجوم. كان لدى الجد تلسكوب قديم ويقول: صنعته بنفسي. سأل سينا متعجباً: كيف صنعته؟ قال الجد: قرأت أولاً أشياء كثيرة وأخطأت عدة مرات.",
                en = "Sina went to his grandfather's village every holiday. At night the sky there was full of stars. Grandfather had an old telescope and said: I made this myself. Sina asked in surprise: How did you make it? Grandfather said: First I read many things, and I made mistakes several times.",
            ),
            StoryChapter(
                fa = "آن شب پدربزرگ ماه را به سینا نشان داد. سینا دهانه‌های بزرگ و کوچک روی ماه را دید و فریاد زد: چقدر نزدیک است! او تصمیم گرفت خودش هم یک وسیله علمی بسازد. پدربزرگ گفت: از چیز ساده شروع کن و از اشتباه نترس. سینا فهمید که شگفتی‌های جهان را با کنجکاوی و صبر می‌توان شناخت.",
                ar = "في تلك الليلة أطلع الجد سينا على القمر. رأى سينا فوهات كبيرة وصغيرة على القمر وصاح: كم هو قريب! قرر أن يصنع هو أيضاً أداة علمية. قال الجد: ابدأ بشيء بسيط ولا تخف من الخطأ. وفهم سينا أن عجائب الكون تُعرف بالفضول والصبر.",
                en = "That night Grandfather showed Sina the Moon. Sina saw big and small craters on the Moon and shouted: It looks so close! He decided to build a scientific tool himself. Grandfather said: Start with something simple and do not be afraid of mistakes. Sina learned that the wonders of the world can be known with curiosity and patience.",
            ),
        ),
        questions = listOf(
            StoryQuestion(
                qFa = "پدربزرگ تلسکوپ را چطور به دست آورد؟", qAr = "كيف حصل الجد على التلسكوب؟", qEn = "How did Grandfather get the telescope?",
                optionsFa = listOf("خودش ساخت", "خرید", "هدیه گرفت"), optionsAr = listOf("صنعه بنفسه", "اشتراه", "تلقاه هدية"), optionsEn = listOf("He made it himself", "He bought it", "He got it as a gift"),
                answer = 0,
            ),
            StoryQuestion(
                qFa = "پدربزرگ به سینا چه توصیه‌ای کرد؟", qAr = "ماذا نصح الجد سينا؟", qEn = "What advice did Grandfather give Sina?",
                optionsFa = listOf("از چیز ساده شروع کن و از اشتباه نترس", "فقط بخواب", "هیچ وقت اشتباه نکن"), optionsAr = listOf("ابدأ بشيء بسيط ولا تخف من الخطأ", "نم فقط", "لا تخطئ أبداً"), optionsEn = listOf("Start simple and do not fear mistakes", "Just sleep", "Never make mistakes"),
                answer = 0,
            ),
        ),
    ),
)
