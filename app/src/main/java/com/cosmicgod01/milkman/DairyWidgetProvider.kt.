package com.doodhkhata.app

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DairyWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateWidgetView(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH_WIDGET -> {
                refreshAllWidgets(context)
                Toast.makeText(context, "DoodhKhata widget refreshed", Toast.LENGTH_SHORT).show()
            }
            ACTION_MARK_ALL_PRESENT -> {
                val prefs = context.getSharedPreferences(DairyBridge.PREFS_NAME, Context.MODE_PRIVATE)
                val activeCount = prefs.getInt("active_count", 0)
                val timeNow = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
                prefs.edit()
                    .putBoolean(DairyBridge.KEY_PENDING_MARK_ALL, true)
                    .putInt("present_count", activeCount)
                    .putString("updated_time", timeNow)
                    .apply()
                refreshAllWidgets(context)
                Toast.makeText(context, "All active customers marked Present", Toast.LENGTH_SHORT).show()
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.doodhkhata.app.ACTION_REFRESH_WIDGET"
        const val ACTION_MARK_ALL_PRESENT = "com.doodhkhata.app.ACTION_MARK_ALL_PRESENT"

        fun refreshAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, DairyWidgetProvider::class.java))
            for (id in ids) {
                updateWidgetView(context, manager, id)
            }
        }

        private fun updateWidgetView(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefs = context.getSharedPreferences(DairyBridge.PREFS_NAME, Context.MODE_PRIVATE)
            val businessName = prefs.getString("business_name", "DoodhKhata") ?: "DoodhKhata"
            val todayMilk = prefs.getString("today_milk", "9 L") ?: "9 L"
            val presentCount = prefs.getInt("present_count", 6)
            val activeCount = prefs.getInt("active_count", 6)
            val cashInToday = prefs.getString("cash_in_today", "₹850") ?: "₹850"
            val totalUdhaar = prefs.getString("total_udhaar", "₹0") ?: "₹0"
            val updatedTime = prefs.getString("updated_time", "Tap to sync") ?: "Tap to sync"

            val views = RemoteViews(context.packageName, R.layout.widget_dairy_dashboard)
            views.setTextViewText(R.id.widgetBusinessName, businessName)
            views.setTextViewText(R.id.widgetSubtitle, "Attendance: $presentCount/$activeCount • $updatedTime")
            views.setTextViewText(R.id.widgetMilkValue, todayMilk)
            views.setTextViewText(R.id.widgetCashValue, cashInToday)
            views.setTextViewText(R.id.widgetUdhaarValue, totalUdhaar)

            // 1. Open App (Header / Milk tile)
            views.setOnClickPendingIntent(
                R.id.widgetHeaderArea,
                createActivityPendingIntent(context, 101, "OPEN_DAILY")
            )
            views.setOnClickPendingIntent(
                R.id.widgetTileMilk,
                createActivityPendingIntent(context, 102, "OPEN_DAILY")
            )

            // 2. Open Finance Tab (Cash tile)
            views.setOnClickPendingIntent(
                R.id.widgetTileCash,
                createActivityPendingIntent(context, 103, "OPEN_FINANCE")
            )

            // 3. Open Khata Tab (Udhaar tile)
            views.setOnClickPendingIntent(
                R.id.widgetTileUdhaar,
                createActivityPendingIntent(context, 104, "OPEN_KHATA")
            )

            // 4. Direct Voice Command Button
            views.setOnClickPendingIntent(
                R.id.widgetBtnVoice,
                createActivityPendingIntent(context, 105, "VOICE")
            )

            // 5. Direct Home-Screen Action: Mark All Present
            val markAllIntent = Intent(context, DairyWidgetProvider::class.java).apply {
                action = ACTION_MARK_ALL_PRESENT
            }
            val markAllPending = PendingIntent.getBroadcast(
                context,
                201,
                markAllIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widgetBtnMarkAll, markAllPending)

            // 6. Direct Home-Screen Action: Refresh
            val refreshIntent = Intent(context, DairyWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_WIDGET
            }
            val refreshPending = PendingIntent.getBroadcast(
                context,
                202,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widgetBtnRefresh, refreshPending)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        private fun createActivityPendingIntent(
            context: Context,
            requestCode: Int,
            actionName: String
        ): PendingIntent {
            val intent = Intent(context, MainActivity::class.java).apply {
                putExtra(MainActivity.EXTRA_WIDGET_ACTION, actionName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            return PendingIntent.getActivity(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
    }
}
