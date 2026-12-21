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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.text.font.FontWeight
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

// SCREEN 9: Numbers & Mathematics (1-100 Counting, Count Fruits/Animals, Visual + / -)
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
                    text = { Text(label, fontFamily = FredokaFontFamily, fontSize = 14.sp) }
                )
            }
        }
        when (tabIndex) {
            0 -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            viewModel.soundEngine.playLetterChime(active.value)
                            viewModel.speakTeacher(active.wordEn, active.wordUr)
                        },
                    shape = RoundedCornerShape(26.dp),
                    color = CardWhite,
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier
                            .border(2.dp, Tangerine.copy(alpha = 0.3f), RoundedCornerShape(26.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text("${active.value}  |  ${active.urduDigits}", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp, color = Tangerine)
                            Text(active.wordEn, fontFamily = FredokaFontFamily, fontSize = 18.sp, color = InkDark)
                            UrduText(active.wordUr, fontSize = 18.sp, color = InkSoft)
                        }
                        ToyButton(
                            text = "Say",
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            color = Tangerine,
                            onClick = { viewModel.speakTeacher(active.wordEn, active.wordUr) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 62.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(allNumbers) { n ->
                        val isSel = n.value == selectedNum
                        Surface(
                            modifier = Modifier
                                .height(58.dp)
                                .clickable {
                                    selectedNum = n.value
                                    viewModel.soundEngine.playLetterChime(n.value)
                                    viewModel.speakTeacher(n.wordEn, n.wordUr)
                                    viewModel.completeLesson(CategoryId.NUMBERS_MATH, "num_${n.value}", 1)
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSel) Tangerine else CardWhite,
                            shadowElevation = if (isSel) 4.dp else 1.dp
                        ) {
                            Column(
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(n.value.toString(), fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = if (isSel) CardWhite else InkDark)
                                Text(n.urduDigits, fontSize = 11.sp, color = if (isSel) CardWhite.copy(alpha = 0.9f) else InkSoft)
                            }
                        }
                    }
                }
            }
            1 -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                TeacherBanner(
                    character = state.selectedCharacter,
                    mood = state.teacherMood,
                    isSpeaking = state.isSpeaking,
                    messageEn = state.teacherMessageEn,
                    messageUr = state.teacherMessageUr,
                    onSpeak = { viewModel.speakTeacher("Count the items carefully!", "پھل اور جانور غور سے گنیں!") }
                )
                Spacer(Modifier.height(12.dp))
                CountObjectsGame(
                    onAnswer = { ok, key -> viewModel.recordQuizAnswer(CategoryId.NUMBERS_MATH, ok, if (ok) key else null) }
                )
            }
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                TeacherBanner(
                    character = state.selectedCharacter,
                    mood = state.teacherMood,
                    isSpeaking = state.isSpeaking,
                    messageEn = state.teacherMessageEn,
                    messageUr = state.teacherMessageUr,
                    onSpeak = { viewModel.speakTeacher("Let's solve a fun math puzzle!", "آؤ ایک آسان حساب حل کریں!") }
                )
                Spacer(Modifier.height(12.dp))
                AddSubPuzzleGame(
                    onAnswer = { ok, key -> viewModel.recordQuizAnswer(CategoryId.NUMBERS_MATH, ok, if (ok) key else null) }
                )
            }
        }
    }
}

@Composable
private fun CountObjectsGame(onAnswer: (Boolean, String) -> Unit) {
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

    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("How many do you see?", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = InkDark)
            UrduText("یہ کتنے ہیں؟ گن کر بتائیں", fontSize = 16.sp, color = Tangerine)
            Spacer(Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(TangerineSoft, RoundedCornerShape(22.dp))
                    .padding(18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = List(count) { emoji }.chunked(4).joinToString("\n") { it.joinToString("  ") },
                    fontSize = 38.sp
                )
            }
            Spacer(Modifier.height(16.dp))
            options.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { opt ->
                        val isPicked = picked == opt
                        val right = opt == count
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(68.dp)
                                .clickable {
                                    picked = opt
                                    onAnswer(right, "count_$round")
                                },
                            shape = RoundedCornerShape(20.dp),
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
            if (picked == count) {
                Spacer(Modifier.height(12.dp))
                ToyButton(text = "Next Puzzle →", color = MeadowGreen, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun AddSubPuzzleGame(onAnswer: (Boolean, String) -> Unit) {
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

    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                if (isAdd) "Addition • جمع" else "Subtraction • تفریق",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Tangerine
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (isAdd) "$a + $b = ?" else "$a − $b = ?",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 42.sp,
                color = InkDark
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "${"🍎".repeat(a)}  ${if (isAdd) "+" else "−"}  ${"🍎".repeat(b)}",
                fontSize = 24.sp
            )
            Spacer(Modifier.height(16.dp))
            options.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { opt ->
                        val isPicked = picked == opt
                        val right = opt == answer
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(68.dp)
                                .clickable {
                                    picked = opt
                                    onAnswer(right, "math_${if (isAdd) "add" else "sub"}_$round")
                                },
                            shape = RoundedCornerShape(20.dp),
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
            if (picked == answer) {
                Spacer(Modifier.height(12.dp))
                ToyButton(text = "Next Math Star →", color = MeadowGreen, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
