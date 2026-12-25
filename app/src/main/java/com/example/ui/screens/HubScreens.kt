package com.example.ui.screens

import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.IndigoNight
import androidx.compose.ui.unit.min
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.BoxWithConstraints
import com.example.ui.components.SegmentTabs
import com.example.ui.components.PopupButton
import com.example.ui.components.BigPopup
import com.example.ui.components.FitGrid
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
import com.example.ui.theme.SkyBlueDark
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
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(SkyCreamAlt, SkyCream)))) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            StarPill(stars = state.settings.totalStars, onClick = { onNavigate(ScreenRoute.Rewards) })
            Column(
                Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Kids Learning World", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = IndigoNight, maxLines = 1)
                    UrduText("بچوں کی دنیا", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = InkDark, maxLines = 1, lineHeightFactor = 2.15f)
                }
                val favorite = state.favoriteCategory
                val completedLessons = CategoryId.entries.sumOf { state.completedCount(it) }
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onNavigate(favorite.route) }
                        .testTag("home_continue_learning"),
                    color = SkyBlue.copy(alpha = 0.10f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (state.language == AppLanguage.URDU) {
                            "سبق جاری رکھیں: ${favorite.titleUr}  •  ${completedLessons} مکمل"
                        } else {
                            "Continue learning: ${favorite.titleEn}  •  ${completedLessons} completed"
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = SkyBlueDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            HeaderButton(Icons.Rounded.SwapHoriz, "Switch character", state.selectedCharacter.accentColor, "home_character_switch") { onNavigate(ScreenRoute.CharacterSelect) }
            HeaderButton(Icons.Rounded.Shield, stringResource(R.string.cd_parent_gate), RoyalPlum, "home_parent_button") { onNavigate(ScreenRoute.ParentDashboard) }
            HeaderButton(Icons.Rounded.Settings, stringResource(R.string.cd_settings), SkyBlue, "home_settings_button") { onNavigate(ScreenRoute.Settings) }
        }
        WorldGrid(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            dailyClaimed = state.dailyClaimedToday,
            onClaim = { viewModel.claimDailyChallenge() },
            onNavigate = onNavigate
        )
    }
}

@Composable
private fun HeaderButton(icon: ImageVector, description: String, tint: Color, tag: String, onClick: () -> Unit) {
    Surface(shape = CircleShape, color = CardWhite, shadowElevation = 2.dp, modifier = Modifier.padding(start = 8.dp)) {
        IconButton(onClick = onClick, modifier = Modifier.size(40.dp).testTag(tag)) {
            Icon(icon, contentDescription = description, tint = tint)
        }
    }
}

/** All nine worlds plus the daily star, sized to the screen. */
@Composable
fun WorldGrid(
    modifier: Modifier,
    dailyClaimed: Boolean,
    onClaim: () -> Unit,
    onNavigate: (ScreenRoute) -> Unit
) {
    val worlds = CategoryId.entries
    FitGrid(
        count = worlds.size + 1,
        columns = 5,
        tagPrefix = "world",
        modifier = modifier,
        glossy = true,
        color = { if (it < worlds.size) worlds[it].color else SunGold },
        onClick = { if (it < worlds.size) onNavigate(worlds[it].route) else if (!dailyClaimed) onClaim() }
    ) { i, _, h ->
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val medal = (h.value * 0.46f).coerceIn(34f, 72f)
            Box(Modifier.size(medal.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.92f)), contentAlignment = Alignment.Center) {
                Text(if (i < worlds.size) worlds[i].emoji else if (dailyClaimed) "✅" else "🎁", fontSize = (medal * 0.48f).sp, color = InkDark, maxLines = 1)
            }
            UrduText(if (i < worlds.size) worlds[i].titleUr else "روزانہ ستارے", fontSize = 16.sp, color = CardWhite, textAlign = TextAlign.Center, maxLines = 1, lineHeightFactor = 2.15f)
        }
    }
}

// SCREEN 6: Learning Categories Grid (All 9 Worlds)
@Composable
fun CategoriesHubScreen(
    state: KidsUiState,
    onNavigate: (ScreenRoute) -> Unit
) {
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(SkyCreamAlt, SkyCream)))) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                UrduText("تمام کھیل اور سبق", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = InkDark, maxLines = 1, lineHeightFactor = 2.15f)
            }
            StarPill(stars = state.settings.totalStars)
        }
        WorldGrid(modifier = Modifier.weight(1f).fillMaxWidth(), dailyClaimed = true, onClaim = {}, onNavigate = onNavigate)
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
