package com.example.aurasync.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aurasync.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isQuietHoursEnabled: Boolean = true,
    val quietHoursStart: Int = 22,
    val quietHoursEnd: Int = 7,
    val theme: String = "system",
    val fontSize: String = "medium",
    val language: String = "id",
    val reminderEnabled: Boolean = true,
    val riskAlertEnabled: Boolean = true,
    val streakEnabled: Boolean = true,
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val isOnboardingCompleted: Boolean = false,
    val fullName: String = "",
    val dateOfBirth: String = "",
    val reminderTime: String = "08:00:00"
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository,
    private val authRepository: com.example.aurasync.data.repository.AuthRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.isQuietHoursEnabled(),
        repository.getQuietHoursStart(),
        repository.getQuietHoursEnd(),
        repository.getThemePreference(),
        repository.getFontSizePreference(),
        repository.getLanguagePreference(),
        repository.getNotificationEnabled("reminder"),
        repository.getNotificationEnabled("risk_alert"),
        repository.getNotificationEnabled("streak"),
        repository.getEmergencyContactName(),
        repository.getEmergencyContactPhone(),
        repository.isOnboardingCompleted(),
        repository.getFullName(),
        repository.getDateOfBirth(),
        repository.getReminderTime()
    ) { args ->
        SettingsUiState(
            isQuietHoursEnabled = args[0] as Boolean,
            quietHoursStart = args[1] as Int,
            quietHoursEnd = args[2] as Int,
            theme = args[3] as String,
            fontSize = args[4] as String,
            language = args[5] as String,
            reminderEnabled = args[6] as Boolean,
            riskAlertEnabled = args[7] as Boolean,
            streakEnabled = args[8] as Boolean,
            emergencyContactName = args[9] as String,
            emergencyContactPhone = args[10] as String,
            isOnboardingCompleted = args[11] as Boolean,
            fullName = args[12] as String,
            dateOfBirth = args[13] as String,
            reminderTime = args[14] as String
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun toggleQuietHours(enabled: Boolean) {
        viewModelScope.launch {
            val state = uiState.value
            repository.setQuietHours(enabled, state.quietHoursStart, state.quietHoursEnd)
        }
    }

    fun setTheme(theme: String) {
        viewModelScope.launch { repository.setThemePreference(theme) }
    }

    fun setFontSize(size: String) {
        viewModelScope.launch { repository.setFontSizePreference(size) }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch { repository.setLanguagePreference(lang) }
    }

    fun toggleNotification(type: String, enabled: Boolean) {
        viewModelScope.launch { repository.setNotificationEnabled(type, enabled) }
    }

    fun setReminderTime(context: android.content.Context, time: String) {
        viewModelScope.launch {
            repository.setReminderTime(time)
            val parts = time.split(":")
            if (parts.size >= 2) {
                val hour = parts[0].toIntOrNull() ?: 8
                val minute = parts[1].toIntOrNull() ?: 0
                com.example.aurasync.notifications.AssessmentReminderWorker.scheduleDailyReminder(context, hour, minute)
            }
        }
    }

    fun updateEmergencyContact(name: String, phone: String) {
        viewModelScope.launch { repository.updateEmergencyContact(name, phone) }
    }

    fun completeOnboarding() {
        viewModelScope.launch { repository.setOnboardingCompleted(true) }
    }

    fun updateProfile(fullName: String, dateOfBirth: String) {
        viewModelScope.launch { repository.updateProfile(fullName, dateOfBirth) }
    }

    fun deactivateAccount(onComplete: () -> Unit) {
        viewModelScope.launch {
            repository.deactivateAccount()
            authRepository.logout()
            onComplete()
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onComplete()
        }
    }
}
