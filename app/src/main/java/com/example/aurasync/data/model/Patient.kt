package com.example.aurasync.data.model

import java.util.Date

data class Patient(
    val id: String,
    val fullName: String,
    val lastAssessmentDate: Date?,
    val currentPhq9Severity: SeverityLevel?,
    val currentPmq9Severity: SeverityLevel?,
    val hasActiveRiskFlag: Boolean = false
)

data class ClinicianNote(
    val id: String,
    val patientId: String,
    val clinicianId: String,
    val noteText: String,
    val createdAt: Date = Date()
)
