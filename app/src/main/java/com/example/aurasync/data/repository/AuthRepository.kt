package com.example.aurasync.data.repository

import com.example.aurasync.data.api.AuthService
import com.example.aurasync.data.local.TokenManager
import com.example.aurasync.data.model.*
import retrofit2.Response

class AuthRepository(
    private val authService: AuthService,
    private val tokenManager: TokenManager
) {
    suspend fun register(request: RegisterRequest): Response<ApiResponse<AuthResponse>> {
        val response = authService.register(request)
        if (response.isSuccessful && response.body()?.success == true) {
            response.body()?.data?.let {
                tokenManager.saveTokens(it.accessToken, it.refreshToken)
            }
        }
        return response
    }

    suspend fun login(request: LoginRequest): Response<ApiResponse<AuthResponse>> {
        val response = authService.login(request)
        if (response.isSuccessful && response.body()?.success == true) {
            response.body()?.data?.let {
                tokenManager.saveTokens(it.accessToken, it.refreshToken)
            }
        }
        return response
    }

    suspend fun logout() {
        tokenManager.clearTokens()
    }

    fun getAccessToken() = tokenManager.accessToken
}
