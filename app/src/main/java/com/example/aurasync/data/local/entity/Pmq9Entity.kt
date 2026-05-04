package com.example.aurasync.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.aurasync.data.model.Pmq9Submission
import com.example.aurasync.data.model.SeverityLevel
import java.util.Date

@Entity(tableName = "pmq9_submissions")
data class Pmq9Entity(
    @PrimaryKey val id: String,
    val userId: String,
    val submittedAt: Date,
    val scores: List<Int>,
    val totalScore: Int,
    val severityLevel: SeverityLevel,
    val isSynced: Boolean
) {
    fun toDomain() = Pmq9Submission(
        id = id,
        userId = userId,
        submittedAt = submittedAt,
        scores = scores,
        totalScore = totalScore,
        severityLevel = severityLevel,
        isSynced = isSynced
    )

    companion object {
        fun fromDomain(domain: Pmq9Submission) = Pmq9Entity(
            id = domain.id ?: java.util.UUID.randomUUID().toString(),
            userId = domain.userId,
            submittedAt = domain.submittedAt,
            scores = domain.scores,
            totalScore = domain.totalScore,
            severityLevel = domain.severityLevel,
            isSynced = domain.isSynced
        )
    }
}
