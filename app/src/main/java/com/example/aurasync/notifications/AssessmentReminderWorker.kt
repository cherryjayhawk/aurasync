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
        val type = inputData.getString("type") ?: "daily"
        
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
                "Cek Mood Harian",
                "Bagaimana perasaan Anda hari ini?"
            )
        }
        
        return Result.success()
    }

    companion object {
        fun scheduleDailyReminder(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<AssessmentReminderWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(calculateInitialDelay(8, 0), TimeUnit.MILLISECONDS)
                .setInputData(workDataOf("type" to "daily"))
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "daily_reminder",
                ExistingPeriodicWorkPolicy.KEEP,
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
