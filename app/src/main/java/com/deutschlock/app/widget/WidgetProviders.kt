package com.deutschlock.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.provider.Settings
import android.view.View
import android.widget.RemoteViews
import com.deutschlock.app.MainActivity
import com.deutschlock.app.R
import com.deutschlock.app.data.BlockedAppsStore
import com.deutschlock.app.data.QuizStatsStore
import com.deutschlock.app.data.WrongAnswersStore
import com.deutschlock.app.usage.UsageDisplay
import com.deutschlock.app.usage.UsageTracker
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

/** Shared widget rendering helpers. */
abstract class DeutschLockWidgetProvider : AppWidgetProvider() {
    final override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        Thread {
            try {
                ids.forEach { update(context, manager, it) }
            } finally {
                pending.finish()
            }
        }.start()
    }

    abstract fun update(context: Context, manager: AppWidgetManager, id: Int)

    protected fun views(context: Context, layout: Int): RemoteViews = RemoteViews(context.packageName, layout)

    companion object {
        fun openScreen(context: Context, screen: String): PendingIntent = PendingIntent.getActivity(
            context,
            screen.hashCode(),
            Intent(context, MainActivity::class.java).putExtra(MainActivity.EXTRA_WIDGET_SCREEN, screen),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        /** Refresh every installed widget after app data or appearance settings change. */
        fun refreshAll(context: Context) {
            val providers = listOf(UsageWidgetProvider::class.java, ReviewWidgetProvider::class.java, ProgressWidgetProvider::class.java)
            val manager = AppWidgetManager.getInstance(context)
            providers.forEach { provider ->
                val component = ComponentName(context, provider)
                val ids = manager.getAppWidgetIds(component)
                if (ids.isNotEmpty()) {
                    context.sendBroadcast(
                        Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE)
                            .setComponent(component)
                            .putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids),
                    )
                }
            }
        }
    }
}

/** Daily allowance summary that flips to the two most-used selected apps. */
class UsageWidgetProvider : DeutschLockWidgetProvider() {
    override fun update(context: Context, manager: AppWidgetManager, id: Int) {
        val views = views(context, R.layout.widget_usage)
        val store = BlockedAppsStore(context)
        val packages = store.blockedPackages.toList()
        val hasAccess = UsageTracker.hasUsageAccess(context)
        val rowIds = intArrayOf(R.id.widget_row_1, R.id.widget_row_2)
        val nameIds = intArrayOf(R.id.widget_name_1, R.id.widget_name_2)
        val valueIds = intArrayOf(R.id.widget_value_1, R.id.widget_value_2)

        when {
            !hasAccess -> {
                views.setTextViewText(R.id.widget_percent, "SET UP")
                views.setTextViewText(R.id.widget_remaining, "Allow access")
                views.setTextViewText(R.id.widget_sub, "Tap to show today's app usage")
                views.setTextViewText(R.id.widget_top_apps_title, "Usage Access required")
                views.setTextViewText(nameIds[0], "Open settings")
                views.setTextViewText(valueIds[0], "›")
                views.setTextViewText(nameIds[1], "Choose apps to track")
                views.setTextViewText(valueIds[1], "›")
                views.setProgressBar(R.id.widget_progress, 100, 0, false)
                rowIds.forEach { views.setViewVisibility(it, View.VISIBLE) }
            }

            packages.isEmpty() -> {
                views.setTextViewText(R.id.widget_percent, "NO APPS")
                views.setTextViewText(R.id.widget_remaining, "Choose apps")
                views.setTextViewText(R.id.widget_sub, "Add apps and set their daily limits")
                views.setTextViewText(R.id.widget_top_apps_title, "Make it yours")
                views.setTextViewText(nameIds[0], "Pick the apps you want to track")
                views.setTextViewText(valueIds[0], "›")
                views.setTextViewText(nameIds[1], "Set a daily allowance")
                views.setTextViewText(valueIds[1], "›")
                views.setProgressBar(R.id.widget_progress, 100, 0, false)
                rowIds.forEach { views.setViewVisibility(it, View.VISIBLE) }
            }

            else -> {
                val minutesByPackage = UsageTracker.minutesUsedToday(context, packages)
                val entries = packages.map { pkg ->
                    Triple(pkg, minutesByPackage[pkg] ?: 0, store.dailyLimitMinutes(pkg))
                }
                val used = entries.sumOf { it.second }
                val limit = entries.sumOf { it.third }
                val percent = UsageDisplay.percentOfLimit(used, limit)
                val remaining = (limit - used).coerceAtLeast(0)
                val over = (used - limit).coerceAtLeast(0)
                views.setTextViewText(R.id.widget_percent, "$percent%")
                views.setTextViewText(R.id.widget_remaining, "$remaining min")
                views.setTextViewText(
                    R.id.widget_sub,
                    if (over > 0) "$used min used · $over min over your limit" else "$used of $limit min used today",
                )
                views.setTextViewText(R.id.widget_top_apps_title, "Most used today")
                views.setProgressBar(R.id.widget_progress, 100, percent.coerceAtMost(100), false)

                val topApps = entries.sortedByDescending { it.second }.take(2)
                topApps.forEachIndexed { index, (pkg, minutes, cap) ->
                    val label = try {
                        context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(pkg, 0)).toString()
                    } catch (_: Exception) {
                        pkg
                    }
                    views.setViewVisibility(rowIds[index], View.VISIBLE)
                    views.setTextViewText(nameIds[index], label)
                    views.setTextViewText(valueIds[index], "$minutes / $cap min")
                }
                for (index in topApps.size until rowIds.size) views.setViewVisibility(rowIds[index], View.GONE)
            }
        }

        val target = if (hasAccess) {
            Intent(context, MainActivity::class.java).putExtra(MainActivity.EXTRA_WIDGET_SCREEN, "Today")
        } else {
            Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        views.setOnClickPendingIntent(
            R.id.widget_root,
            PendingIntent.getActivity(context, 810, target, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE),
        )
        manager.updateAppWidget(id, views)
    }
}

/** Spaced-repetition queue with an animated flip to a short review tip. */
class ReviewWidgetProvider : DeutschLockWidgetProvider() {
    override fun update(context: Context, manager: AppWidgetManager, id: Int) {
        val due = WrongAnswersStore(context).dueIds().size
        val stats = QuizStatsStore(context)
        val views = views(context, R.layout.widget_review)
        views.setTextViewText(R.id.widget_headline, due.toString())
        views.setTextViewText(R.id.widget_value, if (due == 1) "question to review" else "questions to review")
        views.setTextViewText(
            R.id.widget_footer,
            if (due == 0) "Your review queue is clear for now" else "Two correct answers clears a missed question",
        )
        views.setTextViewText(
            R.id.widget_review_detail,
            if (due == 0) "${stats.questionsPracticed} questions practiced so far. Keep your German fresh with a new round."
            else "${stats.questionsPracticed} questions practiced so far. Review brings missed words back until they stick.",
        )
        views.setOnClickPendingIntent(
            R.id.widget_root,
            PendingIntent.getActivity(
                context,
                407,
                Intent(context, com.deutschlock.app.lock.QuizActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            ),
        )
        manager.updateAppWidget(id, views)
    }
}

/** Quiz accuracy and a seven-day accuracy chart. */
class ProgressWidgetProvider : DeutschLockWidgetProvider() {
    override fun update(context: Context, manager: AppWidgetManager, id: Int) {
        val stats = QuizStatsStore(context)
        val accuracy = if (stats.answersTotal == 0) 0 else stats.answersCorrect * 100 / stats.answersTotal
        val history = stats.answerHistory()
        val accuracyByDay = history.groupBy { it.date }.mapValues { (_, records) ->
            if (records.isEmpty()) 0 else records.count { it.correct } * 100 / records.size
        }
        val week = (6 downTo 0).map { LocalDate.now().minusDays(it.toLong()) }
        val hasWeekData = week.any { it.toString() in accuracyByDay }
        val views = views(context, R.layout.widget_progress_summary)
        views.setTextViewText(R.id.widget_headline, "$accuracy%")
        views.setTextViewText(R.id.widget_value, "${stats.answersCorrect} right of ${stats.answersTotal} answers")
        views.setTextViewText(R.id.widget_footer, "${stats.questionsPracticed} questions practiced")
        views.setTextViewText(R.id.widget_quiz_count, "${stats.quizzesTaken} ${if (stats.quizzesTaken == 1) "quiz" else "quizzes"}")
        views.setImageViewBitmap(R.id.widget_week_chart, weeklyAccuracyChart(context, week, accuracyByDay))
        views.setViewVisibility(R.id.widget_week_chart, if (hasWeekData) View.VISIBLE else View.GONE)
        views.setViewVisibility(R.id.widget_week_empty, if (hasWeekData) View.GONE else View.VISIBLE)
        views.setOnClickPendingIntent(R.id.widget_root, openScreen(context, "Stats"))
        manager.updateAppWidget(id, views)
    }
}

private fun weeklyAccuracyChart(
    context: Context,
    days: List<LocalDate>,
    accuracyByDay: Map<String, Int>,
): Bitmap {
    val density = context.resources.displayMetrics.density
    val widthDp = 280f
    val heightDp = 54f
    val bitmap = Bitmap.createBitmap((widthDp * density).toInt(), (heightDp * density).toInt(), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap).apply { scale(density, density) }
    val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = context.getColor(R.color.widget_glass_chart_track) }
    val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = context.getColor(R.color.widget_glass_label) }
    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = context.getColor(R.color.widget_glass_muted)
        textSize = 9f
        textAlign = Paint.Align.CENTER
        typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
    }
    val chartTop = 3f
    val chartBottom = 37f
    val labelY = 51f
    val barWidth = 14f
    val slotWidth = widthDp / days.size
    days.forEachIndexed { index, day ->
        val centerX = slotWidth * index + slotWidth / 2f
        val left = centerX - barWidth / 2f
        val value = accuracyByDay[day.toString()]
        canvas.drawRoundRect(RectF(left, chartTop, left + barWidth, chartBottom), 7f, 7f, trackPaint)
        if (value != null) {
            val height = ((chartBottom - chartTop) * value.coerceIn(0, 100) / 100f).coerceAtLeast(3f)
            canvas.drawRoundRect(RectF(left, chartBottom - height, left + barWidth, chartBottom), 7f, 7f, barPaint)
        }
        val weekday = day.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault())
        canvas.drawText(weekday, centerX, labelY, labelPaint)
    }
    return bitmap
}
