package com.deutschlock.app.lock

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import com.deutschlock.app.data.BlockedAppsStore
import com.deutschlock.app.data.UnlockManager
import com.deutschlock.app.usage.UsageTracker

/**
 * Watches which app is in the foreground. When a blocked app passes its daily
 * limit and has no active quiz unlock, the lock screen covers it.
 *
 * Enforcement runs two ways:
 *  - on every foreground change (window-state events), and
 *  - on a timer, so an app that stays in the foreground for a long stretch
 *    is still caught the moment it crosses its limit (or its unlock expires).
 *
 * The decision itself lives in [LockDecision] so it stays unit-testable.
 */
class LockScreenAccessibilityService : AccessibilityService() {

    private val store by lazy { BlockedAppsStore(this) }
    private val unlocks by lazy { UnlockManager(this) }
    private val handler = Handler(Looper.getMainLooper())

    /** Last app seen in the foreground, from window-state events. */
    private var foregroundPackage: String? = null

    private val periodicCheck = object : Runnable {
        override fun run() {
            enforceForeground()
            handler.postDelayed(this, CHECK_INTERVAL_MS)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        // Recover the real foreground app instead of trusting events from
        // before the (re)bind; without this the first enforcement pass could
        // run against an empty or stale foreground.
        foregroundPackage = UsageTracker.currentForegroundApp(this)
        enforceForeground()
        handler.postDelayed(periodicCheck, CHECK_INTERVAL_MS)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val packageName = event.packageName?.toString() ?: return
        // Track our own app too. While DeutschLock (lock screen or quiz) is on
        // top, no blocked app counts as foreground; if we returned early here,
        // a previously stored blocked app would linger and the periodic check
        // could drag the lock screen back over an in-progress quiz.
        foregroundPackage = packageName
        enforceForeground()
    }

    private fun enforceForeground() {
        val pkg = foregroundPackage ?: return
        if (pkg == packageName) return
        if (pkg !in store.blockedPackages) return
        val sleeping = isSleepingNow()
        // During sleep hours a quiz unlock does not open the app.
        val unlocked = !sleeping && unlocks.isUnlocked(pkg)
        val dailyLimit = store.dailyLimitMinutes(pkg)
        val splitCount = store.dailyLimitSplits(pkg)
        val nowMillis = System.currentTimeMillis()
        val activeStart = store.sleepEndMinutes
        val activeEnd = store.sleepStartMinutes
        val window = SplitScheduleLogic.currentWindow(dailyLimit, splitCount, nowMillis, activeStart, activeEnd)
        val usage = UsageTracker.usageTodayAndBetween(
            this,
            pkg,
            window?.startAtMillis ?: nowMillis,
            window?.endAtMillis ?: nowMillis,
        )
        val used = usage.todayMinutes
        val usedInWindow = if (window != null) usage.intervalMinutes else 0
        val splitPause = !sleeping && !unlocked && splitCount > 1 && used < dailyLimit &&
            (window == null || usedInWindow >= window.allowanceMinutes)
        val nextWindowAt = if (splitPause) {
            SplitScheduleLogic.nextWindowAtMillis(nowMillis, splitCount, activeStart, activeEnd)
        } else 0L
        AppLimitAlertNotifier.notifyIfNeeded(
            context = this,
            store = store,
            packageName = pkg,
            usedMinutes = used,
            limitMinutes = dailyLimit,
            isSleeping = sleeping,
            isUnlocked = unlocked,
        )
        val lock = LockDecision.shouldLock(
            foregroundPackage = pkg,
            ownPackage = packageName,
            blockedPackages = store.blockedPackages,
            isUnlocked = unlocked,
            usedMinutes = used,
            limitMinutes = dailyLimit,
            isSleeping = sleeping,
        )
        if (lock || splitPause) {
            showLock(pkg, splitPause, nextWindowAt, used >= dailyLimit)
        }
    }

    private fun isSleepingNow(): Boolean {
        if (!store.sleepEnabled) return false
        val cal = java.util.Calendar.getInstance()
        val minuteOfDay = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 +
            cal.get(java.util.Calendar.MINUTE)
        return com.deutschlock.app.sleep.SleepLogic.isSleepTime(
            minuteOfDay,
            store.sleepStartMinutes,
            store.sleepEndMinutes,
        )
    }

    private fun showLock(packageName: String, splitPause: Boolean, nextWindowAt: Long, dailyLimitReached: Boolean) {
        val intent = Intent(this, LockActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            .putExtra(LockActivity.EXTRA_LOCKED_PACKAGE, packageName)
            .putExtra(LockActivity.EXTRA_SPLIT_PAUSE, splitPause)
            .putExtra(LockActivity.EXTRA_SPLIT_RESUME_AT, nextWindowAt)
            .putExtra(LockActivity.EXTRA_DAILY_LIMIT_REACHED, dailyLimitReached)
        startActivity(intent)
    }

    override fun onDestroy() {
        handler.removeCallbacks(periodicCheck)
        super.onDestroy()
    }

    override fun onInterrupt() {}

    companion object {
        // Usage limits are measured in whole minutes; a 30s safety check keeps
        // expiry enforcement responsive without repeatedly scanning all daily events.
        private const val CHECK_INTERVAL_MS = 30_000L
    }
}
