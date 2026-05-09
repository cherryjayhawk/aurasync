package com.example.aurasync.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "journals")
data class JournalEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val content: String,
    val date: Date,
    val isSynced: Boolean = false,
    val isActive: Boolean = true
)
