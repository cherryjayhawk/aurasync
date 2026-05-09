package com.example.aurasync.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aurasync.data.model.RegisterRequest
import com.example.aurasync.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.exceptions.RestException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(private val repository: AuthRepository) : ViewModel() {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    fun register(request: RegisterRequest) {
        if (!isPasswordValid(request.password)) {
            _authState.value = AuthState.Error("Password harus minimal 8 karakter dan mengandung huruf besar, huruf kecil, dan angka")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                repository.register(request)
                _authState.value = AuthState.OtpRequired(request.email)
            } catch (e: RestException) {
                val errorMessage = when (e.error) {
                    "user_already_exists" -> "Email sudah terdaftar"
                    else -> "Registrasi gagal: ${e.error}"
                }
                _authState.value = AuthState.Error(errorMessage)
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Terjadi kesalahan: ${e.localizedMessage?.substringBefore("\n")}")
            }
        }
    }

    fun verifyOtp(email: String, token: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                repository.verifyOtp(email, token)
                _authState.value = AuthState.Success("Verifikasi berhasil! Silakan login.")
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Verifikasi gagal: ${e.localizedMessage?.substringBefore("\n")}")
            }
        }
    }

    private fun isPasswordValid(password: String): Boolean {
        val passwordPattern = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z]).{8,}$".toRegex()
        return passwordPattern.matches(password)
    }
}
