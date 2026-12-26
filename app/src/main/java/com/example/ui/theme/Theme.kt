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

private val CarnoaLightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = OliveSecondary,
    onSecondary = Color.White,
    secondaryContainer = OliveContainer,
    onSecondaryContainer = OnOliveContainer,
    tertiary = TurmericTertiary,
    onTertiary = Color.White,
    tertiaryContainer = TurmericContainer,
    onTertiaryContainer = OnTurmericContainer,
    background = CreamBackground,
    onBackground = EspressoOnSurface,
    surface = WarmSurface,
    onSurface = EspressoOnSurface,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = WarmMutedText,
    outline = WarmOutline,
    outlineVariant = Color(0xFFE7DDD2),
    error = SpiceCrimson,
    onError = Color.White
)

private val CarnoaDarkColorScheme = darkColorScheme(
    primary = TerracottaDark,
    onPrimary = Color(0xFF5D1708),
    primaryContainer = Color(0xFF7B2613),
    onPrimaryContainer = TerracottaContainer,
    secondary = OliveLight,
    onSecondary = Color(0xFF1E3317),
    secondaryContainer = Color(0xFF33472B),
    onSecondaryContainer = OliveContainer,
    tertiary = TurmericLight,
    onTertiary = Color(0xFF442A00),
    tertiaryContainer = Color(0xFF634000),
    onTertiaryContainer = TurmericContainer,
    background = DarkPantryBackground,
    onBackground = DarkPantryOnSurface,
    surface = DarkPantrySurface,
    onSurface = DarkPantryOnSurface,
    surfaceVariant = DarkPantrySurfaceVariant,
    onSurfaceVariant = DarkPantryMuted,
    outline = DarkPantryOutline,
    outlineVariant = Color(0xFF3D302A),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005)
)

val CarnoaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun CarnoaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CarnoaDarkColorScheme else CarnoaLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CarnoaTypography,
        shapes = CarnoaShapes,
        content = content
    )
}
