package com.example.aurasync.data.repository

import com.example.aurasync.data.model.ClinicianNote
import com.example.aurasync.data.model.Patient
import com.example.aurasync.data.model.Phq9Submission
import com.example.aurasync.data.model.Pmq9Submission
import kotlinx.coroutines.flow.Flow

interface ClinicianRepository {
    fun getLinkedPatients(): Flow<List<Patient>>
    suspend fun getPatientDetail(patientId: String): Patient?
    fun getPatientPhq9History(patientId: String): Flow<List<Phq9Submission>>
    fun getPatientPmq9History(patientId: String): Flow<List<Pmq9Submission>>
    suspend fun addClinicalNote(patientId: String, note: String): Result<Unit>
    fun getClinicalNotes(patientId: String): Flow<List<ClinicianNote>>
}
