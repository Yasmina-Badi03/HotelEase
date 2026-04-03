
package com.example.frontend.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color


val HotelEaseBlue = Color(0xFF001C5D)
val HotelEaseGold = Color(0xFFD4AF37)
val HotelEaseTurquoise = Color(0xFF66BB6A)

val HotelEaseLightColors = lightColorScheme(
    primary = HotelEaseBlue,
    onPrimary = Color.White,
    secondary = HotelEaseTurquoise,
    onSecondary = Color.Black,
    background = Color(0xFFF9FAFB),
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    error = Color(0xFFD32F2F),
    onError = Color.White,
    tertiary = HotelEaseGold,
    onTertiary = Color.Black
)

val HotelEaseDarkColors = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color.Black,
    secondary = HotelEaseTurquoise,
    onSecondary = Color.Black,
    background = Color(0xFF0D1117),
    onBackground = Color.White,
    surface = Color(0xFF1E2126),
    onSurface = Color.White,
    error = Color(0xFFEF5350),
    onError = Color.Black,
    tertiary = HotelEaseGold,
    onTertiary = Color.Black
)

@Composable
fun HotelEaseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) HotelEaseDarkColors else HotelEaseLightColors
    MaterialTheme(colorScheme = colors, content = content)
}