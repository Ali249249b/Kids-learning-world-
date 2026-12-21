package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CategoryId
import com.example.ui.components.TopGameBar
import com.example.ui.components.ToyButton
import com.example.ui.components.UrduText
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSoft
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.RoyalPlumSoft
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyCream
import com.example.ui.theme.SunGold
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// SCREEN 13: Memory Games — Single-Screen Responsive Portrait Layout
@Composable
fun MemoryGamesScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RoyalPlumSoft, SkyCream)))
    ) {
        TopGameBar(
            titleEn = "Memory Games",
            titleUr = "ذہنی اور یادداشت کے کھیل",
            stars = state.settings.totalStars,
            onBack = onBack,
            accentColor = RoyalPlum
        )
        TabRow(selectedTabIndex = tabIndex, containerColor = CardWhite, contentColor = RoyalPlum) {
            listOf("Card Match", "Sequence", "Hidden Item").forEachIndexed { idx, label ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx; viewModel.soundEngine.playTap() },
                    modifier = Modifier.height(42.dp),
                    text = { Text(label, fontFamily = FredokaFontFamily, fontSize = 13.sp, maxLines = 1) }
                )
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .align(Alignment.CenterHorizontally)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val gameMod = Modifier.weight(1f).fillMaxWidth()
            when (tabIndex) {
                0 -> CardMatchMemoryGame(viewModel, gameMod)
                1 -> SequenceMemoryGame(viewModel, gameMod)
                else -> HiddenObjectGame(viewModel, gameMod)
            }
        }
    }
}

private data class MemoryCard(val id: Int, val symbol: String)

@Composable
private fun CardMatchMemoryGame(viewModel: KidsViewModel, modifier: Modifier = Modifier) {
    val symbols = listOf("🦁", "🐼", "🍎", "⭐", "🦋", "🌙")
    var gameSeed by remember { mutableIntStateOf(0) }
    val deck = remember(gameSeed) {
        (symbols + symbols).shuffled().mapIndexed { idx, s -> MemoryCard(idx, s) }
    }
    var flipped by remember(gameSeed) { mutableStateOf<List<Int>>(emptyList()) }
    var matched by remember(gameSeed) { mutableStateOf<Set<Int>>(emptySet()) }
    var moves by remember(gameSeed) { mutableIntStateOf(0) }
    var locked by remember(gameSeed) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Surface(modifier = modifier, shape = RoundedCornerShape(26.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Find Matching Pairs!", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = RoyalPlum)
                Text("Moves: $moves", fontFamily = FredokaFontFamily, fontSize = 14.sp, color = InkSoft)
            }
            Column(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                deck.chunked(3).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { card ->
                            val isOpen = flipped.contains(card.id) || matched.contains(card.id)
                            val isMatched = matched.contains(card.id)
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable(enabled = !locked && !isOpen) {
                                        viewModel.soundEngine.playFlip()
                                        val nowFlipped = flipped + card.id
                                        flipped = nowFlipped
                                        if (nowFlipped.size == 2) {
                                            moves++
                                            val c1 = deck[nowFlipped[0]]
                                            val c2 = deck[nowFlipped[1]]
                                            if (c1.symbol == c2.symbol) {
                                                viewModel.soundEngine.playSuccess()
                                                val newMatched = matched + c1.id + c2.id
                                                matched = newMatched
                                                flipped = emptyList()
                                                if (newMatched.size == deck.size) {
                                                    viewModel.completeLesson(CategoryId.MEMORY_GAMES, "cards_$gameSeed", 3, celebrate = true)
                                                }
                                            } else {
                                                locked = true
                                                scope.launch {
                                                    delay(650L)
                                                    flipped = emptyList()
                                                    locked = false
                                                }
                                            }
                                        }
                                    },
                                shape = RoundedCornerShape(18.dp),
                                color = when {
                                    isMatched -> MeadowGreen.copy(alpha = 0.22f)
                                    isOpen -> SunGold.copy(alpha = 0.22f)
                                    else -> RoyalPlum
                                },
                                shadowElevation = 2.dp
                            ) {
                                Box(
                                    modifier = Modifier.border(2.dp, if (isMatched) MeadowGreen else Color.Transparent, RoundedCornerShape(18.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isOpen) card.symbol else "?",
                                        fontSize = if (isOpen) 34.sp else 26.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isOpen) InkDark else CardWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }
            ToyButton(
                text = if (matched.size == deck.size) "Play New Round!" else "Shuffle Cards",
                color = if (matched.size == deck.size) MeadowGreen else RoyalPlum,
                compact = true,
                onClick = { gameSeed++ },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SequenceMemoryGame(viewModel: KidsViewModel, modifier: Modifier = Modifier) {
    val pads = listOf(BerryCoral, SkyBlue, SunGold, MeadowGreen)
    val sequence = remember { mutableStateListOf<Int>() }
    var activePad by remember { mutableIntStateOf(-1) }
    var inputIndex by remember { mutableIntStateOf(0) }
    var phase by remember { mutableStateOf("START") }
    var roundTrigger by remember { mutableIntStateOf(0) }

    LaunchedEffect(roundTrigger) {
        if (roundTrigger == 0) return@LaunchedEffect
        phase = "SHOW"
        delay(450)
        sequence.forEach { idx ->
            activePad = idx
            viewModel.soundEngine.playLetterChime(idx)
            delay(480)
            activePad = -1
            delay(220)
        }
        inputIndex = 0
        phase = "INPUT"
    }

    Surface(modifier = modifier, shape = RoundedCornerShape(26.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Remember the Pattern!", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = RoyalPlum)
            UrduText("چمکنے کی ترتیب یاد رکھیں", fontSize = 14.sp, color = InkSoft, lineHeightFactor = 1.95f)
            Text("Level: ${sequence.size}", fontFamily = FredokaFontFamily, color = SkyBlue, fontSize = 14.sp)
            Column(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(0 to 1, 2 to 3).forEach { (a, b) ->
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(a, b).forEach { idx ->
                            val lit = activePad == idx
                            val color by animateColorAsState(if (lit) pads[idx].copy(alpha = 1f) else pads[idx].copy(alpha = 0.55f), label = "pad")
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(22.dp))
                                    .background(color)
                                    .border(if (lit) 5.dp else 0.dp, CardWhite, RoundedCornerShape(22.dp))
                                    .clickable(enabled = phase == "INPUT") {
                                        viewModel.soundEngine.playLetterChime(idx)
                                        if (sequence[inputIndex] == idx) {
                                            if (inputIndex + 1 == sequence.size) {
                                                viewModel.recordQuizAnswer(CategoryId.MEMORY_GAMES, true, "seq_${sequence.size}")
                                                if (sequence.size >= 4) {
                                                    viewModel.completeLesson(CategoryId.MEMORY_GAMES, "seq_win_${sequence.size}", 3, celebrate = true)
                                                }
                                                sequence.add((0..3).random())
                                                roundTrigger++
                                            } else {
                                                inputIndex++
                                            }
                                        } else {
                                            viewModel.soundEngine.playGentleTryAgain()
                                            sequence.clear()
                                            phase = "START"
                                        }
                                    }
                            )
                        }
                    }
                }
            }
            ToyButton(
                text = when (phase) {
                    "SHOW" -> "Watch closely..."
                    "INPUT" -> "Your turn! Tap!"
                    else -> "Start Game!"
                },
                color = if (phase == "INPUT") MeadowGreen else RoyalPlum,
                compact = true,
                enabled = phase == "START",
                onClick = {
                    sequence.clear()
                    sequence.add((0..3).random())
                    sequence.add((0..3).random())
                    roundTrigger++
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun HiddenObjectGame(viewModel: KidsViewModel, modifier: Modifier = Modifier) {
    val items = listOf("🌳", "🌼", "🍄", "🦋", "🪨", "🌻", "🍓", "🐝", "🌿", "🍀", "🐞", "🌸")
    var round by remember { mutableIntStateOf(0) }
    val target = remember(round) { listOf("🦋", "🍓", "🐝", "🐞").random() }
    val board = remember(round) {
        val list = MutableList(12) { items.filter { e -> e != target }.random() }
        val pos = (0 until 12).random()
        list[pos] = target
        list
    }
    var found by remember(round) { mutableStateOf(false) }

    Surface(modifier = modifier, shape = RoundedCornerShape(26.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Find the Hidden Friend: $target", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = RoyalPlum)
            UrduText("باغ میں چھپی ہوئی چیز تلاش کریں", fontSize = 14.sp, color = InkSoft, lineHeightFactor = 1.95f)
            Column(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                board.chunked(3).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { sym ->
                            val isTarget = sym == target
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clickable {
                                        if (isTarget) {
                                            found = true
                                            viewModel.completeLesson(CategoryId.MEMORY_GAMES, "hidden_$round", 2, celebrate = true)
                                        } else {
                                            viewModel.soundEngine.playGentleTryAgain()
                                        }
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = if (found && isTarget) MeadowGreen.copy(alpha = 0.25f) else Color(0xFFF1F8E9)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(sym, fontSize = 32.sp)
                                }
                            }
                        }
                    }
                }
            }
            if (found) {
                ToyButton(text = "Find Another!", color = MeadowGreen, compact = true, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
