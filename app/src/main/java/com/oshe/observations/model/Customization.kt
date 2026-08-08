package com.oshe.observations.model

import kotlinx.serialization.Serializable

@Serializable
data class CustomHazardType(
    val label: String,
    val domain: OsheDomain = OsheDomain.OTHER
)

@Serializable
data class TypePresetOverride(
    val consequences: List<String> = emptyList(),
    val controlMeasures: List<String> = emptyList()
)

@Serializable
data class BrandingConfig(
    val companyName: String = "",
    val reportTitle: String = "OSHE Observation Report",
    val documentRef: String = "",
    val footerText: String = "",
    val logoFileName: String = ""
) {
    val hasLogo: Boolean get() = logoFileName.isNotBlank()
}

@Serializable
data class AppCustomization(
    val customTypes: List<CustomHazardType> = emptyList(),
    val presetOverrides: Map<String, TypePresetOverride> = emptyMap(),
    val riskMatrix: RiskMatrixConfig = RiskMatrixConfig(),
    val branding: BrandingConfig = BrandingConfig(),
    val hiddenBuiltInTypes: List<String> = emptyList()
) {
    fun isHidden(type: ObservationType): Boolean = hiddenBuiltInTypes.contains(type.name)

    fun visibleBuiltInTypes(): List<ObservationType> =
        ObservationType.entries.filter { it == ObservationType.OTHER || !isHidden(it) }

    companion object {
        fun typeKey(type: ObservationType, customType: String): String =
            if (type == ObservationType.OTHER && customType.isNotBlank()) {
                "custom:" + customType.trim().lowercase()
            } else {
                type.name
            }

        fun typeKey(custom: CustomHazardType): String =
            "custom:" + custom.label.trim().lowercase()
    }
}
