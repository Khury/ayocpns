package com.cpns.pematangantiu.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.cpns.pematangantiu.ui.theme.LocalThemeController
import com.cpns.pematangantiu.ui.theme.ThemeMode

private fun ThemeMode.icon() = when (this) {
    ThemeMode.SYSTEM -> Icons.Default.BrightnessAuto
    ThemeMode.LIGHT -> Icons.Default.LightMode
    ThemeMode.DARK -> Icons.Default.DarkMode
}

/** Tombol di top bar untuk memilih mode terang, malam, atau ikuti sistem. */
@Composable
fun ThemeMenuButton() {
    val controller = LocalThemeController.current
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) { Icon(controller.mode.icon(), "Mode tampilan") }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            ThemeMode.entries.forEach { m ->
                DropdownMenuItem(
                    text = { Text(m.label) },
                    leadingIcon = { Icon(m.icon(), null) },
                    trailingIcon = { if (m == controller.mode) Icon(Icons.Default.Check, null) },
                    onClick = { controller.set(m); open = false },
                )
            }
        }
    }
}
