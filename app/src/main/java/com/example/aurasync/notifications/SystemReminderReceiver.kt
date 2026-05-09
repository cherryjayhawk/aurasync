package com.example.aurasync.notifications

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.aurasync.R
import java.util.Calendar

class SystemReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val reminderName = intent.getStringExtra("REMINDER_NAME") ?: "Pengingat"
        val reminderId = intent.getStringExtra("REMINDER_ID") ?: "UNKNOWN"
        val daysOfWeek = intent.getStringExtra("DAYS_OF_WEEK") ?: ""
        val frequency = intent.getStringExtra("FREQUENCY") ?: "Setiap Hari"

        if (frequency != "Setiap Hari") {
            val calendar = Calendar.getInstance()
            var todayAppFormat = calendar.get(Calendar.DAY_OF_WEEK) - 1
            if (todayAppFormat == 0) todayAppFormat = 7

            val scheduledDays = daysOfWeek.split(",").mapNotNull { it.toIntOrNull() }
            if (scheduledDays.isNotEmpty() && !scheduledDays.contains(todayAppFormat)) {
                return
            }
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(context, NotificationHelper.REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Pengingat AuraSync")
            .setContentText("Waktunya untuk: $reminderName!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(reminderId.hashCode(), notification)
    }
}
