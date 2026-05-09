package com.example.aurasync.ui.medicine

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aurasync.data.local.entity.MedicineEntity
import com.example.aurasync.data.repository.MedicineRepository
import com.example.aurasync.notifications.MedicineScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MedicineViewModel @Inject constructor(
    private val repository: MedicineRepository,
    private val scheduler: MedicineScheduler
) : ViewModel() {
    
    val medicines = repository.getAllMedicines()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addMedicine(name: String, frequency: String, daysOfWeek: String, hour: Int, minute: Int) {
        viewModelScope.launch {
            val medicine = MedicineEntity(
                name = name,
                frequency = frequency,
                daysOfWeek = daysOfWeek,
                timeHour = hour,
                timeMinute = minute
            )
            repository.addMedicine(medicine)
            scheduler.schedule(medicine)
        }
    }

    fun updateMedicine(medicine: MedicineEntity, name: String, frequency: String, daysOfWeek: String, hour: Int, minute: Int) {
        viewModelScope.launch {
            val updated = medicine.copy(
                name = name,
                frequency = frequency,
                daysOfWeek = daysOfWeek,
                timeHour = hour,
                timeMinute = minute
            )
            repository.updateMedicine(updated)
            scheduler.schedule(updated)
        }
    }

    fun deleteMedicine(medicine: MedicineEntity) {
        viewModelScope.launch {
            repository.deleteMedicine(medicine)
            scheduler.cancel(medicine)
        }
    }
}
