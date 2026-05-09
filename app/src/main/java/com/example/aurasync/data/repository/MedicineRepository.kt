package com.example.aurasync.data.repository

import com.example.aurasync.data.local.entity.MedicineEntity
import kotlinx.coroutines.flow.Flow

interface MedicineRepository {
    fun getAllMedicines(): Flow<List<MedicineEntity>>
    suspend fun addMedicine(medicine: MedicineEntity)
    suspend fun updateMedicine(medicine: MedicineEntity)
    suspend fun deleteMedicine(medicine: MedicineEntity)
}
