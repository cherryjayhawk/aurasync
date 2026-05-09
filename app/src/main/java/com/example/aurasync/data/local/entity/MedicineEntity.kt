package com.example.aurasync.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "medicines")
data class MedicineEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val frequency: String, // EVERYDAY, CERTAIN_DAYS
    val daysOfWeek: String, // Comma separated, e.g., "1,3,5" for Mon,Wed,Fri
    val timeHour: Int,
    val timeMinute: Int,
    val isActive: Boolean = true,
    val userId: String = "",
    val isSynced: Boolean = false
)
