package com.example.aurasync.data.model

import java.util.Date

data class Pmq9Submission(
    val id: String? = null,
    val userId: String,
    val submittedAt: Date = Date(),
    val scores: List<Int>,
    val totalScore: Int = scores.sum(),
    val severityLevel: SeverityLevel = SeverityLevel.fromPhq9Score(scores.sum()), // PMQ-9 also uses 0-27, reuse SeverityLevel logic for now or adapt if thresholds differ
    val isSynced: Boolean = false
) {
    val isClinicallySignificant: Boolean = totalScore >= 10
}
