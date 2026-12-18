package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StudyOSDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = TextOnLight,
    primaryContainer = MidnightElevated,
    onPrimaryContainer = TextPrimary,
    secondary = ElectricViolet,
    onSecondary = TextPrimary,
    secondaryContainer = ColorTokens.VioletGlassContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = LimeAccent,
    onTertiary = TextOnLight,
    tertiaryContainer = GreenGlassSurface,
    onTertiaryContainer = LimeBright,
    background = MidnightBg,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = MidnightElevated,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = GlassBorderSubtle,
    error = ErrorCoral,
    onError = TextOnLight,
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorCoral
)

private object ColorTokens {
    val VioletGlassContainer = androidx.compose.ui.graphics.Color(0xFF281F54)
}

val StudyOSShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun StudyOSTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = StudyOSDarkColorScheme,
        typography = StudyOSTypography,
        shapes = StudyOSShapes,
        content = content
    )
}
