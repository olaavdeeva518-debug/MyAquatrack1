package com.example.myaquatrack

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WaterStorage {

    private const val PREFS_NAME = "AquaTrack"
    private const val RECORDS_KEY = "water_records"

    private fun prefs(context: Context) =
        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

    fun today(): String {
        return SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        ).format(Date())
    }

    fun getRecords(context: Context): JSONArray {
        val data = prefs(context)
            .getString(RECORDS_KEY, "[]") ?: "[]"

        return JSONArray(data)
    }

    fun addWater(context: Context, amount: Int) {
        val records = getRecords(context)

        val record = JSONObject()

        record.put("id", System.currentTimeMillis())
        record.put("amount", amount)
        record.put("date", today())
        record.put(
            "time",
            SimpleDateFormat(
                "HH:mm",
                Locale.getDefault()
            ).format(Date())
        )

        records.put(record)

        prefs(context).edit()
            .putString(RECORDS_KEY, records.toString())
            .apply()
    }

    fun getTodayTotal(context: Context): Int {
        val records = getRecords(context)
        var total = 0

        for (i in 0 until records.length()) {
            val record = records.getJSONObject(i)

            if (record.getString("date") == today()) {
                total += record.getInt("amount")
            }
        }

        return total
    }

    fun getGoal(context: Context): Int {
        return prefs(context).getInt("daily_goal", 2000)
    }

    fun setGoal(context: Context, goal: Int) {
        prefs(context).edit()
            .putInt("daily_goal", goal.coerceAtLeast(100))
            .apply()
    }
}