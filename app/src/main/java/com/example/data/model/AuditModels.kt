package com.example.data.model

import java.util.UUID

data class ChecklistItem(
    val id: String = UUID.randomUUID().toString(),
    val clauseRef: String = "",
    val requirementText: String = "",
    val guidanceNotes: String = "",
    val isMandatory: Boolean = true
)

data class ChecklistSection(
    val id: String = UUID.randomUUID().toString(),
    val sectionTitle: String = "",
    val items: List<ChecklistItem> = emptyList()
)

data class ChecklistTemplate(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val description: String = "",
    val standardOrCategory: String = "",
    val sections: List<ChecklistSection> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

data class DocReview(
    val id: String = UUID.randomUUID().toString(),
    val documentTitle: String = "",
    val reference: String = "",
    val revision: String = "",
    val issueDate: String = "",
    val isCurrent: Boolean = true,
    val isApproved: Boolean = true,
    val isAvailable: Boolean = true,
    val isControlled: Boolean = true,
    val notes: String = ""
)

data class AuditChecklistResult(
    val itemId: String = "",
    val clauseRef: String = "",
    val requirementText: String = "",
    val conformityResult: ConformityResult? = null,
    val objectiveEvidence: String = "",
    val notes: String = "",
    val photos: List<String> = emptyList(),
    val timestamp: Long = System.currentTimeMillis(),
    val docReviews: List<DocReview> = emptyList()
)

data class Audit(
    val id: String = UUID.randomUUID().toString(),
    val reference: String = "",
    val auditType: AuditType = AuditType.SITE_FIELD,
    val criteriaStandard: String = "",
    val scopeStatement: String = "",
    val auditee: String = "",
    val plannedDate: Long = System.currentTimeMillis(),
    val actualStartDate: Long? = null,
    val actualEndDate: Long? = null,
    val leadAuditor: String = "",
    val auditTeam: List<String> = emptyList(),
    val status: AuditStatus = AuditStatus.PLANNED,
    val overallConclusion: String = "",
    val locationLabel: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val checklistResults: List<AuditChecklistResult> = emptyList(),
    val templateId: String? = null,
    val templateName: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

data class Finding(
    val id: String = UUID.randomUUID().toString(),
    val reference: String = "",
    val sourceAuditId: String = "",
    val sourceAuditRef: String = "",
    val clauseRef: String = "",
    val requirementBreached: String = "",
    val description: String = "",
    val objectiveEvidence: String = "",
    val severity: Severity = Severity.MINOR_NC,
    val status: FindingStatus = FindingStatus.OPEN,
    val correctiveAction: String = "",
    val actionOwner: String = "",
    val targetCompletionDate: Long? = null,
    val actualCompletionDate: Long? = null,
    val verifiedBy: String = "",
    val verifiedDate: Long? = null,
    val effectivenessConfirmed: Boolean? = null,
    val effectivenessComment: String = "",
    val effectivenessDate: Long? = null,
    val photos: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
) {
    fun isOverdue(currentTimeMillis: Long = System.currentTimeMillis()): Boolean {
        if (status == FindingStatus.CLOSED) return false
        val target = targetCompletionDate ?: return false
        return target < currentTimeMillis
    }
}

data class AuditorProfile(
    val name: String = "",
    val badgeId: String = "",
    val company: String = ""
)

data class ReportBranding(
    val companyName: String = "Internal Audit Services",
    val logoPath: String? = null,
    val reportTitle: String = "Audit Inspection & Non-Conformity Report",
    val documentRef: String = "IAS-AUD-REP-01",
    val footerText: String = "Confidential - For Internal Use Only"
)

data class BackupData(
    val audits: List<Audit> = emptyList(),
    val templates: List<ChecklistTemplate> = emptyList(),
    val findings: List<Finding> = emptyList(),
    val profile: AuditorProfile = AuditorProfile(),
    val branding: ReportBranding = ReportBranding(),
    val exportTimestamp: Long = System.currentTimeMillis()
)
