package com.example.aurasync.data.repository

import com.example.aurasync.data.model.Pmq9Submission
import kotlinx.coroutines.flow.Flow

interface Pmq9Repository {
    fun getPmq9History(): Flow<List<Pmq9Submission>>
    suspend fun submitPmq9(submission: Pmq9Submission): Result<Unit>
    suspend fun getLatestSubmission(): Pmq9Submission?
}
