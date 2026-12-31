package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val OldEraColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = TacticalWhite,
    primaryContainer = CrimsonSurface,
    onPrimaryContainer = CrimsonBright,
    secondary = TacticalWhite,
    onSecondary = ObsidianVoid,
    secondaryContainer = ObsidianCardElevated,
    onSecondaryContainer = SilverText,
    tertiary = GoldLegendary,
    onTertiary = ObsidianVoid,
    background = ObsidianVoid,
    onBackground = TacticalWhite,
    surface = ObsidianSurface,
    onSurface = TacticalWhite,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = MutedSteel,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardElevated,
    surfaceContainerHighest = ColorTokenHighest,
    outline = ObsidianBorder,
    outlineVariant = SubtleSlate,
    error = CrimsonBright,
    onError = TacticalWhite
)

private val ColorTokenHighest get() = androidx.compose.ui.graphics.Color(0xFF252530)

val EsportsShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun FreeFireOldEraTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = OldEraColorScheme,
        typography = EsportsTypography,
        shapes = EsportsShapes,
        content = content
    )
}
