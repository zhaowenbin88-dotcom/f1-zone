package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PitwallColorScheme = darkColorScheme(
    primary = RacingRed,
    onPrimary = TextPrimary,
    primaryContainer = RacingRedSoft,
    onPrimaryContainer = TextPrimary,
    secondary = StatusDrsCyan,
    onSecondary = ObsidianBg,
    secondaryContainer = SurfaceElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = ChampionshipGold,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfaceCarbon,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = SurfaceCarbon,
    surfaceContainer = SurfaceElevated,
    surfaceContainerHigh = SurfaceHigh,
    outline = BorderHairline,
    outlineVariant = BorderHairline.copy(alpha = 0.5f),
)

private val PitwallShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun F1PitwallTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = PitwallColorScheme,
        typography = AppTypography,
        shapes = PitwallShapes,
        content = content,
    )
}
