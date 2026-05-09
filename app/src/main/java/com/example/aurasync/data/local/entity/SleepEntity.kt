package com.example.aurasync.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "sleep_records")
data class SleepEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val durationHours: Float,
    val quality: Int, // 1-5
    val note: String? = null,
    val date: Date,
    val isSynced: Boolean = false
)
