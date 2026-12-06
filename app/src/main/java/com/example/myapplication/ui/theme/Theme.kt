package com.example.myapplication.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PureYellowAccent,
    secondary = PureYellowAccent,
    tertiary = PureYellowAccent,
    background = OledBlack,
    surface = DarkCardSurface,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = YellowText,
    onSurface = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = NavyBlue,
    secondary = VibrantYellow,
    tertiary = DarkGreen,
    background = Color.White,
    surface = SoftBackground,
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = Color.Black,
    onSurface = Color.Black
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
