package com.example.ui.screens

import androidx.compose.foundation.layout.width
import androidx.compose.ui.unit.min
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.BoxWithConstraints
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
    var selected by remember { mutableIntStateOf(0) }
    var open by remember { mutableStateOf(false) }

    fun say() {
        if (tabIndex == 0) {
            val s = shapes[selected]
            viewModel.speakTeacher("${s.nameEn}, like a ${s.exampleEn}", "${s.nameUr}، جیسے ${s.exampleUr}")
        } else {
            val c = colors[selected]
            viewModel.speakTeacher("${c.nameEn} like ${c.exampleEn}", "${c.nameUr} رنگ، جیسے ${c.exampleUr}")
        }
    }
    fun show(i: Int) {
        val size = if (tabIndex == 0) shapes.size else colors.size
        selected = (i + size) % size
        open = true
        say()
        val key = if (tabIndex == 0) "shape_${shapes[selected].id}" else "color_${colors[selected].id}"
        viewModel.completeLesson(CategoryId.COLORS_SHAPES, key, 1)
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(BerryCoralSoft, SkyCream)))) {
        Column(Modifier.fillMaxSize()) {
            TopGameBar(
                titleEn = "Colors & 3D Shapes",
                titleUr = "رنگ اور اشکال",
                stars = state.settings.totalStars,
                onBack = onBack,
                accentColor = BerryCoral
            )
            SegmentTabs(listOf("اشکال", "رنگ", "Match Quiz"), tabIndex, BerryCoral) {
                tabIndex = it; open = false; viewModel.soundEngine.playTap()
            }
        when (tabIndex) {
            0 -> FitGrid(count = shapes.size, columns = 5, tagPrefix = "shape", modifier = Modifier.weight(1f).fillMaxWidth(), color = { shapes[it].color }, onClick = { show(it) }) { i, _, _ ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    UrduText(shapes[i].nameUr, fontSize = 22.sp, color = CardWhite, maxLines = 1, lineHeightFactor = 2.15f)
                    Text(shapes[i].nameEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = CardWhite, maxLines = 1)
                }
            }
            1 -> FitGrid(count = colors.size, columns = 6, tagPrefix = "color", modifier = Modifier.weight(1f).fillMaxWidth(), color = { colors[it].color }, onClick = { show(it) }) { i, _, _ ->
                Surface(shape = RoundedCornerShape(10.dp), color = CardWhite) {
                    UrduText(colors[i].nameUr, fontSize = 18.sp, color = InkDark, maxLines = 1, lineHeightFactor = 2.15f, modifier = Modifier.padding(horizontal = 10.dp))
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

        if (open) {
            BigPopup(
                accent = BerryCoral,
                onClose = { open = false },
                onPrev = { show(selected - 1) },
                onNext = { show(selected + 1) },
                actions = { PopupButton("سنیں", BerryCoral, "color_listen_button") { say() } }
            ) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val h = maxHeight
                    Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                        val nameUr: String
                        val nameEn: String
                        if (tabIndex == 0) {
                            val s = shapes[selected]
                            InteractiveShape3D(shapeType = s.type, baseColor = s.color, modifier = Modifier.size(h * 0.95f))
                            nameUr = s.nameUr; nameEn = s.nameEn
                        } else {
                            val c = colors[selected]
                            Box(Modifier.size(h * 0.85f).clip(CircleShape).background(c.color).border(4.dp, Color(0x33000000), CircleShape), contentAlignment = Alignment.Center) {
                                Text(c.emoji, fontSize = (h.value * 0.4f).sp)
                            }
                            nameUr = c.nameUr; nameEn = c.nameEn
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            UrduText(nameUr, fontSize = (h.value * 0.2f).sp, color = InkDark, maxLines = 1, lineHeightFactor = 2.15f)
                            Text(nameEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = (h.value * 0.11f).sp, color = BerryCoral, maxLines = 1)
                        }
                    }
                }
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
