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

// SCREEN 7: Complete 38-Letter Urdu Alphabet — Single-Screen Responsive Portrait Layout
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
    var showVoiceInfoDialog by remember { mutableStateOf(false) }
    var showLetterPickerDialog by remember { mutableStateOf(false) }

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
                    modifier = Modifier.height(40.dp),
                    text = {
                        Text(
                            label,
                            fontFamily = FredokaFontFamily,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 960.dp)
                .align(Alignment.CenterHorizontally)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            val availH = maxHeight
            val isCompact = availH < 540.dp
            val isShort = availH < 400.dp
            val isTall = availH >= 640.dp
            val boboSize = when {
                isShort -> 38.dp
                isCompact -> 44.dp
                isTall -> 78.dp
                else -> 72.dp
            }
            val letterSp = when {
                isShort -> 62.sp
                isCompact -> 84.sp
                isTall -> 112.sp
                else -> 98.sp
            }
            val artSize = when {
                isShort -> 70.dp
                isCompact -> 90.dp
                isTall -> 116.dp
                else -> 104.dp
            }
            val wordSp = when {
                isShort -> 21.sp
                isCompact -> 26.sp
                isTall -> 36.sp
                else -> 32.sp
            }
            val enSp = when {
                isCompact -> 15.sp
                isTall -> 20.sp
                else -> 17.sp
            }
            val showInlineStrip = availH >= 520.dp

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (isCompact) 5.dp else 8.dp)
            ) {
                // Compact animated Bobo 3D teacher strip (65–78dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            urduMissingWarning = !viewModel.speakUrduLesson(item, slow = false)
                        },
                    shape = RoundedCornerShape(20.dp),
                    color = CardWhite,
                    shadowElevation = 3.dp
                ) {
                    Row(
                        modifier = Modifier
                            .border(2.dp, IslamicEmerald.copy(alpha = 0.22f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CartoonCharacter3D(
                            character = CharacterId.BOBO,
                            mood = state.teacherMood,
                            isSpeaking = state.isSpeaking,
                            modifier = Modifier.size(boboSize),
                            onTap = {
                                urduMissingWarning = !viewModel.speakUrduLesson(item, slow = false)
                            }
                        )
                        Spacer(Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            if (!isCompact) Text(
                                text = "Bobo • بوبو استاد",
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = IslamicEmerald,
                                maxLines = 1
                            )
                            UrduText(
                                text = item.spokenUr,
                                fontSize = if (isCompact) 16.sp else 17.sp,
                                color = InkDark,
                                maxLines = 1,
                                lineHeightFactor = 1.95f
                            )
                            if (!isCompact) Text(
                                text = "${item.nameEn} for ${item.exampleWordEn}",
                                fontFamily = FredokaFontFamily,
                                fontSize = 12.sp,
                                color = InkSoft,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = CircleShape,
                            color = IslamicEmerald.copy(alpha = 0.14f),
                            modifier = Modifier.clickable {
                                urduMissingWarning = !viewModel.speakUrduLesson(item, slow = false)
                            }
                        ) {
                            Box(modifier = Modifier.size(if (isShort) 40.dp else 48.dp), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Listen to Bobo",
                                    tint = IslamicEmerald,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                // Compact single-line ur-PK voice pack status pill (tap for details; never pushes layout off screen)
                if (!state.urduVoiceReady || urduMissingWarning) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFFF8E1),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showVoiceInfoDialog = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .border(1.dp, SunGold.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.Info,
                                contentDescription = null,
                                tint = SunGoldDark,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Urdu (PK) voice pack missing — tap for info",
                                style = MaterialTheme.typography.labelSmall,
                                color = SunGoldDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                when (tabIndex) {
                    0 -> {
                        UrduLearnSingleScreenCard(
                            item = item,
                            urduVoiceReady = state.urduVoiceReady,
                            isCompact = isCompact,
                            letterSp = letterSp,
                            artSize = artSize,
                            wordSp = wordSp,
                            enSp = enSp,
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
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        )

                        // Always-visible Previous / All Letters / Next bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ToyButton(
                                text = "Prev",
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                color = SkyBlue,
                                compact = true,
                                onClick = {
                                    selectedIdx = (selectedIdx - 1 + letters.size) % letters.size
                                    val next = letters[selectedIdx]
                                    viewModel.soundEngine.playLetterChime(next.index)
                                    urduMissingWarning = !viewModel.speakUrduLesson(next, slow = false)
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "urdu_prev_button"
                            )
                            Surface(
                                modifier = Modifier
                                    .height(46.dp)
                                    .clickable { showLetterPickerDialog = true }
                                    .testTag("urdu_all_letters_button"),
                                shape = RoundedCornerShape(14.dp),
                                color = CardWhite,
                                shadowElevation = 2.dp
                            ) {
                                Box(
                                    modifier = Modifier
                                        .border(1.5.dp, IslamicEmerald.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "${selectedIdx + 1}/${letters.size}",
                                        fontFamily = FredokaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = IslamicEmerald
                                    )
                                }
                            }
                            ToyButton(
                                text = "Next",
                                icon = Icons.AutoMirrored.Rounded.ArrowForward,
                                color = SunGold,
                                contentColor = InkDark,
                                compact = true,
                                onClick = {
                                    selectedIdx = (selectedIdx + 1) % letters.size
                                    val next = letters[selectedIdx]
                                    viewModel.soundEngine.playLetterChime(next.index)
                                    urduMissingWarning = !viewModel.speakUrduLesson(next, slow = false)
                                    viewModel.completeLesson(CategoryId.URDU_ALPHABET, "ur_${next.index}", 1)
                                },
                                modifier = Modifier.weight(1f),
                                testTag = "urdu_next_button"
                            )
                        }
                    }

                    1 -> UrduTraceTab(
                        letter = item.letter,
                        nameUr = item.nameUr,
                        onComplete = {
                            viewModel.completeLesson(CategoryId.URDU_ALPHABET, "ur_trace_${item.index}", 2, celebrate = true)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )

                    else -> UrduQuizTab(
                        letters = letters,
                        isCompact = isCompact,
                        onAnswer = { correct, key ->
                            viewModel.recordQuizAnswer(CategoryId.URDU_ALPHABET, correct, if (correct) key else null)
                        },
                        onPrompt = { target ->
                            val played = viewModel.speakUrduWordOnly(target)
                            urduMissingWarning = !played
                            if (!played) {
                                viewModel.speakEnglishLesson("Find the letter for ${target.exampleWordEn}")
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }

                // Inline scrollable letter chip strip on taller screens (360×780, 393×852)
                if (tabIndex != 2 && showInlineStrip) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(letters) { idx, l ->
                            val active = idx == selectedIdx
                            Surface(
                                modifier = Modifier
                                    .width(48.dp)
                                    .height(52.dp)
                                    .clickable {
                                        selectedIdx = idx
                                        viewModel.soundEngine.playLetterChime(idx)
                                        urduMissingWarning = !viewModel.speakUrduLesson(l, slow = false)
                                        viewModel.completeLesson(CategoryId.URDU_ALPHABET, "ur_$idx", 1)
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (active) IslamicEmerald else CardWhite,
                                shadowElevation = if (active) 4.dp else 1.dp
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize().padding(vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    UrduText(
                                        text = l.letter,
                                        color = if (active) CardWhite else InkDark,
                                        fontSize = 19.sp,
                                        lineHeightFactor = 1.95f
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showVoiceInfoDialog) {
        AlertDialog(
            onDismissRequest = { showVoiceInfoDialog = false },
            icon = { Icon(Icons.Rounded.Info, contentDescription = null, tint = SunGoldDark) },
            title = { Text("Urdu (Pakistan) Voice", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "No Urdu (Pakistan) voice pack is installed on this device. To avoid incorrect Hindi pronunciation, spoken Urdu is paused instead of falling back to Hindi. You can tap English Audio anytime or install Urdu (Pakistan) under Android Settings → Text-to-Speech."
                )
            },
            confirmButton = {
                TextButton(onClick = { showVoiceInfoDialog = false }) { Text("OK") }
            }
        )
    }

    if (showLetterPickerDialog) {
        AlertDialog(
            onDismissRequest = { showLetterPickerDialog = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pick Urdu Letter", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold)
                    UrduText("حروف", fontSize = 18.sp, color = IslamicEmerald, lineHeightFactor = 1.95f)
                }
            },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 72.dp),
                    modifier = Modifier.heightIn(max = 340.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(letters) { idx, l ->
                        val active = idx == selectedIdx
                        Surface(
                            modifier = Modifier
                                .height(54.dp)
                                .clickable {
                                    selectedIdx = idx
                                    showLetterPickerDialog = false
                                    viewModel.soundEngine.playLetterChime(idx)
                                    urduMissingWarning = !viewModel.speakUrduLesson(l, slow = false)
                                    viewModel.completeLesson(CategoryId.URDU_ALPHABET, "ur_$idx", 1)
                                },
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) IslamicEmerald else IslamicEmeraldSoft
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(vertical = 2.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                UrduText(
                                    text = l.letter,
                                    color = if (active) CardWhite else InkDark,
                                    fontSize = 20.sp,
                                    lineHeightFactor = 1.95f
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showLetterPickerDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun UrduLearnSingleScreenCard(
    item: UrduLetterItem,
    urduVoiceReady: Boolean,
    isCompact: Boolean,
    letterSp: TextUnit,
    artSize: Dp,
    wordSp: TextUnit,
    enSp: TextUnit,
    onTapLetter: () -> Unit,
    onTapWord: () -> Unit,
    onSpeakUrdu: () -> Unit,
    onSpeakUrduSlow: () -> Unit,
    onSpeakEnglish: () -> Unit,
    onRepeat: () -> Unit,
    modifier: Modifier = Modifier
) {
    var bounce by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (bounce) 1.03f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "letter_bounce"
    )

    Surface(
        modifier = modifier.scale(scale),
        shape = RoundedCornerShape(26.dp),
        color = CardWhite,
        shadowElevation = 5.dp
    ) {
        // Landscape hero: BIG letter and its PICTURE side by side
        // (e.g. الف next to the pomegranate artwork), audio buttons in a
        // side column. The word label sits BELOW the picture in normal
        // flow, never over it, so the picture can never hide behind the
        // label (Ali's v1.6 screenshot: duck hidden behind its pill).
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .border(2.5.dp, IslamicEmerald.copy(alpha = 0.28f), RoundedCornerShape(26.dp))
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            val heroH = maxHeight
            // Nastaliq letters like ب sit low in their line box and the
            // dot hangs below it; at /2.25 the dot was clipped by the
            // card edge (v1.6 screenshot). /3.0 keeps the letter big
            // while leaving real room above and below for dots.
            val fitLetterSp = ((heroH.value - 6f) / 3.0f).coerceIn(30f, 72f).sp
            // Picture shares its column with the word label below it
            // (~46dp), so size the artwork to what is actually left.
            val artBoxSize = (heroH - 52.dp).coerceIn(64.dp, 170.dp)
            val buttonsWidth = if (maxWidth > 620.dp) 212.dp else 168.dp
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Big letter
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(22.dp))
                        .background(IslamicEmeraldSoft.copy(alpha = 0.72f))
                        .clickable { bounce = !bounce; onTapLetter() },
                    contentAlignment = Alignment.Center
                ) {
                    UrduText(
                        text = item.letter, fontSize = fitLetterSp, color = IslamicEmerald,
                        textAlign = TextAlign.Center, maxLines = 1, lineHeightFactor = 2.15f
                    )
                }
                // Picture of the example word, name label BELOW it in
                // normal flow (never overlaid on the picture)
                Column(
                    modifier = Modifier
                        .weight(1.15f)
                        .fillMaxHeight()
                        .clickable { bounce = !bounce; onTapWord() },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    UrduObjectArtwork(item = item, modifier = Modifier.size(artBoxSize))
                    Spacer(Modifier.height(2.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardWhite.copy(alpha = 0.94f),
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            UrduText(
                                text = item.exampleWordUr, fontSize = 16.sp, color = InkDark,
                                textAlign = TextAlign.Center, maxLines = 1, lineHeightFactor = 2.15f
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${item.nameEn} for ${item.exampleWordEn}",
                                fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold,
                                fontSize = 13.sp, color = IslamicEmerald, maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                // Audio buttons: 3 compact rows that fit the card height
                Column(
                    modifier = Modifier.width(buttonsWidth).fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ToyButton(
                            text = if (urduVoiceReady) "Listen" else "Urdu",
                            icon = Icons.AutoMirrored.Rounded.VolumeUp, color = IslamicEmerald, compact = true,
                            onClick = onSpeakUrdu, modifier = Modifier.weight(1f), testTag = "urdu_listen_button"
                        )
                        ToyButton(
                            text = "Slow", icon = Icons.Rounded.SlowMotionVideo, color = SkyBlue, compact = true,
                            onClick = onSpeakUrduSlow, modifier = Modifier.weight(1f), testTag = "urdu_slow_button"
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ToyButton(
                            text = "EN", icon = Icons.AutoMirrored.Rounded.VolumeUp, color = Tangerine, compact = true,
                            onClick = onSpeakEnglish, modifier = Modifier.weight(1f), testTag = "urdu_english_audio_button"
                        )
                        ToyButton(
                            text = "Repeat", icon = Icons.Rounded.Replay, color = Color(0xFF00897B), compact = true,
                            onClick = onRepeat, modifier = Modifier.weight(1f), testTag = "urdu_repeat_button"
                        )
                    }
                    SpeakPracticeButton(
                        targetWord = item.exampleWordUr,
                        expectedTargets = listOf(item.exampleWordUr, item.nameUr, item.letter, item.exampleWordEn, item.nameEn),
                        languageTag = "ur-PK",
                        buttonLabel = "Say It! • بولیں",
                        isUrduMode = true, compact = true, showNote = false,
                        onResult = { matched, _ -> if (matched) onSpeakUrdu() },
                        modifier = Modifier.fillMaxWidth()
                    )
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
