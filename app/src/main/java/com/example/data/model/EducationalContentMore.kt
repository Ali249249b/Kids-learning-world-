package com.example.data.model

import androidx.compose.ui.graphics.Color

object EducationalContentMore {

    val colorsList: List<ColorItem> = listOf(
        ColorItem("red", "Red", "لال", Color(0xFFE53935), "Apple", "سیب", "🍎"),
        ColorItem("blue", "Blue", "نیلا", Color(0xFF1E88E5), "Sky", "آسمان", "☁️"),
        ColorItem("yellow", "Yellow", "پیلا", Color(0xFFFDD835), "Sun", "سورج", "☀️"),
        ColorItem("green", "Green", "سبز", Color(0xFF43A047), "Leaf", "پتہ", "🌿"),
        ColorItem("orange", "Orange", "نارنجی", Color(0xFFFB8C00), "Orange", "مالٹا", "🍊"),
        ColorItem("purple", "Purple", "جامنی", Color(0xFF8E24AA), "Grapes", "انگور", "🍇"),
        ColorItem("pink", "Pink", "گلابی", Color(0xFFEC407A), "Flower", "پھول", "🌸"),
        ColorItem("brown", "Brown", "بھورا", Color(0xFF8D6E63), "Bear", "ریچھ", "🐻"),
        ColorItem("black", "Black", "کالا", Color(0xFF263238), "Night", "رات", "🌑"),
        ColorItem("white", "White", "سفید", Color(0xFFF5F5F5), "Cloud", "بادل", "🤍"),
        ColorItem("teal", "Teal", "فیروزی", Color(0xFF00897B), "Ocean", "سمندر", "🌊"),
        ColorItem("gold", "Gold", "سنہرا", Color(0xFFFFB300), "Star", "ستارہ", "⭐")
    )

    val shapesList: List<ShapeItem> = listOf(
        ShapeItem("circle", "Circle", "دائرہ", "Round • 0 Corners", Shape3DType.SPHERE, Color(0xFFE53935), "Ball", "گیند"),
        ShapeItem("square", "Square", "مربع", "4 Equal Sides", Shape3DType.CUBE, Color(0xFF1E88E5), "Gift Box", "ڈبہ"),
        ShapeItem("triangle", "Triangle", "مثلث", "3 Sides", Shape3DType.PYRAMID, Color(0xFFFFB300), "Mountain", "پہاڑ"),
        ShapeItem("rectangle", "Rectangle", "مستطیل", "4 Sides • Long", Shape3DType.CYLINDER, Color(0xFF43A047), "Book", "کتاب"),
        ShapeItem("star", "Star", "ستارہ", "5 Bright Points", Shape3DType.STAR, Color(0xFFFF8F00), "Night Sky", "آسمان"),
        ShapeItem("heart", "Heart", "دل", "Kindness Shape", Shape3DType.HEART, Color(0xFFEC407A), "Love", "محبت"),
        ShapeItem("diamond", "Diamond", "ہیرا", "4 Slanted Sides", Shape3DType.DIAMOND, Color(0xFF8E24AA), "Kite", "پتنگ"),
        ShapeItem("oval", "Oval", "بیضوی", "Egg Shape", Shape3DType.OVAL, Color(0xFF00897B), "Egg", "انڈا"),
        ShapeItem("pentagon", "Pentagon", "پنج گوشہ", "5 Sides", Shape3DType.PENTAGON, Color(0xFF3949AB), "House", "گھر")
    )

    val animalsList: List<AnimalItem> = listOf(
        AnimalItem("cat", AnimalGroup.DOMESTIC, "Cat", "بلی", "Meow Meow", "میاؤں میاؤں", "Cats love to purr and nap in warm sunshine.", "بلی ایک پیارا اور صاف ستھرا پالتو جانور ہے۔", "🐱", "cat", Color(0xFFFF8A65)),
        AnimalItem("dog", AnimalGroup.DOMESTIC, "Dog", "کتا", "Woof Woof", "بھاؤ بھاؤ", "Dogs are loyal friends who love to play.", "کتا وفادار اور ہوشیار جانور ہے۔", "🐶", "dog", Color(0xFFA1887F)),
        AnimalItem("cow", AnimalGroup.DOMESTIC, "Cow", "گائے", "Moo Moo", "ماں ماں", "Cows give us fresh healthy milk.", "گائے ہمیں تازہ دودھ دیتی ہے۔", "🐮", "cow", Color(0xFF81C784)),
        AnimalItem("sheep", AnimalGroup.DOMESTIC, "Sheep", "بھیڑ", "Baa Baa", "میں میں", "Sheep have soft fluffy wool.", "بھیڑ کی اون سے گرم کپڑے بنتے ہیں۔", "🐑", "sheep", Color(0xFF90CAF9)),
        AnimalItem("lion", AnimalGroup.WILD, "Lion", "شیر", "Roar!", "دھاڑ!", "Lions are called the brave kings of the meadow.", "شیر بہت طاقتور اور بہادر جانور ہے۔", "🦁", "lion", Color(0xFFFFB74D)),
        AnimalItem("elephant", AnimalGroup.WILD, "Elephant", "ہاتھی", "Trumpet!", "چنگھاڑ!", "Elephants have long trunks to drink water.", "ہاتھی کی لمبی سونڈ اور بڑے کان ہوتے ہیں۔", "🐘", "elephant", Color(0xFF90A4AE)),
        AnimalItem("monkey", AnimalGroup.WILD, "Monkey", "بندر", "Ooh Aah!", "چیخ!", "Monkeys love swinging and eating bananas.", "بندر درختوں پر اچھلتا ہے اور کیلے کھاتا ہے۔", "🐵", "bird", Color(0xFFCE93D8)),
        AnimalItem("panda", AnimalGroup.WILD, "Panda", "پانڈا", "Munch!", "چپ!", "Pandas love eating green bamboo leaves.", "پانڈا بانس کے پتے بڑے شوق سے کھاتا ہے۔", "🐼", "sheep", Color(0xFF4DB6AC)),
        AnimalItem("duck", AnimalGroup.BIRDS, "Duck", "بطخ", "Quack Quack", "کویک کویک", "Ducks love swimming happily in ponds.", "بطخ پانی میں شوق سے تیرتی ہے۔", "🦆", "duck", Color(0xFFFFD54F)),
        AnimalItem("owl", AnimalGroup.BIRDS, "Owl", "الو", "Hoo Hoo", "ہو ہو", "Owls have big bright eyes for seeing at night.", "الو کی آنکھیں بہت بڑی اور تیز ہوتی ہیں۔", "🦉", "owl", Color(0xFFBCAAA4)),
        AnimalItem("rooster", AnimalGroup.BIRDS, "Rooster", "مرغا", "Cock-a-doodle!", "ککڑوں کوں!", "Roosters wake everyone up at sunrise.", "مرغا صبح سویرے بانگ دیتا ہے۔", "🐓", "rooster", Color(0xFFEF9A9A)),
        AnimalItem("parrot", AnimalGroup.BIRDS, "Parrot", "طوطا", "Squawk!", "ٹیں ٹیں!", "Parrots can copy funny words and sounds!", "طوطا انسانوں کی آواز کی نقل کر سکتا ہے۔", "🦜", "bird", Color(0xFF66BB6A)),
        AnimalItem("bee", AnimalGroup.INSECTS, "Honeybee", "شہد کی مکھی", "Buzz Buzz", "بھنبھناہٹ", "Bees make sweet yummy honey from flowers.", "شہد کی مکھی پھولوں سے میٹھا شہد بناتی ہے۔", "🐝", "bee", Color(0xFFFFCA28)),
        AnimalItem("butterfly", AnimalGroup.INSECTS, "Butterfly", "تتلی", "Flutter!", "اڑان!", "Butterflies start as tiny caterpillars.", "تتلی رنگ برنگے پروں سے پھولوں پر اڑتی ہے۔", "🦋", "bird", Color(0xFFBA68C8)),
        AnimalItem("frog", AnimalGroup.WILD, "Frog", "مینڈک", "Ribbit!", "ٹراں ٹراں!", "Frogs can hop on land and swim in water.", "مینڈک خشکی اور پانی دونوں میں رہتا ہے۔", "🐸", "frog", Color(0xFF81C784)),
        AnimalItem("ant", AnimalGroup.INSECTS, "Ant", "چیونٹی", "Tap Tap", "ٹپ ٹپ", "Ants work together as a super team!", "چیونٹیاں مل جل کر محنت کرتی ہیں۔", "🐜", "bee", Color(0xFFEF5350))
    )

    val islamicLessons: List<IslamicLessonItem> = listOf(
        // Kalimas
        IslamicLessonItem(
            id = "kalima_1",
            section = IslamicSection.KALIMA,
            titleEn = "First Kalima (Tayyibah)",
            titleUr = "پہلا کلمہ طیبہ",
            arabicText = "لَا إِلٰهَ إِلَّا اللهُ مُحَمَّدٌ رَّسُوْلُ اللهِ",
            bodyUr = "اللہ کے سوا کوئی معبود نہیں، حضرت محمد ﷺ اللہ کے رسول ہیں۔",
            bodyEn = "There is no god worthy of worship except Allah, and Muhammad (peace be upon him) is the Messenger of Allah.",
            iconEmoji = "🌙"
        ),
        IslamicLessonItem(
            id = "kalima_2",
            section = IslamicSection.KALIMA,
            titleEn = "Second Kalima (Shahadah)",
            titleUr = "دوسرا کلمہ شہادت",
            arabicText = "أَشْهَدُ أَنْ لَّا إِلٰهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيْكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُوْلُهُ",
            bodyUr = "میں گواہی دیتا ہوں کہ اللہ کے سوا کوئی معبود نہیں وہ اکیلا ہے اس کا کوئی شریک نہیں اور میں گواہی دیتا ہوں کہ حضرت محمد ﷺ اس کے بندے اور رسول ہیں۔",
            bodyEn = "I bear witness that none deserves worship except Allah alone, with no partner, and I bear witness that Muhammad (peace be upon him) is His servant and Messenger.",
            iconEmoji = "✨"
        ),
        IslamicLessonItem(
            id = "kalima_3",
            section = IslamicSection.KALIMA,
            titleEn = "Third Kalima (Tamjeed)",
            titleUr = "تیسرا کلمہ تمجید",
            arabicText = "سُبْحَانَ اللهِ وَالْحَمْدُ لِلّٰهِ وَلَا إِلٰهَ إِلَّا اللهُ وَاللهُ أَكْبَرُ وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللهِ الْعَلِيِّ الْعَظِيْمِ",
            bodyUr = "اللہ پاک ہے، سب تعریف اللہ کے لیے ہے، اللہ کے سوا کوئی معبود نہیں اور اللہ سب سے بڑا ہے۔ گناہوں سے بچنے کی طاقت اور نیکی کرنے کی قوت اللہ ہی کی طرف سے ہے جو بہت بلند اور عظمت والا ہے۔",
            bodyEn = "Glory be to Allah, all praise is for Allah, none deserves worship except Allah, and Allah is the Greatest. There is no power and no strength except with Allah, the Most High, the Most Great.",
            iconEmoji = "🕌"
        ),
        IslamicLessonItem(
            id = "kalima_4",
            section = IslamicSection.KALIMA,
            titleEn = "Fourth Kalima (Tawheed)",
            titleUr = "چوتھا کلمہ توحید",
            arabicText = "لَا إِلٰهَ إِلَّا اللهُ وَحْدَهُ لَا شَرِيْكَ لَهُ لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِيْ وَيُمِيْتُ وَهُوَ حَيٌّ لَّا يَمُوْتُ أَبَدًا أَبَدًا ذُو الْجَلَالِ وَالْإِكْرَامِ بِيَدِهِ الْخَيْرُ وَهُوَ عَلٰى كُلِّ شَيْءٍ قَدِيْرٌ",
            bodyUr = "اللہ کے سوا کوئی معبود نہیں، وہ اکیلا ہے، اس کا کوئی شریک نہیں۔ اسی کی بادشاہی ہے اور اسی کے لیے سب تعریف ہے۔ وہی زندگی اور موت دیتا ہے اور ہر چیز پر قادر ہے۔",
            bodyEn = "There is no god but Allah alone, with no partner. His is the kingdom and all praise. He gives life and death, and He has power over all things.",
            iconEmoji = "☝️"
        ),
        IslamicLessonItem(
            id = "kalima_5",
            section = IslamicSection.KALIMA,
            titleEn = "Fifth Kalima (Istighfar)",
            titleUr = "پانچواں کلمہ استغفار",
            arabicText = "أَسْتَغْفِرُ اللهَ رَبِّيْ مِنْ كُلِّ ذَنْبٍ أَذْنَبْتُهُ عَمَدًا أَوْ خَطَأً سِرًّا أَوْ عَلَانِيَةً وَّأَتُوْبُ إِلَيْهِ مِنَ الذَّنْبِ الَّذِيْ أَعْلَمُ وَمِنَ الذَّنْبِ الَّذِيْ لَا أَعْلَمُ إِنَّكَ أَنْتَ عَلَّامُ الْغُيُوْبِ وَسَتَّارُ الْعُيُوْبِ وَغَفَّارُ الذُّنُوْبِ وَلَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللهِ الْعَلِيِّ الْعَظِيْمِ",
            bodyUr = "میں اپنے رب اللہ سے ہر گناہ کی معافی مانگتا ہوں اور اسی کی طرف توبہ کرتا ہوں۔",
            bodyEn = "I ask Allah, my Lord, to forgive every sin, and I turn to Him in repentance.",
            iconEmoji = "🤲"
        ),
        IslamicLessonItem(
            id = "kalima_6",
            section = IslamicSection.KALIMA,
            titleEn = "Sixth Kalima (Radd e Kufr)",
            titleUr = "چھٹا کلمہ ردِ کفر",
            arabicText = "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنْ أَنْ أُشْرِكَ بِكَ شَيْئًا وَّأَنَا أَعْلَمُ بِهِ وَأَسْتَغْفِرُكَ لِمَا لَا أَعْلَمُ بِهِ تُبْتُ عَنْهُ وَتَبَرَّأْتُ مِنَ الْكُفْرِ وَالشِّرْكِ وَالْكِذْبِ وَالْغِيْبَةِ وَالْبِدْعَةِ وَالنَّمِيْمَةِ وَالْفَوَاحِشِ وَالْبُهْتَانِ وَالْمَعَاصِيْ كُلِّهَا وَأَسْلَمْتُ وَأَقُوْلُ لَا إِلٰهَ إِلَّا اللهُ مُحَمَّدٌ رَّسُوْلُ اللهِ",
            bodyUr = "اے اللہ! میں تیری پناہ مانگتا ہوں کہ جان بوجھ کر کسی کو تیرا شریک بناؤں، اور جو نادانی میں ہوا اس کی معافی مانگتا ہوں۔ میں ہر برائی سے توبہ کرتا ہوں۔",
            bodyEn = "O Allah, I seek refuge in You from knowingly joining any partner with You, and I ask forgiveness for what I do not know. I turn away from all wrong.",
            iconEmoji = "🛡️"
        ),
        // Daily Duas
        IslamicLessonItem(
            id = "dua_eat",
            section = IslamicSection.DUA,
            titleEn = "Before Eating",
            titleUr = "کھانے سے پہلے کی دعا",
            arabicText = "بِسْمِ اللهِ وَعَلٰى بَرَكَةِ اللهِ",
            bodyUr = "میں اللہ کے نام اور اللہ کی برکت کے ساتھ شروع کرتا ہوں۔",
            bodyEn = "In the name of Allah and with the blessings of Allah.",
            iconEmoji = "🍎"
        ),
        IslamicLessonItem(
            id = "dua_after_eat",
            section = IslamicSection.DUA,
            titleEn = "After Eating",
            titleUr = "کھانے کے بعد کی دعا",
            arabicText = "الْحَمْدُ لِلّٰهِ الَّذِيْ أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مِنَ الْمُسْلِمِيْنَ",
            bodyUr = "سب تعریف اللہ کے لیے جس نے ہمیں کھلایا، پلایا اور مسلمان بنایا۔",
            bodyEn = "All praise is for Allah who fed us, gave us drink, and made us Muslims.",
            iconEmoji = "🤲"
        ),
        IslamicLessonItem(
            id = "dua_knowledge",
            section = IslamicSection.DUA,
            titleEn = "For Knowledge",
            titleUr = "علم میں اضافے کی دعا",
            arabicText = "رَبِّ زِدْنِيْ عِلْمًا",
            bodyUr = "اے میرے رب! میرے علم میں اضافہ فرما۔",
            bodyEn = "O my Lord, increase me in knowledge.",
            iconEmoji = "📚"
        ),
        IslamicLessonItem(
            id = "dua_sleep",
            section = IslamicSection.DUA,
            titleEn = "Before Sleeping",
            titleUr = "سونے سے پہلے کی دعا",
            arabicText = "اَللّٰهُمَّ بِاسْمِكَ أَمُوْتُ وَأَحْيَا",
            bodyUr = "اے اللہ! میں تیرے نام کے ساتھ مرتا (سوتا) اور جیتا (جاگتا) ہوں۔",
            bodyEn = "O Allah, in Your name I sleep and I wake up.",
            iconEmoji = "🌟"
        ),
        IslamicLessonItem(
            id = "dua_thanks",
            section = IslamicSection.DUA,
            titleEn = "Saying Thank You",
            titleUr = "شکر ادا کرنا",
            arabicText = "اَلْحَمْدُ لِلّٰهِ / جَزَاكَ اللهُ خَيْرًا",
            bodyUr = "جب کوئی اچھی چیز ملے تو الحمد للہ اور شکریہ کے لیے جزاک اللہ خیر کہیں۔",
            bodyEn = "Say Alhamdulillah to thank Allah and JazakAllah Khair to thank someone kindly.",
            iconEmoji = "💛"
        ),
        IslamicLessonItem(
            id = "dua_wake",
            section = IslamicSection.DUA,
            titleEn = "After Waking Up",
            titleUr = "جاگنے کی دعا",
            arabicText = "اَلْحَمْدُ لِلّٰهِ الَّذِيْ أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُوْرُ",
            bodyUr = "سب تعریف اللہ کے لیے جس نے ہمیں مرنے (سونے) کے بعد زندہ کیا، اور اسی کی طرف لوٹنا ہے۔",
            bodyEn = "All praise is for Allah who gave us life after sleep, and to Him we return.",
            iconEmoji = "🌅"
        ),
        IslamicLessonItem(
            id = "dua_leave_home",
            section = IslamicSection.DUA,
            titleEn = "Leaving Home",
            titleUr = "گھر سے نکلنے کی دعا",
            arabicText = "بِسْمِ اللهِ تَوَكَّلْتُ عَلَى اللهِ لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللهِ",
            bodyUr = "اللہ کے نام سے، میں نے اللہ پر بھروسہ کیا، گناہ سے بچنے اور نیکی کی طاقت اللہ ہی سے ہے۔",
            bodyEn = "In the name of Allah, I trust in Allah. There is no power or strength except through Allah.",
            iconEmoji = "🚪"
        ),
        IslamicLessonItem(
            id = "dua_washroom",
            section = IslamicSection.DUA,
            titleEn = "Entering the Washroom",
            titleUr = "بیت الخلا جانے کی دعا",
            arabicText = "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنَ الْخُبُثِ وَالْخَبَائِثِ",
            bodyUr = "اے اللہ! میں ناپاک جنوں سے تیری پناہ مانگتا ہوں۔",
            bodyEn = "O Allah, I seek refuge in You from evil and unclean spirits.",
            iconEmoji = "🚿"
        ),
        // Good Manners
        IslamicLessonItem(
            id = "manner_parents",
            section = IslamicSection.MANNERS,
            titleEn = "Respect Your Parents",
            titleUr = "والدین کا احترام",
            arabicText = "رَبِّ ارْحَمْهُمَا",
            bodyUr = "امی اور ابو سے ہمیشہ نرم آواز اور محبت سے بات کریں، ان کا کہا مانیں اور ان کے لیے دعا کریں۔",
            bodyEn = "Always speak gently and kindly to Mom and Dad, listen to them, and make dua for them.",
            iconEmoji = "👨‍👩‍👧"
        ),
        IslamicLessonItem(
            id = "manner_truth",
            section = IslamicSection.MANNERS,
            titleEn = "Always Speak the Truth",
            titleUr = "ہمیشہ سچ بولنا",
            bodyUr = "سچ بولنے سے اللہ خوش ہوتا ہے اور سب لوگ آپ پر بھروسہ کرتے ہیں۔",
            bodyEn = "Speaking the truth makes Allah happy and builds trust with everyone around you.",
            iconEmoji = "💎"
        ),
        IslamicLessonItem(
            id = "manner_kindness",
            section = IslamicSection.MANNERS,
            titleEn = "Be Kind & Share",
            titleUr = "مہربانی اور بانٹنا",
            bodyUr = "دوستوں، جانوروں اور پرندوں کے ساتھ نرمی سے پیش آئیں اور اپنی چیزیں بانٹیں۔",
            bodyEn = "Be gentle with friends, animals, and birds, and happily share with others.",
            iconEmoji = "🕊️"
        ),
        // Stories
        IslamicLessonItem(
            id = "story_thirsty_bird",
            section = IslamicSection.STORIES,
            titleEn = "The Kind Child & Sparrow",
            titleUr = "مہربان بچہ اور چڑیا",
            bodyUr = "گرمیوں کے ایک دن علی نے دیکھا کہ ایک ننھی چڑیا پیاسی ہے۔ اس نے فوراً چھت پر صاف پانی کا پیالہ رکھا۔ چڑیا خوش ہو کر پانی پینے لگی۔ امی نے بتایا کہ پیاسے جانداروں کو پانی پلانا بہت بڑا صدقہ اور نیکی ہے۔",
            bodyEn = "One sunny afternoon, Ali noticed a tiny thirsty sparrow. He quickly placed a clean bowl of water in the shade. The sparrow happily drank and chirped! Mom smiled and told Ali that helping thirsty creatures is a wonderful act of charity.",
            moralUr = "سبق: جانوروں اور پرندوں پر رحم کرنا بہت بڑی نیکی ہے۔",
            moralEn = "Moral: Kindness to animals and birds brings great blessings.",
            iconEmoji = "🐦"
        ),
        IslamicLessonItem(
            id = "story_lost_coin",
            section = IslamicSection.STORIES,
            titleEn = "Ayesha's Honest Choice",
            titleUr = "عائشہ کی ایمانداری",
            bodyUr = "عائشہ کو اسکول کے صحن میں ایک چمکتی پنسل ملی۔ اس نے اسے اپنے بستے میں چھپانے کے بجائے فوراً استانی صاحبہ کو دے دیا۔ جس بچے کی پنسل تھی وہ بہت خوش ہوا اور سب نے عائشہ کی ایمانداری کی تعریف کی۔",
            bodyEn = "Ayesha found a shiny pencil in the school yard. Instead of hiding it in her bag, she gave it right to her teacher. The classmate who lost it smiled so brightly, and everyone praised Ayesha for her honesty.",
            moralUr = "سبق: ایمانداری ہمیں دل کی خوشی اور اللہ کی رضا دلاتی ہے۔",
            moralEn = "Moral: Honesty brings joy to our hearts and pleases Allah.",
            iconEmoji = "🌟"
        ),
        IslamicLessonItem(
            id = "story_greeting",
            section = IslamicSection.STORIES,
            titleEn = "The Gift of Salam",
            titleUr = "سلام کا خوبصورت تحفہ",
            bodyUr = "جب بھی علی گھر میں داخل ہوتا ہے تو مسکرا کر السلام علیکم کہتا ہے۔ دادا جان کہتے ہیں کہ سلام کہنا ایک پیاری دعا ہے جس سے گھر میں محبت اور برکت پھیلتی ہے۔",
            bodyEn = "Every time Ali enters home, he smiles warmly and says Assalamu Alaikum! Grandpa says salam is a lovely prayer wishing peace and blessings to everyone.",
            moralUr = "سبق: ملتے وقت مسکرا کر السلام علیکم کہیں۔",
            moralEn = "Moral: Always greet others warmly with peace and a smile.",
            iconEmoji = "🏡"
        ),
        IslamicLessonItem(
            id = "story_sharing",
            section = IslamicSection.STORIES,
            titleEn = "Sharing the Lunch",
            titleUr = "مل بانٹ کر کھانا",
            bodyUr = "علی نے دیکھا کہ اس کا دوست آج کھانا نہیں لایا۔ علی نے مسکرا کر اپنا آدھا پراٹھا اسے دے دیا۔ دونوں نے مل کر کھایا اور دونوں بہت خوش ہوئے۔",
            bodyEn = "Ali saw that his friend had no lunch. He smiled and shared half of his paratha. They ate together and both felt very happy.",
            iconEmoji = "🥪",
            moralUr = "سبق: مل بانٹ کر کھانے سے محبت بڑھتی ہے۔",
            moralEn = "Moral: Sharing makes friendships grow."
        ),
        IslamicLessonItem(
            id = "story_sorry",
            section = IslamicSection.STORIES,
            titleEn = "The Brave Sorry",
            titleUr = "معافی مانگنے کی ہمت",
            bodyUr = "عائشہ سے غلطی سے بھائی کا کھلونا ٹوٹ گیا۔ اس نے بات چھپائی نہیں، بلکہ کہا: مجھے معاف کر دو۔ بھائی مسکرایا اور دونوں نے مل کر کھلونا جوڑ لیا۔",
            bodyEn = "Ayesha broke her brother's toy by mistake. She did not hide it. She said sorry, he smiled, and they fixed it together.",
            iconEmoji = "🧸",
            moralUr = "سبق: غلطی مان لینا بہادری ہے۔",
            moralEn = "Moral: Saying sorry is brave."
        )
    )

    val badgesList: List<BadgeItem> = listOf(
        BadgeItem("first_star", "First Star", "پہلا ستارہ", "Earn your very first star", "اپنا پہلا ستارہ حاصل کریں", "⭐", Color(0xFFFFB300), targetStars = 1),
        BadgeItem("star_collector", "Star Explorer", "ستاروں کا دوست", "Collect 15 learning stars", "۱۵ ستارے اکٹھے کریں", "🌟", Color(0xFFFF8F00), targetStars = 15),
        BadgeItem("super_scholar", "Super Scholar", "شاندار طالب علم", "Collect 35 learning stars", "۳۵ ستارے اکٹھے کریں", "🏆", Color(0xFF7E57C2), targetStars = 35),
        BadgeItem("urdu_friend", "Urdu Friend", "اردو کا دوست", "Practice 5 Urdu letters", "۵ اردو حروف سیکھیں", "ا", Color(0xFF0F8B6D), requiredCategory = CategoryId.URDU_ALPHABET, requiredCount = 5),
        BadgeItem("abc_hero", "ABC Hero", "اے بی سی ہیرو", "Practice 5 English letters", "۵ انگریزی حروف سیکھیں", "🔤", Color(0xFF1E88E5), requiredCategory = CategoryId.ENGLISH_ALPHABET, requiredCount = 5),
        BadgeItem("math_whiz", "Number Whiz", "گنتی کا ماہر", "Finish 3 Math lessons", "۳ حساب کے سبق مکمل کریں", "➕", Color(0xFFFB8C00), requiredCategory = CategoryId.NUMBERS_MATH, requiredCount = 3),
        BadgeItem("color_artist", "Shape Artist", "اشکال کا فنکار", "Learn 4 Colors or Shapes", "۴ رنگ یا شکلیں سیکھیں", "🔶", Color(0xFFFF6B6B), requiredCategory = CategoryId.COLORS_SHAPES, requiredCount = 4),
        BadgeItem("animal_buddy", "Safari Buddy", "سفاری دوست", "Meet 4 Animals & Birds", "۴ جانوروں اور پرندوں کو جانیں", "🦁", Color(0xFF26A65B), requiredCategory = CategoryId.ANIMALS_BIRDS, requiredCount = 4),
        BadgeItem("kind_heart", "Kind Heart", "نرم دل", "Complete 3 Islamic lessons", "۳ اسلامی سبق سیکھیں", "🕌", Color(0xFF00897B), requiredCategory = CategoryId.ISLAMIC_LEARNING, requiredCount = 3),
        BadgeItem("memory_master", "Memory Ace", "تیز یادداشت", "Win 2 Memory Games", "۲ ذہنی کھیل جیتیں", "🃏", Color(0xFF8E24AA), requiredCategory = CategoryId.MEMORY_GAMES, requiredCount = 2),
        BadgeItem("puzzle_pro", "Puzzle Pro", "پہیلی ماہر", "Solve 2 Brain Puzzles", "۲ پہیلیاں حل کریں", "🧩", Color(0xFF3949AB), requiredCategory = CategoryId.BRAIN_PUZZLES, requiredCount = 2),
        BadgeItem("little_painter", "Little Painter", "ننھا مصور", "Save 1 Drawing", "۱ ڈرائنگ محفوظ کریں", "🎨", Color(0xFFEC407A), requiredCategory = CategoryId.DRAWING_COLORING, requiredCount = 1)
    )

    val coloringTemplates: List<ColoringTemplate> = listOf(
        ColoringTemplate("free", "Free Draw", "آزاد ڈرائنگ", "🖌️"),
        ColoringTemplate("star", "Star", "ستارہ", "⭐"),
        ColoringTemplate("masjid", "Masjid", "مسجد", "🕌"),
        ColoringTemplate("house", "House", "گھر", "🏠"),
        ColoringTemplate("flower", "Flower", "پھول", "🌸"),
        ColoringTemplate("butterfly", "Butterfly", "تتلی", "🦋"),
        ColoringTemplate("apple", "Apple", "سیب", "🍎"),
        ColoringTemplate("rocket", "Rocket", "راکٹ", "🚀")
    )
}
