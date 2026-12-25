package com.example.ui.screens

import com.example.BuildConfig
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.VoiceGender
import com.example.ui.components.TopGameBar
import com.example.ui.components.ToyButton
import com.example.ui.components.UrduText
import com.example.ui.theme.BerryCoral
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.InkDark
import com.example.ui.theme.InkSoft
import com.example.ui.theme.IslamicEmerald
import com.example.ui.theme.MeadowGreen
import com.example.ui.theme.RoyalPlum
import com.example.ui.theme.RoyalPlumSoft
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyCream
import com.example.ui.theme.SkyCreamAlt
import com.example.ui.theme.SunGoldDark
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel

// Simple Parent Verification Gate Dialog
@Composable
fun ParentGateDialog(
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    val a = remember { (6..14).random() }
    val b = remember { (4..12).random() }
    var answerText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = RoyalPlum) },
        title = {
            Text("Parent Check", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Please solve this quick sum to open the Parent Dashboard:")
                Text(
                    "$a + $b = ?",
                    fontFamily = FredokaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = RoyalPlum
                )
                OutlinedTextField(
                    value = answerText,
                    onValueChange = { answerText = it.filter { ch -> ch.isDigit() }; errorMsg = "" },
                    label = { Text("Answer") },
                    singleLine = true,
                    modifier = Modifier.testTag("parent_gate_input")
                )
                if (errorMsg.isNotEmpty()) {
                    Text(errorMsg, color = BerryCoral, style = MaterialTheme.typography.labelMedium)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (answerText.toIntOrNull() == a + b) {
                        onSuccess()
                    } else {
                        errorMsg = "Try again, grown-up!"
                    }
                },
                modifier = Modifier.testTag("parent_gate_submit")
            ) {
                Text("Unlock", fontFamily = FredokaFontFamily, color = RoyalPlum)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// SCREEN 18: Parent Dashboard (Protected)
@Composable
fun ParentDashboardScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit
) {
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(RoyalPlumSoft, SkyCream)))
    ) {
        TopGameBar(
            titleEn = "Parent Dashboard",
            titleUr = "والدین کا کنٹرول",
            stars = state.settings.totalStars,
            onBack = onBack,
            accentColor = RoyalPlum
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 960.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(shape = RoundedCornerShape(24.dp), color = CardWhite, shadowElevation = 3.dp) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Learning Summary", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 19.sp, color = RoyalPlum)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ParentMetric("Completed Lessons", "${state.progress.size}", Modifier.weight(1f))
                        ParentMetric("Quiz Accuracy", "${state.quizAccuracyPercent}%", Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ParentMetric("Time Spent", "${state.settings.totalMinutesLearned} min", Modifier.weight(1f))
                        ParentMetric("Favorite World", state.favoriteCategory.titleEn, Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ParentMetric("Total Stars", "${state.settings.totalStars}", Modifier.weight(1f))
                        ParentMetric("Saved Drawings", "${state.drawings.size}", Modifier.weight(1f))
                    }
                }
            }

            SettingsControlsCard(state = state, viewModel = viewModel)

            Surface(shape = RoundedCornerShape(24.dp), color = CardWhite, shadowElevation = 2.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = IslamicEmerald)
                        Spacer(Modifier.width(8.dp))
                        Text("Child Safety Pledge", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = IslamicEmerald)
                    }
                    Text(
                        "• 100% Free with zero ads or in-app purchases\n• No chat, social media, or external links\n• All progress and drawings stay strictly on this device\n• No location tracking or personal accounts",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSoft
                    )
                }
            }

            // ElevenLabs free plan requires attribution for its audio.
            Text("Urdu letter voice: ElevenLabs (elevenlabs.io)", style = MaterialTheme.typography.labelSmall, color = InkSoft)
            ToyButton(
                text = "Reset Learning Progress",
                icon = Icons.Rounded.DeleteForever,
                color = BerryCoral,
                onClick = { confirmReset = true },
                modifier = Modifier.fillMaxWidth(),
                testTag = "reset_progress_button"
            )
            ToyButton(
                text = "Lock Parent Area",
                icon = Icons.Rounded.Lock,
                color = RoyalPlum,
                onClick = { viewModel.lockParentArea() },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
        }
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset all progress?", fontFamily = FredokaFontFamily) },
            text = { Text("This clears all stars, completed lessons, badges, quiz stats, and saved drawings on this device.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.resetProgress()
                        confirmReset = false
                    }
                ) { Text("Reset", color = BerryCoral) }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text("Keep Data") }
            }
        )
    }
}

// SCREEN 19: Settings Screen
@Composable
fun SettingsScreen(
    state: KidsUiState,
    viewModel: KidsViewModel,
    onBack: () -> Unit,
    onOpenParent: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(SkyCreamAlt, SkyCream)))
    ) {
        TopGameBar(
            titleEn = "Settings",
            titleUr = "ترتیبات",
            stars = state.settings.totalStars,
            onBack = onBack,
            accentColor = SkyBlue
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = 960.dp)
                .align(Alignment.CenterHorizontally)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SettingsControlsCard(state = state, viewModel = viewModel)

            Surface(shape = RoundedCornerShape(18.dp), color = Color(0xFFE6F7ED)) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.WifiOff, contentDescription = null, tint = MeadowGreen)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(stringResource(R.string.offline_badge), fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MeadowGreen)
                        Text(
                            if (state.urduVoiceReady) "Urdu & English device voices ready!" else "English ready. Install Urdu (PK) voice pack for spoken Urdu.",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkSoft
                        )
                    }
                }
            }

            ToyButton(
                text = "Open Parent Dashboard",
                icon = Icons.Rounded.Shield,
                color = RoyalPlum,
                compact = true,
                onClick = onOpenParent,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SettingsControlsCard(state: KidsUiState, viewModel: KidsViewModel) {
    Surface(shape = RoundedCornerShape(20.dp), color = CardWhite, shadowElevation = 3.dp) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Learning Age • عمر کا گروپ", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InkDark)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("3-5" to "3–5 Years • سال", "5-8" to "5–8 Years • سال").forEach { (age, label) ->
                    val selected = state.settings.ageGroup == age
                    Surface(
                        modifier = Modifier.weight(1f).testTag("age_group_$age").clickable { viewModel.setAgeGroup(age) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) IslamicEmerald else SkyCreamAlt
                    ) {
                        Text(
                            label,
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            fontFamily = FredokaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (selected) CardWhite else InkDark,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            Text("Language Mode • زبان", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InkDark)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AppLanguage.entries.forEach { lang ->
                    val sel = state.language == lang
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.setLanguage(lang) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (sel) SkyBlue else SkyCreamAlt
                    ) {
                        Column(modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = when (lang) {
                                    AppLanguage.URDU -> "اردو"
                                    AppLanguage.ENGLISH -> "EN"
                                    AppLanguage.BILINGUAL -> "Both"
                                },
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = if (sel) CardWhite else InkDark
                            )
                        }
                    }
                }
            }

            Text("Voice Option • آواز", fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = InkDark)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                VoiceGender.entries.forEach { vg ->
                    val sel = state.voiceGender == vg
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { viewModel.setVoiceGender(vg) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (sel) IslamicEmerald else SkyCreamAlt
                    ) {
                        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                            Text(vg.labelEn, fontFamily = FredokaFontFamily, fontSize = 12.sp, color = if (sel) CardWhite else InkDark)
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Speed, contentDescription = null, tint = SkyBlue)
                Spacer(Modifier.width(6.dp))
                Text("Speaking Speed: ${String.format("%.2fx", state.settings.speechSpeed)}", fontFamily = FredokaFontFamily, fontSize = 13.sp, color = InkDark)
            }
            Slider(
                value = state.settings.speechSpeed,
                onValueChange = { viewModel.setSpeechSpeed(it) },
                valueRange = 0.6f..1.3f,
                modifier = Modifier.height(28.dp),
                colors = SliderDefaults.colors(thumbColor = SkyBlue, activeTrackColor = SkyBlue)
            )

            ToggleRow("Background Music • موسیقی", state.settings.musicEnabled) { viewModel.setMusicEnabled(it) }
            ToggleRow("Sound Effects • آوازیں", state.settings.sfxEnabled) { viewModel.setSfxEnabled(it) }
            ToggleRow("Low-Graphics Mode", state.settings.lowGraphicsMode) { viewModel.setLowGraphicsMode(it) }
            Text("Version " + BuildConfig.VERSION_NAME, fontFamily = FredokaFontFamily, fontSize = 11.sp, color = InkSoft)
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontFamily = FredokaFontFamily, fontSize = 14.sp, color = InkDark, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ParentMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = InkSoft)
        Text(value, fontFamily = FredokaFontFamily, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = InkDark)
    }
}
