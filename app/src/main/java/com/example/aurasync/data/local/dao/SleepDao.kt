package com.example.aurasync.data.local.dao

import androidx.room.*
import com.example.aurasync.data.local.entity.SleepEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SleepDao {
    @Query("SELECT * FROM sleep_records WHERE userId = :userId ORDER BY date DESC")
    fun getSleepRecordsByUserId(userId: String): Flow<List<SleepEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSleepRecord(record: SleepEntity)

    @Query("SELECT * FROM sleep_records WHERE isSynced = 0")
    suspend fun getUnsyncedSleepRecords(): List<SleepEntity>

    @Query("UPDATE sleep_records SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
}
