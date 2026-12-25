package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.ui.unit.min
import com.example.ui.components.SegmentTabs
import com.example.ui.components.PopupButton
import com.example.ui.components.BigPopup
import com.example.ui.components.FitGrid
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SlowMotionVideo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CategoryId
import com.example.data.model.CharacterId
import com.example.data.model.EducationalContent
import com.example.data.model.UrduLetterItem
import com.example.ui.components.CartoonCharacter3D
import com.example.ui.components.SpeakPracticeButton
import com.example.ui.components.TopGameBar
import com.example.ui.components.ToyButton
import com.example.ui.components.UrduObjectArtwork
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
import com.example.ui.theme.SunGoldDark
import com.example.ui.theme.Tangerine
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel

private val alphabetColors = listOf(
    Color(0xFFE85D75), Color(0xFFFF9F1C), Color(0xFF2EC4B6), Color(0xFF3A86FF),
    Color(0xFF9B5DE5), Color(0xFFF15BB5), Color(0xFF00A896), Color(0xFFFF6B35)
)

// SCREEN 7: Complete 38-Letter Urdu Alphabet — Single-Screen Responsive Portrait Layout
@Composable
fun UrduAlphabetScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit
) {
    val isPreschool = state.settings.ageGroup == "3-5"
    val letters = remember(isPreschool) { EducationalContent.urduAlphabet.take(if (isPreschool) 10 else EducationalContent.urduAlphabet.size) }
    var tabIndex by remember { mutableIntStateOf(0) }
    var selectedIdx by remember { mutableIntStateOf(0) }
    var open by remember { mutableStateOf(false) }


    fun show(i: Int) {
        selectedIdx = (i + letters.size) % letters.size
        open = true
        viewModel.speakUrduLesson(letters[selectedIdx], slow = false)
        viewModel.completeLesson(CategoryId.URDU_ALPHABET, "ur_$selectedIdx", 1)
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(IslamicEmeraldSoft, SkyCream)))) {
        Column(Modifier.fillMaxSize()) {
            TopGameBar(
                titleEn = "Urdu Alphabet",
                titleUr = "اردو حروفِ تہجی",
                stars = state.settings.totalStars,
                onBack = onBack,
                accentColor = IslamicEmerald
            )
            SegmentTabs(listOf("سیکھیں", "لکھیں", "کھیل"), tabIndex, IslamicEmerald) {
                tabIndex = it; viewModel.soundEngine.playTap()
            }
            val body = Modifier.weight(1f).fillMaxWidth()
            when (tabIndex) {
                0 -> FitGrid(
                    count = letters.size, columns = 10, rtl = true, tagPrefix = "urdu_letter", modifier = body,
                    color = { alphabetColors[it % alphabetColors.size] },
                    onClick = { show(it) }
                ) { i, _, h ->
                    UrduText(letters[i].letter, fontSize = (h.value / 2.5f).coerceIn(14f, 40f).sp, color = CardWhite, lineHeightFactor = 2.15f, textAlign = TextAlign.Center)
                }
                1 -> UrduTraceTab(
                    letter = letters[selectedIdx].letter,
                    nameUr = letters[selectedIdx].nameUr,
                    onComplete = { viewModel.completeLesson(CategoryId.URDU_ALPHABET, "ur_trace_$selectedIdx", 2, celebrate = true) },
                    modifier = body.padding(8.dp)
                )
                else -> UrduQuizTab(
                    letters = letters,
                    isCompact = true,
                    onAnswer = { correct, key -> viewModel.recordQuizAnswer(CategoryId.URDU_ALPHABET, correct, if (correct) key else null) },
                    onPrompt = { target -> viewModel.speakUrduLesson(target) },
                    modifier = body.padding(8.dp)
                )
            }
        }

        AnimatedVisibility(
            visible = open,
            enter = scaleIn(animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(),
            exit = scaleOut() + fadeOut()
        ) {
            val item = letters[selectedIdx]
            BigPopup(
                accent = IslamicEmerald,
                onClose = { open = false },
                onPrev = { show(selectedIdx - 1) },
                onNext = { show(selectedIdx + 1) },
                actions = {
                    PopupButton("سنیں", IslamicEmerald, "urdu_listen_button") { viewModel.speakUrduLesson(item) }
                    PopupButton("آہستہ", Tangerine, "urdu_slow_button") { viewModel.speakUrduLesson(item, slow = true) }
                    SpeakPracticeButton(
                        targetWord = item.exampleWordUr,
                        expectedTargets = listOf(item.exampleWordUr, item.nameUr, item.letter, item.exampleWordEn, item.nameEn),
                        languageTag = "ur-PK",
                        buttonLabel = "بولیں",
                        isUrduMode = true, compact = true, showNote = false,
                        onResult = { matched, _ -> if (matched) viewModel.speakUrduLesson(item) },
                        modifier = Modifier.weight(1.4f)
                    )
                    PopupButton("لکھیں", SkyBlue, "urdu_write_button") { open = false; tabIndex = 1 }
                }
            ) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val h = maxHeight
                    key(selectedIdx) {
                        val bounce = remember(selectedIdx) { Animatable(0.72f) }
                        LaunchedEffect(selectedIdx) {
                            bounce.snapTo(0.55f)
                            bounce.animateTo(
                                targetValue = 1.12f,
                                animationSpec = tween(durationMillis = 420)
                            )
                            bounce.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                            )
                        }
                        // Keep the illustration and both Urdu text lines inside the
                        // content viewport; the action bar is measured separately by BigPopup.
                        val side = min(h * 0.82f, maxWidth * 0.42f)
                        Row(
                        Modifier.fillMaxSize().scale(bounce.value).padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UrduObjectArtwork(
                            item = item,
                            emojiSize = (side.value * 0.48f).sp,
                            modifier = Modifier.size(side)
                        )
                        Column(
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            UrduText(
                                item.letter,
                                fontSize = (h.value * 0.17f).coerceIn(34f, 76f).sp,
                                color = IslamicEmerald,
                                textAlign = TextAlign.Center,
                                lineHeightFactor = 1.65f,
                                maxLines = 1
                            )
                            Spacer(Modifier.height(6.dp))
                            UrduText(
                                item.exampleWordUr,
                                fontSize = (h.value * 0.105f).coerceIn(24f, 46f).sp,
                                color = InkDark,
                                textAlign = TextAlign.Center,
                                lineHeightFactor = 1.55f,
                                maxLines = 1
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
private fun UrduTraceTab(
    letter: String,
    nameUr: String,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strokes = remember(letter) { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember(letter) { mutableStateOf<List<Offset>>(emptyList()) }

    Surface(modifier = modifier, shape = RoundedCornerShape(26.dp), color = CardWhite, shadowElevation = 4.dp) {
        // Landscape: the writing canvas takes the full height on the left;
        // title and buttons sit in a side column instead of squeezing it.
        Row(
            modifier = Modifier.fillMaxSize().padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xFFF7FBF9))
                    .border(2.dp, IslamicEmerald.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                val traceSp = ((maxHeight.value - 10f) / 2.6f).coerceIn(40f, 110f).sp
                UrduText(letter, fontSize = traceSp, color = IslamicEmerald.copy(alpha = 0.22f), lineHeightFactor = 1.95f)
                Canvas(
                    modifier = Modifier.fillMaxSize().pointerInput(letter) {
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
            Column(
                modifier = Modifier.width(190.dp).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
            ) {
                UrduText("اپنی انگلی سے حرف لکھیں: $nameUr", fontSize = 16.sp, color = IslamicEmerald, textAlign = TextAlign.Center, lineHeightFactor = 1.95f)
                ToyButton(
                    text = "Clear", icon = Icons.Rounded.Clear, color = Color(0xFF94A3B8), compact = true,
                    onClick = { strokes.clear(); currentStroke = emptyList() },
                    modifier = Modifier.fillMaxWidth()
                )
                ToyButton(
                    text = "Done! ★", icon = Icons.Rounded.Check, color = MeadowGreen, compact = true,
                    enabled = strokes.isNotEmpty(),
                    onClick = { onComplete(); strokes.clear() },
                    modifier = Modifier.fillMaxWidth(), testTag = "urdu_trace_done"
                )
            }
        }
    }
}

@Composable
private fun UrduQuizTab(
    letters: List<UrduLetterItem>,
    isCompact: Boolean,
    onAnswer: (Boolean, String) -> Unit,
    onPrompt: (UrduLetterItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var round by remember { mutableIntStateOf(0) }
    val target = remember(round) { letters.random() }
    val options = remember(target) {
        (listOf(target) + letters.filter { it.index != target.index }.shuffled().take(3)).shuffled()
    }
    var pickedId by remember(round) { mutableStateOf<Int?>(null) }

    Surface(modifier = modifier, shape = RoundedCornerShape(26.dp), color = CardWhite, shadowElevation = 4.dp) {
        // Landscape: question and hint on the left, the four big letter
        // options on the right with guaranteed height so they always show.
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.width(250.dp).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
            ) {
                UrduText("یہ کون سا حرف ہے؟", fontSize = 18.sp, color = IslamicEmerald, maxLines = 1, lineHeightFactor = 1.95f)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                    UrduObjectArtwork(item = target, modifier = Modifier.size(64.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        UrduText(target.exampleWordUr, fontSize = 22.sp, color = InkDark, maxLines = 1, lineHeightFactor = 1.95f)
                        Text(target.exampleWordEn, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = InkSoft, maxLines = 1)
                    }
                }
                ToyButton(
                    text = "Hear Hint", icon = Icons.AutoMirrored.Rounded.VolumeUp, color = SkyBlue, compact = true,
                    onClick = { onPrompt(target) }, modifier = Modifier.fillMaxWidth()
                )
            }
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.chunked(2).forEachIndexed { rIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEachIndexed { cIdx, opt ->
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
                                    .fillMaxHeight()
                                    .heightIn(min = 56.dp)
                                    .testTag("urdu_quiz_option_${rIdx * 2 + cIdx}")
                                    .clickable {
                                        pickedId = opt.index
                                        onAnswer(isRight, "ur_quiz_${target.index}")
                                    },
                                shape = RoundedCornerShape(20.dp), color = bg, shadowElevation = 2.dp
                            ) {
                                BoxWithConstraints(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val optSp = ((maxHeight.value - 6f) / 2.6f).coerceIn(18f, 36f).sp
                                    UrduText(
                                        opt.letter, fontSize = optSp,
                                        color = if (isPicked) CardWhite else IslamicEmerald,
                                        textAlign = TextAlign.Center, lineHeightFactor = 1.95f
                                    )
                                }
                            }
                        }
                    }
                }
                if (pickedId == target.index) {
                    ToyButton(
                        text = "Next Question →", color = MeadowGreen, compact = true,
                        onClick = { round++ }, modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
