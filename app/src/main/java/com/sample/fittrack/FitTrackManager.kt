package com.sample.fittrack

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.core.content.edit

object FitTrackManager {

    const val ACTION_DATA_UPDATED = "com.sample.fittrack.ACTION_DATA_UPDATED"
    private const val PREFS_NAME = "com.sample.fittrack.FitTrackWidget"
    private const val PREF_STEPS_KEY = "steps"
    private const val PREF_CALORIES_KEY = "calories"

    fun getSteps(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, 0)
        return prefs.getInt(PREF_STEPS_KEY, 0)
    }

    fun getCalories(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, 0)
        return prefs.getInt(PREF_CALORIES_KEY, 0)
    }

    fun setSteps(context: Context, steps: Int) {
        context.getSharedPreferences(PREFS_NAME, 0).edit {
            putInt(PREF_STEPS_KEY, steps)
        }
    }

    fun setCalories(context: Context, calories: Int) {
        context.getSharedPreferences(PREFS_NAME, 0).edit {
            putInt(PREF_CALORIES_KEY, calories)
        }
    }

    fun broadcastUpdate(context: Context) {
        // Send a broadcast to the app
        val appIntent = Intent(ACTION_DATA_UPDATED)
        context.sendBroadcast(appIntent)

        // Send a broadcast to the widget to trigger an update
        val widgetIntent = Intent(context, FitTrackWidget::class.java).apply {
            action = AppWidgetManager.ACTION_APPWIDGET_UPDATE
            val appWidgetIds = AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, FitTrackWidget::class.java))
            putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, appWidgetIds)
        }
        context.sendBroadcast(widgetIntent)
    }
}
