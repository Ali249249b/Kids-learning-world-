package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CategoryId
import com.example.data.model.CharacterMood
import com.example.data.model.EducationalContent
import com.example.ui.components.SpeakPracticeButton
import com.example.ui.components.TeacherBanner
import com.example.ui.components.TopGameBar
import com.example.ui.components.ToyButton
import com.example.ui.components.UrduText
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSoft
import com.example.ui.theme.IslamicEmerald
import com.example.ui.theme.IslamicEmeraldSoft
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyCream
import com.example.ui.theme.SunGold
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel

// SCREEN 7: Complete 38-Letter Urdu Alphabet (Learn, Trace, Quiz)
@Composable
fun UrduAlphabetScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit
) {
    val letters = EducationalContent.urduAlphabet
    var tabIndex by remember { mutableIntStateOf(0) }
    var selectedIdx by remember { mutableIntStateOf(0) }
    val item = letters[selectedIdx]

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(IslamicEmeraldSoft, SkyCream)))
    ) {
        TopGameBar(
            titleEn = "Urdu Alphabet",
            titleUr = "اردو حروف تہجی",
            stars = state.settings.totalStars,
            onBack = onBack,
            onRepeatAudio = { viewModel.repeatAudio() },
            accentColor = IslamicEmerald
        )
        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = CardWhite,
            contentColor = IslamicEmerald
        ) {
            listOf("Learn • سیکھیں", "Trace • لکھیں", "Quiz • کھیل").forEachIndexed { idx, label ->
                Tab(
                    selected = tabIndex == idx,
                    onClick = { tabIndex = idx; viewModel.soundEngine.playTap() },
                    text = { Text(label, fontFamily = FredokaFontFamily, fontSize = 13.sp, maxLines = 1) }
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
            TeacherBanner(
                character = state.selectedCharacter,
                mood = state.teacherMood,
                isSpeaking = state.isSpeaking,
                messageEn = "${item.nameEn} for ${item.exampleWordEn}",
                messageUr = item.spokenUr,
                onSpeak = { viewModel.speakTeacher("${item.nameEn} for ${item.exampleWordEn}", item.spokenUr) }
            )
            Spacer(Modifier.height(12.dp))

            when (tabIndex) {
                0 -> UrduLearnTab(
                    item = item,
                    onSpeak = {
                        viewModel.soundEngine.playLetterChime(item.index)
                        viewModel.speakTeacher("${item.nameEn} for ${item.exampleWordEn}", item.spokenUr, CharacterMood.TALKING)
                        viewModel.completeLesson(CategoryId.URDU_ALPHABET, "ur_${item.index}", 1)
                    },
                    onPrev = {
                        selectedIdx = (selectedIdx - 1 + letters.size) % letters.size
                        val next = letters[selectedIdx]
                        viewModel.soundEngine.playLetterChime(next.index)
                        viewModel.speakTeacher("${next.nameEn} for ${next.exampleWordEn}", next.spokenUr)
                    },
                    onNext = {
                        selectedIdx = (selectedIdx + 1) % letters.size
                        val next = letters[selectedIdx]
                        viewModel.soundEngine.playLetterChime(next.index)
                        viewModel.speakTeacher("${next.nameEn} for ${next.exampleWordEn}", next.spokenUr)
                        viewModel.completeLesson(CategoryId.URDU_ALPHABET, "ur_${next.index}", 1)
                    }
                )
                1 -> UrduTraceTab(
                    letter = item.letter,
                    nameUr = item.nameUr,
                    onComplete = {
                        viewModel.completeLesson(CategoryId.URDU_ALPHABET, "ur_trace_${item.index}", 2, celebrate = true)
                    }
                )
                else -> UrduQuizTab(
                    letters = letters,
                    onAnswer = { correct, key ->
                        viewModel.recordQuizAnswer(CategoryId.URDU_ALPHABET, correct, if (correct) key else null)
                    },
                    onPrompt = { target ->
                        viewModel.speakTeacher("Find the letter ${target.nameEn}", "حرف ${target.nameUr} تلاش کریں", CharacterMood.THINKING)
                    }
                )
            }

            Spacer(Modifier.height(16.dp))
            if (tabIndex != 2) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(letters) { idx, l ->
                        val active = idx == selectedIdx
                        Surface(
                            modifier = Modifier
                                .size(56.dp)
                                .clickable {
                                    selectedIdx = idx
                                    viewModel.soundEngine.playLetterChime(idx)
                                    viewModel.speakTeacher("${l.nameEn} for ${l.exampleWordEn}", l.spokenUr)
                                    viewModel.completeLesson(CategoryId.URDU_ALPHABET, "ur_$idx", 1)
                                },
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) IslamicEmerald else CardWhite,
                            shadowElevation = if (active) 5.dp else 2.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                UrduText(
                                    text = l.letter,
                                    color = if (active) CardWhite else InkDark,
                                    fontSize = 24.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UrduLearnTab(
    item: com.example.data.model.UrduLetterItem,
    onSpeak: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    var bounce by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (bounce) 1.08f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "letter_bounce"
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale)
            .clickable { bounce = !bounce; onSpeak() },
        shape = RoundedCornerShape(32.dp),
        color = CardWhite,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .border(3.dp, IslamicEmerald.copy(alpha = 0.25f), RoundedCornerShape(32.dp))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            UrduText(item.letter, fontSize = 96.sp, color = IslamicEmerald)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(item.emoji, fontSize = 48.sp)
                Spacer(Modifier.width(16.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    UrduText(item.exampleWordUr, fontSize = 26.sp, color = InkDark)
                    Text(
                        "${item.nameEn} • ${item.exampleWordEn}",
                        fontFamily = FredokaFontFamily,
                        fontSize = 18.sp,
                        color = InkSoft
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            ToyButton(
                text = "Listen • سنیں",
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                color = IslamicEmerald,
                onClick = onSpeak,
                modifier = Modifier.fillMaxWidth(),
                testTag = "urdu_listen_button"
            )
            Spacer(Modifier.height(10.dp))
            SpeakPracticeButton(
                targetWord = item.nameEn,
                languageTag = "ur-PK",
                onResult = { matched, _ -> if (matched) onSpeak() }
            )
        }
    }
    Spacer(Modifier.height(14.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        ToyButton(
            text = "Previous",
            icon = Icons.AutoMirrored.Rounded.ArrowBack,
            color = SkyBlue,
            onClick = onPrev,
            modifier = Modifier.weight(1f)
        )
        ToyButton(
            text = "Next",
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            color = SunGold,
            contentColor = InkDark,
            onClick = onNext,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun UrduTraceTab(letter: String, nameUr: String, onComplete: () -> Unit) {
    val strokes = remember(letter) { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember(letter) { mutableStateOf<List<Offset>>(emptyList()) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = CardWhite,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            UrduText("اپنی انگلی سے حرف لکھیں: $nameUr", fontSize = 18.sp, color = IslamicEmerald)
            Text("Trace over the faint letter with your finger!", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
            Spacer(Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFFF7FBF9))
                    .border(2.dp, IslamicEmerald.copy(alpha = 0.35f), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                UrduText(letter, fontSize = 140.sp, color = IslamicEmerald.copy(alpha = 0.2f))
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(letter) {
                            detectDragGestures(
                                onDragStart = { offset -> currentStroke = listOf(offset) },
                                onDrag = { change, _ ->
                                    change.consume()
                                    currentStroke = currentStroke + change.position
                                },
                                onDragEnd = {
                                    if (currentStroke.size > 1) strokes.add(currentStroke)
                                    currentStroke = emptyList()
                                }
                            )
                        }
                ) {
                    val strokeStyle = Stroke(width = 22f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    (strokes + listOf(currentStroke)).forEach { pts ->
                        if (pts.size > 1) {
                            val path = Path().apply {
                                moveTo(pts.first().x, pts.first().y)
                                pts.drop(1).forEach { lineTo(it.x, it.y) }
                            }
                            drawPath(path, IslamicEmerald, style = strokeStyle)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ToyButton(
                    text = "Clear",
                    icon = Icons.Rounded.Clear,
                    color = Color(0xFF94A3B8),
                    onClick = { strokes.clear(); currentStroke = emptyList() },
                    modifier = Modifier.weight(1f)
                )
                ToyButton(
                    text = "Done! ★",
                    icon = Icons.Rounded.Check,
                    color = MeadowGreen,
                    enabled = strokes.isNotEmpty(),
                    onClick = {
                        onComplete()
                        strokes.clear()
                    },
                    modifier = Modifier.weight(1f),
                    testTag = "urdu_trace_done"
                )
            }
        }
    }
}

@Composable
private fun UrduQuizTab(
    letters: List<com.example.data.model.UrduLetterItem>,
    onAnswer: (Boolean, String) -> Unit,
    onPrompt: (com.example.data.model.UrduLetterItem) -> Unit
) {
    var round by remember { mutableIntStateOf(0) }
    val target = remember(round) { letters.random() }
    val options = remember(target) {
        (listOf(target) + letters.filter { it.index != target.index }.shuffled().take(3)).shuffled()
    }
    var pickedId by remember(round) { mutableStateOf<Int?>(null) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = CardWhite,
        shadowElevation = 4.dp
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            UrduText("یہ کون سا حرف ہے؟", fontSize = 22.sp, color = IslamicEmerald)
            Text("Tap the letter for: ${target.exampleWordEn} ${target.emoji}", fontFamily = FredokaFontFamily, fontSize = 18.sp, color = InkDark)
            Spacer(Modifier.height(8.dp))
            ToyButton(
                text = "Hear Hint",
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                color = SkyBlue,
                onClick = { onPrompt(target) }
            )
            Spacer(Modifier.height(16.dp))
            options.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    pair.forEach { opt ->
                        val isPicked = pickedId == opt.index
                        val isRight = opt.index == target.index
                        val bg = when {
                            isPicked && isRight -> MeadowGreen
                            isPicked && !isRight -> Color(0xFFFF8A65)
                            else -> IslamicEmeraldSoft
                        }
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(98.dp)
                                .clickable {
                                    pickedId = opt.index
                                    onAnswer(isRight, "ur_quiz_${target.index}")
                                },
                            shape = RoundedCornerShape(22.dp),
                            color = bg,
                            shadowElevation = 3.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                UrduText(
                                    opt.letter,
                                    fontSize = 48.sp,
                                    color = if (isPicked) CardWhite else IslamicEmerald
                                )
                            }
                        }
                    }
                }
            }
            if (pickedId == target.index) {
                Spacer(Modifier.height(12.dp))
                ToyButton(
                    text = "Next Question →",
                    color = MeadowGreen,
                    onClick = { round++ },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
