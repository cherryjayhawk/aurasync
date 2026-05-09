package com.example.aurasync.ui.sleep

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aurasync.data.model.SleepRecord
import com.example.aurasync.data.repository.SleepRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SleepUiState(
    val records: List<SleepRecord> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val submissionSuccess: Boolean = false
)

@HiltViewModel
class SleepViewModel @Inject constructor(
    private val repository: SleepRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SleepUiState())
    val uiState: StateFlow<SleepUiState> = _uiState.asStateFlow()

    init {
        loadRecords()
    }

    private fun loadRecords() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            repository.getSleepRecords().collect { list ->
                _uiState.update { it.copy(records = list, isLoading = false) }
            }
        }
    }

    fun saveSleepRecord(duration: Float, quality: Int, note: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, submissionSuccess = false) }
            repository.saveSleepRecord(duration, quality, note)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, submissionSuccess = true) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
        }
    }
    
    fun resetSuccess() {
        _uiState.update { it.copy(submissionSuccess = false) }
    }
}
