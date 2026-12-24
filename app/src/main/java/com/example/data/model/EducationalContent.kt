package com.example.data.model

object EducationalContent {

    val urduAlphabet: List<UrduLetterItem> = listOf(
        UrduLetterItem(0, "ا", "الف", "Alif", "انار", "Pomegranate", "", "الف سے انار", "pomegranate"),
        UrduLetterItem(1, "آ", "الف مد آ", "Alif Madd Aa", "آم", "Mango", "🥭", "الف مد آ سے آم", "mango"),
        UrduLetterItem(2, "ب", "بے", "Bay", "بطخ", "Duck", "🦆", "بے سے بطخ", "duck"),
        UrduLetterItem(3, "پ", "پے", "Pay", "پتنگ", "Kite", "🪁", "پے سے پتنگ", "kite"),
        UrduLetterItem(4, "ت", "تے", "Tay", "تتلی", "Butterfly", "🦋", "تے سے تتلی", "butterfly"),
        UrduLetterItem(5, "ٹ", "ٹے", "Ttay", "ٹماٹر", "Tomato", "🍅", "ٹے سے ٹماٹر", "tomato"),
        UrduLetterItem(6, "ث", "ثے", "Say", "ثمر", "Fruit", "", "ثے سے ثمر", "fruit_basket"),
        UrduLetterItem(7, "ج", "جیم", "Jeem", "جہاز", "Airplane", "✈️", "جیم سے جہاز", "airplane"),
        UrduLetterItem(8, "چ", "چے", "Chay", "چاند", "Moon", "🌙", "چے سے چاند", "moon"),
        UrduLetterItem(9, "ح", "حے", "Hay", "حلوہ", "Halwa", "🍮", "حے سے حلوہ", "halwa"),
        UrduLetterItem(10, "خ", "خے", "Khay", "خرگوش", "Rabbit", "🐰", "خے سے خرگوش", "rabbit"),
        UrduLetterItem(11, "د", "دال", "Daal", "درخت", "Tree", "🌳", "دال سے درخت", "tree"),
        UrduLetterItem(12, "ڈ", "ڈال", "Ddaal", "ڈبہ", "Box", "📦", "ڈال سے ڈبہ", "box"),
        UrduLetterItem(13, "ذ", "ذال", "Zaal", "ذخیرہ", "Treasure", "💎", "ذال سے ذخیرہ", "treasure"),
        UrduLetterItem(14, "ر", "رے", "Ray", "ریل", "Train", "🚂", "رے سے ریل", "train"),
        UrduLetterItem(15, "ڑ", "ڑے", "Rray", "پہاڑ", "Mountain", "⛰️", "ڑے پہاڑ میں آتا ہے", "mountain"),
        UrduLetterItem(16, "ز", "زے", "Zay", "زیبرا", "Zebra", "🦓", "زے سے زیبرا", "zebra"),
        UrduLetterItem(17, "ژ", "ژے", "Zhay", "ژالہ", "Hailstone", "🌨️", "ژے سے ژالہ", "hailstone"),
        UrduLetterItem(18, "س", "سین", "Seen", "سیب", "Apple", "🍎", "سین سے سیب", "apple"),
        UrduLetterItem(19, "ش", "شین", "Sheen", "شیر", "Lion", "🦁", "شین سے شیر", "lion"),
        UrduLetterItem(20, "ص", "صاد", "Swaad", "صابن", "Soap", "🧼", "صاد سے صابن", "soap"),
        UrduLetterItem(21, "ض", "ضاد", "Zwaad", "ضیافت", "Feast", "🍽️", "ضاد سے ضیافت", "feast"),
        UrduLetterItem(22, "ط", "طوئے", "Toye", "طوطا", "Parrot", "🦜", "طوئے سے طوطا", "parrot"),
        UrduLetterItem(23, "ظ", "ظوئے", "Zoye", "ظرف", "Vessel", "🏺", "ظوئے سے ظرف", "vessel"),
        UrduLetterItem(24, "ع", "عین", "Ain", "عینک", "Glasses", "👓", "عین سے عینک", "glasses"),
        UrduLetterItem(25, "غ", "غین", "Ghain", "غبارہ", "Balloon", "🎈", "غین سے غبارہ", "balloon"),
        UrduLetterItem(26, "ف", "فے", "Fay", "فوارہ", "Fountain", "⛲", "فے سے فوارہ", "fountain"),
        UrduLetterItem(27, "ق", "قاف", "Qaaf", "قلم", "Pen", "🖊️", "قاف سے قلم", "pen"),
        UrduLetterItem(28, "ک", "کاف", "Kaaf", "کتاب", "Book", "📚", "کاف سے کتاب", "book"),
        UrduLetterItem(29, "گ", "گاف", "Gaaf", "گلاب", "Rose", "🌹", "گاف سے گلاب", "rose"),
        UrduLetterItem(30, "ل", "لام", "Laam", "لیموں", "Lemon", "🍋", "لام سے لیموں", "lemon"),
        UrduLetterItem(31, "م", "میم", "Meem", "مچھلی", "Fish", "🐟", "میم سے مچھلی", "fish"),
        UrduLetterItem(32, "ن", "نون", "Noon", "ناریل", "Coconut", "🥥", "نون سے ناریل", "coconut"),
        UrduLetterItem(33, "و", "واؤ", "Wao", "وردی", "Uniform", "👕", "واؤ سے وردی", "uniform"),
        UrduLetterItem(34, "ہ", "ہے", "Chhoti Hay", "ہاتھی", "Elephant", "🐘", "ہے سے ہاتھی", "elephant"),
        UrduLetterItem(35, "ھ", "دو چشمی ہے", "Do Chashmi Hay", "پھول", "Flower", "🌸", "دو چشمی ہے پھول میں آتا ہے", "flower"),
        UrduLetterItem(36, "ی", "چھوٹی یے", "Chhoti Yay", "یکا", "Carriage", "🛺", "چھوٹی یے سے یکا", "carriage"),
        UrduLetterItem(37, "ے", "بڑی یے", "Bari Yay", "تارے", "Stars", "⭐", "بڑی یے تارے میں آتی ہے", "stars")
    )

    val englishAlphabet: List<EnglishLetterItem> = listOf(
        EnglishLetterItem(0, 'A', 'a', "/æ/ as in Apple", "Apple", "سیب", "🍎"),
        EnglishLetterItem(1, 'B', 'b', "/b/ as in Ball", "Ball", "گیند", "⚽"),
        EnglishLetterItem(2, 'C', 'c', "/k/ as in Cat", "Cat", "بلی", "🐱"),
        EnglishLetterItem(3, 'D', 'd', "/d/ as in Duck", "Duck", "بطخ", "🦆"),
        EnglishLetterItem(4, 'E', 'e', "/ɛ/ as in Elephant", "Elephant", "ہاتھی", "🐘"),
        EnglishLetterItem(5, 'F', 'f', "/f/ as in Fish", "Fish", "مچھلی", "🐟"),
        EnglishLetterItem(6, 'G', 'g', "/ɡ/ as in Grapes", "Grapes", "انگور", "🍇"),
        EnglishLetterItem(7, 'H', 'h', "/h/ as in House", "House", "گھر", "🏠"),
        EnglishLetterItem(8, 'I', 'i', "/ɪ/ as in Ice cream", "Ice Cream", "آئس کریم", "🍦"),
        EnglishLetterItem(9, 'J', 'j', "/dʒ/ as in Juice", "Juice", "جوس", "🧃"),
        EnglishLetterItem(10, 'K', 'k', "/k/ as in Kite", "Kite", "پتنگ", "🪁"),
        EnglishLetterItem(11, 'L', 'l', "/l/ as in Lion", "Lion", "شیر", "🦁"),
        EnglishLetterItem(12, 'M', 'm', "/m/ as in Mango", "Mango", "آم", "🥭"),
        EnglishLetterItem(13, 'N', 'n', "/n/ as in Nest", "Nest", "گھونسلہ", "🪺"),
        EnglishLetterItem(14, 'O', 'o', "/ɒ/ as in Orange", "Orange", "مالٹا", "🍊"),
        EnglishLetterItem(15, 'P', 'p', "/p/ as in Panda", "Panda", "پانڈا", "🐼"),
        EnglishLetterItem(16, 'Q', 'q', "/kw/ as in Queen", "Queen", "ملکہ", "👑"),
        EnglishLetterItem(17, 'R', 'r', "/r/ as in Rainbow", "Rainbow", "قوسِ قزح", "🌈"),
        EnglishLetterItem(18, 'S', 's', "/s/ as in Sun", "Sun", "سورج", "☀️"),
        EnglishLetterItem(19, 'T', 't', "/t/ as in Tree", "Tree", "درخت", "🌳"),
        EnglishLetterItem(20, 'U', 'u', "/ʌ/ as in Umbrella", "Umbrella", "چھتری", "☂️"),
        EnglishLetterItem(21, 'V', 'v', "/v/ as in Van", "Van", "وین", "🚐"),
        EnglishLetterItem(22, 'W', 'w', "/w/ as in Watch", "Watch", "گھڑی", "⌚"),
        EnglishLetterItem(23, 'X', 'x', "/z/ as in Xylophone", "Xylophone", "زائلوفون", "🎵"),
        EnglishLetterItem(24, 'Y', 'y', "/j/ as in Yo-yo", "Yak", "یاک", "🐂"),
        EnglishLetterItem(25, 'Z', 'z', "/z/ as in Zebra", "Zebra", "زیبرا", "🦓")
    )

    private val enOnes = listOf(
        "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
        "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"
    )
    private val enTens = listOf("", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety")

    private val urNumbers1To20 = listOf(
        "", "ایک", "دو", "تین", "چار", "پانچ", "چھ", "سات", "آٹھ", "نو",
        "دس", "گیارہ", "بارہ", "تیرہ", "چودہ", "پندرہ", "سولہ", "سترہ", "اٹھارہ", "انیس", "بیس"
    )
    private val urTens = mapOf(
        20 to "بیس", 30 to "تیس", 40 to "چالیس", 50 to "پچاس",
        60 to "ساٹھ", 70 to "ستر", 80 to "اسی", 90 to "نوے", 100 to "سو"
    )
    private val urduDigitMap = mapOf(
        '0' to '۰', '1' to '۱', '2' to '۲', '3' to '۳', '4' to '۴',
        '5' to '۵', '6' to '۶', '7' to '۷', '8' to '۸', '9' to '۹'
    )

    fun toUrduDigits(num: Int): String = num.toString().map { urduDigitMap[it] ?: it }.joinToString("")

    fun numberWordEn(n: Int): String = when {
        n == 100 -> "One Hundred"
        n in 1..19 -> enOnes[n]
        n in 20..99 -> {
            val t = n / 10
            val o = n % 10
            if (o == 0) enTens[t] else "${enTens[t]}-${enOnes[o]}"
        }
        else -> n.toString()
    }

    fun numberWordUr(n: Int): String = when {
        n in 1..20 -> urNumbers1To20[n]
        urTens.containsKey(n) -> urTens[n] ?: toUrduDigits(n)
        n in 21..99 -> {
            val t = (n / 10) * 10
            val o = n % 10
            "${urTens[t] ?: ""} ${urNumbers1To20[o]}".trim()
        }
        else -> toUrduDigits(n)
    }

    val numbers1To100: List<NumberItem> = (1..100).map { n ->
        NumberItem(
            value = n,
            urduDigits = toUrduDigits(n),
            wordEn = numberWordEn(n),
            wordUr = numberWordUr(n)
        )
    }

    val praiseMessages: List<TeacherMessage> = listOf(
        TeacherMessage("Great job! You got it right!", "شاباش! آپ نے بالکل صحیح جواب دیا!", CharacterMood.HAPPY),
        TeacherMessage("MashaAllah! Super smart star!", "ماشاء اللہ! بہت خوب، آپ کمال ہیں!", CharacterMood.DANCING),
        TeacherMessage("Hooray! Keep shining bright!", "واہ! یونہی سیکھتے رہیں!", CharacterMood.JUMPING)
    )

    val retryMessages: List<TeacherMessage> = listOf(
        TeacherMessage("No worries! Let's try again!", "کوئی بات نہیں، دوبارہ کوشش کرتے ہیں!", CharacterMood.THINKING),
        TeacherMessage("Almost there! Look closely and try once more!", "بہت قریب ہیں! غور سے دیکھیں اور دوبارہ چنیں!", CharacterMood.TALKING)
    )
}
