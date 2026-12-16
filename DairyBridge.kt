package com.doodhkhata.app

import android.content.Context
import android.content.Intent
import android.webkit.JavascriptInterface
import android.widget.Toast
import org.json.JSONObject

class DairyBridge(private val context: Context) {

    @JavascriptInterface
    fun syncWidgetData(jsonPayload: String) {
        try {
            val obj = JSONObject(jsonPayload)
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit()
                .putString("business_name", obj.optString("businessName", "DoodhKhata"))
                .putString("today_date", obj.optString("todayDate", ""))
                .putString("today_milk", obj.optString("todayMilk", "0 L"))
                .putInt("present_count", obj.optInt("presentCount", 0))
                .putInt("active_count", obj.optInt("activeCount", 0))
                .putString("cash_in_today", obj.optString("cashInToday", "₹0"))
                .putString("total_udhaar", obj.optString("totalUdhaar", "₹0"))
                .putString("month_in", obj.optString("monthIn", "₹0"))
                .putString("month_out", obj.optString("monthOut", "₹0"))
                .putString("updated_time", obj.optString("updatedTime", ""))
                .apply()

            DairyWidgetProvider.refreshAllWidgets(context)
        } catch (_: Exception) {
            // Keep UI resilient if malformed payload is passed
        }
    }

    @JavascriptInterface
    fun shareBackupJson(jsonData: String, fileName: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_SUBJECT, fileName)
            putExtra(Intent.EXTRA_TEXT, jsonData)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Save or Share DoodhKhata Backup").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        })
    }

    @JavascriptInterface
    fun showNativeToast(message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    companion object {
        const val PREFS_NAME = "doodh_khata_widget_prefs"
        const val KEY_PENDING_MARK_ALL = "pending_mark_all_present"
    }
}
