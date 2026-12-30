package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorAlphaOutline = CardBorder.copy(alpha = 0.55f)

private val StadiumDarkColorScheme = darkColorScheme(
    primary = TrophyGold,
    onPrimary = StadiumMidnight,
    primaryContainer = TrophyGoldContainer,
    onPrimaryContainer = TrophyGold,
    secondary = FloodlightCyan,
    onSecondary = StadiumMidnight,
    secondaryContainer = FloodlightCyanContainer,
    onSecondaryContainer = FloodlightCyan,
    tertiary = TurfEmerald,
    onTertiary = StadiumMidnight,
    tertiaryContainer = TurfEmeraldDeep,
    onTertiaryContainer = TurfEmerald,
    background = StadiumMidnight,
    onBackground = FloodlightWhite,
    surface = PitchSlate,
    onSurface = FloodlightWhite,
    surfaceVariant = CardSurface,
    onSurfaceVariant = BroadcastSilver,
    surfaceContainerLowest = StadiumMidnight,
    surfaceContainerLow = PitchSlate,
    surfaceContainer = CardSurface,
    surfaceContainerHigh = CardSurfaceHigh,
    surfaceContainerHighest = CardBorder,
    outline = CardBorder,
    outlineVariant = ColorAlphaOutline,
    error = BoundaryCrimson,
    onError = FloodlightWhite,
    errorContainer = BoundaryCrimsonContainer,
    onErrorContainer = BoundaryCrimson
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun CricketChampionsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StadiumDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    content: @Composable () -> Unit
) {
    CricketChampionsTheme(content = content)
}
