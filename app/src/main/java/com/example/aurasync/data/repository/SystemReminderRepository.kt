package com.example.aurasync.data.repository

import com.example.aurasync.data.local.dao.SystemReminderDao
import com.example.aurasync.data.local.entity.SystemReminderEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SystemReminderRepository @Inject constructor(
    private val systemReminderDao: SystemReminderDao
) {
    fun getAllReminders(): Flow<List<SystemReminderEntity>> = systemReminderDao.getAllReminders()
    suspend fun getReminderById(id: String): SystemReminderEntity? = systemReminderDao.getReminderById(id)
    suspend fun insertReminder(reminder: SystemReminderEntity) = systemReminderDao.insertReminder(reminder)
    suspend fun deleteReminder(reminder: SystemReminderEntity) = systemReminderDao.deleteReminder(reminder)
}
