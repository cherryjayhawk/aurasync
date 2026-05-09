package com.example.aurasync.data.local.dao

import androidx.room.*
import com.example.aurasync.data.local.entity.SystemReminderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SystemReminderDao {
    @Query("SELECT * FROM system_reminders")
    fun getAllReminders(): Flow<List<SystemReminderEntity>>

    @Query("SELECT * FROM system_reminders WHERE id = :id LIMIT 1")
    suspend fun getReminderById(id: String): SystemReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: SystemReminderEntity)

    @Delete
    suspend fun deleteReminder(reminder: SystemReminderEntity)
}
