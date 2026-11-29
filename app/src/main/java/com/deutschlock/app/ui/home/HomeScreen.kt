package com.deutschlock.app.ui.home

import android.content.pm.PackageManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.deutschlock.app.data.BlockedAppsStore
import com.deutschlock.app.data.UnlockManager
import com.deutschlock.app.sleep.SleepLogic
import com.deutschlock.app.ui.theme.BackgroundDark
import com.deutschlock.app.ui.theme.AppSwitch
import com.deutschlock.app.ui.theme.BrandViolet
import com.deutschlock.app.ui.theme.Hairline
import com.deutschlock.app.ui.theme.LiquidGlassGroup
import com.deutschlock.app.ui.theme.LocalLiquidGlass
import com.deutschlock.app.ui.theme.OnSurfaceDim
import com.deutschlock.app.ui.theme.OnSurfaceLight
import com.deutschlock.app.ui.theme.SurfaceElevated
import com.deutschlock.app.ui.theme.SurfaceDark
import com.deutschlock.app.ui.theme.TimerAmber
import com.deutschlock.app.ui.theme.TimerGreen
import com.deutschlock.app.ui.theme.TimerRed
import com.deutschlock.app.ui.theme.VerticalRail
import com.deutschlock.app.usage.UsageDisplay
import com.deutschlock.app.usage.UsageTracker
import com.deutschlock.app.util.AccessibilityGate
import com.deutschlock.app.util.rememberAppIcon
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class BlockedAppRow(
    val packageName: String,
    val label: String,
    val minutesUsed: Int,
    val dailyLimitMinutes: Int,
    val unlocked: Boolean,
    val unlockMinutesLeft: Int,
)

private const val USAGE_REFRESH_MS = 30_000L
private const val MOTION_MS = 220

@Composable
fun HomeScreen(
    store: BlockedAppsStore,
    onPickApps: () -> Unit,
    onEditLimits: () -> Unit,
    onOpenStats: () -> Unit,
    onTestLock: () -> Unit,
    bottomOverlayPadding: Dp = 0.dp,
) {
    val context = LocalContext.current
    var refreshTick by remember { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) refreshTick++
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(USAGE_REFRESH_MS)
            refreshTick++
        }
    }

    val hasUsageAccess = remember(refreshTick) { UsageTracker.hasUsageAccess(context) }
    val hasAccessibility = remember(refreshTick) { AccessibilityGate.isServiceEnabled(context) }
    val quizLevel = remember(refreshTick) { store.quizLevel }
    val rowsState by produceState<List<BlockedAppRow>?>(null, refreshTick, store.blockedPackages) {
        val packages = store.blockedPackages
        value = withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val unlocks = UnlockManager(context)
            packages.map { packageName ->
                val label = try {
                    pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
                } catch (_: PackageManager.NameNotFoundException) {
                    packageName
                }
                val unlocked = unlocks.isUnlocked(packageName)
                BlockedAppRow(
                    packageName = packageName,
                    label = label,
                    minutesUsed = UsageTracker.minutesUsedToday(context, packageName),
                    dailyLimitMinutes = store.dailyLimitMinutes(packageName),
                    unlocked = unlocked,
                    unlockMinutesLeft = if (unlocked) (unlocks.remainingSeconds(packageName) / 60).toInt() + 1 else 0,
                )
            }.sortedBy { it.label.lowercase() }
        }
    }
    val rows = rowsState.orEmpty()
    val totalLimit = rows.sumOf { it.dailyLimitMinutes }
    val totalUsed = rows.sumOf { it.minutesUsed }
    val totalFraction = if (totalLimit > 0) (totalUsed.toFloat() / totalLimit).coerceIn(0f, 1f) else 0f
    val isOver = UsageDisplay.isOver(totalUsed, totalLimit)
    val reachedLimit = totalLimit > 0 && totalUsed == totalLimit

    Scaffold(containerColor = BackgroundDark) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 22.dp),
            contentPadding = PaddingValues(bottom = bottomOverlayPadding),
            verticalArrangement = Arrangement.spacedBy(0.dp),
        ) {
            item {
                Row(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Today", style = MaterialTheme.typography.headlineMedium, color = OnSurfaceLight)
                        Text(SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()), style = MaterialTheme.typography.bodyMedium, color = OnSurfaceDim)
                    }
                    TextButton(onClick = onTestLock, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text("Preview lock", color = BrandViolet)
                    }
                }
                Hairline()
                Spacer(Modifier.height(18.dp))

                LiquidGlassGroup {
                Text("Your app time", style = MaterialTheme.typography.titleMedium, color = OnSurfaceDim, modifier = Modifier.padding(top = 12.dp))
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        AnimatedContent(
                            targetState = totalUsed,
                            transitionSpec = { fadeIn(tween(MOTION_MS)) togetherWith fadeOut(tween(MOTION_MS / 2)) },
                            label = "Today's used minutes",
                        ) { minutes ->
                            Text("$minutes min", style = MaterialTheme.typography.headlineLarge, color = when {
                                isOver -> TimerRed
                                reachedLimit -> TimerAmber
                                else -> OnSurfaceLight
                            }, fontWeight = FontWeight.Medium)
                        }
                        Text(
                            if (rowsState == null) "Updating activity…"
                            else if (totalLimit == 0) "Choose apps to start tracking"
                            else "used across ${rows.size} ${if (rows.size == 1) "app" else "apps"} · ${UsageDisplay.percentOfLimit(totalUsed, totalLimit)}% of daily limits",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceDim,
                        )
                    }
                    VerticalRail(Modifier.height(48.dp))
                    Column(Modifier.width(94.dp).padding(start = 12.dp), horizontalAlignment = Alignment.End) {
                        Text(
                            when {
                                totalLimit == 0 -> "—"
                                isOver -> "${totalUsed - totalLimit}"
                                else -> "${totalLimit - totalUsed}"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (isOver) TimerRed else BrandViolet,
                            fontWeight = FontWeight.Medium,
                        )
                        Text(if (isOver) "MIN OVER" else "MIN LEFT", style = MaterialTheme.typography.labelSmall, color = OnSurfaceDim)
                    }
                }
                Spacer(Modifier.height(8.dp))
                UsageMeasure(fraction = totalFraction, over = isOver, atLimit = reachedLimit)
                Spacer(Modifier.height(12.dp))
                BlockingStatus(hasAccessibility && hasUsageAccess, rows.size)
                AnimatedVisibility(
                    visible = !hasUsageAccess || !hasAccessibility,
                    enter = fadeIn(tween(MOTION_MS)) + expandVertically(tween(MOTION_MS)),
                    exit = fadeOut(tween(MOTION_MS / 2)) + shrinkVertically(tween(MOTION_MS / 2)),
                ) {
                    Column {
                        if (!hasUsageAccess) {
                            PermissionNotice(
                                title = "Allow usage access",
                                detail = "Needed to measure app time.",
                                action = "Grant access",
                                onClick = { context.startActivity(UsageTracker.usageAccessSettingsIntent()) },
                            )
                        }
                        if (!hasAccessibility) {
                            PermissionNotice(
                                title = "Turn on app blocking",
                                detail = "Needed to enforce your limits.",
                                action = "Open settings",
                                onClick = { context.startActivity(AccessibilityGate.settingsIntent()) },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                }
                Spacer(Modifier.height(24.dp))
                Hairline()
                Spacer(Modifier.height(16.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Your apps", style = MaterialTheme.typography.headlineSmall, color = OnSurfaceLight)
                        Text("Daily use compared with each limit", style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim)
                    }
                    TextButton(onClick = onPickApps, modifier = Modifier.heightIn(min = 48.dp)) { Text("Edit apps", color = BrandViolet) }
                }
                if (rows.isEmpty()) EmptyApps(onPickApps)
            }

            items(rows, key = { it.packageName }) { app ->
                HomeAppRow(app, onClick = onEditLimits)
            }

            item {
                Spacer(Modifier.height(22.dp))
                Hairline()
                Spacer(Modifier.height(20.dp))
                Text("German practice", style = MaterialTheme.typography.headlineSmall, color = OnSurfaceLight)
                Text("Choose the level for your lock-screen questions.", style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim, modifier = Modifier.padding(top = 4.dp, bottom = 8.dp))
                QuizLevelRow(selected = quizLevel, onSelect = { store.quizLevel = it; refreshTick++ })
                Spacer(Modifier.height(16.dp))
                Hairline()
                Spacer(Modifier.height(16.dp))
                SleepModeSection(store, refreshTick) { refreshTick++ }
                Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Weekly patterns", style = MaterialTheme.typography.titleMedium, color = OnSurfaceLight)
                        Text("App use and German progress", style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim)
                    }
                    TextButton(onClick = onOpenStats, modifier = Modifier.heightIn(min = 48.dp)) { Text("Open stats", color = BrandViolet) }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun UsageMeasure(fraction: Float, over: Boolean, atLimit: Boolean) {
    val animatedFraction by animateFloatAsState(
        targetValue = fraction,
        animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
        label = "Daily usage progress",
    )
    val trackColor = SurfaceElevated
    val activeColor = when {
        over -> TimerRed
        atLimit -> TimerAmber
        else -> BrandViolet
    }
    Canvas(Modifier.fillMaxWidth().height(24.dp)) {
        val centerY = size.height / 2f
        drawLine(trackColor, androidx.compose.ui.geometry.Offset(0f, centerY), androidx.compose.ui.geometry.Offset(size.width, centerY), strokeWidth = 3.dp.toPx())
        val fill = size.width * animatedFraction
        if (fill > 0f) drawLine(activeColor, androidx.compose.ui.geometry.Offset(0f, centerY), androidx.compose.ui.geometry.Offset(fill, centerY), strokeWidth = 3.dp.toPx())
        if (fraction > 0f) drawLine(activeColor, androidx.compose.ui.geometry.Offset(fill, centerY - 7.dp.toPx()), androidx.compose.ui.geometry.Offset(fill, centerY + 7.dp.toPx()), strokeWidth = 1.dp.toPx())
    }
}

@Composable
private fun BlockingStatus(active: Boolean, appCount: Int) {
    val color = if (active) TimerGreen else TimerAmber
    Row(Modifier.fillMaxWidth().heightIn(min = 40.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(9.dp).background(color, CircleShape))
        Spacer(Modifier.width(9.dp))
        AnimatedContent(
            targetState = active,
            transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(100)) },
            label = "Blocking readiness",
            modifier = Modifier.weight(1f),
        ) { isActive ->
            Text(if (isActive) "Blocking is active" else "Blocking needs setup", style = MaterialTheme.typography.titleSmall, color = color)
        }
        Text("$appCount ${if (appCount == 1) "app" else "apps"}", style = MaterialTheme.typography.labelMedium, color = OnSurfaceDim)
    }
}

@Composable
private fun PermissionNotice(title: String, detail: String, action: String, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = OnSurfaceLight)
            Text(detail, style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim)
        }
        TextButton(onClick = onClick, modifier = Modifier.heightIn(min = 48.dp)) { Text(action, color = BrandViolet) }
    }
}

@Composable
private fun EmptyApps(onPickApps: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
        Text("Choose apps to see their daily use and set limits.", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceDim)
        Spacer(Modifier.height(10.dp))
        Button(onClick = onPickApps, colors = ButtonDefaults.buttonColors(containerColor = BrandViolet)) { Text("Choose apps") }
    }
}

@Composable
private fun HomeAppRow(app: BlockedAppRow, onClick: () -> Unit) {
    val over = UsageDisplay.isOver(app.minutesUsed, app.dailyLimitMinutes)
    val atLimit = !over && app.minutesUsed >= app.dailyLimitMinutes
    val status = UsageDisplay.appStatus(app.minutesUsed, app.dailyLimitMinutes, app.unlocked, app.unlockMinutesLeft, UnlockManager.UNLOCK_MINUTES)
    val fraction = (app.minutesUsed.toFloat() / app.dailyLimitMinutes.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedFraction by animateFloatAsState(fraction, tween(280, easing = FastOutSlowInEasing), label = "${app.label} daily limit")
    val statusColor = when {
        app.unlocked -> TimerGreen
        over -> TimerRed
        atLimit -> TimerAmber
        else -> OnSurfaceDim
    }

    Column(
        Modifier.fillMaxWidth()
            .then(if (LocalLiquidGlass.current) Modifier.clip(MaterialTheme.shapes.large).background(SurfaceDark).padding(horizontal = 12.dp) else Modifier)
            .clickable(role = Role.Button, onClickLabel = "Edit ${app.label} limit", onClick = onClick)
            .padding(vertical = 8.dp),
    ) {
        Row(Modifier.heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
            val icon = rememberAppIcon(app.packageName)
            if (icon != null) Image(icon, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.size(36.dp).clip(MaterialTheme.shapes.small))
            else Box(Modifier.size(36.dp).background(SurfaceElevated, MaterialTheme.shapes.small), contentAlignment = Alignment.Center) {
                Text(app.label.take(1), color = BrandViolet, style = MaterialTheme.typography.titleMedium)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f).padding(end = 6.dp)) {
                Text(app.label, style = MaterialTheme.typography.titleSmall, color = OnSurfaceLight, maxLines = 1)
                AnimatedContent(
                    targetState = status,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(100)) },
                    label = "${app.label} limit status",
                ) { currentStatus ->
                    Text(currentStatus, style = MaterialTheme.typography.bodySmall, color = statusColor, maxLines = 2)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("${app.minutesUsed} / ${app.dailyLimitMinutes}", style = MaterialTheme.typography.titleSmall, color = if (over) TimerRed else OnSurfaceLight, fontWeight = FontWeight.SemiBold)
                Text("MIN USED / LIMIT", style = MaterialTheme.typography.labelSmall, color = OnSurfaceDim, textAlign = TextAlign.End)
            }
        }
        Spacer(Modifier.height(7.dp))
        Box(Modifier.fillMaxWidth().height(5.dp).clip(CircleShape).background(SurfaceElevated)) {
            if (animatedFraction > 0f) {
                Box(Modifier.fillMaxWidth(animatedFraction).height(5.dp).background(if (over || atLimit) statusColor else BrandViolet, CircleShape))
            }
        }
    }
    Hairline()
}

@Composable
private fun QuizLevelRow(selected: String, onSelect: (String) -> Unit) {
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(BlockedAppsStore.LEVEL_A1 to "A1", BlockedAppsStore.LEVEL_A2 to "A2", BlockedAppsStore.LEVEL_MIX to "Mixed").forEach { (level, label) ->
            FilterChip(selected = selected == level, onClick = { onSelect(level) }, label = { Text(label) })
        }
    }
}

@Composable
private fun SleepModeSection(store: BlockedAppsStore, refreshTick: Int, onChanged: () -> Unit) {
    val enabled = remember(refreshTick) { store.sleepEnabled }
    val start = remember(refreshTick) { store.sleepStartMinutes }
    val end = remember(refreshTick) { store.sleepEndMinutes }
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("Sleep hours", style = MaterialTheme.typography.titleMedium, color = OnSurfaceLight)
            Text(if (enabled) "${SleepLogic.formatTime(start)} to ${SleepLogic.formatTime(end)} · quizzes paused" else "Optional quiet hours, with quizzes paused", style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim)
        }
        AppSwitch(checked = enabled, onCheckedChange = { store.sleepEnabled = it; onChanged() })
    }
    AnimatedVisibility(
        visible = enabled,
        enter = fadeIn(tween(MOTION_MS)) + expandVertically(tween(MOTION_MS)),
        exit = fadeOut(tween(MOTION_MS / 2)) + shrinkVertically(tween(MOTION_MS / 2)),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth().padding(top = 8.dp)) {
            if (maxWidth < 390.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TimeStepper("From", start) { store.sleepStartMinutes = it; onChanged() }
                    TimeStepper("Until", end) { store.sleepEndMinutes = it; onChanged() }
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    TimeStepper("From", start) { store.sleepStartMinutes = it; onChanged() }
                    TimeStepper("Until", end) { store.sleepEndMinutes = it; onChanged() }
                }
            }
        }
    }
}

@Composable
private fun TimeStepper(label: String, minutes: Int, onStep: (Int) -> Unit) {
    Row(Modifier.heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = OnSurfaceDim)
        Spacer(Modifier.width(8.dp))
        androidx.compose.material3.OutlinedButton(onClick = { onStep(SleepLogic.step(minutes, -SleepLogic.STEP_MINUTES)) }) { Text("−") }
        AnimatedContent(
            targetState = SleepLogic.formatTime(minutes),
            transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(100)) },
            label = "$label sleep time",
        ) { time ->
            Text(time, style = MaterialTheme.typography.titleMedium, color = OnSurfaceLight, modifier = Modifier.padding(horizontal = 8.dp))
        }
        androidx.compose.material3.OutlinedButton(onClick = { onStep(SleepLogic.step(minutes, SleepLogic.STEP_MINUTES)) }) { Text("+") }
    }
}
