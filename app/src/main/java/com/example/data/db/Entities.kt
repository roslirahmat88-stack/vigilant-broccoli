package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.*

@Entity(tableName = "audits")
data class AuditEntity(
    @PrimaryKey val id: String,
    val reference: String,
    val auditType: AuditType,
    val criteriaStandard: String,
    val scopeStatement: String,
    val auditee: String,
    val plannedDate: Long,
    val actualStartDate: Long?,
    val actualEndDate: Long?,
    val leadAuditor: String,
    val auditTeam: List<String>,
    val status: AuditStatus,
    val overallConclusion: String,
    val locationLabel: String,
    val latitude: Double?,
    val longitude: Double?,
    val checklistResults: List<AuditChecklistResult>,
    val templateId: String?,
    val templateName: String,
    val createdAt: Long
) {
    fun toDomain(): Audit = Audit(
        id = id,
        reference = reference,
        auditType = auditType,
        criteriaStandard = criteriaStandard,
        scopeStatement = scopeStatement,
        auditee = auditee,
        plannedDate = plannedDate,
        actualStartDate = actualStartDate,
        actualEndDate = actualEndDate,
        leadAuditor = leadAuditor,
        auditTeam = auditTeam,
        status = status,
        overallConclusion = overallConclusion,
        locationLabel = locationLabel,
        latitude = latitude,
        longitude = longitude,
        checklistResults = checklistResults,
        templateId = templateId,
        templateName = templateName,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(audit: Audit): AuditEntity = AuditEntity(
            id = audit.id,
            reference = audit.reference,
            auditType = audit.auditType,
            criteriaStandard = audit.criteriaStandard,
            scopeStatement = audit.scopeStatement,
            auditee = audit.auditee,
            plannedDate = audit.plannedDate,
            actualStartDate = audit.actualStartDate,
            actualEndDate = audit.actualEndDate,
            leadAuditor = audit.leadAuditor,
            auditTeam = audit.auditTeam,
            status = audit.status,
            overallConclusion = audit.overallConclusion,
            locationLabel = audit.locationLabel,
            latitude = audit.latitude,
            longitude = audit.longitude,
            checklistResults = audit.checklistResults,
            templateId = audit.templateId,
            templateName = audit.templateName,
            createdAt = audit.createdAt
        )
    }
}

@Entity(tableName = "templates")
data class TemplateEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val standardOrCategory: String,
    val sections: List<ChecklistSection>,
    val createdAt: Long
) {
    fun toDomain(): ChecklistTemplate = ChecklistTemplate(
        id = id,
        name = name,
        description = description,
        standardOrCategory = standardOrCategory,
        sections = sections,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(t: ChecklistTemplate): TemplateEntity = TemplateEntity(
            id = t.id,
            name = t.name,
            description = t.description,
            standardOrCategory = t.standardOrCategory,
            sections = t.sections,
            createdAt = t.createdAt
        )
    }
}

@Entity(tableName = "findings")
data class FindingEntity(
    @PrimaryKey val id: String,
    val reference: String,
    val sourceAuditId: String,
    val sourceAuditRef: String,
    val clauseRef: String,
    val requirementBreached: String,
    val description: String,
    val objectiveEvidence: String,
    val severity: Severity,
    val status: FindingStatus,
    val correctiveAction: String,
    val actionOwner: String,
    val targetCompletionDate: Long?,
    val actualCompletionDate: Long?,
    val verifiedBy: String,
    val verifiedDate: Long?,
    val effectivenessConfirmed: Boolean?,
    val effectivenessComment: String,
    val effectivenessDate: Long?,
    val photos: List<String>,
    val createdAt: Long
) {
    fun toDomain(): Finding = Finding(
        id = id,
        reference = reference,
        sourceAuditId = sourceAuditId,
        sourceAuditRef = sourceAuditRef,
        clauseRef = clauseRef,
        requirementBreached = requirementBreached,
        description = description,
        objectiveEvidence = objectiveEvidence,
        severity = severity,
        status = status,
        correctiveAction = correctiveAction,
        actionOwner = actionOwner,
        targetCompletionDate = targetCompletionDate,
        actualCompletionDate = actualCompletionDate,
        verifiedBy = verifiedBy,
        verifiedDate = verifiedDate,
        effectivenessConfirmed = effectivenessConfirmed,
        effectivenessComment = effectivenessComment,
        effectivenessDate = effectivenessDate,
        photos = photos,
        createdAt = createdAt
    )

    companion object {
        fun fromDomain(f: Finding): FindingEntity = FindingEntity(
            id = f.id,
            reference = f.reference,
            sourceAuditId = f.sourceAuditId,
            sourceAuditRef = f.sourceAuditRef,
            clauseRef = f.clauseRef,
            requirementBreached = f.requirementBreached,
            description = f.description,
            objectiveEvidence = f.objectiveEvidence,
            severity = f.severity,
            status = f.status,
            correctiveAction = f.correctiveAction,
            actionOwner = f.actionOwner,
            targetCompletionDate = f.targetCompletionDate,
            actualCompletionDate = f.actualCompletionDate,
            verifiedBy = f.verifiedBy,
            verifiedDate = f.verifiedDate,
            effectivenessConfirmed = f.effectivenessConfirmed,
            effectivenessComment = f.effectivenessComment,
            effectivenessDate = f.effectivenessDate,
            photos = f.photos,
            createdAt = f.createdAt
        )
    }
}

@Entity(tableName = "auditor_profile")
data class ProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val badgeId: String,
    val company: String
)

@Entity(tableName = "report_branding")
data class BrandingEntity(
    @PrimaryKey val id: Int = 1,
    val companyName: String,
    val logoPath: String?,
    val reportTitle: String,
    val documentRef: String,
    val footerText: String
)
