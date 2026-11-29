package com.deutschlock.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily

val LocalLiquidGlass = staticCompositionLocalOf { false }
val LocalLiquidGlassAmoled = staticCompositionLocalOf { false }
val LocalLiquidGlassFrost = staticCompositionLocalOf { BlockedGlassDefaults.FROST }
val LocalLiquidGlassDistortion = staticCompositionLocalOf { BlockedGlassDefaults.DISTORTION }

private object BlockedGlassDefaults {
    const val FROST = 12
    const val DISTORTION = 68
}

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
fun DeutschLockTheme(
    dark: Boolean = true,
    liquidGlass: Boolean = false,
    amoled: Boolean = false,
    glassFrost: Int = BlockedGlassDefaults.FROST,
    glassDistortion: Int = BlockedGlassDefaults.DISTORTION,
    content: @Composable () -> Unit,
) {
    // Liquid Glass is a dark material treatment; AMOLED only changes its canvas to pure black.
    val effectiveDark = dark || liquidGlass
    val status = if (effectiveDark) {
        StatusColors(Color(0xFF8AC793), Color(0xFFFFC66E), Color(0xFFFFB4A9))
    } else {
        StatusColors(Color(0xFF426B4C), Color(0xFF8A5413), Color(0xFFB3261E))
    }
    val baseScheme = if (effectiveDark) DeutschLockDarkColorScheme else DeutschLockLightColorScheme
    val colorScheme = if (liquidGlass) {
        if (effectiveDark) {
            baseScheme.copy(
                primary = Color(0xFF9CC5FF),
                onPrimary = Color(0xFF00315F),
                primaryContainer = Color(0xFF174A7A),
                onPrimaryContainer = Color(0xFFD3E4FF),
                secondary = Color(0xFF9CC5FF),
                onSecondary = Color(0xFF00315F),
                secondaryContainer = Color(0xFF23476C),
                onSecondaryContainer = Color(0xFFD3E4FF),
                background = Color.Transparent,
                surface = Color(0xB8232A34),
                surfaceVariant = Color(0x80323B48),
                outline = Color(0x66FFFFFF),
            )
        } else {
            baseScheme.copy(
                primary = Color(0xFF0061A4),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFD2E4FF),
                onPrimaryContainer = Color(0xFF001C38),
                secondary = Color(0xFF0061A4),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFD2E4FF),
                onSecondaryContainer = Color(0xFF001C38),
                background = Color.Transparent,
                surface = Color(0xBFFFFFFF),
                surfaceVariant = Color(0x99E6EDF5),
                outline = Color(0x66FFFFFF),
            )
        }
    } else baseScheme
    val typography = if (liquidGlass) {
        DeutschLockTypography.copy(
            displayLarge = DeutschLockTypography.displayLarge.copy(fontFamily = FontFamily.SansSerif),
            displayMedium = DeutschLockTypography.displayMedium.copy(fontFamily = FontFamily.SansSerif),
            displaySmall = DeutschLockTypography.displaySmall.copy(fontFamily = FontFamily.SansSerif),
            headlineLarge = DeutschLockTypography.headlineLarge.copy(fontFamily = FontFamily.SansSerif),
            headlineMedium = DeutschLockTypography.headlineMedium.copy(fontFamily = FontFamily.SansSerif),
            headlineSmall = DeutschLockTypography.headlineSmall.copy(fontFamily = FontFamily.SansSerif),
            titleLarge = DeutschLockTypography.titleLarge.copy(fontFamily = FontFamily.SansSerif),
            titleMedium = DeutschLockTypography.titleMedium.copy(fontFamily = FontFamily.SansSerif),
            titleSmall = DeutschLockTypography.titleSmall.copy(fontFamily = FontFamily.SansSerif),
        )
    } else DeutschLockTypography
    CompositionLocalProvider(
        LocalStatusColors provides status,
        LocalLiquidGlass provides liquidGlass,
        LocalLiquidGlassAmoled provides (liquidGlass && amoled),
        LocalLiquidGlassFrost provides glassFrost.coerceIn(0, 100),
        LocalLiquidGlassDistortion provides glassDistortion.coerceIn(0, 100),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            content = content,
        )
    }
}
