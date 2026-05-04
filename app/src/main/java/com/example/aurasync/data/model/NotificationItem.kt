package com.example.aurasync.data.model

import java.util.Date

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val type: String, // reminder, risk_alert, streak, system
    val sentAt: Date = Date(),
    val isRead: Boolean = false
)
