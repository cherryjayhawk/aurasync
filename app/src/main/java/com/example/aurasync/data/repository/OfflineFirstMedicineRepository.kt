package com.example.aurasync.data.repository

import com.example.aurasync.data.local.dao.MedicineDao
import com.example.aurasync.data.local.entity.MedicineEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineFirstMedicineRepository @Inject constructor(
    private val medicineDao: MedicineDao,
    private val context: android.content.Context
) : MedicineRepository {
    override fun getAllMedicines(): Flow<List<MedicineEntity>> = medicineDao.getAllMedicines()
    
    override suspend fun addMedicine(medicine: MedicineEntity) {
        medicineDao.insertMedicine(medicine.copy(isSynced = false))
        com.example.aurasync.data.local.SyncWorker.startSync(context)
    }
    
    override suspend fun updateMedicine(medicine: MedicineEntity) {
        medicineDao.insertMedicine(medicine.copy(isSynced = false))
        com.example.aurasync.data.local.SyncWorker.startSync(context)
    }

    override suspend fun deleteMedicine(medicine: MedicineEntity) {
        // Soft delete locally, SyncWorker will execute hard delete
        medicineDao.insertMedicine(medicine.copy(isActive = false, isSynced = false))
        com.example.aurasync.data.local.SyncWorker.startSync(context)
    }
}
