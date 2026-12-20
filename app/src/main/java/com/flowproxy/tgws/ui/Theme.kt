package com.flowproxy.tgws.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Ocean = Color(0xFF0B6E99)
private val OceanBright = Color(0xFF4FC3F7)
private val Lime = Color(0xFFB8F24B)
private val Ink = Color(0xFF071A24)

private val LightColors = lightColorScheme(
    primary = Ocean,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5EEFF),
    onPrimaryContainer = Ink,
    secondary = Color(0xFF2E7D5B),
    secondaryContainer = Color(0xFFDFF5E7),
    tertiary = Color(0xFF7B5CD6),
    background = Color(0xFFF2F8FA),
    surface = Color.White,
    surfaceVariant = Color(0xFFE4EEF2),
    onSurface = Ink,
    onSurfaceVariant = Color(0xFF4A6570),
    outline = Color(0xFFB8CBD3)
)

private val DarkColors = darkColorScheme(
    primary = OceanBright,
    onPrimary = Ink,
    primaryContainer = Color(0xFF154B63),
    onPrimaryContainer = Color(0xFFD5EEFF),
    secondary = Lime,
    secondaryContainer = Color(0xFF1D3D31),
    tertiary = Color(0xFFB7A6FF),
    background = Color(0xFF06131B),
    surface = Color(0xFF0C2230),
    surfaceVariant = Color(0xFF153244),
    onSurface = Color(0xFFE7F4F8),
    onSurfaceVariant = Color(0xFF9DB8C3),
    outline = Color(0xFF36576A)
)

@Composable
fun FlowTheme(
    theme: String,
    content: @Composable () -> Unit
) {
    val dark = when (theme) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content
    )
}
