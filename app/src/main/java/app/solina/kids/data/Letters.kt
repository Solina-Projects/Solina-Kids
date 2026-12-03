package app.solina.kids.data

/** One alphabet letter with a simple example word kids know. */
data class LetterItem(
    val letter: String,
    val word: String,
    /** Short pronunciation hint used for TextToSpeech (letter + word). */
    val speakText: String,
    /** Own picture; null = use the letter's picture (see letterEmoji). */
    val emoji: String? = null,
)

val persianLetters = listOf(
    LetterItem("ا", "اسب", "ا، اسب"),
    LetterItem("ب", "بابا", "ب، بابا"),
    LetterItem("پ", "پرنده", "پ، پرنده"),
    LetterItem("ت", "توپ", "ت، توپ"),
    LetterItem("ث", "ثمر", "ث، ثمر"),
    LetterItem("ج", "جوجه", "ج، جوجه"),
    LetterItem("چ", "چتر", "چ، چتر"),
    LetterItem("ح", "حلوا", "ح، حلوا"),
    LetterItem("خ", "خرگوش", "خ، خرگوش"),
    LetterItem("د", "دست", "د، دست"),
    LetterItem("ذ", "ذرت", "ذ، ذرت"),
    LetterItem("ر", "روباه", "ر، روباه"),
    LetterItem("ز", "زنبور", "ز، زنبور"),
    LetterItem("ژ", "ژاکت", "ژ، ژاکت"),
    LetterItem("س", "سیب", "س، سیب"),
    LetterItem("ش", "شیر", "ش، شیر"),
    LetterItem("ص", "صبح", "ص، صبح"),
    LetterItem("ض", "ضرب", "ض، ضرب"),
    LetterItem("ط", "طاووس", "ط، طاووس"),
    LetterItem("ظ", "ظرف", "ظ، ظرف"),
    LetterItem("ع", "عسل", "ع، عسل"),
    LetterItem("غ", "غروب", "غ، غروب"),
    LetterItem("ف", "فیل", "ف، فیل"),
    LetterItem("ق", "قورباغه", "ق، قورباغه"),
    LetterItem("ک", "کتاب", "ک، کتاب"),
    LetterItem("گ", "گربه", "گ، گربه"),
    LetterItem("ل", "لاک‌پشت", "ل، لاک‌پشت"),
    LetterItem("م", "مادر", "م، مادر"),
    LetterItem("ن", "نان", "ن، نان"),
    LetterItem("و", "وزغ", "و، وزغ"),
    LetterItem("ه", "هندوانه", "ه، هندوانه"),
    LetterItem("ی", "یخ", "ی، یخ"),
)

val arabicLetters = listOf(
    LetterItem("ا", "أسد", "ا، أسد"),
    LetterItem("ب", "بطة", "ب، بطة"),
    LetterItem("ت", "تفاح", "ت، تفاح"),
    LetterItem("ث", "ثعلب", "ث، ثعلب"),
    LetterItem("ج", "جمل", "ج، جمل"),
    LetterItem("ح", "حصان", "ح، حصان"),
    LetterItem("خ", "خبز", "خ، خبز"),
    LetterItem("د", "دب", "د، دب"),
    LetterItem("ذ", "ذئب", "ذ، ذئب"),
    LetterItem("ر", "رمان", "ر، رمان"),
    LetterItem("ز", "زهرة", "ز، زهرة"),
    LetterItem("س", "سمكة", "س، سمكة"),
    LetterItem("ش", "شمس", "ش، شمس"),
    LetterItem("ص", "صقر", "ص، صقر"),
    LetterItem("ض", "ضفدع", "ض، ضفدع"),
    LetterItem("ط", "طائر", "ط، طائر"),
    LetterItem("ظ", "ظبي", "ظ، ظبي"),
    LetterItem("ع", "عصفور", "ع، عصفور"),
    LetterItem("غ", "غزال", "غ، غزال"),
    LetterItem("ف", "فيل", "ف، فيل"),
    LetterItem("ق", "قمر", "ق، قمر"),
    LetterItem("ك", "كتاب", "ك، كتاب"),
    LetterItem("ل", "لبن", "ل، لبن"),
    LetterItem("م", "موز", "م، موز"),
    LetterItem("ن", "نحلة", "ن، نحلة"),
    LetterItem("ه", "هدية", "ه، هدية"),
    LetterItem("و", "وردة", "و، وردة"),
    LetterItem("ي", "يد", "ي، يد"),
)

val englishLetters = listOf(
    LetterItem("A", "Apple", "A, Apple"),
    LetterItem("B", "Ball", "B, Ball"),
    LetterItem("C", "Cat", "C, Cat"),
    LetterItem("D", "Dog", "D, Dog"),
    LetterItem("E", "Egg", "E, Egg"),
    LetterItem("F", "Fish", "F, Fish"),
    LetterItem("G", "Grape", "G, Grape"),
    LetterItem("H", "House", "H, House"),
    LetterItem("I", "Ice cream", "I, Ice cream"),
    LetterItem("J", "Juice", "J, Juice"),
    LetterItem("K", "Kite", "K, Kite"),
    LetterItem("L", "Lion", "L, Lion"),
    LetterItem("M", "Moon", "M, Moon"),
    LetterItem("N", "Nest", "N, Nest"),
    LetterItem("O", "Orange", "O, Orange"),
    LetterItem("P", "Pen", "P, Pen"),
    LetterItem("Q", "Queen", "Q, Queen"),
    LetterItem("R", "Rainbow", "R, Rainbow"),
    LetterItem("S", "Sun", "S, Sun"),
    LetterItem("T", "Tree", "T, Tree"),
    LetterItem("U", "Umbrella", "U, Umbrella"),
    LetterItem("V", "Violin", "V, Violin"),
    LetterItem("W", "Whale", "W, Whale"),
    LetterItem("X", "Xylophone", "X, Xylophone"),
    LetterItem("Y", "Yo-yo", "Y, Yo-yo"),
    LetterItem("Z", "Zebra", "Z, Zebra"),
)

fun lettersFor(language: AppLanguage): List<LetterItem> = when (language) {
    AppLanguage.FA -> persianLetters
    AppLanguage.AR -> arabicLetters
    AppLanguage.EN -> englishLetters
}
