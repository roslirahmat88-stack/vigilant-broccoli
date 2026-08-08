package com.oshe.observations.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Observation(
    val id: String = UUID.randomUUID().toString(),
    val markerX: Float,
    val markerY: Float,
    val category: ObservationCategory,
    val type: ObservationType,
    val customType: String = "",
    val severity: Severity,
    val consequence: String = "",
    val controlMeasure: String = "",
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val aiAssisted: Boolean = false,
    val likelihood: Int? = null,
    val severityScore: Int? = null,
    val owner: String = "",
    val dueDate: Long? = null,
    val status: RiskStatus = RiskStatus.OPEN,
    val residualLikelihood: Int? = null,
    val residualSeverityScore: Int? = null,
    val verifiedBy: String = "",
    val closedAt: Long? = null,
    val closeOutPhotoFileName: String = ""
) {
    val displayType: String
        get() = if (type != ObservationType.OTHER || customType.isBlank()) type.label else customType

    val hasMatrixScore: Boolean get() = likelihood != null && severityScore != null
    val hasResidualScore: Boolean get() = residualLikelihood != null && residualSeverityScore != null

    fun rawScore(): Int? =
        if (likelihood != null && severityScore != null) likelihood * severityScore else null

    fun residualScore(): Int? =
        if (residualLikelihood != null && residualSeverityScore != null) residualLikelihood * residualSeverityScore else null

    fun isOverdue(now: Long = System.currentTimeMillis()): Boolean =
        status != RiskStatus.CLOSED && dueDate != null && dueDate < now

    fun statusLabel(now: Long = System.currentTimeMillis()): String =
        if (isOverdue(now)) "Overdue" else status.label
}
