package com.example

import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.KidsSoundEngine
import com.example.audio.KidsVoiceManager
import com.example.data.local.KidsDatabase
import com.example.data.local.KidsRepository
import com.example.data.model.ScreenRoute
import com.example.ui.components.CelebrationOverlay
import com.example.ui.screens.AnimalsBirdsScreen
import com.example.ui.screens.BrainPuzzlesScreen
import com.example.ui.screens.CategoriesHubScreen
import com.example.ui.screens.CharacterSelectionScreen
import com.example.ui.screens.ColorsShapesScreen
import com.example.ui.screens.DrawingColoringScreen
import com.example.ui.screens.EnglishAlphabetScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.IslamicLearningScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.MemoryGamesScreen
import com.example.ui.screens.NumbersMathScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.ParentGateDialog
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.RewardsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.UrduAlphabetScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.CardWhite
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.KidsLearningWorldTheme
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyBlueSoft
import com.example.ui.viewmodel.KidsViewModel

class MainActivity : ComponentActivity() {

    private lateinit var soundEngine: KidsSoundEngine
    private lateinit var voiceManager: KidsVoiceManager
    private lateinit var viewModel: KidsViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = KidsDatabase.getInstance(applicationContext)
        val repository = KidsRepository(applicationContext, db.kidsDao())
        soundEngine = KidsSoundEngine().also { it.appContext = applicationContext }
        voiceManager = KidsVoiceManager(applicationContext, soundEngine)
        viewModel = ViewModelProvider(
            this,
            KidsViewModel.Factory(repository, soundEngine, voiceManager)
        )[KidsViewModel::class.java]

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            KidsLearningWorldTheme(
                language = state.language,
                lowGraphicsMode = state.settings.lowGraphicsMode
            ) {
                KidsLearningWorldApp(
                    state = state,
                    viewModel = viewModel
                )
            }
        }
    }

    override fun onPause() {
        super.onPause()
        viewModel.onAppPause()
    }

    override fun onResume() {
        super.onResume()
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        viewModel.onAppResume()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isFinishing) {
            voiceManager.release()
            soundEngine.release()
        }
    }
}

private data class HubTab(
    val route: ScreenRoute,
    val labelRes: Int,
    val icon: ImageVector,
    val tag: String
)

@Composable
private fun KidsLearningWorldApp(
    state: com.example.ui.viewmodel.KidsUiState,
    viewModel: KidsViewModel
) {
    val hubTabs = listOf(
        HubTab(ScreenRoute.Home, R.string.nav_home, Icons.Rounded.Home, "nav_home"),
        HubTab(ScreenRoute.Categories, R.string.nav_worlds, Icons.Rounded.AutoAwesome, "nav_worlds"),
        HubTab(ScreenRoute.Rewards, R.string.nav_rewards, Icons.Rounded.EmojiEvents, "nav_rewards"),
        HubTab(ScreenRoute.Progress, R.string.nav_progress, Icons.Rounded.TrendingUp, "nav_progress")
    )

    val showBottomBar = state.currentRoute in hubTabs.map { it.route }

    BackHandler(enabled = state.currentRoute != ScreenRoute.Home && state.currentRoute != ScreenRoute.Splash) {
        viewModel.navigateBack()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
      Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
      ) {
        if (showBottomBar) {
            // Landscape: side rail instead of bottom bar, so screens keep full height
            NavigationRail(containerColor = CardWhite) {
                hubTabs.forEach { tab ->
                    val selected = state.currentRoute == tab.route
                    NavigationRailItem(
                        selected = selected,
                        onClick = { viewModel.switchTab(tab.route) },
                        icon = { Icon(tab.icon, contentDescription = stringResource(tab.labelRes)) },
                        label = {
                            Text(
                                stringResource(tab.labelRes),
                                fontFamily = FredokaFontFamily,
                                maxLines = 1
                            )
                        },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = SkyBlue,
                            selectedTextColor = SkyBlue,
                            indicatorColor = SkyBlueSoft
                        ),
                        modifier = Modifier.testTag(tab.tag)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize()
        ) {
          // Reserve a small bottom strip for the version badge so it never
          // covers screen text or buttons (it covered "Safe for kids" before).
          Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 26.dp)
          ) {
            when (state.currentRoute) {
                ScreenRoute.Splash -> SplashScreen(onFinished = { viewModel.onSplashFinished() })
                ScreenRoute.Welcome -> WelcomeScreen(
                    state = state,
                    onStart = { viewModel.navigateTo(ScreenRoute.LanguageSelect) },
                    onOpenParent = { viewModel.navigateTo(ScreenRoute.ParentDashboard) }
                )
                ScreenRoute.LanguageSelect -> LanguageSelectionScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() },
                    onContinue = { viewModel.navigateTo(ScreenRoute.CharacterSelect) }
                )
                ScreenRoute.CharacterSelect -> CharacterSelectionScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() },
                    onDone = { viewModel.completeOnboarding() }
                )
                ScreenRoute.Home -> HomeDashboardScreen(
                    state = state,
                    viewModel = viewModel,
                    onNavigate = { viewModel.navigateTo(it) }
                )
                ScreenRoute.Categories -> CategoriesHubScreen(
                    state = state,
                    onNavigate = { viewModel.navigateTo(it) }
                )
                ScreenRoute.UrduAlphabet -> UrduAlphabetScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() }
                )
                ScreenRoute.EnglishAlphabet -> EnglishAlphabetScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() }
                )
                ScreenRoute.NumbersMath -> NumbersMathScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() }
                )
                ScreenRoute.ColorsShapes -> ColorsShapesScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() }
                )
                ScreenRoute.AnimalsBirds -> AnimalsBirdsScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() }
                )
                ScreenRoute.IslamicLearning -> IslamicLearningScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() }
                )
                ScreenRoute.MemoryGames -> MemoryGamesScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() }
                )
                ScreenRoute.BrainPuzzles -> BrainPuzzlesScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() }
                )
                ScreenRoute.DrawingColoring -> DrawingColoringScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() }
                )
                ScreenRoute.Rewards -> RewardsScreen(state = state, viewModel = viewModel)
                ScreenRoute.Progress -> ProgressScreen(state = state)
                ScreenRoute.ParentDashboard -> ParentDashboardScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() }
                )
                ScreenRoute.Settings -> SettingsScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() },
                    onOpenParent = { viewModel.navigateTo(ScreenRoute.ParentDashboard) }
                )
            }
          }

            CelebrationOverlay(
                visible = state.celebration.visible,
                messageEn = state.celebration.messageEn,
                messageUr = state.celebration.messageUr,
                starsEarned = state.celebration.starsEarned,
                character = state.selectedCharacter,
                onDismiss = { viewModel.dismissCelebration() }
            )

            if (state.showParentGate) {
                ParentGateDialog(
                    onSuccess = { viewModel.onParentGatePassed() },
                    onDismiss = { viewModel.dismissParentGate() }
                )
            }

            // Version badge so Ali can confirm the new landscape build in one glance
            androidx.compose.material3.Surface(
                shape = RoundedCornerShape(12.dp),
                color = CardWhite.copy(alpha = 0.85f),
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.BottomEnd)
                    .padding(end = 6.dp, bottom = 3.dp)
            ) {
                Text(
                    text = "نیا ورژن v" + BuildConfig.VERSION_NAME + " • Landscape",
                    fontFamily = FredokaFontFamily,
                    fontSize = 10.sp,
                    lineHeight = 18.sp,
                    color = SkyBlue,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
      }
    }
}
