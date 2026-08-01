package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.data.model.Severity
import com.example.ui.components.FindingStatusBadge
import com.example.ui.components.SeverityBadge
import com.example.ui.viewmodel.AuditViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FindingsRegisterScreen(
    viewModel: AuditViewModel,
    onNavigateToDetail: (String) -> Unit
) {
    val context = LocalContext.current
    val allFindings by viewModel.findings.collectAsState()
    val filteredFindings by viewModel.filteredFindings.collectAsState()

    val searchQuery by viewModel.findingSearchQuery.collectAsState()
    val statusFilter by viewModel.findingStatusFilter.collectAsState()
    val severityFilter by viewModel.findingSeverityFilter.collectAsState()
    val overdueOnly by viewModel.findingOverdueOnly.collectAsState()

    val now = remember { System.currentTimeMillis() }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }

    val openCount = allFindings.count { it.status == FindingStatus.OPEN }
    val inProgressCount = allFindings.count { it.status == FindingStatus.IN_PROGRESS }
    val closedCount = allFindings.count { it.status == FindingStatus.CLOSED }
    val overdueCount = allFindings.count { it.isOverdue(now) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Findings Register (Track to Closure)", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(
                        onClick = { viewModel.generateAndShareFindingsCsv(context) },
                        modifier = Modifier.testTag("export_csv_btn")
                    ) {
                        Icon(Icons.Default.TableChart, contentDescription = "Export CSV")
                    }
                    IconButton(
                        onClick = { viewModel.generateAndShareFindingsPdf(context) },
                        modifier = Modifier.testTag("export_pdf_btn")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF")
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
        ) {
            // Metrics Summary Card
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MetricItem("Total", allFindings.size, MaterialTheme.colorScheme.primary)
                    MetricItem("Open", openCount, MaterialTheme.colorScheme.error)
                    MetricItem("In Prog", inProgressCount, MaterialTheme.colorScheme.secondary)
                    MetricItem("Closed", closedCount, MaterialTheme.colorScheme.tertiary)
                    MetricItem("Overdue", overdueCount, MaterialTheme.colorScheme.error)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.findingSearchQuery.value = it },
                label = { Text("Search findings, clause, owner...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.findingSearchQuery.value = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear")
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("finding_search_input"),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Options
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = statusFilter == null,
                        onClick = { viewModel.findingStatusFilter.value = null },
                        label = { Text("All Status") }
                    )
                    FindingStatus.entries.forEach { st ->
                        FilterChip(
                            selected = statusFilter == st,
                            onClick = { viewModel.findingStatusFilter.value = st },
                            label = { Text(st.label) }
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = severityFilter == null,
                        onClick = { viewModel.findingSeverityFilter.value = null },
                        label = { Text("All Severity") }
                    )
                    Severity.entries.forEach { sev ->
                        FilterChip(
                            selected = severityFilter == sev,
                            onClick = { viewModel.findingSeverityFilter.value = sev },
                            label = { Text(sev.label) }
                        )
                    }
                    FilterChip(
                        selected = overdueOnly,
                        onClick = { viewModel.findingOverdueOnly.value = !overdueOnly },
                        label = { Text("Overdue Only") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.errorContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onErrorContainer
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (filteredFindings.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "No Findings",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = if (searchQuery.isNotBlank() || statusFilter != null || overdueOnly) "No findings match filter" else "No non-conformities raised",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredFindings, key = { it.id }) { finding ->
                        FindingCardItem(
                            finding = finding,
                            dateFormat = dateFormat,
                            now = now,
                            onClick = { onNavigateToDetail(finding.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricItem(label: String, count: Int, color: androidx.compose.ui.graphics.Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = count.toString(), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = color)
        Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun FindingCardItem(
    finding: Finding,
    dateFormat: SimpleDateFormat,
    now: Long,
    onClick: () -> Unit
) {
    val isOverdue = finding.isOverdue(now)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("finding_card_${finding.reference}"),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isOverdue) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = finding.reference,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SeverityBadge(severity = finding.severity)
                    FindingStatusBadge(status = finding.status, isOverdue = isOverdue)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Clause ${finding.clauseRef}: ${finding.requirementBreached}",
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                maxLines = 2
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Audit: ${finding.sourceAuditRef} | Owner: ${finding.actionOwner.ifEmpty { "Unassigned" }}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            finding.targetCompletionDate?.let { target ->
                Text(
                    text = "Target Completion: ${dateFormat.format(Date(target))}",
                    fontSize = 12.sp,
                    fontWeight = if (isOverdue) FontWeight.Bold else FontWeight.Normal,
                    color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
