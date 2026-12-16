package com.cpns.pematangantiu.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val CorrectGreen = Color(0xFF2E7D32)
val WrongRed = Color(0xFFC62828)
val WarnAmber = Color(0xFFB26A00)

/** Warna status yang disesuaikan dengan mode terang/malam. */
data class StatusColors(
    val answered: Color,
    val onAnswered: Color,
    val unanswered: Color,
    val onUnanswered: Color,
    val current: Color,
)

private val LightStatus = StatusColors(
    answered = Color(0xFF2E7D32), onAnswered = Color.White,
    unanswered = Color(0xFFE0E0E0), onUnanswered = Color(0xFF424242),
    current = Color(0xFF1F4E8C),
)
private val DarkStatus = StatusColors(
    answered = Color(0xFF66BB6A), onAnswered = Color(0xFF0B2E0F),
    unanswered = Color(0xFF3A3A3A), onUnanswered = Color(0xFFE0E0E0),
    current = Color(0xFF9CC2FF),
)

val LocalStatusColors = staticCompositionLocalOf { LightStatus }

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
fun PematanganTheme(mode: ThemeMode, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    CompositionLocalProvider(LocalStatusColors provides if (dark) DarkStatus else LightStatus) {
        MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
    }
}
