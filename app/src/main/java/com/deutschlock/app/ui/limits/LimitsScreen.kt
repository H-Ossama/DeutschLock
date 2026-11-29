package com.deutschlock.app.ui.limits

import android.content.pm.PackageManager
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.deutschlock.app.data.BlockedAppsStore
import com.deutschlock.app.ui.theme.BackgroundDark
import com.deutschlock.app.ui.theme.BrandViolet
import com.deutschlock.app.ui.theme.Hairline
import com.deutschlock.app.ui.theme.LocalLiquidGlass
import com.deutschlock.app.ui.theme.OnSurfaceDim
import com.deutschlock.app.ui.theme.OnSurfaceLight
import com.deutschlock.app.ui.theme.RulingLabel
import com.deutschlock.app.ui.theme.SurfaceDark
import com.deutschlock.app.ui.theme.TimerRed
import com.deutschlock.app.ui.theme.VerticalRail
import com.deutschlock.app.usage.UsageDisplay
import com.deutschlock.app.usage.UsageTracker
import com.deutschlock.app.util.rememberAppIcon

@Composable
fun LimitsScreen(
    store: BlockedAppsStore,
    onDone: () -> Unit,
    onPickApps: () -> Unit,
    onEditApp: (String) -> Unit,
    bottomOverlayPadding: Dp = 0.dp,
    appControlsRevision: Int = 0,
) {
    val context = LocalContext.current
    val pm = context.packageManager
    val blocked = store.blockedPackages.sorted()
    fun labelFor(packageName: String): String = try {
        pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
    } catch (e: PackageManager.NameNotFoundException) { packageName }

    Scaffold(containerColor = BackgroundDark) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding).padding(horizontal = 22.dp)) {
            Row(Modifier.fillMaxWidth().padding(top = 14.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Daily limits", style = MaterialTheme.typography.headlineSmall, color = OnSurfaceLight)
                    Text("Choose a daily allowance for each app", style = MaterialTheme.typography.bodyMedium, color = OnSurfaceDim)
                }
                TextButton(onClick = onPickApps) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = BrandViolet)
                    Text("Add app", color = BrandViolet)
                }
                TextButton(onClick = onDone) { Text("Done", color = BrandViolet) }
            }
            Hairline()
            Spacer(Modifier.height(14.dp))
            RulingLabel("01", "Time allowances")
            Spacer(Modifier.height(12.dp))
            if (blocked.isEmpty()) {
                Text("No apps selected yet. Open Apps to choose what you want to limit.", style = MaterialTheme.typography.bodyLarge, color = OnSurfaceDim, modifier = Modifier.padding(vertical = 16.dp))
            }
            LazyColumn(
                Modifier.weight(1f).then(
                    if (LocalLiquidGlass.current && blocked.isNotEmpty()) {
                        Modifier.clip(MaterialTheme.shapes.large).background(SurfaceDark).padding(horizontal = 12.dp)
                    } else Modifier
                ),
                contentPadding = PaddingValues(bottom = bottomOverlayPadding + if (LocalLiquidGlass.current) 8.dp else 0.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                items(blocked, key = { it }) { packageName ->
                    val limit = store.dailyLimitMinutes(packageName)
                    val splitCount = store.dailyLimitSplits(packageName)
                    val alertMinutes = store.limitAlertMinutes(packageName)
                    val usedToday = remember(packageName, appControlsRevision) { UsageTracker.minutesUsedToday(context, packageName) }
                    val over = UsageDisplay.isOver(usedToday, limit)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button, onClickLabel = "Edit ${labelFor(packageName)} controls") { onEditApp(packageName) }
                            .heightIn(min = 76.dp)
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val icon = rememberAppIcon(packageName)
                        if (icon != null) Image(icon, contentDescription = null, contentScale = ContentScale.Fit, modifier = Modifier.size(42.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(labelFor(packageName), style = MaterialTheme.typography.titleMedium, color = OnSurfaceLight)
                            Text(
                                when {
                                    over -> "$usedToday min used · over allowance"
                                    splitCount > 1 -> "$usedToday min used · $splitCount access windows"
                                    else -> "$usedToday min used today"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (over) TimerRed else OnSurfaceDim,
                            )
                            Text(
                                if (alertMinutes > 0) "Alert ${alertMinutes} min before limit" else "No advance alert",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceDim,
                            )
                        }
                        VerticalRail(Modifier.height(48.dp))
                        Column(Modifier.padding(start = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${limit}m", style = MaterialTheme.typography.titleMedium, color = OnSurfaceLight, fontWeight = FontWeight.SemiBold)
                            Text("PER DAY", style = MaterialTheme.typography.labelSmall, color = OnSurfaceDim, textAlign = TextAlign.Center)
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = OnSurfaceDim, modifier = Modifier.padding(start = 4.dp))
                    }
                    Hairline()
                }
            }
            if (blocked.isEmpty()) {
                Spacer(Modifier.height(10.dp))
                Hairline()
                Row(
                    Modifier.fillMaxWidth().padding(
                        top = 14.dp,
                        bottom = if (bottomOverlayPadding > 0.dp) bottomOverlayPadding else 14.dp,
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(if (blocked.isEmpty()) "Choose an app to set a limit" else "Add another app to your limits", style = MaterialTheme.typography.titleSmall, color = OnSurfaceLight)
                        Text("Each app gets its own daily allowance.", style = MaterialTheme.typography.bodySmall, color = OnSurfaceDim)
                    }
                    TextButton(onClick = onPickApps) { Text("Choose apps", color = BrandViolet) }
                }
            }
        }
    }
}
