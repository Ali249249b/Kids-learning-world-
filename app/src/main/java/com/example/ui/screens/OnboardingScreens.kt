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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.setValue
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
                    .size(110.dp)
                    .scale(pulse)
            )
            Spacer(Modifier.height(14.dp))
            Text(
                text = "Kids Learning World",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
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
            Spacer(Modifier.height(8.dp))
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

// SCREEN 2: Welcome
@Composable
fun WelcomeScreen(
    state: KidsUiState,
    onStart: (String) -> Unit,
    onOpenParent: () -> Unit
) {
    var selectedAge by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(state.settings.ageGroup) }
    Row(
        modifier = Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFFE3F2FD), Color(0xFFFFFBF2))))
            .padding(horizontal = 12.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.weight(0.85f).fillMaxHeight().clip(RoundedCornerShape(28.dp))
            .border(3.dp, CardWhite, RoundedCornerShape(28.dp))) {
            Image(painter = painterResource(R.drawable.img_companions_group),
                contentDescription = "Kids Learning World cartoon friends",
                contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        }
        Column(Modifier.weight(1.15f).fillMaxHeight().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp, Alignment.Top)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                RoundedPillTag(text = "Choose your age", color = SkyBlue)
                Surface(shape = CircleShape, color = CardWhite, shadowElevation = 3.dp) {
                    IconButton(onClick = onOpenParent, modifier = Modifier.size(42.dp).testTag("welcome_parent_button")) {
                        Icon(Icons.Rounded.Shield, contentDescription = stringResource(R.string.cd_parent_gate), tint = RoyalPlum)
                    }
                }
            }
            Text("Welcome to Kids Learning World!", fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 19.sp,
                color = SkyBlue, textAlign = TextAlign.Center)
            UrduText("بچے کی عمر کے مطابق سیکھنے کا حصہ منتخب کریں",
                fontSize = 11.sp, color = IslamicEmerald, textAlign = TextAlign.Center, lineHeightFactor = 1.35f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    Triple("3-5", "Ages 3–5 years", "عمر ۳ سے ۵ سال"),
                    Triple("5-8", "Ages 5–8 years", "عمر ۵ سے ۸ سال")
                ).forEach { option ->
                    val selected = selectedAge == option.first
                    Surface(
                        modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                            .testTag("age_option_${option.first}")
                            .clickable { selectedAge = option.first },
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) SkyBlue.copy(alpha = 0.16f) else CardWhite,
                        shadowElevation = if (selected) 4.dp else 2.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().border(
                                if (selected) 2.dp else 1.dp,
                                if (selected) SkyBlue else Color(0xFFE2E8F0),
                                RoundedCornerShape(16.dp)
                            ).padding(horizontal = 5.dp, vertical = 3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(if (option.first == "3-5") "🧸" else "🚀", fontSize = 17.sp)
                            Text(option.second, fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold, fontSize = 11.sp,
                                color = InkDark, textAlign = TextAlign.Center, maxLines = 1)
                            UrduText(option.third, fontSize = 9.sp, color = InkSoft,
                                maxLines = 1, lineHeightFactor = 1.2f)
                            if (selected) Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected",
                                tint = SkyBlue, modifier = Modifier.size(15.dp))
                        }
                    }
                }
            }
            ToyButton(text = "Continue", icon = Icons.AutoMirrored.Rounded.ArrowForward,
                color = MeadowGreen, onClick = { onStart(selectedAge) },
                compact = true, modifier = Modifier.fillMaxWidth(),
                testTag = "start_adventure_button")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Shield, contentDescription = null, tint = IslamicEmerald, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(5.dp))
                Text(stringResource(R.string.safe_kids_pledge), style = MaterialTheme.typography.labelSmall, color = InkSoft, maxLines = 1)
            }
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
        // Landscape: guide on the left, three tall language cards on the right.
        // Each card gets a guaranteed minimum height so its text always shows.
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .width(200.dp)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
            ) {
                CartoonCharacter3D(
                    character = state.selectedCharacter,
                    mood = CharacterMood.TALKING,
                    isSpeaking = state.isSpeaking,
                    modifier = Modifier.size(68.dp)
                )
                UrduText("اپنی پسندیدہ زبان چنیں", fontSize = 16.sp, color = IslamicEmerald, textAlign = TextAlign.Center, lineHeightFactor = 2.2f)
                if (!state.urduVoiceReady) {
                    Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFFFF8E1), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Tip: Urdu Nastaliq works offline; install Urdu (PK) voice pack for spoken Urdu.",
                            style = MaterialTheme.typography.labelSmall, color = SunGoldDark,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                options.forEach { (lang, _, descUr) ->
                    val selected = state.language == lang
                    val accent = when (lang) {
                        AppLanguage.URDU -> IslamicEmerald
                        AppLanguage.ENGLISH -> SkyBlue
                        AppLanguage.BILINGUAL -> RoyalPlum
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .heightIn(min = 64.dp)
                            .testTag("lang_option_${lang.code}")
                            .clickable { viewModel.setLanguage(lang) },
                        shape = RoundedCornerShape(20.dp),
                        color = if (selected) accent.copy(alpha = 0.12f) else CardWhite,
                        shadowElevation = if (selected) 4.dp else 2.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(
                                    width = if (selected) 2.5.dp else 1.5.dp,
                                    color = if (selected) accent else Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .padding(horizontal = 12.dp, vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.URDU -> "ا"
                                        AppLanguage.ENGLISH -> "A"
                                        AppLanguage.BILINGUAL -> "اA"
                                    },
                                    fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp, color = CardWhite
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Text(text = lang.labelEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 18.sp, color = InkDark, maxLines = 1)
                                // One description line only: the old third line
                                // repeated the title and squeezed the Urdu
                                // line until its descenders were clipped.
                                if (lang == AppLanguage.ENGLISH) {
                                    Text(text = descUr, fontFamily = FredokaFontFamily, fontSize = 12.sp, lineHeight = 16.sp, color = InkSoft, maxLines = 1)
                                } else {
                                    UrduText(
                                        text = descUr,
                                        fontSize = 12.sp,
                                        color = InkSoft,
                                        maxLines = 1,
                                        lineHeightFactor = 2.2f,
                                        modifier = Modifier.heightIn(min = 30.dp)
                                    )
                                }
                            }
                            if (selected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = "Selected", tint = accent, modifier = Modifier.size(26.dp))
                            }
                        }
                    }
                }
            }
        }
        ToyButton(
            text = "Next: Pick Your Friend",
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            color = MeadowGreen,
            onClick = onContinue,
            compact = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
            testTag = "lang_continue_button"
        )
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
        // Landscape: big teacher preview on the left; cards and the play
        // button on the right, each with guaranteed height for its text.
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.weight(0.85f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Brush.verticalGradient(listOf(CardWhite, active.accentColor.copy(alpha = 0.14f))))
                        .border(2.dp, active.accentColor.copy(alpha = 0.35f), RoundedCornerShape(28.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    CartoonCharacter3D(
                        character = active,
                        mood = state.teacherMood,
                        isSpeaking = state.isSpeaking,
                        modifier = Modifier.size(104.dp),
                        onTap = { viewModel.speakTeacher(active.greetingEn, active.greetingUr, CharacterMood.HAPPY) }
                    )
                }
                BilingualText(
                    en = "${active.nameEn} • ${active.roleEn}",
                    ur = "${active.nameUr} — ${active.roleUr}",
                    enSize = 14.sp, urSize = 14.sp, color = active.accentColor,
                    horizontalAlignment = Alignment.CenterHorizontally, textAlign = TextAlign.Center
                )
            }
            Column(
                modifier = Modifier.weight(1.5f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CharacterId.entries.forEach { ch ->
                        val unlocked = state.isCharacterUnlocked(ch)
                        val isSelected = active == ch
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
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
                                    .fillMaxSize()
                                    .border(
                                        if (isSelected) 3.dp else 1.5.dp,
                                        if (isSelected) ch.accentColor else Color(0xFFE2E8F0),
                                        RoundedCornerShape(24.dp)
                                    )
                                    .padding(8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CartoonCharacter3D(
                                        character = ch,
                                        mood = if (isSelected) CharacterMood.HAPPY else CharacterMood.IDLE,
                                        modifier = Modifier.size(50.dp)
                                    )
                                    if (!unlocked) {
                                        Box(
                                            modifier = Modifier.size(30.dp).clip(CircleShape).background(Color(0xBB0F172A)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = SunGold, modifier = Modifier.size(17.dp))
                                        }
                                    }
                                }
                                Text(text = ch.nameEn.substringBefore(" "), fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkDark, maxLines = 1)
                                if (unlocked) {
                                    Text(text = if (isSelected) "Picked!" else "Ready", style = MaterialTheme.typography.labelMedium, color = if (isSelected) ch.accentColor else MeadowGreen)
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
                ToyButton(
                    text = "Let's Play & Learn!",
                    icon = Icons.Rounded.PlayArrow,
                    color = Tangerine,
                    onClick = onDone,
                    compact = true,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "character_done_button"
                )
            }
        }
    }
}
