package com.example.aurasync.data.local.dao

import androidx.room.*
import com.example.aurasync.data.local.entity.StreakEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StreakDao {
    @Query("SELECT * FROM streaks WHERE userId = :userId")
    fun getStreakByUserId(userId: String): Flow<StreakEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStreak(streak: StreakEntity)

    @Query("UPDATE streaks SET streakCount = streakCount + 1, lastAssessmentDate = :date WHERE userId = :userId")
    suspend fun incrementStreak(userId: String, date: java.util.Date)

    @Query("UPDATE streaks SET streakCount = 0 WHERE userId = :userId")
    suspend fun resetStreak(userId: String)
}
