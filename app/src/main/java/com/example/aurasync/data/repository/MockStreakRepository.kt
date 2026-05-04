package com.example.aurasync.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MockStreakRepository @Inject constructor() : StreakRepository {
    private val _streakCount = MutableStateFlow(0)
    
    override fun getStreakCount(): Flow<Int> = _streakCount.asStateFlow()

    override suspend fun incrementStreak() {
        _streakCount.value += 1
    }

    override suspend fun resetStreak() {
        _streakCount.value = 0
    }

    override suspend fun updateLastAssessmentDate() {
        // Mock implementation
    }
}
