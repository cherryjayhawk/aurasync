package com.example.aurasync.data.repository

import com.example.aurasync.data.model.Phq9Submission
import kotlinx.coroutines.flow.Flow

interface Phq9Repository {
    fun getPhq9History(): Flow<List<Phq9Submission>>
    suspend fun submitPhq9(submission: Phq9Submission): Result<Unit>
    suspend fun getLatestSubmission(): Phq9Submission?
}
