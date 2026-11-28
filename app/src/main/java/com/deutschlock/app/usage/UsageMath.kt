package com.deutschlock.app.usage

/**
 * Pure usage-time math over a day's foreground/background event points,
 * kept free of Android so daily-reset and in-progress-session edges are
 * unit-testable.
 */
object UsageMath {

    /** Mirrors UsageEvents.Event.MOVE_TO_FOREGROUND. */
    const val MOVE_TO_FOREGROUND = 1

    /** Mirrors UsageEvents.Event.MOVE_TO_BACKGROUND. */
    const val MOVE_TO_BACKGROUND = 2

    data class Point(val type: Int, val timeMs: Long)

    /**
     * Foreground milliseconds for one app between [startOfDay] and [now].
     * A session still in progress counts up to [now]; an app that was in
     * the foreground when the day began counts from [startOfDay].
     */
    fun foregroundMillis(points: List<Point>, startOfDay: Long, now: Long): Long {
        var total = 0L
        var foregroundSince = -1L
        var seen = false
        for (p in points.sortedBy { it.timeMs }) {
            when (p.type) {
                MOVE_TO_FOREGROUND -> foregroundSince = p.timeMs
                MOVE_TO_BACKGROUND -> {
                    if (!seen && foregroundSince < 0L) {
                        foregroundSince = startOfDay
                    }
                    if (foregroundSince >= 0L) {
                        total += p.timeMs - foregroundSince
                        foregroundSince = -1L
                    }
                }
            }
            seen = true
        }
        if (foregroundSince >= 0L) {
            total += now - foregroundSince
        }
        return total
    }
}
