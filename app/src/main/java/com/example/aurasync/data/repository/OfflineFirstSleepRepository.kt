package com.example.aurasync.data.repository

import com.example.aurasync.data.local.dao.SleepDao
import com.example.aurasync.data.local.entity.SleepEntity
import com.example.aurasync.data.model.SleepRecord
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineFirstSleepRepository @Inject constructor(
    private val sleepDao: SleepDao,
    private val authRepository: AuthRepository
) : SleepRepository {

    override fun getSleepRecords(): Flow<List<SleepRecord>> {
        val userId = authRepository.getCurrentUser()?.id
        return if (userId == null) flowOf(emptyList())
        else sleepDao.getSleepRecordsByUserId(userId).map { entities ->
            entities.map { SleepRecord(it.id, it.userId, it.durationHours, it.quality, it.note, it.date, it.isSynced) }
        }
    }

    override suspend fun saveSleepRecord(duration: Float, quality: Int, note: String?): Result<Unit> {
        return try {
            val userId = authRepository.getCurrentUser()?.id ?: return Result.failure(Exception("Not logged in"))
            val record = SleepEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                durationHours = duration,
                quality = quality,
                note = note,
                date = Date(),
                isSynced = false
            )
            sleepDao.insertSleepRecord(record)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
