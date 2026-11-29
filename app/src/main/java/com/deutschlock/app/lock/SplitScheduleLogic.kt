package com.deutschlock.app.lock

import java.util.Calendar

/** Releases an app's fixed daily allowance in evenly spaced portions. */
object SplitScheduleLogic {
    const val MAX_SPLITS = 8
    const val DEFAULT_ACTIVE_START_MINUTES = 7 * 60
    const val DEFAULT_ACTIVE_END_MINUTES = 23 * 60

    data class Window(val index: Int, val startAtMillis: Long, val endAtMillis: Long, val allowanceMinutes: Int)

    fun recommendedSplits(packageName: String, dailyLimitMinutes: Int): Int {
        val social = packageName in SOCIAL_PACKAGES
        val targetWindowMinutes = if (social) 10 else 20
        val byWindowSize = (dailyLimitMinutes + targetWindowMinutes - 1) / targetWindowMinutes
        val byMinimumWindow = (dailyLimitMinutes / 5).coerceAtLeast(1)
        return byWindowSize.coerceIn(1, MAX_SPLITS).coerceAtMost(byMinimumWindow)
    }

    fun isSocialApp(packageName: String): Boolean = packageName in SOCIAL_PACKAGES

    /** Active portion of the day; unused minutes expire when this window ends. */
    fun currentWindow(
        dailyLimitMinutes: Int,
        splitCount: Int,
        nowMillis: Long,
        activeStartMinutes: Int = DEFAULT_ACTIVE_START_MINUTES,
        activeEndMinutes: Int = DEFAULT_ACTIVE_END_MINUTES,
    ): Window? {
        val splits = splitCount.coerceIn(1, MAX_SPLITS)
        if (dailyLimitMinutes <= 0 || splits == 1) return null
        val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val minute = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val start = Math.floorMod(activeStartMinutes, MINUTES_PER_DAY)
        val end = Math.floorMod(activeEndMinutes, MINUTES_PER_DAY)
        val span = activeSpan(start, end)
        val elapsed = Math.floorMod(minute - start, MINUTES_PER_DAY)
        if (elapsed >= span) return null

        val index = (elapsed.toLong() * splits / span).toInt().coerceIn(0, splits - 1)
        val startOffset = start + (span.toLong() * index / splits).toInt()
        val endOffset = start + (span.toLong() * (index + 1) / splits).toInt()
        val dayStart = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if ((start > end || start == end) && minute < start) add(Calendar.DAY_OF_YEAR, -1)
        }
        val windowStart = (dayStart.clone() as Calendar).apply { add(Calendar.MINUTE, startOffset) }.timeInMillis
        val windowEnd = (dayStart.clone() as Calendar).apply { add(Calendar.MINUTE, endOffset) }.timeInMillis
        val allowance = ((index + 1L) * dailyLimitMinutes / splits - index.toLong() * dailyLimitMinutes / splits).toInt()
        return Window(index, windowStart, windowEnd, allowance)
    }

    /** Next local-time boundary that releases another portion of the allowance. */
    fun nextWindowAtMillis(
        nowMillis: Long,
        splitCount: Int,
        activeStartMinutes: Int = DEFAULT_ACTIVE_START_MINUTES,
        activeEndMinutes: Int = DEFAULT_ACTIVE_END_MINUTES,
    ): Long {
        val splits = splitCount.coerceIn(2, MAX_SPLITS)
        val start = Math.floorMod(activeStartMinutes, MINUTES_PER_DAY)
        val span = activeSpan(start, Math.floorMod(activeEndMinutes, MINUTES_PER_DAY))
        val midnight = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        for (dayOffset in -1..2) {
            val day = (midnight.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
            for (window in 0 until splits) {
                val minuteOffset = start + (span.toLong() * window / splits).toInt()
                val boundary = (day.clone() as Calendar).apply { add(Calendar.MINUTE, minuteOffset) }.timeInMillis
                if (boundary > nowMillis) return boundary
            }
        }
        return (midnight.clone() as Calendar).apply {
            add(Calendar.DAY_OF_YEAR, 1)
            add(Calendar.MINUTE, start)
        }.timeInMillis
    }

    fun windowSpacingMinutes(splitCount: Int, activeStartMinutes: Int, activeEndMinutes: Int): Int =
        activeSpan(activeStartMinutes, activeEndMinutes) / splitCount.coerceIn(1, MAX_SPLITS)

    private fun activeSpan(start: Int, end: Int): Int =
        if (start == end) MINUTES_PER_DAY else Math.floorMod(end - start, MINUTES_PER_DAY)

    private const val MINUTES_PER_DAY = 24 * 60
    private val SOCIAL_PACKAGES = setOf(
        "com.instagram.android",
        "com.zhiliaoapp.musically",
        "com.ss.android.ugc.trill",
        "com.facebook.katana",
        "com.facebook.lite",
        "com.snapchat.android",
    )
}
