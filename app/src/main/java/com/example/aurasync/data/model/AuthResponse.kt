package com.example.aurasync.data.model

data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: User
)

data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T?,
    val timestamp: String
)
