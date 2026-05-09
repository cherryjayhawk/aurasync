package com.example.aurasync.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class SeverityLevel(val labelId: String, val labelEn: String) {
    MINIMAL("Minimal", "Minimal"),
    MILD("Ringan", "Mild"),
    MODERATE("Sedang", "Moderate"),
    MODERATELY_SEVERE("Sedang Berat", "Moderately Severe"),
    SEVERE("Berat", "Severe");

    companion object {
        fun fromPhq9Score(score: Int): SeverityLevel {
            return when (score) {
                in 0..4 -> MINIMAL
                in 5..9 -> MILD
                in 10..14 -> MODERATE
                in 15..19 -> MODERATELY_SEVERE
                else -> SEVERE
            }
        }

        fun fromPmq9Score(score: Int): SeverityLevel {
            // Cerimele et al. (2022) general PMQ-9 thresholds:
            // < 5: Minimal/None, 5-9: Mild, 10-14: Moderate, 15+: Severe
            return when (score) {
                in 0..4 -> MINIMAL
                in 5..9 -> MILD
                in 10..14 -> MODERATE
                in 15..19 -> MODERATELY_SEVERE // Or map to SEVERE directly, but we keep enum structure
                else -> SEVERE
            }
        }
    }
}
