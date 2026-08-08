package com.oshe.observations.model

import kotlinx.serialization.Serializable

@Serializable
enum class ObservationType(val label: String, val domain: OsheDomain) {
    PPE_NON_COMPLIANCE("PPE Non-Compliance", OsheDomain.SAFETY),
    MACHINE_GUARDING("Machine/Equipment Guarding", OsheDomain.SAFETY),
    ELECTRICAL_HAZARD("Electrical Hazard", OsheDomain.SAFETY),
    HOUSEKEEPING_TRIP_HAZARD("Housekeeping / Trip Hazard", OsheDomain.SAFETY),
    WORKING_AT_HEIGHT("Working at Height / Fall Protection", OsheDomain.SAFETY),
    LIFTING_MANUAL_HANDLING("Manual Handling / Lifting", OsheDomain.SAFETY),
    FIRE_SAFETY("Fire Safety / Emergency Access", OsheDomain.SAFETY),
    TOOLS_EQUIPMENT_DAMAGE("Damaged Tools/Equipment", OsheDomain.SAFETY),
    VEHICLE_TRAFFIC("Vehicle / Mobile Equipment Traffic", OsheDomain.SAFETY),
    LOCKOUT_TAGOUT("Lockout/Tagout (LOTO)", OsheDomain.SAFETY),
    CONFINED_SPACE("Confined Space", OsheDomain.SAFETY),
    STRUCTURAL_GUARD_RAIL("Structural / Guard Rail", OsheDomain.SAFETY),
    ERGONOMICS("Ergonomics / Posture", OsheDomain.HEALTH),
    NOISE_EXPOSURE("Noise Exposure", OsheDomain.HEALTH),
    VENTILATION_AIR_QUALITY("Ventilation / Air Quality", OsheDomain.HEALTH),
    HYGIENE_SANITATION("Hygiene / Sanitation", OsheDomain.HEALTH),
    CHEMICAL_EXPOSURE("Chemical / Hazardous Substance Exposure", OsheDomain.HEALTH),
    HEAT_COLD_STRESS("Heat / Cold Stress", OsheDomain.HEALTH),
    HAZARDOUS_MATERIAL_STORAGE("Hazardous Materials Storage", OsheDomain.ENVIRONMENT),
    SPILL_LEAK("Spill / Leak", OsheDomain.ENVIRONMENT),
    WASTE_MANAGEMENT("Waste Management / Disposal", OsheDomain.ENVIRONMENT),
    AIR_EMISSION_DUST("Air Emission / Dust", OsheDomain.ENVIRONMENT),
    WATER_DISCHARGE("Water Discharge / Drainage Contamination", OsheDomain.ENVIRONMENT),
    OTHER("Other", OsheDomain.OTHER);

    companion object {
        fun groupedByDomain(): Map<OsheDomain, List<ObservationType>> =
            entries.groupBy { it.domain }
    }
}

object TypePresets {
    private val consequencePresets: Map<ObservationType, List<String>> = mapOf(
        ObservationType.PPE_NON_COMPLIANCE to listOf("Eye/face injury", "Head injury", "Hand/finger injury", "Respiratory harm"),
        ObservationType.MACHINE_GUARDING to listOf("Laceration/amputation risk", "Entanglement injury", "Crushing injury"),
        ObservationType.ELECTRICAL_HAZARD to listOf("Electric shock", "Electrocution risk", "Arc flash burns", "Fire risk"),
        ObservationType.HOUSEKEEPING_TRIP_HAZARD to listOf("Slip/trip/fall injury", "Sprain or fracture"),
        ObservationType.WORKING_AT_HEIGHT to listOf("Fall from height injury", "Fatality risk"),
        ObservationType.LIFTING_MANUAL_HANDLING to listOf("Musculoskeletal/back injury", "Strain or sprain"),
        ObservationType.FIRE_SAFETY to listOf("Fire spread risk", "Blocked emergency egress", "Smoke inhalation"),
        ObservationType.TOOLS_EQUIPMENT_DAMAGE to listOf("Equipment failure injury", "Cuts/lacerations"),
        ObservationType.VEHICLE_TRAFFIC to listOf("Struck-by injury", "Collision risk"),
        ObservationType.LOCKOUT_TAGOUT to listOf("Unexpected energization injury", "Crushing/entanglement injury"),
        ObservationType.CONFINED_SPACE to listOf("Asphyxiation risk", "Toxic atmosphere exposure"),
        ObservationType.STRUCTURAL_GUARD_RAIL to listOf("Fall injury", "Collapse risk"),
        ObservationType.ERGONOMICS to listOf("Repetitive strain injury", "Musculoskeletal disorder"),
        ObservationType.NOISE_EXPOSURE to listOf("Hearing loss/damage", "Communication failure risk"),
        ObservationType.VENTILATION_AIR_QUALITY to listOf("Respiratory irritation", "Fume/dust inhalation"),
        ObservationType.HYGIENE_SANITATION to listOf("Infection/illness risk", "Contamination"),
        ObservationType.CHEMICAL_EXPOSURE to listOf("Chemical burns", "Toxic exposure/poisoning", "Skin/eye irritation"),
        ObservationType.HEAT_COLD_STRESS to listOf("Heat exhaustion/stroke", "Hypothermia risk"),
        ObservationType.HAZARDOUS_MATERIAL_STORAGE to listOf("Chemical exposure and burns", "Fire/reactivity risk"),
        ObservationType.SPILL_LEAK to listOf("Environmental contamination", "Slip hazard", "Groundwater contamination"),
        ObservationType.WASTE_MANAGEMENT to listOf("Environmental contamination", "Improper disposal exposure"),
        ObservationType.AIR_EMISSION_DUST to listOf("Air quality violation", "Respiratory exposure offsite"),
        ObservationType.WATER_DISCHARGE to listOf("Waterway contamination", "Regulatory non-compliance"),
    )

    private val controlMeasurePresets: Map<ObservationType, List<String>> = mapOf(
        ObservationType.PPE_NON_COMPLIANCE to listOf("Provide and enforce required PPE", "Retrain personnel on PPE requirements"),
        ObservationType.MACHINE_GUARDING to listOf("Install/repair machine guard", "Stop equipment until guard is restored"),
        ObservationType.ELECTRICAL_HAZARD to listOf("De-energize and isolate circuit", "Repair/replace damaged wiring or insulation", "Engage qualified electrician"),
        ObservationType.HOUSEKEEPING_TRIP_HAZARD to listOf("Clear walkway and remove obstruction", "Mark hazard and schedule permanent fix"),
        ObservationType.WORKING_AT_HEIGHT to listOf("Provide fall arrest/restraint system", "Install guard rail or barrier", "Stop work at height until controls in place"),
        ObservationType.LIFTING_MANUAL_HANDLING to listOf("Retrain personnel on lifting technique", "Provide mechanical lifting aid"),
        ObservationType.FIRE_SAFETY to listOf("Clear emergency egress route", "Service/replace fire equipment"),
        ObservationType.TOOLS_EQUIPMENT_DAMAGE to listOf("Remove damaged tool/equipment from service", "Repair or replace equipment"),
        ObservationType.VEHICLE_TRAFFIC to listOf("Separate pedestrian and vehicle routes", "Install signage/barriers"),
        ObservationType.LOCKOUT_TAGOUT to listOf("Apply lockout/tagout before servicing", "Retrain on LOTO procedure"),
        ObservationType.CONFINED_SPACE to listOf("Test atmosphere before entry", "Implement permit-to-work and standby attendant"),
        ObservationType.STRUCTURAL_GUARD_RAIL to listOf("Install/repair guard rail", "Restrict access until repaired"),
        ObservationType.ERGONOMICS to listOf("Adjust workstation setup", "Rotate tasks to reduce repetitive strain"),
        ObservationType.NOISE_EXPOSURE to listOf("Provide hearing protection", "Implement engineering noise controls"),
        ObservationType.VENTILATION_AIR_QUALITY to listOf("Improve ventilation/extraction", "Provide respiratory protection"),
        ObservationType.HYGIENE_SANITATION to listOf("Clean and sanitize area", "Provide handwashing/sanitation facilities"),
        ObservationType.CHEMICAL_EXPOSURE to listOf("Provide appropriate PPE for chemical handling", "Improve ventilation", "Review and update SDS/handling procedure"),
        ObservationType.HEAT_COLD_STRESS to listOf("Provide rest breaks and hydration", "Provide appropriate protective clothing"),
        ObservationType.HAZARDOUS_MATERIAL_STORAGE to listOf("Store in approved containers/cabinet", "Separate incompatible materials"),
        ObservationType.SPILL_LEAK to listOf("Clean up spill and apply absorbent", "Repair source of leak", "Report to environmental officer"),
        ObservationType.WASTE_MANAGEMENT to listOf("Segregate and label waste correctly", "Dispose via licensed waste contractor"),
        ObservationType.AIR_EMISSION_DUST to listOf("Apply dust suppression", "Service emission control equipment"),
        ObservationType.WATER_DISCHARGE to listOf("Contain and prevent further discharge", "Notify environmental compliance team"),
    )

    fun consequencesFor(type: ObservationType): List<String> = consequencePresets[type] ?: emptyList()
    fun controlMeasuresFor(type: ObservationType): List<String> = controlMeasurePresets[type] ?: emptyList()
}
