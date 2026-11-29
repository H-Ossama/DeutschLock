package com.deutschlock.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import com.deutschlock.app.data.BlockedAppsStore
import com.deutschlock.app.sleep.SleepLogic
import com.deutschlock.app.ui.theme.BrandViolet
import com.deutschlock.app.ui.theme.Hairline
import com.deutschlock.app.ui.theme.OnSurfaceDim
import com.deutschlock.app.ui.theme.OnSurfaceLight
import com.deutschlock.app.ui.theme.RulingLabel
import com.deutschlock.app.ui.theme.VerticalRail
import com.deutschlock.app.usage.UsageTracker
import com.deutschlock.app.util.AccessibilityGate

@Composable
fun SettingsScreen(
    store: BlockedAppsStore,
    bottomOverlayPadding: Dp = 0.dp,
    onThemeChanged: (Boolean) -> Unit = {},
    onLiquidGlassChanged: (Boolean) -> Unit = {},
    onLiquidGlassAmoledChanged: (Boolean) -> Unit = {},
    onLiquidGlassFrostChanged: (Int) -> Unit = {},
    onLiquidGlassDistortionChanged: (Int) -> Unit = {},
) {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    val level = remember(refresh) { store.quizLevel }
    val sleepEnabled = remember(refresh) { store.sleepEnabled }
    val start = remember(refresh) { store.sleepStartMinutes }
    val end = remember(refresh) { store.sleepEndMinutes }
    val usageAccess = remember(refresh) { UsageTracker.hasUsageAccess(context) }
    val blockingAccess = remember(refresh) { AccessibilityGate.isServiceEnabled(context) }
    val darkTheme = remember(refresh) { store.darkTheme }
    val liquidGlass = remember(refresh) { store.liquidGlassTheme }
    val glassAmoled = remember(refresh) { store.liquidGlassAmoled }
    var glassFrost by remember { mutableFloatStateOf(store.liquidGlassFrost / 100f) }
    var glassDistortion by remember { mutableFloatStateOf(store.liquidGlassDistortion / 100f) }
    val primaryText = MaterialTheme.colorScheme.onBackground
    val secondaryText = MaterialTheme.colorScheme.onSurfaceVariant
    fun changed() { refresh++ }

    Scaffold(containerColor = if (liquidGlass) androidx.compose.ui.graphics.Color.Transparent else MaterialTheme.colorScheme.background) { insets ->
        Column(
            Modifier.fillMaxSize().padding(insets).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        ) {
            Spacer(Modifier.height(28.dp))
            Text("Settings", style = MaterialTheme.typography.headlineMedium, color = primaryText)
            Spacer(Modifier.height(8.dp))
            Text("Set the guardrails that fit your day.", style = MaterialTheme.typography.bodyLarge, color = OnSurfaceDim)
            Spacer(Modifier.height(28.dp))
            Hairline()
            Spacer(Modifier.height(24.dp))

            RulingLabel("01", "Appearance")
            Spacer(Modifier.height(12.dp))
            Text("Theme", style = MaterialTheme.typography.titleMedium, color = primaryText)
            Text("Choose a standard theme or the Liquid Glass appearance.", style = MaterialTheme.typography.bodyMedium, color = secondaryText)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(true to "Dark", false to "Light").forEach { (dark, label) ->
                    FilterChip(selected = !liquidGlass && darkTheme == dark, onClick = {
                        store.darkTheme = dark
                        store.liquidGlassTheme = false
                        store.liquidGlassAmoled = false
                        onThemeChanged(dark)
                        onLiquidGlassChanged(false)
                        onLiquidGlassAmoledChanged(false)
                        changed()
                    }, label = { Text(label) })
                }
                FilterChip(
                    selected = liquidGlass,
                    onClick = {
                        store.darkTheme = true
                        store.liquidGlassTheme = true
                        onThemeChanged(true)
                        onLiquidGlassChanged(true)
                        changed()
                    },
                    label = { Text("Liquid Glass") },
                )
            }

            if (liquidGlass) {
                Spacer(Modifier.height(24.dp))
                Hairline()
                Spacer(Modifier.height(20.dp))
                Text("Liquid Glass", style = MaterialTheme.typography.titleLarge, color = primaryText)
                Spacer(Modifier.height(4.dp))
                Text("Tune the glass and the canvas beneath it.", style = MaterialTheme.typography.bodyMedium, color = secondaryText)
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("AMOLED black", style = MaterialTheme.typography.titleMedium, color = primaryText)
                        Text("Use a true black background to save power on AMOLED displays.", style = MaterialTheme.typography.bodySmall, color = secondaryText)
                    }
                    Switch(
                        checked = glassAmoled,
                        onCheckedChange = { enabled ->
                            store.liquidGlassAmoled = enabled
                            onLiquidGlassAmoledChanged(enabled)
                            changed()
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                    )
                }
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Frost level", style = MaterialTheme.typography.titleMedium, color = primaryText)
                        Text("Set how sharply the background shows through the bar.", style = MaterialTheme.typography.bodySmall, color = secondaryText)
                    }
                    Text("${(glassFrost * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = glassFrost,
                    onValueChange = { value ->
                        glassFrost = value
                        val percent = (value * 100).toInt()
                        store.liquidGlassFrost = percent
                        onLiquidGlassFrostChanged(percent)
                    },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                    ),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Clear", style = MaterialTheme.typography.labelSmall, color = secondaryText)
                    Text("Frosted", style = MaterialTheme.typography.labelSmall, color = secondaryText)
                }
                Spacer(Modifier.height(18.dp))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Liquid distortion", style = MaterialTheme.typography.titleMedium, color = primaryText)
                        Text("Set how strongly the glass bends the content behind it.", style = MaterialTheme.typography.bodySmall, color = secondaryText)
                    }
                    Text("${(glassDistortion * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = glassDistortion,
                    onValueChange = { value ->
                        glassDistortion = value
                        val percent = (value * 100).toInt()
                        store.liquidGlassDistortion = percent
                        onLiquidGlassDistortionChanged(percent)
                    },
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                    ),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Subtle", style = MaterialTheme.typography.labelSmall, color = secondaryText)
                    Text("Liquid", style = MaterialTheme.typography.labelSmall, color = secondaryText)
                }
            }

            RulingLabel("02", "German practice")
            Spacer(Modifier.height(14.dp))
            Text("Quiz difficulty", style = MaterialTheme.typography.titleMedium, color = OnSurfaceLight)
            Text("Choose the level used when an app reaches its limit.", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceDim)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(BlockedAppsStore.LEVEL_A1 to "A1", BlockedAppsStore.LEVEL_A2 to "A2", BlockedAppsStore.LEVEL_MIX to "Mixed").forEach { (value, label) ->
                    FilterChip(selected = level == value, onClick = { store.quizLevel = value; changed() }, label = { Text(label) })
                }
            }

            Spacer(Modifier.height(26.dp))
            Hairline()
            Spacer(Modifier.height(24.dp))
            RulingLabel("03", "Quiet hours")
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Sleep schedule", style = MaterialTheme.typography.titleMedium, color = OnSurfaceLight)
                    Text("Pause access to selected apps overnight.", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceDim)
                }
                Switch(checked = sleepEnabled, onCheckedChange = { store.sleepEnabled = it; changed() }, colors = SwitchDefaults.colors(checkedTrackColor = BrandViolet))
            }
            if (sleepEnabled) {
                Spacer(Modifier.height(10.dp))
                TimeRow("From", start) { store.sleepStartMinutes = it; changed() }
                TimeRow("Until", end) { store.sleepEndMinutes = it; changed() }
                Spacer(Modifier.height(6.dp))
                Text("Quizzes pause during quiet hours.", style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim)
            }

            Spacer(Modifier.height(26.dp))
            Hairline()
            Spacer(Modifier.height(24.dp))
            RulingLabel("04", "Required access")
            Spacer(Modifier.height(10.dp))
            AccessRow("Usage access", if (usageAccess) "Connected" else "Needed to measure app time", usageAccess) {
                context.startActivity(UsageTracker.usageAccessSettingsIntent())
            }
            Hairline()
            AccessRow("App blocking", if (blockingAccess) "Service is on" else "Needed to show the lock screen", blockingAccess) {
                context.startActivity(AccessibilityGate.settingsIntent())
            }

            Spacer(Modifier.height(26.dp))
            Hairline()
            Spacer(Modifier.height(18.dp))
            Text("Private by design", style = MaterialTheme.typography.titleMedium, color = OnSurfaceLight)
            Spacer(Modifier.height(4.dp))
            Text("Your app choices, limits and progress stay on this device.", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceDim)
            Spacer(Modifier.height(32.dp + bottomOverlayPadding))
        }
    }
}

@Composable
private fun TimeRow(label: String, minutes: Int, onStep: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = OnSurfaceDim)
        OutlinedButton(onClick = { onStep(SleepLogic.step(minutes, -SleepLogic.STEP_MINUTES)) }) { Text("−") }
        Text(SleepLogic.formatTime(minutes), Modifier.width(78.dp), style = MaterialTheme.typography.titleMedium, color = OnSurfaceLight, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        OutlinedButton(onClick = { onStep(SleepLogic.step(minutes, SleepLogic.STEP_MINUTES)) }) { Text("+") }
    }
}

@Composable
private fun AccessRow(title: String, detail: String, ready: Boolean, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = OnSurfaceLight)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim)
        }
        VerticalRail(Modifier.height(32.dp))
        TextButtonOrAction(ready, onClick)
    }
}

@Composable
private fun TextButtonOrAction(ready: Boolean, onClick: () -> Unit) {
    androidx.compose.material3.TextButton(onClick = onClick) {
        Text(if (ready) "Manage" else "Set up", color = BrandViolet)
    }
}
