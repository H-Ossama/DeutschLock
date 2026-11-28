package com.deutschlock.app.lock

/**
 * Pure locking decision, kept free of Android so every combination of
 * foreground app, blocked set, unlock state and usage is unit-testable.
 */
object LockDecision {

    fun shouldLock(
        foregroundPackage: String?,
        ownPackage: String,
        blockedPackages: Set<String>,
        isUnlocked: Boolean,
        usedMinutes: Int,
        limitMinutes: Int,
        isSleeping: Boolean = false,
    ): Boolean {
        val pkg = foregroundPackage ?: return false
        if (pkg == ownPackage) return false
        if (pkg !in blockedPackages) return false
        // Sleep mode locks regardless of usage, and quiz unlocks do not apply.
        if (isSleeping) return true
        if (isUnlocked) return false
        return usedMinutes >= limitMinutes
    }
}
