package com.example.aurasync.data.repository

import android.content.Context
import com.example.aurasync.data.local.SyncWorker
import com.example.aurasync.data.local.dao.Pmq9Dao
import com.example.aurasync.data.local.entity.Pmq9Entity
import com.example.aurasync.data.model.Pmq9Submission
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineFirstPmq9Repository @Inject constructor(
    private val pmq9Dao: Pmq9Dao,
    private val context: Context
) : Pmq9Repository {
    override fun getPmq9History(): Flow<List<Pmq9Submission>> {
        return pmq9Dao.getAllPmq9Submissions().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun submitPmq9(submission: Pmq9Submission): Result<Unit> {
        return try {
            val entity = Pmq9Entity.fromDomain(submission)
            pmq9Dao.insertPmq9Submission(entity)
            
            // Trigger sync
            SyncWorker.startSync(context)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getLatestSubmission(): Pmq9Submission? {
        return pmq9Dao.getLatestPmq9Submission()?.toDomain()
    }
}
