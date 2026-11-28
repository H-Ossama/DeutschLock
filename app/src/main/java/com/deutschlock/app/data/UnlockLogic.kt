package com.deutschlock.app.data

/**
 * Pure time math for temporary quiz unlocks, kept free of Android so
 * unit tests can pin down grant, expiry and remaining-time edges.
 */
object UnlockLogic {

    const val UNLOCK_MINUTES = 15

    fun isUnlocked(unlockUntil: Long, now: Long): Boolean = now < unlockUntil

    /** Grants [minutes] from now, never shortening an existing longer window. */
    fun newUnlockUntil(currentUntil: Long, now: Long, minutes: Int = UNLOCK_MINUTES): Long =
        maxOf(currentUntil, now + minutes * 60_000L)

    fun remainingSeconds(unlockUntil: Long, now: Long): Long {
        val left = unlockUntil - now
        return if (left > 0) left / 1000L else 0L
    }
}
