package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage

private val KidsLightColorScheme = lightColorScheme(
    primary = SkyBlue,
    onPrimary = CardWhite,
    primaryContainer = SkyBlueSoft,
    onPrimaryContainer = SkyBlueDark,
    secondary = SunGold,
    onSecondary = InkDark,
    secondaryContainer = SunGoldSoft,
    onSecondaryContainer = SunGoldDark,
    tertiary = MeadowGreen,
    onTertiary = CardWhite,
    tertiaryContainer = MeadowGreenSoft,
    onTertiaryContainer = MeadowGreenDark,
    background = SkyCream,
    onBackground = InkDark,
    surface = CardWhite,
    onSurface = InkDark,
    surfaceVariant = SkyCreamAlt,
    onSurfaceVariant = InkSoft,
    outline = OutlineSoft,
    error = BerryCoral,
    onError = CardWhite,
    errorContainer = BerryCoralSoft,
    onErrorContainer = BerryCoralDark
)

val KidsShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

val LocalAppLanguage = compositionLocalOf { AppLanguage.BILINGUAL }
val LocalLowGraphics = compositionLocalOf { false }

@Composable
fun KidsLearningWorldTheme(
    language: AppLanguage = AppLanguage.BILINGUAL,
    lowGraphicsMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val direction = if (language == AppLanguage.URDU) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalLowGraphics provides lowGraphicsMode,
        LocalLayoutDirection provides direction
    ) {
        MaterialTheme(
            colorScheme = KidsLightColorScheme,
            typography = AppTypography,
            shapes = KidsShapes,
            content = content
        )
    }
}
