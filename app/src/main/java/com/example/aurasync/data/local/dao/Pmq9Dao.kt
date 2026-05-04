package com.example.aurasync.data.local.dao

import androidx.room.*
import com.example.aurasync.data.local.entity.Pmq9Entity
import kotlinx.coroutines.flow.Flow

@Dao
interface Pmq9Dao {
    @Query("SELECT * FROM pmq9_submissions ORDER BY submittedAt DESC")
    fun getAllPmq9Submissions(): Flow<List<Pmq9Entity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPmq9Submission(submission: Pmq9Entity)

    @Query("SELECT * FROM pmq9_submissions WHERE isSynced = 0")
    suspend fun getUnsyncedPmq9Submissions(): List<Pmq9Entity>

    @Query("SELECT * FROM pmq9_submissions ORDER BY submittedAt DESC LIMIT 1")
    suspend fun getLatestPmq9Submission(): Pmq9Entity?

    @Query("UPDATE pmq9_submissions SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
}
