package com.example.aurasync.data.repository

import com.example.aurasync.data.local.dao.UserDao
import com.example.aurasync.data.local.entity.UserEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class OfflineFirstSettingsRepository @Inject constructor(
    private val userDao: UserDao,
    private val authRepository: AuthRepository
) : SettingsRepository {

    private fun getUserIdFlow(): Flow<String?> = flowOf(authRepository.getCurrentUser()?.id)

    private fun <T> getSetting(defaultValue: T, mapper: (UserEntity) -> T): Flow<T> {
        return getUserIdFlow().flatMapLatest { userId ->
            if (userId == null) flowOf(defaultValue)
            else userDao.getUserById(userId).map { user ->
                user?.let { mapper(it) } ?: defaultValue
            }
        }
    }

    override fun isQuietHoursEnabled(): Flow<Boolean> = getSetting(true) { it.isQuietHoursEnabled }

    override fun getQuietHoursStart(): Flow<Int> = getSetting(22) { it.doNotDisturbStart.substringBefore(":").toIntOrNull() ?: 22 }

    override fun getQuietHoursEnd(): Flow<Int> = getSetting(7) { it.doNotDisturbEnd.substringBefore(":").toIntOrNull() ?: 7 }

    override suspend fun setQuietHours(enabled: Boolean, start: Int, end: Int) {
        updateUser { it.copy(
            isQuietHoursEnabled = enabled,
            doNotDisturbStart = String.format(Locale.US, "%02d:00:00", start),
            doNotDisturbEnd = String.format(Locale.US, "%02d:00:00", end)
        )}
    }

    override fun getThemePreference(): Flow<String> = getSetting("system") { it.themePreference }

    override suspend fun setThemePreference(theme: String) {
        updateUser { it.copy(themePreference = theme) }
    }

    override fun getFontSizePreference(): Flow<String> = getSetting("medium") { it.fontSizePreference }

    override suspend fun setFontSizePreference(size: String) {
        updateUser { it.copy(fontSizePreference = size) }
    }

    override fun getLanguagePreference(): Flow<String> = getSetting("id") { it.preferredLanguage }

    override suspend fun setLanguagePreference(lang: String) {
        updateUser { it.copy(preferredLanguage = lang) }
    }

    override fun getNotificationEnabled(type: String): Flow<Boolean> = when(type) {
        "reminder" -> getSetting(true) { it.reminderEnabled }
        "risk_alert" -> getSetting(true) { it.riskAlertEnabled }
        "streak" -> getSetting(true) { it.streakNotificationEnabled }
        else -> flowOf(true)
    }

    override suspend fun setNotificationEnabled(type: String, enabled: Boolean) {
        updateUser { 
            when(type) {
                "reminder" -> it.copy(reminderEnabled = enabled)
                "risk_alert" -> it.copy(riskAlertEnabled = enabled)
                "streak" -> it.copy(streakNotificationEnabled = enabled)
                else -> it
            }
        }
    }

    override fun getReminderTime(): Flow<String> = getSetting("08:00:00") { it.reminderTime }

    override suspend fun setReminderTime(time: String) {
        updateUser { it.copy(reminderTime = time) }
    }

    override fun getEmergencyContactName(): Flow<String> = getSetting("") { it.emergencyContactName ?: "" }

    override fun getEmergencyContactPhone(): Flow<String> = getSetting("") { it.emergencyContactPhone ?: "" }

    override suspend fun updateEmergencyContact(name: String, phone: String) {
        updateUser { it.copy(emergencyContactName = name, emergencyContactPhone = phone) }
    }

    override fun getFullName(): Flow<String> = getSetting("") { it.fullName }

    override fun getDateOfBirth(): Flow<String> = getSetting("") { it.dateOfBirth ?: "" }

    override suspend fun updateProfile(fullName: String, dateOfBirth: String) {
        updateUser { it.copy(fullName = fullName, dateOfBirth = dateOfBirth) }
    }

    override fun isOnboardingCompleted(): Flow<Boolean> = getSetting(false) { it.onboardingCompleted }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        updateUser { it.copy(onboardingCompleted = completed) }
    }

    override suspend fun deactivateAccount() {
        updateUser { it.copy(isActive = false) }
    }

    private suspend fun updateUser(block: (UserEntity) -> UserEntity) {
        val userId = authRepository.getCurrentUser()?.id ?: return
        val user = userDao.getUserByIdSync(userId) ?: createDefaultUser(userId)
        userDao.insertUser(block(user))
    }

    private fun createDefaultUser(userId: String): UserEntity {
        val supabaseUser = authRepository.getCurrentUser()
        return UserEntity(
            id = userId,
            email = supabaseUser?.email ?: "",
            fullName = ""
        )
    }
}
