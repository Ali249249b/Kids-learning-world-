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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.SlowMotionVideo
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
import com.example.data.model.CharacterId
import com.example.data.model.CharacterMood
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

// SCREEN 7: Complete 38-Letter Urdu Alphabet (Upgraded Nastaliq, Verified Artwork, Native ur-PK Audio)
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
    var urduMissingWarning by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(IslamicEmeraldSoft, SkyCream)))
    ) {
        TopGameBar(
            titleEn = "Urdu Alphabet",
            titleUr = "اردو حروفِ تہجی",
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
                    text = {
                        Text(label, fontFamily = FredokaFontFamily, fontSize = 14.sp, maxLines = 1)
                    }
                )
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Prominent animated Bobo 3D teacher card (green & white theme)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val played = viewModel.speakUrduLesson(item, slow = false)
                        urduMissingWarning = !played
                    },
                shape = RoundedCornerShape(28.dp),
                color = CardWhite,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .border(2.dp, IslamicEmerald.copy(alpha = 0.25f), RoundedCornerShape(28.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CartoonCharacter3D(
                        character = CharacterId.BOBO,
                        mood = state.teacherMood,
                        isSpeaking = state.isSpeaking,
                        modifier = Modifier.size(112.dp),
                        onTap = {
                            val played = viewModel.speakUrduLesson(item, slow = false)
                            urduMissingWarning = !played
                        }
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Bobo • بوبو استاد",
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = IslamicEmerald
                        )
                        UrduText(
                            text = item.spokenUr,
                            fontSize = 24.sp,
                            color = InkDark
                        )
                        Text(
                            text = "${item.nameEn} for ${item.exampleWordEn}",
                            fontFamily = FredokaFontFamily,
                            fontSize = 15.sp,
                            color = InkSoft
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = IslamicEmerald.copy(alpha = 0.14f),
                        modifier = Modifier.clickable {
                            val played = viewModel.speakUrduLesson(item, slow = false)
                            urduMissingWarning = !played
                        }
                    ) {
                        Box(modifier = Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Listen to Bobo",
                                tint = IslamicEmerald
                            )
                        }
                    }
                }
            }

            // Honest, friendly offline ur-PK voice status notice (never silently falls back to Hindi!)
            if (!state.urduVoiceReady || urduMissingWarning) {
                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFFFF8E1),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .border(1.5.dp, SunGold.copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = SunGoldDark)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "No Urdu (Pakistan) voice pack found on this device. To avoid incorrect Hindi pronunciation, spoken Urdu is paused — tap English Audio or install Urdu (PK) in Android Settings → Text-to-Speech.",
                            style = MaterialTheme.typography.labelMedium,
                            color = SunGoldDark
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            when (tabIndex) {
                0 -> UrduLearnTab(
                    item = item,
                    urduVoiceReady = state.urduVoiceReady,
                    onTapLetter = {
                        viewModel.soundEngine.playLetterChime(item.index)
                        urduMissingWarning = !viewModel.speakUrduLetterOnly(item)
                        viewModel.completeLesson(CategoryId.URDU_ALPHABET, "ur_${item.index}", 1)
                    },
                    onTapWord = {
                        viewModel.soundEngine.playLetterChime(item.index)
                        urduMissingWarning = !viewModel.speakUrduWordOnly(item)
                        viewModel.completeLesson(CategoryId.URDU_ALPHABET, "ur_${item.index}", 1)
                    },
                    onSpeakUrdu = {
                        viewModel.soundEngine.playLetterChime(item.index)
                        urduMissingWarning = !viewModel.speakUrduLesson(item, slow = false)
                        viewModel.completeLesson(CategoryId.URDU_ALPHABET, "ur_${item.index}", 1)
                    },
                    onSpeakUrduSlow = {
                        urduMissingWarning = !viewModel.speakUrduLesson(item, slow = true)
                    },
                    onSpeakEnglish = {
                        viewModel.speakEnglishLesson("${item.nameEn} for ${item.exampleWordEn}")
                    },
                    onRepeat = { viewModel.repeatAudio() },
                    onPrev = {
                        selectedIdx = (selectedIdx - 1 + letters.size) % letters.size
                        val next = letters[selectedIdx]
                        viewModel.soundEngine.playLetterChime(next.index)
                        urduMissingWarning = !viewModel.speakUrduLesson(next, slow = false)
                    },
                    onNext = {
                        selectedIdx = (selectedIdx + 1) % letters.size
                        val next = letters[selectedIdx]
                        viewModel.soundEngine.playLetterChime(next.index)
                        urduMissingWarning = !viewModel.speakUrduLesson(next, slow = false)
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
                        val played = viewModel.speakUrduWordOnly(target)
                        urduMissingWarning = !played
                        if (!played) {
                            viewModel.speakEnglishLesson("Find the letter for ${target.exampleWordEn}")
                        }
                    }
                )
            }

            Spacer(Modifier.height(16.dp))
            if (tabIndex != 2) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(letters) { idx, l ->
                        val active = idx == selectedIdx
                        Surface(
                            modifier = Modifier
                                .size(66.dp)
                                .clickable {
                                    selectedIdx = idx
                                    viewModel.soundEngine.playLetterChime(idx)
                                    urduMissingWarning = !viewModel.speakUrduLesson(l, slow = false)
                                    viewModel.completeLesson(CategoryId.URDU_ALPHABET, "ur_$idx", 1)
                                },
                            shape = RoundedCornerShape(18.dp),
                            color = if (active) IslamicEmerald else CardWhite,
                            shadowElevation = if (active) 6.dp else 2.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                UrduText(
                                    text = l.letter,
                                    color = if (active) CardWhite else InkDark,
                                    fontSize = 30.sp
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun UrduLearnTab(
    item: UrduLetterItem,
    urduVoiceReady: Boolean,
    onTapLetter: () -> Unit,
    onTapWord: () -> Unit,
    onSpeakUrdu: () -> Unit,
    onSpeakUrduSlow: () -> Unit,
    onSpeakEnglish: () -> Unit,
    onRepeat: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit
) {
    var bounce by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (bounce) 1.04f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "letter_bounce"
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale),
        shape = RoundedCornerShape(34.dp),
        color = CardWhite,
        shadowElevation = 7.dp
    ) {
        Column(
            modifier = Modifier
                .border(3.dp, IslamicEmerald.copy(alpha = 0.28f), RoundedCornerShape(34.dp))
                .padding(horizontal = 20.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // HUGE main Urdu alphabet letter (126sp!) — tap to hear letter name only
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(28.dp))
                    .background(IslamicEmeraldSoft.copy(alpha = 0.65f))
                    .clickable { bounce = !bounce; onTapLetter() }
                    .padding(horizontal = 36.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                UrduText(
                    text = item.letter,
                    fontSize = 126.sp,
                    color = IslamicEmerald,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(14.dp))

            // HUGE verified educational picture (172dp!) — real ruby Pomegranate for انار, Apple ONLY for سیب!
            UrduObjectArtwork(
                item = item,
                modifier = Modifier
                    .size(172.dp)
                    .clickable { bounce = !bounce; onTapWord() }
            )

            Spacer(Modifier.height(12.dp))

            // BIG Urdu example word (52sp!) in authentic Noto Nastaliq Urdu
            UrduText(
                text = item.exampleWordUr,
                fontSize = 52.sp,
                color = InkDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.clickable(onClick = onTapWord)
            )

            Spacer(Modifier.height(2.dp))

            // BIG English translation (30sp!)
            Text(
                text = "${item.nameEn} for ${item.exampleWordEn}",
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                color = IslamicEmerald,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            // Primary BIG Listen Urdu button
            ToyButton(
                text = if (urduVoiceReady) "Listen Urdu • سنیں" else "Urdu Audio (Needs ur-PK Pack)",
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                color = IslamicEmerald,
                onClick = onSpeakUrdu,
                modifier = Modifier.fillMaxWidth().heightIn(min = 58.dp),
                testTag = "urdu_listen_button"
            )

            Spacer(Modifier.height(10.dp))

            // Slow Playback + Repeat + English Audio row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ToyButton(
                    text = "Slow • آہستہ",
                    icon = Icons.Rounded.SlowMotionVideo,
                    color = SkyBlue,
                    onClick = onSpeakUrduSlow,
                    modifier = Modifier.weight(1f).heightIn(min = 54.dp),
                    testTag = "urdu_slow_button"
                )
                ToyButton(
                    text = "English",
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    color = Tangerine,
                    onClick = onSpeakEnglish,
                    modifier = Modifier.weight(1f).heightIn(min = 54.dp),
                    testTag = "urdu_english_audio_button"
                )
            }

            Spacer(Modifier.height(10.dp))

            ToyButton(
                text = "Repeat Audio",
                icon = Icons.Rounded.Replay,
                color = Color(0xFF00897B),
                onClick = onRepeat,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                testTag = "urdu_repeat_button"
            )

            Spacer(Modifier.height(12.dp))

            // Fixed voice practice: compares against BOTH Urdu & English expected words!
            SpeakPracticeButton(
                targetWord = item.exampleWordUr,
                expectedTargets = listOf(item.exampleWordUr, item.nameUr, item.letter, item.exampleWordEn, item.nameEn),
                languageTag = "ur-PK",
                buttonLabel = "Say It! • بولیں",
                isUrduMode = true,
                onResult = { matched, _ -> if (matched) onSpeakUrdu() },
                modifier = Modifier.fillMaxWidth()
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
            modifier = Modifier.weight(1f).heightIn(min = 56.dp)
        )
        ToyButton(
            text = "Next",
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            color = SunGold,
            contentColor = InkDark,
            onClick = onNext,
            modifier = Modifier.weight(1f).heightIn(min = 56.dp)
        )
    }
}

@Composable
private fun UrduTraceTab(letter: String, nameUr: String, onComplete: () -> Unit) {
    val strokes = remember(letter) { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember(letter) { mutableStateOf<List<Offset>>(emptyList()) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = CardWhite,
        shadowElevation = 5.dp
    ) {
        Column(modifier = Modifier.padding(18.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            UrduText("اپنی انگلی سے حرف لکھیں: $nameUr", fontSize = 22.sp, color = IslamicEmerald)
            Text("Trace over the faint Nastaliq letter with your finger!", style = MaterialTheme.typography.bodyMedium, color = InkSoft)
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFFF7FBF9))
                    .border(2.5.dp, IslamicEmerald.copy(alpha = 0.35f), RoundedCornerShape(26.dp)),
                contentAlignment = Alignment.Center
            ) {
                UrduText(letter, fontSize = 156.sp, color = IslamicEmerald.copy(alpha = 0.22f))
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
                    val strokeStyle = Stroke(width = 24f, cap = StrokeCap.Round, join = StrokeJoin.Round)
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
            Spacer(Modifier.height(14.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ToyButton(
                    text = "Clear",
                    icon = Icons.Rounded.Clear,
                    color = Color(0xFF94A3B8),
                    onClick = { strokes.clear(); currentStroke = emptyList() },
                    modifier = Modifier.weight(1f).heightIn(min = 56.dp)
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
                    modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                    testTag = "urdu_trace_done"
                )
            }
        }
    }
}

@Composable
private fun UrduQuizTab(
    letters: List<UrduLetterItem>,
    onAnswer: (Boolean, String) -> Unit,
    onPrompt: (UrduLetterItem) -> Unit
) {
    var round by remember { mutableIntStateOf(0) }
    val target = remember(round) { letters.random() }
    val options = remember(target) {
        (listOf(target) + letters.filter { it.index != target.index }.shuffled().take(3)).shuffled()
    }
    var pickedId by remember(round) { mutableStateOf<Int?>(null) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = CardWhite,
        shadowElevation = 5.dp
    ) {
        Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            UrduText("یہ کون سا حرف ہے؟", fontSize = 26.sp, color = IslamicEmerald)
            Spacer(Modifier.height(10.dp))
            // Verified artwork in Quiz — shows true Pomegranate for Alif/Anaar!
            UrduObjectArtwork(
                item = target,
                modifier = Modifier.size(144.dp)
            )
            Spacer(Modifier.height(8.dp))
            UrduText(target.exampleWordUr, fontSize = 36.sp, color = InkDark)
            Text(
                target.exampleWordEn,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = InkSoft
            )
            Spacer(Modifier.height(10.dp))
            ToyButton(
                text = "Hear Hint",
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                color = SkyBlue,
                onClick = { onPrompt(target) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp)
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
                                .height(112.dp)
                                .clickable {
                                    pickedId = opt.index
                                    onAnswer(isRight, "ur_quiz_${target.index}")
                                },
                            shape = RoundedCornerShape(24.dp),
                            color = bg,
                            shadowElevation = 3.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                UrduText(
                                    opt.letter,
                                    fontSize = 62.sp,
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
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)
                )
            }
        }
    }
}
