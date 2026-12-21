package com.example.data.model

import androidx.compose.ui.graphics.Color

data class UrduLetterItem(
    val index: Int,
    val letter: String,
    val nameUr: String,
    val nameEn: String,
    val exampleWordUr: String,
    val exampleWordEn: String,
    val emoji: String,
    val spokenUr: String,
    val artworkKey: String,
    val spokenLetterUr: String = nameUr,
    val spokenWordUr: String = exampleWordUr
)

data class EnglishLetterItem(
    val index: Int,
    val upper: Char,
    val lower: Char,
    val phonics: String,
    val wordEn: String,
    val wordUr: String,
    val emoji: String
)

data class NumberItem(
    val value: Int,
    val urduDigits: String,
    val wordEn: String,
    val wordUr: String
)

data class ColorItem(
    val id: String,
    val nameEn: String,
    val nameUr: String,
    val color: Color,
    val exampleEn: String,
    val exampleUr: String,
    val emoji: String
)

enum class Shape3DType {
    SPHERE, CUBE, PYRAMID, CYLINDER, STAR, HEART, DIAMOND, OVAL, PENTAGON
}

data class ShapeItem(
    val id: String,
    val nameEn: String,
    val nameUr: String,
    val sidesLabel: String,
    val type: Shape3DType,
    val color: Color,
    val exampleEn: String,
    val exampleUr: String
)

enum class AnimalGroup(val labelEn: String, val labelUr: String) {
    DOMESTIC("Domestic", "پالتو"),
    WILD("Wild", "جنگلی"),
    BIRDS("Birds", "پرندے"),
    INSECTS("Insects", "کیڑے مکوڑے")
}

data class AnimalItem(
    val id: String,
    val group: AnimalGroup,
    val nameEn: String,
    val nameUr: String,
    val soundLabelEn: String,
    val soundLabelUr: String,
    val factEn: String,
    val factUr: String,
    val emoji: String,
    val synthKind: String,
    val color: Color
)

enum class IslamicSection(val labelEn: String, val labelUr: String) {
    KALIMA("Kalimas", "کلمے"),
    DUA("Daily Duas", "روزانہ دعائیں"),
    MANNERS("Good Manners", "اچھے آداب"),
    STORIES("Stories", "سبق آموز کہانیاں")
}

data class IslamicLessonItem(
    val id: String,
    val section: IslamicSection,
    val titleEn: String,
    val titleUr: String,
    val arabicText: String = "",
    val bodyUr: String,
    val bodyEn: String,
    val iconEmoji: String,
    val moralUr: String = "",
    val moralEn: String = ""
)

data class BadgeItem(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val descEn: String,
    val descUr: String,
    val emoji: String,
    val color: Color,
    val targetStars: Int = 0,
    val requiredCategory: CategoryId? = null,
    val requiredCount: Int = 0
)

data class TeacherMessage(
    val textEn: String,
    val textUr: String,
    val mood: CharacterMood
)

data class ColoringTemplate(
    val id: String,
    val titleEn: String,
    val titleUr: String,
    val emoji: String
)
