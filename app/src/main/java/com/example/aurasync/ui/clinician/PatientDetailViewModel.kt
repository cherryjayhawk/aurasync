package com.example.aurasync.ui.clinician

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aurasync.data.model.ClinicianNote
import com.example.aurasync.data.model.Patient
import com.example.aurasync.data.model.Phq9Submission
import com.example.aurasync.data.model.Pmq9Submission
import com.example.aurasync.data.repository.ClinicianRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PatientDetailUiState(
    val patient: Patient? = null,
    val phq9History: List<Phq9Submission> = emptyList(),
    val pmq9History: List<Pmq9Submission> = emptyList(),
    val notes: List<ClinicianNote> = emptyList(),
    val isLoading: Boolean = true,
    val noteText: String = ""
)

@HiltViewModel
class PatientDetailViewModel @Inject constructor(
    private val repository: ClinicianRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PatientDetailUiState())
    val uiState: StateFlow<PatientDetailUiState> = _uiState.asStateFlow()

    fun loadPatient(patientId: String) {
        viewModelScope.launch {
            val patient = repository.getPatientDetail(patientId)
            _uiState.update { it.copy(patient = patient, isLoading = false) }
            
            // Combine history and notes
            combine(
                repository.getPatientPhq9History(patientId),
                repository.getPatientPmq9History(patientId),
                repository.getClinicalNotes(patientId)
            ) { phq9, pmq9, notes ->
                _uiState.update { it.copy(
                    phq9History = phq9,
                    pmq9History = pmq9,
                    notes = notes
                ) }
            }.collect()
        }
    }

    fun onNoteTextChanged(text: String) {
        _uiState.update { it.copy(noteText = text) }
    }

    fun addNote() {
        val state = _uiState.value
        val patientId = state.patient?.id ?: return
        if (state.noteText.isBlank()) return

        viewModelScope.launch {
            repository.addClinicalNote(patientId, state.noteText)
            _uiState.update { it.copy(noteText = "") }
        }
    }
}
