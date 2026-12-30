package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FreeCloudColorScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = TextPrimary,
    primaryContainer = ColorTokens.VioletContainer,
    onPrimaryContainer = BrightViolet,
    secondary = NeonCyan,
    onSecondary = ObsidianBg,
    secondaryContainer = ColorTokens.CyanContainer,
    onSecondaryContainer = NeonCyan,
    tertiary = EmeraldAccent,
    onTertiary = ObsidianBg,
    tertiaryContainer = ColorTokens.EmeraldContainer,
    onTertiaryContainer = EmeraldAccent,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = CosmicCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = CosmicCard,
    surfaceContainerHigh = CosmicCardElevated,
    surfaceContainerHighest = CosmicCardVariant,
    outline = CosmicBorder,
    outlineVariant = CosmicBorderBright,
    error = ErrorRed,
    onError = TextPrimary
)

object ColorTokens {
    val VioletContainer = androidx.compose.ui.graphics.Color(0xFF2B1B5E)
    val CyanContainer = androidx.compose.ui.graphics.Color(0xFF0E3247)
    val EmeraldContainer = androidx.compose.ui.graphics.Color(0xFF0D382B)
}

val FreeCloudShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun FreeCloudTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FreeCloudColorScheme,
        typography = Typography,
        shapes = FreeCloudShapes,
        content = content
    )
}
