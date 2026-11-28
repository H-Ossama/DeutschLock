package com.deutschlock.app.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
        Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = OnSurfaceDim, fontWeight = FontWeight.Medium, letterSpacing = 1.5.sp)
    }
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
