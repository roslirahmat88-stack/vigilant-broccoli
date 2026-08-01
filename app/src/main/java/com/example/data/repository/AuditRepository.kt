package com.example.data.repository

import android.content.Context
import com.example.data.db.*
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import java.util.UUID

class AuditRepository(private val db: AuditDatabase) {

    val allAudits: Flow<List<Audit>> = db.auditDao().getAllAudits()
        .map { entities -> entities.map { it.toDomain() } }

    val allTemplates: Flow<List<ChecklistTemplate>> = db.templateDao().getAllTemplates()
        .map { entities -> entities.map { it.toDomain() } }

    val allFindings: Flow<List<Finding>> = db.findingDao().getAllFindings()
        .map { entities -> entities.map { it.toDomain() } }

    val auditorProfile: Flow<AuditorProfile> = db.profileDao().getProfile()
        .map { entity ->
            if (entity != null) AuditorProfile(entity.name, entity.badgeId, entity.company)
            else AuditorProfile("Lead Auditor", "AUD-001", "Quality & Safety Operations")
        }

    val reportBranding: Flow<ReportBranding> = db.brandingDao().getBranding()
        .map { entity ->
            if (entity != null) ReportBranding(
                companyName = entity.companyName,
                logoPath = entity.logoPath,
                reportTitle = entity.reportTitle,
                documentRef = entity.documentRef,
                footerText = entity.footerText
            )
            else ReportBranding()
        }

    suspend fun initDefaultDataIfNeeded() = withContext(Dispatchers.IO) {
        val existingTemplates = db.templateDao().getAllTemplates().first()
        if (existingTemplates.isEmpty()) {
            db.templateDao().insertTemplates(
                StarterTemplates.allStarterTemplates.map { TemplateEntity.fromDomain(it) }
            )
        }

        val existingProfile = db.profileDao().getProfileSync()
        if (existingProfile == null) {
            db.profileDao().saveProfile(
                ProfileEntity(1, "Lead Auditor", "AUD-001", "Internal Audit Dept")
            )
        }

        val existingBranding = db.brandingDao().getBrandingSync()
        if (existingBranding == null) {
            db.brandingDao().saveBranding(
                BrandingEntity(1, "Internal Audit Services", null, "Audit Inspection & Non-Conformity Report", "IAS-REP-2026", "Confidential - Internal Use Only")
            )
        }
    }

    suspend fun getAuditById(id: String): Audit? = withContext(Dispatchers.IO) {
        db.auditDao().getAuditById(id)?.toDomain()
    }

    fun observeAuditById(id: String): Flow<Audit?> {
        return db.auditDao().observeAuditById(id).map { it?.toDomain() }
    }

    suspend fun saveAudit(audit: Audit) = withContext(Dispatchers.IO) {
        db.auditDao().insertAudit(AuditEntity.fromDomain(audit))
        syncFindingsForAudit(audit)
    }

    suspend fun deleteAudit(id: String) = withContext(Dispatchers.IO) {
        db.findingDao().deleteFindingsByAuditId(id)
        db.auditDao().deleteAuditById(id)
    }

    private suspend fun syncFindingsForAudit(audit: Audit) {
        val existingFindings = db.findingDao().getFindingsByAuditId(audit.id).first().map { it.toDomain() }
        val existingFindingsByClause = existingFindings.associateBy { it.clauseRef }

        val newFindingsList = mutableListOf<Finding>()

        audit.checklistResults.forEach { result ->
            val severity = when (result.conformityResult) {
                ConformityResult.MAJOR_NC -> Severity.MAJOR_NC
                ConformityResult.MINOR_NC -> Severity.MINOR_NC
                ConformityResult.OBSERVATION -> Severity.OBSERVATION
                else -> null
            }

            if (severity != null) {
                val existing = existingFindingsByClause[result.clauseRef]
                val finding = existing?.copy(
                    sourceAuditRef = audit.reference,
                    requirementBreached = result.requirementText,
                    objectiveEvidence = result.objectiveEvidence,
                    severity = severity,
                    photos = if (result.photos.isNotEmpty()) result.photos else existing.photos
                ) ?: Finding(
                    id = UUID.randomUUID().toString(),
                    reference = "FND-${audit.reference}-${result.clauseRef.replace("[^A-Za-z0-9]".toRegex(), "")}",
                    sourceAuditId = audit.id,
                    sourceAuditRef = audit.reference,
                    clauseRef = result.clauseRef,
                    requirementBreached = result.requirementText,
                    description = result.notes.ifEmpty { "Non-conformity observed against requirement: ${result.requirementText}" },
                    objectiveEvidence = result.objectiveEvidence,
                    severity = severity,
                    status = FindingStatus.OPEN,
                    photos = result.photos
                )
                newFindingsList.add(finding)
            }
        }

        // Remove findings that no longer exist in audit results
        val newClauseRefs = newFindingsList.map { it.clauseRef }.toSet()
        existingFindings.filter { it.clauseRef !in newClauseRefs }.forEach {
            db.findingDao().deleteFindingById(it.id)
        }

        // Save updated / new findings
        if (newFindingsList.isNotEmpty()) {
            db.findingDao().insertFindings(newFindingsList.map { FindingEntity.fromDomain(it) })
        }
    }

    suspend fun saveFinding(finding: Finding) = withContext(Dispatchers.IO) {
        db.findingDao().insertFinding(FindingEntity.fromDomain(finding))
    }

    suspend fun deleteFinding(id: String) = withContext(Dispatchers.IO) {
        db.findingDao().deleteFindingById(id)
    }

    suspend fun saveTemplate(template: ChecklistTemplate) = withContext(Dispatchers.IO) {
        db.templateDao().insertTemplate(TemplateEntity.fromDomain(template))
    }

    suspend fun deleteTemplate(id: String) = withContext(Dispatchers.IO) {
        db.templateDao().deleteTemplateById(id)
    }

    suspend fun saveAuditorProfile(profile: AuditorProfile) = withContext(Dispatchers.IO) {
        db.profileDao().saveProfile(ProfileEntity(1, profile.name, profile.badgeId, profile.company))
    }

    suspend fun saveReportBranding(branding: ReportBranding) = withContext(Dispatchers.IO) {
        db.brandingDao().saveBranding(
            BrandingEntity(1, branding.companyName, branding.logoPath, branding.reportTitle, branding.documentRef, branding.footerText)
        )
    }

    suspend fun createAuditFromTemplate(
        template: ChecklistTemplate,
        auditType: AuditType,
        criteriaStandard: String,
        scopeStatement: String,
        auditee: String,
        locationLabel: String,
        leadAuditorOverride: String? = null
    ): Audit = withContext(Dispatchers.IO) {
        val currentProfile = auditorProfile.first()
        val leadAuditor = leadAuditorOverride.takeUnless { it.isNullOrEmpty() } ?: currentProfile.name

        val count = (db.auditDao().getAllAudits().first().size + 1)
        val autoRef = "AUD-${System.currentTimeMillis().toString().takeLast(4)}-$count"

        val initialResults = template.sections.flatMap { section ->
            section.items.map { item ->
                AuditChecklistResult(
                    itemId = item.id,
                    clauseRef = item.clauseRef,
                    requirementText = item.requirementText,
                    conformityResult = null,
                    objectiveEvidence = "",
                    notes = "",
                    photos = emptyList()
                )
            }
        }

        val newAudit = Audit(
            id = UUID.randomUUID().toString(),
            reference = autoRef,
            auditType = auditType,
            criteriaStandard = criteriaStandard.ifEmpty { template.standardOrCategory },
            scopeStatement = scopeStatement,
            auditee = auditee,
            plannedDate = System.currentTimeMillis(),
            leadAuditor = leadAuditor,
            status = AuditStatus.PLANNED,
            locationLabel = locationLabel,
            checklistResults = initialResults,
            templateId = template.id,
            templateName = template.name,
            createdAt = System.currentTimeMillis()
        )

        saveAudit(newAudit)
        newAudit
    }
}
