package com.oshe.observations.model

import java.util.Locale

data class RegisterFilter(
    val query: String = "",
    val status: RiskStatus? = null,
    val onlyOverdue: Boolean = false,
    val bandLabel: String? = null
)

data class RiskRegisterEntry(
    val recordId: String,
    val recordTimestamp: Long,
    val photoFileName: String,
    val inspectorLine: String,
    val latitude: Double?,
    val longitude: Double?,
    val siteNote: String,
    val observation: Observation,
    val markerNumber: Int
) {
    val id: String get() = observation.id
    val hasLocation: Boolean get() = latitude != null && longitude != null

    fun reference(): String =
        "R-" + recordId.take(4).uppercase() + "-" + markerNumber

    fun locationText(): String =
        if (latitude != null && longitude != null) {
            String.format(Locale.US, "%.6f, %.6f", latitude, longitude)
        } else {
            ""
        }
}
