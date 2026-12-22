package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CalgaryColorScheme = darkColorScheme(
    primary = StampedeRed,
    onPrimary = ChalkWhite,
    primaryContainer = StampedeRedDark,
    onPrimaryContainer = ChalkWhite,
    secondary = ChinookGold,
    onSecondary = AsphaltBlack,
    secondaryContainer = ChinookGoldDark,
    onSecondaryContainer = ChinookGold,
    tertiary = BowCyan,
    onTertiary = AsphaltBlack,
    background = AsphaltBlack,
    onBackground = ChalkWhite,
    surface = AsphaltPanel,
    onSurface = ChalkWhite,
    surfaceVariant = AsphaltElevated,
    onSurfaceVariant = SteelGrey,
    outline = AsphaltBorder,
    error = StampedeRed,
    onError = ChalkWhite,
)

private val CalgaryShapes = Shapes(
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp),
)

@Composable
fun CalgaryGtaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CalgaryColorScheme,
        typography = AppTypography,
        shapes = CalgaryShapes,
        content = content,
    )
}
