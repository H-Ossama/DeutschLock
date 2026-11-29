package com.deutschlock.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class StatusColors(val success: Color, val warning: Color, val danger: Color)
val LocalStatusColors = staticCompositionLocalOf { StatusColors(Color(0xFF426B4C), Color(0xFF8A5413), Color(0xFFB3261E)) }

// Centre Rail Reference palette is tokenized through Material roles so the
// ink and paper can move together for the system's dark appearance.
val BackgroundDark: Color @Composable get() = MaterialTheme.colorScheme.background
val SurfaceDark: Color @Composable get() = MaterialTheme.colorScheme.surface
val SurfaceElevated: Color @Composable get() = MaterialTheme.colorScheme.surfaceVariant
val SurfaceBorder: Color @Composable get() = if (LocalLiquidGlass.current) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.outline
val OnSurfaceLight: Color @Composable get() = MaterialTheme.colorScheme.onSurface
val OnSurfaceDim: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant

val BrandViolet: Color @Composable get() = MaterialTheme.colorScheme.primary
val BrandVioletSoft: Color @Composable get() = MaterialTheme.colorScheme.primaryContainer
val TimerGreen: Color @Composable get() = LocalStatusColors.current.success
val TimerAmber: Color @Composable get() = LocalStatusColors.current.warning
val TimerRed: Color @Composable get() = LocalStatusColors.current.danger
