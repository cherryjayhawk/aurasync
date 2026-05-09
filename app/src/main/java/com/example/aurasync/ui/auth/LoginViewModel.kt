package com.example.aurasync.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aurasync.data.model.AuthResponse
import com.example.aurasync.data.model.LoginRequest
import com.example.aurasync.data.model.User
import com.example.aurasync.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.exceptions.RestException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val data: Any? = null) : AuthState()
    data class OtpRequired(val email: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

@HiltViewModel
class LoginViewModel @Inject constructor(private val repository: AuthRepository) : ViewModel() {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun login(request: LoginRequest) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                repository.login(request)
                val supabaseUser = repository.getCurrentUser()
                if (supabaseUser != null) {
                    // Determine role from user metadata (set during registration or by admin)
                    val role = supabaseUser.userMetadata?.get("role")?.jsonPrimitive?.content ?: "patient"
                    val user = User(
                        id = supabaseUser.id,
                        email = supabaseUser.email ?: request.email,
                        fullName = supabaseUser.userMetadata?.get("full_name")?.jsonPrimitive?.content ?: "",
                        dateOfBirth = supabaseUser.userMetadata?.get("date_of_birth")?.jsonPrimitive?.content,
                        role = role,
                        emergencyContactName = supabaseUser.userMetadata?.get("emergency_contact_name")?.jsonPrimitive?.content,
                        emergencyContactPhone = supabaseUser.userMetadata?.get("emergency_contact_phone")?.jsonPrimitive?.content,
                        preferredLanguage = "id",
                        isActive = true
                    )
                    val response = AuthResponse(
                        accessToken = "",
                        refreshToken = "",
                        user = user
                    )
                    _authState.value = AuthState.Success(response)
                } else {
                    _authState.value = AuthState.Error("Sesi pengguna tidak ditemukan")
                }
            } catch (e: RestException) {
                val errorMessage = when (e.error) {
                    "invalid_credentials" -> "Email atau password salah"
                    "email_not_confirmed" -> "Email belum dikonfirmasi. Silakan cek kotak masuk Anda."
                    "too_many_requests" -> "Terlalu banyak percobaan login. Silakan coba lagi nanti."
                    else -> "Login gagal: ${e.error}"
                }
                _authState.value = AuthState.Error(errorMessage)
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Terjadi kesalahan: ${e.localizedMessage?.substringBefore("\n")}")
            }
        }
    }

    fun resetPassword(email: String) {
        if (email.isBlank()) {
            _authState.value = AuthState.Error("Masukkan email untuk mereset password")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                repository.resetPassword(email)
                _authState.value = AuthState.Error("Link reset password telah dikirim ke email Anda") // Reusing Error state to show message for simplicity, or we can use Success
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Gagal mengirim link: ${e.localizedMessage}")
            }
        }
    }
}
