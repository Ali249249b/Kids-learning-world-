package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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

// SCREEN 8: English Alphabet A-Z (Phonics, Capital-Small Match, Quiz)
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
                    text = { Text(label, fontFamily = FredokaFontFamily, fontSize = 14.sp) }
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TeacherBanner(
                character = state.selectedCharacter,
                mood = state.teacherMood,
                isSpeaking = state.isSpeaking,
                messageEn = "${item.upper} is for ${item.wordEn}! ${item.phonics}",
                messageUr = "${item.upper} سے ${item.wordUr}",
                onSpeak = { viewModel.speakTeacher("${item.upper}, ${item.wordEn}!", "${item.upper} سے ${item.wordUr}") }
            )
            Spacer(Modifier.height(12.dp))

            when (tabIndex) {
                0 -> {
                    var pop by remember { mutableStateOf(false) }
                    val scale by animateFloatAsState(if (pop) 1.07f else 1f, spring(dampingRatio = 0.5f), label = "pop")
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .scale(scale)
                            .clickable {
                                pop = !pop
                                viewModel.soundEngine.playLetterChime(item.index)
                                viewModel.speakTeacher("${item.upper} is for ${item.wordEn}", "${item.upper} سے ${item.wordUr}")
                                viewModel.completeLesson(CategoryId.ENGLISH_ALPHABET, "en_${item.upper}", 1)
                            },
                        shape = RoundedCornerShape(32.dp),
                        color = CardWhite,
                        shadowElevation = 6.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .border(3.dp, SkyBlue.copy(alpha = 0.25f), RoundedCornerShape(30.dp))
                                .padding(horizontal = 18.dp, vertical = 14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(item.upper.toString(), fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 72.sp, color = SkyBlue)
                                Spacer(Modifier.width(10.dp))
                                Text(item.lower.toString(), fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 54.sp, color = Tangerine)
                            }
                            Text(item.phonics, fontFamily = FredokaFontFamily, fontSize = 15.sp, color = InkSoft)
                            Spacer(Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(item.emoji, fontSize = 46.sp)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(item.wordEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = InkDark)
                                    UrduText(item.wordUr, fontSize = 19.sp, color = InkSoft)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            ToyButton(
                                text = "Listen Phonics",
                                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                color = SkyBlue,
                                onClick = {
                                    viewModel.soundEngine.playLetterChime(item.index)
                                    viewModel.speakTeacher("${item.upper}! ${item.wordEn}! ${item.phonics}", "${item.upper} سے ${item.wordUr}", CharacterMood.TALKING)
                                    viewModel.completeLesson(CategoryId.ENGLISH_ALPHABET, "en_${item.upper}", 1)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "english_listen_button"
                            )
                            Spacer(Modifier.height(10.dp))
                            SpeakPracticeButton(
                                targetWord = item.wordEn,
                                languageTag = "en-US",
                                onResult = { ok, _ ->
                                    if (ok) viewModel.recordQuizAnswer(CategoryId.ENGLISH_ALPHABET, true, "en_say_${item.upper}")
                                }
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ToyButton(
                            text = "Prev",
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            color = SkyBlue,
                            onClick = {
                                selectedIdx = (selectedIdx - 1 + letters.size) % letters.size
                                val l = letters[selectedIdx]
                                viewModel.speakTeacher("${l.upper} for ${l.wordEn}", "${l.upper} سے ${l.wordUr}")
                            },
                            modifier = Modifier.weight(1f)
                        )
                        ToyButton(
                            text = "Next",
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            color = SunGold,
                            contentColor = InkDark,
                            onClick = {
                                selectedIdx = (selectedIdx + 1) % letters.size
                                val l = letters[selectedIdx]
                                viewModel.speakTeacher("${l.upper} for ${l.wordEn}", "${l.upper} سے ${l.wordUr}")
                                viewModel.completeLesson(CategoryId.ENGLISH_ALPHABET, "en_${l.upper}", 1)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(letters) { idx, l ->
                            val active = idx == selectedIdx
                            Surface(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clickable {
                                        selectedIdx = idx
                                        viewModel.soundEngine.playLetterChime(idx)
                                        viewModel.speakTeacher("${l.upper} for ${l.wordEn}", "${l.upper} سے ${l.wordUr}")
                                        viewModel.completeLesson(CategoryId.ENGLISH_ALPHABET, "en_${l.upper}", 1)
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) SkyBlue else CardWhite,
                                shadowElevation = 2.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        "${l.upper}${l.lower}",
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = if (active) CardWhite else InkDark
                                    )
                                }
                            }
                        }
                    }
                }
                1 -> CapitalSmallMatchGame(
                    letters = letters,
                    onWin = { viewModel.completeLesson(CategoryId.ENGLISH_ALPHABET, "en_match_$it", 2, celebrate = true) },
                    onTapPair = { ok -> viewModel.recordQuizAnswer(CategoryId.ENGLISH_ALPHABET, ok) }
                )
                else -> EnglishQuizGame(
                    letters = letters,
                    onAnswer = { ok, key -> viewModel.recordQuizAnswer(CategoryId.ENGLISH_ALPHABET, ok, if (ok) key else null) },
                    onPrompt = { t -> viewModel.speakTeacher("Find letter ${t.upper} for ${t.wordEn}", "حرف ${t.upper} تلاش کریں") }
                )
            }
        }
    }
}

@Composable
private fun CapitalSmallMatchGame(
    letters: List<com.example.data.model.EnglishLetterItem>,
    onWin: (Int) -> Unit,
    onTapPair: (Boolean) -> Unit
) {
    var round by remember { mutableIntStateOf(0) }
    val pool = remember(round) { letters.shuffled().take(4) }
    val lowers = remember(pool) { pool.shuffled() }
    var selectedUpper by remember(round) { mutableStateOf<Char?>(null) }
    var matched by remember(round) { mutableStateOf<Set<Char>>(emptySet()) }

    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Match BIG & small Letters!", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = SkyBlue)
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    pool.forEach { item ->
                        val isMatched = matched.contains(item.upper)
                        val isSel = selectedUpper == item.upper
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
                                .clickable(enabled = !isMatched) { selectedUpper = item.upper },
                            shape = RoundedCornerShape(18.dp),
                            color = when {
                                isMatched -> MeadowGreen
                                isSel -> SunGold
                                else -> SkyBlueSoft
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(item.upper.toString(), fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = if (isMatched) CardWhite else InkDark)
                            }
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    lowers.forEach { item ->
                        val isMatched = matched.contains(item.upper)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(60.dp)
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
                            shape = RoundedCornerShape(18.dp),
                            color = if (isMatched) MeadowGreen else Color(0xFFFFF3E0)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(item.lower.toString(), fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = if (isMatched) CardWhite else Tangerine)
                            }
                        }
                    }
                }
            }
            if (matched.size == pool.size) {
                Spacer(Modifier.height(14.dp))
                ToyButton(text = "Play Again!", color = MeadowGreen, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun EnglishQuizGame(
    letters: List<com.example.data.model.EnglishLetterItem>,
    onAnswer: (Boolean, String) -> Unit,
    onPrompt: (com.example.data.model.EnglishLetterItem) -> Unit
) {
    var round by remember { mutableIntStateOf(0) }
    val target = remember(round) { letters.random() }
    val options = remember(target) {
        (listOf(target) + letters.filter { it.upper != target.upper }.shuffled().take(3)).shuffled()
    }
    var picked by remember(round) { mutableStateOf<Char?>(null) }

    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Which letter starts with:", fontFamily = FredokaFontFamily, fontSize = 18.sp, color = InkSoft)
            Text("${target.emoji} ${target.wordEn}", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = InkDark)
            Spacer(Modifier.height(8.dp))
            ToyButton(text = "Hear Word", icon = Icons.AutoMirrored.Rounded.VolumeUp, color = SkyBlue, onClick = { onPrompt(target) })
            Spacer(Modifier.height(16.dp))
            options.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { opt ->
                        val isPicked = picked == opt.upper
                        val right = opt.upper == target.upper
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(92.dp)
                                .clickable {
                                    picked = opt.upper
                                    onAnswer(right, "en_quiz_${target.upper}")
                                },
                            shape = RoundedCornerShape(22.dp),
                            color = when {
                                isPicked && right -> MeadowGreen
                                isPicked && !right -> Color(0xFFFF8A65)
                                else -> SkyBlueSoft
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("${opt.upper}${opt.lower}", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 36.sp, color = if (isPicked) CardWhite else SkyBlue)
                            }
                        }
                    }
                }
            }
            if (picked == target.upper) {
                Spacer(Modifier.height(12.dp))
                ToyButton(text = "Next Letter →", color = MeadowGreen, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
