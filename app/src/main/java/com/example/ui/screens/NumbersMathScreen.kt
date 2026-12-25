package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.core.tween
import com.example.ui.components.GameCard
import androidx.compose.ui.unit.min
import com.example.ui.components.SegmentTabs
import com.example.ui.components.PopupButton
import com.example.ui.components.BigPopup
import com.example.ui.components.FitGrid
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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

private val numberTileColors = listOf(
    Color(0xFFE85D75), Color(0xFFFF9F1C), Color(0xFF2EC4B6), Color(0xFF3A86FF),
    Color(0xFF9B5DE5), Color(0xFFF15BB5), Color(0xFF00A896), Color(0xFFFF6B35)
)

// SCREEN 9: Numbers & Mathematics — Single-Screen Responsive Portrait Layout
@Composable
fun NumbersMathScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit
) {
    val isPreschool = state.settings.ageGroup == "3-5"
    val maxNumber = if (isPreschool) 20 else 100
    val allNumbers = remember(isPreschool) { EducationalContent.numbers1To100.take(maxNumber) }
    var tabIndex by remember(isPreschool) { mutableIntStateOf(0) }
    var page by remember { mutableIntStateOf(0) }
    var selectedNum by remember { mutableIntStateOf(1) }
    var open by remember { mutableStateOf(false) }

    fun show(v: Int) {
        selectedNum = v.coerceIn(1, maxNumber)
        page = (selectedNum - 1) / 20
        open = true
        val n = allNumbers[selectedNum - 1]
        viewModel.speakTeacher(n.wordEn, n.wordUr)
        viewModel.completeLesson(CategoryId.NUMBERS_MATH, "num_${n.value}", 1)
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(TangerineSoft, SkyCream)))) {
        Column(Modifier.fillMaxSize()) {
            TopGameBar(
                titleEn = "Numbers & Math",
                titleUr = "گنتی اور حساب",
                stars = state.settings.totalStars,
                onBack = onBack,
                accentColor = Tangerine
            )
            SegmentTabs(if (isPreschool) listOf("1–20", "Count Fruits") else listOf("1–100", "Count Fruits", "Add & Sub"), tabIndex, Tangerine) {
                tabIndex = it; viewModel.soundEngine.playTap()
            }
        when (tabIndex) {
            0 -> Column(Modifier.weight(1f).fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(maxNumber / 20) { p ->
                        PopupButton("${p * 20 + 1}–${p * 20 + 20}", if (p == page) Tangerine else InkSoft, "number_page_$p") { page = p }
                    }
                }
                FitGrid(
                    count = 20, columns = 5, tagPrefix = "number",
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    color = { numberTileColors[it % numberTileColors.size] },
                    onClick = { show(page * 20 + it + 1) }
                ) { i, _, h ->
                    val n = allNumbers[page * 20 + i]
                    Text("${n.value}  ${n.urduDigits}", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = (h.value * 0.4f).coerceIn(14f, 30f).sp, color = CardWhite, maxLines = 1)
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
                CountObjectsGame(
                    maxCount = if (isPreschool) 5 else 9,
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
                AddSubPuzzleGame(
                    onAnswer = { ok, key -> viewModel.recordQuizAnswer(CategoryId.NUMBERS_MATH, ok, if (ok) key else null) },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }
        }
        }

        AnimatedVisibility(
            visible = open,
            enter = scaleIn(animationSpec = tween(durationMillis = 2000)) + fadeIn(animationSpec = tween(durationMillis = 2000)),
            exit = scaleOut() + fadeOut()
        ) {
            val active = allNumbers[selectedNum - 1]
            BigPopup(
                accent = Tangerine,
                onClose = { open = false },
                onPrev = if (selectedNum > 1) ({ show(selectedNum - 1) }) else null,
                onNext = if (selectedNum < maxNumber) ({ show(selectedNum + 1) }) else null,
                actions = { PopupButton("Say", Tangerine, "number_say_button") { viewModel.speakTeacher(active.wordEn, active.wordUr) } }
            ) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val h = maxHeight.value
                    val countEmoji = listOf("🍎", "🍊", "🥭", "🍓", "⭐", "🌸", "🦆", "🐱")[(active.value - 1) % 8]
                    val thing = when {
                        active.value <= 5 -> 0.14f
                        active.value <= 20 -> 0.10f
                        active.value <= 50 -> 0.075f
                        else -> 0.05f
                    }
                    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${active.value}", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = (h * 0.36f).sp, color = Tangerine, maxLines = 1)
                            Text(active.urduDigits, fontWeight = FontWeight.Bold, fontSize = (h * 0.14f).sp, color = InkSoft, maxLines = 1)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            List(active.value) { countEmoji }.chunked(10).forEach { row ->
                                Text(row.joinToString(""), fontSize = (h * thing).sp, lineHeight = (h * thing * 1.1f).sp, maxLines = 1)
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(active.wordEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = (h * 0.09f).sp, color = InkDark, maxLines = 1)
                            UrduText(active.wordUr, fontSize = (h * 0.12f).sp, color = InkSoft, maxLines = 1, lineHeightFactor = 2.15f)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CountObjectsGame(maxCount: Int, onAnswer: (Boolean, String) -> Unit, modifier: Modifier = Modifier) {
    val emojis = listOf("🍎", "🍊", "🥭", "🍓", "🐱", "🦆", "⭐", "🌸")
    var round by remember { mutableIntStateOf(0) }
    val count = remember(round, maxCount) { (1..maxCount).random() }
    val emoji = remember(round) { emojis.random() }
    val options = remember(round) {
        val set = mutableSetOf(count)
        while (set.size < 4) set.add((1..(maxCount + 1)).random())
        set.shuffled()
    }
    var picked by remember(round) { mutableStateOf<Int?>(null) }

    GameCard(
        modifier = modifier,
        info = {
            Text("How many do you see?", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = InkDark)
            UrduText("یہ کتنے ہیں؟ گن کر بتائیں", fontSize = 15.sp, color = Tangerine, lineHeightFactor = 1.95f)
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(TangerineSoft, RoundedCornerShape(20.dp))
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = List(count) { emoji }.chunked(4).joinToString("\n") { it.joinToString("  ") },
                    fontSize = (maxHeight.value / 4.5f).coerceIn(14f, 36f).sp,
                    lineHeight = (maxHeight.value / 3.6f).coerceIn(18f, 44f).sp,
                    textAlign = TextAlign.Center
                )
            }
            
            if (picked == count) {
                ToyButton(text = "Next Puzzle →", color = MeadowGreen, compact = true, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        },
        play = {
            Column(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { opt ->
                            val isPicked = picked == opt
                            val right = opt == count
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("count_option_${options.indexOf(opt)}")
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
        }
    )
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

    GameCard(
        modifier = modifier,
        info = {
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
            
            if (picked == answer) {
                ToyButton(text = "Next Math Star →", color = MeadowGreen, compact = true, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        },
        play = {
            Column(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { opt ->
                            val isPicked = picked == opt
                            val right = opt == answer
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("math_option_${options.indexOf(opt)}")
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
        }
    )
}
