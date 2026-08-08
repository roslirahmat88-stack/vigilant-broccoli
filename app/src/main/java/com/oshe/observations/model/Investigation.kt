package com.oshe.observations.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class ShotType(val label: String) {
    OVERVIEW("Overview"),
    MID_RANGE("Mid-range"),
    CLOSE_UP("Close-up"),
    WITH_SCALE("Close-up with scale"),
    CONTEXT("Surrounding context")
}

@Serializable
enum class EvidenceCategory(val label: String) {
    PHYSICAL_ITEM("Physical item / debris"),
    DAMAGED_EQUIPMENT("Damaged equipment"),
    PPE("PPE"),
    MACHINERY_GUARDING("Machinery / guarding"),
    ELECTRICAL_ENERGY("Electrical / energy isolation"),
    TOOL("Tool"),
    POSITION_LAYOUT("Position / layout"),
    ENVIRONMENTAL_CONDITION("Environmental condition"),
    SURFACE_CONDITION("Surface / floor condition"),
    SUBSTANCE_RESIDUE("Substance / spill / residue"),
    SIGNAGE_BARRIER("Signage / barrier"),
    DOCUMENTATION("Documentation / permit / tag"),
    STRUCTURAL("Structural"),
    VEHICLE_PLANT("Vehicle / mobile plant"),
    OTHER("Other")
}

@Serializable
enum class EvidenceHandling(val label: String) {
    PHOTOGRAPHED_ONLY("Photographed only"),
    TAGGED_IN_PLACE("Tagged / left in place"),
    COLLECTED("Collected"),
    QUARANTINED("Quarantined / isolated"),
    DISPOSED("Disposed / cleared")
}

@Serializable
enum class IncidentType(val label: String) {
    NEAR_MISS("Near miss"),
    INJURY("Injury"),
    PROPERTY_DAMAGE("Property / equipment damage"),
    FIRE("Fire"),
    ENVIRONMENTAL_RELEASE("Environmental release / spill"),
    VEHICLE("Vehicle / mobile plant"),
    EQUIPMENT_FAILURE("Equipment failure"),
    STRUCTURAL_FAILURE("Structural failure"),
    OTHER("Other")
}

@Serializable
data class ScenePhoto(
    val id: String = UUID.randomUUID().toString(),
    val photoFileName: String,
    val shotType: ShotType = ShotType.OVERVIEW,
    val caption: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val evidence: List<EvidenceMarker> = emptyList()
) {
    val hasLocation: Boolean get() = latitude != null && longitude != null
}

@Serializable
data class EvidenceMarker(
    val id: String = UUID.randomUUID().toString(),
    val markerX: Float,
    val markerY: Float,
    val category: EvidenceCategory,
    val label: String = "",
    val description: String = "",
    val significance: String = "",
    val handling: EvidenceHandling = EvidenceHandling.PHOTOGRAPHED_ONLY,
    val notes: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val aiAssisted: Boolean = false
) {
    val displayLabel: String get() = label.ifBlank { category.label }
}

@Serializable
data class InvestigationRecord(
    val id: String = UUID.randomUUID().toString(),
    val reference: String = "",
    val incidentType: IncidentType = IncidentType.NEAR_MISS,
    val incidentTimestamp: Long? = null,
    val createdTimestamp: Long = System.currentTimeMillis(),
    val locationLabel: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val summary: String = "",
    val sceneConditions: String = "",
    val investigatorName: String = "",
    val investigatorId: String = "",
    val investigatorOrg: String = "",
    val photos: List<ScenePhoto> = emptyList()
) {
    val hasLocation: Boolean get() = latitude != null && longitude != null
    val evidenceCount: Int get() = photos.sumOf { it.evidence.size }

    val investigatorLine: String
        get() {
            val parts = mutableListOf<String>()
            if (investigatorName.isNotBlank()) parts.add(investigatorName)
            if (investigatorId.isNotBlank()) parts.add("(${investigatorId})")
            if (investigatorOrg.isNotBlank()) parts.add(investigatorOrg)
            return parts.joinToString(" — ")
        }

    fun displayReference(): String =
        reference.ifBlank { "INV-" + id.take(6).uppercase() }
}

@Serializable
data class InvestigationStore(
    val investigations: List<InvestigationRecord> = emptyList()
)
