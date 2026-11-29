package com.deutschlock.app.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import com.deutschlock.app.data.BlockedAppsStore
import com.deutschlock.app.sleep.SleepLogic
import com.deutschlock.app.ui.theme.BrandViolet
import com.deutschlock.app.ui.theme.BrandVioletSoft
import com.deutschlock.app.ui.theme.Hairline
import com.deutschlock.app.ui.theme.AppSlider
import com.deutschlock.app.ui.theme.AppSwitch
import com.deutschlock.app.ui.theme.LiquidGlassGroup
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
            LiquidGlassGroup {
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                            store.liquidGlassTheme = true
                            onLiquidGlassChanged(true)
                            changed()
                        },
                        label = { Text("Liquid Glass") },
                    )
                }
            }

            if (liquidGlass) {
                Spacer(Modifier.height(24.dp))
                Hairline()
                Spacer(Modifier.height(20.dp))
                Text("Liquid Glass", style = MaterialTheme.typography.titleLarge, color = primaryText)
                Spacer(Modifier.height(4.dp))
                Text("Tune the glass and the canvas beneath it.", style = MaterialTheme.typography.bodyMedium, color = secondaryText)
                Spacer(Modifier.height(18.dp))
                LiquidGlassGroup {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("AMOLED black", style = MaterialTheme.typography.titleMedium, color = primaryText)
                        Text("Use a true black background to save power on AMOLED displays.", style = MaterialTheme.typography.bodySmall, color = secondaryText)
                    }
                    AppSwitch(
                        checked = glassAmoled,
                        onCheckedChange = { enabled ->
                            store.liquidGlassAmoled = enabled
                            onLiquidGlassAmoledChanged(enabled)
                            changed()
                        },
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
                AppSlider(
                    value = glassFrost,
                    onValueChange = { value ->
                        glassFrost = value
                        val percent = (value * 100).toInt()
                        store.liquidGlassFrost = percent
                        onLiquidGlassFrostChanged(percent)
                    },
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
                AppSlider(
                    value = glassDistortion,
                    onValueChange = { value ->
                        glassDistortion = value
                        val percent = (value * 100).toInt()
                        store.liquidGlassDistortion = percent
                        onLiquidGlassDistortionChanged(percent)
                    },
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Subtle", style = MaterialTheme.typography.labelSmall, color = secondaryText)
                    Text("Liquid", style = MaterialTheme.typography.labelSmall, color = secondaryText)
                }
                Spacer(Modifier.height(8.dp))
                }
            }

            RulingLabel("02", "German practice")
            Spacer(Modifier.height(14.dp))
            LiquidGlassGroup {
                Text("Quiz difficulty", style = MaterialTheme.typography.titleMedium, color = OnSurfaceLight, modifier = Modifier.padding(top = 14.dp))
                Text("Choose the level used when an app reaches its limit.", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceDim)
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                    listOf(BlockedAppsStore.LEVEL_A1 to "A1", BlockedAppsStore.LEVEL_A2 to "A2", BlockedAppsStore.LEVEL_MIX to "Mixed").forEach { (value, label) ->
                        FilterChip(selected = level == value, onClick = { store.quizLevel = value; changed() }, label = { Text(label) })
                    }
                }
            }

            Spacer(Modifier.height(26.dp))
            Hairline()
            Spacer(Modifier.height(24.dp))
            RulingLabel("03", "Quiet hours")
            Spacer(Modifier.height(12.dp))
            LiquidGlassGroup {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Sleep schedule", style = MaterialTheme.typography.titleMedium, color = OnSurfaceLight)
                    Text("Pause access to selected apps overnight.", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceDim)
                }
                AppSwitch(checked = sleepEnabled, onCheckedChange = { store.sleepEnabled = it; changed() })
            }
            if (sleepEnabled) {
                Spacer(Modifier.height(10.dp))
                TimeRow("From", start) { store.sleepStartMinutes = it; changed() }
                TimeRow("Until", end) { store.sleepEndMinutes = it; changed() }
                Spacer(Modifier.height(6.dp))
                Text("Quizzes pause during quiet hours.", style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim)
            }
            Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(26.dp))
            Hairline()
            Spacer(Modifier.height(24.dp))
            RulingLabel("04", "Required access")
            Spacer(Modifier.height(10.dp))
            LiquidGlassGroup {
            AccessRow("Usage access", if (usageAccess) "Connected" else "Needed to measure app time", usageAccess) {
                context.startActivity(UsageTracker.usageAccessSettingsIntent())
            }
            Hairline()
            AccessRow("App blocking", if (blockingAccess) "Service is on" else "Needed to show the lock screen", blockingAccess) {
                context.startActivity(AccessibilityGate.settingsIntent())
            }
            Spacer(Modifier.height(4.dp))
            }

            Spacer(Modifier.height(26.dp))
            Hairline()
            Spacer(Modifier.height(18.dp))
            Text("Private by design", style = MaterialTheme.typography.titleMedium, color = OnSurfaceLight)
            Spacer(Modifier.height(4.dp))
            Text("Your app choices, limits and progress stay on this device.", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceDim)

            Spacer(Modifier.height(26.dp))
            Hairline()
            Spacer(Modifier.height(24.dp))
            RulingLabel("05", "About DeutschLock")
            Spacer(Modifier.height(12.dp))
            LiquidGlassGroup {
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(
                            Modifier.size(64.dp).clip(RoundedCornerShape(20.dp)).background(BrandVioletSoft),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                        ) {
                            Icon(Icons.Rounded.School, contentDescription = null, tint = BrandViolet, modifier = Modifier.size(30.dp))
                        }
                        Column(Modifier.weight(1f).padding(start = 14.dp)) {
                            Text("DeutschLock", style = MaterialTheme.typography.headlineSmall, color = OnSurfaceLight)
                            Text("Focus more. Learn a little German.", style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim, modifier = Modifier.padding(top = 2.dp))
                        }
                        Column(
                            Modifier.clip(RoundedCornerShape(14.dp)).background(BrandVioletSoft).padding(horizontal = 11.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text("BETA", style = MaterialTheme.typography.labelSmall, color = BrandViolet, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                            Text("1.8.4", style = MaterialTheme.typography.labelMedium, color = BrandViolet)
                        }
                    }
                    Text(
                        "Build healthier screen-time habits with thoughtful app limits and quick German practice.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceDim,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AboutFeature(Icons.Rounded.Timer, "Daily limits")
                        AboutFeature(Icons.Rounded.School, "Learn German")
                        AboutFeature(Icons.Rounded.Shield, "Private")
                    }
                    Spacer(Modifier.height(18.dp))
                    Hairline()
                    Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Person, contentDescription = null, tint = BrandViolet, modifier = Modifier.size(22.dp))
                        Column(Modifier.weight(1f).padding(start = 10.dp)) {
                            Text("Made by Oussama Hattan", style = MaterialTheme.typography.titleSmall, color = OnSurfaceLight)
                            Text("Independent developer", style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ProfileLink("LinkedIn", "linkedin.com/in/H-Oussama", "https://www.linkedin.com/in/H-Oussama/", Icons.Rounded.WorkOutline, Modifier.weight(1f))
                        ProfileLink("GitHub", "github.com/H-Ossama", "https://github.com/H-Ossama", Icons.Rounded.Code, Modifier.weight(1f))
                    }
                }
            }
            Spacer(Modifier.height(32.dp + bottomOverlayPadding))
        }
    }
}

@Composable
private fun AboutFeature(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Row(
        Modifier.clip(RoundedCornerShape(14.dp)).background(BrandVioletSoft).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, contentDescription = null, tint = BrandViolet, modifier = Modifier.size(16.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = OnSurfaceLight)
    }
}

@Composable
private fun ProfileLink(label: String, detail: String, url: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Row(
        modifier.fillMaxWidth()
            .height(52.dp)
            .clickable(role = Role.Button, onClickLabel = "Open $label profile") {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = OnSurfaceDim, modifier = Modifier.width(22.dp).height(22.dp))
        Column(Modifier.weight(1f).padding(start = 10.dp)) {
            Text(label, style = MaterialTheme.typography.titleSmall, color = OnSurfaceLight)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim)
        }
        Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open $label", tint = BrandViolet, modifier = Modifier.width(18.dp).height(18.dp))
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
