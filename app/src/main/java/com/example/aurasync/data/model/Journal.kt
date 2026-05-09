package com.example.aurasync.data.model

import java.util.Date

data class Journal(
    val id: String? = null,
    val userId: String,
    val content: String,
    val date: Date = Date(),
    val isSynced: Boolean = false
)
