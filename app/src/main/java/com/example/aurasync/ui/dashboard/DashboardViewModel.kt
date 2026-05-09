package com.example.aurasync.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aurasync.data.model.Phq9Submission
import com.example.aurasync.data.model.Pmq9Submission
import com.example.aurasync.data.repository.Phq9Repository
import com.example.aurasync.data.repository.Pmq9Repository

import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class DashboardUiState(

    val phq9History: List<Phq9Submission> = emptyList(),
    val pmq9History: List<Pmq9Submission> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val phq9Repository: Phq9Repository,
    private val pmq9Repository: Pmq9Repository
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        phq9Repository.getPhq9History(),
        pmq9Repository.getPmq9History()
    ) { phq9, pmq9 ->
        DashboardUiState(
            phq9History = phq9.sortedBy { it.submittedAt },
            pmq9History = pmq9.sortedBy { it.submittedAt },
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState()
    )
}
