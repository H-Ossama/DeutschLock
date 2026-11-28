package com.deutschlock.app.data

import java.util.Calendar

/** Rules for the short, limited lock-screen override. */
object QuickPeekLogic {
    const val DURATION_MINUTES = 5
    const val MAX_USES_PER_DAY = 2
    const val COOLDOWN_MILLIS = 2 * 60 * 60 * 1000L

    fun localDayKey(nowMillis: Long): Int = Calendar.getInstance().run {
        timeInMillis = nowMillis
        get(Calendar.YEAR) * 10_000 + (get(Calendar.MONTH) + 1) * 100 + get(Calendar.DAY_OF_MONTH)
    }

    fun usesLeftToday(usedToday: Int): Int =
        (MAX_USES_PER_DAY - usedToday).coerceAtLeast(0)

    fun cooldownRemainingSeconds(lastUsedAtMillis: Long, nowMillis: Long): Long {
        if (lastUsedAtMillis <= 0L) return 0L
        val remainingMillis = lastUsedAtMillis + COOLDOWN_MILLIS - nowMillis
        return if (remainingMillis <= 0L) 0L else (remainingMillis + 999L) / 1000L
    }
}
