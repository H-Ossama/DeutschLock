package com.deutschlock.app.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Indication
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

internal data class LiquidGlassPressIndication(private val accent: Color) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode = LiquidGlassPressNode(interactionSource, accent)
}

private class LiquidGlassPressNode(
    private val interactionSource: InteractionSource,
    private val accent: Color,
) : Modifier.Node(), DrawModifierNode {
    private var activePress by mutableStateOf<PressInteraction.Press?>(null)

    override fun onAttach() {
        coroutineScope.launch {
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> activePress = interaction
                    is PressInteraction.Release -> if (activePress == interaction.press) activePress = null
                    is PressInteraction.Cancel -> if (activePress == interaction.press) activePress = null
                }
                invalidateDraw()
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        val press = activePress ?: return
        val center = press.pressPosition.takeUnless { it == Offset.Zero }
            ?: Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * 0.66f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.28f), accent.copy(alpha = 0.11f), Color.Transparent),
                center = center,
                radius = radius,
            ),
            radius = radius,
            center = center,
        )
        drawCircle(
            color = Color.White.copy(alpha = 0.44f),
            radius = radius * 0.88f,
            center = center,
            style = Stroke(width = 1.dp.toPx()),
        )
    }

    override fun onDetach() {
        activePress = null
    }
}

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
    if (!LocalLiquidGlass.current) {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = BrandViolet),
        )
        return
    }

    val trackShape = RoundedCornerShape(percent = 50)
    val thumbShape = RoundedCornerShape(percent = 50)
    val thumbDragSource = remember { MutableInteractionSource() }
    val tapSource = remember { MutableInteractionSource() }
    val isDragging by thumbDragSource.collectIsDraggedAsState()
    val density = LocalDensity.current
    val travelPx = with(density) { 24.dp.toPx() }
    val baseThumbPx = with(density) { 26.dp.toPx() }
    val thumbWidth by animateDpAsState(
        targetValue = if (isDragging) 32.dp else 26.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 520f),
        label = "Liquid switch thumb width",
    )
    val thumbHeight by animateDpAsState(
        targetValue = if (isDragging) 29.dp else 26.dp,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 520f),
        label = "Liquid switch thumb height",
    )
    val restPosition by animateFloatAsState(
        targetValue = if (checked) travelPx else 0f,
        animationSpec = spring(dampingRatio = 0.82f, stiffness = 700f),
        label = "Liquid switch position",
    )
    val thumbWidthPx = with(density) { thumbWidth.toPx() }
    var dragPositionPx by remember { mutableFloatStateOf(if (checked) travelPx else 0f) }
    LaunchedEffect(checked, isDragging) {
        if (!isDragging) dragPositionPx = if (checked) travelPx else 0f
    }
    val backdrop = LocalLiquidGlassBackdrop.current
    val trackFill = if (checked) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
    } else {
        Color.White.copy(alpha = 0.22f)
    }
    Box(
        modifier = Modifier
            .size(width = 58.dp, height = 44.dp)
            .toggleable(
                value = checked,
                role = Role.Switch,
                interactionSource = tapSource,
                indication = null,
                onValueChange = onCheckedChange,
            ),
    ) {
        val trackModifier = Modifier.align(Alignment.Center).size(width = 58.dp, height = 36.dp).then(
            if (backdrop != null) {
                Modifier.drawBackdrop(
                    backdrop = backdrop,
                    shape = { trackShape },
                    effects = {
                        blur(3f)
                        vibrancy()
                        lens(refractionHeight = 8f, refractionAmount = 10f, depthEffect = true)
                    },
                    onDrawSurface = { drawRect(trackFill) },
                )
            } else {
                Modifier.clip(trackShape).background(trackFill)
            },
        )
        Box(
            trackModifier.border(
                width = 1.dp,
                color = if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.72f),
                shape = trackShape,
            ),
        )

        val thumbModifier = Modifier
            .align(Alignment.CenterStart)
            .padding(start = 4.dp)
            .graphicsLayer {
                translationX = if (isDragging) {
                    dragPositionPx - (thumbWidthPx - baseThumbPx) / 2f
                } else {
                    restPosition
                }
                scaleY = if (isDragging) 1.08f else 1f
            }
            .size(thumbWidth, thumbHeight)
            .then(
                if (backdrop != null) {
                    Modifier.drawBackdrop(
                        backdrop = backdrop,
                        shape = { thumbShape },
                        effects = {
                            blur(1.5f)
                            vibrancy()
                            lens(refractionHeight = 10f, refractionAmount = 12f, depthEffect = true)
                        },
                        onDrawSurface = { drawRect(Color.White.copy(alpha = if (isDragging) 0.42f else 0.58f)) },
                    )
                } else {
                    Modifier.clip(thumbShape).background(Color.White.copy(alpha = 0.76f))
                },
            )
            .border(1.dp, Color.White.copy(alpha = 0.92f), thumbShape)
            .draggable(
                state = rememberDraggableState { delta ->
                    dragPositionPx = (dragPositionPx + delta).coerceIn(0f, travelPx)
                },
                orientation = Orientation.Horizontal,
                interactionSource = thumbDragSource,
                onDragStarted = { dragPositionPx = if (checked) travelPx else 0f },
                onDragStopped = {
                    val next = dragPositionPx >= travelPx / 2f
                    if (next != checked) onCheckedChange(next)
                },
            )
        Box(thumbModifier)
    }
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
    val backdrop = LocalLiquidGlassBackdrop.current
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
                    .then(
                        if (backdrop != null) {
                            Modifier.drawBackdrop(
                                backdrop = backdrop,
                                shape = { RoundedCornerShape(percent = 50) },
                                effects = {
                                    blur(1.5f)
                                    vibrancy()
                                    lens(refractionHeight = 10f, refractionAmount = 12f, depthEffect = true)
                                },
                                onDrawSurface = {
                                    drawRect(Color.White.copy(alpha = if (isDragging) 0.34f else 0.50f))
                                },
                            )
                        } else {
                            Modifier.clip(RoundedCornerShape(percent = 50)).background(
                                Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.88f), MaterialTheme.colorScheme.primary.copy(alpha = 0.62f)),
                                ),
                            )
                        },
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
