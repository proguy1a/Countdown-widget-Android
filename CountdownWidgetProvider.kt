package com.example.countdownwidget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class CountdownWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        private const val PREFS_NAME = "countdown_prefs"
        private const val KEY_TITLE = "event_title"
        private const val KEY_DATE = "event_date"

        fun saveEvent(context: Context, title: String, date: LocalDate) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_TITLE, title)
                .putString(KEY_DATE, date.toString())
                .apply()

            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(
                ComponentName(context, CountdownWidgetProvider::class.java)
            )
            for (id in ids) {
                updateAppWidget(context, manager, id)
            }
        }

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val title = prefs.getString(KEY_TITLE, "Tap to set") ?: "Tap to set"
            val dateStr = prefs.getString(KEY_DATE, null)

            val views = RemoteViews(context.packageName, R.layout.countdown_widget)
            views.setTextViewText(R.id.tv_widget_title, title)

            if (dateStr != null) {
                val targetDate = LocalDate.parse(dateStr)
                val today = LocalDate.now()
                val days = ChronoUnit.DAYS.between(today, targetDate)

                when {
                    days > 0 -> {
                        views.setTextViewText(R.id.tv_widget_days, days.toString())
                        views.setTextViewText(
                            R.id.tv_widget_label,
                            if (days == 1L) "day left" else "days left"
                        )
                    }
                    days == 0L -> {
                        views.setTextViewText(R.id.tv_widget_days, "0")
                        views.setTextViewText(R.id.tv_widget_label, "Today!")
                    }
                    else -> {
                        views.setTextViewText(R.id.tv_widget_days, (-days).toString())
                        views.setTextViewText(R.id.tv_widget_label, "days ago")
                    }
                }
            } else {
                views.setTextViewText(R.id.tv_widget_days, "--")
                views.setTextViewText(R.id.tv_widget_label, "days left")
            }

            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
