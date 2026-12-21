package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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

// SCREEN 8: English Alphabet A-Z — Single-Screen Responsive Portrait Layout
@Composable
fun EnglishAlphabetScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit
) {
    val letters = EducationalContent.englishAlphabet
    var tabIndex by remember { mutableIntStateOf(0) }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val item = letters[selectedIdx]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyBlueSoft, SkyCream)))
    ) {
        TopGameBar(
            titleEn = "English Alphabet A–Z",
            titleUr = "انگریزی حروف اور آواز",
            stars = state.settings.totalStars,
            onBack = onBack,
            onRepeatAudio = { viewModel.repeatAudio() },
            accentColor = SkyBlue
        )
        TabRow(selectedTabIndex = tabIndex, containerColor = CardWhite, contentColor = SkyBlue) {
            listOf("Phonics", "A↔a Match", "Quiz").forEachIndexed { idx, label ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx; viewModel.soundEngine.playTap() },
                    modifier = Modifier.height(38.dp),
                    text = { Text(label, fontFamily = FredokaFontFamily, fontSize = 13.sp, maxLines = 1) }
                )
            }
        }
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 960.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            val isCompact = maxHeight < 540.dp
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 10.dp)
            ) {
                TeacherBanner(
                    character = state.selectedCharacter,
                    mood = state.teacherMood,
                    isSpeaking = state.isSpeaking,
                    messageEn = "${item.upper} is for ${item.wordEn}! ${item.phonics}",
                    messageUr = "${item.upper} سے ${item.wordUr}",
                    compact = true,
                    onSpeak = { viewModel.speakTeacher("${item.upper}, ${item.wordEn}!", "${item.upper} سے ${item.wordUr}") }
                )

                when (tabIndex) {
                    0 -> {
                        var pop by remember { mutableStateOf(false) }
                        val scale by animateFloatAsState(if (pop) 1.04f else 1f, spring(dampingRatio = 0.5f), label = "pop")
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .scale(scale)
                                .clickable {
                                    pop = !pop
                                    viewModel.soundEngine.playLetterChime(item.index)
                                    viewModel.speakTeacher("${item.upper} is for ${item.wordEn}", "${item.upper} سے ${item.wordUr}")
                                    viewModel.completeLesson(CategoryId.ENGLISH_ALPHABET, "en_${item.upper}", 1)
                                },
                            shape = RoundedCornerShape(26.dp),
                            color = CardWhite,
                            shadowElevation = 5.dp
                        ) {
                            // Landscape hero: BIG Aa and its PICTURE side by
                            // side (A next to the apple), buttons in a side
                            // column. The word label sits BELOW the picture
                            // in normal flow, never over it, so the picture
                            // cannot hide behind the label (v1.6 screenshot:
                            // apple hidden behind its pill).
                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .border(2.5.dp, SkyBlue.copy(alpha = 0.25f), RoundedCornerShape(26.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                val heroH = maxHeight
                                val bigSp = (heroH.value * 0.52f).coerceIn(40f, 96f).sp
                                val smallSp = (heroH.value * 0.38f).coerceIn(30f, 72f).sp
                                // Picture shares its column with the word
                                // label below it (~46dp); size to the rest.
                                val picSp = ((heroH.value - 52f) * 0.72f).coerceIn(36f, 96f).sp
                                val buttonsWidth = if (maxWidth > 620.dp) 200.dp else 160.dp
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .background(SkyBlueSoft.copy(alpha = 0.65f), RoundedCornerShape(22.dp)),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                item.upper.toString(),
                                                fontFamily = FredokaFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = bigSp,
                                                color = SkyBlue,
                                                maxLines = 1
                                            )
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                item.lower.toString(),
                                                fontFamily = FredokaFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = smallSp,
                                                color = Tangerine,
                                                maxLines = 1
                                            )
                                        }
                                        Text(
                                            item.phonics,
                                            fontFamily = FredokaFontFamily,
                                            fontSize = 13.sp,
                                            color = InkSoft,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Column(
                                        modifier = Modifier
                                            .weight(1.15f)
                                            .fillMaxHeight()
                                            .background(Color(0xFFFFF3E0), RoundedCornerShape(22.dp)),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Text(item.emoji, fontSize = picSp, maxLines = 1)
                                        Spacer(Modifier.height(2.dp))
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = CardWhite.copy(alpha = 0.94f),
                                            shadowElevation = 2.dp
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center,
                                                modifier = Modifier.padding(horizontal = 10.dp)
                                            ) {
                                                Text(
                                                    item.wordEn,
                                                    fontFamily = FredokaFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 16.sp,
                                                    color = InkDark,
                                                    maxLines = 1
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                UrduText(item.wordUr, fontSize = 15.sp, color = InkSoft, maxLines = 1, lineHeightFactor = 2.15f)
                                            }
                                        }
                                    }
                                    Column(
                                        modifier = Modifier.width(buttonsWidth).fillMaxHeight(),
                                        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically)
                                    ) {
                                        ToyButton(
                                            text = "Listen",
                                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                            color = SkyBlue,
                                            compact = true,
                                            onClick = {
                                                viewModel.soundEngine.playLetterChime(item.index)
                                                viewModel.speakTeacher("${item.upper}! ${item.wordEn}! ${item.phonics}", "${item.upper} سے ${item.wordUr}", CharacterMood.TALKING)
                                                viewModel.completeLesson(CategoryId.ENGLISH_ALPHABET, "en_${item.upper}", 1)
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            testTag = "english_listen_button"
                                        )
                                        SpeakPracticeButton(
                                            targetWord = item.wordEn,
                                            languageTag = "en-US",
                                            compact = true,
                                            onResult = { ok, _ ->
                                                if (ok) viewModel.recordQuizAnswer(CategoryId.ENGLISH_ALPHABET, true, "en_say_${item.upper}")
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                        // Prev / letter strip / Next in ONE 40dp row, fully visible
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ToyButton(
                                text = "Prev",
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                color = SkyBlue,
                                compact = true,
                                onClick = {
                                    selectedIdx = (selectedIdx - 1 + letters.size) % letters.size
                                    val l = letters[selectedIdx]
                                    viewModel.speakTeacher("${l.upper} for ${l.wordEn}", "${l.upper} سے ${l.wordUr}")
                                },
                                modifier = Modifier.weight(0.65f)
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.weight(2.2f)
                            ) {
                                itemsIndexed(letters) { idx, l ->
                                    val active = idx == selectedIdx
                                    Surface(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clickable {
                                                selectedIdx = idx
                                                viewModel.soundEngine.playLetterChime(idx)
                                                viewModel.speakTeacher("${l.upper} for ${l.wordEn}", "${l.upper} سے ${l.wordUr}")
                                                viewModel.completeLesson(CategoryId.ENGLISH_ALPHABET, "en_${l.upper}", 1)
                                            },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (active) SkyBlue else CardWhite,
                                        shadowElevation = 2.dp
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                "${l.upper}${l.lower}",
                                                fontFamily = FredokaFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = if (active) CardWhite else InkDark,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                            ToyButton(
                                text = "Next",
                                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                color = SunGold,
                                contentColor = InkDark,
                                compact = true,
                                onClick = {
                                    selectedIdx = (selectedIdx + 1) % letters.size
                                    val l = letters[selectedIdx]
                                    viewModel.speakTeacher("${l.upper} for ${l.wordEn}", "${l.upper} سے ${l.wordUr}")
                                    viewModel.completeLesson(CategoryId.ENGLISH_ALPHABET, "en_${l.upper}", 1)
                                },
                                modifier = Modifier.weight(0.65f)
                            )
                        }
                    }

                    1 -> CapitalSmallMatchGame(
                        letters = letters,
                        onWin = { viewModel.completeLesson(CategoryId.ENGLISH_ALPHABET, "en_match_$it", 2, celebrate = true) },
                        onTapPair = { ok -> viewModel.recordQuizAnswer(CategoryId.ENGLISH_ALPHABET, ok) },
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    )

                    else -> EnglishQuizGame(
                        letters = letters,
                        onAnswer = { ok, key -> viewModel.recordQuizAnswer(CategoryId.ENGLISH_ALPHABET, ok, if (ok) key else null) },
                        onPrompt = { t -> viewModel.speakTeacher("Find letter ${t.upper} for ${t.wordEn}", "حرف ${t.upper} تلاش کریں") },
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    )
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

    Surface(modifier = modifier, shape = RoundedCornerShape(26.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Match BIG & small Letters!", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = SkyBlue)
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
            if (matched.size == pool.size) {
                ToyButton(text = "Play Again!", color = MeadowGreen, compact = true, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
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

    Surface(modifier = modifier, shape = RoundedCornerShape(26.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Which letter starts with:", fontFamily = FredokaFontFamily, fontSize = 15.sp, color = InkSoft)
            Text("${target.emoji} ${target.wordEn}", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = InkDark)
            ToyButton(text = "Hear Word", icon = Icons.AutoMirrored.Rounded.VolumeUp, color = SkyBlue, compact = true, onClick = { onPrompt(target) }, modifier = Modifier.fillMaxWidth())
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
                                    Text("${opt.upper}${opt.lower}", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 34.sp, color = if (isPicked) CardWhite else SkyBlue)
                                }
                            }
                        }
                    }
                }
            }
            if (picked == target.upper) {
                ToyButton(text = "Next Letter →", color = MeadowGreen, compact = true, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
