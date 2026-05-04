package com.example.aurasync.data.local

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.*
import com.example.aurasync.data.local.dao.Phq9Dao
import com.example.aurasync.data.local.dao.Pmq9Dao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val phq9Dao: Phq9Dao,
    private val pmq9Dao: Pmq9Dao
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = coroutineScope {
        try {
            val unsyncedPhq9 = phq9Dao.getUnsyncedPhq9Submissions()
            val unsyncedPmq9 = pmq9Dao.getUnsyncedPmq9Submissions()

            if (unsyncedPhq9.isEmpty() && unsyncedPmq9.isEmpty()) {
                return@coroutineScope Result.success()
            }

            // Simulate API calls for each unsynced item
            val phq9Syncs = unsyncedPhq9.map { submission ->
                async {
                    // val response = api.submitPhq9(submission.toDomain())
                    // if (response.isSuccessful) phq9Dao.markAsSynced(submission.id)
                    phq9Dao.markAsSynced(submission.id)
                }
            }

            val pmq9Syncs = unsyncedPmq9.map { submission ->
                async {
                    // val response = api.submitPmq9(submission.toDomain())
                    // if (response.isSuccessful) pmq9Dao.markAsSynced(submission.id)
                    pmq9Dao.markAsSynced(submission.id)
                }
            }

            (phq9Syncs + pmq9Syncs).awaitAll()

            Result.success()
        } catch (e: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }

    companion object {
        fun startSync(context: Context) {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context).enqueueUniqueWork(
                "data_sync",
                ExistingWorkPolicy.REPLACE,
                syncRequest
            )
        }
    }
}
