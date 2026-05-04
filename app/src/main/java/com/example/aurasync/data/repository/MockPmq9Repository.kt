package com.example.aurasync.data.repository

import com.example.aurasync.data.model.Pmq9Submission
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockPmq9Repository @Inject constructor() : Pmq9Repository {
    private val _history = MutableStateFlow<List<Pmq9Submission>>(emptyList())
    
    override fun getPmq9History(): Flow<List<Pmq9Submission>> = _history.asStateFlow()

    override suspend fun submitPmq9(submission: Pmq9Submission): Result<Unit> {
        _history.value = _history.value + submission
        return Result.success(Unit)
    }

    override suspend fun getLatestSubmission(): Pmq9Submission? {
        return _history.value.lastOrNull()
    }
}
