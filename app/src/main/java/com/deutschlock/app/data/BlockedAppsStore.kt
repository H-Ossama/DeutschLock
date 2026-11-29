package com.deutschlock.app.data

import android.content.Context

/** Stores which apps are blocked, their daily limits, and the quiz level. */
class BlockedAppsStore(context: Context) {

    private val prefs = context.getSharedPreferences("blocked_apps", Context.MODE_PRIVATE)

    var blockedPackages: Set<String>
        get() = prefs.getStringSet(KEY_BLOCKED, emptySet()) ?: emptySet()
        set(value) = prefs.edit().putStringSet(KEY_BLOCKED, value).apply()

    fun dailyLimitMinutes(packageName: String): Int =
        prefs.getInt(KEY_LIMIT_PREFIX + packageName, DEFAULT_LIMIT_MINUTES)
            .coerceIn(MIN_LIMIT_MINUTES, MAX_LIMIT_MINUTES)

    fun setDailyLimitMinutes(packageName: String, minutes: Int) {
        prefs.edit().putInt(KEY_LIMIT_PREFIX + packageName, minutes.coerceIn(MIN_LIMIT_MINUTES, MAX_LIMIT_MINUTES)).apply()
    }

    /** Number of scheduled access windows for this app's daily allowance. */
    fun dailyLimitSplits(packageName: String): Int =
        prefs.getInt(KEY_SPLITS_PREFIX + packageName, 1)
            .coerceIn(1, com.deutschlock.app.lock.SplitScheduleLogic.MAX_SPLITS)

    fun setDailyLimitSplits(packageName: String, splits: Int) {
        prefs.edit().putInt(
            KEY_SPLITS_PREFIX + packageName,
            splits.coerceIn(1, com.deutschlock.app.lock.SplitScheduleLogic.MAX_SPLITS),
        ).apply()
    }

    /** Minutes remaining when the per-app limit warning should be sent; zero disables it. */
    fun limitAlertMinutes(packageName: String): Int =
        prefs.getInt(KEY_LIMIT_ALERT_PREFIX + packageName, DEFAULT_LIMIT_ALERT_MINUTES)
            .coerceIn(0, MAX_LIMIT_ALERT_MINUTES)

    fun setLimitAlertMinutes(packageName: String, minutes: Int) {
        prefs.edit().putInt(KEY_LIMIT_ALERT_PREFIX + packageName, minutes.coerceIn(0, MAX_LIMIT_ALERT_MINUTES)).apply()
    }

    fun hasSentLimitAlertToday(packageName: String): Boolean =
        prefs.getInt(KEY_LIMIT_ALERT_SENT_PREFIX + packageName, 0) == todayKey()

    fun markLimitAlertSent(packageName: String) {
        prefs.edit().putInt(KEY_LIMIT_ALERT_SENT_PREFIX + packageName, todayKey()).apply()
    }

    /**
     * Sleep mode: while enabled, blocked apps lock during the window
     * regardless of usage, and quizzes are unavailable.
     */
    var sleepEnabled: Boolean
        get() = prefs.getBoolean(KEY_SLEEP_ENABLED, false)
        set(value) = prefs.edit().putBoolean(KEY_SLEEP_ENABLED, value).apply()

    /** Window edges as minutes since midnight; may wrap past midnight. */
    var sleepStartMinutes: Int
        get() = prefs.getInt(KEY_SLEEP_START, com.deutschlock.app.sleep.SleepLogic.DEFAULT_START_MINUTES)
        set(value) = prefs.edit().putInt(KEY_SLEEP_START, value).apply()

    var sleepEndMinutes: Int
        get() = prefs.getInt(KEY_SLEEP_END, com.deutschlock.app.sleep.SleepLogic.DEFAULT_END_MINUTES)
        set(value) = prefs.edit().putInt(KEY_SLEEP_END, value).apply()

    /** Quiz difficulty: [LEVEL_A1], [LEVEL_A2] or [LEVEL_MIX]. */
    var quizLevel: String
        get() = prefs.getString(KEY_QUIZ_LEVEL, LEVEL_MIX) ?: LEVEL_MIX
        set(value) = prefs.edit().putString(KEY_QUIZ_LEVEL, value).apply()

    var appLanguage: String
        get() = prefs.getString(KEY_APP_LANGUAGE, LANGUAGE_ENGLISH) ?: LANGUAGE_ENGLISH
        set(value) = prefs.edit().putString(KEY_APP_LANGUAGE, value).apply()

    var quizDirection: String
        get() = when (prefs.getString(KEY_QUIZ_DIRECTION, DIRECTION_ENG_TO_DEU)) {
            DIRECTION_ENG_TO_DEU -> DIRECTION_ENG_TO_DEU
            DIRECTION_ARA_TO_DEU -> DIRECTION_ARA_TO_DEU
            DIRECTION_ARA_TO_ENG -> DIRECTION_ARA_TO_ENG
            // Older builds offered German-to-English; keep those installs usable
            // by moving them to the closest supported English-practice direction.
            DIRECTION_DEU_TO_ENG -> DIRECTION_ARA_TO_ENG
            else -> DIRECTION_ENG_TO_DEU
        }
        set(value) = prefs.edit().putString(KEY_QUIZ_DIRECTION, value).apply()

    var onboardingComplete: Boolean
        get() = prefs.getBoolean(KEY_ONBOARDING_COMPLETE, false)
        set(value) = prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETE, value).apply()

    var darkTheme: Boolean
        get() = prefs.getBoolean(KEY_DARK_THEME, true)
        set(value) = prefs.edit().putBoolean(KEY_DARK_THEME, value).apply()

    var liquidGlassTheme: Boolean
        get() = prefs.getBoolean(KEY_LIQUID_GLASS_THEME, true)
        set(value) = prefs.edit().putBoolean(KEY_LIQUID_GLASS_THEME, value).apply()

    var liquidGlassAmoled: Boolean
        get() = prefs.getBoolean(KEY_LIQUID_GLASS_AMOLED, false)
        set(value) = prefs.edit().putBoolean(KEY_LIQUID_GLASS_AMOLED, value).apply()

    var liquidGlassFrost: Int
        get() = prefs.getInt(KEY_LIQUID_GLASS_FROST, DEFAULT_GLASS_FROST).coerceIn(0, 100)
        set(value) = prefs.edit().putInt(KEY_LIQUID_GLASS_FROST, value.coerceIn(0, 100)).apply()

    var liquidGlassDistortion: Int
        get() = prefs.getInt(KEY_LIQUID_GLASS_DISTORTION, DEFAULT_GLASS_DISTORTION).coerceIn(0, 100)
        set(value) = prefs.edit().putInt(KEY_LIQUID_GLASS_DISTORTION, value.coerceIn(0, 100)).apply()

    companion object {
        private const val KEY_BLOCKED = "blocked_packages"
        private const val KEY_LIMIT_PREFIX = "limit_"
        private const val KEY_SPLITS_PREFIX = "limit_splits_"
        private const val KEY_LIMIT_ALERT_PREFIX = "limit_alert_"
        private const val KEY_LIMIT_ALERT_SENT_PREFIX = "limit_alert_sent_"
        private const val KEY_QUIZ_LEVEL = "quiz_level"
        private const val KEY_APP_LANGUAGE = "app_language"
        private const val KEY_QUIZ_DIRECTION = "quiz_direction"
        private const val KEY_ONBOARDING_COMPLETE = "onboarding_complete"
        private const val KEY_DARK_THEME = "dark_theme"
        private const val KEY_LIQUID_GLASS_THEME = "liquid_glass_theme"
        private const val KEY_LIQUID_GLASS_AMOLED = "liquid_glass_amoled"
        private const val KEY_LIQUID_GLASS_FROST = "liquid_glass_frost"
        private const val KEY_LIQUID_GLASS_DISTORTION = "liquid_glass_distortion"
        private const val KEY_SLEEP_ENABLED = "sleep_enabled"
        private const val KEY_SLEEP_START = "sleep_start"
        private const val KEY_SLEEP_END = "sleep_end"
        const val DEFAULT_LIMIT_MINUTES = 60
        const val MIN_LIMIT_MINUTES = 0
        const val MAX_LIMIT_MINUTES = 419
        const val LIMIT_STEP_MINUTES = 15
        const val DEFAULT_LIMIT_ALERT_MINUTES = 0
        const val MAX_LIMIT_ALERT_MINUTES = 20
        const val LEVEL_A1 = "A1"
        const val LEVEL_A2 = "A2"
        const val LEVEL_MIX = "MIX"
        const val LANGUAGE_ENGLISH = "en"
        const val LANGUAGE_ARABIC = "ar"
        const val DIRECTION_ENG_TO_DEU = "ENG_DEU"
        const val DIRECTION_ARA_TO_DEU = "ARA_DEU"
        const val DIRECTION_ARA_TO_ENG = "ARA_ENG"
        /** Legacy value, migrated to [DIRECTION_ARA_TO_ENG] by [quizDirection]. */
        const val DIRECTION_DEU_TO_ENG = "DEU_ENG"
        const val DEFAULT_GLASS_FROST = 12
        const val DEFAULT_GLASS_DISTORTION = 68

        private fun todayKey(): Int = java.util.Calendar.getInstance().let {
            it.get(java.util.Calendar.YEAR) * 1000 + it.get(java.util.Calendar.DAY_OF_YEAR)
        }
    }
}
