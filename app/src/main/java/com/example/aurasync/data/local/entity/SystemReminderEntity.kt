package com.example.aurasync.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "system_reminders")
data class SystemReminderEntity(
    @PrimaryKey val id: String, // e.g. "sleep", "phq9", "pmq9", "journal"
    val name: String,
    val frequency: String, // "Setiap Hari", "Hari Tertentu", "Mingguan"
    val daysOfWeek: String, // "1,2,3"
    val timeHour: Int,
    val timeMinute: Int,
    val isEnabled: Boolean = true
)
