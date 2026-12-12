package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MarvelDarkColorScheme = darkColorScheme(
    primary = MarvelCrimson,
    onPrimary = Color.White,
    primaryContainer = MarvelCrimsonContainer,
    onPrimaryContainer = OnMarvelCrimsonContainer,
    secondary = CollectorGold,
    onSecondary = Color(0xFF1A1200),
    secondaryContainer = CollectorGoldContainer,
    onSecondaryContainer = OnCollectorGoldContainer,
    tertiary = ArcReactorCyan,
    onTertiary = Color(0xFF001F2A),
    tertiaryContainer = ArcReactorContainer,
    onTertiaryContainer = OnArcReactorContainer,
    background = ObsidianCanvas,
    onBackground = IvoryText,
    surface = GraphiteSurface,
    onSurface = IvoryText,
    surfaceVariant = GraphiteSurfaceHigh,
    onSurfaceVariant = SlateText,
    surfaceContainerLowest = ObsidianCanvas,
    surfaceContainerLow = Color(0xFF10141D),
    surfaceContainer = GraphiteSurface,
    surfaceContainerHigh = GraphiteSurfaceHigh,
    surfaceContainerHighest = GraphiteSurfaceBright,
    outline = ArchiveOutline,
    outlineVariant = ArchiveOutlineSubtle
)

private val MarvelLightColorScheme = lightColorScheme(
    primary = MarvelCrimsonDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD6),
    onPrimaryContainer = Color(0xFF410002),
    secondary = Color(0xFF8C6200),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE5A3),
    onSecondaryContainer = Color(0xFF2B1D00),
    tertiary = Color(0xFF00658B),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC5E7FF),
    onTertiaryContainer = Color(0xFF001E2D),
    background = ComicPaperCanvas,
    onBackground = ComicInkText,
    surface = ComicCardSurface,
    onSurface = ComicInkText,
    surfaceVariant = ComicSurfaceHigh,
    onSurfaceVariant = ComicInkMuted,
    outline = ComicOutline
)

val MarvelShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MarvelCodexTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MarvelDarkColorScheme else MarvelLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = MarvelShapes,
        content = content
    )
}
