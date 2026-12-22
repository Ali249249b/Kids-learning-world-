package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.test.core.app.ApplicationProvider
import com.example.audio.KidsSoundEngine
import com.example.audio.KidsVoiceManager
import com.example.data.local.KidsDatabase
import com.example.data.local.KidsRepository
import com.example.data.model.AppLanguage
import com.example.ui.screens.CharacterSelectionScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.KidsLearningWorldTheme
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Landscape fit checks at a short phone height (360dp), with the same 26dp
 * bottom strip MainActivity reserves for the version badge.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w800dp-h360dp-mdpi")
class LandscapeOnboardingFitTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun createViewModel(context: Context): KidsViewModel {
        val db = KidsDatabase.getInstance(context)
        val repository = KidsRepository(context, db.kidsDao())
        val soundEngine = KidsSoundEngine()
        val voiceManager = KidsVoiceManager(context, soundEngine)
        return KidsViewModel(repository, soundEngine, voiceManager)
    }

    @Test
    fun `welcome start button fits above version badge strip`() {
        composeRule.setContent {
            KidsLearningWorldTheme(language = AppLanguage.BILINGUAL, lowGraphicsMode = false) {
                Box(modifier = Modifier.size(width = 800.dp, height = 360.dp).padding(bottom = 26.dp)) {
                    WelcomeScreen(state = KidsUiState(), onStart = {}, onOpenParent = {})
                }
            }
        }
        composeRule.waitForIdle()
        val bounds = composeRule.onNodeWithTag("start_adventure_button", useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertTrue("Start button bottom (${bounds.bottom}) must fit above badge strip", bounds.bottom <= 334.dp)
    }

    @Test
    fun `language descriptions and continue button fit in landscape`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val viewModel = createViewModel(context)
        composeRule.setContent {
            KidsLearningWorldTheme(language = AppLanguage.BILINGUAL, lowGraphicsMode = false) {
                Box(modifier = Modifier.size(width = 800.dp, height = 360.dp).padding(bottom = 26.dp)) {
                    LanguageSelectionScreen(
                        state = KidsUiState(urduVoiceReady = true),
                        viewModel = viewModel,
                        onBack = {},
                        onContinue = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        listOf(
            "اردو اور انگریزی دونوں زبانوں میں سیکھیں",
            "پورا گیم اردو نستعلیق میں",
            "Learn in English with gentle phonics"
        ).forEach { text ->
            val bounds = composeRule.onNodeWithText(text, useUnmergedTree = true)
                .getUnclippedBoundsInRoot()
            assertTrue("$text bottom (${bounds.bottom}) must fit above badge strip", bounds.bottom <= 334.dp)
            if (text.any { it in '\u0600'..'\u06FF' }) {
                assertTrue("$text height (${bounds.height}) must give Nastaliq room", bounds.height >= 24.dp)
            }
        }

        val button = composeRule.onNodeWithTag("lang_continue_button", useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertTrue("Continue button bottom (${button.bottom}) must fit above badge strip", button.bottom <= 334.dp)
    }

    @Test
    fun `teacher cards stay short and play button is visible in landscape`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val viewModel = createViewModel(context)
        composeRule.setContent {
            KidsLearningWorldTheme(language = AppLanguage.BILINGUAL, lowGraphicsMode = false) {
                Box(modifier = Modifier.size(width = 800.dp, height = 360.dp).padding(bottom = 26.dp)) {
                    CharacterSelectionScreen(
                        state = KidsUiState(),
                        viewModel = viewModel,
                        onBack = {},
                        onDone = {}
                    )
                }
            }
        }
        composeRule.waitForIdle()

        val button = composeRule.onNodeWithTag("character_done_button", useUnmergedTree = true)
            .getUnclippedBoundsInRoot()
        assertTrue("Play button bottom (${button.bottom}) must fit above badge strip", button.bottom <= 334.dp)
        assertTrue("Play button top (${button.top}) must be on screen", button.top >= 0.dp)
    }
}
