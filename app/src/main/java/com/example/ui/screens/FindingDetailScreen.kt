package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Finding
import com.example.data.model.FindingStatus
import com.example.ui.components.FindingStatusBadge
import com.example.ui.components.PhotoPickerRow
import com.example.ui.components.SeverityBadge
import com.example.ui.viewmodel.AuditViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindingDetailScreen(
    findingId: String,
    viewModel: AuditViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val findings by viewModel.findings.collectAsState()
    val profile by viewModel.auditorProfile.collectAsState()

    val finding = remember(findingId, findings) { findings.firstOrNull { it.id == findingId } } ?: return

    var correctiveAction by remember(finding) { mutableStateOf(finding.correctiveAction) }
    var actionOwner by remember(finding) { mutableStateOf(finding.actionOwner) }
    var status by remember(finding) { mutableStateOf(finding.status) }
    var targetCompletionDate by remember(finding) { mutableStateOf(finding.targetCompletionDate) }
    var actualCompletionDate by remember(finding) { mutableStateOf(finding.actualCompletionDate) }

    var verifiedBy by remember(finding) { mutableStateOf(finding.verifiedBy.ifEmpty { profile.name }) }
    var verifiedDate by remember(finding) { mutableStateOf(finding.verifiedDate) }

    var effectivenessConfirmed by remember(finding) { mutableStateOf(finding.effectivenessConfirmed) }
    var effectivenessComment by remember(finding) { mutableStateOf(finding.effectivenessComment) }
    var effectivenessDate by remember(finding) { mutableStateOf(finding.effectivenessDate) }

    var photos by remember(finding) { mutableStateOf(finding.photos) }

    var statusExpanded by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val now = remember { System.currentTimeMillis() }

    fun showDatePicker(initialMs: Long?, onSelected: (Long) -> Unit) {
        val cal = Calendar.getInstance()
        if (initialMs != null) cal.timeInMillis = initialMs
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val selectedCal = Calendar.getInstance().apply { set(year, month, day) }
                onSelected(selectedCal.timeInMillis)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(finding.reference, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            val updatedFinding = finding.copy(
                                correctiveAction = correctiveAction,
                                actionOwner = actionOwner,
                                status = status,
                                targetCompletionDate = targetCompletionDate,
                                actualCompletionDate = actualCompletionDate,
                                verifiedBy = verifiedBy,
                                verifiedDate = verifiedDate,
                                effectivenessConfirmed = effectivenessConfirmed,
                                effectivenessComment = effectivenessComment,
                                effectivenessDate = effectivenessDate,
                                photos = photos
                            )
                            viewModel.updateFinding(updatedFinding)
                            onBack()
                        },
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("save_finding_btn")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Save", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Save Finding")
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
            // Header Info Box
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
                        Text("Source Audit: ${finding.sourceAuditRef}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            SeverityBadge(severity = finding.severity)
                            FindingStatusBadge(status = finding.status, isOverdue = finding.isOverdue(now))
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Breached Requirement (Clause ${finding.clauseRef}):", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(finding.requirementBreached, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)

                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Objective Evidence Examined:", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(finding.objectiveEvidence.ifEmpty { "None recorded during audit" }, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Text("Corrective Action & Closure Tracking", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            // Finding Status Dropdown
            Text("Workflow Status:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Box {
                OutlinedButton(
                    onClick = { statusExpanded = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("status_dropdown_btn")
                ) {
                    Text(text = status.label, modifier = Modifier.weight(1f))
                }
                DropdownMenu(
                    expanded = statusExpanded,
                    onDismissRequest = { statusExpanded = false }
                ) {
                    FindingStatus.entries.forEach { st ->
                        DropdownMenuItem(
                            text = { Text(st.label) },
                            onClick = {
                                status = st
                                if (st == FindingStatus.CLOSED && actualCompletionDate == null) {
                                    actualCompletionDate = System.currentTimeMillis()
                                }
                                statusExpanded = false
                            }
                        )
                    }
                }
            }

            // Action Owner
            OutlinedTextField(
                value = actionOwner,
                onValueChange = { actionOwner = it },
                label = { Text("Action Owner / Assigned Person") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("action_owner_input"),
                singleLine = true
            )

            // Corrective Action Description
            OutlinedTextField(
                value = correctiveAction,
                onValueChange = { correctiveAction = it },
                label = { Text("Corrective & Preventive Action (CAPA) Description") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("corrective_action_input"),
                maxLines = 4
            )

            // Dates Row (Target Date & Actual Completion Date)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = targetCompletionDate?.let { dateFormat.format(Date(it)) } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Target Date") },
                    trailingIcon = {
                        IconButton(onClick = {
                            showDatePicker(targetCompletionDate) { targetCompletionDate = it }
                        }) {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Select Date")
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                OutlinedTextField(
                    value = actualCompletionDate?.let { dateFormat.format(Date(it)) } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Actual Date") },
                    trailingIcon = {
                        IconButton(onClick = {
                            showDatePicker(actualCompletionDate) { actualCompletionDate = it }
                        }) {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Select Date")
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Divider()

            // Verification Details
            Text("Action Verification", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = verifiedBy,
                    onValueChange = { verifiedBy = it },
                    label = { Text("Verified By") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )

                OutlinedTextField(
                    value = verifiedDate?.let { dateFormat.format(Date(it)) } ?: "",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Verified Date") },
                    trailingIcon = {
                        IconButton(onClick = {
                            showDatePicker(verifiedDate) { verifiedDate = it }
                        }) {
                            Icon(Icons.Default.CalendarToday, contentDescription = "Date")
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Divider()

            // Effectiveness Check
            Text("Effectiveness Confirmation", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(
                text = "A finding is only genuinely closed once effectiveness is confirmed.",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Effectiveness Status:", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                FilterChip(
                    selected = effectivenessConfirmed == true,
                    onClick = {
                        effectivenessConfirmed = true
                        if (effectivenessDate == null) effectivenessDate = System.currentTimeMillis()
                    },
                    label = { Text("Effective") }
                )
                FilterChip(
                    selected = effectivenessConfirmed == false,
                    onClick = {
                        effectivenessConfirmed = false
                        if (effectivenessDate == null) effectivenessDate = System.currentTimeMillis()
                    },
                    label = { Text("Not Effective") }
                )
            }

            OutlinedTextField(
                value = effectivenessComment,
                onValueChange = { effectivenessComment = it },
                label = { Text("Effectiveness Evaluation Comments") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 3
            )

            // Evidence Photos
            Text("Supporting Verification Photos:", fontSize = 14.sp, fontWeight = FontWeight.Bold)
            PhotoPickerRow(
                photoPaths = photos,
                onPhotosChanged = { photos = it }
            )
        }
    }
}
