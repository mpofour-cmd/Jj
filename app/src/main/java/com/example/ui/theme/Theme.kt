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
    primary = KiranaEmerald,
    onPrimary = Color.White,
    primaryContainer = KiranaEmeraldLight,
    onPrimaryContainer = KiranaEmeraldDark,
    secondary = KiranaOrange,
    onSecondary = Color.White,
    secondaryContainer = KiranaOrangeLight,
    onSecondaryContainer = KiranaOrangeDark,
    tertiary = KiranaGold,
    onTertiary = KiranaInk,
    background = KiranaMintSurface,
    onBackground = KiranaInk,
    surface = KiranaCreamWhite,
    onSurface = KiranaInk,
    surfaceVariant = KiranaEmeraldLight,
    onSurfaceVariant = KiranaMutedInk,
    outline = KiranaOutline,
    error = KiranaError,
    onError = Color.White,
    errorContainer = KiranaErrorContainer,
    onErrorContainer = KiranaError
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkEmerald,
    onPrimary = KiranaInk,
    primaryContainer = KiranaEmeraldDark,
    onPrimaryContainer = KiranaEmeraldLight,
    secondary = KiranaOrange,
    onSecondary = Color.White,
    secondaryContainer = KiranaOrangeDark,
    onSecondaryContainer = KiranaOrangeLight,
    background = DarkSurface,
    onBackground = DarkOnSurface,
    surface = DarkSurfaceContainer,
    onSurface = DarkOnSurface,
    surfaceVariant = Color(0xFF1F3025),
    onSurfaceVariant = Color(0xFFAFC4B4),
    outline = Color(0xFF2F4536),
    error = Color(0xFFEF5350),
    onError = KiranaInk
)

val ApnaKiranaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun ApnaKiranaTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme && isSystemInDarkTheme()) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = ApnaKiranaTypography,
        shapes = ApnaKiranaShapes,
        content = content
    )
}
