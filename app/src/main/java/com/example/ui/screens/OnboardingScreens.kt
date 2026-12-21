package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.CharacterId
import com.example.data.model.CharacterMood
import com.example.data.model.ScreenRoute
import com.example.ui.components.BilingualText
import com.example.ui.components.CartoonCharacter3D
import com.example.ui.components.RoundedPillTag
import com.example.ui.components.TopGameBar
import com.example.ui.components.ToyButton
import com.example.ui.components.UrduText
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSoft
import com.example.ui.theme.IslamicEmerald
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueSoft
import com.example.ui.theme.SunGold
import com.example.ui.theme.SunGoldDark
import com.example.ui.theme.Tangerine
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel
import kotlinx.coroutines.delay

// SCREEN 1: Animated Splash Screen
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "splash")
    val pulse by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    LaunchedEffect(Unit) {
        delay(2000L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF29B6F6), Color(0xFF1E88E5), Color(0xFF66BB6A)))),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(R.drawable.img_world_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.35f,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(24.dp)
        ) {
            CartoonCharacter3D(
                character = CharacterId.HOOT,
                mood = CharacterMood.JUMPING,
                isSpeaking = false,
                modifier = Modifier
                    .size(190.dp)
                    .scale(pulse)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Kids Learning World",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 34.sp,
                color = CardWhite,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            UrduText(
                text = "بچوں کی سیکھنے کی دنیا",
                color = Color(0xFFFFF8E1),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(20.dp))
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.22f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = CardWhite, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.offline_badge),
                        fontFamily = FredokaFontFamily,
                        fontSize = 14.sp,
                        color = CardWhite
                    )
                }
            }
        }
    }
}

// SCREEN 2: Welcome Screen
@Composable
fun WelcomeScreen(
    state: KidsUiState,
    onStart: () -> Unit,
    onOpenParent: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE3F2FD), Color(0xFFFFFBF2))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.Center)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoundedPillTag(text = "Ages 4–8", color = SkyBlue)
                Surface(
                    shape = CircleShape,
                    color = CardWhite,
                    shadowElevation = 3.dp
                ) {
                    IconButton(
                        onClick = onOpenParent,
                        modifier = Modifier.testTag("welcome_parent_button")
                    ) {
                        Icon(
                            Icons.Rounded.Shield,
                            contentDescription = stringResource(R.string.cd_parent_gate),
                            tint = RoyalPlum
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .border(3.dp, CardWhite, RoundedCornerShape(30.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.img_companions_group),
                    contentDescription = "Kids Learning World cartoon friends",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Welcome to\nKids Learning World!",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                color = SkyBlue,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            UrduText(
                text = "خوش آمدید! کھیلیں، سنیں اور سیکھیں",
                fontSize = 19.sp,
                color = IslamicEmerald,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Explore Urdu & English alphabets, numbers, 3D shapes, animals, Islamic duas, puzzles, and drawing — completely offline and ad-free.",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Spacer(Modifier.height(18.dp))
            ToyButton(
                text = "Start Adventure!",
                icon = Icons.Rounded.PlayArrow,
                color = MeadowGreen,
                onClick = onStart,
                modifier = Modifier.fillMaxWidth(),
                testTag = "start_adventure_button"
            )
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = IslamicEmerald, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    stringResource(R.string.safe_kids_pledge),
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSoft
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

// SCREEN 3: Language Selection
@Composable
fun LanguageSelectionScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val options = listOf(
        Triple(AppLanguage.BILINGUAL, "Urdu + English (Recommended)", "اردو اور انگریزی دونوں زبانوں میں سیکھیں"),
        Triple(AppLanguage.URDU, "Urdu (Pakistan) Mode", "پورا گیم اردو نستعلیق میں"),
        Triple(AppLanguage.ENGLISH, "English Mode", "Learn in English with gentle phonics")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyBlueSoft, Color(0xFFFFFBF2))))
    ) {
        TopGameBar(
            titleEn = "Choose Language",
            titleUr = "زبان منتخب کریں",
            stars = state.settings.totalStars,
            onBack = onBack,
            accentColor = SkyBlue
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CartoonCharacter3D(
                character = state.selectedCharacter,
                mood = CharacterMood.TALKING,
                isSpeaking = state.isSpeaking,
                modifier = Modifier.size(104.dp)
            )
            Spacer(Modifier.height(4.dp))
            UrduText("اپنی پسندیدہ زبان چنیں", fontSize = 18.sp, color = IslamicEmerald)
            Text(
                "Pick how your teachers will talk to you!",
                fontFamily = FredokaFontFamily,
                fontSize = 14.sp,
                color = InkSoft,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(10.dp))
            options.forEach { (lang, descEn, descUr) ->
                val selected = state.language == lang
                val accent = when (lang) {
                    AppLanguage.URDU -> IslamicEmerald
                    AppLanguage.ENGLISH -> SkyBlue
                    AppLanguage.BILINGUAL -> RoyalPlum
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .testTag("lang_option_${lang.code}")
                        .clickable { viewModel.setLanguage(lang) },
                    shape = RoundedCornerShape(22.dp),
                    color = if (selected) accent.copy(alpha = 0.12f) else CardWhite,
                    shadowElevation = if (selected) 4.dp else 2.dp
                ) {
                    Row(
                        modifier = Modifier
                            .border(
                                width = if (selected) 3.dp else 1.5.dp,
                                color = if (selected) accent else Color(0xFFE2E8F0),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "ا"
                                    AppLanguage.ENGLISH -> "A"
                                    AppLanguage.BILINGUAL -> "اA"
                                },
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = CardWhite
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = lang.labelEn,
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = InkDark
                            )
                            UrduText(text = descUr, fontSize = 14.sp, color = InkSoft)
                            Text(text = descEn, style = MaterialTheme.typography.bodyMedium, color = InkSoft)
                        }
                        if (selected) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = accent,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            if (!state.urduVoiceReady) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFFF8E1),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Tip: Urdu text uses Nastaliq offline. For spoken Urdu voices, install an Urdu (Pakistan) voice pack in Android Settings. Gentle chimes play anytime!",
                        style = MaterialTheme.typography.labelMedium,
                        color = SunGoldDark,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            ToyButton(
                text = "Next: Pick Your Friend",
                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                color = MeadowGreen,
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
                testTag = "lang_continue_button"
            )
            Spacer(Modifier.height(10.dp))
        }
    }
}

// SCREEN 4: Character Selection
@Composable
fun CharacterSelectionScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit,
    onDone: () -> Unit
) {
    val active = state.selectedCharacter
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(active.accentColor.copy(alpha = 0.14f), Color(0xFFFFFBF2))))
    ) {
        TopGameBar(
            titleEn = "Choose Your Teacher",
            titleUr = "اپنا دوست منتخب کریں",
            stars = state.settings.totalStars,
            onBack = onBack,
            accentColor = active.accentColor
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .fillMaxWidth()
                    .height(198.dp)
                    .clip(RoundedCornerShape(30.dp))
                    .background(Brush.verticalGradient(listOf(CardWhite, active.accentColor.copy(alpha = 0.14f))))
                    .border(2.dp, active.accentColor.copy(alpha = 0.35f), RoundedCornerShape(30.dp)),
                contentAlignment = Alignment.Center
            ) {
                CartoonCharacter3D(
                    character = active,
                    mood = state.teacherMood,
                    isSpeaking = state.isSpeaking,
                    modifier = Modifier.size(182.dp),
                    onTap = { viewModel.speakTeacher(active.greetingEn, active.greetingUr, CharacterMood.HAPPY) }
                )
            }
            Spacer(Modifier.height(10.dp))
            BilingualText(
                en = "${active.nameEn} • ${active.roleEn}",
                ur = "${active.nameUr} — ${active.roleUr}",
                enSize = 18.sp,
                urSize = 18.sp,
                color = active.accentColor,
                horizontalAlignment = Alignment.CenterHorizontally,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Tap any character to hear them say Salam!",
                style = MaterialTheme.typography.bodyMedium,
                color = InkSoft
            )
            Spacer(Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(CharacterId.entries) { ch ->
                    val unlocked = state.isCharacterUnlocked(ch)
                    val isSelected = active == ch
                    Surface(
                        modifier = Modifier
                            .width(116.dp)
                            .testTag("character_card_${ch.id}")
                            .clickable {
                                if (unlocked) {
                                    viewModel.selectCharacter(ch)
                                } else {
                                    viewModel.speakTeacher(
                                        "Earn ${ch.starsRequired} stars to unlock ${ch.nameEn}!",
                                        "${ch.nameUr} کو کھولنے کے لیے ${ch.starsRequired} ستارے حاصل کریں!",
                                        CharacterMood.SURPRISED
                                    )
                                }
                            },
                        shape = RoundedCornerShape(24.dp),
                        color = if (isSelected) ch.accentColor.copy(alpha = 0.14f) else CardWhite,
                        shadowElevation = if (isSelected) 5.dp else 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .border(
                                    if (isSelected) 3.dp else 1.5.dp,
                                    if (isSelected) ch.accentColor else Color(0xFFE2E8F0),
                                    RoundedCornerShape(24.dp)
                                )
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                CartoonCharacter3D(
                                    character = ch,
                                    mood = if (isSelected) CharacterMood.HAPPY else CharacterMood.IDLE,
                                    modifier = Modifier.size(76.dp)
                                )
                                if (!unlocked) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xBB0F172A)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = SunGold, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            Text(
                                text = ch.nameEn.substringBefore(" "),
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = InkDark
                            )
                            if (unlocked) {
                                Text(
                                    text = if (isSelected) "Picked!" else "Ready",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) ch.accentColor else MeadowGreen
                                )
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = SunGold, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text("${ch.starsRequired}", style = MaterialTheme.typography.labelMedium, color = SunGoldDark)
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            ToyButton(
                text = "Let's Play & Learn!",
                icon = Icons.Rounded.PlayArrow,
                color = Tangerine,
                onClick = onDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                testTag = "character_done_button"
            )
        }
    }
}
