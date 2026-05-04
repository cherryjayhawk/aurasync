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
    val emergencyContactPhone: String = ""
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val repository: SettingsRepository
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
        repository.getEmergencyContactPhone()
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
            emergencyContactPhone = args[10] as String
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

    fun updateEmergencyContact(name: String, phone: String) {
        viewModelScope.launch { repository.updateEmergencyContact(name, phone) }
    }
}
