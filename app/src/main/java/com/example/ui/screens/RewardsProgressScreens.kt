package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.CategoryId
import com.example.data.model.CharacterId
import com.example.data.model.CharacterMood
import com.example.data.model.EducationalContentMore
import com.example.ui.components.CartoonCharacter3D
import com.example.ui.components.StarPill
import com.example.ui.components.ToyButton
import com.example.ui.components.UrduText
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSoft
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyCream
import com.example.ui.theme.SkyCreamAlt
import com.example.ui.theme.SunGold
import com.example.ui.theme.SunGoldDark
import com.example.ui.theme.SunGoldSoft
import com.example.ui.theme.Tangerine
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel

// SCREEN 16: Rewards & Achievements
@Composable
fun RewardsScreen(
    state: KidsUiState,
    viewModel: KidsViewModel
) {
    val lang = LocalAppLanguage.current
    val unlockedIds = state.badges.map { it.badgeId }.toSet()
    val medals = state.settings.totalStars / 10
    val certificateMilestones = listOf(5, 10, 20)
    var selectedCertificate by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SunGoldSoft, SkyCream)))
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 960.dp)
                .align(Alignment.CenterHorizontally)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = SunGoldDark, modifier = Modifier.size(26.dp))
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Rewards & Badges", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 21.sp, color = InkDark)
                    if (lang != AppLanguage.ENGLISH) {
                        UrduText("انعامات اور تمغے", fontSize = 12.sp, color = SunGoldDark, lineHeightFactor = 1.95f)
                    }
                }
                StarPill(stars = state.settings.totalStars)
            }

            // Summary medals card
            Surface(shape = RoundedCornerShape(22.dp), color = CardWhite, shadowElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    RewardStat("⭐", "${state.settings.totalStars}", "Stars")
                    RewardStat("🥇", "$medals", "Gold Medals")
                    RewardStat("🏅", "${unlockedIds.size}/${EducationalContentMore.badgesList.size}", "Badges")
                }
            }

            // Daily Challenge banner
            Surface(shape = RoundedCornerShape(24.dp), color = Color(0xFFFFF3E0), shadowElevation = 2.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, SunGold, RoundedCornerShape(24.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("🎁", fontSize = 34.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily Learning Bonus", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = SunGoldDark)
                        Text(
                            if (state.dailyClaimedToday) "Come back tomorrow for more stars!" else "Claim 5 free learning stars today!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSoft
                        )
                    }
                    if (!state.dailyClaimedToday) {
                        ToyButton(text = "Claim!", color = Tangerine, onClick = { viewModel.claimDailyChallenge() }, modifier = Modifier.width(96.dp))
                    } else {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = MeadowGreen, modifier = Modifier.size(28.dp))
                    }
                }
            }

            // Unlockable 3D Characters
            Text("3D Friends Collection", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = InkDark)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CharacterId.entries.forEach { ch ->
                    val unlocked = state.isCharacterUnlocked(ch)
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                if (unlocked) {
                                    viewModel.selectCharacter(ch)
                                } else {
                                    viewModel.speakTeacher(
                                        "Earn ${ch.starsRequired} stars to unlock ${ch.nameEn}!",
                                        "${ch.nameUr} کے لیے ${ch.starsRequired} ستارے حاصل کریں!"
                                    )
                                }
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = if (state.selectedCharacter == ch) ch.accentColor.copy(alpha = 0.16f) else CardWhite,
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                CartoonCharacter3D(
                                    character = ch,
                                    mood = if (unlocked) CharacterMood.IDLE else CharacterMood.THINKING,
                                    modifier = Modifier.size(54.dp)
                                )
                                if (!unlocked) {
                                    Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = InkDark.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(
                                ch.nameEn.substringBefore(" "),
                                fontFamily = FredokaFontFamily,
                                fontSize = 10.sp,
                                color = InkDark,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            Text(
                                if (unlocked) "Open" else "${ch.starsRequired}★",
                                fontSize = 10.sp,
                                maxLines = 1,
                                color = if (unlocked) MeadowGreen else SunGoldDark
                            )
                        }
                    }
                }
            }

            // Learning certificates unlock automatically at lesson milestones.
            Text("Learning Certificates • تعلیمی اسناد", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = InkDark)
            Surface(shape = RoundedCornerShape(22.dp), color = CardWhite, shadowElevation = 2.dp) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val nextMilestone = certificateMilestones.firstOrNull { state.progress.size < it }
                    Text(
                        if (nextMilestone == null) "All learning certificates earned. Amazing work!"
                        else "Complete $nextMilestone lessons to earn your next certificate.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSoft
                    )
                    certificateMilestones.forEach { milestone ->
                        val earned = state.progress.size >= milestone
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (earned) SunGoldSoft else SkyCreamAlt)
                                .clickable(enabled = earned) { selectedCertificate = milestone }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(if (earned) "🏆" else "🔒", fontSize = 22.sp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("$milestone Lesson Certificate", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkDark)
                                Text(if (earned) "Unlocked • Tap to view" else "${state.progress.size}/$milestone lessons completed", style = MaterialTheme.typography.labelMedium, color = InkSoft)
                            }
                            if (earned) {
                                Text("VIEW", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = SunGoldDark)
                            }
                        }
                    }
                }
            }

            // Badges Grid
            Text("Achievement Badges", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = InkDark)
            EducationalContentMore.badgesList.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { badge ->
                        val unlocked = unlockedIds.contains(badge.id)
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(22.dp),
                            color = if (unlocked) CardWhite else Color(0xFFF1F5F9),
                            shadowElevation = if (unlocked) 3.dp else 0.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .border(
                                        if (unlocked) 2.dp else 1.dp,
                                        if (unlocked) badge.color else Color(0xFFE2E8F0),
                                        RoundedCornerShape(22.dp)
                                    )
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(if (unlocked) badge.color.copy(alpha = 0.16f) else Color(0xFFE2E8F0)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(if (unlocked) badge.emoji else "🔒", fontSize = 24.sp)
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(badge.titleEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (unlocked) InkDark else InkSoft, textAlign = TextAlign.Center)
                                UrduText(badge.titleUr, fontSize = 12.sp, color = if (unlocked) badge.color else InkSoft, textAlign = TextAlign.Center)
                                Text(badge.descEn, style = MaterialTheme.typography.labelMedium, color = InkSoft, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }
    }

    selectedCertificate?.let { milestone ->
        AlertDialog(
            onDismissRequest = { selectedCertificate = null },
            containerColor = CardWhite,
            title = {
                Text("🏆 Certificate of Achievement", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, color = SunGoldDark)
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(3.dp, SunGold, RoundedCornerShape(18.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("🌟", fontSize = 42.sp)
                    Text("LITTLE LEARNING CHAMPION", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = InkDark, textAlign = TextAlign.Center)
                    Text("This certificate is proudly awarded for completing $milestone lessons.", textAlign = TextAlign.Center, color = InkSoft)
                    Text("کل $milestone اسباق مکمل کرنے پر مبارک باد!", textAlign = TextAlign.Center, color = SunGoldDark)
                    Text("⭐ ${state.settings.totalStars} Stars  •  ${state.progress.size} Lessons", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, color = SunGoldDark, textAlign = TextAlign.Center)
                    Text("Keep learning and shining!", fontFamily = FredokaFontFamily, color = MeadowGreen)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedCertificate = null }) {
                    Text("Close", color = SunGoldDark)
                }
            }
        )
    }
}

@Composable
private fun RewardStat(emoji: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(emoji, fontSize = 28.sp)
        Text(value, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = InkDark)
        Text(label, style = MaterialTheme.typography.labelMedium, color = InkSoft)
    }
}

// SCREEN 17: Learning Progress
@Composable
fun ProgressScreen(state: KidsUiState) {
    val lang = LocalAppLanguage.current
    val totalLessons = CategoryId.entries.sumOf { it.totalLessons }
    val doneLessons = state.progress.size
    val overall = (doneLessons.toFloat() / totalLessons.coerceAtLeast(1)).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyCreamAlt, SkyCream)))
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 960.dp)
                .align(Alignment.CenterHorizontally)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(30.dp))
                Spacer(Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Learning Progress", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = InkDark)
                    if (lang != AppLanguage.ENGLISH) {
                        UrduText("سیکھنے کی ترقی", fontSize = 13.sp, color = SkyBlue)
                    }
                }
                StarPill(stars = state.settings.totalStars)
            }

            Surface(shape = RoundedCornerShape(28.dp), color = CardWhite, shadowElevation = 4.dp) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Overall Journey", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = InkDark)
                        Text("${(overall * 100).toInt()}%", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = SkyBlue)
                    }
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { overall },
                        modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(6.dp)),
                        color = MeadowGreen,
                        trackColor = SkyBlue.copy(alpha = 0.14f)
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        MiniProgressStat(Icons.Rounded.Star, "$doneLessons", "Lessons", SunGold)
                        MiniProgressStat(Icons.Rounded.CheckCircle, "${state.quizAccuracyPercent}%", "Accuracy", MeadowGreen)
                        MiniProgressStat(Icons.Rounded.Schedule, "${state.settings.totalMinutesLearned}m", "Time", RoyalPlum)
                    }
                }
            }

            Text("By Learning World", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = InkDark)
            CategoryId.entries.forEach { cat ->
                val done = state.completedCount(cat)
                val pct = (done.toFloat() / cat.totalLessons.coerceAtLeast(1)).coerceIn(0f, 1f)
                val categoryQuizAttempts = state.quizAttempts.filter { it.categoryId == cat.id }
                val correctAnswers = categoryQuizAttempts.count { it.isCorrect }
                val quizAccuracy = if (categoryQuizAttempts.isEmpty()) 0
                    else (correctAnswers * 100f / categoryQuizAttempts.size).toInt()
                Surface(shape = RoundedCornerShape(20.dp), color = CardWhite, shadowElevation = 2.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(RoundedCornerShape(14.dp)).background(cat.color.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(cat.emoji, fontSize = if (cat == CategoryId.NUMBERS_MATH) 13.sp else 20.sp, color = cat.color, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(cat.titleEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InkDark)
                                Text("$done / ${cat.totalLessons}", fontFamily = FredokaFontFamily, fontSize = 13.sp, color = cat.color)
                            }
                            Spacer(Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { pct },
                                modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                                color = cat.color,
                                trackColor = cat.color.copy(alpha = 0.14f)
                            )
                            Text(
                                text = if (categoryQuizAttempts.isEmpty()) {
                                    if (lang == AppLanguage.URDU) "ابھی کوئی سوال حل نہیں کیا" else "Quiz: No attempts yet"
                                } else if (lang == AppLanguage.URDU) {
                                    "درست جواب: ${correctAnswers}/${categoryQuizAttempts.size}  •  ${quizAccuracy}%"
                                } else {
                                    "Quiz: ${correctAnswers}/${categoryQuizAttempts.size} correct  •  ${quizAccuracy}%"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSoft
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniProgressStat(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
        Text(value, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = InkDark)
        Text(label, style = MaterialTheme.typography.labelMedium, color = InkSoft)
    }
}
