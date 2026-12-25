package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.test.core.app.ApplicationProvider
import com.example.audio.KidsSoundEngine
import com.example.audio.KidsVoiceManager
import com.example.data.local.AppSettingsEntity
import com.example.data.local.KidsDatabase
import com.example.data.local.KidsRepository
import com.example.data.model.AppLanguage
import com.example.ui.screens.AnimalsBirdsScreen
import com.example.ui.screens.BrainPuzzlesScreen
import com.example.ui.screens.ColorsShapesScreen
import com.example.ui.screens.DrawingColoringScreen
import com.example.ui.screens.EnglishAlphabetScreen
import com.example.ui.screens.UrduAlphabetScreen
import com.example.ui.screens.MemoryGamesScreen
import com.example.ui.screens.NumbersMathScreen
import com.example.ui.theme.KidsLearningWorldTheme
import com.example.ui.viewmodel.KidsUiState
import com.example.ui.viewmodel.KidsViewModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/** Every game button must be fully visible and big enough on a small landscape phone. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w740dp-h360dp-mdpi")
class GameFitRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val width = 740.dp
    private val height = 310.dp

    private fun show(content: @Composable (KidsViewModel) -> Unit) {
        val context: Context = ApplicationProvider.getApplicationContext()
        val sound = KidsSoundEngine()
        val viewModel = KidsViewModel(
            KidsRepository(context, KidsDatabase.getInstance(context).kidsDao()),
            sound,
            KidsVoiceManager(context, sound)
        )
        composeRule.setContent {
            KidsLearningWorldTheme(language = AppLanguage.BILINGUAL, lowGraphicsMode = false) {
                Box(Modifier.size(width, height)) { content(viewModel) }
            }
        }
        composeRule.waitForIdle()
    }

    private fun assertFits(vararg tags: String) = tags.forEach { tag ->
        val b = composeRule.onNodeWithTag(tag, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("$tag $b must be on screen", b.top >= 0.dp && b.left >= 0.dp && b.bottom <= height && b.right <= width)
        assertTrue("$tag height ${b.height} must be touchable", b.height >= 32.dp)
    }

    private fun assertArrowsFit() = listOf("Move Up", "Move Down", "Move Left", "Move Right").forEach {
        val b = composeRule.onNodeWithContentDescription(it, useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("$it $b must be on screen", b.bottom <= height && b.top >= 0.dp)
    }

    private fun tap(tag: String) {
        composeRule.onNodeWithTag(tag).performClick()
        composeRule.waitForIdle()
    }

    private fun tapText(text: String) {
        composeRule.onNodeWithText(text).performClick()
        composeRule.waitForIdle()
    }

    private fun options(prefix: String) = Array(4) { "${prefix}_$it" }

    @Test
    fun `count and add-sub answers fit`() {
        show { NumbersMathScreen(state = KidsUiState(settings = AppSettingsEntity(ageGroup = "5-8")),  viewModel = it, onBack = {}) }
        tap("tab_1")
        assertFits(*options("count_option"))
        tap("tab_2")
        assertFits(*options("math_option"))
    }

    @Test
    fun `animal sound quiz answers fit`() {
        show { AnimalsBirdsScreen(state = KidsUiState(), viewModel = it, onBack = {}) }
        tap("tab_1")
        assertFits(*options("sound_option"))
    }

    @Test
    fun `brain puzzles fit`() {
        show { BrainPuzzlesScreen(state = KidsUiState(), viewModel = it, onBack = {}) }
        assertArrowsFit()
        tapText("Pattern")
        assertFits(*options("pattern_option"))
        tapText("Jigsaw 3×3")
        assertFits(*Array(9) { "jigsaw_$it" })
        tapText("Differences")
        assertFits(*Array(6) { "diff_1_$it" })
    }

    @Test
    fun `memory games fit`() {
        show { MemoryGamesScreen(state = KidsUiState(), viewModel = it, onBack = {}) }
        assertFits(*Array(12) { "card_$it" })
        tapText("Sequence")
        assertFits(*options("pad"))
    }

    @Test
    fun `english match and quiz fit`() {
        show { EnglishAlphabetScreen(state = KidsUiState(settings = AppSettingsEntity(ageGroup = "5-8")),  viewModel = it, onBack = {}) }
        tap("tab_1")
        assertFits(*options("match_up"), *options("match_low"))
        tap("tab_2")
        assertFits(*options("en_option"))
    }

    @Test
    fun `color quiz fits`() {
        show { ColorsShapesScreen(state = KidsUiState(), viewModel = it, onBack = {}) }
        tap("tab_2")
        assertFits(*options("color_option"))
    }

    @Test
    fun `drawing canvas is large and tools fit`() {
        show { DrawingColoringScreen(state = KidsUiState(), viewModel = it, onBack = {}) }
        assertFits("draw_canvas", "save_drawing_button", "open_gallery_button", *Array(10) { "paint_$it" })
        val canvas = composeRule.onNodeWithTag("draw_canvas", useUnmergedTree = true).getUnclippedBoundsInRoot()
        assertTrue("canvas $canvas is too small", canvas.height >= 160.dp)
    }

    @Test
    fun `urdu writing and quiz fit`() {
        show { UrduAlphabetScreen(state = KidsUiState(settings = AppSettingsEntity(ageGroup = "5-8")),  viewModel = it, onBack = {}) }
        tap("tab_1")
        assertFits("urdu_trace_done")
        tap("tab_2")
        assertFits(*options("urdu_quiz_option"))
    }
}
