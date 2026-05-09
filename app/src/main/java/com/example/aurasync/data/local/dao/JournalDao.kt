package com.example.aurasync.data.local.dao

import androidx.room.*
import com.example.aurasync.data.local.entity.JournalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalDao {
    @Query("SELECT * FROM journals WHERE userId = :userId AND isActive = 1 ORDER BY date DESC")
    fun getJournalsByUserId(userId: String): Flow<List<JournalEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournal(journal: JournalEntity)

    @Query("SELECT * FROM journals WHERE isSynced = 0")
    suspend fun getUnsyncedJournals(): List<JournalEntity>

    @Query("UPDATE journals SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
}
