package com.example.aurasync.notifications

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.concurrent.TimeUnit

@HiltWorker
class MotivationalMessageWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(appContext, workerParams) {

    private val messages = listOf(
        "Kesehatan mental Anda penting. Terima kasih sudah peduli pada diri sendiri.",
        "Setiap langkah kecil sangat berarti dalam perjalanan pemulihan Anda.",
        "Ingatlah untuk bernapas dalam-dalam dan bersikap lembut pada diri sendiri hari ini.",
        "Anda tidak sendirian. Kami di sini untuk mendukung pemantauan emosi Anda.",
        "Hebat! Teruslah mencatat emosi Anda untuk pemahaman yang lebih baik."
    )

    override suspend fun doWork(): Result {
        val message = messages.random()
        notificationHelper.showMotivationalMessage(message)
        return Result.success()
    }

    companion object {
        fun scheduleMotivationalMessages(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<MotivationalMessageWorker>(3, TimeUnit.DAYS)
                .setInitialDelay(1, TimeUnit.DAYS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "motivational_messages",
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }
    }
}
