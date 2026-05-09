package com.example.aurasync.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val email: String,
    val fullName: String,
    val dateOfBirth: String? = null,
    val role: String = "patient",
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null,
    val preferredLanguage: String = "id",
    val reminderTime: String = "08:00:00",
    val doNotDisturbStart: String = "22:00:00",
    val doNotDisturbEnd: String = "07:00:00",
    val themePreference: String = "system",
    val fontSizePreference: String = "medium",
    val researchConsent: Boolean = false,
    val isQuietHoursEnabled: Boolean = true,
    val reminderEnabled: Boolean = true,
    
    // Independent Reminders (Assessment, Sleep, Journal)
    val assessmentReminderEnabled: Boolean = true,
    val assessmentFrequency: String = "Setiap Hari",
    val assessmentDays: String = "",
    val assessmentHour: Int = 8,
    val assessmentMinute: Int = 0,

    val sleepReminderEnabled: Boolean = true,
    val sleepFrequency: String = "Setiap Hari",
    val sleepDays: String = "",
    val sleepHour: Int = 20,
    val sleepMinute: Int = 0,

    val journalReminderEnabled: Boolean = true,
    val journalFrequency: String = "Setiap Hari",
    val journalDays: String = "",
    val journalHour: Int = 21,
    val journalMinute: Int = 0,

    val riskAlertEnabled: Boolean = true,
    val streakNotificationEnabled: Boolean = true,
    val onboardingCompleted: Boolean = false,
    val isActive: Boolean = true,
    val lastSyncAt: Long? = null
)
