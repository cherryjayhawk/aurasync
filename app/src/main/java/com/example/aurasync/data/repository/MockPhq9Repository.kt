package com.example.aurasync.data.repository

import com.example.aurasync.data.model.Phq9Submission
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockPhq9Repository @Inject constructor() : Phq9Repository {
    private val _history = MutableStateFlow<List<Phq9Submission>>(emptyList())
    
    override fun getPhq9History(): Flow<List<Phq9Submission>> = _history.asStateFlow()

    override suspend fun submitPhq9(submission: Phq9Submission): Result<Unit> {
        _history.value = _history.value + submission
        return Result.success(Unit)
    }

    override suspend fun getLatestSubmission(): Phq9Submission? {
        return _history.value.lastOrNull()
    }
}
