package com.example.ui.screens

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
    val completedKeys = state.progress.filter { it.categoryId == CategoryId.ISLAMIC_LEARNING.id }.map { it.lessonKey }.toSet()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(IslamicEmeraldSoft, SkyCream)))
    ) {
        TopGameBar(
            titleEn = "Islamic Learning",
            titleUr = "اسلامی تعلیم و آداب",
            stars = state.settings.totalStars,
            onBack = onBack,
            onRepeatAudio = { viewModel.repeatAudio() },
            accentColor = IslamicEmerald
        )
        ScrollableTabRow(
            selectedTabIndex = tabIndex,
            containerColor = CardWhite,
            contentColor = IslamicEmerald,
            edgePadding = 12.dp
        ) {
            sections.forEachIndexed { idx, s ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx; viewModel.soundEngine.playTap() },
                    modifier = Modifier.height(42.dp),
                    text = {
                        Text("${s.labelEn} • ${s.labelUr}", fontFamily = FredokaFontFamily, fontSize = 12.sp, maxLines = 1)
                    }
                )
            }
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp)
                .align(Alignment.CenterHorizontally),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .clip(RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_islamic_meadow),
                        contentDescription = "Peaceful Islamic garden courtyard",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(listOf(Color(0xAA0A614B), Color(0x33000000))))
                            .padding(16.dp),
                        contentAlignment = Alignment.BottomStart
                    ) {
                        Column {
                            UrduText("بِسْمِ اللهِ الرَّحْمٰنِ الرَّحِيْمِ", color = CardWhite, fontSize = 18.sp)
                            Text(
                                "Kindness, honesty, respect & daily prayers",
                                fontFamily = FredokaFontFamily,
                                fontSize = 13.sp,
                                color = CardWhite.copy(alpha = 0.92f)
                            )
                        }
                    }
                }
            }
            items(lessons) { lesson ->
                val isDone = completedKeys.contains(lesson.id)
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = CardWhite,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .border(
                                width = if (isDone) 2.5.dp else 1.5.dp,
                                color = if (isDone) SunGold else IslamicEmerald.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(26.dp)
                            )
                            .padding(18.dp)
                    ) {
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
                                    fontSize = 21.sp,
                                    color = InkDark,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            var noArabicVoice by remember(lesson.id) { mutableStateOf(false) }
                            ToyButton(
                                text = "Listen Arabic",
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                color = SunGold,
                                contentColor = InkDark,
                                onClick = { noArabicVoice = !viewModel.speakArabic(lesson.id, lesson.arabicText) },
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (noArabicVoice) {
                                UrduText("اس فون میں عربی آواز موجود نہیں ہے۔", fontSize = 13.sp, color = InkSoft)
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
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ToyButton(
                                text = "Listen",
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                color = IslamicEmerald,
                                onClick = {
                                    viewModel.speakTeacher("${lesson.titleEn}. ${lesson.bodyEn}", "${lesson.titleUr}۔ ${lesson.bodyUr}")
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ToyButton(
                                text = if (isDone) "Learned ★" else "I Learned!",
                                color = if (isDone) SunGold else MeadowGreen,
                                contentColor = if (isDone) InkDark else CardWhite,
                                onClick = {
                                    viewModel.completeLesson(CategoryId.ISLAMIC_LEARNING, lesson.id, 2, celebrate = !isDone)
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}
