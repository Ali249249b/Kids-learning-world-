package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.platform.testTag
import com.example.ui.components.GameCard
import androidx.compose.ui.unit.min
import androidx.compose.ui.text.style.TextAlign
import com.example.ui.components.SegmentTabs
import com.example.ui.components.PopupButton
import com.example.ui.components.BigPopup
import com.example.ui.components.FitGrid
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CategoryId
import com.example.data.model.CharacterMood
import com.example.data.model.EducationalContent
import com.example.ui.components.SpeakPracticeButton
import com.example.ui.components.TeacherBanner
import com.example.ui.components.TopGameBar
import com.example.ui.components.ToyButton
import com.example.ui.components.UrduText
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSoft
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueSoft
import com.example.ui.theme.SkyCream
import com.example.ui.theme.SunGold
import com.example.ui.theme.Tangerine
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel

private val alphabetColors = listOf(
    Color(0xFFE85D75), Color(0xFFFF9F1C), Color(0xFF2EC4B6), Color(0xFF3A86FF),
    Color(0xFF9B5DE5), Color(0xFFF15BB5), Color(0xFF00A896), Color(0xFFFF6B35)
)

// SCREEN 8: English Alphabet A-Z — Single-Screen Responsive Portrait Layout
@Composable
fun EnglishAlphabetScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit
) {
    val isPreschool = state.settings.ageGroup == "3-5"
    val letters = remember(isPreschool) { EducationalContent.englishAlphabet.take(if (isPreschool) 10 else EducationalContent.englishAlphabet.size) }
    var tabIndex by remember { mutableIntStateOf(0) }
    var selectedIdx by remember { mutableIntStateOf(0) }
    var open by remember { mutableStateOf(false) }


    fun say(i: Int) {
        val l = letters[i]
        viewModel.speakTeacher("${l.upper} is for ${l.wordEn}", "${l.upper} سے ${l.wordUr}")
    }
    fun show(i: Int) {
        selectedIdx = (i + letters.size) % letters.size
        open = true
        say(selectedIdx)
        viewModel.completeLesson(CategoryId.ENGLISH_ALPHABET, "en_${letters[selectedIdx].upper}", 1)
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(SkyBlueSoft, SkyCream)))) {
        Column(Modifier.fillMaxSize()) {
            TopGameBar(
                titleEn = "English Alphabet A–Z",
                titleUr = "انگریزی حروف",
                stars = state.settings.totalStars,
                onBack = onBack,
                accentColor = SkyBlue
            )
            SegmentTabs(listOf("ABC", "A↔a Match", "Quiz"), tabIndex, SkyBlue) {
                tabIndex = it; viewModel.soundEngine.playTap()
            }
            val body = Modifier.weight(1f).fillMaxWidth()
            when (tabIndex) {
                0 -> FitGrid(
                    count = letters.size, columns = 9, tagPrefix = "english_letter", modifier = body,
                    color = { alphabetColors[it % alphabetColors.size] },
                    onClick = { show(it) }
                ) { i, _, h ->
                    Text("${letters[i].upper}${letters[i].lower}", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = (h.value * 0.42f).coerceIn(16f, 44f).sp, color = CardWhite, maxLines = 1)
                }
                1 -> CapitalSmallMatchGame(
                    letters = letters,
                    onWin = { viewModel.completeLesson(CategoryId.ENGLISH_ALPHABET, "en_match_$it", 2, celebrate = true) },
                    onTapPair = { ok -> viewModel.recordQuizAnswer(CategoryId.ENGLISH_ALPHABET, ok) },
                    modifier = body.padding(8.dp)
                )
                else -> EnglishQuizGame(
                    letters = letters,
                    onAnswer = { ok, key -> viewModel.recordQuizAnswer(CategoryId.ENGLISH_ALPHABET, ok, if (ok) key else null) },
                    onPrompt = { t -> viewModel.speakTeacher("Find letter ${t.upper} for ${t.wordEn}", "حرف ${t.upper} تلاش کریں") },
                    modifier = body.padding(8.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = open,
            enter = scaleIn(animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
            exit = scaleOut() + fadeOut()
        ) {
            val item = letters[selectedIdx]
            BigPopup(
                accent = SkyBlue,
                onClose = { open = false },
                onPrev = { show(selectedIdx - 1) },
                onNext = { show(selectedIdx + 1) },
                actions = {
                    PopupButton("Listen", SkyBlue, "english_listen_button") { say(selectedIdx) }
                    SpeakPracticeButton(
                        targetWord = item.wordEn,
                        languageTag = "en-US",
                        compact = true, showNote = false,
                        onResult = { ok, _ ->
                            if (ok) viewModel.recordQuizAnswer(CategoryId.ENGLISH_ALPHABET, true, "en_say_${item.upper}")
                        },
                        modifier = Modifier.weight(1.4f)
                    )
                }
            ) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val h = maxHeight.value
                    key(selectedIdx) {
                        val bounce = remember(selectedIdx) { Animatable(0.72f) }
                        LaunchedEffect(selectedIdx) {
                            bounce.snapTo(0.55f)
                            bounce.animateTo(
                                targetValue = 1.12f,
                                animationSpec = tween(durationMillis = 420)
                            )
                            bounce.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                            )
                        }
                        Row(Modifier.fillMaxSize().scale(bounce.value), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        Text("${item.upper}${item.lower}", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = (h * 0.4f).sp, color = SkyBlue, maxLines = 1)
                        Text(item.emoji, fontSize = (h * 0.55f).sp, maxLines = 1)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(item.wordEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = (h * 0.13f).sp, color = InkDark, maxLines = 1)
                            UrduText(item.wordUr, fontSize = (h * 0.11f).sp, color = InkSoft, maxLines = 1, lineHeightFactor = 2.15f)
                        }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CapitalSmallMatchGame(
    letters: List<com.example.data.model.EnglishLetterItem>,
    onWin: (Int) -> Unit,
    onTapPair: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var round by remember { mutableIntStateOf(0) }
    val pool = remember(round) { letters.shuffled().take(4) }
    val lowers = remember(pool) { pool.shuffled() }
    var selectedUpper by remember(round) { mutableStateOf<Char?>(null) }
    var matched by remember(round) { mutableStateOf<Set<Char>>(emptySet()) }

    GameCard(
        modifier = modifier,
        info = {
            Text("Match BIG & small Letters!", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = SkyBlue)
            
            if (matched.size == pool.size) {
                ToyButton(text = "Play Again!", color = MeadowGreen, compact = true, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        },
        play = {
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    pool.forEach { item ->
                        val isMatched = matched.contains(item.upper)
                        val isSel = selectedUpper == item.upper
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .testTag("match_up_${pool.indexOf(item)}")
                                .clickable(enabled = !isMatched) { selectedUpper = item.upper },
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                isMatched -> MeadowGreen
                                isSel -> SunGold
                                else -> SkyBlueSoft
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(item.upper.toString(), fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = if (isMatched) CardWhite else InkDark)
                            }
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    lowers.forEach { item ->
                        val isMatched = matched.contains(item.upper)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .testTag("match_low_${lowers.indexOf(item)}")
                                .clickable(enabled = !isMatched && selectedUpper != null) {
                                    if (selectedUpper == item.upper) {
                                        val next = matched + item.upper
                                        matched = next
                                        selectedUpper = null
                                        onTapPair(true)
                                        if (next.size == pool.size) onWin(round)
                                    } else {
                                        onTapPair(false)
                                        selectedUpper = null
                                    }
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isMatched) MeadowGreen else Color(0xFFFFF3E0)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(item.lower.toString(), fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = if (isMatched) CardWhite else Tangerine)
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun EnglishQuizGame(
    letters: List<com.example.data.model.EnglishLetterItem>,
    onAnswer: (Boolean, String) -> Unit,
    onPrompt: (com.example.data.model.EnglishLetterItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var round by remember { mutableIntStateOf(0) }
    val target = remember(round) { letters.random() }
    val options = remember(target) {
        (listOf(target) + letters.filter { it.upper != target.upper }.shuffled().take(3)).shuffled()
    }
    var picked by remember(round) { mutableStateOf<Char?>(null) }

    GameCard(
        modifier = modifier,
        info = {
            Text("Which letter starts with:", fontFamily = FredokaFontFamily, fontSize = 15.sp, color = InkSoft)
            Text("${target.emoji} ${target.wordEn}", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = InkDark)
            ToyButton(text = "Hear Word", icon = Icons.AutoMirrored.Rounded.VolumeUp, color = SkyBlue, compact = true, onClick = { onPrompt(target) }, modifier = Modifier.fillMaxWidth())
            
            if (picked == target.upper) {
                ToyButton(text = "Next Letter →", color = MeadowGreen, compact = true, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        },
        play = {
            Column(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { opt ->
                            val isPicked = picked == opt.upper
                            val right = opt.upper == target.upper
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("en_option_${options.indexOf(opt)}")
                                    .clickable {
                                        picked = opt.upper
                                        onAnswer(right, "en_quiz_${target.upper}")
                                    },
                                shape = RoundedCornerShape(20.dp),
                                color = when {
                                    isPicked && right -> MeadowGreen
                                    isPicked && !right -> Color(0xFFFF8A65)
                                    else -> SkyBlueSoft
                                }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("${opt.upper}${opt.lower}", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 30.sp, color = if (isPicked) CardWhite else SkyBlue)
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}
