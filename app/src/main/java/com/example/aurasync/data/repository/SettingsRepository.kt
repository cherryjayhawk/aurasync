package com.example.aurasync.data.repository

import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun isQuietHoursEnabled(): Flow<Boolean>
    fun getQuietHoursStart(): Flow<Int>
    fun getQuietHoursEnd(): Flow<Int>
    suspend fun setQuietHours(enabled: Boolean, start: Int, end: Int)

    fun getThemePreference(): Flow<String> // light, dark, system
    suspend fun setThemePreference(theme: String)

    fun getFontSizePreference(): Flow<String> // small, medium, large
    suspend fun setFontSizePreference(size: String)

    fun getLanguagePreference(): Flow<String> // id, en
    suspend fun setLanguagePreference(lang: String)

    fun getNotificationEnabled(type: String): Flow<Boolean>
    suspend fun setNotificationEnabled(type: String, enabled: Boolean)

    fun getReminderTime(): Flow<String>
    suspend fun setReminderTime(time: String)

    fun getEmergencyContactName(): Flow<String>
    fun getEmergencyContactPhone(): Flow<String>
    suspend fun updateEmergencyContact(name: String, phone: String)
    
    fun getFullName(): Flow<String>
    fun getDateOfBirth(): Flow<String>
    suspend fun updateProfile(fullName: String, dateOfBirth: String)

    fun isOnboardingCompleted(): Flow<Boolean>
    suspend fun setOnboardingCompleted(completed: Boolean)

    suspend fun deactivateAccount()
}
