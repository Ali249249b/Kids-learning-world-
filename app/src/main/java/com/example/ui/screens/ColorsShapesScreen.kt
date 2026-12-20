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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CategoryId
import com.example.data.model.EducationalContentMore
import com.example.ui.components.InteractiveShape3D
import com.example.ui.components.TopGameBar
import com.example.ui.components.ToyButton
import com.example.ui.components.UrduText
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.BerryCoralSoft
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSoft
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyCream
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel

// SCREEN 10: Colors & Interactive 3D Shapes
@Composable
fun ColorsShapesScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit
) {
    val colors = EducationalContentMore.colorsList
    val shapes = EducationalContentMore.shapesList
    var tabIndex by remember { mutableIntStateOf(0) }
    var activeShape by remember { mutableStateOf(shapes.first()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(BerryCoralSoft, SkyCream)))
    ) {
        TopGameBar(
            titleEn = "Colors & 3D Shapes",
            titleUr = "رنگ اور اشکال",
            stars = state.settings.totalStars,
            onBack = onBack,
            onRepeatAudio = { viewModel.repeatAudio() },
            accentColor = BerryCoral
        )
        TabRow(selectedTabIndex = tabIndex, containerColor = CardWhite, contentColor = BerryCoral) {
            listOf("3D Shapes", "Colors", "Match Quiz").forEachIndexed { idx, label ->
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
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(32.dp),
                    color = CardWhite,
                    shadowElevation = 5.dp
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Drag to spin in 3D!", fontFamily = FredokaFontFamily, fontSize = 13.sp, color = InkSoft)
                        InteractiveShape3D(
                            shapeType = activeShape.type,
                            baseColor = activeShape.color,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        )
                        Text(activeShape.nameEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = activeShape.color)
                        UrduText(activeShape.nameUr, fontSize = 22.sp, color = InkDark)
                        Text("${activeShape.sidesLabel} • Like a ${activeShape.exampleEn}", fontFamily = FredokaFontFamily, fontSize = 14.sp, color = InkSoft)
                        Spacer(Modifier.height(12.dp))
                        ToyButton(
                            text = "Listen • سنیں",
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            color = activeShape.color,
                            onClick = {
                                viewModel.speakTeacher("${activeShape.nameEn}, like a ${activeShape.exampleEn}", "${activeShape.nameUr}، جیسے ${activeShape.exampleUr}")
                                viewModel.completeLesson(CategoryId.COLORS_SHAPES, "shape_${activeShape.id}", 1)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(shapes) { s ->
                        val sel = s.id == activeShape.id
                        Surface(
                            modifier = Modifier
                                .clickable {
                                    activeShape = s
                                    viewModel.soundEngine.playLetterChime(s.hashCode())
                                    viewModel.speakTeacher(s.nameEn, s.nameUr)
                                    viewModel.completeLesson(CategoryId.COLORS_SHAPES, "shape_${s.id}", 1)
                                },
                            shape = RoundedCornerShape(18.dp),
                            color = if (sel) s.color else CardWhite,
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(s.nameEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, color = if (sel) CardWhite else InkDark)
                                UrduText(s.nameUr, fontSize = 13.sp, color = if (sel) CardWhite else InkSoft)
                            }
                        }
                    }
                }
            }
            1 -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 140.dp),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(colors) { c ->
                    Surface(
                        modifier = Modifier
                            .clickable {
                                viewModel.soundEngine.playLetterChime(c.hashCode())
                                viewModel.speakTeacher("${c.nameEn} like ${c.exampleEn}", "${c.nameUr} رنگ، جیسے ${c.exampleUr}")
                                viewModel.completeLesson(CategoryId.COLORS_SHAPES, "color_${c.id}", 1)
                            },
                        shape = RoundedCornerShape(24.dp),
                        color = CardWhite,
                        shadowElevation = 3.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(c.color)
                                    .border(3.dp, Color(0x22000000), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(c.emoji, fontSize = 28.sp)
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(c.nameEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = InkDark)
                            UrduText(c.nameUr, fontSize = 15.sp, color = InkSoft)
                        }
                    }
                }
            }
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(16.dp)
            ) {
                ColorQuizGame(
                    colors = colors,
                    onAnswer = { ok, key -> viewModel.recordQuizAnswer(CategoryId.COLORS_SHAPES, ok, if (ok) key else null) }
                )
            }
        }
    }
}

@Composable
private fun ColorQuizGame(
    colors: List<com.example.data.model.ColorItem>,
    onAnswer: (Boolean, String) -> Unit
) {
    var round by remember { mutableIntStateOf(0) }
    val target = remember(round) { colors.random() }
    val options = remember(target) {
        (listOf(target) + colors.filter { it.id != target.id }.shuffled().take(3)).shuffled()
    }
    var pickedId by remember(round) { mutableStateOf<String?>(null) }

    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(28.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Find the color:", fontFamily = FredokaFontFamily, fontSize = 18.sp, color = InkSoft)
            Text("${target.nameEn} ${target.emoji}", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = InkDark)
            UrduText(target.nameUr, fontSize = 22.sp, color = BerryCoral)
            Spacer(Modifier.height(18.dp))
            options.chunked(2).forEach { pair ->
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { opt ->
                        val isPicked = pickedId == opt.id
                        val right = opt.id == target.id
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(92.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(opt.color)
                                .border(
                                    width = if (isPicked) 5.dp else 2.dp,
                                    color = if (isPicked && right) MeadowGreen else if (isPicked) InkDark else Color(0x33000000),
                                    shape = RoundedCornerShape(22.dp)
                                )
                                .clickable {
                                    pickedId = opt.id
                                    onAnswer(right, "color_quiz_${target.id}")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isPicked && right) {
                                Text("★", fontSize = 36.sp, color = CardWhite)
                            }
                        }
                    }
                }
            }
            if (pickedId == target.id) {
                Spacer(Modifier.height(12.dp))
                ToyButton(text = "Next Color →", color = MeadowGreen, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
