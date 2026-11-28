package com.deutschlock.app.util

import android.content.Context
import android.content.Intent
import android.provider.Settings
import com.deutschlock.app.lock.LockScreenAccessibilityService

/**
 * Whether the DeutschLock accessibility service is actually enabled in
 * Android Settings. The app can be fully configured while the service is
 * off, and then nothing is enforced - so the Home screen needs this truth.
 * The list parsing itself lives in [ReadinessLogic] so it stays testable.
 */
object AccessibilityGate {

    fun isServiceEnabled(context: Context): Boolean {
        val enabled = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        )
        return ReadinessLogic.accessibilityEnabled(
            enabled,
            context.packageName,
            LockScreenAccessibilityService::class.java.name,
        )
    }

    fun settingsIntent(): Intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
}
