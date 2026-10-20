package com.perch.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Palette sampled from the Perch wireframes. */
object PerchColors {
    val Background = Color(0xFFFAF8F4)
    val Surface = Color.White
    val Green = Color(0xFF1B4332)
    val GreenTint = Color(0xFFE6F0EB)
    val Track = Color(0xFFE3EAE6)
    val Ink = Color(0xFF1A1F1C)
    val Muted = Color(0xFF5B6472)
    val Border = Color(0xFFE5E7EB)
    val Orange = Color(0xFFD98B3A)
    val OrangeTint = Color(0xFFFDF0E0)
    val Red = Color(0xFFDC2626)
    val RedTint = Color(0xFFFFF1F1)
    val Slate = Color(0xFFEDF0F4)
}

@Composable
fun PerchTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = PerchColors.Green,
            onPrimary = Color.White,
            background = PerchColors.Background,
            surface = PerchColors.Surface,
            onSurface = PerchColors.Ink,
            error = PerchColors.Red
        ),
        content = content
    )
}
