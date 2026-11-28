package com.deutschlock.app.sleep

/**
 * Pure sleep-window rules, kept free of Android so the overnight edge cases
 * stay unit-testable. Times are minutes since midnight (0..1439).
 */
object SleepLogic {

    const val DEFAULT_START_MINUTES = 23 * 60
    const val DEFAULT_END_MINUTES = 7 * 60
    const val STEP_MINUTES = 30

    /**
     * Whether [minuteOfDay] falls inside the sleep window. Overnight windows
     * (start after end, like 23:00 to 7:00) wrap past midnight. An empty
     * window (start == end) means no sleep time at all.
     */
    fun isSleepTime(minuteOfDay: Int, startMinutes: Int, endMinutes: Int): Boolean {
        if (startMinutes == endMinutes) return false
        return if (startMinutes < endMinutes) {
            minuteOfDay in startMinutes until endMinutes
        } else {
            minuteOfDay >= startMinutes || minuteOfDay < endMinutes
        }
    }

    /** Wraps a time by [delta] minutes within the 24h clock. */
    fun step(minutes: Int, delta: Int): Int = Math.floorMod(minutes + delta, 24 * 60)

    /** "23:00" style label. */
    fun formatTime(minutes: Int): String = "%d:%02d".format(minutes / 60, minutes % 60)
}
