package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.*
import com.example.ui.components.*
import com.example.ui.viewmodel.AuditViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerformAuditScreen(
    auditId: String,
    viewModel: AuditViewModel,
    onBack: () -> Unit,
    onFinishAudit: () -> Unit
) {
    val auditState by viewModel.observeAuditById(auditId).collectAsState(initial = null)
    val templates by viewModel.templates.collectAsState()

    val audit = auditState
    if (audit == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    val currentTemplate = remember(audit.templateId, templates) {
        templates.firstOrNull { it.id == audit.templateId } ?: templates.firstOrNull()
    }

    val evaluatedCount = audit.checklistResults.count { it.conformityResult != null }
    val totalCount = audit.checklistResults.size
    val majorNcCount = audit.checklistResults.count { it.conformityResult == ConformityResult.MAJOR_NC }
    val minorNcCount = audit.checklistResults.count { it.conformityResult == ConformityResult.MINOR_NC }
    val obsCount = audit.checklistResults.count { it.conformityResult == ConformityResult.OBSERVATION }

    val progressFraction = if (totalCount > 0) evaluatedCount.toFloat() / totalCount.toFloat() else 0f

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(audit.reference, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("${audit.auditee} • ${audit.criteriaStandard}", fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            viewModel.updateAudit(
                                audit.copy(
                                    status = AuditStatus.COMPLETED,
                                    actualEndDate = System.currentTimeMillis()
                                )
                            )
                            onFinishAudit()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("finish_audit_btn")
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Complete", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Complete", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Live Stats Header
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Evaluated: $evaluatedCount / $totalCount items",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier
                                .width(160.dp)
                                .height(6.dp)
                                .padding(top = 4.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (majorNcCount > 0) BadgeCount("Major", majorNcCount, MaterialTheme.colorScheme.error)
                        if (minorNcCount > 0) BadgeCount("Minor", minorNcCount, MaterialTheme.colorScheme.secondary)
                        if (obsCount > 0) BadgeCount("Obs", obsCount, MaterialTheme.colorScheme.tertiary)
                    }
                }
            }

            if (currentTemplate == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    currentTemplate.sections.forEach { section ->
                        item(key = "header_${section.id}") {
                            Text(
                                text = section.sectionTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                            )
                        }

                        items(section.items, key = { it.id }) { item ->
                            val currentResult = audit.checklistResults.firstOrNull { it.itemId == item.id || it.clauseRef == item.clauseRef }

                            ChecklistItemEvaluationCard(
                                item = item,
                                currentResult = currentResult,
                                onSaveResult = { res, evidence, notes, photos, docReviews ->
                                    viewModel.updateChecklistResult(
                                        auditId = audit.id,
                                        itemId = item.id,
                                        clauseRef = item.clauseRef,
                                        requirementText = item.requirementText,
                                        result = res,
                                        objectiveEvidence = evidence,
                                        notes = notes,
                                        photos = photos,
                                        docReviews = docReviews
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BadgeCount(label: String, count: Int, color: androidx.compose.ui.graphics.Color) {
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = "$label: $count",
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun ChecklistItemEvaluationCard(
    item: ChecklistItem,
    currentResult: AuditChecklistResult?,
    onSaveResult: (
        result: ConformityResult?,
        objectiveEvidence: String,
        notes: String,
        photos: List<String>,
        docReviews: List<DocReview>
    ) -> Unit
) {
    var selectedConformity by remember(currentResult) { mutableStateOf(currentResult?.conformityResult) }
    var objectiveEvidence by remember(currentResult) { mutableStateOf(currentResult?.objectiveEvidence ?: "") }
    var notes by remember(currentResult) { mutableStateOf(currentResult?.notes ?: "") }
    var photos by remember(currentResult) { mutableStateOf(currentResult?.photos ?: emptyList()) }
    var docReviews by remember(currentResult) { mutableStateOf(currentResult?.docReviews ?: emptyList()) }

    var showDocDialog by remember { mutableStateOf(false) }
    var editingDocIndex by remember { mutableStateOf<Int?>(null) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("item_card_${item.clauseRef.replace("[^A-Za-z0-9]".toRegex(), "")}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Clause ${item.clauseRef}",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (item.isMandatory) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "*Mandatory",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                ConformityBadge(result = selectedConformity)
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = item.requirementText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (item.guidanceNotes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Guidance: ${item.guidanceNotes}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Conformity Result Selection
            Text("Conformity Result:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            ConformitySelector(
                selectedResult = selectedConformity,
                onSelect = { res ->
                    selectedConformity = res
                    onSaveResult(res, objectiveEvidence, notes, photos, docReviews)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Objective Evidence
            OutlinedTextField(
                value = objectiveEvidence,
                onValueChange = {
                    objectiveEvidence = it
                    onSaveResult(selectedConformity, it, notes, photos, docReviews)
                },
                label = { Text("Objective Evidence (examined, sampled, observed)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("evidence_input_${item.clauseRef.replace("[^A-Za-z0-9]".toRegex(), "")}"),
                maxLines = 3
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Notes / Comments
            OutlinedTextField(
                value = notes,
                onValueChange = {
                    notes = it
                    onSaveResult(selectedConformity, objectiveEvidence, it, photos, docReviews)
                },
                label = { Text("Additional Auditor Notes") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Supporting Photos (Optional)
            Text("Supporting Photos (Optional):", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            PhotoPickerRow(
                photoPaths = photos,
                onPhotosChanged = { newPhotos ->
                    photos = newPhotos
                    onSaveResult(selectedConformity, objectiveEvidence, notes, newPhotos, docReviews)
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Document Reviews
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Documents Examined (${docReviews.size}):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = {
                    editingDocIndex = null
                    showDocDialog = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Doc", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Record Doc", fontSize = 12.sp)
                }
            }

            if (docReviews.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                docReviews.forEachIndexed { idx, doc ->
                    DocReviewItemCard(
                        doc = doc,
                        onEdit = {
                            editingDocIndex = idx
                            showDocDialog = true
                        },
                        onDelete = {
                            val updatedDocs = docReviews.filterIndexed { i, _ -> i != idx }
                            docReviews = updatedDocs
                            onSaveResult(selectedConformity, objectiveEvidence, notes, photos, updatedDocs)
                        },
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }
            }
        }
    }

    if (showDocDialog) {
        val initial = editingDocIndex?.let { docReviews.getOrNull(it) }
        EditDocReviewDialog(
            initialDoc = initial,
            onDismiss = { showDocDialog = false },
            onSave = { savedDoc ->
                val updatedDocs = docReviews.toMutableList()
                if (editingDocIndex != null && editingDocIndex!! < updatedDocs.size) {
                    updatedDocs[editingDocIndex!!] = savedDoc
                } else {
                    updatedDocs.add(savedDoc)
                }
                docReviews = updatedDocs
                onSaveResult(selectedConformity, objectiveEvidence, notes, photos, updatedDocs)
                showDocDialog = false
            }
        )
    }
}
