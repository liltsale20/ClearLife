package com.example.clearlife.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PurplePrimary,
    onPrimary = Color.White,
    secondary = BlueSecondary,
    background = DarkAppBg,
    surface = DarkCardBg,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkToolbarBtn,
    outlineVariant = DarkToolbarBtn,
    primaryContainer = DarkMotivationBg,
    secondaryContainer = DarkBenefitBlue,
    tertiaryContainer = DarkGreenContainer,
    onTertiaryContainer = DarkGreenOnContainer,
    tertiary = DarkGreenDark
)

private val LightColorScheme = lightColorScheme(
    primary = PurplePrimary,
    onPrimary = Color.White,
    secondary = BlueSecondary,
    background = LightAppBg,
    surface = LightCardBg,
    onBackground = LightTextPrimary,
    onSurface = LightTextPrimary,
    onSurfaceVariant = LightTextSecondary,
    outline = LightToolbarBtn,
    outlineVariant = LightToolbarBtn,
    primaryContainer = LightMotivationBg,
    secondaryContainer = LightBenefitBlue,
    tertiaryContainer = LightGreenContainer,
    onTertiaryContainer = LightGreenOnContainer,
    tertiary = LightGreenDark
)

@Composable
fun ClearLifeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
