package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val TextitDarkColorScheme = darkColorScheme(
    primary = CyberBlue,
    onPrimary = MatteBlack,
    primaryContainer = CyberBlueContainer,
    onPrimaryContainer = IceBlueText,
    secondary = StreakFire,
    onSecondary = MatteBlack,
    secondaryContainer = StreakFireContainer,
    onSecondaryContainer = InkPrimary,
    tertiary = SnapPurple,
    onTertiary = MatteBlack,
    background = MatteBlack,
    onBackground = InkPrimary,
    surface = CharcoalSurface,
    onSurface = InkPrimary,
    surfaceVariant = ElevatedCard,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = MatteBlack,
    surfaceContainerLow = DeepObsidian,
    surfaceContainer = CharcoalSurface,
    surfaceContainerHigh = ElevatedCard,
    surfaceContainerHighest = ColorTokenHighest,
    outline = SubtleBorder,
    outlineVariant = SoftBorder,
    error = SnapCrimson,
    onError = InkPrimary,
    errorContainer = SnapCrimsonContainer,
    onErrorContainer = InkPrimary
)

private val ColorTokenHighest get() = androidx.compose.ui.graphics.Color(0xFF23232B)

val TextitShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TextitTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TextitDarkColorScheme,
        typography = TextitTypography,
        shapes = TextitShapes,
        content = content
    )
}
