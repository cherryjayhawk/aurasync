package com.example.aurasync.notifications

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.aurasync.R
import java.util.Calendar

class MedicineReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val medicineName = intent.getStringExtra("MEDICINE_NAME") ?: "Obat"
        val medicineId = intent.getStringExtra("MEDICINE_ID") ?: "UNKNOWN"
        val daysOfWeek = intent.getStringExtra("DAYS_OF_WEEK") ?: ""
        val frequency = intent.getStringExtra("FREQUENCY") ?: "Setiap Hari"

        // Check if today matches the schedule if frequency is not everyday
        if (frequency != "Setiap Hari") {
            val calendar = Calendar.getInstance()
            // Calendar.DAY_OF_WEEK: Sunday = 1, Monday = 2, ..., Saturday = 7
            // Our daysOfWeek uses 1=Senin, 2=Selasa, ..., 7=Minggu
            var todayAppFormat = calendar.get(Calendar.DAY_OF_WEEK) - 1
            if (todayAppFormat == 0) todayAppFormat = 7 // Sunday

            val scheduledDays = daysOfWeek.split(",").mapNotNull { it.toIntOrNull() }
            if (scheduledDays.isNotEmpty() && !scheduledDays.contains(todayAppFormat)) {
                // Today is not scheduled, skip notification
                return
            }
        }

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(context, NotificationHelper.REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("Pengingat Obat")
            .setContentText("Waktunya minum $medicineName!")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(medicineId.hashCode(), notification)
    }
}
