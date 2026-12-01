package com.example.reminder

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val AccentBrush = Brush.linearGradient(listOf(Color(0xFF8B6CFF), Color(0xFF4F8CFF)))

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8B6CFF),
    onPrimary = Color.White,
    background = Color(0xFF0E1015),
    onBackground = Color(0xFFE8EAF0),
    surface = Color(0xFF171A21),
    onSurface = Color(0xFFE8EAF0),
    surfaceVariant = Color(0xFF222632),
    onSurfaceVariant = Color(0xFF9AA0B2)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF6C4DF5),
    onPrimary = Color.White,
    background = Color(0xFFF4F5FA),
    onBackground = Color(0xFF1B1E27),
    surface = Color.White,
    onSurface = Color(0xFF1B1E27),
    surfaceVariant = Color(0xFFE9EBF3),
    onSurfaceVariant = Color(0xFF6B7280)
)

@Composable
fun ReminderTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}
