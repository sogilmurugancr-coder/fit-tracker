package com.sample.fittrack

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class FitTrackWidget : AppWidgetProvider() {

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
        const val ACTION_START = "com.sample.fittrack.ACTION_START"
        const val ACTION_STOP = "com.sample.fittrack.ACTION_STOP"
        const val ACTION_REFRESH = "com.sample.fittrack.ACTION_REFRESH"

        internal fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_fittrack)
            val steps = FitTrackManager.getSteps(context)
            val calories = FitTrackManager.getCalories(context)

            views.setTextViewText(R.id.widgetSteps, "Steps: $steps")
            views.setTextViewText(R.id.widgetCalories, "Calories: $calories kcal")

            // Set up pending intents for buttons
            val startIntent = Intent(context, WidgetBroadcastReceiver::class.java).apply {
                action = ACTION_START
            }
            val startPendingIntent = PendingIntent.getBroadcast(
                context, 0, startIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widgetStart, startPendingIntent)

            val stopIntent = Intent(context, WidgetBroadcastReceiver::class.java).apply {
                action = ACTION_STOP
            }
            val stopPendingIntent = PendingIntent.getBroadcast(
                context, 1, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widgetStop, stopPendingIntent)

            val refreshIntent = Intent(context, WidgetBroadcastReceiver::class.java).apply {
                action = ACTION_REFRESH
            }
            val refreshPendingIntent = PendingIntent.getBroadcast(
                context, 2, refreshIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widgetRefresh, refreshPendingIntent)


            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}

class WidgetBroadcastReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            FitTrackWidget.ACTION_START -> {
                var steps = FitTrackManager.getSteps(context)
                var calories = FitTrackManager.getCalories(context)
                steps += 100
                calories += 5
                FitTrackManager.setSteps(context, steps)
                FitTrackManager.setCalories(context, calories)
                FitTrackManager.broadcastUpdate(context)
            }
            FitTrackWidget.ACTION_STOP -> {
                FitTrackManager.setSteps(context, 0)
                FitTrackManager.setCalories(context, 0)
                FitTrackManager.broadcastUpdate(context)
            }
            FitTrackWidget.ACTION_REFRESH -> {
                FitTrackManager.broadcastUpdate(context)
            }
        }
    }
}
