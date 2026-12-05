package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = LabNavyDeep,
    primaryContainer = ElectricCyanContainer,
    onPrimaryContainer = ElectricCyan,
    secondary = SolderAmber,
    onSecondary = LabNavyDeep,
    secondaryContainer = SolderAmberContainer,
    onSecondaryContainer = SolderAmber,
    tertiary = EmeraldPass,
    onTertiary = LabNavyDeep,
    tertiaryContainer = EmeraldPassContainer,
    onTertiaryContainer = EmeraldPass,
    error = CrimsonShort,
    onError = Color.White,
    errorContainer = CrimsonShortContainer,
    onErrorContainer = CrimsonShort,
    background = LabNavyDeep,
    onBackground = SlateTextPrimary,
    surface = LabNavySurface,
    onSurface = SlateTextPrimary,
    surfaceVariant = LabNavyContainer,
    onSurfaceVariant = SlateTextSecondary,
    surfaceContainerLow = LabNavySurface,
    surfaceContainer = LabNavyContainer,
    surfaceContainerHigh = LabNavyHigh,
    outline = SlateOutline,
    outlineVariant = Color(0xFF1F2D45),
)

private val LightColorScheme = lightColorScheme(
    primary = LightCyanPrimary,
    onPrimary = Color.White,
    primaryContainer = LightCyanContainer,
    onPrimaryContainer = Color(0xFF001F27),
    secondary = LightAmberSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightAmberContainer,
    onSecondaryContainer = Color(0xFF2B1900),
    tertiary = Color(0xFF006D37),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFAAF5C0),
    onTertiaryContainer = Color(0xFF00210D),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightContainer,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightContainer,
    surfaceContainerHigh = Color(0xFFDDE6F4),
    outline = LightOutline,
    outlineVariant = Color(0xFFE2E8F0),
)

val ServisLabShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ServisLabTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ServisLabTypography,
        shapes = ServisLabShapes,
        content = content,
    )
}
