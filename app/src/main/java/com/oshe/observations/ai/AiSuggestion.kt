package com.oshe.observations.ai

import kotlinx.serialization.Serializable

@Serializable
data class AiSuggestion(
    val category: String = "",
    val type: String = "",
    val severity: String = "",
    val consequence: String = "",
    val controlMeasure: String = "",
    val rationale: String = ""
)

@Serializable
data class AiScanFinding(
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val category: String = "",
    val type: String = "",
    val severity: String = "",
    val consequence: String = "",
    val controlMeasure: String = "",
    val label: String = ""
)

@Serializable
data class AiScanResult(
    val findings: List<AiScanFinding> = emptyList()
)

@Serializable
data class AiEvidenceFinding(
    val x: Float = 0.5f,
    val y: Float = 0.5f,
    val label: String = "",
    val category: String = "",
    val observation: String = ""
)

@Serializable
data class AiEvidenceResult(
    val findings: List<AiEvidenceFinding> = emptyList()
)
