package com.example.aurasync

import android.app.Application
import com.example.aurasync.data.local.SyncWorker
import com.example.aurasync.notifications.AssessmentReminderWorker
import com.example.aurasync.notifications.MotivationalMessageWorker
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AuraSyncApp : Application() {
    override fun onCreate() {
        super.onCreate()
        AssessmentReminderWorker.scheduleDailyReminder(this)
        MotivationalMessageWorker.scheduleMotivationalMessages(this)
        SyncWorker.startSync(this)
    }
}
