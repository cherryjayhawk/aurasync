package com.example.aurasync.data.model

data class AuthResponse(
    val accessToken: String,
    val refreshToken: String,
    val user: User
)
