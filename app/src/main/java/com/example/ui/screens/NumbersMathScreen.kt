package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CategoryId
import com.example.data.model.EducationalContent
import com.example.ui.components.TeacherBanner
import com.example.ui.components.TopGameBar
import com.example.ui.components.ToyButton
import com.example.ui.components.UrduText
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSoft
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyCream
import com.example.ui.theme.SunGold
import com.example.ui.theme.Tangerine
import com.example.ui.theme.TangerineSoft
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel

// SCREEN 9: Numbers & Mathematics — Single-Screen Responsive Portrait Layout
@Composable
fun NumbersMathScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit
) {
    val allNumbers = EducationalContent.numbers1To100
    var tabIndex by remember { mutableIntStateOf(0) }
    var selectedNum by remember { mutableIntStateOf(1) }
    val active = allNumbers[selectedNum - 1]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(TangerineSoft, SkyCream)))
    ) {
        TopGameBar(
            titleEn = "Numbers & Math",
            titleUr = "گنتی اور حساب",
            stars = state.settings.totalStars,
            onBack = onBack,
            onRepeatAudio = { viewModel.repeatAudio() },
            accentColor = Tangerine
        )
        TabRow(selectedTabIndex = tabIndex, containerColor = CardWhite, contentColor = Tangerine) {
            listOf("1–100", "Count Fruits", "Add & Sub").forEachIndexed { idx, label ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx; viewModel.soundEngine.playTap() },
                    modifier = Modifier.height(38.dp),
                    text = { Text(label, fontFamily = FredokaFontFamily, fontSize = 13.sp, maxLines = 1) }
                )
            }
        }
        when (tabIndex) {
            0 -> Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 960.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Landscape hero: BIG number in the middle, and beside it
                // exactly that many things to count (1 = one apple,
                // 5 = five apples...), word + Say button on the side.
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("selected_number_card")
                        .clickable {
                            viewModel.soundEngine.playLetterChime(active.value)
                            viewModel.speakTeacher(active.wordEn, active.wordUr)
                        },
                    shape = RoundedCornerShape(22.dp),
                    color = CardWhite,
                    shadowElevation = 4.dp
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxSize()
                            .border(2.dp, Tangerine.copy(alpha = 0.3f), RoundedCornerShape(22.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        val heroH = maxHeight
                        val bigSp = (heroH.value * 0.55f).coerceIn(44f, 110f).sp
                        val countEmoji = listOf("🍎", "🍊", "🥭", "🍓", "⭐", "🌸", "🦆", "🐱")[(active.value - 1) % 8]
                        val thingSp = when {
                            active.value <= 5 -> 44.sp
                            active.value <= 10 -> 36.sp
                            active.value <= 20 -> 28.sp
                            active.value <= 50 -> 20.sp
                            else -> 15.sp
                        }
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(0.9f)
                                    .fillMaxHeight()
                                    .background(TangerineSoft.copy(alpha = 0.8f), RoundedCornerShape(20.dp)),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "${active.value}",
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = bigSp,
                                    color = Tangerine,
                                    maxLines = 1
                                )
                                Text(
                                    text = active.urduDigits,
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    color = InkSoft,
                                    maxLines = 1
                                )
                            }
                            // Exactly `value` things to count, in rows of 10
                            Box(
                                modifier = Modifier
                                    .weight(1.5f)
                                    .fillMaxHeight()
                                    .background(Color(0xFFFFF8E1), RoundedCornerShape(20.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    List(active.value) { countEmoji }
                                        .chunked(10)
                                        .forEach { rowItems ->
                                            Text(
                                                text = rowItems.joinToString(" "),
                                                fontSize = thingSp,
                                                maxLines = 1,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                }
                            }
                            Column(
                                modifier = Modifier.width(if (maxWidth > 620.dp) 170.dp else 140.dp).fillMaxHeight(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
                            ) {
                                Text(
                                    text = active.wordEn,
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 20.sp,
                                    color = InkDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                UrduText(
                                    text = active.wordUr,
                                    fontSize = 19.sp,
                                    color = InkSoft,
                                    lineHeightFactor = 2.15f,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center
                                )
                                ToyButton(
                                    text = "Say",
                                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                                    color = Tangerine,
                                    compact = true,
                                    onClick = { viewModel.speakTeacher(active.wordEn, active.wordUr) },
                                    modifier = Modifier.fillMaxWidth(),
                                    testTag = "number_say_button"
                                )
                            }
                        }
                    }
                }
                // Number strip: one fully-visible 44dp row (scroll sideways),
                // never a half-cut grid row at the bottom.
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(allNumbers) { n ->
                        val isSel = n.value == selectedNum
                        Surface(
                            modifier = Modifier
                                .size(width = 52.dp, height = 44.dp)
                                .clickable {
                                    selectedNum = n.value
                                    viewModel.soundEngine.playLetterChime(n.value)
                                    viewModel.speakTeacher(n.wordEn, n.wordUr)
                                    viewModel.completeLesson(CategoryId.NUMBERS_MATH, "num_${n.value}", 1)
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) Tangerine else CardWhite,
                            shadowElevation = if (isSel) 4.dp else 1.dp
                        ) {
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(n.value.toString(), fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = if (isSel) CardWhite else InkDark, maxLines = 1)
                                Text(n.urduDigits, fontSize = 11.sp, color = if (isSel) CardWhite.copy(alpha = 0.9f) else InkSoft, maxLines = 1)
                            }
                        }
                    }
                }
            }

            1 -> Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 960.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TeacherBanner(
                    character = state.selectedCharacter,
                    mood = state.teacherMood,
                    isSpeaking = state.isSpeaking,
                    messageEn = state.teacherMessageEn,
                    messageUr = state.teacherMessageUr,
                    compact = true,
                    onSpeak = { viewModel.speakTeacher("Count the items carefully!", "پھل اور جانور غور سے گنیں!") }
                )
                CountObjectsGame(
                    onAnswer = { ok, key -> viewModel.recordQuizAnswer(CategoryId.NUMBERS_MATH, ok, if (ok) key else null) },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }

            else -> Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 960.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TeacherBanner(
                    character = state.selectedCharacter,
                    mood = state.teacherMood,
                    isSpeaking = state.isSpeaking,
                    messageEn = state.teacherMessageEn,
                    messageUr = state.teacherMessageUr,
                    compact = true,
                    onSpeak = { viewModel.speakTeacher("Let's solve a fun math puzzle!", "آؤ ایک آسان حساب حل کریں!") }
                )
                AddSubPuzzleGame(
                    onAnswer = { ok, key -> viewModel.recordQuizAnswer(CategoryId.NUMBERS_MATH, ok, if (ok) key else null) },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun CountObjectsGame(onAnswer: (Boolean, String) -> Unit, modifier: Modifier = Modifier) {
    val emojis = listOf("🍎", "🍊", "🥭", "🍓", "🐱", "🦆", "⭐", "🌸")
    var round by remember { mutableIntStateOf(0) }
    val count = remember(round) { (2..9).random() }
    val emoji = remember(round) { emojis.random() }
    val options = remember(round) {
        val set = mutableSetOf(count)
        while (set.size < 4) set.add((1..10).random())
        set.shuffled()
    }
    var picked by remember(round) { mutableStateOf<Int?>(null) }

    Surface(modifier = modifier, shape = RoundedCornerShape(26.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("How many do you see?", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = InkDark)
            UrduText("یہ کتنے ہیں؟ گن کر بتائیں", fontSize = 15.sp, color = Tangerine, lineHeightFactor = 1.95f)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(TangerineSoft, RoundedCornerShape(20.dp))
                    .padding(10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = List(count) { emoji }.chunked(4).joinToString("\n") { it.joinToString("  ") },
                    fontSize = 36.sp,
                    textAlign = TextAlign.Center
                )
            }
            Column(modifier = Modifier.fillMaxWidth().weight(0.9f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { opt ->
                            val isPicked = picked == opt
                            val right = opt == count
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable {
                                        picked = opt
                                        onAnswer(right, "count_$round")
                                    },
                                shape = RoundedCornerShape(18.dp),
                                color = when {
                                    isPicked && right -> MeadowGreen
                                    isPicked && !right -> Color(0xFFFF8A65)
                                    else -> SunGold.copy(alpha = 0.22f)
                                }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        "$opt (${EducationalContent.toUrduDigits(opt)})",
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 22.sp,
                                        color = if (isPicked) CardWhite else InkDark
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (picked == count) {
                ToyButton(text = "Next Puzzle →", color = MeadowGreen, compact = true, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun AddSubPuzzleGame(onAnswer: (Boolean, String) -> Unit, modifier: Modifier = Modifier) {
    var round by remember { mutableIntStateOf(0) }
    val isAdd = remember(round) { round % 2 == 0 }
    val a = remember(round) { if (isAdd) (1..5).random() else (4..9).random() }
    val b = remember(round) { if (isAdd) (1..4).random() else (1..(a - 1)).random() }
    val answer = if (isAdd) a + b else a - b
    val options = remember(round) {
        val set = mutableSetOf(answer)
        while (set.size < 4) set.add((0..10).random())
        set.shuffled()
    }
    var picked by remember(round) { mutableStateOf<Int?>(null) }

    Surface(modifier = modifier, shape = RoundedCornerShape(26.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    if (isAdd) "Addition •" else "Subtraction •",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = Tangerine
                )
                UrduText(
                    text = if (isAdd) "جمع" else "تفریق",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Tangerine,
                    lineHeightFactor = 1.95f
                )
            }
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isAdd) "$a + $b = ?" else "$a − $b = ?",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 40.sp,
                    color = InkDark
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${"🍎".repeat(a)}  ${if (isAdd) "+" else "−"}  ${"🍎".repeat(b)}",
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center
                )
            }
            Column(modifier = Modifier.fillMaxWidth().weight(0.95f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { opt ->
                            val isPicked = picked == opt
                            val right = opt == answer
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable {
                                        picked = opt
                                        onAnswer(right, "math_${if (isAdd) "add" else "sub"}_$round")
                                    },
                                shape = RoundedCornerShape(18.dp),
                                color = when {
                                    isPicked && right -> MeadowGreen
                                    isPicked && !right -> Color(0xFFFF8A65)
                                    else -> TangerineSoft
                                }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        opt.toString(),
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 26.sp,
                                        color = if (isPicked) CardWhite else Tangerine
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (picked == answer) {
                ToyButton(text = "Next Math Star →", color = MeadowGreen, compact = true, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
