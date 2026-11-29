package com.deutschlock.app.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun Hairline(modifier: Modifier = Modifier, color: Color = SurfaceBorder) {
    Canvas(modifier.fillMaxWidth().height(1.dp)) {
        drawLine(color = color, start = androidx.compose.ui.geometry.Offset(0f, 0.5f), end = androidx.compose.ui.geometry.Offset(size.width, 0.5f), strokeWidth = 1f)
    }
}

@Composable
fun VerticalRail(modifier: Modifier = Modifier, color: Color = BrandViolet) {
    Canvas(modifier.width(1.dp)) {
        drawLine(color = color, start = androidx.compose.ui.geometry.Offset(0.5f, 0f), end = androidx.compose.ui.geometry.Offset(0.5f, size.height), strokeWidth = 1f)
    }
}

@Composable
fun RulingLabel(number: String, label: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(number, style = MaterialTheme.typography.labelSmall, color = BrandViolet, fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp)
        Spacer(Modifier.width(10.dp))
        val liquidGlass = LocalLiquidGlass.current
        Text(
            if (liquidGlass) label else label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceDim,
            fontWeight = FontWeight.Medium,
            letterSpacing = if (liquidGlass) 0.2.sp else 1.5.sp,
        )
    }
}

@Composable
fun AppSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val colors = if (LocalLiquidGlass.current) {
        SwitchDefaults.colors(
            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
            checkedTrackColor = MaterialTheme.colorScheme.primary,
            checkedBorderColor = MaterialTheme.colorScheme.primary,
            uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant,
            uncheckedBorderColor = MaterialTheme.colorScheme.outline,
        )
    } else {
        SwitchDefaults.colors(checkedTrackColor = BrandViolet)
    }
    Switch(checked = checked, onCheckedChange = onCheckedChange, colors = colors)
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AppSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isDragging by interactionSource.collectIsDraggedAsState()
    val thumbWidth by animateDpAsState(if (isDragging) 30.dp else 20.dp, label = "Liquid slider thumb width")
    val thumbHeight by animateDpAsState(if (isDragging) 24.dp else 20.dp, label = "Liquid slider thumb height")
    val colors = SliderDefaults.colors(
        thumbColor = MaterialTheme.colorScheme.primary,
        activeTrackColor = MaterialTheme.colorScheme.primary,
        inactiveTrackColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.28f),
    )
    Slider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        interactionSource = interactionSource,
        colors = colors,
        thumb = {
            Box(
                Modifier
                    .size(thumbWidth, thumbHeight)
                    .graphicsLayer { alpha = if (isDragging) 0.98f else 0.94f }
                    .clip(RoundedCornerShape(percent = 50))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.88f),
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.78f),
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.56f),
                            ),
                        ),
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.82f), RoundedCornerShape(percent = 50)),
            )
        },
    )
}

@Composable
fun RailRowDivider(modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Hairline(Modifier.weight(1f), SurfaceBorder)
        Box(Modifier.width(12.dp), contentAlignment = Alignment.Center) {
            VerticalRail(Modifier.height(12.dp))
        }
        Hairline(Modifier.weight(1f), SurfaceBorder)
    }
}

@Composable
fun LiquidGlassBackdrop(modifier: Modifier = Modifier, dark: Boolean) {
    val amoled = LocalLiquidGlassAmoled.current
    val base = if (amoled) Color.Black else if (dark) Color(0xFF10141B) else Color(0xFFF0F4F8)
    val glow = if (dark) Color(0xFF526987) else Color(0xFFB8D4F0)
    Box(
        modifier.fillMaxSize().background(base).then(
            if (amoled) Modifier else Modifier.background(
                Brush.radialGradient(
                    colors = listOf(glow.copy(alpha = if (dark) 0.3f else 0.44f), Color.Transparent),
                    radius = 1000f,
                ),
            ),
        ),
    )
}

@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape,
    dark: Boolean,
    content: @Composable () -> Unit,
) {
    val tint = if (dark) Color(0xFFB9D8FF) else Color.White
    val fill = if (dark) Color(0xAA27303C) else Color(0xA6FFFFFF)
    Box(
        modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(tint.copy(alpha = if (dark) 0.24f else 0.72f), fill, fill.copy(alpha = 0.76f)),
                ),
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.72f), tint.copy(alpha = 0.18f)),
                ),
                shape = shape,
            ),
    ) {
        content()
    }
}
