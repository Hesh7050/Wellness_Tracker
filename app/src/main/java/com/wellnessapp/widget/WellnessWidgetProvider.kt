package com.wellnessapp.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.wellnessapp.MainActivity
import com.wellnessapp.R
import com.wellnessapp.data.DataManager

class WellnessWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Called when the first widget is created
    }

    override fun onDisabled(context: Context) {
        // Called when the last widget is deleted
    }

    companion object {
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val dataManager = DataManager(context)
            val todayProgress = dataManager.getTodayHabitCompletionPercentage()
            val habits = dataManager.getHabits()
            val completedHabits = habits.count { habit ->
                val progress = dataManager.getTodayHabitProgress(habit.id)
                progress.isCompleted
            }

            // Create an Intent to launch MainActivity
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Construct the RemoteViews object
            val views = RemoteViews(context.packageName, R.layout.widget_wellness)

            // Update the widget content
            views.setTextViewText(R.id.widget_title, context.getString(R.string.widget_title))
            views.setTextViewText(
                R.id.widget_progress_text,
                context.getString(
                    R.string.widget_habits_completed,
                    completedHabits,
                    habits.size
                )
            )
            views.setTextViewText(
                R.id.widget_percentage,
                "${String.format("%.0f", todayProgress)}%"
            )
            views.setTextViewText(
                R.id.widget_tap_text,
                context.getString(R.string.widget_tap_to_open)
            )

            // Set the progress bar
            views.setProgressBar(R.id.widget_progress_bar, 100, todayProgress.toInt(), false)

            // Set the click listener
            views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

            // Tell the AppWidgetManager to perform an update on the current app widget
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
