package com.example.data.model

enum class AuditType(val label: String) {
    SITE_FIELD("Site / Field Audit"),
    DOCUMENTATION("Documentation Audit"),
    PROCESS("Process Audit"),
    COMPLIANCE("Compliance Audit"),
    SUPPLIER_CONTRACTOR("Supplier / Contractor Audit")
}

enum class AuditStatus(val label: String) {
    PLANNED("Planned"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed")
}

enum class ConformityResult(val label: String, val shortLabel: String) {
    CONFORMING("Conforming", "NC Pass"),
    MAJOR_NC("Major Non-Conformity", "Major NC"),
    MINOR_NC("Minor Non-Conformity", "Minor NC"),
    OBSERVATION("Observation", "Obs"),
    OFI("Opportunity for Improvement", "OFI"),
    NOT_APPLICABLE("Not Applicable", "N/A")
}

enum class Severity(val label: String) {
    MAJOR_NC("Major Non-Conformity"),
    MINOR_NC("Minor Non-Conformity"),
    OBSERVATION("Observation")
}

enum class FindingStatus(val label: String) {
    OPEN("Open"),
    IN_PROGRESS("In Progress"),
    AWAITING_VERIFICATION("Awaiting Verification"),
    CLOSED("Closed")
}

data class DocStatusOptions(
    val isCurrent: Boolean = true,
    val isApproved: Boolean = true,
    val isAvailable: Boolean = true,
    val isControlled: Boolean = true
)
