package com.deutschlock.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.deutschlock.app.data.BlockedAppsStore
import com.deutschlock.app.data.QuestionBank
import com.deutschlock.app.ui.lock.LockScreen
import com.deutschlock.app.ui.quiz.QuizScreen
import com.deutschlock.app.ui.apps.AppPickerScreen
import com.deutschlock.app.ui.home.HomeScreen
import com.deutschlock.app.ui.limits.LimitsScreen
import com.deutschlock.app.ui.settings.SettingsScreen
import com.deutschlock.app.ui.stats.StatsScreen
import com.deutschlock.app.ui.theme.BackgroundDark
import com.deutschlock.app.ui.theme.BrandViolet
import com.deutschlock.app.ui.theme.DeutschLockTheme
import com.deutschlock.app.ui.theme.Hairline
import com.deutschlock.app.ui.theme.OnSurfaceDim
import com.deutschlock.app.ui.theme.SurfaceDark

private enum class Screen(val label: String) {
    Home("Today"), PickApps("Apps"), Limits("Limits"), Stats("Stats"), Settings("Settings"), LockPreview("Lock preview"), QuizPreview("Quiz preview"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = BlockedAppsStore(this)
        setContent {
            var darkTheme by remember { mutableStateOf(store.darkTheme) }
            SideEffect {
                WindowCompat.getInsetsController(window, window.decorView).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
            DeutschLockTheme(dark = darkTheme) {
                var screen by remember { mutableStateOf(Screen.Home) }
                BackHandler(enabled = screen != Screen.Home) { screen = Screen.Home }
                val expanded = LocalConfiguration.current.screenWidthDp >= 600
                val destinations = listOf(
                    Screen.Home to Icons.Filled.Home,
                    Screen.PickApps to Icons.Filled.Apps,
                    Screen.Limits to Icons.Filled.Tune,
                    Screen.Stats to Icons.Filled.BarChart,
                    Screen.Settings to Icons.Filled.Settings,
                )

                Scaffold(
                    containerColor = BackgroundDark,
                    bottomBar = {
                        if (!expanded && screen !in setOf(Screen.LockPreview, Screen.QuizPreview)) Column {
                            Hairline()
                            NavigationBar(
                                containerColor = SurfaceDark,
                                contentColor = OnSurfaceDim,
                                tonalElevation = 0.dp,
                            ) {
                                destinations.forEach { (destination, icon) ->
                                    val selected = screen == destination
                                    val markerWidth by animateDpAsState(
                                        targetValue = if (selected) 24.dp else 0.dp,
                                        animationSpec = tween(durationMillis = 180),
                                        label = "${destination.label} selection marker",
                                    )
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { screen = destination },
                                        icon = { Icon(icon, contentDescription = null) },
                                        label = {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(destination.label, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                                                Spacer(Modifier.height(3.dp))
                                                Box(
                                                    Modifier.width(markerWidth).height(2.dp).clip(CircleShape)
                                                        .background(if (selected) BrandViolet else Color.Transparent),
                                                )
                                            }
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = BrandViolet,
                                            selectedTextColor = BrandViolet,
                                            indicatorColor = Color.Transparent,
                                            unselectedIconColor = OnSurfaceDim,
                                            unselectedTextColor = OnSurfaceDim,
                                        ),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Row(Modifier.fillMaxSize().padding(innerPadding)) {
                        if (expanded && screen !in setOf(Screen.LockPreview, Screen.QuizPreview)) {
                            NavigationRail(containerColor = SurfaceDark, contentColor = OnSurfaceDim) {
                                destinations.forEach { (destination, icon) ->
                                    val selected = screen == destination
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { screen = destination },
                                        icon = { Icon(icon, contentDescription = null) },
                                        label = { Text(destination.label) },
                                        alwaysShowLabel = true,
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = BrandViolet,
                                            selectedTextColor = BrandViolet,
                                            indicatorColor = Color.Transparent,
                                            unselectedIconColor = OnSurfaceDim,
                                            unselectedTextColor = OnSurfaceDim,
                                        ),
                                    )
                                }
                            }
                        }
                        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                            Box(Modifier.fillMaxSize().widthIn(max = 840.dp)) {
                            when (screen) {
                                Screen.Home -> HomeScreen(
                                    store = store,
                                    onPickApps = { screen = Screen.PickApps },
                                    onEditLimits = { screen = Screen.Limits },
                                    onOpenStats = { screen = Screen.Stats },
                                    onTestLock = { screen = Screen.LockPreview },
                                )
                                Screen.PickApps -> AppPickerScreen(store = store, onDone = { screen = Screen.Home })
                                Screen.Limits -> LimitsScreen(store = store, onDone = { screen = Screen.Home }, onPickApps = { screen = Screen.PickApps })
                                Screen.Stats -> StatsScreen(store = store)
                                Screen.Settings -> SettingsScreen(store = store, onThemeChanged = { darkTheme = it })
                                Screen.LockPreview -> LockScreen(
                                    lockedPackage = store.blockedPackages.sorted().firstOrNull() ?: "com.android.settings",
                                    cooldownSeconds = 0,
                                    triesLeft = 3,
                                    previewMode = true,
                                    onTakeQuiz = { screen = Screen.QuizPreview },
                                    onGoHome = { screen = Screen.Home },
                                )
                                Screen.QuizPreview -> QuizScreen(
                                    questions = remember { QuestionBank(this@MainActivity).draw(level = store.quizLevel) },
                                    onPassed = { screen = Screen.Home },
                                    onFailed = { screen = Screen.Home },
                                )
                            }
                            }
                        }
                    }
                }
            }
        }
    }
}
