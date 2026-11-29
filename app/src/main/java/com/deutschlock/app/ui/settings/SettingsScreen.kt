package com.deutschlock.app.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import com.deutschlock.app.ui.locale.Text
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
    onLanguageChanged: (String) -> Unit = {},
    onQuizDirectionChanged: (String) -> Unit = {},
) {
    val context = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    val level = remember(refresh) { store.quizLevel }
    val language = remember(refresh) { store.appLanguage }
    val direction = remember(refresh) { store.quizDirection }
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
        Box(Modifier.fillMaxSize().padding(insets), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier.widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
            ) {
            Spacer(Modifier.height(20.dp))
            Text("Settings", style = MaterialTheme.typography.headlineMedium, color = primaryText)
            Text("Make DeutschLock work for your day.", style = MaterialTheme.typography.bodyMedium, color = secondaryText, modifier = Modifier.padding(top = 2.dp, bottom = 16.dp))

            SettingsSection("Language", "01") {
                Text("App language", style = MaterialTheme.typography.titleSmall, color = primaryText)
                Text("Choose the app language.", style = MaterialTheme.typography.bodySmall, color = secondaryText, modifier = Modifier.padding(top = 2.dp, bottom = 10.dp))
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    listOf("English" to BlockedAppsStore.LANGUAGE_ENGLISH, "العربية" to BlockedAppsStore.LANGUAGE_ARABIC).forEachIndexed { index, (label, value) ->
                        SegmentedButton(
                            selected = language == value,
                            onClick = { store.appLanguage = value; onLanguageChanged(value); changed() },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = 2),
                            label = { Text(label) },
                        )
                    }
                }
            }

            SettingsSection("Appearance", "02") {
                Text("Theme", style = MaterialTheme.typography.titleSmall, color = primaryText)
                Text("Choose how DeutschLock looks.", style = MaterialTheme.typography.bodySmall, color = secondaryText, modifier = Modifier.padding(top = 2.dp, bottom = 10.dp))
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    val options = listOf("Dark", "Light", "Glass")
                    options.forEachIndexed { index, label ->
                        val selected = when (index) {
                            0 -> !liquidGlass && darkTheme
                            1 -> !liquidGlass && !darkTheme
                            else -> liquidGlass
                        }
                        SegmentedButton(
                            selected = selected,
                            onClick = {
                                if (index == 2) {
                                    store.liquidGlassTheme = true
                                    onLiquidGlassChanged(true)
                                } else {
                                    val dark = index == 0
                                    store.darkTheme = dark
                                    store.liquidGlassTheme = false
                                    store.liquidGlassAmoled = false
                                    onThemeChanged(dark)
                                    onLiquidGlassChanged(false)
                                    onLiquidGlassAmoledChanged(false)
                                }
                                changed()
                            },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                            label = { Text(label, maxLines = 1) },
                        )
                    }
                }

                if (liquidGlass) {
                    Hairline(Modifier.padding(vertical = 14.dp))
                    SettingSwitchRow(
                        title = "AMOLED black",
                        detail = "Use a pure black background.",
                        checked = glassAmoled,
                        onCheckedChange = { enabled ->
                            store.liquidGlassAmoled = enabled
                            onLiquidGlassAmoledChanged(enabled)
                            changed()
                        },
                    )
                    Spacer(Modifier.height(12.dp))
                    SliderSetting(
                        title = "Frost",
                        value = glassFrost,
                        detail = "Background clarity",
                        startLabel = "Clear",
                        endLabel = "Frosted",
                        onValueChange = { value ->
                            glassFrost = value
                            val percent = (value * 100).toInt()
                            store.liquidGlassFrost = percent
                            onLiquidGlassFrostChanged(percent)
                        },
                    )
                    Spacer(Modifier.height(8.dp))
                    SliderSetting(
                        title = "Distortion",
                        value = glassDistortion,
                        detail = "How strongly the glass bends light",
                        startLabel = "Subtle",
                        endLabel = "Liquid",
                        onValueChange = { value ->
                            glassDistortion = value
                            val percent = (value * 100).toInt()
                            store.liquidGlassDistortion = percent
                            onLiquidGlassDistortionChanged(percent)
                        },
                    )
                }
            }

            SettingsSection("Language practice", "03") {
                Text("Quiz direction", style = MaterialTheme.typography.titleSmall, color = primaryText)
                Text("Choose which language you want to practice.", style = MaterialTheme.typography.bodySmall, color = secondaryText, modifier = Modifier.padding(top = 2.dp, bottom = 10.dp))
                val directions = listOf(
                    "Practice English with Arabic" to BlockedAppsStore.DIRECTION_ARA_TO_ENG,
                    "Practice German with English" to BlockedAppsStore.DIRECTION_ENG_TO_DEU,
                    "Practice German with Arabic" to BlockedAppsStore.DIRECTION_ARA_TO_DEU,
                )
                Column {
                    directions.forEach { (label, value) ->
                        val selected = direction == value
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 52.dp)
                                .selectable(selected = selected, role = Role.RadioButton) {
                                    store.quizDirection = value
                                    onQuizDirectionChanged(value)
                                    changed()
                                },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                label,
                                Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyLarge,
                                color = primaryText,
                                fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.SemiBold else androidx.compose.ui.text.font.FontWeight.Normal,
                            )
                            RadioButton(selected = selected, onClick = null)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Text("Quiz difficulty", style = MaterialTheme.typography.titleSmall, color = primaryText)
                Text("Used when an app reaches its limit.", style = MaterialTheme.typography.bodySmall, color = secondaryText, modifier = Modifier.padding(top = 2.dp, bottom = 10.dp))
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    val options = listOf(BlockedAppsStore.LEVEL_A1 to "A1", BlockedAppsStore.LEVEL_A2 to "A2", BlockedAppsStore.LEVEL_MIX to "Mixed")
                    options.forEachIndexed { index, (value, label) ->
                        SegmentedButton(
                            selected = level == value,
                            onClick = { store.quizLevel = value; changed() },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                            label = { Text(label) },
                        )
                    }
                }
            }

            SettingsSection("Quiet hours", "04") {
                SettingSwitchRow(
                    title = "Sleep schedule",
                    detail = "Pause selected apps overnight.",
                    checked = sleepEnabled,
                    onCheckedChange = { store.sleepEnabled = it; changed() },
                )
                if (sleepEnabled) {
                    Hairline(Modifier.padding(vertical = 8.dp))
                    TimeRow("From", start) { store.sleepStartMinutes = it; changed() }
                    TimeRow("Until", end) { store.sleepEndMinutes = it; changed() }
                    Text("Quizzes pause during quiet hours.", style = MaterialTheme.typography.bodySmall, color = secondaryText, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
                }
            }

            SettingsSection("Required access", "05") {
                AccessRow("Usage access", if (usageAccess) "Connected" else "Needed to measure app time", usageAccess) {
                    context.startActivity(UsageTracker.usageAccessSettingsIntent())
                }
                Hairline()
                AccessRow("App blocking", if (blockingAccess) "Service is on" else "Needed to show the lock screen", blockingAccess) {
                    context.startActivity(AccessibilityGate.settingsIntent())
                }
            }

            SettingsSection("About", "06") {
                AboutCard()
            }
            Spacer(Modifier.height(24.dp + bottomOverlayPadding))
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, number: String, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    RulingLabel(number, title)
    Spacer(Modifier.height(4.dp))
    LiquidGlassGroup(content = content)
    Spacer(Modifier.height(4.dp))
}

@Composable
private fun SettingSwitchRow(title: String, detail: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = OnSurfaceLight)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim)
        }
        AppSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SliderSetting(
    title: String,
    detail: String,
    value: Float,
    startLabel: String,
    endLabel: String,
    onValueChange: (Float) -> Unit,
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = OnSurfaceLight)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim)
            }
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelLarge, color = BrandViolet)
        }
        AppSlider(value = value, onValueChange = onValueChange)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(startLabel, style = MaterialTheme.typography.labelSmall, color = OnSurfaceDim)
            Text(endLabel, style = MaterialTheme.typography.labelSmall, color = OnSurfaceDim)
        }
    }
}

@Composable
private fun AboutCard() {
    val context = LocalContext.current
    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.foundation.layout.Box(
                Modifier.size(56.dp).clip(MaterialTheme.shapes.large).background(BrandVioletSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.School, contentDescription = null, tint = BrandViolet, modifier = Modifier.size(28.dp))
            }
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text("DeutschLock", style = MaterialTheme.typography.titleLarge, color = OnSurfaceLight)
                Text("Focus well. Learn a little German.", style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim)
            }
        }
        Text(
            "Build healthier screen-time habits with thoughtful app limits and quick German practice.",
            style = MaterialTheme.typography.bodyMedium,
            color = OnSurfaceDim,
            modifier = Modifier.padding(top = 12.dp),
        )
        Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Shield, contentDescription = null, tint = BrandViolet, modifier = Modifier.size(18.dp))
            Text(
                "Your choices, limits and progress stay on this device.",
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceDim,
                modifier = Modifier.padding(start = 8.dp),
            )
        }
        Hairline(Modifier.padding(vertical = 12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Made by Oussama Hattan", style = MaterialTheme.typography.titleSmall, color = OnSurfaceLight)
                Text("Version ${com.deutschlock.app.BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ProfileButton("LinkedIn", Icons.Rounded.WorkOutline, "https://www.linkedin.com/in/H-Oussama/", Modifier.weight(1f))
            ProfileButton("GitHub", Icons.Rounded.Code, "https://github.com/H-Ossama", Modifier.weight(1f))
        }
    }
}

@Composable
private fun ProfileButton(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, url: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    OutlinedButton(
        modifier = modifier,
        onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) },
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(label)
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
