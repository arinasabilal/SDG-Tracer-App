// LOKASI FILE: app/src/main/java/com/example/apk/notif/ReminderScheduler.kt
package com.example.apk.notif

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.util.Calendar

object ReminderPrefs {
    private const val PREF_NAME = "levelup_reminder_prefs"
    private const val KEY_ENABLED = "smart_reminder_enabled"
    private const val KEY_BED_MIN = "bed_minutes"
    private const val KEY_WAKE_MIN = "wake_minutes"
    private const val KEY_WIND_MIN = "wind_down_minutes"

    fun enabled(context: Context): Boolean {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_ENABLED, true)
    }

    fun setEnabled(context: Context, value: Boolean) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, value)
            .apply()
    }

    fun getBedMinutes(context: Context): Int {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_BED_MIN, 22 * 60 + 30)
    }

    fun getWindDownMinutes(context: Context): Int {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_WIND_MIN, 30)
    }

    fun setSleep(context: Context, bedMinutes: Int, wakeMinutes: Int, windDownMinutes: Int) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt(KEY_BED_MIN, bedMinutes)
            .putInt(KEY_WAKE_MIN, wakeMinutes)
            .putInt(KEY_WIND_MIN, windDownMinutes)
            .apply()
    }

    fun setTasks(context: Context, tasks: List<Pair<String, String>>) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putInt("pending_task_count", tasks.size)
            .apply()
    }

    fun clearUserData(context: Context) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}

object ReminderScheduler {
    private const val REQ_DEPARTURE = 2001
    private const val REQ_NIGHT = 2002

    fun rescheduleAll(context: Context) {
        if (!ReminderPrefs.enabled(context)) {
            cancelAll(context)
            return
        }

        // 1. Pengingat pagi pukul 07:00
        scheduleDaily(context, REQ_DEPARTURE, ReminderReceiver.TYPE_DEPARTURE, 7, 0)

        // 2. Pengingat malam sesuai jam tidur dikurangi waktu persiapan (wind-down)
        val targetMin = (ReminderPrefs.getBedMinutes(context) - ReminderPrefs.getWindDownMinutes(context) + 1440) % 1440
        scheduleDaily(context, REQ_NIGHT, ReminderReceiver.TYPE_NIGHT, targetMin / 60, targetMin % 60)
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        listOf(
            REQ_DEPARTURE to ReminderReceiver.TYPE_DEPARTURE,
            REQ_NIGHT to ReminderReceiver.TYPE_NIGHT
        ).forEach { (reqCode, type) ->
            val pi = buildPendingIntent(context, reqCode, type)
            alarmManager.cancel(pi)
        }
    }

    private fun scheduleDaily(
        context: Context,
        requestCode: Int,
        type: String,
        hour: Int,
        minute: Int
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val pendingIntent = buildPendingIntent(context, requestCode, type)
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            cal.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    private fun buildPendingIntent(context: Context, requestCode: Int, type: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(ReminderReceiver.EXTRA_TYPE, type)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}