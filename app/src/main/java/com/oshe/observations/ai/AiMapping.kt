package com.oshe.observations.ai

import com.oshe.observations.model.ObservationCategory
import com.oshe.observations.model.ObservationType
import com.oshe.observations.model.Severity
import java.util.Locale

object AiMapping {

    fun category(raw: String): ObservationCategory =
        if (raw.contains("behav", ignoreCase = true) || raw.contains("act", ignoreCase = true)) {
            ObservationCategory.UNSAFE_BEHAVIOUR
        } else {
            ObservationCategory.UNSAFE_CONDITION
        }

    fun severity(raw: String): Severity =
        when (raw.trim().lowercase(Locale.ROOT)) {
            "high" -> Severity.HIGH
            "low" -> Severity.LOW
            else -> Severity.MEDIUM
        }

    fun severityScoreFor(severity: Severity, size: Int): Int = when (severity) {
        Severity.LOW -> 1
        Severity.MEDIUM -> (size + 1) / 2
        Severity.HIGH -> size
    }

    fun likelihoodFor(severity: Severity, size: Int): Int = (size + 1) / 2

    fun type(raw: String): Pair<ObservationType, String> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ObservationType.OTHER to ""
        val match = ObservationType.entries.firstOrNull { it != ObservationType.OTHER }
            ?.let { _ ->
                ObservationType.entries.firstOrNull { candidate ->
                    candidate != ObservationType.OTHER &&
                        (candidate.label.equals(trimmed, ignoreCase = true) ||
                            trimmed.contains(candidate.label, ignoreCase = true))
                }
            }
        return if (match != null) match to "" else ObservationType.OTHER to trimmed
    }
}
