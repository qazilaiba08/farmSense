package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = FieldGreen,
    onPrimary = Color.White,
    primaryContainer = SageContainer,
    onPrimaryContainer = OnSageContainer,
    secondary = HarvestAmber,
    onSecondary = Color.White,
    secondaryContainer = WheatContainer,
    onSecondaryContainer = OnWheatContainer,
    tertiary = RiverTeal,
    onTertiary = Color.White,
    tertiaryContainer = RiverContainer,
    onTertiaryContainer = OnRiverContainer,
    error = TerracottaAlert,
    onError = Color.White,
    errorContainer = ClayContainer,
    onErrorContainer = OnClayContainer,
    background = ParchmentBg,
    onBackground = InkDark,
    surface = WarmSurface,
    onSurface = InkDark,
    surfaceVariant = SoftStoneSurface,
    onSurfaceVariant = InkMuted,
    outline = SoilOutline,
    outlineVariant = SoilOutlineSubtle,
)

private val DarkColorScheme = darkColorScheme(
    primary = FieldGreenLight,
    onPrimary = Color(0xFF062916),
    primaryContainer = Color(0xFF1A4A2E),
    onPrimaryContainer = Color(0xFFC5ECD3),
    secondary = HarvestAmberLight,
    onSecondary = Color(0xFF3E2200),
    secondaryContainer = Color(0xFF563408),
    onSecondaryContainer = Color(0xFFFFE2BE),
    tertiary = Color(0xFF7CD1BF),
    onTertiary = Color(0xFF00382E),
    tertiaryContainer = Color(0xFF0E4F44),
    onTertiaryContainer = Color(0xFFC4F1E8),
    error = TerracottaLight,
    onError = Color(0xFF530F05),
    errorContainer = Color(0xFF751F12),
    onErrorContainer = Color(0xFFFFDBD3),
    background = LoamBg,
    onBackground = DarkTextPrimary,
    surface = LoamSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = LoamSurfaceHigh,
    onSurfaceVariant = DarkTextMuted,
    outline = LoamOutline,
    outlineVariant = Color(0xFF28322B),
)

private val FarmSenseShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun FarmSenseTheme(
    isUrdu: Boolean = false,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = buildFarmSenseTypography(isUrdu = isUrdu),
        shapes = FarmSenseShapes,
        content = content,
    )
}
