package com.example.aurasync.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockSettingsRepository @Inject constructor() : SettingsRepository {
    private val _isQuietHoursEnabled = MutableStateFlow(true)
    private val _quietHoursStart = MutableStateFlow(22)
    private val _quietHoursEnd = MutableStateFlow(7)
    private val _theme = MutableStateFlow("system")
    private val _fontSize = MutableStateFlow("medium")
    private val _language = MutableStateFlow("id")
    private val _notifications = MutableStateFlow(mapOf(
        "reminder" to true,
        "risk_alert" to true,
        "streak" to true,
        "system" to true
    ))
    private val _emergencyContactName = MutableStateFlow("")
    private val _emergencyContactPhone = MutableStateFlow("")
    private val _onboardingCompleted = MutableStateFlow(false)

    override fun isQuietHoursEnabled(): Flow<Boolean> = _isQuietHoursEnabled.asStateFlow()
    override fun getQuietHoursStart(): Flow<Int> = _quietHoursStart.asStateFlow()
    override fun getQuietHoursEnd(): Flow<Int> = _quietHoursEnd.asStateFlow()
    override suspend fun setQuietHours(enabled: Boolean, start: Int, end: Int) {
        _isQuietHoursEnabled.value = enabled
        _quietHoursStart.value = start
        _quietHoursEnd.value = end
    }

    override fun getThemePreference(): Flow<String> = _theme.asStateFlow()
    override suspend fun setThemePreference(theme: String) { _theme.value = theme }

    override fun getFontSizePreference(): Flow<String> = _fontSize.asStateFlow()
    override suspend fun setFontSizePreference(size: String) { _fontSize.value = size }

    override fun getLanguagePreference(): Flow<String> = _language.asStateFlow()
    override suspend fun setLanguagePreference(lang: String) { _language.value = lang }

    override fun getNotificationEnabled(type: String): Flow<Boolean> = 
        _notifications.asStateFlow().map { it[type] ?: true }
    
    override suspend fun setNotificationEnabled(type: String, enabled: Boolean) {
        _notifications.value = _notifications.value + (type to enabled)
    }

    override fun getEmergencyContactName(): Flow<String> = _emergencyContactName.asStateFlow()
    override fun getEmergencyContactPhone(): Flow<String> = _emergencyContactPhone.asStateFlow()
    override suspend fun updateEmergencyContact(name: String, phone: String) {
        _emergencyContactName.value = name
        _emergencyContactPhone.value = phone
    }

    override fun isOnboardingCompleted(): Flow<Boolean> = _onboardingCompleted.asStateFlow()
    override suspend fun setOnboardingCompleted(completed: Boolean) {
        _onboardingCompleted.value = completed
    }

    private val _reminderTime = MutableStateFlow("08:00:00")
    override fun getReminderTime(): Flow<String> = _reminderTime.asStateFlow()
    override suspend fun setReminderTime(time: String) { _reminderTime.value = time }

    private val _fullName = MutableStateFlow("John Doe")
    private val _dateOfBirth = MutableStateFlow("1990-01-01")
    override fun getFullName(): Flow<String> = _fullName.asStateFlow()
    override fun getDateOfBirth(): Flow<String> = _dateOfBirth.asStateFlow()
    override suspend fun updateProfile(fullName: String, dateOfBirth: String) {
        _fullName.value = fullName
        _dateOfBirth.value = dateOfBirth
    }

    override suspend fun deactivateAccount() {
        // Mock implementation
    }
}
