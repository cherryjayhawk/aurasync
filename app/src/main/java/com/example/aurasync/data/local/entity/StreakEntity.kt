package com.example.aurasync.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "streaks")
data class StreakEntity(
    @PrimaryKey val userId: String,
    val streakCount: Int,
    val lastAssessmentDate: Date?
)
