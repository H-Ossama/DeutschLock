package com.deutschlock.app.stats

/**
 * Pure stats math: weekly totals, days under the limit, and the under-limit
 * streak. Kept free of Android so every rule stays unit-testable.
 */
object StatsLogic {

    /** Total minutes across a per-day map. */
    fun totalMinutes(dayMinutes: Map<String, Int>): Int = dayMinutes.values.sum()

    /**
     * Whether a day counts as "under the limit": every blocked app used
     * strictly less than its limit (reaching the limit means the app locked,
     * which is not a clean day). Missing apps count as zero usage.
     */
    fun dayUnderLimit(dayMinutes: Map<String, Int>, limits: Map<String, Int>): Boolean =
        limits.all { (pkg, limit) -> (dayMinutes[pkg] ?: 0) < limit }

    /**
     * Consecutive under-limit days, [underByDay] most-recent-first with
     * index 0 = today. Today still under counts toward the streak; today
     * already over does not erase the streak that ended yesterday.
     */
    fun currentStreak(underByDay: List<Boolean>): Int {
        if (underByDay.isEmpty()) return 0
        var index = if (underByDay[0]) 0 else 1
        var streak = 0
        while (index < underByDay.size && underByDay[index]) {
            streak++
            index++
        }
        return streak
    }

    /** "2h 15m" style label for a minute count. */
    fun formatMinutes(minutes: Int): String {
        val h = minutes / 60
        val m = minutes % 60
        return if (h > 0) "${h}h ${m}m" else "${m}m"
    }
}
