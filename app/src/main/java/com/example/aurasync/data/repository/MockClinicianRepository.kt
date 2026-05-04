package com.example.aurasync.data.repository

import com.example.aurasync.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockClinicianRepository @Inject constructor() : ClinicianRepository {
    private val _patients = MutableStateFlow(listOf(
        Patient("1", "Budi Santoso", Date(), SeverityLevel.MODERATE, SeverityLevel.MINIMAL, false),
        Patient("2", "Siti Aminah", Date(), SeverityLevel.SEVERE, SeverityLevel.MILD, true),
        Patient("3", "Andi Wijaya", Date(), SeverityLevel.MINIMAL, SeverityLevel.MODERATE, false)
    ))

    private val _notes = MutableStateFlow<List<ClinicianNote>>(emptyList())

    override fun getLinkedPatients(): Flow<List<Patient>> = _patients.asStateFlow()

    override suspend fun getPatientDetail(patientId: String): Patient? {
        return _patients.value.find { it.id == patientId }
    }

    override fun getPatientPhq9History(patientId: String): Flow<List<Phq9Submission>> {
        // Return dummy history for mock
        return MutableStateFlow(listOf(
            Phq9Submission(UUID.randomUUID().toString(), patientId, Date(), listOf(1,1,1,1,1,1,1,1,1)),
            Phq9Submission(UUID.randomUUID().toString(), patientId, Date(System.currentTimeMillis() - 86400000), listOf(2,2,2,2,2,2,2,2,2))
        )).asStateFlow()
    }

    override fun getPatientPmq9History(patientId: String): Flow<List<Pmq9Submission>> {
        return MutableStateFlow(listOf(
            Pmq9Submission(UUID.randomUUID().toString(), patientId, Date(), listOf(0,0,0,0,0,0,0,0,0))
        )).asStateFlow()
    }

    override suspend fun addClinicalNote(patientId: String, note: String): Result<Unit> {
        val newNote = ClinicianNote(UUID.randomUUID().toString(), patientId, "clinician_id", note)
        _notes.value = _notes.value + newNote
        return Result.success(Unit)
    }

    override fun getClinicalNotes(patientId: String): Flow<List<ClinicianNote>> {
        return _notes.asStateFlow().map { notes -> notes.filter { it.patientId == patientId } }
    }
}
