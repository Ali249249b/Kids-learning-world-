package com.example.ui.screens

import com.example.ui.theme.SunGoldDark
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.unit.min
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.BoxWithConstraints
import com.example.ui.components.SegmentTabs
import com.example.ui.components.PopupButton
import com.example.ui.components.BigPopup
import com.example.ui.components.FitGrid
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CategoryId
import com.example.data.model.EducationalContentMore
import com.example.data.model.IslamicSection
import com.example.ui.components.TopGameBar
import com.example.ui.components.ToyButton
import com.example.ui.components.UrduText
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSoft
import com.example.ui.theme.IslamicEmerald
import com.example.ui.theme.IslamicEmeraldSoft
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyCream
import com.example.ui.theme.SunGold
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel

// SCREEN 12: Islamic Learning (Kalimas, Daily Duas, Good Manners, Moral Stories)
@Composable
fun IslamicLearningScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit
) {
    val sections = IslamicSection.entries
    var tabIndex by remember { mutableIntStateOf(0) }
    val activeSection = sections[tabIndex]
    val lessons = EducationalContentMore.islamicLessons.filter { it.section == activeSection }
    var openIdx by remember(tabIndex) { mutableIntStateOf(-1) }
    var noArabicVoice by remember(tabIndex, openIdx) { mutableStateOf(false) }
    val completedKeys = state.progress.filter { it.categoryId == CategoryId.ISLAMIC_LEARNING.id }.map { it.lessonKey }.toSet()

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(IslamicEmeraldSoft, SkyCream)))) {
    Column(Modifier.fillMaxSize()) {
        TopGameBar(
            titleEn = "Islamic Learning",
            titleUr = "اسلامی تعلیم و آداب",
            stars = state.settings.totalStars,
            onBack = onBack,
            accentColor = IslamicEmerald
        )
        SegmentTabs(sections.map { it.labelUr }, tabIndex, IslamicEmerald) {
            tabIndex = it; viewModel.soundEngine.playTap()
        }
        FitGrid(
            count = lessons.size,
            columns = 3,
            tagPrefix = "lesson",
            modifier = Modifier.weight(1f).fillMaxWidth(),
            color = { if (completedKeys.contains(lessons[it].id)) Color(0xFFFFF8E1) else CardWhite },
            onClick = { viewModel.stopLessonAudio(); openIdx = it }
        ) { i, _, h ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (h > 100.dp) Text(lessons[i].iconEmoji, fontSize = 30.sp)
                UrduText(lessons[i].titleUr, fontSize = 17.sp, color = IslamicEmerald, textAlign = TextAlign.Center, maxLines = 1, lineHeightFactor = 2.15f)
            }
        }
    }

        if (openIdx in lessons.indices) {
            val lesson = lessons[openIdx]
            val isDone = completedKeys.contains(lesson.id)
            BigPopup(
                accent = IslamicEmerald,
                onClose = { viewModel.stopLessonAudio(); openIdx = -1 },
                onPrev = if (openIdx > 0) ({ viewModel.stopLessonAudio(); openIdx-- }) else null,
                onNext = if (openIdx < lessons.lastIndex) ({ viewModel.stopLessonAudio(); openIdx++ }) else null,
                actions = {
                    if (lesson.arabicText.isNotBlank()) {
                        PopupButton("عربی", SunGoldDark, "arabic_listen_button") { noArabicVoice = !viewModel.speakArabic(lesson.id, lesson.arabicText) }
                    }
                    PopupButton("سنیں", IslamicEmerald, "lesson_listen_button") {
                        viewModel.speakTeacher("${lesson.titleEn}. ${lesson.bodyEn}", "${lesson.titleUr}۔ ${lesson.bodyUr}")
                    }
                    PopupButton(if (isDone) "★" else "✓", if (isDone) SunGold else MeadowGreen, "lesson_done_button") {
                        viewModel.completeLesson(CategoryId.ISLAMIC_LEARNING, lesson.id, 2, celebrate = !isDone)
                    }
                }
            ) {
                // Only an unusually long lesson (a story) can need to move.
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (noArabicVoice) UrduText("اس فون میں عربی آواز موجود نہیں ہے۔", fontSize = 13.sp, color = InkSoft)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(IslamicEmeraldSoft)
                                    .padding(10.dp)
                            ) {
                                Text(lesson.iconEmoji, fontSize = 26.sp)
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(lesson.titleEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = InkDark)
                                UrduText(lesson.titleUr, fontSize = 16.sp, color = IslamicEmerald)
                            }
                            if (isDone) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Completed", tint = MeadowGreen)
                            }
                        }
                        if (lesson.arabicText.isNotBlank()) {
                            Spacer(Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xFFFFF8E1))
                                    .border(1.dp, SunGold.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                                    .padding(14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                UrduText(
                                    text = lesson.arabicText,
                                    fontSize = 26.sp,
                                    color = InkDark,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        UrduText(lesson.bodyUr, fontSize = 15.sp, color = InkDark)
                        Spacer(Modifier.height(4.dp))
                        Text(lesson.bodyEn, style = MaterialTheme.typography.bodyMedium, color = InkSoft)
                        if (lesson.moralEn.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = IslamicEmeraldSoft,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    UrduText(lesson.moralUr, fontSize = 14.sp, color = IslamicEmerald)
                                    Text(lesson.moralEn, style = MaterialTheme.typography.labelMedium, color = InkDark)
                                }
                            }
                        }
                }
            }
        }
    }
}
