package com.example.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AuditStatus
import com.example.data.model.ConformityResult
import com.example.ui.components.AuditStatusBadge
import com.example.ui.components.ConformityBadge
import com.example.ui.viewmodel.AuditViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditDetailScreen(
    auditId: String,
    viewModel: AuditViewModel,
    onBack: () -> Unit,
    onPerformAudit: (String) -> Unit
) {
    val context = LocalContext.current
    val auditState by viewModel.observeAuditById(auditId).collectAsState(initial = null)
    
    val audit = auditState
    if (audit == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    var overallConclusion by remember(audit.overallConclusion) { mutableStateOf(audit.overallConclusion) }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

    var showDeleteConfirm by remember { mutableStateOf(false) }

    val evaluatedCount = audit.checklistResults.count { it.conformityResult != null }
    val totalCount = audit.checklistResults.size
    val conformingCount = audit.checklistResults.count { it.conformityResult == ConformityResult.CONFORMING }
    val majorNcCount = audit.checklistResults.count { it.conformityResult == ConformityResult.MAJOR_NC }
    val minorNcCount = audit.checklistResults.count { it.conformityResult == ConformityResult.MINOR_NC }
    val obsCount = audit.checklistResults.count { it.conformityResult == ConformityResult.OBSERVATION }
    val naCount = audit.checklistResults.count { it.conformityResult == ConformityResult.NOT_APPLICABLE }

    val evaluatedWithoutNa = totalCount - naCount
    val passRate = if (evaluatedWithoutNa > 0) ((conformingCount.toFloat() / evaluatedWithoutNa.toFloat()) * 100f).toInt() else 100

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(audit.reference, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        viewModel.generateAndShareAuditPdf(context, audit)
                    }) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF")
                    }
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Info Card
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(audit.auditType.label, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        AuditStatusBadge(status = audit.status)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Criteria: ${audit.criteriaStandard}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    Text("Auditee: ${audit.auditee.ifEmpty { "Unspecified" }}", fontSize = 13.sp)
                    Text("Lead Auditor: ${audit.leadAuditor}", fontSize = 13.sp)
                    if (audit.locationLabel.isNotEmpty()) {
                        Text("Location: ${audit.locationLabel}", fontSize = 13.sp)
                    }
                    Text("Planned Date: ${dateFormat.format(Date(audit.plannedDate))}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onPerformAudit(audit.id) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Conduct")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (audit.status == AuditStatus.COMPLETED) "Review Checklist" else "Conduct Audit")
                        }

                        OutlinedButton(
                            onClick = { viewModel.generateAndShareAuditPdf(context, audit) }
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("PDF")
                        }
                    }
                }
            }

            // Executive Summary Statistics
            Text("Executive Summary", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Pass Rate: $passRate%", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Evaluated: $evaluatedCount / $totalCount items")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatPill("Conforming", conformingCount, MaterialTheme.colorScheme.primary)
                        StatPill("Major NC", majorNcCount, MaterialTheme.colorScheme.error)
                        StatPill("Minor NC", minorNcCount, MaterialTheme.colorScheme.secondary)
                        StatPill("Observation", obsCount, MaterialTheme.colorScheme.tertiary)
                    }
                }
            }

            // Overall Conclusion Text Box
            Text("Overall Audit Conclusion", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(
                value = overallConclusion,
                onValueChange = {
                    overallConclusion = it
                    viewModel.updateAudit(audit.copy(overallConclusion = it))
                },
                label = { Text("Enter overall summary & audit conclusion...") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4
            )

            // Results List Preview
            Text("Checklist Evaluation Summary", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            audit.checklistResults.forEach { result ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Clause ${result.clauseRef}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            ConformityBadge(result = result.conformityResult)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(result.requirementText, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        if (result.objectiveEvidence.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Evidence: ${result.objectiveEvidence}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Audit?") },
            text = { Text("Deleting this audit will also remove all associated findings from the findings register. This action cannot be undone.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAudit(audit.id)
                        showDeleteConfirm = false
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun StatPill(label: String, count: Int, color: androidx.compose.ui.graphics.Color) {
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = "$label: $count",
            color = color,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
