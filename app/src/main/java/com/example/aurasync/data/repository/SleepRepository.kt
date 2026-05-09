package com.example.aurasync.data.repository

import com.example.aurasync.data.model.SleepRecord
import kotlinx.coroutines.flow.Flow

interface SleepRepository {
    fun getSleepRecords(): Flow<List<SleepRecord>>
    suspend fun saveSleepRecord(duration: Float, quality: Int, note: String?): Result<Unit>
}
