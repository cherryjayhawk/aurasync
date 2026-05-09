package com.example.aurasync.data.repository

import com.example.aurasync.data.model.RegisterRequest
import com.example.aurasync.data.model.LoginRequest
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthRepository(
    private val supabaseClient: SupabaseClient
) {
    suspend fun register(request: RegisterRequest) {
        supabaseClient.auth.signUpWith(Email) {
            email = request.email
            password = request.password
            data = buildJsonObject {
                put("full_name", request.fullName)
                put("date_of_birth", request.dateOfBirth)
                request.emergencyContactName?.let { put("emergency_contact_name", it) }
                request.emergencyContactPhone?.let { put("emergency_contact_phone", it) }
            }
        }
    }

    suspend fun login(request: LoginRequest) {
        supabaseClient.auth.signInWith(Email) {
            email = request.email
            password = request.password
        }
    }

    suspend fun logout() {
        supabaseClient.auth.signOut()
    }

    suspend fun resetPassword(email: String) {
        supabaseClient.auth.resetPasswordForEmail(email)
    }

    fun getCurrentUser() = supabaseClient.auth.currentUserOrNull()

    suspend fun verifyOtp(email: String, token: String) {
        supabaseClient.auth.verifyEmailOtp(
            type = io.github.jan.supabase.auth.OtpType.Email.SIGNUP,
            email = email,
            token = token
        )
    }
}
