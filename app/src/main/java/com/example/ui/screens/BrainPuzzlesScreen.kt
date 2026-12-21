package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSoft
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyCream
import com.example.ui.theme.SunGold
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel

// SCREEN 14: Brain Puzzles (Sliding Jigsaw, Easy Maze, Pattern Recognition, Spot the Difference)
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
        ScrollableTabRow(selectedTabIndex = tabIndex, containerColor = CardWhite, contentColor = IndigoNight, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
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
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (tabIndex) {
                0 -> EasyMazeGame(viewModel)
                1 -> PatternRecognitionGame(viewModel)
                2 -> SlidingJigsawGame(viewModel)
                else -> SpotDifferenceGame(viewModel)
            }
        }
    }
}

@Composable
private fun EasyMazeGame(viewModel: KidsViewModel) {
    // 0 = path, 1 = wall, 2 = goal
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

    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Guide Your Friend to the Star!", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = IndigoNight)
            UrduText("راستہ تلاش کر کے ستارے تک پہنچیں", fontSize = 14.sp, color = InkSoft)
            Spacer(Modifier.height(10.dp))
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 310.dp)) {
                maze.forEachIndexed { r, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(bg),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = when {
                                        isPlayer -> "😊"
                                        cell == 2 -> "⭐"
                                        cell == 1 -> "🌳"
                                        else -> ""
                                    },
                                    fontSize = 22.sp
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                MazeArrowButton(Icons.Rounded.KeyboardArrowUp, "Move Up") { move(-1, 0) }
                Row(horizontalArrangement = Arrangement.spacedBy(42.dp)) {
                    MazeArrowButton(Icons.AutoMirrored.Rounded.ArrowBack, "Move Left") { move(0, -1) }
                    MazeArrowButton(Icons.AutoMirrored.Rounded.ArrowForward, "Move Right") { move(0, 1) }
                }
                MazeArrowButton(Icons.Rounded.KeyboardArrowDown, "Move Down") { move(1, 0) }
            }
            if (won) {
                Spacer(Modifier.height(10.dp))
                ToyButton(text = "Restart Maze", color = MeadowGreen, onClick = { pos = 0 to 0; won = false }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun MazeArrowButton(icon: androidx.compose.ui.graphics.vector.ImageVector, cd: String, onClick: () -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = IndigoNight, shadowElevation = 3.dp) {
        IconButton(onClick = onClick) {
            Icon(icon, contentDescription = cd, tint = CardWhite)
        }
    }
}

@Composable
private fun PatternRecognitionGame(viewModel: KidsViewModel) {
    val puzzles = remember {
        listOf(
            Triple(listOf("🍎", "🍌", "🍎", "🍌"), "🍎", listOf("🍎", "🍇", "🍉", "⭐")),
            Triple(listOf("🔵", "🔴", "🔵", "🔴"), "🔵", listOf("🟢", "🔵", "🟡", "⚫")),
            Triple(listOf("🌙", "⭐", "⭐", "🌙", "⭐"), "⭐", listOf("☀️", "🌙", "⭐", "☁️"))
        )
    }
    var round by remember { mutableIntStateOf(0) }
    val (seq, answer, opts) = puzzles[round % puzzles.size]
    var picked by remember(round) { mutableStateOf<String?>(null) }

    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("What Comes Next?", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = IndigoNight)
            UrduText("آگے کیا آئے گا؟", fontSize = 16.sp, color = InkSoft)
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(IndigoNightSoft, RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                seq.forEach { Text(it, fontSize = 26.sp) }
                Text("❓", fontSize = 26.sp)
            }
            Spacer(Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                opts.forEach { opt ->
                    val isSel = picked == opt
                    val right = opt == answer
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(72.dp)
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
                            Text(opt, fontSize = 34.sp)
                        }
                    }
                }
            }
            if (picked == answer) {
                Spacer(Modifier.height(12.dp))
                ToyButton(text = "Next Pattern →", color = MeadowGreen, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SlidingJigsawGame(viewModel: KidsViewModel) {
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

    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Put Numbers 1–8 in Order!", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = IndigoNight)
            UrduText("۱ سے ۸ تک ترتیب میں رکھیں", fontSize = 14.sp, color = InkSoft)
            Spacer(Modifier.height(12.dp))
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 310.dp)) {
                tiles.chunked(3).forEachIndexed { r, row ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEachIndexed { c, value ->
                            val idx = r * 3 + c
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1.08f)
                                    .clickable(enabled = value != 0) { tapTile(idx) },
                                shape = RoundedCornerShape(20.dp),
                                color = if (value == 0) Color(0xFFE2E8F0) else IndigoNightSoft,
                                shadowElevation = if (value == 0) 0.dp else 3.dp
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    if (value != 0) {
                                        Text(emojis[value].orEmpty(), fontSize = 26.sp)
                                        Text("$value", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, color = IndigoNight)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            ToyButton(
                text = "Shuffle Puzzle",
                color = IndigoNight,
                onClick = { tiles = listOf(1, 2, 3, 4, 0, 6, 7, 5, 8) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SpotDifferenceGame(viewModel: KidsViewModel) {
    val sceneA = listOf("☀️", "☁️", "🌳", "🌸", "🐶", "🏠")
    val sceneB = listOf("🌙", "☁️", "🌳", "🍓", "🐱", "🏠")
    val diffIndices = setOf(0, 3, 4)
    var found by remember { mutableStateOf<Set<Int>>(emptySet()) }

    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Tap the 3 Differences!", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = IndigoNight)
            Text("Found: ${found.size} / ${diffIndices.size}", fontFamily = FredokaFontFamily, color = MeadowGreen)
            Spacer(Modifier.height(12.dp))
            listOf("Garden A" to sceneA, "Garden B (Tap here!)" to sceneB).forEachIndexed { sceneIdx, (label, scene) ->
                Text(label, fontFamily = FredokaFontFamily, fontSize = 13.sp, color = InkSoft)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFF1F8E9))
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    scene.forEachIndexed { i, sym ->
                        val isFound = found.contains(i) && sceneIdx == 1
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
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
                            Text(sym, fontSize = 22.sp)
                        }
                    }
                }
            }
            if (found.size == diffIndices.size) {
                Spacer(Modifier.height(10.dp))
                ToyButton(text = "Play Again!", color = MeadowGreen, onClick = { found = emptySet() }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
