package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.audio.KidsSoundEngine
import com.example.audio.KidsVoiceManager
import com.example.data.local.KidsDatabase
import com.example.data.local.KidsRepository
import com.example.data.model.AppLanguage
import com.example.ui.screens.UrduAlphabetScreen
import com.example.ui.theme.KidsLearningWorldTheme
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-mdpi")
class UrduScreenFitRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createViewModel(context: Context): KidsViewModel {
        val db = KidsDatabase.getInstance(context)
        val repository = KidsRepository(context, db.kidsDao())
        val soundEngine = KidsSoundEngine()
        val voiceManager = KidsVoiceManager(context, soundEngine)
        return KidsViewModel(repository, soundEngine, voiceManager)
    }

    private fun assertControlsFitInPortrait(width: Dp, usableHeight: Dp, label: String) {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val viewModel = createViewModel(context)

        composeRule.setContent {
            KidsLearningWorldTheme(language = AppLanguage.BILINGUAL, lowGraphicsMode = false) {
                Box(modifier = Modifier.size(width = width, height = usableHeight)) {
                    UrduAlphabetScreen(
                        state = KidsUiState(urduVoiceReady = false),
                        viewModel = viewModel,
                        onBack = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        val requiredTags = listOf(
            "back_button",
            "urdu_listen_button",
            "urdu_slow_button",
            "urdu_english_audio_button",
            "mic_practice_button",
            "urdu_repeat_button",
            "urdu_prev_button",
            "urdu_all_letters_button",
            "urdu_next_button"
        )

        requiredTags.forEach { tag ->
            val bounds = composeRule.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertTrue(
                "$label: $tag bottom (${bounds.bottom}) must fit within usableHeight ($usableHeight)",
                bounds.bottom <= usableHeight + 1.dp
            )
            assertTrue(
                "$label: $tag right (${bounds.right}) must fit within width ($width)",
                bounds.right <= width + 1.dp
            )
            assertTrue(
                "$label: $tag left (${bounds.left}) must be >= 0.dp",
                bounds.left >= (-1).dp
            )
        }
    }

    @Test
    fun `urdu alphabet fits 360x640 portrait without scrolling`() {
        // 360x640 minus ~72dp system status + nav bars
        assertControlsFitInPortrait(width = 360.dp, usableHeight = 568.dp, label = "360x640")
    }

    @Test
    fun `urdu alphabet fits 360x780 portrait without scrolling`() {
        assertControlsFitInPortrait(width = 360.dp, usableHeight = 708.dp, label = "360x780")
    }

    @Test
    fun `urdu alphabet fits 393x852 portrait without scrolling`() {
        assertControlsFitInPortrait(width = 393.dp, usableHeight = 780.dp, label = "393x852")
    }
}
