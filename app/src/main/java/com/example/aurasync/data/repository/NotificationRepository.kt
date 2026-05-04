package com.example.aurasync.data.repository

import com.example.aurasync.data.model.NotificationItem
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun getNotificationHistory(): Flow<List<NotificationItem>>
    suspend fun addNotification(notification: NotificationItem)
    suspend fun markAsRead(id: String)
    suspend fun clearOldNotifications() // Older than 30 days
}
