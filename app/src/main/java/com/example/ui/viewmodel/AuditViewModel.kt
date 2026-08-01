package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AuditDatabase
import com.example.data.model.*
import com.example.data.repository.AuditRepository
import com.example.export.CsvReportGenerator
import com.example.export.JsonBackupManager
import com.example.export.PdfReportGenerator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

class AuditViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AuditRepository(AuditDatabase.getDatabase(application))

    val audits: StateFlow<List<Audit>> = repository.allAudits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val templates: StateFlow<List<ChecklistTemplate>> = repository.allTemplates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val findings: StateFlow<List<Finding>> = repository.allFindings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditorProfile: StateFlow<AuditorProfile> = repository.auditorProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AuditorProfile())

    val reportBranding: StateFlow<ReportBranding> = repository.reportBranding
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReportBranding())

    // Audit Search & Filter
    val auditSearchQuery = MutableStateFlow("")
    val auditStatusFilter = MutableStateFlow<AuditStatus?>(null)

    val filteredAudits: StateFlow<List<Audit>> = combine(
        audits, auditSearchQuery, auditStatusFilter
    ) { list, query, status ->
        list.filter { audit ->
            val matchesQuery = query.isBlank() ||
                    audit.reference.contains(query, ignoreCase = true) ||
                    audit.auditee.contains(query, ignoreCase = true) ||
                    audit.criteriaStandard.contains(query, ignoreCase = true) ||
                    audit.templateName.contains(query, ignoreCase = true)
            val matchesStatus = status == null || audit.status == status
            matchesQuery && matchesStatus
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Findings Search & Filter
    val findingSearchQuery = MutableStateFlow("")
    val findingStatusFilter = MutableStateFlow<FindingStatus?>(null)
    val findingSeverityFilter = MutableStateFlow<Severity?>(null)
    val findingOverdueOnly = MutableStateFlow(false)

    val filteredFindings: StateFlow<List<Finding>> = combine(
        findings, findingSearchQuery, findingStatusFilter, findingSeverityFilter, findingOverdueOnly
    ) { list, query, status, severity, overdueOnly ->
        val now = System.currentTimeMillis()
        list.filter { f ->
            val matchesQuery = query.isBlank() ||
                    f.reference.contains(query, ignoreCase = true) ||
                    f.sourceAuditRef.contains(query, ignoreCase = true) ||
                    f.clauseRef.contains(query, ignoreCase = true) ||
                    f.requirementBreached.contains(query, ignoreCase = true) ||
                    f.description.contains(query, ignoreCase = true) ||
                    f.actionOwner.contains(query, ignoreCase = true)
            val matchesStatus = status == null || f.status == status
            val matchesSeverity = severity == null || f.severity == severity
            val matchesOverdue = !overdueOnly || f.isOverdue(now)
            matchesQuery && matchesStatus && matchesSeverity && matchesOverdue
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.initDefaultDataIfNeeded()
        }
    }

    fun observeAuditById(id: String): Flow<Audit?> = repository.observeAuditById(id)

    fun createAuditFromTemplate(
        template: ChecklistTemplate,
        auditType: AuditType,
        criteriaStandard: String,
        scopeStatement: String,
        auditee: String,
        locationLabel: String,
        leadAuditorOverride: String? = null,
        onCreated: (Audit) -> Unit
    ) {
        viewModelScope.launch {
            val newAudit = repository.createAuditFromTemplate(
                template = template,
                auditType = auditType,
                criteriaStandard = criteriaStandard,
                scopeStatement = scopeStatement,
                auditee = auditee,
                locationLabel = locationLabel,
                leadAuditorOverride = leadAuditorOverride
            )
            onCreated(newAudit)
        }
    }

    fun updateAudit(audit: Audit) {
        viewModelScope.launch {
            repository.saveAudit(audit)
        }
    }

    fun deleteAudit(auditId: String) {
        viewModelScope.launch {
            repository.deleteAudit(auditId)
        }
    }

    fun updateChecklistResult(
        auditId: String,
        itemId: String,
        clauseRef: String,
        requirementText: String,
        result: ConformityResult?,
        objectiveEvidence: String,
        notes: String,
        photos: List<String>,
        docReviews: List<DocReview>
    ) {
        viewModelScope.launch {
            val currentAudit = repository.getAuditById(auditId) ?: return@launch
            val updatedList = currentAudit.checklistResults.toMutableList()
            val existingIndex = updatedList.indexOfFirst { it.itemId == itemId || it.clauseRef == clauseRef }

            val newResultItem = AuditChecklistResult(
                itemId = itemId,
                clauseRef = clauseRef,
                requirementText = requirementText,
                conformityResult = result,
                objectiveEvidence = objectiveEvidence,
                notes = notes,
                photos = photos,
                timestamp = System.currentTimeMillis(),
                docReviews = docReviews
            )

            if (existingIndex >= 0) {
                updatedList[existingIndex] = newResultItem
            } else {
                updatedList.add(newResultItem)
            }

            val isStarted = updatedList.any { it.conformityResult != null }
            val newStatus = if (isStarted && currentAudit.status == AuditStatus.PLANNED) AuditStatus.IN_PROGRESS else currentAudit.status

            val updatedAudit = currentAudit.copy(
                checklistResults = updatedList,
                status = newStatus,
                actualStartDate = currentAudit.actualStartDate ?: System.currentTimeMillis()
            )
            repository.saveAudit(updatedAudit)
        }
    }

    fun updateFinding(finding: Finding) {
        viewModelScope.launch {
            repository.saveFinding(finding)
        }
    }

    fun deleteFinding(findingId: String) {
        viewModelScope.launch {
            repository.deleteFinding(findingId)
        }
    }

    fun saveTemplate(template: ChecklistTemplate) {
        viewModelScope.launch {
            repository.saveTemplate(template)
        }
    }

    fun duplicateTemplate(template: ChecklistTemplate) {
        viewModelScope.launch {
            val copy = template.copy(
                id = UUID.randomUUID().toString(),
                name = "${template.name} (Copy)",
                createdAt = System.currentTimeMillis()
            )
            repository.saveTemplate(copy)
        }
    }

    fun deleteTemplate(templateId: String) {
        viewModelScope.launch {
            repository.deleteTemplate(templateId)
        }
    }

    fun saveAuditorProfile(profile: AuditorProfile) {
        viewModelScope.launch {
            repository.saveAuditorProfile(profile)
        }
    }

    fun saveReportBranding(branding: ReportBranding) {
        viewModelScope.launch {
            repository.saveReportBranding(branding)
        }
    }

    fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        runCatching {
            val authority = "${context.packageName}.fileprovider"
            val uri = FileProvider.getUriForFile(context, authority, file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, title))
        }
    }

    fun generateAndShareAuditPdf(context: Context, audit: Audit) {
        viewModelScope.launch {
            val branding = repository.reportBranding.first()
            val auditFindings = repository.allFindings.first().filter { it.sourceAuditId == audit.id }
            val file = File(context.cacheDir, "Audit_Report_${audit.reference}.pdf")
            PdfReportGenerator.generateAuditReportPdf(audit, branding, auditFindings, file)
            shareFile(context, file, "application/pdf", "Share Audit Report PDF")
        }
    }

    fun generateAndShareFindingsPdf(context: Context) {
        viewModelScope.launch {
            val branding = repository.reportBranding.first()
            val allFnd = repository.allFindings.first()
            val file = File(context.cacheDir, "Findings_Register.pdf")
            PdfReportGenerator.generateFindingsRegisterPdf(allFnd, branding, file)
            shareFile(context, file, "application/pdf", "Share Findings Register PDF")
        }
    }

    fun generateAndShareFindingsCsv(context: Context) {
        viewModelScope.launch {
            val allFnd = repository.allFindings.first()
            val file = File(context.cacheDir, "Findings_Register.csv")
            CsvReportGenerator.generateFindingsCsv(allFnd, file)
            shareFile(context, file, "text/csv", "Share Findings Register CSV")
        }
    }

    fun exportBackup(context: Context) {
        viewModelScope.launch {
            val backup = BackupData(
                audits = repository.allAudits.first(),
                templates = repository.allTemplates.first(),
                findings = repository.allFindings.first(),
                profile = repository.auditorProfile.first(),
                branding = repository.reportBranding.first()
            )
            val file = File(context.cacheDir, "AuditManager_Backup_${System.currentTimeMillis()}.json")
            JsonBackupManager.exportBackup(backup, file)
            shareFile(context, file, "application/json", "Export JSON Backup")
        }
    }

    fun importBackupFromFile(file: File, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val backup = JsonBackupManager.importBackup(file)
            if (backup != null) {
                backup.templates.forEach { repository.saveTemplate(it) }
                backup.audits.forEach { repository.saveAudit(it) }
                backup.findings.forEach { repository.saveFinding(it) }
                repository.saveAuditorProfile(backup.profile)
                repository.saveReportBranding(backup.branding)
                onResult(true)
            } else {
                onResult(false)
            }
        }
    }
}
