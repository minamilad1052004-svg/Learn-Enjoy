package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val KidsLightColorScheme = lightColorScheme(
    primary = PlayfulBlue,
    onPrimary = Color.White,
    primaryContainer = PlayfulBlueContainer,
    onPrimaryContainer = PlayfulBlueDark,
    secondary = MintGreen,
    onSecondary = Color.White,
    secondaryContainer = MintGreenContainer,
    onSecondaryContainer = MintGreenDark,
    tertiary = SunnyGold,
    onTertiary = InkDark,
    tertiaryContainer = SunnyGoldContainer,
    onTertiaryContainer = SunnyGoldDark,
    error = CoralRed,
    onError = Color.White,
    errorContainer = CoralRedContainer,
    onErrorContainer = CoralRedDark,
    background = SkyCream,
    onBackground = InkDark,
    surface = SoftCloud,
    onSurface = InkDark,
    surfaceVariant = WarmPaper,
    onSurfaceVariant = InkMuted,
    outline = BorderSoft,
)

private val KidsShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
)

@Composable
fun ShapeAdventureTheme(
    content: @Composable () -> Unit,
) {
    // Always enforce Arabic RTL layout direction across the entire game
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = KidsLightColorScheme,
            typography = AppTypography,
            shapes = KidsShapes,
            content = content,
        )
    }
}
