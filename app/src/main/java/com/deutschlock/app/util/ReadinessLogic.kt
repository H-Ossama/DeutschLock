package com.deutschlock.app.util

/**
 * Pure permission-readiness logic: parsing Android's enabled-accessibility-
 * services list and combining it with usage access into one honest
 * "blocking is on" state. Kept free of Android for unit tests.
 */
object ReadinessLogic {

    fun blockingActive(hasUsageAccess: Boolean, hasAccessibility: Boolean): Boolean =
        hasUsageAccess && hasAccessibility

    /**
     * True when [enabledList] (the colon-separated Settings.Secure value)
     * contains our service, in either short ("pkg/.Class") or full
     * ("pkg/pkg.Class") flattened form.
     */
    fun accessibilityEnabled(
        enabledList: String?,
        expectedPackage: String,
        expectedClass: String,
    ): Boolean {
        if (enabledList.isNullOrEmpty()) return false
        return enabledList.split(':').any { entry ->
            val pkg = entry.substringBefore('/')
            val cls = entry.substringAfter('/', "")
            val fullCls = if (cls.startsWith('.')) pkg + cls else cls
            pkg == expectedPackage && fullCls == expectedClass
        }
    }
}
