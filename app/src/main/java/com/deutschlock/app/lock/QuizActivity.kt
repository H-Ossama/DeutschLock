package com.deutschlock.app.lock

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.background
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import com.deutschlock.app.data.BlockedAppsStore
import com.deutschlock.app.data.FrictionManager
import com.deutschlock.app.data.QuestionBank
import com.deutschlock.app.data.QuizStatsStore
import com.deutschlock.app.data.RecentQuestionsStore
import com.deutschlock.app.data.UnlockManager
import com.deutschlock.app.data.WrongAnswersStore
import com.deutschlock.app.widget.DeutschLockWidgetProvider
import com.deutschlock.app.ui.quiz.QuizScreen
import com.deutschlock.app.ui.theme.DeutschLockTheme
import com.deutschlock.app.ui.theme.BackgroundDark
import com.deutschlock.app.ui.theme.LiquidGlassBackdrop
import com.deutschlock.app.ui.theme.LocalLiquidGlass
import com.deutschlock.app.ui.theme.LocalLiquidGlassAmoled
import com.deutschlock.app.ui.theme.LocalLiquidGlassBackdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

/**
 * The German quiz that earns unlock time.
 * Pass: grants 15 minutes and opens the locked app.
 * Fail: starts a 10-minute cooldown and returns to the lock screen.
 * Each start counts toward the hourly try limit.
 * Questions come from the level chosen on Home; recently asked questions
 * are avoided, and previously missed ones come back until they stick.
 */
class QuizActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val lockedPackage = intent.getStringExtra(LockActivity.EXTRA_LOCKED_PACKAGE).orEmpty()
        val friction = FrictionManager(this)
        if (!friction.canStartQuiz()) {
            // Cooldown or hourly try limit hit; go back to the lock.
            finish()
            return
        }
        friction.recordQuizAttempt()
        val initialStore = BlockedAppsStore(this)
        com.deutschlock.app.ui.locale.AppLanguage.update(initialStore.appLanguage)
        val level = when (initialStore.quizLevel) {
            BlockedAppsStore.LEVEL_A1 -> BlockedAppsStore.LEVEL_A1
            BlockedAppsStore.LEVEL_A2 -> BlockedAppsStore.LEVEL_A2
            else -> null
        }
        val recent = RecentQuestionsStore(this)
        val wrong = WrongAnswersStore(this)
        val questions = QuestionBank(this).draw(
            level = level,
            recentIds = recent.recentIds().toSet(),
            dueWrongIds = wrong.dueIds(),
            direction = initialStore.quizDirection,
        )
        recent.record(questions.map { it.id })
        val unlocks = UnlockManager(this)
        val stats = QuizStatsStore(this)
        var correctIds = mutableListOf<Int>()
        var answeredCount = 0
        var correctCount = 0

        fun recordFinished(passed: Boolean) {
            stats.recordQuiz(passed, correctCount, answeredCount, correctIds)
            DeutschLockWidgetProvider.refreshAll(this)
        }
        setContent {
            val store = initialStore
            CompositionLocalProvider(LocalLayoutDirection provides if (com.deutschlock.app.ui.locale.AppLanguage.isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr) {
            DeutschLockTheme(
                dark = store.darkTheme,
                liquidGlass = store.liquidGlassTheme,
                amoled = store.liquidGlassAmoled,
                glassFrost = store.liquidGlassFrost,
                glassDistortion = store.liquidGlassDistortion,
            ) {
                SideEffect {
                    val isDarkCanvas = if (store.liquidGlassTheme) store.liquidGlassAmoled else store.darkTheme
                    WindowCompat.getInsetsController(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !isDarkCanvas
                        isAppearanceLightNavigationBars = !isDarkCanvas
                    }
                }
                val backdrop = rememberLayerBackdrop()
                CompositionLocalProvider(LocalLiquidGlassBackdrop provides backdrop) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .layerBackdrop(backdrop)
                            .background(BackgroundDark)
                            .statusBarsPadding(),
                    ) {
                        if (LocalLiquidGlass.current) {
                            LiquidGlassBackdrop(dark = LocalLiquidGlassAmoled.current)
                        }
                        QuizScreen(
                        questions = questions,
                        direction = store.quizDirection,
                        onPassed = {
                            recordFinished(passed = true)
                            unlocks.grantUnlock(lockedPackage)
                            friction.recordPassedQuiz()
                            openLockedApp(lockedPackage)
                        },
                        onFailed = {
                            recordFinished(passed = false)
                            friction.recordFailedQuiz()
                            finish()
                        },
                        onQuestionResult = { question, correct ->
                            stats.recordAnswer(question.id, correct)
                            answeredCount++
                            if (correct) {
                                correctCount++
                                correctIds.add(question.id)
                            }
                            wrong.record(question.id, correct)
                            DeutschLockWidgetProvider.refreshAll(this@QuizActivity)
                        },
                        )
                    }
                }
            }
            }
        }
    }

    private fun openLockedApp(packageName: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) {
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launch)
        }
        finish()
    }
}
