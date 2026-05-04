package com.example.aurasync.data.model

import java.util.Date

data class Phq9Submission(
    val id: String? = null,
    val userId: String,
    val submittedAt: Date = Date(),
    val scores: List<Int>,
    val totalScore: Int = scores.sum(),
    val severityLevel: SeverityLevel = SeverityLevel.fromPhq9Score(scores.sum()),
    val isSynced: Boolean = false
) {
    val hasSuicideRisk: Boolean = scores.size >= 9 && scores[8] > 0
}
