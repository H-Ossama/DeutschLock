package com.deutschlock.app.data

/**
 * Pure spaced-repetition math for wrong quiz answers: a missed question
 * comes back until it has been answered right twice in a row.
 */
object SrsLogic {

    const val CLEAR_STREAK = 2

    /** Questions still due, weakest streak first. */
    fun dueIds(streaks: Map<Int, Int>): List<Int> =
        streaks.filter { it.value < CLEAR_STREAK }
            .entries.sortedBy { it.value }
            .map { it.key }

    fun streakAfterWrong(): Int = 0

    fun streakAfterRight(current: Int): Int = current + 1

    fun isCleared(streak: Int): Boolean = streak >= CLEAR_STREAK
}
