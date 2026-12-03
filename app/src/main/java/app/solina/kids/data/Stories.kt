package app.solina.kids.data

/**
 * Stories & Books — in-app library, fully offline.
 * All stories are ORIGINAL simple stories written for this app
 * (fables are retold in our own words) — no copyrighted text copied.
 *
 * Bands:
 *  EARLY  (preschool–grade 2): short picture stories, read-aloud with
 *          word-by-word highlighting, one chapter.
 *  MIDDLE (grades 3-4): short stories / fables + comprehension questions.
 *  LATER  (grades 5-6): longer stories, 2 chapters, resume where you left off.
 *
 * Every story exists in all 3 languages; the reader can switch language
 * for the same story. Finishing a story earns stars (see ProgressStore).
 */

enum class StoryBand {
    EARLY,
    MIDDLE,
    LATER,
}

data class StoryChapter(
    val fa: String,
    val ar: String,
    val en: String,
)

data class StoryQuestion(
    val qFa: String,
    val qAr: String,
    val qEn: String,
    val optionsFa: List<String>,
    val optionsAr: List<String>,
    val optionsEn: List<String>,
    val answer: Int,
)

data class Story(
    val id: String,
    val band: StoryBand,
    val emoji: String,
    val titleFa: String,
    val titleAr: String,
    val titleEn: String,
    val chapters: List<StoryChapter>,
    val questions: List<StoryQuestion> = emptyList(),
)

fun storyTitle(story: Story, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> story.titleFa
    AppLanguage.AR -> story.titleAr
    AppLanguage.EN -> story.titleEn
}

fun storyChapterText(chapter: StoryChapter, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> chapter.fa
    AppLanguage.AR -> chapter.ar
    AppLanguage.EN -> chapter.en
}

fun storyQuestionText(q: StoryQuestion, language: AppLanguage): String = when (language) {
    AppLanguage.FA -> q.qFa
    AppLanguage.AR -> q.qAr
    AppLanguage.EN -> q.qEn
}

fun storyQuestionOptions(q: StoryQuestion, language: AppLanguage): List<String> = when (language) {
    AppLanguage.FA -> q.optionsFa
    AppLanguage.AR -> q.optionsAr
    AppLanguage.EN -> q.optionsEn
}

private val coreStories: List<Story> = listOf(
    // ---------- EARLY: preschool – grade 2 ----------
    Story(
        id = "bird",
        band = StoryBand.EARLY,
        emoji = "🐦",
        titleFa = "پرنده کوچک مهربان",
        titleAr = "العصفور الصغير اللطيف",
        titleEn = "The Kind Little Bird",
        chapters = listOf(
            StoryChapter(
                fa = "پرنده‌ای کوچک در باغ زندگی می‌کرد. یک روز صبح، پرنده دانه‌ای خوشمزه پیدا کرد. دوستش گنجشک گرسنه بود. پرنده دانه را با دوستش تقسیم کرد. گنجشک خوشحال شد و گفت: ممنون، دوست خوبم! از آن روز، آن‌ها همیشه با هم بازی کردند.",
                ar = "كان يعيش عصفور صغير في الحديقة. في صباح أحد الأيام، وجد العصفور حبة لذيذة. كان صديقه الدوري جائعاً. قسّم العصفور الحبة مع صديقه. فرح الدوري وقال: شكراً يا صديقي العزيز! ومن ذلك اليوم، لعبا معاً دائماً.",
                en = "A little bird lived in the garden. One morning, the bird found a tasty seed. His friend the sparrow was hungry. The bird shared the seed with his friend. The sparrow was happy and said: Thank you, my good friend! From that day, they always played together.",
            ),
        ),
    ),
    Story(
        id = "rain",
        band = StoryBand.EARLY,
        emoji = "🌧️",
        titleFa = "سارا و باران",
        titleAr = "سارة والمطر",
        titleEn = "Sara and the Rain",
        chapters = listOf(
            StoryChapter(
                fa = "سارا باران را دوست داشت. یک روز، باران شروع به باریدن کرد. سارا چتر قرمزش را برداشت و به باغ رفت. گل‌ها از باران خوشحال بودند. سارا گفت: باران، ممنون که به گل‌ها آب می‌دهی! بعد خورشید آمد و رنگین‌کمان در آسمان دید.",
                ar = "كانت سارة تحب المطر. في أحد الأيام، بدأ المطر يتساقط. أخذت سارة مظلتها الحمراء وذهبت إلى الحديقة. كانت الزهور سعيدة بالمطر. قالت سارة: شكراً يا مطر، لأنك تسقي الزهور! ثم جاءت الشمس ورأت قوس قزح في السماء.",
                en = "Sara loved the rain. One day, it started to rain. Sara took her red umbrella and went to the garden. The flowers were happy with the rain. Sara said: Thank you, rain, for giving water to the flowers! Then the sun came out and she saw a rainbow in the sky.",
            ),
        ),
    ),
    Story(
        id = "balloon",
        band = StoryBand.EARLY,
        emoji = "🎈",
        titleFa = "بادکنک گمشده",
        titleAr = "البالون الضائع",
        titleEn = "The Lost Balloon",
        chapters = listOf(
            StoryChapter(
                fa = "علی یک بادکنک آبی داشت. بادکنک از دستش رها شد و به آسمان رفت. علی ناراحت شد و گریه کرد. مردی مهربان بادکنک را در درخت دید. او بادکنک را گرفت و به علی داد. علی خندید و گفت: خیلی ممنون!",
                ar = "كان لدى علي بالون أزرق. طار البالون من يده إلى السماء. حزن علي وبكى. رأى رجل لطيف البالون على الشجرة. أخذه وأعطاه لعلي. ضحك علي وقال: شكراً جزيلاً!",
                en = "Ali had a blue balloon. The balloon flew out of his hand into the sky. Ali was sad and cried. A kind man saw the balloon in the tree. He took it and gave it to Ali. Ali laughed and said: Thank you very much!",
            ),
        ),
    ),
    // ---------- MIDDLE: grades 3-4 ----------
    Story(
        id = "fox",
        band = StoryBand.MIDDLE,
        emoji = "🦊",
        titleFa = "روباه و انگورها",
        titleAr = "الثعلب والعنب",
        titleEn = "The Fox and the Grapes",
        chapters = listOf(
            StoryChapter(
                fa = "روباهی گرسنه در باغ قدم می‌زد. بالای درخت، خوشه‌ای انگور شیرین دید. روباه پرید، اما به انگورها نرسید. دوباره پرید، باز هم نرسید. سه بار پرید و خسته شد. روباه گفت: این انگورها حتماً ترش‌اند، من اصلاً نمی‌خواهمشان! و با ناراحتی رفت. اما انگورها شیرین بودند، روباه فقط نمی‌توانست به آن‌ها برسد.",
                ar = "كان ثعلب جائع يمشي في الحديقة. رأى عنقود عنب حلو فوق الشجرة. قفز الثعلب، لكنه لم يصل إلى العنب. قفز مرة أخرى، ولم يصل أيضاً. قفز ثلاث مرات وتعب. قال الثعلب: هذا العنب حامض بالتأكيد، أنا لا أريده أبداً! وذهب حزيناً. لكن العنب كان حلواً، والثعلب فقط لم يستطع الوصول إليه.",
                en = "A hungry fox was walking in the garden. High on a tree, he saw a bunch of sweet grapes. The fox jumped, but he could not reach the grapes. He jumped again, and still could not reach them. He jumped three times and got tired. The fox said: These grapes are surely sour, I do not want them at all! And he walked away sadly. But the grapes were sweet — the fox just could not reach them.",
            ),
        ),
        questions = listOf(
            StoryQuestion(
                qFa = "روباه چه دید؟", qAr = "ماذا رأى الثعلب؟", qEn = "What did the fox see?",
                optionsFa = listOf("انگور شیرین", "سیب قرمز", "یک لانه"), optionsAr = listOf("عنباً حلواً", "تفاحة حمراء", "عشاً"), optionsEn = listOf("Sweet grapes", "A red apple", "A nest"),
                answer = 0,
            ),
            StoryQuestion(
                qFa = "روباه چند بار پرید؟", qAr = "كم مرة قفز الثعلب؟", qEn = "How many times did the fox jump?",
                optionsFa = listOf("یک بار", "دو بار", "سه بار"), optionsAr = listOf("مرة واحدة", "مرتين", "ثلاث مرات"), optionsEn = listOf("Once", "Twice", "Three times"),
                answer = 2,
            ),
            StoryQuestion(
                qFa = "انگورها واقعاً چطور بودند؟", qAr = "كيف كان العنب حقاً؟", qEn = "How were the grapes really?",
                optionsFa = listOf("ترش بودند", "شیرین بودند", "تلخ بودند"), optionsAr = listOf("كان حامضاً", "كان حلواً", "كان مراً"), optionsEn = listOf("They were sour", "They were sweet", "They were bitter"),
                answer = 1,
            ),
        ),
    ),
    Story(
        id = "ant",
        band = StoryBand.MIDDLE,
        emoji = "🐜",
        titleFa = "مورچه و ملخ",
        titleAr = "النملة والجندب",
        titleEn = "The Ant and the Grasshopper",
        chapters = listOf(
            StoryChapter(
                fa = "تابستان بود و مورچه سخت کار می‌کرد. او دانه‌ها را یکی‌یکی به لانه می‌برد. ملخ زیر درخت آواز می‌خواند و می‌خندید: چرا این‌قدر کار می‌کنی؟ بیا بازی کنیم! مورچه گفت: زمستان می‌آید، باید غذا ذخیره کنم. ملخ گوش نکرد و تمام تابستان بازی کرد. زمستان آمد و برف بارید. ملخ گرسنه شد و هیچ غذایی نداشت. مورچه مهربان بود و کمی از غذایش را با ملخ تقسیم کرد. ملخ یاد گرفت که کار و بازی هر دو لازم‌اند.",
                ar = "كان الصيف، وكانت النملة تعمل بجد. كانت تحمل الحبوب واحدة تلو الأخرى إلى بيتها. كان الجندب يغني تحت الشجرة ويضحك: لماذا تعمل كثيراً؟ تعال نلعب! قالت النملة: سيأتي الشتاء، يجب أن أخزّن الطعام. لم يسمع الجندب ولعب طوال الصيف. جاء الشتاء وتساقط الثلج. جاع الجندب ولم يكن لديه طعام. كانت النملة لطيفة وشاركت بعض طعامها مع الجندب. تعلم الجندب أن العمل واللعب كلاهما ضروري.",
                en = "It was summer, and the ant was working hard. She carried seeds one by one to her home. The grasshopper sang under the tree and laughed: Why do you work so much? Come and play! The ant said: Winter is coming, I must store food. The grasshopper did not listen and played all summer. Winter came and snow fell. The grasshopper was hungry and had no food. The kind ant shared some of her food with the grasshopper. The grasshopper learned that both work and play are needed.",
            ),
        ),
        questions = listOf(
            StoryQuestion(
                qFa = "مورچه در تابستان چه می‌کرد؟", qAr = "ماذا كانت تفعل النملة في الصيف؟", qEn = "What was the ant doing in the summer?",
                optionsFa = listOf("بازی می‌کرد", "غذا ذخیره می‌کرد", "می‌خوابید"), optionsAr = listOf("كانت تلعب", "كانت تخزّن الطعام", "كانت تنام"), optionsEn = listOf("Playing", "Storing food", "Sleeping"),
                answer = 1,
            ),
            StoryQuestion(
                qFa = "ملخ در زمستان چه شد؟", qAr = "ماذا حدث للجندب في الشتاء؟", qEn = "What happened to the grasshopper in winter?",
                optionsFa = listOf("غذای زیادی داشت", "گرسنه شد", "به سفر رفت"), optionsAr = listOf("كان لديه طعام كثير", "جاع", "سافر"), optionsEn = listOf("He had lots of food", "He was hungry", "He travelled"),
                answer = 1,
            ),
            StoryQuestion(
                qFa = "ملخ چه چیزی یاد گرفت؟", qAr = "ماذا تعلم الجندب؟", qEn = "What did the grasshopper learn?",
                optionsFa = listOf("فقط بازی کند", "کار و بازی هر دو لازم‌اند", "هرگز غذا نخورد"), optionsAr = listOf("أن يلعب فقط", "أن العمل واللعب كلاهما ضروري", "ألا يأكل أبداً"), optionsEn = listOf("To only play", "Both work and play are needed", "To never eat"),
                answer = 1,
            ),
        ),
    ),
    Story(
        id = "rabbit",
        band = StoryBand.MIDDLE,
        emoji = "🐰",
        titleFa = "خرگوش باهوش و شیر",
        titleAr = "الأرنب الذكي والأسد",
        titleEn = "The Clever Rabbit and the Lion",
        chapters = listOf(
            StoryChapter(
                fa = "در جنگلی سرسبز، شیری قوی زندگی می‌کرد که همه حیوانات از او می‌ترسیدند. یک روز خرگوش کوچکی گفت: من نقشه‌ای دارم! خرگوش نزد شیر رفت و گفت: شیر دیگری در چاه زندگی می‌کند و می‌گوید از تو قوی‌تر است! شیر عصبانی شد و به چاه دوید. در آب چاه، عکس خودش را دید و فکر کرد شیر دیگری است. شیر با خشم به داخل چاه پرید و دیگر برنگشت. حیوانات خوشحال شدند و از خرگوش باهوش تشکر کردند.",
                ar = "في غابة خضراء، كان يعيش أسد قوي يخاف منه كل الحيوانات. في أحد الأيام قال أرنب صغير: لدي خطة! ذهب الأرنب إلى الأسد وقال: هناك أسد آخر يعيش في البئر ويقول إنه أقوى منك! غضب الأسد وركض إلى البئر. رأى صورته في ماء البئر وظن أنه أسد آخر. قفز الأسد بغضب داخل البئر ولم يعد أبداً. فرحت الحيوانات وشكرت الأرنب الذكي.",
                en = "In a green forest, there lived a strong lion that all the animals feared. One day a little rabbit said: I have a plan! The rabbit went to the lion and said: Another lion lives in the well and says he is stronger than you! The lion became angry and ran to the well. In the water of the well, he saw his own reflection and thought it was another lion. The lion jumped angrily into the well and never came back. The animals were happy and thanked the clever rabbit.",
            ),
        ),
        questions = listOf(
            StoryQuestion(
                qFa = "خرگوش به شیر چه گفت؟", qAr = "ماذا قال الأرنب للأسد؟", qEn = "What did the rabbit tell the lion?",
                optionsFa = listOf("شیر دیگری در چاه است", "باران می‌آید", "غذا آماده است"), optionsAr = listOf("هناك أسد آخر في البئر", "المطر قادم", "الطعام جاهز"), optionsEn = listOf("Another lion lives in the well", "Rain is coming", "Food is ready"),
                answer = 0,
            ),
            StoryQuestion(
                qFa = "شیر در چاه چه دید؟", qAr = "ماذا رأى الأسد في البئر؟", qEn = "What did the lion see in the well?",
                optionsFa = listOf("ماهی", "عکس خودش", "خرگوش"), optionsAr = listOf("سمكة", "صورته", "أرنباً"), optionsEn = listOf("A fish", "His own reflection", "A rabbit"),
                answer = 1,
            ),
            StoryQuestion(
                qFa = "حیوانات از چه چیزی خوشحال شدند؟", qAr = "لماذا فرحت الحيوانات؟", qEn = "Why were the animals happy?",
                optionsFa = listOf("چون شیر رفت", "چون باران آمد", "چون بهار شد"), optionsAr = listOf("لأن الأسد ذهب", "لأن المطر جاء", "لأن الربيع جاء"), optionsEn = listOf("Because the lion was gone", "Because rain came", "Because spring came"),
                answer = 0,
            ),
        ),
    ),
    // ---------- LATER: grades 5-6 (2 chapters each) ----------
    Story(
        id = "star",
        band = StoryBand.LATER,
        emoji = "⭐",
        titleFa = "سفر ستاره کوچک",
        titleAr = "رحلة النجمة الصغيرة",
        titleEn = "The Little Star's Journey",
        chapters = listOf(
            StoryChapter(
                fa = "ستاره‌ای کوچک در آسمان زندگی می‌کرد. او هر شب می‌درخشید و به بچه‌های زمین لبخند می‌زد. یک شب، باد شدیدی وزید و ستاره کوچک از آسمان افتاد! او روی یک تپه سبز فرود آمد. ستاره کوچک ترسیده بود. او نمی‌دانست چطور به آسمان برگردد. در همان نزدیکی، پسری به نام امیر گم شده بود و راه خانه را پیدا نمی‌کرد.",
                ar = "كانت تعيش نجمة صغيرة في السماء. كل ليلة كانت تلمع وتبتسم لأطفال الأرض. في إحدى الليالي، هبّت ريح قوية وسقطت النجمة الصغيرة من السماء! هبطت على تلة خضراء. كانت النجمة الصغيرة خائفة. لم تكن تعرف كيف تعود إلى السماء. وفي مكان قريب، كان صبي اسمه أمير قد ضاع ولم يجد طريق العودة إلى بيته.",
                en = "A little star lived in the sky. Every night she shone and smiled at the children of the Earth. One night, a strong wind blew and the little star fell from the sky! She landed on a green hill. The little star was afraid. She did not know how to return to the sky. Nearby, a boy named Amir was lost and could not find his way home.",
            ),
            StoryChapter(
                fa = "ستاره کوچک نورش را روشن کرد تا امیر راه را ببیند. امیر گفت: وای، چه نور زیبایی! ستاره گفت: دنبال نور من بیا! امیر دنبال نور رفت و به خانه رسید. مادر امیر خوشحال شد و از ستاره تشکر کرد. همان شب، ماه به ستاره کمک کرد تا به آسمان برگردد. از آن شب، ستاره کوچک هر شب برای امیر چشمک می‌زد.",
                ar = "أضاءت النجمة الصغيرة نورها حتى يرى أمير الطريق. قال أمير: يا له من نور جميل! قالت النجمة: اتبع نوري! تبع أمير النور ووصل إلى بيته. فرحت أم أمير وشكرت النجمة. في تلك الليلة، ساعد القمر النجمة على العودة إلى السماء. ومنذ تلك الليلة، كانت النجمة الصغيرة تغمز لأمير كل ليلة.",
                en = "The little star lit up her light so Amir could see the way. Amir said: Wow, what a beautiful light! The star said: Follow my light! Amir followed the light and reached home. Amir's mother was happy and thanked the star. That same night, the moon helped the star return to the sky. From that night on, the little star winked at Amir every night.",
            ),
        ),
    ),
    Story(
        id = "library",
        band = StoryBand.LATER,
        emoji = "📚",
        titleFa = "راز کتابخانه قدیمی",
        titleAr = "سرّ المكتبة القديمة",
        titleEn = "The Secret of the Old Library",
        chapters = listOf(
            StoryChapter(
                fa = "لیلا و برادرش سام به کتابخانه قدیمی شهر رفتند. کتابخانه پر از کتاب‌های قدیمی و غبار بود. لیلا کتابی قرمز پیدا کرد. داخل کتاب، یک نقشه قدیمی بود! نقشه به باغی پنهان در پشت کتابخانه اشاره می‌کرد. بچه‌ها با هیجان نقشه را دنبال کردند. پشت کتابخانه، دری چوبی پیدا کردند که سال‌ها بسته بود.",
                ar = "ذهبت ليلى وأخوها سام إلى مكتبة المدينة القديمة. كانت المكتبة مليئة بالكتب القديمة والغبار. وجدت ليلى كتاباً أحمر. داخل الكتاب، كانت هناك خريطة قديمة! كانت الخريطة تشير إلى حديقة مخفية خلف المكتبة. تبع الأطفال الخريطة بحماس. خلف المكتبة، وجدوا باباً خشبياً كان مغلقاً منذ سنوات.",
                en = "Layla and her brother Sam went to the old library of the town. The library was full of old books and dust. Layla found a red book. Inside the book, there was an old map! The map pointed to a hidden garden behind the library. The children followed the map with excitement. Behind the library, they found a wooden door that had been closed for years.",
            ),
            StoryChapter(
                fa = "سام در را باز کرد. پشت در، باغی زیبا با گل‌های رنگارنگ بود! در وسط باغ، یک درخت بزرگ بود که رویش کتاب‌های کوچک آویزان بود. لیلا گفت: این باغ کتاب است! بچه‌ها تصمیم گرفتند راز باغ را با همه بچه‌های شهر در میان بگذارند. از آن روز، کتابخانه قدیمی دوباره شلوغ و پر از خنده بچه‌ها شد.",
                ar = "فتح سام الباب. خلف الباب، كانت هناك حديقة جميلة بزهور ملونة! في وسط الحديقة، كانت هناك شجرة كبيرة تتدلى منها كتب صغيرة. قالت ليلى: هذه حديقة الكتب! قرر الأطفال مشاركة سرّ الحديقة مع كل أطفال المدينة. ومنذ ذلك اليوم، أصبحت المكتبة القديمة مزدحمة ومليئة بضحك الأطفال مرة أخرى.",
                en = "Sam opened the door. Behind the door, there was a beautiful garden with colourful flowers! In the middle of the garden, there was a big tree with little books hanging from it. Layla said: This is the garden of books! The children decided to share the secret of the garden with all the children of the town. From that day on, the old library became busy and full of children's laughter again.",
            ),
        ),
    ),
    Story(
        id = "sail",
        band = StoryBand.LATER,
        emoji = "⛵",
        titleFa = "امیر و قایق شجاع",
        titleAr = "أمير والقارب الشجاع",
        titleEn = "Amir and the Brave Little Boat",
        chapters = listOf(
            StoryChapter(
                fa = "امیر پسری بود که عاشق دریا بود. او با چوب و پارچه، قایقی کوچک ساخت و نامش را شجاع گذاشت. یک روز صبح، امیر قایقش را به رودخانه برد. ناگهان باد شدیدی وزید و قایق به وسط رودخانه رفت! امیر ترسید، اما یاد حرف پدرش افتاد: شجاع باش و آرام بمان. او طناب قایق را محکم گرفت و با صبر، قایق را به ساحل برگرداند.",
                ar = "كان أمير صبياً يحب البحر. صنع قارباً صغيراً من الخشب والقماش وسمّاه الشجاع. في صباح أحد الأيام، أخذ أمير قاربه إلى النهر. فجأة هبّت ريح قوية وذهب القارب إلى وسط النهر! خاف أمير، لكنه تذكر كلام والده: كن شجاعاً وابقَ هادئاً. أمسك حبل القارب بقوة وبصبر، وأعاد القارب إلى الشاطئ.",
                en = "Amir was a boy who loved the sea. He built a little boat from wood and cloth and named it Brave. One morning, Amir took his boat to the river. Suddenly a strong wind blew and the boat went to the middle of the river! Amir was afraid, but he remembered his father's words: Be brave and stay calm. He held the boat's rope tightly and, with patience, brought the boat back to the shore.",
            ),
            StoryChapter(
                fa = "وقتی امیر به ساحل رسید، دوستش حسن را دید که قایقش گیر کرده بود. امیر گفت: نترس، کمکت می‌کنم! آن‌ها با هم طناب را کشیدند و قایق حسن را هم نجات دادند. حسن گفت: تو واقعاً شجاعی، امیر! از آن روز، امیر و حسن هر هفته با هم به رودخانه می‌رفتند و قایق‌رانی می‌کردند.",
                ar = "عندما وصل أمير إلى الشاطئ، رأى صديقه حسن وقاربه عالق. قال أمير: لا تخف، سأساعدك! سحبا الحبل معاً وأنقذا قارب حسن أيضاً. قال حسن: أنت شجاع حقاً يا أمير! ومنذ ذلك اليوم، كان أمير وحسن يذهبان معاً إلى النهر كل أسبوع ويبحران.",
                en = "When Amir reached the shore, he saw his friend Hassan whose boat was stuck. Amir said: Do not be afraid, I will help you! Together they pulled the rope and rescued Hassan's boat too. Hassan said: You are really brave, Amir! From that day on, Amir and Hassan went to the river together every week and sailed their boats.",
            ),
        ),
    ),
)

/** All stories: the core set plus the extra library in StoriesMore.kt. */
val stories: List<Story> = coreStories + extraStories + extraStories2
