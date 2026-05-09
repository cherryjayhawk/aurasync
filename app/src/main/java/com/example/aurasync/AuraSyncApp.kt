package com.example.aurasync

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.example.aurasync.data.local.SyncWorker
import com.example.aurasync.notifications.AssessmentReminderWorker
import com.example.aurasync.notifications.MotivationalMessageWorker
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class AuraSyncApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        AssessmentReminderWorker.scheduleDailyReminder(this)
        MotivationalMessageWorker.scheduleMotivationalMessages(this)
        SyncWorker.startSync(this)
    }
}
