package com.deutschlock.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val DeutschLockLightColorScheme = lightColorScheme(
    primary = Color(0xFFC23A2A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEAD0C9),
    onPrimaryContainer = Color(0xFF42150F),
    secondary = Color(0xFF5E5B55),
    secondaryContainer = Color(0xFFEAD0C9),
    onSecondaryContainer = Color(0xFF321611),
    onSecondary = Color.White,
    background = Color(0xFFF3EEE3),
    onBackground = Color(0xFF1A1A1A),
    surface = Color(0xFFFBF8F1),
    onSurface = Color(0xFF1A1A1A),
    surfaceVariant = Color(0xFFEEE7D8),
    onSurfaceVariant = Color(0xFF5E5B55),
    outline = Color(0xFFB7B7B7),
    error = Color(0xFFB3261E),
    onError = Color.White,
)

private val DeutschLockDarkColorScheme = darkColorScheme(
    primary = Color(0xFFFF8876),
    onPrimary = Color(0xFF4A1008),
    primaryContainer = Color(0xFF70291F),
    onPrimaryContainer = Color(0xFFFFDAD3),
    secondary = Color(0xFFC9BDB2),
    onSecondary = Color(0xFF332D27),
    background = Color(0xFF1C1A17),
    onBackground = Color(0xFFF3EEE3),
    surface = Color(0xFF25221E),
    onSurface = Color(0xFFF3EEE3),
    surfaceVariant = Color(0xFF37332E),
    onSurfaceVariant = Color(0xFFCEC6BB),
    outline = Color(0xFF81796F),
    error = Color(0xFFFFB4A9),
    onError = Color(0xFF690005),
)

@Composable
fun DeutschLockTheme(dark: Boolean = true, content: @Composable () -> Unit) {
    val status = if (dark) {
        StatusColors(Color(0xFF8AC793), Color(0xFFFFC66E), Color(0xFFFFB4A9))
    } else {
        StatusColors(Color(0xFF426B4C), Color(0xFF8A5413), Color(0xFFB3261E))
    }
    CompositionLocalProvider(LocalStatusColors provides status) {
        MaterialTheme(
            colorScheme = if (dark) DeutschLockDarkColorScheme else DeutschLockLightColorScheme,
            typography = DeutschLockTypography,
            content = content,
        )
    }
}
