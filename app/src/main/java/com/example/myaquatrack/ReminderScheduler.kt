package com.example.myaquatrack

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock

object ReminderScheduler {

    private fun getPendingIntent(
        context: Context
    ): PendingIntent {

        val intent = Intent(
            context,
            ReminderReceiver::class.java
        )

        return PendingIntent.getBroadcast(
            context,
            100,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun schedule(context: Context, minutes: Int) {

        val manager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        val interval = minutes.coerceAtLeast(1) * 60000L

        val pendingIntent = getPendingIntent(context)

        manager.cancel(pendingIntent)

        manager.setInexactRepeating(
            AlarmManager.ELAPSED_REALTIME_WAKEUP,
            SystemClock.elapsedRealtime() + interval,
            interval,
            pendingIntent
        )
    }

    fun cancel(context: Context) {

        val manager = context.getSystemService(
            Context.ALARM_SERVICE
        ) as AlarmManager

        manager.cancel(getPendingIntent(context))
    }
}