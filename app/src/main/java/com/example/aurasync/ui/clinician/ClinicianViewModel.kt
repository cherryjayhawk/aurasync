package com.example.aurasync.ui.clinician

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aurasync.data.model.Patient
import com.example.aurasync.data.repository.ClinicianRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class ClinicianUiState(
    val patients: List<Patient> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class ClinicianViewModel @Inject constructor(
    private val repository: ClinicianRepository
) : ViewModel() {

    val uiState: StateFlow<ClinicianUiState> = repository.getLinkedPatients()
        .map { ClinicianUiState(patients = it, isLoading = false) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ClinicianUiState()
        )
}
