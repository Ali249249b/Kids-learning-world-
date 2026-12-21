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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
                    modifier = Modifier.height(42.dp),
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
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(28.dp),
                    color = CardWhite,
                    shadowElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Drag to spin in 3D!", fontFamily = FredokaFontFamily, fontSize = 13.sp, color = InkSoft)
                        InteractiveShape3D(
                            shapeType = activeShape.type,
                            baseColor = activeShape.color,
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(activeShape.nameEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 24.sp, color = activeShape.color)
                            UrduText(activeShape.nameUr, fontSize = 20.sp, color = InkDark, lineHeightFactor = 1.95f)
                            Text("${activeShape.sidesLabel} • Like a ${activeShape.exampleEn}", fontFamily = FredokaFontFamily, fontSize = 13.sp, color = InkSoft, maxLines = 1)
                        }
                        Spacer(Modifier.height(6.dp))
                        ToyButton(
                            text = "Listen • سنیں",
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            color = activeShape.color,
                            compact = true,
                            onClick = {
                                viewModel.speakTeacher("${activeShape.nameEn}, like a ${activeShape.exampleEn}", "${activeShape.nameUr}، جیسے ${activeShape.exampleUr}")
                                viewModel.completeLesson(CategoryId.COLORS_SHAPES, "shape_${activeShape.id}", 1)
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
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
                            shape = RoundedCornerShape(16.dp),
                            color = if (sel) s.color else CardWhite,
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(s.nameEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (sel) CardWhite else InkDark)
                                UrduText(s.nameUr, fontSize = 12.sp, color = if (sel) CardWhite else InkSoft, lineHeightFactor = 1.95f)
                            }
                        }
                    }
                }
            }
            1 -> LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 170.dp),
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
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 960.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(12.dp)
            ) {
                ColorQuizGame(
                    colors = colors,
                    onAnswer = { ok, key -> viewModel.recordQuizAnswer(CategoryId.COLORS_SHAPES, ok, if (ok) key else null) },
                    modifier = Modifier.weight(1f).fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ColorQuizGame(
    colors: List<com.example.data.model.ColorItem>,
    onAnswer: (Boolean, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var round by remember { mutableIntStateOf(0) }
    val target = remember(round) { colors.random() }
    val options = remember(target) {
        (listOf(target) + colors.filter { it.id != target.id }.shuffled().take(3)).shuffled()
    }
    var pickedId by remember(round) { mutableStateOf<String?>(null) }

    Surface(modifier = modifier, shape = RoundedCornerShape(26.dp), color = CardWhite, shadowElevation = 4.dp) {
        Column(
            modifier = Modifier.fillMaxSize().padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Find the color:", fontFamily = FredokaFontFamily, fontSize = 16.sp, color = InkSoft)
            Text("${target.nameEn} ${target.emoji}", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 26.sp, color = InkDark)
            UrduText(target.nameUr, fontSize = 20.sp, color = BerryCoral, lineHeightFactor = 1.95f)
            Column(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                options.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { opt ->
                            val isPicked = pickedId == opt.id
                            val right = opt.id == target.id
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(opt.color)
                                    .border(
                                        width = if (isPicked) 5.dp else 2.dp,
                                        color = if (isPicked && right) MeadowGreen else if (isPicked) InkDark else Color(0x33000000),
                                        shape = RoundedCornerShape(20.dp)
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
            }
            if (pickedId == target.id) {
                ToyButton(text = "Next Color →", color = MeadowGreen, compact = true, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
