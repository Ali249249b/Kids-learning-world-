package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AnimalGroup
import com.example.data.model.CategoryId
import com.example.data.model.EducationalContentMore
import com.example.ui.components.TopGameBar
import com.example.ui.components.ToyButton
import com.example.ui.components.UrduText
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSoft
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.MeadowGreenSoft
import com.example.ui.theme.SkyCream
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel

// SCREEN 11: Animals, Birds & Insects Safari
@Composable
fun AnimalsBirdsScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit
) {
    val all = EducationalContentMore.animalsList
    var tabIndex by remember { mutableIntStateOf(0) }
    var filter by remember { mutableStateOf<AnimalGroup?>(null) }
    val shown = if (filter == null) all else all.filter { it.group == filter }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MeadowGreenSoft, SkyCream)))
    ) {
        TopGameBar(
            titleEn = "Animals & Birds",
            titleUr = "جانور اور پرندے",
            stars = state.settings.totalStars,
            onBack = onBack,
            onRepeatAudio = { viewModel.repeatAudio() },
            accentColor = MeadowGreen
        )
        TabRow(selectedTabIndex = tabIndex, containerColor = CardWhite, contentColor = MeadowGreen) {
            listOf("Explore Safari", "Sound Quiz").forEachIndexed { idx, label ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx; viewModel.soundEngine.playTap() },
                    modifier = Modifier.height(38.dp),
                    text = { Text(label, fontFamily = FredokaFontFamily, fontSize = 13.sp, maxLines = 1) }
                )
            }
        }
        if (tabIndex == 0) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.img_safari_island),
                    contentDescription = "Animal sanctuary meadow",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x44000000))
                        .padding(14.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Text(
                        "Tap any animal to hear its sound!",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = CardWhite
                    )
                }
            }
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterPill("All", filter == null, MeadowGreen) { filter = null }
                }
                items(AnimalGroup.entries) { g ->
                    FilterPill("${g.labelEn} • ${g.labelUr}", filter == g, MeadowGreen) { filter = g }
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 170.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(shown) { a ->
                    Surface(
                        modifier = Modifier
                            .clickable {
                                viewModel.soundEngine.playAnimalSound(a.synthKind)
                                viewModel.speakTeacher("${a.nameEn}. ${a.factEn}", "${a.nameUr}۔ ${a.factUr}")
                                viewModel.completeLesson(CategoryId.ANIMALS_BIRDS, "animal_${a.id}", 1)
                            },
                        shape = RoundedCornerShape(24.dp),
                        color = CardWhite,
                        shadowElevation = 3.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .border(2.dp, a.color.copy(alpha = 0.3f), RoundedCornerShape(24.dp))
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(a.emoji, fontSize = 52.sp)
                            Text(a.nameEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = InkDark)
                            UrduText(a.nameUr, fontSize = 16.sp, color = MeadowGreen)
                            Text(a.soundLabelEn, fontFamily = FredokaFontFamily, fontSize = 12.sp, color = InkSoft)
                        }
                    }
                }
            }
        } else {
            var round by remember { mutableIntStateOf(0) }
            val target = remember(round) { all.random() }
            val options = remember(target) {
                (listOf(target) + all.filter { it.id != target.id }.shuffled().take(3)).shuffled()
            }
            var picked by remember(round) { mutableStateOf<String?>(null) }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 960.dp)
                    .align(Alignment.CenterHorizontally)
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(modifier = Modifier.fillMaxWidth().weight(1f), shape = RoundedCornerShape(26.dp), color = CardWhite, shadowElevation = 4.dp) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UrduText("اس جانور کو پہچانیں!", fontSize = 18.sp, color = MeadowGreen, lineHeightFactor = 1.95f)
                        Text("Which friend says \"${target.soundLabelEn}\"?", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = InkDark, textAlign = TextAlign.Center)
                        ToyButton(
                            text = "Play Animal Sound",
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            color = MeadowGreen,
                            compact = true,
                            onClick = { viewModel.soundEngine.playAnimalSound(target.synthKind) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Column(modifier = Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            options.chunked(2).forEach { pair ->
                                Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    pair.forEach { opt ->
                                        val isPicked = picked == opt.id
                                        val right = opt.id == target.id
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                                .clickable {
                                                    picked = opt.id
                                                    viewModel.recordQuizAnswer(CategoryId.ANIMALS_BIRDS, right, if (right) "animal_q_${target.id}" else null)
                                                },
                                            shape = RoundedCornerShape(20.dp),
                                            color = when {
                                                isPicked && right -> MeadowGreen
                                                isPicked && !right -> Color(0xFFFF8A65)
                                                else -> MeadowGreenSoft
                                            }
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center
                                            ) {
                                                Text(opt.emoji, fontSize = 38.sp)
                                                Text(opt.nameEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (isPicked) CardWhite else InkDark)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (picked == target.id) {
                            ToyButton(text = "Next Animal →", color = MeadowGreen, compact = true, onClick = { round++ }, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, color: Color, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) color else CardWhite,
        shadowElevation = 2.dp
    ) {
        Text(
            text = label,
            fontFamily = FredokaFontFamily,
            fontSize = 13.sp,
            color = if (selected) CardWhite else InkDark,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}
