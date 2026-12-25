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
import com.example.data.local.AppSettingsEntity
import com.example.data.local.KidsDatabase
import com.example.data.local.KidsRepository
import com.example.data.model.AppLanguage
import com.example.ui.screens.NumbersMathScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.AnimalsBirdsScreen
import com.example.ui.screens.EnglishAlphabetScreen
import com.example.ui.screens.UrduAlphabetScreen
import com.example.ui.theme.KidsLearningWorldTheme
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel
import androidx.compose.runtime.Composable
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w800dp-h360dp-mdpi")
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

    // Landscape phone, minus the 26dp version strip.
    private val width = 800.dp
    private val height = 334.dp

    private fun show(content: @Composable (KidsViewModel) -> Unit) {
        val viewModel = createViewModel(ApplicationProvider.getApplicationContext())
        composeRule.setContent {
            KidsLearningWorldTheme(language = AppLanguage.BILINGUAL, lowGraphicsMode = false) {
                Box(modifier = Modifier.size(width = width, height = height)) { content(viewModel) }
            }
        }
        composeRule.waitForIdle()
    }

    private fun assertFits(vararg tags: String) = tags.forEach { tag ->
        val b = composeRule.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("$tag $b must be on screen", b.top >= 0.dp && b.left >= 0.dp && b.bottom <= height && b.right <= width)
        assertTrue("$tag height ${b.height} must be touchable", b.height >= 32.dp)
    }

    private fun tap(tag: String) {
        composeRule.onNodeWithTag(tag).performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `all urdu letters are visible and open a big popup`() {
        show { UrduAlphabetScreen(state = KidsUiState(settings = AppSettingsEntity(ageGroup = "5-8")),  viewModel = it, onBack = {}) }
        assertFits(*Array(38) { "urdu_letter_$it" })
        tap("urdu_letter_0")
        assertFits("urdu_listen_button", "urdu_slow_button", "mic_practice_button", "popup_close", "popup_prev", "popup_next")
        composeRule.onNodeWithText("انار", useUnmergedTree = true).assertExists()
        tap("popup_next")
        composeRule.onNodeWithText("آم", useUnmergedTree = true).assertExists()
    }

    @Test
    fun `urdu quiz options fit`() {
        show { UrduAlphabetScreen(state = KidsUiState(), viewModel = it, onBack = {}) }
        tap("tab_2")
        assertFits(*Array(4) { "urdu_quiz_option_$it" })
    }

    @Test
    fun `all english letters fit`() {
        show { EnglishAlphabetScreen(state = KidsUiState(settings = AppSettingsEntity(ageGroup = "5-8")),  viewModel = it, onBack = {}) }
        assertFits(*Array(26) { "english_letter_$it" })
        tap("english_letter_0")
        assertFits("english_listen_button", "popup_close")
    }

    @Test
    fun `a page of numbers fits`() {
        show { NumbersMathScreen(state = KidsUiState(settings = AppSettingsEntity(ageGroup = "5-8")),  viewModel = it, onBack = {}) }
        assertFits(*Array(20) { "number_$it" })
        tap("number_19")
        assertFits("number_say_button", "popup_close")
    }

    @Test
    fun `all animals and worlds fit`() {
        show { AnimalsBirdsScreen(state = KidsUiState(), viewModel = it, onBack = {}) }
        assertFits(*Array(16) { "animal_$it" })
    }

    @Test
    fun `home shows every world`() {
        show { HomeDashboardScreen(state = KidsUiState(), viewModel = it, onNavigate = {}) }
        assertFits(*Array(10) { "world_$it" })
    }
}
