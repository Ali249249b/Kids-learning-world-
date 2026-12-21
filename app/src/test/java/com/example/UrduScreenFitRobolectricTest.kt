package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.test.core.app.ApplicationProvider
import com.example.audio.KidsSoundEngine
import com.example.audio.KidsVoiceManager
import com.example.data.local.KidsDatabase
import com.example.data.local.KidsRepository
import com.example.data.model.AppLanguage
import com.example.ui.screens.NumbersMathScreen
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

    @Test
    fun `urdu quiz option tiles have tall unclipped height in portrait`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val viewModel = createViewModel(context)
        val width = 360.dp
        val height = 708.dp

        composeRule.setContent {
            KidsLearningWorldTheme(language = AppLanguage.BILINGUAL, lowGraphicsMode = false) {
                Box(modifier = Modifier.size(width = width, height = height)) {
                    UrduAlphabetScreen(
                        state = KidsUiState(urduVoiceReady = false),
                        viewModel = viewModel,
                        onBack = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Quiz • کھیل").performClick()
        composeRule.waitForIdle()

        (0..3).forEach { i ->
            val bounds = composeRule.onNodeWithTag("urdu_quiz_option_$i", useUnmergedTree = true).getUnclippedBoundsInRoot()
            assertTrue("Option $i height (${bounds.height}) must be >= 68.dp", bounds.height >= 68.dp)
            assertTrue("Option $i bottom (${bounds.bottom}) must fit within $height", bounds.bottom <= height + 1.dp)
        }
    }

    @Test
    fun `numbers 1 to 100 card gives text room without say button overlap`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val viewModel = createViewModel(context)

        composeRule.setContent {
            KidsLearningWorldTheme(language = AppLanguage.BILINGUAL, lowGraphicsMode = false) {
                Box(modifier = Modifier.size(width = 360.dp, height = 708.dp)) {
                    NumbersMathScreen(
                        state = KidsUiState(),
                        viewModel = viewModel,
                        onBack = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        val cardBounds = composeRule.onNodeWithTag("selected_number_card", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val sayBounds = composeRule.onNodeWithTag("number_say_button", useUnmergedTree = true).getUnclippedBoundsInRoot()
        val urduWordBounds = composeRule.onNodeWithText("ایک", useUnmergedTree = true).getUnclippedBoundsInRoot()

        // Word now sits above the Say button in the side column: the two
        // must not overlap in either direction.
        assertTrue(
            "Urdu word ایک ($urduWordBounds) must not overlap Say button ($sayBounds)",
            urduWordBounds.right <= sayBounds.left || urduWordBounds.bottom <= sayBounds.top
        )
        assertTrue(
            "Say button should stay compact on the right (left=${sayBounds.left}, cardLeft=${cardBounds.left})",
            sayBounds.left - cardBounds.left > 140.dp
        )
    }

    @Test
    fun `urdu english numbers heroes fit 800x360 landscape`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val viewModel = createViewModel(context)
        val width = 800.dp
        val height = 360.dp

        // Urdu: big letter + picture card, all audio/nav buttons inside
        composeRule.setContent {
            KidsLearningWorldTheme(language = AppLanguage.BILINGUAL, lowGraphicsMode = false) {
                Box(modifier = Modifier.size(width = width, height = height)) {
                    UrduAlphabetScreen(state = KidsUiState(urduVoiceReady = false), viewModel = viewModel, onBack = {})
                }
            }
        }
        composeRule.waitForIdle()
        listOf("urdu_listen_button", "urdu_slow_button", "urdu_english_audio_button",
               "mic_practice_button", "urdu_repeat_button", "urdu_prev_button", "urdu_next_button")
            .forEach { tag ->
                val b = composeRule.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()
                assertTrue("Urdu landscape: $tag bottom ${b.bottom} <= $height", b.bottom <= height + 1.dp)
                assertTrue("Urdu landscape: $tag right ${b.right} <= $width", b.right <= width + 1.dp)
            }
        // The example word pill over the picture must be visible
        val pill = composeRule.onNodeWithText("انار", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("Urdu landscape: انار pill bottom ${pill.bottom} <= $height", pill.bottom <= height + 1.dp)
    }
}
