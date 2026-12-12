package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DriveBeeDarkColorScheme = darkColorScheme(
    primary = ElectricRoyalBlue,
    onPrimary = PlatinumWhite,
    primaryContainer = SkySapphireTint,
    onPrimaryContainer = PlatinumWhite,
    secondary = BrushedSilver,
    onSecondary = MidnightObsidian,
    secondaryContainer = CardSlateBlue,
    onSecondaryContainer = BrushedSilver,
    tertiary = IceCobalt,
    onTertiary = MidnightObsidian,
    background = MidnightObsidian,
    onBackground = PlatinumWhite,
    surface = DeepRoyalNavy,
    onSurface = PlatinumWhite,
    surfaceVariant = ElevatedSapphire,
    onSurfaceVariant = MutedSilver,
    surfaceContainerLowest = MidnightObsidian,
    surfaceContainerLow = DeepRoyalNavy,
    surfaceContainer = ElevatedSapphire,
    surfaceContainerHigh = CardSlateBlue,
    surfaceContainerHighest = ColorTokens.HighlightSurface,
    outline = ChromeBorder,
    outlineVariant = ColorTokens.SubtleDivider,
    error = CrimsonError,
    onError = PlatinumWhite,
    errorContainer = CrimsonSurface,
    onErrorContainer = PlatinumWhite
)

private object ColorTokens {
    val HighlightSurface = androidx.compose.ui.graphics.Color(0xFF1B3664)
    val SubtleDivider = androidx.compose.ui.graphics.Color(0xFF1D3357)
}

val DriveBeeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DriveBeeTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DriveBeeDarkColorScheme,
        typography = DriveBeeTypography,
        shapes = DriveBeeShapes,
        content = content
    )
}
