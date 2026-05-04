package com.example.aurasync.data.local.dao

import androidx.room.*
import com.example.aurasync.data.local.entity.Phq9Entity
import kotlinx.coroutines.flow.Flow

@Dao
interface Phq9Dao {
    @Query("SELECT * FROM phq9_submissions ORDER BY submittedAt DESC")
    fun getAllPhq9Submissions(): Flow<List<Phq9Entity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhq9Submission(submission: Phq9Entity)

    @Query("SELECT * FROM phq9_submissions WHERE isSynced = 0")
    suspend fun getUnsyncedPhq9Submissions(): List<Phq9Entity>

    @Query("SELECT * FROM phq9_submissions ORDER BY submittedAt DESC LIMIT 1")
    suspend fun getLatestPhq9Submission(): Phq9Entity?

    @Query("UPDATE phq9_submissions SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
}
