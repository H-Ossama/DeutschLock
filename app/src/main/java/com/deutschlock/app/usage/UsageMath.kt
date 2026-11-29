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

    /** Foreground milliseconds clipped to an arbitrary interval. */
    fun foregroundMillisBetween(points: List<Point>, start: Long, end: Long): Long {
        if (end <= start) return 0L
        var foreground = false
        var sessionStart = start
        var total = 0L
        for (point in points.sortedBy { it.timeMs }) {
            if (point.timeMs <= start) {
                foreground = point.type == MOVE_TO_FOREGROUND
                sessionStart = start
                continue
            }
            if (point.timeMs > end) break
            when (point.type) {
                MOVE_TO_FOREGROUND -> if (!foreground) {
                    foreground = true
                    sessionStart = point.timeMs
                }
                MOVE_TO_BACKGROUND -> if (foreground) {
                    total += point.timeMs - sessionStart
                    foreground = false
                }
            }
        }
        if (foreground) total += end - sessionStart
        return total
    }
}
