package com.example.aurasync.data.model

data class RegisterRequest(
    val email: String,
    val password: String,
    val fullName: String,
    val dateOfBirth: String,
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null
)
