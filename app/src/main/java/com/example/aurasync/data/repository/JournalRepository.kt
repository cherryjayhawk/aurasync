package com.example.aurasync.data.repository

import com.example.aurasync.data.model.Journal
import kotlinx.coroutines.flow.Flow

interface JournalRepository {
    fun getJournals(): Flow<List<Journal>>
    suspend fun saveJournal(content: String): Result<Unit>
}
