package com.miobudget.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import org.json.JSONObject

class BudgetWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId)
        }
    }

    companion object {
        private const val PREFS_NAME = "MioBudgetWidgetPrefs"
        private const val KEY_JSON = "widget_stats_json"

        fun saveStatsAndUpdate(context: Context, jsonStats: String) {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_JSON, jsonStats)
                .commit()

            updateAllWidgets(context)
        }

        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, BudgetWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            for (id in ids) {
                updateSingleWidget(context, manager, id)
            }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val views = RemoteViews(context.packageName, R.layout.widget_budget)
            val rawJson = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_JSON, null)

            if (rawJson != null) {
                try {
                    val obj = JSONObject(rawJson)
                    val isNegative = obj.optBoolean("isNegative", false)

                    views.setTextViewText(R.id.widgetMonth, obj.optString("monthLabel", "MESE"))
                    views.setTextViewText(R.id.widgetSpendable, obj.optString("spendable", "0,00 €"))
                    views.setTextColor(
                        R.id.widgetSpendable,
                        Color.parseColor(if (isNegative) "#FF454D" else "#FFFFFF")
                    )
                    views.setTextViewText(R.id.widgetDaily, obj.optString("dailyText", ""))
                    views.setTextViewText(R.id.widgetIncome, obj.optString("income", "+0 €"))
                    views.setTextViewText(R.id.widgetExpense, obj.optString("expense", "-0 €"))
                    views.setTextViewText(R.id.widgetSaved, obj.optString("saved", "0 €"))
                } catch (_: Exception) {
                }
            }

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widgetRoot, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}