package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.CategoryId
import com.example.data.model.CharacterMood
import com.example.data.model.ScreenRoute
import com.example.ui.components.CartoonCharacter3D
import com.example.ui.components.RoundedPillTag
import com.example.ui.components.StarPill
import com.example.ui.components.TeacherBanner
import com.example.ui.components.ToyButton
import com.example.ui.components.UrduText
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSoft
import com.example.ui.theme.IslamicEmerald
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyCream
import com.example.ui.theme.SkyCreamAlt
import com.example.ui.theme.SunGold
import com.example.ui.theme.SunGoldDark
import com.example.ui.theme.Tangerine
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel

// SCREEN 5: Main Dashboard (Home)
@Composable
fun HomeDashboardScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onNavigate: (ScreenRoute) -> Unit
) {
    val lang = LocalAppLanguage.current
    val lastCategory = CategoryId.fromId(state.settings.lastCategoryId)
    val ch = state.selectedCharacter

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
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Top bar with Star counter, Character switch, Parent lock & Settings
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                StarPill(
                    stars = state.settings.totalStars,
                    onClick = { onNavigate(ScreenRoute.Rewards) }
                )
                Spacer(Modifier.weight(1f))
                Surface(shape = CircleShape, color = CardWhite, shadowElevation = 2.dp) {
                    IconButton(
                        onClick = { onNavigate(ScreenRoute.CharacterSelect) },
                        modifier = Modifier.size(42.dp).testTag("home_character_switch")
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, contentDescription = "Switch character", tint = ch.accentColor)
                    }
                }
                Spacer(Modifier.width(6.dp))
                Surface(shape = CircleShape, color = CardWhite, shadowElevation = 2.dp) {
                    IconButton(
                        onClick = { onNavigate(ScreenRoute.ParentDashboard) },
                        modifier = Modifier.size(42.dp).testTag("home_parent_button")
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = stringResource(R.string.cd_parent_gate), tint = RoyalPlum)
                    }
                }
                Spacer(Modifier.width(6.dp))
                Surface(shape = CircleShape, color = CardWhite, shadowElevation = 2.dp) {
                    IconButton(
                        onClick = { onNavigate(ScreenRoute.Settings) },
                        modifier = Modifier.size(42.dp).testTag("home_settings_button")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.cd_settings), tint = SkyBlue)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // 3D Hero Island Card with live animated teacher character
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .clickable {
                        viewModel.speakTeacher(ch.greetingEn, ch.greetingUr, CharacterMood.HAPPY)
                    }
            ) {
                Image(
                    painter = painterResource(R.drawable.img_world_hero),
                    contentDescription = "Kids Learning World island",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xBB0D47A1), Color(0x551E88E5), Color(0x22000000))
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        RoundedPillTag(
                            text = "Offline World",
                            color = Color.White,
                            textColor = CardWhite
                        )
                        Spacer(Modifier.height(8.dp))
                        if (lang == AppLanguage.URDU || lang == AppLanguage.BILINGUAL) {
                            UrduText(
                                text = "السلام علیکم! خوش آمدید",
                                color = CardWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (lang == AppLanguage.URDU) ch.nameUr else "Hi with ${ch.nameEn}!",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = Color(0xFFFFF8E1)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tap ${ch.nameEn.substringBefore(" ")} to talk!",
                            style = MaterialTheme.typography.labelMedium,
                            color = CardWhite.copy(alpha = 0.9f)
                        )
                    }
                    CartoonCharacter3D(
                        character = ch,
                        mood = state.teacherMood,
                        isSpeaking = state.isSpeaking,
                        modifier = Modifier.size(138.dp),
                        onTap = { viewModel.speakTeacher(ch.greetingEn, ch.greetingUr, CharacterMood.JUMPING) }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Interactive Teacher Speech Bubble
            TeacherBanner(
                character = ch,
                mood = state.teacherMood,
                isSpeaking = state.isSpeaking,
                messageEn = state.teacherMessageEn,
                messageUr = state.teacherMessageUr,
                onSpeak = {
                    viewModel.speakTeacher(state.teacherMessageEn, state.teacherMessageUr, CharacterMood.TALKING)
                }
            )

            Spacer(Modifier.height(14.dp))

            // Continue Learning Resume Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("continue_learning_card")
                    .clickable { onNavigate(lastCategory.route) },
                shape = RoundedCornerShape(26.dp),
                color = lastCategory.color,
                shadowElevation = 5.dp
            ) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(lastCategory.emoji, fontSize = 26.sp, color = CardWhite)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "CONTINUE LEARNING",
                            fontFamily = FredokaFontFamily,
                            fontSize = 11.sp,
                            color = CardWhite.copy(alpha = 0.85f)
                        )
                        Text(
                            text = if (lang == AppLanguage.URDU) lastCategory.titleUr else lastCategory.titleEn,
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = CardWhite
                        )
                        val done = state.completedCount(lastCategory)
                        Text(
                            text = "$done / ${lastCategory.totalLessons} explored",
                            style = MaterialTheme.typography.labelMedium,
                            color = CardWhite.copy(alpha = 0.9f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(CardWhite),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.PlayArrow,
                            contentDescription = "Continue",
                            tint = lastCategory.color,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Daily Challenge Card
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daily_challenge_card"),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFFFFF8E1),
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .border(2.dp, SunGold, RoundedCornerShape(24.dp))
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(SunGold),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = CardWhite)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Daily Star Challenge",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = SunGoldDark
                        )
                        Text(
                            if (state.dailyClaimedToday) "Claimed today! Great work!" else "Tap to claim +5 bonus stars!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSoft
                        )
                    }
                    if (!state.dailyClaimedToday) {
                        ToyButton(
                            text = "+5 ★",
                            color = Tangerine,
                            onClick = { viewModel.claimDailyChallenge() },
                            modifier = Modifier.width(92.dp),
                            testTag = "claim_daily_button"
                        )
                    } else {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = SunGold, modifier = Modifier.size(30.dp))
                    }
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Quick Play Worlds",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = InkDark
                    )
                    if (lang != AppLanguage.ENGLISH) {
                        UrduText("سیکھنے کے مزے دار کھیل", fontSize = 13.sp, color = InkSoft)
                    }
                }
                Text(
                    "See All →",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = SkyBlue,
                    modifier = Modifier
                        .clickable { onNavigate(ScreenRoute.Categories) }
                        .padding(8.dp)
                )
            }
            Spacer(Modifier.height(10.dp))

            val quickWorlds = listOf(
                CategoryId.URDU_ALPHABET,
                CategoryId.ENGLISH_ALPHABET,
                CategoryId.NUMBERS_MATH,
                CategoryId.ANIMALS_BIRDS,
                CategoryId.ISLAMIC_LEARNING,
                CategoryId.DRAWING_COLORING
            )
            quickWorlds.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { cat ->
                        CategoryWorldCard(
                            category = cat,
                            completed = state.completedCount(cat),
                            onClick = { onNavigate(cat.route) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

// SCREEN 6: Learning Categories Grid (All 9 Worlds)
@Composable
fun CategoriesHubScreen(
    state: KidsUiState,
    onNavigate: (ScreenRoute) -> Unit
) {
    val lang = LocalAppLanguage.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyCreamAlt, SkyCream)))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = SunGold, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Learning Worlds",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    color = InkDark
                )
                if (lang != AppLanguage.ENGLISH) {
                    UrduText("تمام ۹ تعلیمی دنیا", fontSize = 13.sp, color = IslamicEmerald)
                }
            }
            StarPill(stars = state.settings.totalStars)
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 170.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(CategoryId.entries) { cat ->
                CategoryWorldCard(
                    category = cat,
                    completed = state.completedCount(cat),
                    onClick = { onNavigate(cat.route) }
                )
            }
        }
    }
}

@Composable
fun CategoryWorldCard(
    category: CategoryId,
    completed: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = LocalAppLanguage.current
    val progress = (completed.toFloat() / category.totalLessons.coerceAtLeast(1)).coerceIn(0f, 1f)

    Surface(
        modifier = modifier
            .testTag("category_card_${category.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(24.dp),
        color = CardWhite,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .border(2.dp, category.color.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(category.color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = category.emoji,
                        fontSize = if (category == CategoryId.NUMBERS_MATH) 16.sp else 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = category.color
                    )
                }
                Text(
                    text = "$completed/${category.totalLessons}",
                    fontFamily = FredokaFontFamily,
                    fontSize = 12.sp,
                    color = InkSoft
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (lang == AppLanguage.URDU) category.titleUr else category.titleEn,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = InkDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (lang == AppLanguage.BILINGUAL) {
                UrduText(category.titleUr, fontSize = 13.sp, color = category.color, maxLines = 1)
            } else {
                Text(
                    text = if (lang == AppLanguage.URDU) category.subtitleUr else category.subtitleEn,
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = category.color,
                trackColor = category.color.copy(alpha = 0.14f)
            )
        }
    }
}
