package com.example.aurasync.data.repository

import com.example.aurasync.data.model.NotificationItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockNotificationRepository @Inject constructor() : NotificationRepository {
    private val _history = MutableStateFlow<List<NotificationItem>>(emptyList())
    
    override fun getNotificationHistory(): Flow<List<NotificationItem>> = _history.asStateFlow()

    override suspend fun addNotification(notification: NotificationItem) {
        _history.value = listOf(notification) + _history.value
    }

    override suspend fun markAsRead(id: String) {
        _history.value = _history.value.map {
            if (it.id == id) it.copy(isRead = true) else it
        }
    }

    override suspend fun clearOldNotifications() {
        // Mock: just keep the last 50 for simplicity
        if (_history.value.size > 50) {
            _history.value = _history.value.take(50)
        }
    }
}
