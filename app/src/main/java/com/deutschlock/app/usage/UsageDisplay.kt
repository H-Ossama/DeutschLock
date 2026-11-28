package com.deutschlock.app.usage

/**
 * Pure rules for how the Home dashboard talks about usage, kept free of
 * Android so over-limit wording and ring behavior stay unit-testable.
 * The raw numbers were always right; what confused people was the wording
 * ("-59 min left") and a ring that hid everything past 100%.
 */
object UsageDisplay {

    fun isOver(usedMinutes: Int, limitMinutes: Int): Boolean =
        limitMinutes > 0 && usedMinutes > limitMinutes

    /**
     * Percent of the limit used, NOT capped: 198% communicates "way over"
     * where a capped 100% cannot. The ring sweep itself stays capped.
     */
    fun percentOfLimit(usedMinutes: Int, limitMinutes: Int): Int =
        if (limitMinutes > 0) (usedMinutes * 100) / limitMinutes else 0

    /** Big hero line under "Today". Never a negative "left". */
    fun heroPrimary(totalUsed: Int, totalLimit: Int): String = when {
        totalLimit <= 0 -> "No limits yet"
        totalUsed > totalLimit -> "${totalUsed - totalLimit} min over the limit"
        totalUsed == totalLimit -> "Limit reached"
        else -> "${totalLimit - totalUsed} min left"
    }

    /**
     * Per-app status line: what the state is and what to do next. A passed
     * quiz grants [unlockGrantMinutes] more minutes; while an unlock is
     * active it says so and when it ends.
     */
    fun appStatus(
        usedMinutes: Int,
        limitMinutes: Int,
        unlocked: Boolean,
        unlockMinutesLeft: Int,
        unlockGrantMinutes: Int,
    ): String = when {
        unlocked -> "Unlocked - $unlockMinutesLeft min left, then it locks again"
        usedMinutes > limitMinutes ->
            "Over by ${usedMinutes - limitMinutes} min - pass a quiz for $unlockGrantMinutes more min"
        usedMinutes == limitMinutes ->
            "Limit reached - pass a quiz for $unlockGrantMinutes more min"
        else -> "${limitMinutes - usedMinutes} min left today"
    }
}
