package com.example.aurasync.ui.pmq9

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aurasync.data.model.Pmq9Submission
import com.example.aurasync.data.model.pmq9Questions
import com.example.aurasync.data.repository.AuthRepository
import com.example.aurasync.data.repository.Pmq9Repository
import com.example.aurasync.data.repository.StreakRepository
import com.example.aurasync.notifications.NotificationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

data class Pmq9UiState(
    val responses: Map<Int, Int> = emptyMap(),
    val isSubmitting: Boolean = false,
    val submissionSuccess: Boolean = false,
    val errorMessage: String? = null,
    val showManiaAlert: Boolean = false,
    val isAlreadySubmittedToday: Boolean = false
) {
    val isComplete: Boolean = responses.size == pmq9Questions.size
    val currentScore: Int = responses.values.sum()
}

@HiltViewModel
class Pmq9ViewModel @Inject constructor(
    private val repository: Pmq9Repository,
    private val streakRepository: StreakRepository,
    private val notificationHelper: NotificationHelper,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(Pmq9UiState())
    val uiState: StateFlow<Pmq9UiState> = _uiState.asStateFlow()

    init {
        checkSubmissionStatus()
    }

    private fun checkSubmissionStatus() {
        viewModelScope.launch {
            val latest = repository.getLatestSubmission()
            if (latest != null) {
                val today = Calendar.getInstance()
                val submissionDate = Calendar.getInstance().apply { time = latest.submittedAt }
                
                val isSameDay = today.get(Calendar.YEAR) == submissionDate.get(Calendar.YEAR) &&
                        today.get(Calendar.DAY_OF_YEAR) == submissionDate.get(Calendar.DAY_OF_YEAR)
                
                if (isSameDay) {
                    _uiState.update { it.copy(isAlreadySubmittedToday = true) }
                }
            }
        }
    }

    fun onResponseChanged(questionId: Int, score: Int) {
        _uiState.update { currentState ->
            val newResponses = currentState.responses.toMutableMap()
            newResponses[questionId] = score
            
            // F-PMQ9-07: Mania Risk Alert if score >= 10
            val currentTotal = newResponses.values.sum()
            
            currentState.copy(
                responses = newResponses,
                showManiaAlert = currentTotal >= 10
            )
        }
    }

    fun submit() {
        val state = _uiState.value
        if (!state.isComplete) {
            _uiState.update { it.copy(errorMessage = "Tolong jawab semua pertanyaan.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            
            val userId = authRepository.getCurrentUser()?.id ?: "anonymous"
            
            val scores = pmq9Questions.map { state.responses[it.id] ?: 0 }
            val submission = Pmq9Submission(
                userId = userId,
                scores = scores
            )

            repository.submitPmq9(submission)
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, submissionSuccess = true) }
                    
                    // Update streak
                    streakRepository.incrementStreak()
                    streakRepository.updateLastAssessmentDate()

                    // Show streak milestone notification
                    viewModelScope.launch {
                        val streak = streakRepository.getStreakCount().first()
                        if (streak > 0 && streak % 7 == 0) {
                            notificationHelper.showStreakMilestone(
                                "Luar biasa! Anda telah mengisi kuesioner selama $streak hari berturut-turut."
                            )
                        }
                    }

                    // F-PMQ9-07: Mania Risk Alert
                    if (submission.isClinicallySignificant) {
                        viewModelScope.launch {
                            notificationHelper.showRiskAlert(
                                "Peringatan Mania",
                                "Skor Anda menunjukkan potensi gejala mania yang signifikan. Disarankan menghubungi tenaga kesehatan segera."
                            )
                        }
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isSubmitting = false, errorMessage = error.message) }
                }
        }
    }

    fun dismissAlert() {
        _uiState.update { it.copy(showManiaAlert = false) }
    }
}
