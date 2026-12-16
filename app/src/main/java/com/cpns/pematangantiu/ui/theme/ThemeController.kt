package com.cpns.pematangantiu.ui.theme

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

enum class ThemeMode(val label: String) {
    SYSTEM("Ikuti sistem"),
    LIGHT("Mode terang"),
    DARK("Mode malam"),
}

/** Menyimpan pilihan mode tampilan di perangkat (SharedPreferences). */
class ThemeController(context: Context) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    var mode by mutableStateOf(
        prefs.getString(KEY, null)?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
    )
        private set

    fun set(newMode: ThemeMode) {
        mode = newMode
        prefs.edit().putString(KEY, newMode.name).apply()
    }

    private companion object {
        const val KEY = "theme_mode"
    }
}

val LocalThemeController = staticCompositionLocalOf<ThemeController> { error("ThemeController belum disediakan") }
