package com.example.aurasync.data.repository

import kotlinx.coroutines.flow.Flow

interface StreakRepository {
    fun getStreakCount(): Flow<Int>
    suspend fun incrementStreak()
    suspend fun resetStreak()
    suspend fun updateLastAssessmentDate()
}
