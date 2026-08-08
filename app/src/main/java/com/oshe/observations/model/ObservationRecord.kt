package com.oshe.observations.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class ObservationRecord(
    val id: String = UUID.randomUUID().toString(),
    val photoFileName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationLabel: String? = null,
    val siteNote: String = "",
    val inspectorName: String = "",
    val inspectorId: String = "",
    val inspectorOrg: String = "",
    val observations: List<Observation> = emptyList()
) {
    val hasLocation: Boolean get() = latitude != null && longitude != null

    val inspectorLine: String
        get() {
            val parts = mutableListOf<String>()
            if (inspectorName.isNotBlank()) parts.add(inspectorName)
            if (inspectorId.isNotBlank()) parts.add("(${inspectorId})")
            if (inspectorOrg.isNotBlank()) parts.add(inspectorOrg)
            return parts.joinToString(" — ")
        }
}

@Serializable
data class ObservationStore(
    val records: List<ObservationRecord> = emptyList()
)
