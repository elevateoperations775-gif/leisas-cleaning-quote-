package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SoloCleanDarkColorScheme = darkColorScheme(
    primary = ElectricAqua,
    onPrimary = OnAquaDark,
    primaryContainer = AquaContainer,
    onPrimaryContainer = ElectricAqua,
    secondary = VividCobalt,
    onSecondary = IceWhiteText,
    secondaryContainer = CobaltContainer,
    onSecondaryContainer = IceWhiteText,
    tertiary = CreditMint,
    onTertiary = OnAquaDark,
    tertiaryContainer = CreditMintContainer,
    onTertiaryContainer = CreditMint,
    background = ObsidianBackground,
    onBackground = IceWhiteText,
    surface = SlateCardSurface,
    onSurface = IceWhiteText,
    surfaceVariant = DeepFieldSurface,
    onSurfaceVariant = SteelMutedText,
    surfaceContainerLowest = ObsidianBackground,
    surfaceContainerLow = DeepFieldSurface,
    surfaceContainer = SlateCardSurface,
    surfaceContainerHigh = ElevatedSlateSurface,
    surfaceContainerHighest = QuoteDockStart,
    outline = SlateBorderStrong,
    outlineVariant = SlateBorder
)

val AppShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun SoloCleanQuoteTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SoloCleanDarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
