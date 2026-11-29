package com.deutschlock.app.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.deutschlock.app.data.BlockedAppsStore
import com.deutschlock.app.ui.locale.Text
import com.deutschlock.app.ui.theme.LiquidGlassBackdrop
import com.deutschlock.app.ui.theme.LiquidGlassSurface
import com.deutschlock.app.ui.theme.LocalLiquidGlass
import com.deutschlock.app.ui.theme.LocalLiquidGlassAmoled

private data class WelcomePage(
    val title: String,
    val body: String,
    val icon: ImageVector,
)

@Composable
fun WelcomeScreen(
    step: Int,
    language: String,
    darkTheme: Boolean,
    liquidGlass: Boolean,
    direction: String,
    onLanguage: (String) -> Unit,
    onTheme: (dark: Boolean, glass: Boolean) -> Unit,
    onDirection: (String) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
    onSkip: () -> Unit,
) {
    val glass = LocalLiquidGlass.current
    val darkCanvas = if (glass) LocalLiquidGlassAmoled.current else darkTheme
    val canvas = MaterialTheme.colorScheme.background
    val ink = MaterialTheme.colorScheme.onBackground
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    val accent = MaterialTheme.colorScheme.primary
    val shape = RoundedCornerShape(24.dp)

    Scaffold(containerColor = canvas) { insets ->
        Box(Modifier.fillMaxSize().background(canvas)) {
            if (glass) LiquidGlassBackdrop(Modifier.fillMaxSize(), dark = darkCanvas)
            WelcomeAmbient(accent = accent, dark = darkCanvas)

            Column(
                Modifier.fillMaxSize()
                    .padding(insets)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    StepProgress(step = step, accent = accent)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onSkip) {
                        Text("Skip", color = muted, fontWeight = FontWeight.Medium)
                    }
                }

                AnimatedContent(
                    targetState = step,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    transitionSpec = {
                        (fadeIn() + slideInHorizontally { it / 12 }) togetherWith
                            (fadeOut() + slideOutHorizontally { -it / 16 })
                    },
                    label = "Welcome step",
                ) { targetStep ->
                    val targetPage = when (targetStep) {
                        0 -> WelcomePage(
                            "Welcome to DeutschLock",
                            "Build a calmer screen-time routine, one small choice at a time.",
                            Icons.Rounded.AutoAwesome,
                        )
                        1 -> WelcomePage(
                            "Pick a look that feels comfortable.",
                            "Choose how DeutschLock looks. You can change this any time in Settings.",
                            Icons.Rounded.Palette,
                        )
                        else -> WelcomePage(
                            "Choose the direction for your short language quizzes.",
                            "Practice English words or German words. You can switch direction later.",
                            Icons.Rounded.Translate,
                        )
                    }
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 14.dp, bottom = 18.dp),
                        horizontalAlignment = Alignment.Start,
                    ) {
                        WelcomeIllustration(icon = targetPage.icon, accent = accent, dark = darkCanvas, glass = glass)
                        Spacer(Modifier.height(27.dp))
                        Text(
                            targetPage.title,
                            color = ink,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.35).sp,
                        )
                        Spacer(Modifier.height(9.dp))
                        Text(targetPage.body, color = muted, style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(25.dp))

                        when (targetStep) {
                            0 -> {
                                Text("Choose the app language.", color = ink, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    LanguageOption(
                                        label = "English",
                                        languageCode = "EN",
                                        selected = language == BlockedAppsStore.LANGUAGE_ENGLISH,
                                        accent = accent,
                                        glass = glass,
                                        dark = darkCanvas,
                                        modifier = Modifier.weight(1f),
                                    ) { onLanguage(BlockedAppsStore.LANGUAGE_ENGLISH) }
                                    LanguageOption(
                                        label = "العربية",
                                        languageCode = "ع",
                                        selected = language == BlockedAppsStore.LANGUAGE_ARABIC,
                                        accent = accent,
                                        glass = glass,
                                        dark = darkCanvas,
                                        modifier = Modifier.weight(1f),
                                    ) { onLanguage(BlockedAppsStore.LANGUAGE_ARABIC) }
                                }
                            }
                            1 -> {
                                Text("Theme", color = ink, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                                    ThemeOption(
                                        label = "Light", icon = Icons.Rounded.LightMode,
                                        selected = !liquidGlass && !darkTheme, accent = accent,
                                        glass = glass, dark = darkCanvas, modifier = Modifier.weight(1f),
                                    ) { onTheme(false, false) }
                                    ThemeOption(
                                        label = "Dark", icon = Icons.Rounded.DarkMode,
                                        selected = !liquidGlass && darkTheme, accent = accent,
                                        glass = glass, dark = darkCanvas, modifier = Modifier.weight(1f),
                                    ) { onTheme(true, false) }
                                    ThemeOption(
                                        label = "Glass", icon = Icons.Rounded.AutoAwesome,
                                        selected = liquidGlass, accent = accent,
                                        glass = glass, dark = darkCanvas, modifier = Modifier.weight(1f),
                                    ) { onTheme(darkTheme, true) }
                                }
                            }
                            else -> {
                                Text("Quiz direction", color = ink, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(10.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                    DirectionOption(
                                        label = "English to German",
                                        detail = "Practice German words from English prompts.",
                                        value = BlockedAppsStore.DIRECTION_ENG_TO_DEU,
                                        selected = direction,
                                        accent = accent,
                                        glass = glass,
                                        dark = darkCanvas,
                                        icon = Icons.Rounded.Translate,
                                        onSelect = onDirection,
                                    )
                                    DirectionOption(
                                        label = "German to English",
                                        detail = "Practice English words from German prompts.",
                                        value = BlockedAppsStore.DIRECTION_DEU_TO_ENG,
                                        selected = direction,
                                        accent = accent,
                                        glass = glass,
                                        dark = darkCanvas,
                                        icon = Icons.Rounded.Language,
                                        onSelect = onDirection,
                                    )
                                }
                            }
                        }
                    }
                }

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (step > 0) {
                        OutlinedButton(
                            onClick = onBack,
                            modifier = Modifier.heightIn(min = 54.dp),
                            shape = RoundedCornerShape(18.dp),
                        ) {
                            Text("Back", fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Button(
                        onClick = onContinue,
                        modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = if (glass) 2.dp else 0.dp, pressedElevation = 0.dp),
                    ) {
                        Text(if (step == 2) "Finish setup" else "Next", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            if (step == 2) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepProgress(step: Int, accent: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(3) { index ->
            val selected = index == step
            val width by animateDpAsState(
                targetValue = if (selected) 26.dp else 7.dp,
                animationSpec = spring(stiffness = 500f),
                label = "Welcome progress $index",
            )
            Box(
                Modifier.width(width).height(7.dp).clip(CircleShape)
                    .background(if (index <= step) accent else MaterialTheme.colorScheme.outlineVariant),
            )
        }
    }
}

@Composable
private fun WelcomeIllustration(icon: ImageVector, accent: Color, dark: Boolean, glass: Boolean) {
    val frame = RoundedCornerShape(30.dp)
    Box(Modifier.fillMaxWidth().height(158.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val center = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.55f)
            drawCircle(
                Brush.radialGradient(
                    listOf(accent.copy(alpha = if (dark) 0.16f else 0.12f), accent.copy(alpha = 0.035f), Color.Transparent),
                    center = center,
                    radius = size.minDimension * 0.55f,
                ),
                radius = size.minDimension * 0.55f,
                center = center,
            )
        }
        Box(
            Modifier.size(112.dp).then(
                if (glass) Modifier.shadow(18.dp, frame, ambientColor = accent.copy(alpha = 0.12f), spotColor = accent.copy(alpha = 0.12f))
                else Modifier,
            ),
            contentAlignment = Alignment.Center,
        ) {
            if (glass) {
                LiquidGlassSurface(Modifier.fillMaxSize(), frame, dark) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(46.dp))
                    }
                }
            } else {
                Box(
                    Modifier.fillMaxSize().clip(frame).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(46.dp))
                }
            }
        }
        FloatingSymbol(
            modifier = Modifier.align(Alignment.BottomCenter).padding(start = 122.dp, bottom = 7.dp),
            icon = Icons.Rounded.Language,
            accent = accent,
            glass = glass,
            dark = dark,
        )
        FloatingSymbol(
            modifier = Modifier.align(Alignment.TopCenter).padding(end = 132.dp, top = 8.dp),
            icon = Icons.Rounded.Palette,
            accent = accent,
            glass = glass,
            dark = dark,
        )
    }
}

@Composable
private fun FloatingSymbol(modifier: Modifier, icon: ImageVector, accent: Color, glass: Boolean, dark: Boolean) {
    val shape = CircleShape
    Box(modifier.size(42.dp), contentAlignment = Alignment.Center) {
        if (glass) {
            LiquidGlassSurface(Modifier.fillMaxSize(), shape, dark) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                }
            }
        } else {
            Box(
                Modifier.fillMaxSize().clip(shape).background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun LanguageOption(
    label: String,
    languageCode: String,
    selected: Boolean,
    accent: Color,
    glass: Boolean,
    dark: Boolean,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val outline = if (selected) accent.copy(alpha = 0.78f) else MaterialTheme.colorScheme.outlineVariant
    Box(modifier.heightIn(min = 62.dp).selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)) {
        if (glass) {
            LiquidGlassSurface(Modifier.fillMaxSize(), shape, dark) {
                LanguageOptionContent(label, languageCode, selected, accent, modifier = Modifier.fillMaxSize().padding(horizontal = 13.dp))
            }
        } else {
            Box(
                Modifier.fillMaxSize().clip(shape).background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, outline, shape),
            ) {
                LanguageOptionContent(label, languageCode, selected, accent, modifier = Modifier.fillMaxSize().padding(horizontal = 13.dp))
            }
        }
        if (selected) SelectionMark(accent, Modifier.align(Alignment.TopEnd).padding(7.dp))
    }
}

@Composable
private fun LanguageOptionContent(
    label: String,
    languageCode: String,
    selected: Boolean,
    accent: Color,
    modifier: Modifier,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(accent.copy(alpha = 0.11f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(languageCode, color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.width(10.dp))
        Text(label, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
    }
}

@Composable
private fun ThemeOption(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    glass: Boolean,
    dark: Boolean,
    modifier: Modifier = Modifier,
    onSelect: () -> Unit,
) {
    val shape = RoundedCornerShape(18.dp)
    val outline = if (selected) accent.copy(alpha = 0.78f) else MaterialTheme.colorScheme.outlineVariant
    val tile = Modifier.size(52.dp).clip(RoundedCornerShape(15.dp)).background(
        if (selected) accent.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (glass) 0.72f else 1f),
    )
    Box(modifier.heightIn(min = 104.dp).selectable(selected = selected, role = Role.RadioButton, onClick = onSelect)) {
        if (glass) {
            LiquidGlassSurface(Modifier.fillMaxSize(), shape, dark) {
                ThemeOptionContent(label, icon, selected, accent, tile, Modifier.fillMaxSize().padding(9.dp))
            }
        } else {
            Box(Modifier.fillMaxSize().clip(shape).background(MaterialTheme.colorScheme.surface).border(1.dp, outline, shape)) {
                ThemeOptionContent(label, icon, selected, accent, tile, Modifier.fillMaxSize().padding(9.dp))
            }
        }
        if (selected) SelectionMark(accent, Modifier.align(Alignment.TopEnd).padding(6.dp))
    }
}

@Composable
private fun ThemeOptionContent(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    tile: Modifier,
    modifier: Modifier,
) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(tile, contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(23.dp))
        }
        Spacer(Modifier.height(7.dp))
        Text(label, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
    }
}

@Composable
private fun DirectionOption(
    label: String,
    detail: String,
    value: String,
    selected: String,
    accent: Color,
    glass: Boolean,
    dark: Boolean,
    icon: ImageVector,
    onSelect: (String) -> Unit,
) {
    val active = selected == value
    val shape = RoundedCornerShape(18.dp)
    val outline = if (active) accent.copy(alpha = 0.78f) else MaterialTheme.colorScheme.outlineVariant
    Box(Modifier.fillMaxWidth().heightIn(min = 80.dp).selectable(selected = active, role = Role.RadioButton, onClick = { onSelect(value) })) {
        if (glass) {
            LiquidGlassSurface(Modifier.fillMaxSize(), shape, dark) {
                DirectionOptionContent(label, detail, active, accent, icon, Modifier.fillMaxSize().padding(horizontal = 14.dp))
            }
        } else {
            Box(Modifier.fillMaxSize().clip(shape).background(MaterialTheme.colorScheme.surface).border(1.dp, outline, shape)) {
                DirectionOptionContent(label, detail, active, accent, icon, Modifier.fillMaxSize().padding(horizontal = 14.dp))
            }
        }
        if (active) SelectionMark(accent, Modifier.align(Alignment.TopEnd).padding(6.dp))
    }
}

@Composable
private fun DirectionOptionContent(
    label: String,
    detail: String,
    active: Boolean,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = 0.11f)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 12.dp)) {
            Text(label, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleSmall, fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium)
            Text(detail, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 3.dp))
        }
        Icon(
            if (active) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = if (active) "Selected" else null,
            tint = if (active) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(19.dp),
        )
    }
}

@Composable
private fun SelectionMark(accent: Color, modifier: Modifier = Modifier) {
    Box(modifier.size(19.dp).clip(CircleShape).background(accent), contentAlignment = Alignment.Center) {
        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
    }
}

@Composable
private fun WelcomeAmbient(accent: Color, dark: Boolean) {
    Canvas(Modifier.fillMaxSize()) {
        val position = androidx.compose.ui.geometry.Offset(size.width * 0.52f, size.height * 0.30f)
        val alpha = if (dark) 0.10f else 0.075f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = alpha), accent.copy(alpha = alpha * 0.28f), Color.Transparent),
                center = position,
                radius = size.width * 0.72f,
            ),
            radius = size.width * 0.72f,
            center = position,
        )
    }
}
