package com.example.aurasync.ui.report

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aurasync.data.repository.ReportRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

data class ReportUiState(
    val isGenerating: Boolean = false,
    val reportFile: File? = null,
    val errorMessage: String? = null
)

@HiltViewModel
class ReportViewModel @Inject constructor(
    private val reportRepository: ReportRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportUiState())
    val uiState: StateFlow<ReportUiState> = _uiState.asStateFlow()

    fun generatePdf() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, errorMessage = null) }
            reportRepository.generatePdfReport()
                .onSuccess { file ->
                    _uiState.update { it.copy(isGenerating = false, reportFile = file) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isGenerating = false, errorMessage = error.message) }
                }
        }
    }

    fun generateCsv() {
        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true, errorMessage = null) }
            reportRepository.generateCsvData()
                .onSuccess { file ->
                    _uiState.update { it.copy(isGenerating = false, reportFile = file) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isGenerating = false, errorMessage = error.message) }
                }
        }
    }
    
    fun resetState() {
        _uiState.value = ReportUiState()
    }
}
