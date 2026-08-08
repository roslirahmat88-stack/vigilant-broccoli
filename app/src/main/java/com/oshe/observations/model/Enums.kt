package com.oshe.observations.model

import kotlinx.serialization.Serializable

@Serializable
enum class OsheDomain(val label: String) {
    SAFETY("Safety"),
    HEALTH("Health"),
    ENVIRONMENT("Environment"),
    OTHER("Other")
}

@Serializable
enum class ObservationCategory(val label: String) {
    UNSAFE_CONDITION("Unsafe Condition"),
    UNSAFE_BEHAVIOUR("Unsafe Behaviour/Act")
}

@Serializable
enum class Severity(val label: String) {
    LOW("Low"),
    MEDIUM("Medium"),
    HIGH("High")
}
