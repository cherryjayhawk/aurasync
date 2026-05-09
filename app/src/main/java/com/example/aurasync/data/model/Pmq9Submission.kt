package com.example.aurasync.data.model

import java.util.Date

data class Pmq9Submission(
    val id: String? = null,
    val userId: String,
    val submittedAt: Date = Date(),
    val scores: List<Int>,
    val totalScore: Int = scores.sum(),
    val severityLevel: SeverityLevel = SeverityLevel.fromPmq9Score(scores.sum()),
    val isSynced: Boolean = false
) {
    val isClinicallySignificant: Boolean = totalScore >= 10
}
