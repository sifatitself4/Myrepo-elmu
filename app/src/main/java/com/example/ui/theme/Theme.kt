package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val RomanticDarkColorScheme = darkColorScheme(
    primary = BlushRose,
    onPrimary = VelvetPlumDark,
    primaryContainer = RoseCrimsonDeep,
    onPrimaryContainer = BlushRoseSoft,
    secondary = LavenderMist,
    onSecondary = VelvetPlumDark,
    secondaryContainer = LavenderDeep,
    onSecondaryContainer = PearlWhite,
    tertiary = ChampagneGold,
    onTertiary = VelvetPlumDark,
    background = VelvetPlumDark,
    onBackground = PearlWhite,
    surface = VelvetPlumSurface,
    onSurface = PearlWhite,
    surfaceVariant = VelvetPlumElevated,
    onSurfaceVariant = MutedRoseText,
    outline = Color(0x66FFB3C9),
    outlineVariant = Color(0x33C4B5FD),
    error = Color(0xFFFF6B8B),
    onError = VelvetPlumDark
)

private val RomanticLightColorScheme = lightColorScheme(
    primary = RosePrimaryLight,
    onPrimary = Color.White,
    primaryContainer = BlushSurfaceLight,
    onPrimaryContainer = RoseCrimsonDeep,
    secondary = LavenderSecondaryLight,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFEDE9FE),
    onSecondaryContainer = Color(0xFF3B0764),
    tertiary = Color(0xFFB45309),
    onTertiary = Color.White,
    background = BlushCanvasLight,
    onBackground = PlumOnLight,
    surface = Color.White,
    onSurface = PlumOnLight,
    surfaceVariant = BlushSurfaceLight,
    onSurfaceVariant = Color(0xFF5D3766),
    outline = Color(0x66BE185D),
    outlineVariant = Color(0x337C3AED)
)

val NourinverseShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun NourinverseTheme(
    useDarkCosmicPalette: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (useDarkCosmicPalette) {
        RomanticDarkColorScheme
    } else {
        RomanticLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NourinverseTypography,
        shapes = NourinverseShapes,
        content = content
    )
}
