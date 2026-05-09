package com.example.aurasync.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.aurasync.R
import com.example.aurasync.data.model.NotificationItem
import com.example.aurasync.data.repository.NotificationRepository
import com.example.aurasync.data.repository.SettingsRepository
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    private val context: Context,
    private val settingsRepository: SettingsRepository,
    private val notificationRepository: NotificationRepository
) {
    private val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val REMINDER_CHANNEL_ID = "reminder_channel"
        const val RISK_CHANNEL_ID = "risk_channel"
        const val STREAK_CHANNEL_ID = "streak_channel"
        const val MOTIVATIONAL_CHANNEL_ID = "motivational_channel"
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val reminderChannel = NotificationChannel(
                REMINDER_CHANNEL_ID,
                "Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            )

            val riskChannel = NotificationChannel(
                RISK_CHANNEL_ID,
                "Risk Alerts",
                NotificationManager.IMPORTANCE_HIGH
            )

            val streakChannel = NotificationChannel(
                STREAK_CHANNEL_ID,
                "Streak Milestones",
                NotificationManager.IMPORTANCE_LOW
            )

            val motivationalChannel = NotificationChannel(
                MOTIVATIONAL_CHANNEL_ID,
                "Motivational Messages",
                NotificationManager.IMPORTANCE_LOW
            )

            notificationManager.createNotificationChannel(reminderChannel)
            notificationManager.createNotificationChannel(riskChannel)
            notificationManager.createNotificationChannel(streakChannel)
            notificationManager.createNotificationChannel(motivationalChannel)
        }
    }

    private suspend fun isQuietHours(): Boolean {
        if (!settingsRepository.isQuietHoursEnabled().first()) return false
        
        val start = settingsRepository.getQuietHoursStart().first()
        val end = settingsRepository.getQuietHoursEnd().first()
        val now = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

        return if (start < end) {
            now in start until end
        } else {
            now >= start || now < end
        }
    }

    suspend fun showAssessmentReminder(title: String, message: String) {
        if (isQuietHours()) return

        val notification = NotificationCompat.Builder(context, REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
        saveNotification(title, message, "reminder")
    }

    suspend fun showRiskAlert(title: String, message: String) {
        // Risk alerts bypass quiet hours
        val notification = NotificationCompat.Builder(context, RISK_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
        saveNotification(title, message, "risk_alert")
    }

    suspend fun showMotivationalMessage(message: String) {
        if (isQuietHours()) return

        val title = "Inspirasi Hari Ini"
        val notification = NotificationCompat.Builder(context, MOTIVATIONAL_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
        saveNotification(title, message, "motivational")
    }

    suspend fun showStreakMilestone(message: String) {
        if (isQuietHours()) return

        val title = "Hebat!"
        val notification = NotificationCompat.Builder(context, STREAK_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt(), notification)
        saveNotification(title, message, "streak")
    }

    private suspend fun saveNotification(title: String, message: String, type: String) {
        notificationRepository.addNotification(
            NotificationItem(
                id = UUID.randomUUID().toString(),
                title = title,
                message = message,
                type = type
            )
        )
    }
}
