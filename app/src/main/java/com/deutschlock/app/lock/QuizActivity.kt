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
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import com.deutschlock.app.data.BlockedAppsStore
import com.deutschlock.app.data.FrictionManager
import com.deutschlock.app.data.QuestionBank
import com.deutschlock.app.data.QuizStatsStore
import com.deutschlock.app.data.RecentQuestionsStore
import com.deutschlock.app.data.UnlockManager
import com.deutschlock.app.data.WrongAnswersStore
import com.deutschlock.app.ui.quiz.QuizScreen
import com.deutschlock.app.ui.theme.DeutschLockTheme
import com.deutschlock.app.ui.theme.BackgroundDark
import com.deutschlock.app.ui.theme.LiquidGlassBackdrop
import com.deutschlock.app.ui.theme.LocalLiquidGlass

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
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
        val lockedPackage = intent.getStringExtra(LockActivity.EXTRA_LOCKED_PACKAGE).orEmpty()
        val friction = FrictionManager(this)
        if (!friction.canStartQuiz()) {
            // Cooldown or hourly try limit hit; go back to the lock.
            finish()
            return
        }
        friction.recordQuizAttempt()
        val level = when (BlockedAppsStore(this).quizLevel) {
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
        )
        recent.record(questions.map { it.id })
        val unlocks = UnlockManager(this)
        val stats = QuizStatsStore(this)
        var correctIds = mutableListOf<Int>()
        var answeredCount = 0
        var correctCount = 0

        fun recordFinished(passed: Boolean) {
            stats.recordQuiz(passed, correctCount, answeredCount, correctIds)
        }
        setContent {
            val store = BlockedAppsStore(this)
            DeutschLockTheme(
                dark = store.darkTheme,
                liquidGlass = store.liquidGlassTheme,
                amoled = store.liquidGlassAmoled,
                glassFrost = store.liquidGlassFrost,
                glassDistortion = store.liquidGlassDistortion,
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(BackgroundDark)
                        .statusBarsPadding(),
                ) {
                    if (LocalLiquidGlass.current) LiquidGlassBackdrop(dark = store.darkTheme)
                    QuizScreen(
                        questions = questions,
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
                        },
                    )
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
