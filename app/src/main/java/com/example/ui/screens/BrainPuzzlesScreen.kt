package com.example.ui.screens

import androidx.compose.ui.platform.testTag
import com.example.ui.components.GameCard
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.IndigoNight
import com.example.ui.theme.IndigoNightSoft
import com.example.ui.theme.InkSoft
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyCream
import com.example.ui.theme.SunGold
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel

// SCREEN 14: Brain Puzzles — Single-Screen Responsive Portrait Layout
@Composable
fun BrainPuzzlesScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit
) {
    var tabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Maze", "Pattern", "Jigsaw 3×3", "Differences")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(IndigoNightSoft, SkyCream)))
    ) {
        TopGameBar(
            titleEn = "Brain Puzzles",
            titleUr = "پہیلیاں اور دماغی کھیل",
            stars = state.settings.totalStars,
            onBack = onBack,
            accentColor = IndigoNight
        )
        ScrollableTabRow(selectedTabIndex = tabIndex, containerColor = CardWhite, contentColor = IndigoNight, edgePadding = 10.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx; viewModel.soundEngine.playTap() },
                    modifier = Modifier.height(38.dp),
                    text = { Text(label, fontFamily = FredokaFontFamily, fontSize = 13.sp, maxLines = 1) }
                )
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 960.dp)
                .align(Alignment.CenterHorizontally)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val gameMod = Modifier.weight(1f).fillMaxWidth()
            when (tabIndex) {
                0 -> EasyMazeGame(viewModel, gameMod)
                1 -> PatternRecognitionGame(viewModel, gameMod)
                2 -> SlidingJigsawGame(viewModel, gameMod)
                else -> SpotDifferenceGame(viewModel, gameMod)
            }
        }
    }
}

@Composable
private fun EasyMazeGame(viewModel: KidsViewModel, modifier: Modifier = Modifier) {
    val maze = remember {
        listOf(
            listOf(0, 0, 1, 0, 0),
            listOf(1, 0, 1, 0, 1),
            listOf(0, 0, 0, 0, 1),
            listOf(0, 1, 1, 0, 0),
            listOf(0, 0, 1, 1, 2)
        )
    }
    var pos by remember { mutableStateOf(0 to 0) }
    var won by remember { mutableStateOf(false) }

    fun move(dr: Int, dc: Int) {
        if (won) return
        val nr = (pos.first + dr).coerceIn(0, 4)
        val nc = (pos.second + dc).coerceIn(0, 4)
        if (maze[nr][nc] != 1) {
            viewModel.soundEngine.playTap()
            pos = nr to nc
            if (maze[nr][nc] == 2) {
                won = true
                viewModel.completeLesson(CategoryId.BRAIN_PUZZLES, "maze_1", 3, celebrate = true)
            }
        } else {
            viewModel.soundEngine.playGentleTryAgain()
        }
    }

    GameCard(
        modifier = modifier,
        info = {
            Text("Guide Your Friend to the Star!", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = IndigoNight)
            UrduText("راستہ تلاش کر کے ستارے تک پہنچیں", fontSize = 13.sp, color = InkSoft, lineHeightFactor = 1.95f)
            
            // Compact D-pad controls
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                MazeArrowButton(Icons.Rounded.KeyboardArrowUp, "Move Up") { move(-1, 0) }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MazeArrowButton(Icons.AutoMirrored.Rounded.ArrowBack, "Move Left") { move(0, -1) }
                    MazeArrowButton(Icons.Rounded.KeyboardArrowDown, "Move Down") { move(1, 0) }
                    MazeArrowButton(Icons.AutoMirrored.Rounded.ArrowForward, "Move Right") { move(0, 1) }
                }
            }
            if (won) {
                ToyButton(text = "Restart Maze", color = MeadowGreen, compact = true, onClick = { pos = 0 to 0; won = false }, modifier = Modifier.fillMaxWidth())
            }
        },
        play = {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 310.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                maze.forEachIndexed { r, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        row.forEachIndexed { c, cell ->
                            val isPlayer = pos == (r to c)
                            val bg = when {
                                cell == 1 -> IndigoNight
                                cell == 2 -> SunGold.copy(alpha = 0.35f)
                                else -> Color(0xFFF1F5F9)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg)
                                    .testTag("maze_${r}_$c"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when {
                                        isPlayer -> "😊"
                                        cell == 2 -> "⭐"
                                        cell == 1 -> "🌳"
                                        else -> ""
                                    },
                                    fontSize = 21.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    )
}

@Composable
private fun MazeArrowButton(icon: androidx.compose.ui.graphics.vector.ImageVector, cd: String, onClick: () -> Unit) {
    Surface(shape = RoundedCornerShape(14.dp), color = IndigoNight, shadowElevation = 2.dp) {
        IconButton(onClick = onClick, modifier = Modifier.size(42.dp)) {
            Icon(icon, contentDescription = cd, tint = CardWhite)
        }
    }
}

@Composable
private fun PatternRecognitionGame(viewModel: KidsViewModel, modifier: Modifier = Modifier) {
    val puzzles = remember {
        listOf(
            Triple(listOf("🍎", "🍌", "🍎", "🍌"), "🍎", listOf("🍎", "🍇", "🍉", "⭐")),
            Triple(listOf("🔵", "🔴", "🔵", "🔴"), "🔵", listOf("🟢", "🔵", "🟡", "⚫")),
            Triple(listOf("🌙", "⭐", "⭐", "🌙", "⭐"), "⭐", listOf("☀️", "🌙", "⭐", "☁️")),
            Triple(listOf("🐱", "🐶", "🐱", "🐶"), "🐱", listOf("🐱", "🐰", "🐼", "🦁")),
            Triple(listOf("🔺", "🔵", "🔺", "🔵"), "🔺", listOf("🟩", "🔺", "⭐", "🔵")),
            Triple(listOf("🍎", "🍎", "🍌", "🍎", "🍎", "🍌"), "🍎", listOf("🍇", "🍌", "🍎", "🍉")),
            Triple(listOf("⭐", "🌙", "☀️", "⭐", "🌙"), "☀️", listOf("☁️", "⭐", "☀️", "🌙")),
            Triple(listOf("1️⃣", "2️⃣", "1️⃣", "2️⃣"), "1️⃣", listOf("3️⃣", "1️⃣", "2️⃣", "4️⃣")),
            Triple(listOf("🍓", "🍋", "🍓", "🍋"), "🍓", listOf("🍓", "🍒", "🍍", "🍋")),
            Triple(listOf("🟢", "🟢", "🔵", "🟢", "🟢"), "🔵", listOf("🟡", "🔵", "🟢", "🔴")),
            Triple(listOf("🐟", "🐠", "🐟", "🐠"), "🐟", listOf("🐢", "🐟", "🦀", "🐠")),
            Triple(listOf("🌼", "🌻", "🌼", "🌻", "🌼"), "🌻", listOf("🌹", "🌷", "🌻", "🌼"))
        )
    }
    var round by remember { mutableIntStateOf(0) }
    val (seq, answer, opts) = puzzles[round % puzzles.size]
    var picked by remember(round) { mutableStateOf<String?>(null) }

    GameCard(
        modifier = modifier,
        info = {
            Text("What Comes Next?", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = IndigoNight)
            UrduText("آگے کیا آئے گا؟", fontSize = 15.sp, color = InkSoft, lineHeightFactor = 1.95f)
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f).background(IndigoNightSoft, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    seq.forEach { Text(it, fontSize = 28.sp) }
                    Text("❓", fontSize = 28.sp)
                }
            }
            
            if (picked == answer) {
                ToyButton(text = "Next Pattern →", color = MeadowGreen, compact = true, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        },
        play = {
            Column(modifier = Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                opts.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { opt ->
                            val isSel = picked == opt
                            val right = opt == answer
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("pattern_option_${opts.indexOf(opt)}")
                                    .clickable {
                                        picked = opt
                                        viewModel.recordQuizAnswer(CategoryId.BRAIN_PUZZLES, right, if (right) "pattern_$round" else null)
                                    },
                                shape = RoundedCornerShape(18.dp),
                                color = when {
                                    isSel && right -> MeadowGreen
                                    isSel && !right -> Color(0xFFFF8A65)
                                    else -> IndigoNightSoft
                                }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(opt, fontSize = 36.sp)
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
private fun SlidingJigsawGame(viewModel: KidsViewModel, modifier: Modifier = Modifier) {
    val goal = listOf(1, 2, 3, 4, 5, 6, 7, 8, 0)
    var tiles by remember { mutableStateOf(listOf(1, 2, 3, 4, 0, 6, 7, 5, 8)) }
    val emojis = mapOf(1 to "🦁", 2 to "🐼", 3 to "🍎", 4 to "🌙", 5 to "⭐", 6 to "🦋", 7 to "🌸", 8 to "🚀", 0 to "")

    fun tapTile(idx: Int) {
        val empty = tiles.indexOf(0)
        val r1 = idx / 3; val c1 = idx % 3
        val r2 = empty / 3; val c2 = empty % 3
        if (kotlin.math.abs(r1 - r2) + kotlin.math.abs(c1 - c2) == 1) {
            viewModel.soundEngine.playFlip()
            val copy = tiles.toMutableList()
            copy[empty] = copy[idx]
            copy[idx] = 0
            tiles = copy
            if (copy == goal) {
                viewModel.completeLesson(CategoryId.BRAIN_PUZZLES, "jigsaw_3x3", 3, celebrate = true)
            }
        }
    }

    GameCard(
        modifier = modifier,
        info = {
            Text("Put Numbers 1–8 in Order!", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = IndigoNight)
            UrduText("۱ سے ۸ تک ترتیب میں رکھیں", fontSize = 14.sp, color = InkSoft, lineHeightFactor = 1.95f)
            
            ToyButton(
                text = "Shuffle Puzzle",
                color = IndigoNight,
                compact = true,
                onClick = { tiles = listOf(1, 2, 3, 4, 0, 6, 7, 5, 8) },
                modifier = Modifier.fillMaxWidth()
            )
        },
        play = {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().widthIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tiles.chunked(3).forEachIndexed { r, row ->
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEachIndexed { c, value ->
                            val idx = r * 3 + c
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("jigsaw_$idx")
                                    .clickable(enabled = value != 0) { tapTile(idx) },
                                shape = RoundedCornerShape(18.dp),
                                color = if (value == 0) Color(0xFFE2E8F0) else IndigoNightSoft,
                                shadowElevation = if (value == 0) 0.dp else 3.dp
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (value != 0) {
                                        Text(emojis[value].orEmpty(), fontSize = 28.sp)
                                        Text("$value", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, color = IndigoNight)
                                    }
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
private fun SpotDifferenceGame(viewModel: KidsViewModel, modifier: Modifier = Modifier) {
    val sceneA = listOf("☀️", "☁️", "🌳", "🌸", "🐶", "🏠")
    val sceneB = listOf("🌙", "☁️", "🌳", "🍓", "🐱", "🏠")
    val diffIndices = setOf(0, 3, 4)
    var found by remember { mutableStateOf<Set<Int>>(emptySet()) }

    GameCard(
        modifier = modifier,
        info = {
            Text("Tap the 3 Differences!", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = IndigoNight)
            Text("Found: ${found.size} / ${diffIndices.size}", fontFamily = FredokaFontFamily, color = MeadowGreen)
            
            if (found.size == diffIndices.size) {
                ToyButton(text = "Play Again!", color = MeadowGreen, compact = true, onClick = { found = emptySet() }, modifier = Modifier.fillMaxWidth())
            }
        },
        play = {
            Column(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)) {
                listOf("Garden A" to sceneA, "Garden B (Tap here!)" to sceneB).forEachIndexed { sceneIdx, (label, scene) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(label, fontFamily = FredokaFontFamily, fontSize = 13.sp, color = InkSoft)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFFF1F8E9))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            scene.forEachIndexed { i, sym ->
                                val isFound = found.contains(i) && sceneIdx == 1
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("diff_${sceneIdx}_$i")
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(if (isFound) 3.dp else 0.dp, MeadowGreen, RoundedCornerShape(12.dp))
                                        .clickable(enabled = sceneIdx == 1 && !found.contains(i)) {
                                            if (diffIndices.contains(i)) {
                                                val next = found + i
                                                found = next
                                                viewModel.soundEngine.playSuccess()
                                                if (next.size == diffIndices.size) {
                                                    viewModel.completeLesson(CategoryId.BRAIN_PUZZLES, "diff_1", 3, celebrate = true)
                                                }
                                            } else {
                                                viewModel.soundEngine.playGentleTryAgain()
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(sym, fontSize = 24.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}
