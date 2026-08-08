package com.oshe.observations.model

import kotlinx.serialization.Serializable

@Serializable
enum class RiskStatus(val label: String) {
    OPEN("Open"),
    IN_PROGRESS("In Progress"),
    CLOSED("Closed")
}

@Serializable
data class RiskBand(
    val label: String,
    val minScore: Int,
    val maxScore: Int,
    val colorArgb: Long
)

@Serializable
data class RiskMatrixConfig(
    val size: Int = 3,
    val likelihoodLabels: List<String> = DEFAULT_3_LIKELIHOOD,
    val severityLabels: List<String> = DEFAULT_3_SEVERITY,
    val bands: List<RiskBand> = DEFAULT_3_BANDS
) {
    val maxScore: Int get() = size * size

    fun likelihoodLabel(value: Int): String =
        likelihoodLabels.getOrNull(value - 1) ?: value.toString()

    fun severityLabel(value: Int): String =
        severityLabels.getOrNull(value - 1) ?: value.toString()

    fun score(likelihood: Int, severity: Int): Int = likelihood * severity

    fun bandFor(score: Int): RiskBand =
        bands.firstOrNull { score in it.minScore..it.maxScore } ?: bands.lastOrNull() ?: DEFAULT_3_BANDS.last()

    fun bandFor(likelihood: Int, severity: Int): RiskBand = bandFor(score(likelihood, severity))

    companion object {
        val DEFAULT_3_LIKELIHOOD = listOf("Unlikely", "Possible", "Likely")
        val DEFAULT_3_SEVERITY = listOf("Minor", "Moderate", "Major")
        val DEFAULT_3_BANDS = listOf(
            RiskBand("Low", 1, 2, 4281236786L),
            RiskBand("Medium", 3, 4, 4290007817L),
            RiskBand("High", 5, 9, 4289930782L)
        )
        val DEFAULT_5_LIKELIHOOD = listOf("Rare", "Unlikely", "Possible", "Likely", "Almost Certain")
        val DEFAULT_5_SEVERITY = listOf("Negligible", "Minor", "Moderate", "Major", "Catastrophic")
        val DEFAULT_5_BANDS = listOf(
            RiskBand("Low", 1, 4, 4281236786L),
            RiskBand("Medium", 5, 9, 4290007817L),
            RiskBand("High", 10, 15, 4289930782L),
            RiskBand("Critical", 16, 25, 4285207056L)
        )

        fun defaultFor(size: Int): RiskMatrixConfig =
            if (size >= 5) {
                RiskMatrixConfig(5, DEFAULT_5_LIKELIHOOD, DEFAULT_5_SEVERITY, DEFAULT_5_BANDS)
            } else {
                RiskMatrixConfig(3, DEFAULT_3_LIKELIHOOD, DEFAULT_3_SEVERITY, DEFAULT_3_BANDS)
            }
    }
}
