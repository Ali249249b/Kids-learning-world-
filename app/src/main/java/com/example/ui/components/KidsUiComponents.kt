package com.example.ui.components

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.CharacterId
import com.example.data.model.CharacterMood
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSoft
import com.example.ui.theme.LocalAppLanguage
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyCream
import com.example.ui.theme.SkyCreamAlt
import com.example.ui.theme.StarYellow
import com.example.ui.theme.SunGold
import com.example.ui.theme.SunGoldDark
import com.example.ui.theme.UrduNastaliqFontFamily
import java.util.Locale

@Composable
fun WorldGradientBackground(
    topColor: Color = SkyCreamAlt,
    bottomColor: Color = SkyCream,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(topColor, bottomColor)))
    ) {
        content()
    }
}

/**
 * Renders Urdu text with bundled Noto Nastaliq Urdu font and authentic RTL direction.
 */
@Composable
fun UrduText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = InkDark,
    fontSize: TextUnit = 18.sp,
    fontWeight: FontWeight = FontWeight.Normal,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
    lineHeightFactor: Float = 2.0f
) {
    // Nastaliq glyphs rise and fall well beyond a normal line box; reserve
    // real height for them so dots/descenders are never clipped by the
    // next line or by a fixed-height card.
    val safeFactor = lineHeightFactor.coerceAtLeast(2.15f)
    val minLineHeight = with(LocalDensity.current) { (fontSize * safeFactor).toDp() }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,
            modifier = Modifier.heightIn(min = minLineHeight).then(modifier),
            color = color,
            style = androidx.compose.ui.text.TextStyle(
                fontFamily = UrduNastaliqFontFamily,
                fontSize = fontSize,
                lineHeight = fontSize * safeFactor,
                lineHeightStyle = androidx.compose.ui.text.style.LineHeightStyle(
                    alignment = androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center,
                    trim = androidx.compose.ui.text.style.LineHeightStyle.Trim.None
                ),
                fontWeight = fontWeight,
                textAlign = textAlign,
                textDirection = androidx.compose.ui.text.style.TextDirection.Rtl,
                platformStyle = androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = true)
            ),
            maxLines = maxLines,
            softWrap = true,
            overflow = TextOverflow.Visible
        )
    }
}

/**
 * Smart bilingual text helper honoring the active AppLanguage mode.
 */
@Composable
fun BilingualText(
    en: String,
    ur: String,
    modifier: Modifier = Modifier,
    color: Color = InkDark,
    enSize: TextUnit = 16.sp,
    urSize: TextUnit = 16.sp,
    textAlign: TextAlign = TextAlign.Start,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start
) {
    val lang = LocalAppLanguage.current
    Column(modifier = modifier, horizontalAlignment = horizontalAlignment) {
        if (lang == AppLanguage.URDU || lang == AppLanguage.BILINGUAL) {
            UrduText(
                text = ur,
                color = color,
                fontSize = urSize,
                textAlign = textAlign
            )
        }
        if (lang == AppLanguage.ENGLISH || lang == AppLanguage.BILINGUAL) {
            Text(
                text = en,
                color = if (lang == AppLanguage.BILINGUAL) color.copy(alpha = 0.85f) else color,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = enSize,
                lineHeight = enSize * 1.15f,
                textAlign = textAlign
            )
        }
    }
}

/**
 * Chunky 3D-pressable toy button for little fingers (minimum 52.dp height!).
 */
@Composable
fun ToyButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = SkyBlue,
    shadowColor: Color = color.copy(red = (color.red * 0.72f), green = (color.green * 0.72f), blue = (color.blue * 0.72f)),
    contentColor: Color = CardWhite,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isUrdu: Boolean = false,
    compact: Boolean = false,
    testTag: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val bottomLip = if (compact) 3.dp else 4.dp
    val pressOffset by animateDpAsState(if (pressed && enabled) bottomLip - 1.dp else 0.dp, label = "press")
    val shapeRadius = if (compact) 16.dp else 20.dp

    Box(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .heightIn(min = if (compact) 40.dp else 48.dp)
            .clip(RoundedCornerShape(shapeRadius))
            .background(if (enabled) shadowColor else Color(0xFFCBD5E1))
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(bottom = (bottomLip - pressOffset).coerceAtLeast(1.dp))
            .clip(RoundedCornerShape(shapeRadius))
            .background(if (enabled) color else Color(0xFFE2E8F0))
            .padding(horizontal = if (compact) 10.dp else 16.dp, vertical = if (compact) 4.dp else 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (enabled) contentColor else InkSoft,
                    modifier = Modifier.size(if (compact) 18.dp else 21.dp)
                )
                Spacer(Modifier.width(if (compact) 5.dp else 7.dp))
            }
            if (isUrdu) {
                UrduText(
                    text = text,
                    color = if (enabled) contentColor else InkSoft,
                    fontSize = if (compact) 15.sp else 17.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeightFactor = 2.15f
                )
            } else {
                Text(
                    text = text,
                    color = if (enabled) contentColor else InkSoft,
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (compact) 13.sp else 15.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun StarPill(
    stars: Int,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .heightIn(min = 36.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFFFF8E1),
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .border(1.5.dp, SunGold, RoundedCornerShape(20.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Star,
                contentDescription = "Stars earned",
                tint = SunGold,
                modifier = Modifier.size(19.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = stars.toString(),
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = SunGoldDark
            )
        }
    }
}

@Composable
fun TopGameBar(
    titleEn: String,
    titleUr: String,
    stars: Int,
    onBack: () -> Unit,
    onRepeatAudio: (() -> Unit)? = null,
    accentColor: Color = SkyBlue
) {
    val lang = LocalAppLanguage.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 44.dp)
            .padding(horizontal = 10.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            modifier = Modifier
                .testTag("back_button"),
            shape = CircleShape,
            color = CardWhite,
            shadowElevation = 3.dp
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(38.dp)) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = accentColor
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            if (lang == AppLanguage.URDU) {
                UrduText(titleUr, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, lineHeightFactor = 2.15f)
            } else if (lang == AppLanguage.ENGLISH) {
                Text(
                    titleEn,
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = InkDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                // Landscape height is precious: English + Urdu titles sit
                // side by side in one slim row instead of stacking, so the
                // big letter / picture card below keeps real height.
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        titleEn,
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = InkDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(10.dp))
                    UrduText(titleUr, fontSize = 13.sp, color = InkSoft, maxLines = 1, lineHeightFactor = 2.15f)
                }
            }
        }
        if (onRepeatAudio != null) {
            Surface(
                modifier = Modifier.testTag("repeat_audio_button"),
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.14f)
            ) {
                IconButton(onClick = onRepeatAudio, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = stringResource(R.string.cd_repeat),
                        tint = accentColor
                    )
                }
            }
            Spacer(Modifier.width(6.dp))
        }
        StarPill(stars = stars)
    }
}

/**
 * Interactive 3D Cartoon Teacher Banner with live talking lip-sync mouth and Listen button.
 */
@Composable
fun TeacherBanner(
    character: CharacterId,
    mood: CharacterMood,
    isSpeaking: Boolean,
    messageEn: String,
    messageUr: String,
    onSpeak: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val lang = LocalAppLanguage.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onSpeak),
        shape = RoundedCornerShape(if (compact) 20.dp else 24.dp),
        color = CardWhite,
        shadowElevation = 3.dp
    ) {
        Row(
            modifier = Modifier
                .border(2.dp, character.accentColor.copy(alpha = 0.25f), RoundedCornerShape(if (compact) 20.dp else 24.dp))
                .padding(horizontal = if (compact) 10.dp else 12.dp, vertical = if (compact) 4.dp else 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CartoonCharacter3D(
                character = character,
                mood = mood,
                isSpeaking = isSpeaking,
                modifier = Modifier.size(if (compact) 44.dp else 68.dp),
                onTap = onSpeak
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                if (!compact) Text(
                    text = if (lang == AppLanguage.URDU) character.nameUr else character.nameEn,
                    fontFamily = if (lang == AppLanguage.URDU) UrduNastaliqFontFamily else FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = character.accentColor,
                    maxLines = 1
                )
                if (lang == AppLanguage.URDU || lang == AppLanguage.BILINGUAL) {
                    UrduText(
                        text = messageUr,
                        fontSize = if (compact) 13.sp else 14.sp,
                        color = InkDark,
                        maxLines = if (compact) 1 else 2,
                        lineHeightFactor = 2.15f
                    )
                }
                if (lang == AppLanguage.ENGLISH || lang == AppLanguage.BILINGUAL) {
                    Text(
                        text = messageEn,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (lang == AppLanguage.BILINGUAL) InkSoft else InkDark,
                        maxLines = if (compact) 1 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(
                onClick = onSpeak,
                modifier = Modifier.testTag("teacher_listen_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(character.accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.cd_listen),
                        tint = character.accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Opt-in on-device SpeechRecognizer practice button. Requests RECORD_AUDIO only when tapped.
 */
@Composable
fun SpeakPracticeButton(
    targetWord: String,
    languageTag: String = "en-US",
    onResult: (Boolean, String) -> Unit,
    modifier: Modifier = Modifier,
    expectedTargets: List<String> = listOf(targetWord),
    buttonLabel: String = "Say It!",
    isUrduMode: Boolean = false,
    compact: Boolean = false,
    showNote: Boolean = true
) {
    val context = LocalContext.current
    var listening by remember { mutableStateOf(false) }
    var statusEn by remember { mutableStateOf("") }
    var statusUr by remember { mutableStateOf("") }
    var lastMatched by remember { mutableStateOf<Boolean?>(null) }
    // On-device recognition only: a child's voice must not leave the phone.
    val available = remember(context) {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
            SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
    }

    var recognizer by remember { mutableStateOf<SpeechRecognizer?>(null) }
    DisposableEffect(Unit) {
        onDispose {
            runCatching { recognizer?.destroy() }
        }
    }

    fun startListening() {
        if (!available || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
            statusEn = "Voice practice isn't available on this phone yet. Tap Listen instead!"
            statusUr = "اس فون پر مائیک دستیاب نہیں ہے۔ سنیں بٹن دبائیں!"
            lastMatched = null
            return
        }
        runCatching {
            recognizer?.destroy()
            val sr = SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
            recognizer = sr
            sr.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) {
                    listening = true
                    statusEn = "Listening... speak clearly!"
                    statusUr = "سن رہے ہیں... پیارے بچے بولیں!"
                    lastMatched = null
                }
                override fun onBeginningOfSpeech() {}
                override fun onRmsChanged(rmsdB: Float) {}
                override fun onBufferReceived(buffer: ByteArray?) {}
                override fun onEndOfSpeech() { listening = false }
                override fun onError(error: Int) {
                    listening = false
                    statusEn = "Nice try! Let's listen once and try again!"
                    statusUr = "اچھی کوشش! ایک بار سنیں اور دوبارہ بولیں!"
                    lastMatched = false
                }
                override fun onResults(results: Bundle?) {
                    listening = false
                    val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION).orEmpty()
                    val spoken = matches.firstOrNull().orEmpty()
                    val normalizedTargets = expectedTargets.filter { it.isNotBlank() }
                    val matched = matches.any { heard ->
                        normalizedTargets.any { tgt ->
                            heard.contains(tgt, ignoreCase = true) || tgt.contains(heard, ignoreCase = true)
                        }
                    }
                    lastMatched = matched
                    if (matched) {
                        statusEn = "Awesome! Heard: \"$spoken\""
                        statusUr = "شاباش! بہت اچھا بولا!"
                    } else {
                        statusEn = "Great effort! Heard \"$spoken\". Try again!"
                        statusUr = "بہت اچھی کوشش! دوبارہ کوشش کریں!"
                    }
                    onResult(matched, spoken)
                }
                override fun onPartialResults(partialResults: Bundle?) {}
                override fun onEvent(eventType: Int, params: Bundle?) {}
            })
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageTag)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageTag)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
            }
            sr.startListening(intent)
        }.onFailure {
            listening = false
            statusEn = "Tap Listen to hear the sound first!"
            statusUr = "پہلے آواز سنیں اور پھر کوشش کریں!"
        }
    }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startListening() else {
            statusEn = "Mic permission skipped — tap Listen anytime!"
            statusUr = "مائیک کی اجازت نہیں دی گئی۔"
        }
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        ToyButton(
            text = if (listening) (if (isUrduMode) "سن رہے ہیں..." else "Listening...") else buttonLabel,
            icon = Icons.Rounded.Mic,
            color = if (listening) SunGold else MeadowGreen,
            contentColor = if (listening) InkDark else CardWhite,
            isUrdu = false,
            compact = compact,
            onClick = {
                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                if (granted || !available) startListening() else permLauncher.launch(Manifest.permission.RECORD_AUDIO)
            },
            modifier = Modifier.fillMaxWidth(),
            testTag = "mic_practice_button"
        )
        if (statusEn.isNotEmpty() || statusUr.isNotEmpty()) {
            Spacer(Modifier.height(2.dp))
            val feedbackColor = when (lastMatched) {
                true -> MeadowGreen
                false -> Color(0xFFE65100)
                null -> InkSoft
            }
            if (isUrduMode && statusUr.isNotEmpty()) {
                UrduText(statusUr, fontSize = 13.sp, color = feedbackColor, textAlign = TextAlign.Center, maxLines = 1, lineHeightFactor = 2.15f)
            }
            if (statusEn.isNotEmpty()) {
                Text(
                    statusEn,
                    style = MaterialTheme.typography.labelSmall,
                    color = feedbackColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (isUrduMode && showNote) {
            Text(
                text = if (available) "Speech accuracy depends on device Urdu support."
                else "Mic unavailable — Listen audio stays ready!",
                style = MaterialTheme.typography.labelSmall,
                color = InkSoft,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun CelebrationOverlay(
    visible: Boolean,
    messageEn: String,
    messageUr: String,
    starsEarned: Int,
    character: CharacterId,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(initialScale = 0.85f),
        exit = fadeOut()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x660F172A))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            ConfettiBurst(modifier = Modifier.fillMaxSize())
            Surface(
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth(0.88f),
                shape = RoundedCornerShape(32.dp),
                color = CardWhite,
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CartoonCharacter3D(
                        character = character,
                        mood = CharacterMood.JUMPING,
                        isSpeaking = false,
                        modifier = Modifier.size(130.dp)
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        repeat(3) {
                            Icon(
                                Icons.Rounded.Star,
                                contentDescription = null,
                                tint = StarYellow,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "+$starsEarned Stars!",
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = SunGoldDark
                    )
                    Spacer(Modifier.height(6.dp))
                    UrduText(messageUr, fontSize = 18.sp, textAlign = TextAlign.Center)
                    Text(
                        messageEn,
                        fontFamily = FredokaFontFamily,
                        fontSize = 16.sp,
                        color = InkSoft,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    ToyButton(
                        text = "Yay! Continue",
                        color = MeadowGreen,
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "celebration_continue_button"
                    )
                }
            }
        }
    }
}

@Composable
fun CardContainer(
    modifier: Modifier = Modifier,
    borderColor: Color = Color(0xFFE2E8F0),
    containerColor: Color = CardWhite,
    padding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        shadowElevation = 3.dp
    ) {
        Box(
            modifier = Modifier
                .border(1.5.dp, borderColor, RoundedCornerShape(24.dp))
                .padding(padding)
        ) {
            content()
        }
    }
}

@Composable
fun RoundedPillTag(
    text: String,
    color: Color,
    textColor: Color = color,
    height: Dp = 28.dp
) {
    Box(
        modifier = Modifier
            .height(height)
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            fontFamily = FredokaFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = textColor,
            maxLines = 1
        )
    }
}
