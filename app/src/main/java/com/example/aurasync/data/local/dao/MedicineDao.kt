package com.example.aurasync.data.local.dao

import androidx.room.*
import com.example.aurasync.data.local.entity.MedicineEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicines WHERE isActive = 1")
    fun getAllMedicines(): Flow<List<MedicineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: MedicineEntity)

    @Delete
    suspend fun deleteMedicine(medicine: MedicineEntity)
    
    @Query("SELECT * FROM medicines")
    suspend fun getMedicinesSync(): List<MedicineEntity>

    @Query("SELECT * FROM medicines WHERE isSynced = 0")
    suspend fun getUnsyncedMedicines(): List<MedicineEntity>

    @Query("UPDATE medicines SET isSynced = 1 WHERE id = :id")
    suspend fun markAsSynced(id: String)
}
