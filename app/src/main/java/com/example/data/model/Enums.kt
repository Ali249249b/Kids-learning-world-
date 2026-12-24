package com.example.data.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.IndigoNight
import com.example.ui.theme.IslamicEmerald
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.RosePink
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.Tangerine
import com.example.ui.theme.TealOcean

enum class AppLanguage(val code: String, val labelEn: String, val labelUr: String) {
    URDU("ur", "Urdu (Pakistan)", "اردو (پاکستان)"),
    ENGLISH("en", "English", "English"),
    BILINGUAL("both", "Bilingual", "اردو + English");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.find { it.code == code } ?: BILINGUAL
    }
}

enum class VoiceGender(val code: String, val labelEn: String, val labelUr: String) {
    FEMALE("female", "Female Voice", "خاتون کی آواز"),
    MALE("male", "Male Voice", "مرد کی آواز");

    companion object {
        fun fromCode(code: String): VoiceGender =
            entries.find { it.code == code } ?: FEMALE
    }
}

enum class CharacterId(
    val id: String,
    val nameEn: String,
    val nameUr: String,
    val roleEn: String,
    val roleUr: String,
    val starsRequired: Int,
    val accentColor: Color,
    val secondaryColor: Color,
    val greetingEn: String,
    val greetingUr: String
) {
    ALI(
        id = "ali",
        nameEn = "Ali",
        nameUr = "علی",
        roleEn = "Friendly Boy",
        roleUr = "دوستانہ لڑکا",
        starsRequired = 0,
        accentColor = SkyBlue,
        secondaryColor = Color(0xFF64B5F6),
        greetingEn = "Assalamu Alaikum! I am Ali. Ready to play and learn?",
        greetingUr = "السلام علیکم! میں علی ہوں۔ کیا ہم کھیل کر سیکھیں؟"
    ),
    AYESHA(
        id = "ayesha",
        nameEn = "Ayesha",
        nameUr = "عائشہ",
        roleEn = "Cheerful Girl",
        roleUr = "خوش مزاج بچی",
        starsRequired = 0,
        accentColor = TealOcean,
        secondaryColor = Color(0xFFFFCA28),
        greetingEn = "Assalamu Alaikum! I am Ayesha. Let's learn something bright today!",
        greetingUr = "السلام علیکم! میں عائشہ ہوں۔ آج ہم مزے دار باتیں سیکھیں گے!"
    ),
    BOBO(
        id = "bobo",
        nameEn = "Bobo",
        nameUr = "بوبو",
        roleEn = "Cute Panda",
        roleUr = "پیارا پانڈا",
        starsRequired = 0,
        accentColor = MeadowGreen,
        secondaryColor = Color(0xFF37474F),
        greetingEn = "Hi friend! I am Bobo the panda. Let's clap and count together!",
        greetingUr = "ہیلو دوست! میں بوبو پانڈا ہوں۔ آؤ مل کر گنتی سیکھیں!"
    ),
    LEO(
        id = "leo",
        nameEn = "Leo",
        nameUr = "لیو",
        roleEn = "Baby Lion",
        roleUr = "ننھا شیر",
        starsRequired = 10,
        accentColor = Tangerine,
        secondaryColor = Color(0xFFFFE082),
        greetingEn = "Roar! Happy to see you! I am Leo, your brave buddy!",
        greetingUr = "آہا! میں لیو ہوں، آپ کا بہادر دوست!"
    ),
    HOOT(
        id = "hoot",
        nameEn = "Professor Hoot",
        nameUr = "پروفیسر ہوٹ",
        roleEn = "Wise Owl Teacher",
        roleUr = "سمجھدار الو استاد",
        starsRequired = 20,
        accentColor = RoyalPlum,
        secondaryColor = Color(0xFFD4A373),
        greetingEn = "Hoo-hoo! Welcome young scholar! Let's explore every world!",
        greetingUr = "خوش آمدید پیارے بچے! آج ہم نئے حروف سیکھیں گے!"
    );

    companion object {
        fun fromId(id: String): CharacterId =
            entries.find { it.id == id } ?: ALI
    }
}

enum class CharacterMood {
    IDLE,
    WALKING,
    JUMPING,
    DANCING,
    TALKING,
    HAPPY,
    SURPRISED,
    THINKING
}

enum class CategoryId(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val subtitleEn: String,
    val subtitleUr: String,
    val totalLessons: Int,
    val color: Color,
    val emoji: String,
    val route: ScreenRoute
) {
    URDU_ALPHABET("urdu", "Urdu Alphabet", "اردو حروف", "Alif to Yay + Trace", "الف تا ے اور لکھنا", 38, IslamicEmerald, "ا", ScreenRoute.UrduAlphabet),
    ENGLISH_ALPHABET("english", "English ABC", "انگریزی حروف", "A–Z Phonics & Match", "آواز اور الفاظ", 26, SkyBlue, "A", ScreenRoute.EnglishAlphabet),
    NUMBERS_MATH("numbers", "Numbers & Math", "گنتی اور حساب", "1–100, + and −", "۱ سے ۱۰۰ جمع تفریق", 20, Tangerine, "۱۲۳", ScreenRoute.NumbersMath),
    COLORS_SHAPES("colors", "Colors & Shapes", "رنگ اور اشکال", "3D Shapes & Colors", "رنگ اور تھری ڈی شکلیں", 12, BerryCoral, "◆", ScreenRoute.ColorsShapes),
    ANIMALS_BIRDS("animals", "Animals & Birds", "جانور اور پرندے", "Sounds & Quiz", "آوازیں اور پہچان", 16, MeadowGreen, "🦁", ScreenRoute.AnimalsBirds),
    ISLAMIC_LEARNING("islamic", "Islamic Learning", "اسلامی تعلیم", "Kalimas, Duas, Stories", "کلمے، دعائیں اور اخلاق", 14, IslamicEmerald, "🌙", ScreenRoute.IslamicLearning),
    MEMORY_GAMES("memory", "Memory Games", "ذہنی کھیل", "Match & Sequence", "کارڈ اور ترتیب", 6, RoyalPlum, "🃏", ScreenRoute.MemoryGames),
    BRAIN_PUZZLES("puzzles", "Brain Puzzles", "پہیلیاں", "Maze, Jigsaw & Patterns", "بھول بھلیاں اور پہیلی", 8, IndigoNight, "🧩", ScreenRoute.BrainPuzzles),
    DRAWING_COLORING("drawing", "Drawing & Art", "ڈرائنگ اور رنگ", "Paint & Save Art", "رنگ بھریں اور محفوظ کریں", 8, RosePink, "🎨", ScreenRoute.DrawingColoring);

    companion object {
        fun fromId(id: String): CategoryId =
            entries.find { it.id == id } ?: URDU_ALPHABET
    }
}

sealed interface ScreenRoute {
    data object Splash : ScreenRoute
    data object Welcome : ScreenRoute
    data object LanguageSelect : ScreenRoute
    data object CharacterSelect : ScreenRoute
    data object Home : ScreenRoute
    data object Categories : ScreenRoute\n    data object LearningVideos : ScreenRoute
    data object UrduAlphabet : ScreenRoute
    data object EnglishAlphabet : ScreenRoute
    data object NumbersMath : ScreenRoute
    data object ColorsShapes : ScreenRoute
    data object AnimalsBirds : ScreenRoute
    data object IslamicLearning : ScreenRoute
    data object MemoryGames : ScreenRoute
    data object BrainPuzzles : ScreenRoute
    data object DrawingColoring : ScreenRoute
    data object Rewards : ScreenRoute
    data object Progress : ScreenRoute
    data object ParentDashboard : ScreenRoute
    data object Settings : ScreenRoute
}
