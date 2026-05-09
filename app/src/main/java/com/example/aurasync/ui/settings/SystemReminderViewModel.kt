package com.example.aurasync.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aurasync.data.local.entity.SystemReminderEntity
import com.example.aurasync.data.repository.SystemReminderRepository
import com.example.aurasync.notifications.SystemReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SystemReminderViewModel @Inject constructor(
    private val repository: SystemReminderRepository,
    private val scheduler: SystemReminderScheduler
) : ViewModel() {
    
    val reminders = repository.getAllReminders()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Seed default reminders if empty
        viewModelScope.launch {
            val list = repository.getAllReminders().stateIn(viewModelScope).value
            if (list.isEmpty()) {
                val defaults = listOf(
                    SystemReminderEntity("sleep", "Waktu Tidur", "Setiap Hari", "", 21, 0),
                    SystemReminderEntity("pmq9", "Kuesioner PMQ-9", "Mingguan", "1", 8, 0),
                    SystemReminderEntity("phq9", "Kuesioner PHQ-9", "Mingguan", "4", 8, 0),
                    SystemReminderEntity("journal", "Jurnal Harian", "Setiap Hari", "", 20, 0)
                )
                defaults.forEach { 
                    repository.insertReminder(it)
                    scheduler.schedule(it)
                }
            }
        }
    }

    fun updateReminder(id: String, name: String, frequency: String, daysOfWeek: String, hour: Int, minute: Int, isEnabled: Boolean = true) {
        viewModelScope.launch {
            val reminder = SystemReminderEntity(
                id = id,
                name = name,
                frequency = frequency,
                daysOfWeek = daysOfWeek,
                timeHour = hour,
                timeMinute = minute,
                isEnabled = isEnabled
            )
            repository.insertReminder(reminder)
            if (isEnabled) {
                scheduler.schedule(reminder)
            } else {
                scheduler.cancel(reminder)
            }
        }
    }
}
