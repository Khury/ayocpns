package com.cpns.pematangantiu.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CorrectGreen = Color(0xFF2E7D32)
val WrongRed = Color(0xFFC62828)
val WarnAmber = Color(0xFFB26A00)

private val Light = lightColorScheme(
    primary = Color(0xFF1F4E8C),
    secondary = Color(0xFF3D6FB6),
    tertiary = Color(0xFFB26A00),
)
private val Dark = darkColorScheme(
    primary = Color(0xFF9CC2FF),
    secondary = Color(0xFFB4CCF0),
    tertiary = Color(0xFFFFC94A),
)

@Composable
fun PematanganTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}
