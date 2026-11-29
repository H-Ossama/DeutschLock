package com.deutschlock.app.data

/**
 * Pure time math for quiz friction, kept free of Android so unit tests
 * can pin down every edge (cooldown windows, hourly try resets).
 */
object FrictionLogic {

    const val COOLDOWN_MINUTES = 10
    const val MAX_TRIES_PER_HOUR = 5
    const val HOUR_MS = 3_600_000L

    fun cooldownRemainingSeconds(cooldownUntil: Long, now: Long): Long {
        val left = cooldownUntil - now
        return if (left > 0) left / 1000L else 0L
    }

    fun shouldResetHour(hourStart: Long, now: Long): Boolean =
        now - hourStart >= HOUR_MS

    fun attemptsThisHour(attempts: Int, hourStart: Long, now: Long): Int =
        if (shouldResetHour(hourStart, now)) 0 else attempts

    fun triesRemaining(attempts: Int, hourStart: Long, now: Long): Int =
        (MAX_TRIES_PER_HOUR - attemptsThisHour(attempts, hourStart, now)).coerceAtLeast(0)

    fun canStartQuiz(cooldownUntil: Long, attempts: Int, hourStart: Long, now: Long): Boolean =
        cooldownRemainingSeconds(cooldownUntil, now) <= 0L &&
            triesRemaining(attempts, hourStart, now) > 0

    fun cooldownUntilAfterFail(now: Long): Long = now + COOLDOWN_MINUTES * 60_000L
}
