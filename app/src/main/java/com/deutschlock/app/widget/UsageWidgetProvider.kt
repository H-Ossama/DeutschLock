package com.deutschlock.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.deutschlock.app.MainActivity
import com.deutschlock.app.R
import com.deutschlock.app.data.BlockedAppsStore
import com.deutschlock.app.usage.UsageDisplay
import com.deutschlock.app.usage.UsageTracker

/**
 * Home-screen widget: today's total usage against the combined limit, plus
 * the first few blocked apps with their own numbers. Updates on the system
 * widget cadence (30 min) and whenever a widget is added. Tapping opens the
 * app. Without usage access it says so instead of showing zeros.
 */
class UsageWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        for (id in appWidgetIds) {
            updateWidget(context, appWidgetManager, id)
        }
    }

    companion object {
        private const val MAX_ROWS = 3

        fun updateWidget(context: Context, appWidgetManager: AppWidgetManager, appWidgetId: Int) {
            val views = RemoteViews(context.packageName, R.layout.widget_usage)
            val store = BlockedAppsStore(context)
            val packages = store.blockedPackages.sorted()

            if (!UsageTracker.hasUsageAccess(context)) {
                views.setTextViewText(R.id.widget_percent, "--")
                views.setTextViewText(R.id.widget_sub, "Usage access is off - tap to open DeutschLock")
                views.setProgressBar(R.id.widget_progress, 100, 0, false)
                hideRows(views, from = 0)
            } else if (packages.isEmpty()) {
                views.setTextViewText(R.id.widget_percent, "--")
                views.setTextViewText(R.id.widget_sub, "No apps blocked - tap to set up")
                views.setProgressBar(R.id.widget_progress, 100, 0, false)
                hideRows(views, from = 0)
            } else {
                var used = 0
                var limit = 0
                val perApp = packages.map { pkg ->
                    val u = UsageTracker.minutesUsedToday(context, pkg)
                    val l = store.dailyLimitMinutes(pkg)
                    used += u
                    limit += l
                    Triple(pkg, u, l)
                }
                val percent = UsageDisplay.percentOfLimit(used, limit)
                views.setTextViewText(R.id.widget_percent, "$percent%")
                views.setTextViewText(
                    R.id.widget_sub,
                    "$used of $limit min today - ${UsageDisplay.heroPrimary(used, limit).lowercase()}",
                )
                views.setProgressBar(R.id.widget_progress, 100, percent.coerceAtMost(100), false)

                val pm = context.packageManager
                perApp.take(MAX_ROWS).forEachIndexed { i, (pkg, u, l) ->
                    val label = try {
                        pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString()
                    } catch (e: Exception) {
                        pkg
                    }
                    val rowId = rowId(i)
                    views.setViewVisibility(rowId, View.VISIBLE)
                    views.setTextViewText(nameId(i), label)
                    views.setTextViewText(valueId(i), "$u / $l min")
                }
                hideRows(views, from = perApp.size.coerceAtMost(MAX_ROWS))
            }

            val openApp = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, openApp)
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun hideRows(views: RemoteViews, from: Int) {
            for (i in from until MAX_ROWS) {
                views.setViewVisibility(rowId(i), View.GONE)
            }
        }

        private fun rowId(i: Int) = when (i) {
            0 -> R.id.widget_row_1
            1 -> R.id.widget_row_2
            else -> R.id.widget_row_3
        }

        private fun nameId(i: Int) = when (i) {
            0 -> R.id.widget_name_1
            1 -> R.id.widget_name_2
            else -> R.id.widget_name_3
        }

        private fun valueId(i: Int) = when (i) {
            0 -> R.id.widget_value_1
            1 -> R.id.widget_value_2
            else -> R.id.widget_value_3
        }
    }
}
