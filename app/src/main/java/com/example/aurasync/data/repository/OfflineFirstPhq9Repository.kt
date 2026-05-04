package com.example.aurasync.data.repository

import android.content.Context
import com.example.aurasync.data.local.SyncWorker
import com.example.aurasync.data.local.dao.Phq9Dao
import com.example.aurasync.data.local.entity.Phq9Entity
import com.example.aurasync.data.model.Phq9Submission
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineFirstPhq9Repository @Inject constructor(
    private val phq9Dao: Phq9Dao,
    private val context: Context
) : Phq9Repository {
    override fun getPhq9History(): Flow<List<Phq9Submission>> {
        return phq9Dao.getAllPhq9Submissions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun submitPhq9(submission: Phq9Submission): Result<Unit> {
        return try {
            val entity = Phq9Entity.fromDomain(submission)
            phq9Dao.insertPhq9Submission(entity)
            
            // Trigger sync
            SyncWorker.startSync(context)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getLatestSubmission(): Phq9Submission? {
        return phq9Dao.getLatestPhq9Submission()?.toDomain()
    }
}
