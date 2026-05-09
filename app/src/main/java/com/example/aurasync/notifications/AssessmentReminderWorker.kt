package com.example.aurasync.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.Calendar
import java.util.concurrent.TimeUnit

@HiltWorker
class AssessmentReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val calendar = Calendar.getInstance()
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val weekOfYear = calendar.get(Calendar.WEEK_OF_YEAR)

        // Alternate PHQ-9 and PMQ-9 on Mondays
        val type = if (dayOfWeek == Calendar.MONDAY) {
            if (weekOfYear % 2 == 0) "phq9" else "pmq9"
        } else {
            "daily"
        }
        
        when (type) {
            "phq9" -> notificationHelper.showAssessmentReminder(
                "Waktunya PHQ-9",
                "Silakan isi kuesioner depresi dua mingguan Anda."
            )
            "pmq9" -> notificationHelper.showAssessmentReminder(
                "Waktunya PMQ-9",
                "Silakan isi kuesioner mania dua mingguan Anda."
            )
            else -> notificationHelper.showAssessmentReminder(
                "Pengingat AuraSync",
                "Jangan lupa catat mood, obat, tidur, dan jurnal Anda hari ini!"
            )
        }
        
        return Result.success()
    }

    companion object {
        fun scheduleDailyReminder(context: Context, hour: Int = 8, minute: Int = 0) {
            val workRequest = PeriodicWorkRequestBuilder<AssessmentReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(calculateInitialDelay(hour, minute), TimeUnit.MILLISECONDS)
                .setInputData(workDataOf("type" to "daily"))
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "daily_reminder",
                ExistingPeriodicWorkPolicy.REPLACE,
                workRequest
            )
        }

        private fun calculateInitialDelay(hour: Int, minute: Int): Long {
            val calendar = Calendar.getInstance()
            val now = calendar.timeInMillis
            
            calendar.set(Calendar.HOUR_OF_DAY, hour)
            calendar.set(Calendar.MINUTE, minute)
            calendar.set(Calendar.SECOND, 0)
            
            if (calendar.timeInMillis <= now) {
                calendar.add(Calendar.DAY_OF_YEAR, 1)
            }
            
            return calendar.timeInMillis - now
        }
    }
}
