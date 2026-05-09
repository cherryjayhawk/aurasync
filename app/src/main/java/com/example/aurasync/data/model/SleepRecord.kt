package com.example.aurasync.data.model

import java.util.Date

data class SleepRecord(
    val id: String? = null,
    val userId: String,
    val durationHours: Float,
    val quality: Int,
    val note: String? = null,
    val date: Date = Date(),
    val isSynced: Boolean = false
)
