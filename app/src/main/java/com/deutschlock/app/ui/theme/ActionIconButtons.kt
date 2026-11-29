package com.deutschlock.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.deutschlock.app.ui.locale.localized

private val ActionBlue = Color(0xFF007AFF)

/** Simple blue plus action, with a 48dp touch target and a spoken label. */
@Composable
fun AddAppIconButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(48.dp),
        colors = IconButtonDefaults.iconButtonColors(contentColor = ActionBlue),
    ) {
        Icon(Icons.Rounded.Add, contentDescription = localized("Add app"), modifier = Modifier.size(32.dp))
    }
}

/** Filled blue circular confirmation action, matching the supplied reference. */
@Composable
fun DoneIconButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(48.dp),
        colors = IconButtonDefaults.iconButtonColors(contentColor = ActionBlue),
    ) {
        androidx.compose.foundation.layout.Box(
            Modifier.size(40.dp).clip(CircleShape).background(ActionBlue),
            contentAlignment = androidx.compose.ui.Alignment.Center,
        ) {
            Icon(Icons.Rounded.Check, contentDescription = localized("Done"), tint = Color.White, modifier = Modifier.size(24.dp))
        }
    }
}
