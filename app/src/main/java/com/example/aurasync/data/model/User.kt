package com.example.aurasync.data.model

data class User(
    val id: String,
    val email: String,
    val fullName: String,
    val dateOfBirth: String?,
    val role: String,
    val emergencyContactName: String?,
    val emergencyContactPhone: String?,
    val preferredLanguage: String,
    val isActive: Boolean
)
